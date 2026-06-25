<template>
  <div class="notification-page">
    <div class="container">
      <div class="page-header">
        <h1>消息通知</h1>
        <div class="header-actions">
          <span class="unread-count" v-if="unreadCount > 0">
            {{ unreadCount }} 条未读
          </span>
          <el-button type="primary" size="small" @click="markAllRead" v-if="unreadCount > 0">
            全部已读
          </el-button>
        </div>
      </div>

      <div class="tabs">
        <el-tabs v-model="activeTab" @tab-change="loadNotifications">
          <el-tab-pane label="全部" name="all"></el-tab-pane>
          <el-tab-pane label="项目通知" name="project_audit"></el-tab-pane>
          <el-tab-pane label="系统公告" name="system"></el-tab-pane>
          <el-tab-pane label="捐款通知" name="donation_complete"></el-tab-pane>
          <el-tab-pane label="捐赠通知" name="donation"></el-tab-pane>
        </el-tabs>
      </div>

      <div class="notification-list" v-loading="loading">
        <el-empty v-if="notifications.length === 0 && !loading" description="暂无通知"></el-empty>
        
        <div v-for="notification in notifications" :key="notification.id" 
             class="notification-item" 
             :class="{ unread: notification.isRead === 0 }"
             @click="handleNotificationClick(notification)">
          <div class="notification-icon">
            <el-icon v-if="notification.type === 'project_audit'"><Document /></el-icon>
            <el-icon v-else-if="notification.type === 'system'"><Bell /></el-icon>
            <el-icon v-else-if="notification.type === 'donation_complete'"><Coin /></el-icon>
            <el-icon v-else-if="notification.type === 'donation'"><Box /></el-icon>
            <el-icon v-else><Message /></el-icon>
          </div>
          <div class="notification-content">
            <div class="notification-title">
              {{ notification.title }}
              <el-tag v-if="notification.isRead === 0" size="small" type="danger">未读</el-tag>
            </div>
            <div class="notification-text">{{ notification.content }}</div>
            <div class="notification-time">{{ formatTime(notification.createTime) }}</div>
          </div>
          <div class="notification-action">
            <el-button 
              type="primary" 
              size="small" 
              @click.stop="handleEditProject(notification)" 
              v-if="notification.type === 'project_audit' && notification.relatedId"
            >
              编辑项目
            </el-button>
            <el-button type="danger" size="small" circle @click.stop="handleDeleteNotification(notification.id)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
      </div>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.page"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadNotifications"
          @current-change="loadNotifications"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Document, Bell, Coin, Message, Delete, Box
} from '@element-plus/icons-vue'
import {
  getNotificationList, getUnreadCount, markAsRead, markAllAsRead, deleteNotification as deleteNotificationApi
} from '@/api'

const router = useRouter()
const activeTab = ref('all')
const loading = ref(false)
const notifications = ref([])
const unreadCount = ref(0)

const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const time = new Date(timeStr)
  const now = new Date()
  const diff = now - time
  const minutes = Math.floor(diff / (1000 * 60))
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 30) return `${days}天前`
  
  return timeStr.substring(0, 10)
}

const loadNotifications = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.value.page,
      pageSize: pagination.value.pageSize
    }
    if (activeTab.value !== 'all') {
      params.type = activeTab.value
    }
    
    const res = await getNotificationList(params)
    if (res.code === 200) {
      notifications.value = res.data.records || []
      pagination.value.total = res.data.total || 0
    }
  } catch (error) {
    console.error('加载通知失败', error)
    ElMessage.error('加载通知失败')
  } finally {
    loading.value = false
  }
}

const loadUnreadCount = async () => {
  try {
    const res = await getUnreadCount()
    if (res.code === 200) {
      unreadCount.value = res.data
    }
  } catch (error) {
    console.error('获取未读数量失败', error)
  }
}

const handleNotificationClick = async (notification) => {
  if (notification.isRead === 0) {
    await markAsRead(notification.id)
    notification.isRead = 1
    unreadCount.value = Math.max(0, unreadCount.value - 1)
  }
  
  if (notification.relatedType === 'project' && notification.relatedId) {
    router.push(`/project/${notification.relatedId}`)
  }
}

const handleEditProject = (notification) => {
  if (notification.isRead === 0) {
    markAsRead(notification.id).then(() => {
      notification.isRead = 1
      unreadCount.value = Math.max(0, unreadCount.value - 1)
    })
  }
  router.push(`/project/edit/${notification.relatedId}`)
}

const markAllRead = async () => {
  try {
    await ElMessageBox.confirm('确定标记所有通知为已读吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    await markAllAsRead()
    notifications.value.forEach(n => n.isRead = 1)
    unreadCount.value = 0
    ElMessage.success('已全部标记为已读')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const handleDeleteNotification = async (id) => {
  try {
    await ElMessageBox.confirm('确定删除这条通知吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    await deleteNotificationApi(id)
    notifications.value = notifications.value.filter(n => n.id !== id)
    ElMessage.success('删除成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadNotifications()
  loadUnreadCount()
})
</script>

<style scoped lang="scss">
.notification-page {
  padding: 40px 0;
  background: #f5f7fa;
  min-height: calc(100vh - 200px);
}

.container {
  max-width: 900px;
  margin: 0 auto;
  padding: 0 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  background: white;
  padding: 20px 30px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);

  h1 {
    font-size: 28px;
    font-weight: bold;
    color: #333;
    margin: 0;
  }
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 15px;

  .unread-count {
    color: #f56c6c;
    font-weight: bold;
  }
}

.tabs {
  background: white;
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

.notification-list {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}

.notification-item {
  display: flex;
  align-items: flex-start;
  padding: 20px 30px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.3s;

  &:last-child {
    border-bottom: none;
  }

  &:hover {
    background: #f9fafc;
  }

  &.unread {
    background: #fff7f7;
  }
}

.notification-icon {
  margin-right: 20px;
  font-size: 24px;
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border-radius: 50%;
  color: white;
  flex-shrink: 0;
}

.notification-content {
  flex: 1;
  min-width: 0;
}

.notification-title {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 8px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.notification-text {
  font-size: 14px;
  color: #666;
  line-height: 1.6;
  margin-bottom: 8px;
}

.notification-time {
  font-size: 12px;
  color: #999;
}

.notification-action {
  flex-shrink: 0;
  margin-left: 15px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
  background: white;
  padding: 20px 30px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.08);
}
</style>
