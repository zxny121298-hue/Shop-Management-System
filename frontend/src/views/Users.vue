<template>
  <div class="users-container">
    <div class="page-header">
      <h1 class="page-title">用户管理</h1>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加用户
      </el-button>
    </div>

    <el-card shadow="never">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索用户名或邮箱"
          style="width: 300px"
          clearable
          @keyup.enter="handleSearch"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-select v-model="selectedRole" placeholder="选择角色" style="width: 150px" clearable>
          <el-option label="管理员" value="ADMIN" />
          <el-option label="用户" value="USER" />
        </el-select>
        <el-select v-model="selectedStatus" placeholder="选择状态" style="width: 150px" clearable>
          <el-option label="正常" value="ACTIVE" />
          <el-option label="禁用" value="INACTIVE" />
          <el-option label="锁定" value="LOCKED" />
        </el-select>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>
          搜索
        </el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <!-- 表格 -->
      <el-table v-loading="loading" :data="users" style="width: 100%" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="email" label="邮箱" min-width="200" />
        <el-table-column prop="role" label="角色" width="100">
          <template #default="{ row }">
            <el-tag :type="row.role === 'ADMIN' ? 'danger' : 'primary'">
              {{ row.role === 'ADMIN' ? '管理员' : '用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="warning" link size="small" @click="handleResetPassword(row)">
              重置密码
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            :disabled="!!form.id"
          />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="form.role" style="width: 100%">
            <el-option label="管理员" value="ADMIN" />
            <el-option label="用户" value="USER" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="正常" value="ACTIVE" />
            <el-option label="禁用" value="INACTIVE" />
            <el-option label="锁定" value="LOCKED" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 重置密码对话框 -->
    <el-dialog v-model="passwordDialogVisible" title="重置密码" width="400px">
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="100px">
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            placeholder="请输入新密码"
            show-password
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmPassword">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
  import { ref, onMounted } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { Plus, Search } from '@element-plus/icons-vue'
  import {
    getUsers,
    createUser,
    updateUser,
    deleteUser,
    resetUserPassword,
  } from '@/api/user'
  import type { UserInfo, PageResult, UserQueryParams, CreateUserParams } from '@/types'

  const loading = ref(false)
  const users = ref<UserInfo[]>([])
  const searchKeyword = ref('')
  const selectedRole = ref('')
  const selectedStatus = ref('')
  const currentPage = ref(1)
  const pageSize = ref(10)
  const total = ref(0)

  const dialogVisible = ref(false)
  const dialogTitle = ref('添加用户')
  const formRef = ref()
  const form = ref({
    id: null as number | null,
    username: '',
    email: '',
    password: '',
    role: 'USER',
    status: 'ACTIVE',
  })

  const passwordDialogVisible = ref(false)
  const passwordFormRef = ref()
  const passwordForm = ref({
    userId: null as number | null,
    newPassword: '',
  })

  const rules = {
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    email: [
      { required: true, message: '请输入邮箱', trigger: 'blur' },
      { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
    ],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  }

  const passwordRules = {
    newPassword: [
      { required: true, message: '请输入新密码', trigger: 'blur' },
      { min: 6, max: 30, message: '密码长度在 6 到 30 个字符', trigger: 'blur' },
    ],
  }

  const fetchUsers = async () => {
    loading.value = true
    try {
      const params: UserQueryParams = {
        page: currentPage.value,
        pageSize: pageSize.value,
        keyword: searchKeyword.value || undefined,
        role: selectedRole.value || undefined,
        status: selectedStatus.value || undefined,
      }
      const res = await getUsers(params)
      const data: PageResult<UserInfo> = res.data.data
      users.value = data.list
      total.value = data.total
    } catch (error: any) {
      ElMessage.error(error.message || '获取用户列表失败')
    } finally {
      loading.value = false
    }
  }

  const handleSearch = () => {
    currentPage.value = 1
    fetchUsers()
  }

  const handleReset = () => {
    searchKeyword.value = ''
    selectedRole.value = ''
    selectedStatus.value = ''
    currentPage.value = 1
    fetchUsers()
  }

  const handleAdd = () => {
    dialogTitle.value = '添加用户'
    form.value = {
      id: null,
      username: '',
      email: '',
      password: '',
      role: 'USER',
      status: 'ACTIVE',
    }
    dialogVisible.value = true
  }

  const handleEdit = (row: UserInfo) => {
    dialogTitle.value = '编辑用户'
    form.value = {
      id: row.id,
      username: row.username,
      email: row.email,
      password: '',
      role: row.role,
      status: row.status as any,
    }
    dialogVisible.value = true
  }

  const handleResetPassword = (row: UserInfo) => {
    passwordForm.value = {
      userId: row.id!,
      newPassword: '',
    }
    passwordDialogVisible.value = true
  }

  const handleDelete = async (row: UserInfo) => {
    try {
      await ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
        type: 'warning',
      })
      await deleteUser(row.id!)
      ElMessage.success('删除成功')
      fetchUsers()
    } catch (error: any) {
      if (error !== 'cancel') {
        ElMessage.error(error.message || '删除失败')
      }
    }
  }

  const handleSubmit = async () => {
    if (!formRef.value) return
    await formRef.value.validate(async (valid: boolean) => {
      if (!valid) return
      try {
        if (form.value.id) {
          await updateUser(form.value.id, {
            email: form.value.email,
            role: form.value.role,
            status: form.value.status,
          })
          ElMessage.success('更新成功')
        } else {
          const createData: CreateUserParams = {
            username: form.value.username,
            email: form.value.email,
            password: form.value.password,
            role: form.value.role,
          }
          await createUser(createData)
          ElMessage.success('创建成功')
        }
        dialogVisible.value = false
        fetchUsers()
      } catch (error: any) {
        ElMessage.error(error.message || '操作失败')
      }
    })
  }

  const handleConfirmPassword = async () => {
    if (!passwordFormRef.value) return
    await passwordFormRef.value.validate(async (valid: boolean) => {
      if (!valid) return
      try {
        await resetUserPassword(passwordForm.value.userId!, passwordForm.value.newPassword)
        ElMessage.success('密码重置成功')
        passwordDialogVisible.value = false
      } catch (error: any) {
        ElMessage.error(error.message || '重置失败')
      }
    })
  }

  const handleDialogClose = () => {
    formRef.value?.resetFields()
  }

  const handleSizeChange = () => {
    fetchUsers()
  }

  const handlePageChange = () => {
    fetchUsers()
  }

  const getStatusType = (status: string) => {
    const types: Record<string, string> = {
      ACTIVE: 'success',
      INACTIVE: 'info',
      LOCKED: 'danger',
    }
    return types[status] || 'info'
  }

  const getStatusText = (status: string) => {
    const texts: Record<string, string> = {
      ACTIVE: '正常',
      INACTIVE: '禁用',
      LOCKED: '锁定',
    }
    return texts[status] || status
  }

  const formatDate = (date: string) => {
    if (!date) return '-'
    return new Date(date).toLocaleString('zh-CN')
  }

  onMounted(() => {
    fetchUsers()
  })
</script>

<style lang="scss" scoped>
  .users-container {
    max-width: 1600px;
    margin: 0 auto;
  }

  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 24px;
  }

  .page-title {
    font-size: 24px;
    font-weight: 600;
    color: #18181b;
    margin: 0;
  }

  .search-bar {
    display: flex;
    gap: 12px;
    margin-bottom: 16px;
  }

  .pagination-wrapper {
    display: flex;
    justify-content: flex-end;
    margin-top: 16px;
  }
</style>
