<template>
  <div class="aid-page">
    <div class="container">
      <h1 class="page-title">社会救助</h1>
      
      <div class="tabs-container">
        <el-tabs v-model="activeTab" @tab-change="handleTabChange">
          <el-tab-pane label="申请救助" name="apply">
            <div class="apply-container">
              <el-card class="apply-card">
                <template #header>
                  <div class="card-header">
                    <span>提交救助申请</span>
                  </div>
                </template>
                <el-form :model="applyForm" :rules="applyRules" ref="applyFormRef" label-width="120px">
                  <el-form-item label="救助标题" prop="title">
                    <el-input v-model="applyForm.title" placeholder="请输入救助标题" />
                  </el-form-item>
                  <el-form-item label="救助类型" prop="type">
                    <el-select v-model="applyForm.type" placeholder="请选择救助类型" style="width: 100%;">
                      <el-option label="医疗救助" value="medical" />
                      <el-option label="教育救助" value="education" />
                      <el-option label="生活救助" value="life" />
                      <el-option label="灾害救助" value="disaster" />
                    </el-select>
                  </el-form-item>
                  <el-form-item label="申请人姓名" prop="name">
                    <el-input v-model="applyForm.name" placeholder="请输入申请人姓名" />
                  </el-form-item>
                  <el-form-item label="联系电话" prop="phone">
                    <el-input v-model="applyForm.phone" placeholder="请输入联系电话" />
                  </el-form-item>
                  <el-form-item label="身份证号" prop="idCard">
                    <el-input v-model="applyForm.idCard" placeholder="请输入身份证号" />
                  </el-form-item>
                  <el-form-item label="申请金额" prop="amount">
                    <el-input-number v-model="applyForm.amount" :min="0" :precision="2" placeholder="请输入申请金额" style="width: 100%;" />
                  </el-form-item>
                  <el-form-item label="详细地址" prop="address">
                    <el-input v-model="applyForm.address" placeholder="请输入详细地址" />
                  </el-form-item>
                  <el-form-item label="详细说明" prop="description">
                    <el-input type="textarea" :rows="5" v-model="applyForm.description" placeholder="请详细说明您的救助需求" />
                  </el-form-item>
                  <el-form-item label="证明材料">
                    <el-upload
                      class="avatar-uploader"
                      action="#"
                      :show-file-list="false"
                      :on-success="handleUploadSuccess"
                      :before-upload="beforeUpload"
                    >
                      <img v-if="applyForm.proof" :src="applyForm.proof" class="avatar" />
                      <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
                    </el-upload>
                    <div class="upload-tip">支持JPG、PNG格式，建议大小不超过5MB</div>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="handleSubmitApply" :loading="submitLoading">提交申请</el-button>
                    <el-button @click="resetApplyForm">重置</el-button>
                  </el-form-item>
                </el-form>
              </el-card>
            </div>
          </el-tab-pane>
          <el-tab-pane label="救助项目" name="projects">
            <el-row :gutter="24" v-loading="loading">
              <el-col :span="8" v-for="item in aidList" :key="item.id">
                <div class="aid-card card" @click="router.push(`/aid/${item.id}`)">
                  <div class="aid-cover" :style="{ backgroundImage: `url(${item.coverImage})` }">
                    <div class="aid-tag" :class="item.urgency">{{ getUrgencyText(item.urgency) }}</div>
                  </div>
                  <div class="aid-info">
                    <h3 class="aid-title">{{ item.title }}</h3>
                    <p class="aid-desc">{{ item.description?.substring(0, 60) }}...</p>
                    <div class="aid-meta">
                      <span class="aid-location"><el-icon><Location /></el-icon> {{ item.location }}</span>
                      <span class="aid-time">{{ formatTime(item.createTime) }}</span>
                    </div>
                  </div>
                </div>
              </el-col>
            </el-row>
            <el-empty v-if="!loading && aidList.length === 0" description="暂无救助项目" />
          </el-tab-pane>
          
          <el-tab-pane label="救助案例" name="cases">
            <el-row :gutter="24" v-loading="loading">
              <el-col :span="8" v-for="item in caseList" :key="item.id">
                <div class="case-card card" @click="router.push(`/aid/case/${item.id}`)">
                  <div class="case-cover" :style="{ backgroundImage: `url(${item.coverImage})` }"></div>
                  <div class="case-info">
                    <h3 class="case-title">{{ item.title }}</h3>
                    <p class="case-desc">{{ item.summary?.substring(0, 80) }}...</p>
                    <div class="case-meta">
                      <span class="case-date">{{ formatDate(item.completeDate) }}</span>
                    </div>
                  </div>
                </div>
              </el-col>
            </el-row>
            <el-empty v-if="!loading && caseList.length === 0" description="暂无救助案例" />
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Location, Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { createHelpApply } from '@/api'

const router = useRouter()
const activeTab = ref('apply')
const loading = ref(false)
const submitLoading = ref(false)
const aidList = ref([])
const caseList = ref([])
const applyFormRef = ref(null)

const applyForm = ref({
  title: '',
  type: '',
  name: '',
  phone: '',
  idCard: '',
  amount: 0,
  address: '',
  description: '',
  proof: ''
})

const applyRules = {
  title: [{ required: true, message: '请输入救助标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择救助类型', trigger: 'change' }],
  name: [{ required: true, message: '请输入申请人姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  idCard: [{ required: true, message: '请输入身份证号', trigger: 'blur' }],
  address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }],
  description: [{ required: true, message: '请输入详细说明', trigger: 'blur' }]
}

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now - date
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  return formatDate(timeStr)
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const getUrgencyText = (urgency) => {
  const map = {
    'urgent': '紧急',
    'normal': '普通',
    'low': '一般'
  }
  return map[urgency] || '普通'
}

const loadData = async () => {
  loading.value = true
  try {
    aidList.value = [
      {
        id: 1,
        title: '白血病儿童紧急救助',
        description: '小明今年8岁，不幸患上急性淋巴细胞白血病，急需大量医疗费用进行骨髓移植手术...',
        coverImage: 'https://picsum.photos/400/300?random=1',
        location: '北京市朝阳区',
        urgency: 'urgent',
        createTime: new Date().toISOString()
      },
      {
        id: 2,
        title: '地震灾区物资援助',
        description: '某地区发生地震，急需帐篷、食品、饮用水等生活物资，请大家伸出援手...',
        coverImage: 'https://picsum.photos/400/300?random=2',
        location: '四川省雅安市',
        urgency: 'urgent',
        createTime: new Date(Date.now() - 86400000).toISOString()
      },
      {
        id: 3,
        title: '贫困山区助学计划',
        description: '为云南贫困山区的孩子们提供学习用品和营养餐，帮助他们完成学业...',
        coverImage: 'https://picsum.photos/400/300?random=3',
        location: '云南省昆明市',
        urgency: 'normal',
        createTime: new Date(Date.now() - 259200000).toISOString()
      }
    ]
    
    caseList.value = [
      {
        id: 1,
        title: '先心病患儿成功手术',
        summary: '通过大家的努力，小红成功完成了心脏手术，现在已经康复出院，重新回到了校园...',
        coverImage: 'https://picsum.photos/400/300?random=4',
        completeDate: new Date(Date.now() - 864000000).toISOString()
      },
      {
        id: 2,
        title: '灾区重建工作完成',
        summary: '经过半年的努力，灾区的重建工作已经全部完成，居民们都搬进了新家...',
        coverImage: 'https://picsum.photos/400/300?random=5',
        completeDate: new Date(Date.now() - 1728000000).toISOString()
      }
    ]
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

const handleTabChange = (name) => {
  if (name === 'projects' || name === 'cases') {
    loadData()
  }
}

const handleSubmitApply = async () => {
  try {
    await applyFormRef.value?.validate()
    submitLoading.value = true
    await createHelpApply(applyForm.value)
    ElMessage.success('申请提交成功，请等待审核')
    resetApplyForm()
  } catch (error) {
    if (error !== false) {
      console.error('提交申请失败:', error)
      ElMessage.error('提交申请失败，请稍后重试')
    }
  } finally {
    submitLoading.value = false
  }
}

const resetApplyForm = () => {
  applyForm.value = {
    title: '',
    type: '',
    name: '',
    phone: '',
    idCard: '',
    amount: 0,
    address: '',
    description: '',
    proof: ''
  }
  applyFormRef.value?.resetFields()
}

const handleUploadSuccess = (response) => {
  applyForm.value.proof = response.url
  ElMessage.success('上传成功')
}

const beforeUpload = (file) => {
  const isImage = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt5M = file.size / 1024 / 1024 < 5
  if (!isImage) {
    ElMessage.error('只能上传JPG或PNG格式的图片')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过5MB')
    return false
  }
  const reader = new FileReader()
  reader.readAsDataURL(file)
  reader.onload = () => {
    applyForm.value.proof = reader.result
  }
  return false
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.aid-page {
  padding: 40px 0;
}

.page-title {
  font-size: 32px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 40px;
  color: #333;
}

.tabs-container {
  background: white;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.apply-container {
  max-width: 800px;
  margin: 0 auto;
}

.apply-card {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.card-header {
  font-size: 18px;
  font-weight: bold;
}

.avatar-uploader .avatar {
  width: 200px;
  height: 150px;
  display: block;
  object-fit: cover;
  border-radius: 4px;
}

.avatar-uploader .avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 200px;
  height: 150px;
  line-height: 150px;
  text-align: center;
}

.avatar-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
}

.avatar-uploader:hover {
  border-color: #409eff;
}

.upload-tip {
  font-size: 12px;
  color: #999;
  margin-top: 8px;
}

.aid-card,
.case-card {
  cursor: pointer;
  margin-bottom: 24px;
  transition: all 0.3s;
}

.aid-card:hover,
.case-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.15);
}

.aid-cover,
.case-cover {
  height: 200px;
  background-size: cover;
  background-position: center;
  background-color: #f0f0f0;
  position: relative;
}

.aid-tag {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
  color: white;
}

.aid-tag.urgent {
  background: #f56c6c;
}

.aid-tag.normal {
  background: #e6a23c;
}

.aid-tag.low {
  background: #909399;
}

.aid-info,
.case-info {
  padding: 20px;
}

.aid-title,
.case-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.aid-desc,
.case-desc {
  color: #666;
  font-size: 14px;
  margin-bottom: 15px;
  line-height: 1.6;
}

.aid-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
  color: #999;
}

.aid-location {
  display: flex;
  align-items: center;
  gap: 4px;
}

.case-meta {
  text-align: right;
}

.case-date {
  font-size: 13px;
  color: #999;
}
</style>
