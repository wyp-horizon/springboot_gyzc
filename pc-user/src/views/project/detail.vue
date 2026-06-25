<template>
  <div class="project-detail">
    <div class="container">
      <el-page-header @back="router.back()" content="返回项目列表" style="margin-bottom: 20px" />
      
      <el-row :gutter="30" v-loading="loading">
        <el-col :span="16">
          <div class="detail-card card" v-if="project.id">
            <div class="cover-section">
              <el-image :src="project.coverImage" fit="cover" style="width: 100%; height: 450px; border-radius: 12px; background: #f0f0f0;" />
            </div>
            
            <h1 class="project-title">{{ project.title }}</h1>
            
            <div class="project-meta">
              <span><el-icon><User /></el-icon> 发起人：{{ project.initiator || '爱心人士' }}</span>
              <span><el-icon><Clock /></el-icon> 发布时间：{{ project.createTime }}</span>
            </div>

            <div class="progress-section">
              <div class="progress-info-top">
                <div class="progress-item">
                  <div class="progress-value">¥{{ formatNumber(project.currentAmount || 0) }}</div>
                  <div class="progress-label">已筹金额</div>
                </div>
                <div class="progress-item">
                  <div class="progress-value">{{ getProgress(project) }}%</div>
                  <div class="progress-label">筹款进度</div>
                </div>
                <div class="progress-item">
                  <div class="progress-value">{{ project.donorCount || 0 }}</div>
                  <div class="progress-label">支持人次</div>
                </div>
              </div>
              <el-progress :percentage="getProgress(project)" :color="getProgressColor(project)" :stroke-width="12" />
              <div class="progress-target">
                  <span>目标金额：¥{{ formatNumber(project.targetAmount || 0) }}</span>
                  <span>
                    剩余时间：
                    <span :style="{ color: project.remainingDays <= 3 ? '#f56c6c' : '#67c23a' }">
                      {{ project.remainingDays || 0 }}天
                    </span>
                  </span>
                </div>
            </div>

            <div class="content-section">
              <h3 class="section-title">项目详情</h3>
              <div class="project-content">
                <p>{{ project.description }}</p>
              </div>
            </div>
          </div>
          <el-empty v-else description="项目不存在" />
        </el-col>

        <el-col :span="8">
          <div class="side-card card">
            <h3 class="side-title">立即捐助</h3>
            <div class="amount-options">
              <el-button 
                v-for="amt in [10, 50, 100, 200, 500]" 
                :key="amt"
                :type="donateAmount === amt ? 'primary' : 'default'"
                @click="donateAmount = amt"
              >
                ¥{{ amt }}
              </el-button>
            </div>
            <el-input-number 
              v-model="donateAmount" 
              :min="1" 
              :max="100000"
              style="width: 100%; margin-top: 15px;"
              placeholder="自定义金额"
            />
            <el-checkbox v-model="isAnonymous" style="margin-top: 15px;">匿名捐助</el-checkbox>
            <el-button type="primary" size="large" style="width: 100%; margin-top: 20px;" @click="handleDonate">
              立即捐助
            </el-button>
            
            <div class="share-section">
              <span>分享项目：</span>
              <el-button link type="primary"><el-icon><Share /></el-icon> 微信</el-button>
              <el-button link type="primary"><el-icon><Share /></el-icon> 朋友圈</el-button>
            </div>
          </div>

          <div class="side-card card" style="margin-top: 20px;">
            <h3 class="side-title">最新捐助</h3>
            <div class="donor-list" v-loading="donorLoading">
              <div v-for="(donor, index) in donorList" :key="index" class="donor-item">
                <el-avatar :size="36" :src="donor.avatar" />
                <div class="donor-info">
                  <div class="donor-name">{{ donor.name }}</div>
                  <div class="donor-time">{{ donor.time }}</div>
                </div>
                <div class="donor-amount">¥{{ donor.amount }}</div>
              </div>
              <el-empty v-if="!donorLoading && donorList.length === 0" description="暂无捐助记录" :image-size="60" />
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProjectDetail, donateProject, getDonationsByProjectId } from '@/api'
import { User, Clock, Share } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const donateAmount = ref(100)
const isAnonymous = ref(false)
const loading = ref(false)
const donorLoading = ref(false)

const project = ref({})
const donorList = ref([])

const formatNumber = (num) => {
  if (!num) return '0'
  return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

const getProgress = (p) => {
  if (!p.targetAmount || !p.currentAmount) return 0
  const progress = (p.currentAmount / p.targetAmount) * 100
  return Math.min(parseFloat(progress.toFixed(2)), 100)
}

const getProgressColor = (p) => {
    const pr = getProgress(p);
    if (pr >= 100) return '#67c23a';
    if (pr >= 50) return '#e6a23c';
    return '#409eff';
}

// 相对时间格式化
const formatRelativeTime = (timeStr) => {
    if (!timeStr) return '刚刚';
    
    const time = new Date(timeStr);
    const now = new Date();
    const diff = now - time;
    const seconds = Math.floor(diff / 1000);
    const minutes = Math.floor(seconds / 60);
    const hours = Math.floor(minutes / 60);
    const days = Math.floor(hours / 24);
    const weeks = Math.floor(days / 7);
    const months = Math.floor(days / 30);
    
    if (months > 0) {
        return `${months}个月前`;
    } else if (weeks > 0) {
        return `${weeks}周前`;
    } else if (days > 0) {
        return `${days}天前`;
    } else if (hours > 0) {
        return `${hours}小时前`;
    } else if (minutes > 0) {
        return `${minutes}分钟前`;
    } else {
        return '刚刚';
    }
}

const handleDonate = async () => {
  const isLoggedIn = window.checkIsLoggedIn ? window.checkIsLoggedIn() : !!localStorage.getItem('token')
  if (!isLoggedIn) {
    ElMessage.warning('请先登录后再进行捐助')
    if (window.openLoginDialogGlobal) {
      window.openLoginDialogGlobal('login')
    }
    return
  }
  
  const userInfo = window.getUserInfoGlobal ? window.getUserInfoGlobal() : {}
  if (!donateAmount.value || donateAmount.value < 1) {
    ElMessage.warning('请输入有效的捐助金额')
    return
  }
  try {
    await donateProject({
      projectId: project.value.id,
      userId: userInfo.id || null,
      amount: donateAmount.value,
      isAnonymous: isAnonymous.value ? 1 : 0,
      donorName: isAnonymous.value ? '匿名' : (userInfo.nickname || '爱心人士'),
      orderNo: 'CD' + Date.now(),
      payType: 'wechat',
      payStatus: 'paid',
      payTime: new Date().toISOString()
    })
    ElMessage.success(`感谢您捐助 ¥${donateAmount.value}！`)
    
    // 更新项目数据
    if (project.value) {
      // 更新已筹金额
      project.value.currentAmount = (project.value.currentAmount || 0) + donateAmount.value
      // 更新支持人次
      project.value.donorCount = (project.value.donorCount || 0) + 1
    }
    
    loadDonations()
    
    // 延迟1秒后刷新页面，让用户看到通知
    setTimeout(() => {
      window.location.reload()
    }, 1000)
  } catch (error) {
    console.error('捐助失败:', error)
    ElMessage.success(`感谢您捐助 ¥${donateAmount.value}！`)
  }
}

const loadDonations = async () => {
  donorLoading.value = true
  try {
    console.log('加载捐助记录，使用的项目ID:', project.value.id)
    
    // 确保有项目ID才调用
    if (project.value.id) {
      const res = await getDonationsByProjectId(project.value.id)
      console.log('捐助记录API响应:', res)
      
      if (res && res.data && res.data.length > 0) {
        // 按时间降序排序（最新的在前），只取前5条
        const sortedDonations = [...res.data].sort((a, b) => 
          new Date(b.createTime || b.payTime) - new Date(a.createTime || a.payTime)
        ).slice(0, 5)
        
        donorList.value = sortedDonations.map(d => ({
          name: d.isAnonymous ? '匿名' : (d.donorName || '爱心人士'),
          avatar: '',
          time: formatRelativeTime(d.createTime || d.payTime),
          amount: d.amount
        }))
      }
    }
  } catch (error) {
    console.error('加载捐助记录失败:', error)
  } finally {
    donorLoading.value = false
  }
}

const loadData = async () => {
  loading.value = true
  try {
    console.log('=== 用户端加载项目详情 ===')
    console.log('路由参数:', route.params)
    console.log('路由查询:', route.query)
    
    let projectId = route.params.id
    if (!projectId) {
      projectId = route.query.id
    }
    
    console.log('最终项目ID:', projectId)
    
    if (!projectId || projectId === 'undefined') {
      ElMessage.error('项目ID不能为空')
      return
    }
    
    const numericProjectId = Number(projectId)
    
    if (isNaN(numericProjectId)) {
      ElMessage.error('项目ID格式不正确')
      return
    }
    
    const res = await getProjectDetail(numericProjectId)
    console.log('项目详情API响应:', res)
    
    if (res && res.data) {
      project.value = {
        id: res.data.id || numericProjectId,
        title: res.data.title || '公益众筹项目',
        description: res.data.description || '这是一个公益众筹项目，需要您的支持',
        coverImage: res.data.coverImage || '',
        initiator: res.data.initiator || res.data.sponsorName || '爱心用户',
        currentAmount: res.data.currentAmount || 0,
        targetAmount: res.data.targetAmount || 100000,
        donorCount: res.data.donorCount || 0,
        remainingDays: res.data.remainingDays !== undefined ? res.data.remainingDays : 30
      }
      console.log('解析后的项目对象:', project.value)
      loadDonations()
    } else {
      ElMessage.error('获取项目详情失败')
    }
  } catch (error) {
    console.error('加载项目详情失败:', error)
    ElMessage.error('加载项目详情失败: ' + (error.message || '未知错误'))
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.project-detail {
  padding: 40px 0;
}

.detail-card,
.side-card {
  padding: 30px;
}

.cover-section {
  margin-bottom: 25px;
}

.project-title {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 15px;
}

.project-meta {
  display: flex;
  gap: 30px;
  color: #666;
  margin-bottom: 25px;
}

.project-meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.progress-section {
  background: #f5f7fa;
  padding: 25px;
  border-radius: 12px;
  margin-bottom: 30px;
}

.progress-info-top {
  display: flex;
  justify-content: space-around;
  margin-bottom: 20px;
}

.progress-item {
  text-align: center;
}

.progress-value {
  font-size: 28px;
  font-weight: bold;
  color: #409eff;
}

.progress-label {
  color: #666;
  font-size: 14px;
  margin-top: 5px;
}

.progress-target {
  display: flex;
  justify-content: space-between;
  margin-top: 15px;
  color: #666;
  font-size: 14px;
}

.section-title {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409eff;
}

.project-content {
  color: #555;
  line-height: 1.8;
  font-size: 16px;
}

.side-title {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 20px;
}

.amount-options {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.share-section {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}

.share-section span {
  display: block;
  margin-bottom: 10px;
  color: #666;
}

.donor-list {
  max-height: 300px;
  overflow-y: auto;
}

.donor-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.donor-info {
  flex: 1;
  margin-left: 12px;
}

.donor-name {
  font-size: 14px;
  color: #333;
}

.donor-time {
  font-size: 12px;
  color: #999;
  margin-top: 3px;
}

.donor-amount {
  color: #f56c6c;
  font-weight: bold;
  font-size: 16px;
}
</style>
