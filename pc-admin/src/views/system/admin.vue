<template>
  <div class="admin">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>管理员管理</span>
          <el-button v-if="canAccessAdminManage" type="primary" @click="handleAdd">添加管理员</el-button>
        </div>
      </template>
      <el-table :data="tableData" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="150" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" />
        <el-table-column label="角色" width="150">
          <template #default="{ row }">
            <el-tag :type="getRoleTagType(row.roleType)">
              {{ getRoleName(row.roleType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button 
              type="primary" 
              link 
              @click="handleEdit(row)"
              :disabled="!canEditAdmin(row)"
            >
              编辑
            </el-button>
            <el-button 
              type="info" 
              link 
              @click="handleChangePwd(row)"
              :disabled="!canEditAdmin(row)"
            >
              修改密码
            </el-button>
            <el-button 
              type="warning" 
              link 
              @click="handleResetPwd(row)"
              :disabled="!canEditAdmin(row)"
            >
              重置密码
            </el-button>
            <el-button 
              type="danger" 
              link 
              @click="handleDelete(row)" 
              :disabled="!canDeleteAdmin(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 20px; justify-content: flex-end"
        @current-change="loadData"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="form.username" :disabled="form.id !== null" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.roleType" placeholder="请选择角色">
            <el-option v-if="form.id && form.roleType === 1 && isSuperAdmin()" label="超级管理员" :value="1" />
            <el-option label="管理员" :value="2" />
            <el-option label="审核员" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="pwdDialogVisible" title="修改密码" width="500px">
      <el-form :model="pwdForm" label-width="100px">
        <el-form-item label="原密码">
          <el-input v-model="pwdForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="pwdForm.newPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePwdSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminList, getAdminById, createAdmin, updateAdmin, deleteAdmin, resetAdminPassword, changeAdminPassword } from '@/api/index'
import { useUserStore } from '@/store'

const userStore = useUserStore()

const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('添加管理员')
const pwdDialogVisible = ref(false)
const form = ref({
  id: null,
  username: '',
  nickname: '',
  phone: '',
  email: '',
  roleType: 2,
  status: 1
})
const pwdForm = ref({
  id: null,
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const isSuperAdmin = computed(() => userStore.isSuperAdmin())
const canAccessAdminManage = computed(() => userStore.canAccessAdminManage())

const canEditAdmin = (row) => {
  if (!isSuperAdmin.value) {
    return false
  }
  return true
}

const canDeleteAdmin = (row) => {
  if (!isSuperAdmin.value) {
    return false
  }
  if (row.id === 1) {
    return false
  }
  return true
}

const getRoleName = (roleType) => {
  const roleMap = {
    1: '超级管理员',
    2: '管理员',
    3: '审核员'
  }
  return roleMap[roleType] || '未知'
}

const getRoleTagType = (roleType) => {
  const tagTypeMap = {
    1: 'danger',
    2: 'primary',
    3: 'success'
  }
  return tagTypeMap[roleType] || 'info'
}

const loadData = async () => {
  try {
    const res = await getAdminList({ page: page.value, pageSize: pageSize.value })
    if (res.data) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载管理员数据失败:', error)
    ElMessage.error('加载数据失败')
  }
}

const handleAdd = () => {
  if (!canAccessAdminManage.value) {
    ElMessage.error('只有超级管理员可以添加管理员')
    return
  }
  dialogTitle.value = '添加管理员'
  form.value = {
    id: null,
    username: '',
    nickname: '',
    phone: '',
    email: '',
    roleType: 2,
    status: 1
  }
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  if (!canEditAdmin(row)) {
    ElMessage.error('只有超级管理员可以编辑管理员')
    return
  }
  dialogTitle.value = '编辑管理员'
  try {
    const res = await getAdminById(row.id)
    if (res.data) {
      form.value = { ...res.data }
      dialogVisible.value = true
    }
  } catch (error) {
    console.error('获取管理员详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

const handleSubmit = async () => {
  try {
    if (form.value.id) {
      await updateAdmin(form.value)
      ElMessage.success('更新成功')
    } else {
      await createAdmin(form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error('操作失败')
  }
}

const handleChangePwd = (row) => {
  if (!canEditAdmin(row)) {
    ElMessage.error('只有超级管理员可以修改密码')
    return
  }
  pwdForm.value = {
    id: row.id,
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
  pwdDialogVisible.value = true
}

const handlePwdSubmit = async () => {
  if (!pwdForm.value.oldPassword) {
    ElMessage.error('请输入原密码')
    return
  }
  if (!pwdForm.value.newPassword) {
    ElMessage.error('请输入新密码')
    return
  }
  if (pwdForm.value.newPassword !== pwdForm.value.confirmPassword) {
    ElMessage.error('两次输入的密码不一致')
    return
  }
  try {
    await changeAdminPassword(pwdForm.value)
    ElMessage.success('密码修改成功')
    pwdDialogVisible.value = false
  } catch (error) {
    console.error('修改密码失败:', error)
    ElMessage.error(error.message || '修改密码失败')
  }
}

const handleResetPwd = (row) => {
  if (!canEditAdmin(row)) {
    ElMessage.error('只有超级管理员可以重置密码')
    return
  }
  ElMessageBox.confirm('确定要重置该管理员的密码吗?重置后密码为: admin123', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await resetAdminPassword(row.id)
      ElMessage.success('密码已重置为: admin123')
    } catch (error) {
      console.error('重置密码失败:', error)
      ElMessage.error('重置密码失败')
    }
  })
}

const handleDelete = (row) => {
  if (!canDeleteAdmin(row)) {
    ElMessage.error('只有超级管理员可以删除管理员，且不能删除默认超级管理员')
    return
  }
  ElMessageBox.confirm('确定要删除该管理员吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteAdmin(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  })
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>