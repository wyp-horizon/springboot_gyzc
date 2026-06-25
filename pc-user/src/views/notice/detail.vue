<template>
  <div class="notice-detail">
    <div class="container">
      <div class="back-btn" @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </div>
      
      <div class="notice-content" v-loading="loading">
        <h1 class="notice-title">{{ notice.title }}</h1>
        <div class="notice-meta">
          <span class="notice-type" :class="notice.type">{{ getNoticeTypeName(notice.type) }}</span>
          <span class="notice-time">{{ formatDate(notice.publishTime) }}</span>
          <span class="notice-views">浏览 {{ notice.viewCount || 0 }}</span>
        </div>
        <div class="notice-body" v-html="notice.content"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getNoticeDetail } from '@/api'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const notice = ref({})

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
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

const loadNotice = async () => {
  loading.value = true
  try {
    const res = await getNoticeDetail(route.params.id)
    if (res.data) {
      notice.value = res.data
    }
  } catch (error) {
    console.error('加载公告失败:', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadNotice()
})
</script>

<style scoped>
.notice-detail {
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

.notice-content {
  background: white;
  padding: 50px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.notice-title {
  font-size: 32px;
  font-weight: bold;
  color: #333;
  margin-bottom: 20px;
  line-height: 1.4;
}

.notice-meta {
  display: flex;
  align-items: center;
  gap: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
  margin-bottom: 30px;
}

.notice-type {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
  color: white;
}

.notice-type.system {
  background: #909399;
}

.notice-type.activity {
  background: #e6a23c;
}

.notice-type.notice {
  background: #409eff;
}

.notice-type.news {
  background: #67c23a;
}

.notice-time,
.notice-views {
  color: #999;
  font-size: 14px;
}

.notice-body {
  font-size: 16px;
  line-height: 1.8;
  color: #333;
}

.notice-body :deep(img) {
  max-width: 100%;
  height: auto;
}
</style>
