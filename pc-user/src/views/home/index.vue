<template>
  <div class="home">
    <el-carousel height="450px" :interval="4000" arrow="always">
      <el-carousel-item v-for="banner in bannerList" :key="banner.id">
        <div class="banner-item" :style="{ backgroundImage: `url(${getImageUrl(banner.imageUrl)})` }" @click="banner.linkUrl && window.open(banner.linkUrl, '_blank')">
          <div class="banner-content">
            <h2>{{ banner.title }}</h2>
            <p>让爱传递，共建美好社会</p>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>

    <div class="container">
      <div class="notice-section">
        <div class="notice-box card">
          <div class="notice-header">
            <el-icon><Bell /></el-icon>
            <span class="notice-title">最新公告</span>
          </div>
          <div class="notice-list">
            <div class="notice-item" v-for="notice in noticeList" :key="notice.id" @click="router.push(`/notice/${notice.id}`)">
              <span class="notice-tag" :class="notice.type">{{ getNoticeTypeName(notice.type) }}</span>
              <span class="notice-text">{{ notice.title }}</span>
              <span class="notice-date">{{ formatDate(notice.publishTime) }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="stats-section" v-if="Object.keys(stats).length > 0">
        <div class="stat-item">
          <div class="stat-number">¥{{ formatNumber(stats.totalAmount || 0) }}</div>
          <div class="stat-label">累计筹款</div>
        </div>
        <div class="stat-item">
          <div class="stat-number">{{ formatNumber(stats.totalProjects || 0) }}</div>
          <div class="stat-label">公益项目</div>
        </div>
        <div class="stat-item">
          <div class="stat-number">{{ formatNumber(stats.totalUsers || 0) }}</div>
          <div class="stat-label">爱心用户</div>
        </div>
        <div class="stat-item">
          <div class="stat-number">{{ formatNumber(stats.totalDonations || 0) }}</div>
          <div class="stat-label">捐赠人次</div>
        </div>
      </div>

      <h2 class="section-title">推荐众筹</h2>
      <el-row :gutter="24" v-loading="loading">
        <el-col :span="6" v-for="project in projectList" :key="project.id">
          <div class="project-card card" @click="router.push(`/project/${project.id}`)">
            <div class="project-cover" :style="{ backgroundImage: `url(${getImageUrl(project.coverImage)})` }"></div>
            <div class="project-info">
              <h3 class="project-title">{{ project.title }}</h3>
              <p class="project-desc">{{ project.description?.substring(0, 50) }}...</p>
              <div class="progress-section">
                <el-progress :percentage="getProgress(project)" :color="getProgressColor(project)" />
                <div class="progress-info">
                  <span>已筹 ¥{{ formatNumber(project.currentAmount || 0) }}</span>
                  <span>{{ project.donorCount || 0 }}人支持</span>
                </div>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
      <el-empty v-if="!loading && projectList.length === 0" description="暂无项目" />

      <div class="view-more">
        <el-button type="primary" size="large" @click="router.push('/project')">查看更多众筹</el-button>
        <el-button size="large" @click="router.push('/project/create')">发起众筹</el-button>
      </div>

      <h2 class="section-title">旧物需求</h2>
      <el-row :gutter="24" v-loading="loading">
        <el-col :span="6" v-for="need in donateNeedList" :key="need.id">
          <div class="need-card card" @click="router.push(`/donation/${need.id}`)">
            <div class="need-cover" :style="{ backgroundImage: `url(${getImageUrl(need.coverImage)})` }">
              <div class="need-tag" v-if="need.isRecommend">推荐</div>
            </div>
            <div class="need-info">
              <h3 class="need-title">{{ need.title }}</h3>
              <p class="need-desc">{{ need.description?.substring(0, 50) }}...</p>
              <div class="need-meta">
                <span class="need-location"><el-icon><Location /></el-icon> {{ need.province }}{{ need.city }}</span>
                <span class="need-progress">{{ need.receivedQuantity || 0 }}/{{ need.totalQuantity || 0 }}</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
      <el-empty v-if="!loading && donateNeedList.length === 0" description="暂无需求" />

      <div class="view-more">
        <el-button type="primary" size="large" @click="router.push('/donation')">查看更多需求</el-button>
        <el-button size="large" @click="router.push('/donation/donate')">我要捐赠</el-button>
      </div>

      <h2 class="section-title">爱心行动</h2>
      <el-row :gutter="24">
        <el-col :span="12">
          <div class="action-card card" @click="router.push('/project')">
            <el-icon><Coin /></el-icon>
            <h3>公益众筹</h3>
            <p>帮助需要帮助的人，传递爱心</p>
          </div>
        </el-col>
        <el-col :span="12">
          <div class="action-card card" @click="router.push('/donation')">
            <el-icon><Box /></el-icon>
            <h3>旧物捐赠</h3>
            <p>捐赠闲置物品，让爱延续</p>
          </div>
        </el-col>
      </el-row>

      <!-- 广告区域 -->
      <div class="ad-section" v-if="adList.length > 0">
        <el-row :gutter="24">
          <el-col :span="12" v-for="ad in adList" :key="ad.id">
            <div class="ad-card card" @click="ad.linkUrl && window.open(ad.linkUrl, '_blank')">
              <div class="ad-cover" :style="{ backgroundImage: `url(${getImageUrl(ad.imageUrl)})` }">
                <div class="ad-tag" v-if="ad.title">{{ ad.title }}</div>
              </div>
              <div class="ad-info" v-if="ad.description">
                <p>{{ ad.description }}</p>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { getBannerList, getProjectList, getDashboardStats, getNoticeEnabled, getDonateNeedEnabled, getAdList } from '@/api'
import { Coin, Box, Bell, Location } from '@element-plus/icons-vue'

const router = useRouter()
const bannerList = ref([])
const projectList = ref([])
const noticeList = ref([])
const donateNeedList = ref([])
const adList = ref([])
const stats = ref({})
const loading = ref(false)

const getImageUrl = (url) => {
  if (!url) return ''
  return url
}

const formatNumber = (num) => {
  if (!num) return '0'
  return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getMonth() + 1}-${date.getDate()}`
}

const getNoticeTypeName = (type) => {
  const typeMap = {
    'system': '系统',
    'activity': '活动',
    'notice': '公告',
    'news': '新闻'
  }
  return typeMap[type] || '公告'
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

const loadData = async () => {
  loading.value = true
  try {
    console.log('开始加载首页数据...')
    const [bannerRes, projectRes, statsRes, noticeRes, needRes, adRes] = await Promise.all([
      getBannerList('pc'),
      getProjectList({ page: 1, pageSize: 4, status: 'fundraising' }),
      getDashboardStats(),
      getNoticeEnabled(),
      getDonateNeedEnabled(),
      getAdList('pc')
    ])
    
    console.log('Banner数据:', bannerRes)
    console.log('项目数据:', projectRes)
    console.log('统计数据:', statsRes)
    console.log('公告数据:', noticeRes)
    console.log('旧物需求数据:', needRes)
    console.log('广告数据:', adRes)
    
    if (adRes.data && adRes.data.length > 0) {
      adList.value = adRes.data
    }
    
    if (bannerRes.data && bannerRes.data.length > 0) {
      bannerList.value = bannerRes.data
    }
    
    if (projectRes.data && projectRes.data.records && projectRes.data.records.length > 0) {
      projectList.value = projectRes.data.records.filter(p => p.status === 'fundraising')
    }
    
    if (statsRes.data) {
      stats.value = statsRes.data
    }
    
    if (noticeRes.data && noticeRes.data.length > 0) {
      noticeList.value = noticeRes.data
    }
    
    if (needRes.data && needRes.data.length > 0) {
      donateNeedList.value = needRes.data
    }
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.home {
  padding-bottom: 60px;
}

.banner-item {
  width: 100%;
  height: 100%;
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  cursor: pointer;
}

.banner-item::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.4);
}

.banner-content {
  position: relative;
  z-index: 1;
  text-align: center;
  color: white;
}

.banner-content h2 {
  font-size: 48px;
  margin-bottom: 20px;
}

.banner-content p {
  font-size: 20px;
  opacity: 0.9;
}

.notice-section {
  margin-top: 30px;
}

.notice-box {
  padding: 20px 30px;
}

.notice-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 15px;
}

.notice-header .el-icon {
  color: #e6a23c;
  font-size: 20px;
}

.notice-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.notice-list {
  max-height: 120px;
  overflow-y: auto;
}

.notice-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: all 0.3s;
}

.notice-item:last-child {
  border-bottom: none;
}

.notice-item:hover {
  background: #f5f7fa;
  margin: 0 -10px;
  padding: 10px;
  border-radius: 4px;
}

.notice-tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  color: white;
}

.notice-tag.system {
  background: #909399;
}

.notice-tag.activity {
  background: #e6a23c;
}

.notice-tag.notice {
  background: #409eff;
}

.notice-tag.news {
  background: #67c23a;
}

.notice-text {
  flex: 1;
  color: #333;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-date {
  color: #999;
  font-size: 12px;
}

.stats-section {
  display: flex;
  justify-content: space-around;
  padding: 40px 0;
  margin-top: 30px;
  position: relative;
  z-index: 10;
}

.stat-item {
  background: white;
  padding: 30px 50px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  text-align: center;
}

.stat-number {
  font-size: 36px;
  font-weight: bold;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.stat-label {
  color: #666;
  margin-top: 8px;
  font-size: 14px;
}

.section-title {
  font-size: 32px;
  font-weight: bold;
  text-align: center;
  margin: 60px 0 40px;
  color: #333;
}

.project-card {
  cursor: pointer;
  margin-bottom: 24px;
}

.project-cover {
  height: 180px;
  background-size: cover;
  background-position: center;
  background-color: #f0f0f0;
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
}

.progress-info {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
  font-size: 14px;
  color: #666;
}

.need-card {
  cursor: pointer;
  margin-bottom: 24px;
}

.need-cover {
  height: 180px;
  background-size: cover;
  background-position: center;
  background-color: #f0f0f0;
  position: relative;
}

.need-tag {
  position: absolute;
  top: 10px;
  right: 10px;
  background: #e6a23c;
  color: white;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
}

.need-info {
  padding: 20px;
}

.need-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 10px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.need-desc {
  color: #666;
  font-size: 14px;
  margin-bottom: 15px;
  line-height: 1.6;
}

.need-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  color: #666;
}

.need-location {
  display: flex;
  align-items: center;
  gap: 4px;
}

.need-progress {
  color: #667eea;
  font-weight: bold;
}

.view-more {
  text-align: center;
  margin-top: 20px;
  display: flex;
  justify-content: center;
  gap: 12px;
}

.action-card {
  padding: 40px;
  text-align: center;
  cursor: pointer;
}

.action-card .el-icon {
  font-size: 64px;
  color: #667eea;
  margin-bottom: 20px;
}

.action-card h3 {
  font-size: 24px;
  margin-bottom: 10px;
  color: #333;
}

.action-card p {
  color: #666;
}

.ad-section {
  margin-top: 40px;
}

.ad-card {
  margin-bottom: 24px;
  cursor: pointer;
  overflow: hidden;
}

.ad-cover {
  height: 200px;
  background-size: cover;
  background-position: center;
  background-color: #f0f0f0;
  position: relative;
}

.ad-tag {
  position: absolute;
  top: 15px;
  left: 15px;
  background: #409eff;
  color: white;
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: bold;
}

.ad-info {
  padding: 16px;
  background: white;
}

.ad-info p {
  color: #666;
  font-size: 14px;
  margin: 0;
  line-height: 1.6;
}
</style>
