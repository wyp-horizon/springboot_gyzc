<template>
  <div class="verify">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>实名认证审核</span>
          <div>
            <el-select v-model="status" placeholder="审核状态" style="width: 150px; margin-right: 10px">
              <el-option label="全部" value="" />
              <el-option label="待审核" value="pending" />
              <el-option label="已通过" value="approved" />
              <el-option label="已拒绝" value="rejected" />
            </el-select>
            <el-button type="primary" @click="loadData">查询</el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="idCard" label="身份证号" width="180" />
        <el-table-column label="身份证照片" width="200">
          <template #default="{ row }">
            <div style="display: flex; gap: 5px;">
              <el-image 
                v-if="row.idCardFront" 
                style="width: 80px; height: 50px" 
                :src="row.idCardFront" 
                fit="cover" 
                :preview-src-list="[row.idCardFront, row.idCardBack].filter(img => img)"
              />
              <el-image 
                v-if="row.idCardBack" 
                style="width: 80px; height: 50px" 
                :src="row.idCardBack" 
                fit="cover" 
                :preview-src-list="[row.idCardFront, row.idCardBack].filter(img => img)"
              />
            </div>
            <span v-if="!row.idCardFront && !row.idCardBack">暂无照片</span>
          </template>
        </el-table-column>
        <el-table-column prop="verifyStatus" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.verifyStatus)">{{ getStatusText(row.verifyStatus) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看详情</el-button>
            <el-button v-if="row.verifyStatus === 'pending'" type="success" link @click="handleApprove(row)">通过</el-button>
            <el-button v-if="row.verifyStatus === 'pending'" type="danger" link @click="handleReject(row)">拒绝</el-button>
            <el-button v-if="row.verifyStatus === 'approved'" type="warning" link @click="handleResetVerify(row)">重新审核</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="loadData"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <el-dialog v-model="detailVisible" title="实名认证详情" width="700px">
      <div v-if="currentUser">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="用户名">{{ currentUser.username }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ currentUser.nickname || '-' }}</el-descriptions-item>
          <el-descriptions-item label="真实姓名">{{ currentUser.realName }}</el-descriptions-item>
          <el-descriptions-item label="身份证号">{{ currentUser.idCard }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ currentUser.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ currentUser.email || '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(currentUser.verifyStatus)">{{ getStatusText(currentUser.verifyStatus) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ currentUser.createTime }}</el-descriptions-item>
          <el-descriptions-item label="审核时间" :span="2">{{ currentUser.verifyTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核意见" :span="2">{{ currentUser.verifyOpinion || '-' }}</el-descriptions-item>
        </el-descriptions>

        <!-- 身份证照片展示 -->
        <el-divider content-position="left">身份证照片</el-divider>
        <div style="display: flex; gap: 30px; margin-bottom: 20px;">
          <div>
            <h4 style="margin-bottom: 10px;">身份证正面</h4>
            <el-image 
              v-if="currentUser.idCardFront" 
              :src="currentUser.idCardFront" 
              style="width: 300px; height: 200px;"
              fit="cover"
              :preview-src-list="[currentUser.idCardFront, currentUser.idCardBack].filter(img => img)"
            />
            <el-empty v-else description="暂无照片" :image-size="80" />
          </div>
          <div>
            <h4 style="margin-bottom: 10px;">身份证反面</h4>
            <el-image 
              v-if="currentUser.idCardBack" 
              :src="currentUser.idCardBack" 
              style="width: 300px; height: 200px;"
              fit="cover"
              :preview-src-list="[currentUser.idCardFront, currentUser.idCardBack].filter(img => img)"
            />
            <el-empty v-else description="暂无照片" :image-size="80" />
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getVerifyList, approveVerify, rejectVerify, resetVerify } from '@/api'

const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const status = ref('')
const detailVisible = ref(false)
const currentUser = ref(null)

const getStatusType = (status) => {
  const map = { 'pending': 'warning', 'approved': 'success', 'rejected': 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { 'pending': '待审核', 'approved': '已通过', 'rejected': '已拒绝' }
  return map[status] || status
}

const loadData = async () => {
  try {
    const res = await getVerifyList({ page: page.value, pageSize: pageSize.value, status: status.value })
    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  }
}

const handleView = (row) => {
  currentUser.value = row
  detailVisible.value = true
}

const handleApprove = async (row) => {
  try {
    await ElMessageBox.confirm('确定要通过该用户的实名认证吗?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'success'
    })
    const res = await approveVerify(row.id)
    if (res.code === 200) {
      ElMessage.success('审核通过')
      loadData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核失败:', error)
      ElMessage.error('审核失败')
    }
  }
}

const handleReject = async (row) => {
  try {
    const { value } = await ElMessageBox.prompt('请输入拒绝原因', '拒绝认证', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      inputPattern: /\S+/,
      inputErrorMessage: '拒绝原因不能为空'
    })
    const res = await rejectVerify(row.id, { opinion: value })
    if (res.code === 200) {
      ElMessage.success('已拒绝')
      loadData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('拒绝失败:', error)
      ElMessage.error('拒绝失败')
    }
  }
}

const handleResetVerify = async (row) => {
  try {
    await ElMessageBox.confirm('确定要将该用户的认证状态重置为待审核吗?', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    const res = await resetVerify(row.id)
    if (res.code === 200) {
      ElMessage.success('已重置为待审核')
      loadData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('重置失败:', error)
      ElMessage.error('重置失败')
    }
  }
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