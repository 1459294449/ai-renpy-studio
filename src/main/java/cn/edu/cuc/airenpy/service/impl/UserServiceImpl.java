package cn.edu.cuc.airenpy.service.impl;

import cn.edu.cuc.airenpy.entity.User;
import cn.edu.cuc.airenpy.repository.UserRepository;
import cn.edu.cuc.airenpy.service.UserService;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository repo;

    @PostConstruct
    public void initSeedData() {
        if (repo.count() < 51) {
            // 管理员账号
            if (repo.findByUsername("admin").isEmpty()) {
                User admin = new User("admin", "admin123", "系统管理员", User.Role.ADMIN);
                admin.setEmail("admin@example.com");
                admin.setPhone("13800000000");
                repo.save(admin);
            }

            // 50个测试用户数据
            String[][] users = {
                {"zhangsan", "123456", "张三", "zhangsan@example.com", "13800000001"},
                {"lisi", "123456", "李四", "lisi@example.com", "13800000002"},
                {"wangwu", "123456", "王五", "wangwu@example.com", "13800000003"},
                {"zhaoliu", "123456", "赵六", "zhaoliu@example.com", "13800000004"},
                {"sunqi", "123456", "孙七", "sunqi@example.com", "13800000005"},
                {"zhouba", "123456", "周八", "zhouba@example.com", "13800000006"},
                {"wujiu", "123456", "吴九", "wujiu@example.com", "13800000007"},
                {"zhengshi", "123456", "郑十", "zhengshi@example.com", "13800000008"},
                {"chenyi", "123456", "陈一", "chenyi@example.com", "13800000009"},
                {"weier", "123456", "卫二", "weier@example.com", "13800000010"},
                {"jiangsan", "123456", "蒋三", "jiangsan@example.com", "13800000011"},
                {"shensi", "123456", "沈四", "shensi@example.com", "13800000012"},
                {"hanwu", "123456", "韩五", "hanwu@example.com", "13800000013"},
                {"yangliu", "123456", "杨六", "yangliu@example.com", "13800000014"},
                {"zhuqing", "123456", "朱七", "zhuqing@example.com", "13800000015"},
                {"qinba", "123456", "秦八", "qinba@example.com", "13800000016"},
                {"youjiu", "123456", "尤九", "youjiu@example.com", "13800000017"},
                {"xushi", "123456", "许十", "xushi@example.com", "13800000018"},
                {"heyi", "123456", "何一", "heyi@example.com", "13800000019"},
                {"lver", "123456", "吕二", "lver@example.com", "13800000020"},
                {"shisan", "123456", "施三", "shisan@example.com", "13800000021"},
                {"zhangsi", "123456", "张四", "zhangsi@example.com", "13800000022"},
                {"kongwu", "123456", "孔五", "kongwu@example.com", "13800000023"},
                {"caoliu", "123456", "曹六", "caoliu@example.com", "13800000024"},
                {"yanqi", "123456", "严七", "yanqi@example.com", "13800000025"},
                {"huaba", "123456", "华八", "huaba@example.com", "13800000026"},
                {"jinjiu", "123456", "金九", "jinjiu@example.com", "13800000027"},
                {"weishi", "123456", "魏十", "weishi@example.com", "13800000028"},
                {"taoyi", "123456", "陶一", "taoyi@example.com", "13800000029"},
                {"qiuer", "123456", "戚二", "qiuer@example.com", "13800000030"},
                {"xiaosan", "123456", "肖三", "xiaosan@example.com", "13800000031"},
                {"chuansi", "123456", "楚四", "chuansi@example.com", "13800000032"},
                {"yuwu", "123456", "余五", "yuwu@example.com", "13800000033"},
                {"yuanliu", "123456", "袁六", "yuanliu@example.com", "13800000034"},
                {"duqi", "123456", "杜七", "duqi@example.com", "13800000035"},
                {"fuba", "123456", "傅八", "fuba@example.com", "13800000036"},
                {"shenjiu", "123456", "申九", "shenjiu@example.com", "13800000037"},
                {"cengshi", "123456", "曾十", "cengshi@example.com", "13800000038"},
                {"pengyi", "123456", "彭一", "pengyi@example.com", "13800000039"},
                {"luer", "123456", "陆二", "luer@example.com", "13800000040"},
                {"dongsan", "123456", "董三", "dongsan@example.com", "13800000041"},
                {"liangsi", "123456", "梁四", "liangsi@example.com", "13800000042"},
                {"zhongwu", "123456", "钟五", "zhongwu@example.com", "13800000043"},
                {"xueliu", "123456", "薛六", "xueliu@example.com", "13800000044"},
                {"yeqi", "123456", "叶七", "yeqi@example.com", "13800000045"},
                {"leba", "123456", "乐八", "leba@example.com", "13800000046"},
                {"yujiu", "123456", "于九", "yujiu@example.com", "13800000047"},
                {"dongshi", "123456", "董十", "dongshi@example.com", "13800000048"},
                {"fangyi", "123456", "方一", "fangyi@example.com", "13800000049"},
                {"tangsan", "123456", "唐三", "tangsan@example.com", "13800000050"}
            };

            for (String[] u : users) {
                if (repo.findByUsername(u[0]).isEmpty()) {
                    User user = new User(u[0], u[1], u[2], User.Role.CUSTOMER);
                    user.setEmail(u[3]);
                    user.setPhone(u[4]);
                    repo.save(user);
                }
            }
        }
    }

    @Override
    public User findById(Long id) {
        return repo.findById(id).orElse(null);
    }

    @Override
    public User findByUsername(String username) {
        return repo.findByUsername(username).orElse(null);
    }

    @Override
    public List<User> findAll() {
        return repo.findAll();
    }

    @Override
    public User create(User user) {
        return repo.save(user);
    }

    @Override
    public User update(Long id, User user) {
        if (!repo.existsById(id)) {
            throw new RuntimeException("用户不存在");
        }
        user.setId(id);
        return repo.save(user);
    }

    @Override
    public void delete(Long id) {
        repo.deleteById(id);
    }
}
