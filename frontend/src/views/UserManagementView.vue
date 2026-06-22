<template>
  <div class="user-management-page" v-loading="loading">
    <div class="page-header">
      <h1 class="page-title">用户管理</h1>
      <el-button type="primary" size="large" @click="openCreate">
        <el-icon><Plus /></el-icon>
        新建用户
      </el-button>
    </div>

    <div class="toolbar">
      <el-input
        v-model="keyword"
        placeholder="搜索用户名 / 姓名 / 邮箱"
        clearable
        class="search-input"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-select v-model="roleFilter" placeholder="角色" clearable class="filter-select">
        <el-option label="管理员" value="ADMIN" />
        <el-option label="客户" value="CUSTOMER" />
      </el-select>
      <el-select v-model="statusFilter" placeholder="状态" clearable class="filter-select">
        <el-option label="激活" value="ACTIVE" />
        <el-option label="禁用" value="DISABLED" />
        <el-option label="锁定" value="LOCKED" />
      </el-select>
    </div>

    <el-table :data="filteredUsers" class="user-table" stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="用户名" min-width="120" />
      <el-table-column prop="realName" label="姓名" min-width="100">
        <template #default="{ row }">{{ row.realName || '-' }}</template>
      </el-table-column>
      <el-table-column prop="email" label="邮箱" min-width="180">
        <template #default="{ row }">{{ row.email || '-' }}</template>
      </el-table-column>
      <el-table-column prop="phone" label="手机号" min-width="130">
        <template #default="{ row }">{{ row.phone || '-' }}</template>
      </el-table-column>
      <el-table-column label="角色" width="100">
        <template #default="{ row }">
          <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'info'" size="small">
            {{ roleLabel(row.role) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="statusType(row.status)" size="small">
            {{ statusLabel(row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button
            link
            type="danger"
            :disabled="row.id === authStore.user?.id"
            @click="handleDelete(row)"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && filteredUsers.length === 0" description="没有匹配的用户" />

    <!-- 新建 / 编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEditing ? '编辑用户' : '新建用户'"
      width="520px"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="登录用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            show-password
            :placeholder="isEditing ? '留空则不修改密码' : '登录密码'"
          />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.realName" placeholder="真实姓名" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" placeholder="邮箱地址" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" placeholder="手机号码" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.role" class="full-width">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="客户" value="CUSTOMER" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" class="full-width">
            <el-option label="激活" value="ACTIVE" />
            <el-option label="禁用" value="DISABLED" />
            <el-option label="锁定" value="LOCKED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="handleSave">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import { userApi, type ManagedUser, type UserPayload, type UserRole, type UserStatus } from '../api/userApi'
import { useAuthStore } from '../stores/authStore'

const authStore = useAuthStore()

const users = ref<ManagedUser[]>([])
const loading = ref(false)
const saving = ref(false)

const keyword = ref('')
const roleFilter = ref<UserRole | ''>('')
const statusFilter = ref<UserStatus | ''>('')

const dialogVisible = ref(false)
const isEditing = ref(false)
const editingId = ref<number | null>(null)
const formRef = ref<FormInstance>()

const form = reactive<UserPayload>({
  username: '',
  password: '',
  realName: '',
  email: '',
  phone: '',
  role: 'CUSTOMER',
  status: 'ACTIVE'
})

const rules = computed<FormRules>(() => ({
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: isEditing.value
    ? []
    : [{ required: true, message: '请输入密码', trigger: 'blur' }]
}))

const filteredUsers = computed(() => {
  const kw = keyword.value.trim().toLowerCase()
  return users.value.filter(u => {
    const matchKw =
      !kw ||
      u.username.toLowerCase().includes(kw) ||
      (u.realName || '').toLowerCase().includes(kw) ||
      (u.email || '').toLowerCase().includes(kw)
    const matchRole = !roleFilter.value || u.role === roleFilter.value
    const matchStatus = !statusFilter.value || u.status === statusFilter.value
    return matchKw && matchRole && matchStatus
  })
})

onMounted(loadUsers)

async function loadUsers() {
  loading.value = true
  try {
    const res = await userApi.getUsers()
    users.value = res.data
  } catch (e) {
    ElMessage.error('获取用户列表失败')
  } finally {
    loading.value = false
  }
}

function resetForm() {
  form.username = ''
  form.password = ''
  form.realName = ''
  form.email = ''
  form.phone = ''
  form.role = 'CUSTOMER'
  form.status = 'ACTIVE'
  formRef.value?.clearValidate()
}

function openCreate() {
  isEditing.value = false
  editingId.value = null
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: ManagedUser) {
  isEditing.value = true
  editingId.value = row.id ?? null
  form.username = row.username
  form.password = ''
  form.realName = row.realName || ''
  form.email = row.email || ''
  form.phone = row.phone || ''
  form.role = row.role || 'CUSTOMER'
  form.status = row.status || 'ACTIVE'
  formRef.value?.clearValidate()
  dialogVisible.value = true
}

async function handleSave() {
  if (!formRef.value) return
  await formRef.value.validate(async valid => {
    if (!valid) return
    saving.value = true
    try {
      const payload: UserPayload = {
        username: form.username,
        realName: form.realName,
        email: form.email,
        phone: form.phone,
        role: form.role,
        status: form.status
      }
      if (form.password && form.password.trim()) {
        payload.password = form.password
      }

      if (isEditing.value && editingId.value != null) {
        await userApi.updateUser(editingId.value, payload)
        ElMessage.success('更新成功')
      } else {
        await userApi.createUser(payload)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      await loadUsers()
    } catch (e: any) {
      ElMessage.error(e?.response?.data?.error || '保存失败')
    } finally {
      saving.value = false
    }
  })
}

async function handleDelete(row: ManagedUser) {
  if (row.id == null) return
  try {
    await ElMessageBox.confirm(`确定要删除用户「${row.username}」吗？`, '删除用户', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消'
    })
    await userApi.deleteUser(row.id)
    ElMessage.success('删除成功')
    users.value = users.value.filter(u => u.id !== row.id)
  } catch (e: any) {
    if (e?.response) {
      ElMessage.error(e.response.data?.error || '删除失败')
    }
  }
}

function roleLabel(role?: UserRole) {
  return role === 'ADMIN' ? '管理员' : '客户'
}

function statusLabel(status?: UserStatus) {
  const map: Record<string, string> = { ACTIVE: '激活', DISABLED: '禁用', LOCKED: '锁定' }
  return map[status || 'ACTIVE'] || status || '-'
}

function statusType(status?: UserStatus): 'success' | 'info' | 'warning' {
  if (status === 'DISABLED') return 'info'
  if (status === 'LOCKED') return 'warning'
  return 'success'
}
</script>

<style scoped>
.user-management-page {
  min-height: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  margin: 0;
  font-size: 28px;
  font-weight: 600;
  color: #fff;
}

.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 18px;
  flex-wrap: wrap;
}

.search-input {
  width: 320px;
}

.filter-select {
  width: 140px;
}

.user-table {
  background: transparent;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.user-table :deep(.el-table__inner-wrapper::before) {
  display: none;
}

.user-table :deep(.el-table),
.user-table :deep(.el-table__body-wrapper),
.user-table :deep(.el-table tr),
.user-table :deep(.el-table th.el-table__cell),
.user-table :deep(.el-table td.el-table__cell) {
  background-color: transparent;
}

.user-table :deep(.el-table) {
  --el-table-border-color: rgba(255, 255, 255, 0.08);
  --el-table-bg-color: transparent;
  --el-table-tr-bg-color: transparent;
  --el-table-header-bg-color: transparent;
  --el-table-row-hover-bg-color: rgba(255, 255, 255, 0.06);
  color: rgba(255, 255, 255, 0.78);
}

.user-table :deep(.el-table th.el-table__cell) {
  background-color: rgba(255, 255, 255, 0.04);
  color: rgba(255, 255, 255, 0.55);
  font-weight: 600;
}

.user-table :deep(.el-table td.el-table__cell) {
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

/* 斑马纹：用半透明白色，避免刺眼的纯白 */
.user-table :deep(.el-table__row--striped td.el-table__cell) {
  background-color: rgba(255, 255, 255, 0.03) !important;
}

.user-table :deep(.el-table__body tr:hover > td.el-table__cell) {
  background-color: rgba(255, 255, 255, 0.07) !important;
}

.user-table :deep(.el-table__empty-block) {
  background-color: transparent;
}

.full-width {
  width: 100%;
}
</style>
