<template>
  <div class="project-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>众筹项目管理</span>
          <div>
            <el-select v-model="statusFilter" placeholder="状态筛选" style="width: 150px; margin-right: 10px" clearable>
              <el-option label="全部" value="" />
              <el-option label="待审核" value="pending" />
              <el-option label="已通过" value="approved" />
              <el-option label="筹款中" value="fundraising" />
              <el-option label="已结束" value="ended" />
            </el-select>
          </div>
        </div>
      </template>
      <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="title" label="项目标题" />
        <el-table-column prop="category" label="分类" width="100">
          <template #default="{ row }">
            {{ getCategoryText(row.category) }}
          </template>
        </el-table-column>
        <el-table-column label="目标金额" width="120">
          <template #default="{ row }">
            ¥{{ formatAmount(row.targetAmount) }}
          </template>
        </el-table-column>
        <el-table-column label="已筹金额" width="120">
          <template #default="{ row }">
            ¥{{ formatAmount(row.currentAmount) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250">
          <template #default="{ row }">
            <el-button size="small" @click="handleDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'pending'" size="small" type="primary" @click="handleAudit(row)">审核</el-button>
            <el-button size="small" type="warning" @click="handleEdit(row)">编辑</el-button>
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

    <el-dialog v-model="auditDialogVisible" title="项目审核" width="500px">
      <el-form :model="auditForm" label-width="100px">
        <el-form-item label="审核结果">
          <el-radio-group v-model="auditForm.status">
            <el-radio label="approved">通过</el-radio>
            <el-radio label="rejected">驳回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核意见">
          <el-input v-model="auditForm.auditOpinion" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAuditSubmit">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="detailDialogVisible" title="项目详情" width="900px">
      <div v-loading="detailLoading" v-if="currentProject">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="项目标题" :span="2">{{ currentProject.title }}</el-descriptions-item>
          <el-descriptions-item label="分类">{{ getCategoryText(currentProject.category) }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(currentProject.status)">{{ getStatusText(currentProject.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="目标金额">¥{{ formatAmount(currentProject.targetAmount) }}</el-descriptions-item>
          <el-descriptions-item label="已筹金额">¥{{ formatAmount(currentProject.currentAmount) }}</el-descriptions-item>
          <el-descriptions-item label="筹款天数">{{ currentProject.days }}</el-descriptions-item>
          <el-descriptions-item label="捐赠人数">{{ currentProject.donorCount }}</el-descriptions-item>
          <el-descriptions-item label="受益人姓名">{{ currentProject.beneficiaryName || '-' }}</el-descriptions-item>
          <el-descriptions-item label="受益人关系">{{ currentProject.beneficiaryRelation || '-' }}</el-descriptions-item>
          <el-descriptions-item label="省份">{{ currentProject.province || '-' }}</el-descriptions-item>
          <el-descriptions-item label="城市">{{ currentProject.city || '-' }}</el-descriptions-item>
          <el-descriptions-item label="区县">{{ currentProject.district || '-' }}</el-descriptions-item>
          <el-descriptions-item label="详细地址" :span="2">{{ currentProject.address || '-' }}</el-descriptions-item>
          <el-descriptions-item label="是否推荐">
            <el-tag :type="currentProject.isRecommend ? 'success' : 'info'">{{ currentProject.isRecommend ? '是' : '否' }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="是否急需">
            <el-tag :type="currentProject.isUrgent ? 'danger' : 'info'">{{ currentProject.isUrgent ? '是' : '否' }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="浏览量">{{ currentProject.viewCount }}</el-descriptions-item>
          <el-descriptions-item label="分享量">{{ currentProject.shareCount }}</el-descriptions-item>
          <el-descriptions-item label="点赞量">{{ currentProject.likeCount }}</el-descriptions-item>
          <el-descriptions-item label="审核意见" :span="2">{{ currentProject.auditOpinion || '-' }}</el-descriptions-item>
          <el-descriptions-item label="审核时间" :span="2">{{ currentProject.auditTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="项目描述" :span="2">{{ currentProject.description }}</el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">{{ currentProject.createTime }}</el-descriptions-item>
        </el-descriptions>
        
        <el-divider>项目图片</el-divider>
        <div style="margin-bottom: 20px;">
          <div v-if="currentProject.coverImage" style="margin-bottom: 10px;">
            <h4 style="margin-bottom: 5px;">封面图片</h4>
            <img :src="currentProject.coverImage" style="max-width: 100%; max-height: 300px; border-radius: 8px;" />
          </div>
        </div>
        
        <el-divider>证明材料</el-divider>
        <div style="margin-bottom: 20px;">
          <div v-if="currentProject.idCardFront" style="margin-bottom: 10px;">
            <h4 style="margin-bottom: 5px;">身份证正面</h4>
            <img :src="currentProject.idCardFront" style="max-width: 100%; max-height: 300px; border-radius: 8px;" />
          </div>
          <div v-if="currentProject.idCardBack" style="margin-bottom: 10px;">
            <h4 style="margin-bottom: 5px;">身份证反面</h4>
            <img :src="currentProject.idCardBack" style="max-width: 100%; max-height: 300px; border-radius: 8px;" />
          </div>
          <div v-if="currentProject.medicalCertificate" style="margin-bottom: 10px;">
            <h4 style="margin-bottom: 5px;">医疗证明</h4>
            <img :src="currentProject.medicalCertificate" style="max-width: 100%; max-height: 300px; border-radius: 8px;" />
          </div>
          <div v-if="currentProject.povertyCertificate">
            <h4 style="margin-bottom: 5px;">贫困证明</h4>
            <img :src="currentProject.povertyCertificate" style="max-width: 100%; max-height: 300px; border-radius: 8px;" />
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editDialogVisible" title="编辑项目" width="600px">
      <el-form :model="editForm" label-width="100px">
        <el-form-item label="项目标题">
          <el-input v-model="editForm.title" />
        </el-form-item>
        <el-form-item label="分类">
          <el-input v-model="editForm.category" />
        </el-form-item>
        <el-form-item label="目标金额">
          <el-input-number v-model="editForm.targetAmount" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="项目描述">
          <el-input v-model="editForm.description" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editForm.status">
            <el-option label="待审核" value="pending" />
            <el-option label="已通过" value="approved" />
            <el-option label="筹款中" value="fundraising" />
            <el-option label="已结束" value="ended" />
            <el-option label="已驳回" value="rejected" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEditSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProjectList, getProjectById, updateProject, auditProject } from '@/api/index'

const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const statusFilter = ref('')
const auditDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const editDialogVisible = ref(false)
const currentProject = ref(null)
const detailLoading = ref(false)
const auditForm = ref({
  id: null,
  status: 'approved',
  auditOpinion: ''
})
const editForm = ref({
  id: null,
  title: '',
  category: '',
  targetAmount: 0,
  description: '',
  status: ''
})

const loadData = async () => {
  try {
    const params = { page: page.value, pageSize: pageSize.value, isAdmin: 'true' }
    if (statusFilter.value) {
      params.status = statusFilter.value
    }
    const res = await getProjectList(params)
    if (res.data) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载项目数据失败:', error)
    ElMessage.error('加载数据失败')
  }
}

const formatAmount = (amount) => {
  if (!amount) return '0'
  return Number(amount).toLocaleString()
}

const getStatusType = (status) => {
  const map = { pending: 'warning', approved: 'success', fundraising: 'primary', ended: 'info', rejected: 'danger' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { pending: '待审核', approved: '已通过', fundraising: '筹款中', ended: '已结束', rejected: '已驳回' }
  return map[status] || status
}

const getCategoryText = (category) => {
  const map = { disease: '医疗救助', poverty: '扶贫助困', disaster: '灾害救援', education: '教育救助', elderly: '养老救助', other: '其他' }
  return map[category] || category
}

const handleDetail = async (row) => {
  try {
    detailLoading.value = true
    const res = await getProjectById(row.id)
    if (res.data) {
      currentProject.value = res.data
      detailDialogVisible.value = true
    }
  } catch (error) {
    console.error('获取详情失败:', error)
    ElMessage.error('获取详情失败')
  } finally {
    detailLoading.value = false
  }
}

const handleAudit = (row) => {
  auditForm.value = {
    id: row.id,
    status: 'approved',
    auditOpinion: ''
  }
  auditDialogVisible.value = true
}

const handleAuditSubmit = async () => {
  try {
    await auditProject(auditForm.value)
    ElMessage.success('审核成功')
    auditDialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('审核失败:', error)
    ElMessage.error('审核失败')
  }
}

const handleEdit = async (row) => {
  try {
    const res = await getProjectById(row.id)
    if (res.data) {
      editForm.value = { ...res.data }
      editDialogVisible.value = true
    }
  } catch (error) {
    console.error('获取项目详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

const handleEditSubmit = async () => {
  try {
    await updateProject(editForm.value)
    ElMessage.success('更新成功')
    editDialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('更新失败:', error)
    ElMessage.error('更新失败')
  }
}

watch(statusFilter, () => {
  page.value = 1
  loadData()
})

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
