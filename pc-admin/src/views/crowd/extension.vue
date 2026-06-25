<template>
  <div class="extension">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>项目延期审核</span>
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
        <el-table-column prop="projectId" label="项目ID" width="100" />
        <el-table-column prop="userId" label="申请人ID" width="100" />
        <el-table-column prop="extensionDays" label="延期天数" width="100">
          <template #default="{ row }">
            <span>{{ row.extensionDays }}天</span>
          </template>
        </el-table-column>
        <el-table-column prop="reason" label="延期原因" min-width="200" show-overflow-tooltip />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="auditOpinion" label="审核意见" min-width="150" show-overflow-tooltip />
        <el-table-column prop="createTime" label="申请时间" width="180" />
        <el-table-column prop="auditTime" label="审核时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'pending'" type="success" link @click="handleApprove(row)">通过</el-button>
            <el-button v-if="row.status === 'pending'" type="danger" link @click="handleReject(row)">拒绝</el-button>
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

    <el-dialog v-model="detailVisible" title="延期申请详情" width="600px">
      <el-descriptions v-if="currentExtension" :column="1" border>
        <el-descriptions-item label="申请ID">{{ currentExtension.id }}</el-descriptions-item>
        <el-descriptions-item label="项目ID">{{ currentExtension.projectId }}</el-descriptions-item>
        <el-descriptions-item label="申请人ID">{{ currentExtension.userId }}</el-descriptions-item>
        <el-descriptions-item label="延期天数">{{ currentExtension.extensionDays }}天</el-descriptions-item>
        <el-descriptions-item label="延期原因">{{ currentExtension.reason }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(currentExtension.status)">{{ getStatusLabel(currentExtension.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="审核意见">{{ currentExtension.auditOpinion || '-' }}</el-descriptions-item>
        <el-descriptions-item label="审核时间">{{ currentExtension.auditTime || '-' }}</el-descriptions-item>
        <el-descriptions-item label="申请时间">{{ currentExtension.createTime }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getExtensionList, auditExtension, getExtensionById } from '@/api/index'

const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const status = ref('')
const detailVisible = ref(false)
const currentExtension = ref(null)

const getStatusType = (status) => {
  const map = { 'pending': 'warning', 'approved': 'success', 'rejected': 'danger' }
  return map[status] || 'info'
}

const getStatusLabel = (status) => {
  const map = { 'pending': '待审核', 'approved': '已通过', 'rejected': '已拒绝' }
  return map[status] || status
}

const loadData = async () => {
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value
    }
    if (status.value) {
      params.status = status.value
    }
    const res = await getExtensionList(params)
    if (res.data) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  }
}

const handleDetail = async (row) => {
  try {
    const res = await getExtensionById(row.id)
    if (res.data) {
      currentExtension.value = res.data
      detailVisible.value = true
    }
  } catch (error) {
    console.error('获取详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

const handleApprove = (row) => {
  ElMessageBox.confirm('确定要通过该延期申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      await auditExtension({
        id: row.id,
        status: 'approved',
        opinion: '审核通过'
      })
      ElMessage.success('审核通过')
      loadData()
    } catch (error) {
      console.error('审核失败:', error)
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleReject = (row) => {
  ElMessageBox.prompt('请输入拒绝原因', '拒绝申请', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /\S+/,
    inputErrorMessage: '拒绝原因不能为空'
  }).then(async ({ value }) => {
    try {
      await auditExtension({
        id: row.id,
        status: 'rejected',
        opinion: value
      })
      ElMessage.success('已拒绝，原因：' + value)
      loadData()
    } catch (error) {
      console.error('操作失败:', error)
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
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
