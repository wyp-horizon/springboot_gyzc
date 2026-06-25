<template>
  <div class="project-list">
    <div class="container">
      <div class="page-header">
        <h1 class="page-title">众筹项目</h1>
        <el-button type="primary" @click="router.push('/project/create')">发起众筹</el-button>
      </div>
      
      <div class="filter-section">
        <el-select v-model="category" placeholder="项目分类" style="width: 150px; margin-right: 15px">
          <el-option label="全部" value="" />
          <el-option label="医疗救助" value="disease" />
          <el-option label="扶贫助困" value="poverty" />
          <el-option label="灾害救援" value="disaster" />
          <el-option label="教育救助" value="education" />
          <el-option label="养老救助" value="elderly" />
          <el-option label="其他" value="other" />
        </el-select>
        <el-select v-model="sort" placeholder="排序方式" style="width: 150px">
          <el-option label="最新发布" value="newest" />
          <el-option label="筹款最多" value="most" />
          <el-option label="进度最快" value="progress" />
        </el-select>
      </div>

      <el-row :gutter="24" v-loading="loading">
        <el-col :span="6" v-for="project in projectList" :key="project.id">
          <div class="project-card card" @click="handleProjectClick(project)">
            <div class="project-cover" :style="{ backgroundImage: `url(${project.coverImage})` }">
              <el-tag class="project-tag" type="danger">进行中</el-tag>
            </div>
            <div class="project-info">
              <h3 class="project-title">{{ project.title }}</h3>
              <p class="project-desc">{{ project.description?.substring(0, 60) }}...</p>
              <div class="project-meta">
                <span class="sponsor">
                  <el-icon><User /></el-icon>
                  {{ project.sponsorName || '爱心用户' }}
                </span>
                <span class="remaining-days">
                  <el-icon><Clock /></el-icon>
                  <span :style="{ color: project.remainingDays <= 3 ? '#f56c6c' : '#67c23a' }">
                    {{ project.remainingDays || 0 }}天
                  </span>
                </span>
              </div>
              <div class="progress-section">
                <el-progress :percentage="getProgress(project)" :color="getProgressColor(project)" :stroke-width="8" />
                <div class="progress-info">
                  <span class="amount">已筹 ¥{{ formatNumber(project.currentAmount || 0) }}</span>
                  <span class="target">目标 ¥{{ formatNumber(project.targetAmount || 0) }}</span>
                </div>
                <div class="donor-info">
                  <span>{{ project.donorCount || 0 }}人支持</span>
                </div>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
      <el-empty v-if="!loading && projectList.length === 0" description="暂无项目" />

      <div class="pagination-section" v-if="total > 0">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :total="total"
          layout="total, prev, pager, next"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Clock } from '@element-plus/icons-vue'
import { getProjectList } from '@/api'

const router = useRouter()
const category = ref('')
const sort = ref('newest')
const page = ref(1)
const pageSize = ref(12)
const total = ref(0)
const loading = ref(false)
const projectList = ref([])

const formatNumber = (num) => {
  if (!num) return '0'
  return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

const getProgress = (project) => {
  if (!project.targetAmount || !project.currentAmount) return 0
  return Math.min(Math.round((project.currentAmount / project.targetAmount) * 100), 100)
}

const getProgressColor = (project) => {
  const p = getProgress(project)
  if (p >= 100) return '#67c23a'
  if (p >= 50) return '#e6a23c'
  return '#409eff'
}

const handleProjectClick = (project) => {
  console.log('点击项目:', project)
  console.log('完整项目对象的所有键:', Object.keys(project))
  console.log('project.id:', project.id, '类型:', typeof project.id)
  console.log('project.projectId:', project.projectId)
  
  // 尝试多种可能的ID字段名
  let projectId = project.id || project.projectId || project.project_id
  
  console.log('最终使用的项目ID:', projectId, '类型:', typeof projectId)
  
  if (projectId && projectId !== 'undefined') {
    console.log('跳转到项目详情页面，ID:', projectId)
    router.push(`/project/${projectId}`)
  } else {
    ElMessage.error('项目ID不存在')
  }
}

const loadData = async () => {
  loading.value = true
  try {
    console.log('开始加载项目列表...')
    const res = await getProjectList({
      page: page.value,
      pageSize: pageSize.value,
      category: category.value,
      sort: sort.value
    })
    
    console.log('项目列表响应:', res)
    
    if (res.data && res.data.records) {
      const filtered = res.data.records.filter(project => project.status === 'fundraising')
      projectList.value = filtered
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载项目列表失败:', error)
  } finally {
    loading.value = false
  }
}

watch([page, pageSize, category, sort], () => {
  page.value = 1
  loadData()
})

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.project-list {
  padding: 40px 0;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 40px;
}

.page-title {
  font-size: 32px;
  font-weight: bold;
  color: #333;
  margin: 0;
}

.filter-section {
  background: white;
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 30px;
  display: flex;
  align-items: center;
}

.project-card {
  cursor: pointer;
  margin-bottom: 24px;
}

.project-cover {
  height: 200px;
  background-size: cover;
  background-position: center;
  background-color: #f0f0f0;
  position: relative;
}

.project-tag {
  position: absolute;
  top: 15px;
  left: 15px;
}

.project-info {
  padding: 20px;
}

.project-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.project-desc {
  color: #666;
  font-size: 14px;
  margin-bottom: 15px;
  line-height: 1.6;
  height: 44px;
  overflow: hidden;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 14px;
}

.amount {
  color: #f56c6c;
  font-weight: bold;
}

.target {
  color: #999;
}

.project-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
  font-size: 13px;
  color: #666;
}

.project-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.donor-info {
  margin-top: 8px;
  font-size: 13px;
  color: #666;
}

.pagination-section {
  text-align: center;
  margin-top: 40px;
}
</style>
