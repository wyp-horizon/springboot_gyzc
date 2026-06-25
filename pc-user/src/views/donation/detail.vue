<template>
  <div class="donation-detail">
    <div class="container">
      <div class="back-btn" @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </div>
      
      <div class="detail-content" v-loading="loading">
        <el-row :gutter="40">
          <el-col :span="16">
            <div class="detail-main">
              <div class="detail-cover" :style="{ backgroundImage: `url(${need.coverImage})` }"></div>
              <h1 class="detail-title">{{ need.title }}</h1>
              <div class="detail-meta">
                <span class="meta-item">
                  <el-icon><Location /></el-icon>
                  {{ need.province }}{{ need.city }}{{ need.district }}
                </span>
                <span class="meta-item">
                  <el-icon><School /></el-icon>
                  {{ need.schoolName }}
                </span>
                <span class="meta-item">
                  <el-icon><Calendar /></el-icon>
                  {{ formatDate(need.createTime) }}
                </span>
              </div>
              
              <div class="progress-section">
                <div class="progress-info">
                  <div class="progress-item">
                    <span class="progress-label">已收到</span>
                    <span class="progress-value">{{ need.receivedQuantity || 0 }}</span>
                  </div>
                  <div class="progress-item">
                    <span class="progress-label">目标数量</span>
                    <span class="progress-value">{{ need.totalQuantity || 0 }}</span>
                  </div>
                  <div class="progress-item">
                    <span class="progress-label">完成度</span>
                    <span class="progress-value">{{ getProgress() }}%</span>
                  </div>
                </div>
                <el-progress :percentage="getProgress()" :color="getProgressColor()" />
              </div>
              
              <div class="detail-section">
                <h3 class="section-title">需求详情</h3>
                <div class="detail-text" v-html="need.description"></div>
              </div>
              
              <div class="detail-section">
                <h3 class="section-title">所需物品</h3>
                <div class="items-list">
                  <el-tag v-for="(item, index) in need.items?.split(',')" :key="index" class="item-tag">
                    {{ item }}
                  </el-tag>
                </div>
              </div>
              
              <div class="detail-section">
                <h3 class="section-title">联系方式</h3>
                <div class="contact-info">
                  <p><strong>联系人：</strong>{{ need.contactName }}</p>
                  <p><strong>联系电话：</strong>{{ need.contactPhone }}</p>
                  <p><strong>收货地址：</strong>{{ need.province }}{{ need.city }}{{ need.district }}{{ need.address }}</p>
                </div>
              </div>
            </div>
          </el-col>
          
          <el-col :span="8">
            <div class="detail-sidebar">
              <div class="donate-card">
                <h3>我要捐赠</h3>
                <div class="donate-stats">
                  <div class="stat">
                    <span class="stat-num">{{ need.receivedQuantity || 0 }}</span>
                    <span class="stat-label">已收到</span>
                  </div>
                  <div class="stat">
                    <span class="stat-num">{{ need.totalQuantity || 0 }}</span>
                    <span class="stat-label">目标</span>
                  </div>
                </div>
                <el-button type="primary" size="large" style="width: 100%" @click="handleDonate">
                  立即捐赠
                </el-button>
              </div>
              
              <div class="share-card">
                <h3>分享给朋友</h3>
                <div class="share-buttons">
                  <el-button circle><el-icon><ChatDotRound /></el-icon></el-button>
                  <el-button circle><el-icon><Share /></el-icon></el-button>
                  <el-button circle><el-icon><Star /></el-icon></el-button>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowLeft, Location, School, Calendar, ChatDotRound, Share, Star } from '@element-plus/icons-vue'
import { getDonateNeedDetail } from '@/api'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const need = ref({})

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const getProgress = () => {
  if (!need.value.totalQuantity) return 0
  return Math.min(Math.round((need.value.receivedQuantity / need.value.totalQuantity) * 100), 100)
}

const getProgressColor = () => {
  const p = getProgress()
  if (p >= 100) return '#67c23a'
  if (p >= 50) return '#e6a23c'
  return '#409eff'
}

const loadNeed = async () => {
  loading.value = true
  try {
    const res = await getDonateNeedDetail(route.params.id)
    if (res.data) {
      need.value = res.data
    }
  } catch (error) {
    console.error('加载需求详情失败:', error)
  } finally {
    loading.value = false
  }
}

const handleDonate = () => {
  router.push(`/donation/donate?needId=${route.params.id}`)
}

onMounted(() => {
  loadNeed()
})
</script>

<style scoped>
.donation-detail {
  padding: 40px 0;
}

.back-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #666;
  cursor: pointer;
  margin-bottom: 30px;
  transition: color 0.3s;
}

.back-btn:hover {
  color: #409eff;
}

.detail-content {
  background: white;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.detail-cover {
  width: 100%;
  height: 400px;
  background-size: cover;
  background-position: center;
  background-color: #f0f0f0;
  border-radius: 12px;
  margin-bottom: 30px;
}

.detail-title {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 20px;
}

.detail-meta {
  display: flex;
  gap: 30px;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #666;
  font-size: 14px;
}

.progress-section {
  background: #f8f9fa;
  padding: 25px;
  border-radius: 12px;
  margin-bottom: 30px;
}

.progress-info {
  display: flex;
  justify-content: space-around;
  margin-bottom: 15px;
}

.progress-item {
  text-align: center;
}

.progress-label {
  display: block;
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.progress-value {
  display: block;
  font-size: 24px;
  font-weight: bold;
  color: #667eea;
}

.detail-section {
  margin-bottom: 30px;
}

.section-title {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 15px;
  padding-left: 12px;
  border-left: 4px solid #667eea;
}

.detail-text {
  font-size: 15px;
  line-height: 1.8;
  color: #666;
}

.items-list {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.item-tag {
  font-size: 14px;
  padding: 8px 16px;
}

.contact-info p {
  font-size: 15px;
  color: #666;
  margin-bottom: 10px;
}

.detail-sidebar {
  position: sticky;
  top: 100px;
}

.donate-card {
  background: white;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.donate-card h3 {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 20px;
  text-align: center;
}

.donate-stats {
  display: flex;
  justify-content: space-around;
  margin-bottom: 20px;
  padding: 15px 0;
  background: #f8f9fa;
  border-radius: 8px;
}

.stat {
  text-align: center;
}

.stat-num {
  display: block;
  font-size: 24px;
  font-weight: bold;
  color: #667eea;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 13px;
  color: #666;
}

.share-card {
  background: white;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.share-card h3 {
  font-size: 18px;
  font-weight: bold;
  color: #333;
  margin-bottom: 15px;
  text-align: center;
}

.share-buttons {
  display: flex;
  justify-content: center;
  gap: 15px;
}
</style>
