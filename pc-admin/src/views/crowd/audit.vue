<template>
  <div class="audit">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>众筹项目审核</span>
        </div>
      </template>
      <el-table :data="tableData" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="封面" width="100">
          <template #default="{ row }">
            <el-image style="width: 60px; height: 60px" :src="row.coverImage" fit="cover" />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="项目标题" min-width="200" />
        <el-table-column prop="userId" label="发起人ID" width="120" />
        <el-table-column prop="category" label="分类" width="100">
          <template #default="{ row }">
            {{ getCategoryLabel(row.category) }}
          </template>
        </el-table-column>
        <el-table-column prop="targetAmount" label="目标金额" width="120">
          <template #default="{ row }">
            ¥{{ row.targetAmount }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="截止日期" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="180" />
        <el-table-column label="操作" width="450" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button v-if="row.status === 'pending'" type="success" link @click="handleApprove(row)">通过</el-button>
            <el-button v-if="row.status === 'pending'" type="danger" link @click="handleReject(row)">拒绝</el-button>
            <el-button v-if="row.status === 'fundraising'" type="warning" link @click="handleEnd(row)">结束</el-button>
            <el-button v-if="row.status === 'approved' || row.status === 'fundraising'" type="warning" link @click="handleRetreat(row)">退回</el-button>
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

    <el-dialog v-model="detailVisible" title="项目详情" width="1000px">
      <div v-if="currentProject">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="项目标题">{{ currentProject.title }}</el-descriptions-item>
          <el-descriptions-item label="项目分类">{{ getCategoryLabel(currentProject.category) }}</el-descriptions-item>
          <el-descriptions-item label="发起人ID">{{ currentProject.userId }}</el-descriptions-item>
          <el-descriptions-item label="目标金额">¥{{ currentProject.targetAmount }}</el-descriptions-item>
          <el-descriptions-item label="当前金额">¥{{ currentProject.currentAmount }}</el-descriptions-item>
          <el-descriptions-item label="捐款人数">{{ currentProject.donorCount }}</el-descriptions-item>
          <el-descriptions-item label="受益人">{{ currentProject.beneficiaryName }}</el-descriptions-item>
          <el-descriptions-item label="关系">{{ currentProject.beneficiaryRelation }}</el-descriptions-item>
          <el-descriptions-item label="地区">{{ currentProject.province }} {{ currentProject.city }} {{ currentProject.district }}</el-descriptions-item>
          <el-descriptions-item label="详细地址">{{ currentProject.address || '-' }}</el-descriptions-item>
          <el-descriptions-item label="筹款天数">{{ currentProject.days }}天</el-descriptions-item>
          <el-descriptions-item label="截止时间">{{ currentProject.endTime }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(currentProject.status)">{{ getStatusLabel(currentProject.status) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="审核时间">{{ currentProject.auditTime || '-' }}</el-descriptions-item>
          <el-descriptions-item label="项目描述" :span="2">{{ currentProject.description }}</el-descriptions-item>
        </el-descriptions>

        <!-- 图片展示区域 -->
        <el-divider content-position="left">项目图片</el-divider>
        <div style="margin-bottom: 20px;">
          <h4 style="margin-bottom: 10px;">封面图</h4>
          <el-image 
            v-if="currentProject.coverImage" 
            :src="currentProject.coverImage" 
            style="width: 200px; height: 200px;"
            fit="cover"
            preview-src-list="[currentProject.coverImage]"
          />
          <el-empty v-else description="暂无封面图" :image-size="50" />
        </div>
        
        <div v-if="currentProject.images" style="margin-bottom: 20px;">
          <h4 style="margin-bottom: 10px;">项目图片</h4>
          <div style="display: flex; flex-wrap: wrap; gap: 10px;">
            <el-image 
              v-for="(img, index) in JSON.parse(currentProject.images)" 
              :key="index"
              :src="img" 
              style="width: 120px; height: 120px;"
              fit="cover"
              :preview-src-list="JSON.parse(currentProject.images)"
            />
          </div>
        </div>

        <!-- 证明材料 -->
        <el-divider content-position="left">证明材料</el-divider>
        <div style="margin-bottom: 20px;">
          <!-- 展示所有材料 -->
          <div v-for="(material, index) in parseAllMaterials(currentProject)" :key="'material-' + index" style="margin-bottom: 20px;">
            <h4 style="margin-bottom: 10px;">
              {{ material.name }}
              <el-tag v-if="material.type === 'required'" type="danger" size="small" style="margin-left: 10px;">必选</el-tag>
              <el-tag v-else type="info" size="small" style="margin-left: 10px;">可选</el-tag>
            </h4>
            <el-image 
              v-if="material.image" 
              :src="material.image" 
              style="width: 200px; height: 200px;"
              fit="cover"
              :preview-src-list="[material.image]"
            />
            <span v-else style="color: #909399;">-</span>
          </div>
          
          <!-- 兼容旧数据：如果 otherMaterials 是简单URL数组或没有数据，回退到旧方式 -->
          <template v-if="parseAllMaterials(currentProject).length === 0">
            <div v-for="(materialName, index) in getCategoryMaterials(currentProject.category).required" :key="'old-required-' + index" style="margin-bottom: 20px;">
              <h4 style="margin-bottom: 10px;">{{ materialName }}</h4>
              <el-image 
                v-if="getRequiredMaterialImage(currentProject, index)" 
                :src="getRequiredMaterialImage(currentProject, index)" 
                style="width: 200px; height: 200px;"
                fit="cover"
                :preview-src-list="[getRequiredMaterialImage(currentProject, index)]"
              />
              <span v-else style="color: #909399;">-</span>
            </div>
            
            <!-- 其他材料 -->
            <div v-if="currentProject.otherMaterials && parseOtherMaterials(currentProject.otherMaterials).length > 0">
              <h4 style="margin-bottom: 10px;">其他材料</h4>
              <div style="display: flex; flex-wrap: wrap; gap: 10px;">
                <el-image 
                  v-for="(img, index) in parseOtherMaterials(currentProject.otherMaterials)" 
                  :key="'old-optional-' + index"
                  :src="img" 
                  style="width: 120px; height: 120px;"
                  fit="cover"
                  :preview-src-list="parseOtherMaterials(currentProject.otherMaterials)"
                />
              </div>
            </div>
          </template>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getProjectList, getProjectById, auditProject, updateProject } from '@/api/index'

const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailVisible = ref(false)
const currentProject = ref(null)

const categoryMaterials = {
  disease: {
    name: '医疗救助',
    required: ['医院出具的疾病诊断证明书照片', '住院/手术通知书照片'],
    optional: ['医院收费票据', '医保结算单']
  },
  poverty: {
    name: '扶贫助困',
    required: ['低保证/特困人员救助供养证照片', '村委会/居委会开具的贫困证明照片'],
    optional: ['家庭收入证明', '建档立卡贫困户证明']
  },
  disaster: {
    name: '灾害救援',
    required: ['当地政府/村委会出具的受灾证明', '现场受灾照片（房屋损毁、财产损失）'],
    optional: ['受灾现场的新闻报道截图']
  },
  education: {
    name: '教育救助',
    required: ['录取通知书/学生证照片', '学校出具的学费缴纳通知单', '家庭贫困证明'],
    optional: ['学生在校表现证明']
  },
  elderly: {
    name: '养老救助',
    required: ['老人身份证照片', '养老院出具的入住/护理费用通知单', '无子女/失独证明（如适用）'],
    optional: ['社区开具的独居/困难老人证明']
  },
  other: {
    name: '其他',
    required: ['项目相关证明材料1'],
    optional: ['项目相关证明材料2']
  }
}

const getCategoryLabel = (category) => {
    const map = { 'disease': '医疗救助', 'poverty': '扶贫助困', 'disaster': '灾害救援', 'education': '教育救助', 'elderly': '养老救助', 'other': '其他' }
    return map[category] || category
}

const getCategoryMaterials = (category) => {
  return categoryMaterials[category] || categoryMaterials['other']
}

const getStatusLabel = (status) => {
  const map = { 'pending': '待审核', 'approved': '已通过', 'rejected': '已拒绝', 'fundraising': '筹款中', 'ended': '已结束' }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = { 'pending': 'warning', 'approved': 'success', 'rejected': 'danger', 'fundraising': 'primary', 'ended': 'info' }
  return map[status] || 'info'
}

const parseAllMaterials = (project) => {
  if (!project || !project.otherMaterials) return []
  try {
    const parsed = JSON.parse(project.otherMaterials)
    // 检查是否是新格式：[{name, image, type}]
    if (Array.isArray(parsed) && parsed.length > 0) {
      const firstItem = parsed[0]
      if (typeof firstItem === 'object' && firstItem.name && firstItem.image) {
        return parsed
      }
    }
    return []
  } catch (e) {
    console.error('解析 allMaterials 失败:', e)
    return []
  }
}

const parseOtherMaterials = (materialsStr) => {
  if (!materialsStr) return []
  try {
    const parsed = JSON.parse(materialsStr)
    // 兼容两种格式：[{key, value}] 和 [url1, url2]
    if (Array.isArray(parsed)) {
      if (parsed.length > 0 && typeof parsed[0] === 'object' && parsed[0].value) {
        return parsed.map(item => item.value)
      }
      // 如果是新格式，只返回 image 字段
      if (parsed.length > 0 && typeof parsed[0] === 'object' && parsed[0].image) {
        return parsed.map(item => item.image)
      }
      return parsed
    }
    return []
  } catch (e) {
    console.error('解析 otherMaterials 失败:', e)
    return []
  }
}

const getRequiredMaterialImage = (project, index) => {
  // 按索引返回对应的必选材料图片
  // medicalCertificate 对应 index 0
  // povertyCertificate 对应 index 1
  // 更多的话，暂时先不处理（因为数据库字段限制）
  if (index === 0) return project.medicalCertificate
  if (index === 1) return project.povertyCertificate
  return ''
}

const loadData = async () => {
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value,
      isAdmin: 'true',
      status: 'pending'
    }
    console.log('查询参数:', params)
    const res = await getProjectList(params)
    console.log('后端返回数据:', res)
    if (res && res.data) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    } else if (res && res.code === 200 && res.data) {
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
    console.log('=== 点击查看详情 ===')
    console.log('点击的行数据:', row)
    console.log('项目ID:', row.id)
    
    const res = await getProjectById(row.id)
    console.log('后端返回完整响应:', res)
    
    if (res && res.data) {
      currentProject.value = res.data
      console.log('设置的currentProject:', currentProject.value)
      detailVisible.value = true
    } else {
      console.warn('res.data为空！')
    }
  } catch (error) {
    console.error('获取详情失败:', error)
    ElMessage.error('获取详情失败: ' + (error.message || '未知错误'))
  }
}

const handleApprove = (row) => {
  ElMessageBox.confirm('确定要通过该众筹项目吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      await auditProject({ ...row, status: 'fundraising' })
      ElMessage.success('审核通过，项目已上线')
      loadData()
    } catch (error) {
      console.error('审核失败:', error)
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleReject = (row) => {
  ElMessageBox.prompt('请输入拒绝原因', '拒绝项目', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /\S+/,
    inputErrorMessage: '拒绝原因不能为空'
  }).then(async ({ value }) => {
    try {
      await auditProject({ ...row, status: 'rejected', auditOpinion: value })
      ElMessage.success('已拒绝，原因: ' + value)
      loadData()
    } catch (error) {
      console.error('操作失败:', error)
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleEnd = (row) => {
  ElMessageBox.confirm('确定要结束该项目吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await updateProject({ ...row, status: 'ended' })
      ElMessage.success('项目已结束')
      loadData()
    } catch (error) {
      console.error('操作失败:', error)
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleRetreat = (row) => {
  ElMessageBox.prompt('请输入退回原因', '退回项目', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /\S+/,
    inputErrorMessage: '退回原因不能为空'
  }).then(async ({ value }) => {
    try {
      await auditProject({ ...row, status: 'pending', auditOpinion: value })
      ElMessage.success('项目已退回，原因: ' + value)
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
