#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
H2 SCRIPT 导出 -> MySQL 数据导入脚本转换器。

策略:
- 不转换 DDL (CREATE TABLE), 由 Hibernate ddl-auto 在 MySQL 自动建表。
- 只提取并转换 INSERT 语句的数据。
- 解码 H2 的 U&'\\xxxx' Unicode 转义为真实 UTF-8 字符。
- 用 CREATE TABLE 中解析到的列顺序, 生成带显式列名的 INSERT,
  避免 MySQL 与 H2 列顺序不一致导致数据错位。
- 输出用 SET FOREIGN_KEY_CHECKS=0 包裹, 规避外键插入顺序问题。

用法:
    python tools/h2_to_mysql.py <输入h2-export.sql> <输出mysql-import.sql>
"""
import re
import sys


def scan_strings_and_transform(text):
    """
    单遍扫描 text:
    - U&'...'  : 解码 \\xxxx -> unicode, '' -> ', 输出 MySQL 转义字符串
    - '...'    : 普通字符串, '' -> ', 输出 MySQL 转义字符串
    - 其它字符 : 原样输出
    返回转换后的字符串 (字符串内容统一用 MySQL 风格转义)。
    """
    out = []
    i = 0
    n = len(text)

    def read_string(start):
        """从 start (指向开引号 ') 读取一个 SQL 字符串, 处理 '' 转义。
        返回 (字面内容, 下一个位置)。不做 \\xxxx 解码。"""
        assert text[start] == "'"
        j = start + 1
        buf = []
        while j < n:
            c = text[j]
            if c == "'":
                if j + 1 < n and text[j + 1] == "'":
                    buf.append("'")
                    j += 2
                    continue
                else:
                    j += 1
                    break
            else:
                buf.append(c)
                j += 1
        return ''.join(buf), j

    def decode_u(raw):
        """解码 U&'...' 的字面内容: \\xxxx -> unichar, \\\\ -> \\。"""
        res = []
        k = 0
        m = len(raw)
        while k < m:
            c = raw[k]
            if c == '\\':
                hexpart = raw[k + 1:k + 5]
                if len(hexpart) == 4 and all(ch in '0123456789abcdefABCDEF' for ch in hexpart):
                    res.append(chr(int(hexpart, 16)))
                    k += 5
                    continue
                if raw[k + 1:k + 2] == '\\':
                    res.append('\\')
                    k += 2
                    continue
                res.append(c)
                k += 1
            else:
                res.append(c)
                k += 1
        return ''.join(res)

    def mysql_escape(s):
        """转义为 MySQL 字符串内容 (反斜杠和单引号)。"""
        return s.replace('\\', '\\\\').replace("'", "''")

    while i < n:
        # U&'...'
        if text[i:i + 3] == "U&'":
            raw, nxt = read_string(i + 2)  # i+2 指向 '
            decoded = decode_u(raw)
            out.append("'" + mysql_escape(decoded) + "'")
            i = nxt
            continue
        # 普通字符串
        if text[i] == "'":
            raw, nxt = read_string(i)
            out.append("'" + mysql_escape(raw) + "'")
            i = nxt
            continue
        out.append(text[i])
        i += 1

    return ''.join(out)


def parse_table_columns(text):
    """解析 CREATE CACHED TABLE 块, 返回 {表名: [列名按顺序]}。"""
    cols = {}
    pattern = re.compile(
        r'CREATE\s+CACHED\s+TABLE\s+"PUBLIC"\."(\w+)"\s*\((.*?)\);',
        re.DOTALL | re.IGNORECASE,
    )
    for m in pattern.finditer(text):
        tname = m.group(1)
        body = m.group(2)
        names = re.findall(r'"([A-Z0-9_]+)"', body)
        cols[tname] = names
    return cols


def extract_inserts(text):
    """提取所有 INSERT INTO "PUBLIC"."T" VALUES <tuples>; 块。
    返回 [(表名, values_text)] 顺序保留。
    values_text 是 VALUES 之后到结尾分号前的内容。"""
    result = []
    pattern = re.compile(
        r'INSERT\s+INTO\s+"PUBLIC"\."(\w+)"\s+VALUES\s*(.*?);',
        re.DOTALL | re.IGNORECASE,
    )
    for m in pattern.finditer(text):
        result.append((m.group(1), m.group(2)))
    return result


def split_tuples(values_text):
    """把 VALUES 后的内容拆成顶层元组列表 (字符串已是 MySQL 转义后的)。
    需要正确处理字符串内的括号和逗号。"""
    tuples = []
    i = 0
    n = len(values_text)
    while i < n:
        # 找到下一个顶层 '('
        while i < n and values_text[i] != '(':
            i += 1
        if i >= n:
            break
        depth = 0
        start = i
        in_str = False
        while i < n:
            c = values_text[i]
            if in_str:
                if c == "'":
                    if i + 1 < n and values_text[i + 1] == "'":
                        i += 2
                        continue
                    in_str = False
                    i += 1
                    continue
                i += 1
                continue
            else:
                if c == "'":
                    in_str = True
                    i += 1
                    continue
                if c == '(':
                    depth += 1
                    i += 1
                    continue
                if c == ')':
                    depth -= 1
                    i += 1
                    if depth == 0:
                        tuples.append(values_text[start:i])
                        break
                    continue
                i += 1
        # 跳过逗号/空白到下一个元组
    return tuples


def main():
    if len(sys.argv) != 3:
        print("用法: python tools/h2_to_mysql.py <输入> <输出>")
        sys.exit(1)
    src, dst = sys.argv[1], sys.argv[2]

    with open(src, encoding='utf-8') as f:
        raw_text = f.read()

    # 先解析列顺序 (在原始文本上, 列名是双引号包裹的, 不受字符串转换影响)
    table_cols = parse_table_columns(raw_text)

    # 转换所有字符串 (U&'' 解码 + MySQL 转义), 同时去掉 TIMESTAMP 关键字
    converted = scan_strings_and_transform(raw_text)
    # 去掉 TIMESTAMP '....' 中的 TIMESTAMP 关键字 (只在 INSERT 值里出现)
    converted = re.sub(r"\bTIMESTAMP\s+'", "'", converted)

    inserts = extract_inserts(converted)

    out_lines = []
    out_lines.append("SET NAMES utf8mb4;")
    out_lines.append("SET FOREIGN_KEY_CHECKS=0;")
    out_lines.append("")

    summary = []
    for tname, values_text in inserts:
        cols = table_cols.get(tname)
        tuples = split_tuples(values_text)
        if not tuples:
            continue
        if cols:
            collist = "(" + ", ".join("`" + c + "`" for c in cols) + ")"
        else:
            collist = ""
        # 每个元组一行
        rows = ",\n".join(tuples)
        # MySQL (Linux) 表名区分大小写, Hibernate 建表为小写
        out_lines.append(f"INSERT INTO `{tname.lower()}` {collist} VALUES")
        out_lines.append(rows + ";")
        out_lines.append("")
        summary.append((tname, len(tuples)))

    out_lines.append("SET FOREIGN_KEY_CHECKS=1;")
    out_lines.append("")

    with open(dst, 'w', encoding='utf-8') as f:
        f.write("\n".join(out_lines))

    print("转换完成 ->", dst)
    print("各表行数:")
    for t, c in summary:
        print(f"  {t}: {c}")


if __name__ == '__main__':
    main()
