<template>
  <div class="stats">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value">{{ stats.totalSessions || 0 }}</div>
            <div class="stat-label">总会话数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value" style="color: #67c23a">{{ stats.totalKnowledge || 0 }}</div>
            <div class="stat-label">知识库条数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value" style="color: #e6a23c">{{ stats.manualSessions || 0 }}</div>
            <div class="stat-label">转人工会话数</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-item">
            <div class="stat-value" style="color: #f56c6c">{{ stats.totalFeedback || 0 }}</div>
            <div class="stat-label">反馈数</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>功能说明</span>
          </template>
          <div class="info-content">
            <p><strong>总会话数:</strong> 用户与AI客服的所有对话数量</p>
            <p><strong>知识库条数:</strong> 系统收录的常见问题解答</p>
            <p><strong>转人工会话数:</strong> 用户请求人工服务的会话数量</p>
            <p><strong>反馈数:</strong> 用户提交反馈的总数</p>
          </div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>快速操作</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" @click="goToKnowledge">查看知识库</el-button>
            <el-button type="success" @click="goToChat">查看会话记录</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getAIStats } from '@/api'

const router = useRouter()

const stats = ref({
  totalSessions: 0,
  totalKnowledge: 0,
  manualSessions: 0,
  totalFeedback: 0
})

const loadData = async () => {
  try {
    const res = await getAIStats()
    if (res.code === 200) {
      stats.value = res.data || {}
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
    ElMessage.error('加载统计数据失败')
  }
}

const goToKnowledge = () => {
  router.push('/ai/knowledge')
}

const goToChat = () => {
  router.push('/ai/chat')
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.stat-card {
  text-align: center;
}
.stat-item {
  padding: 10px 0;
}
.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
}
.stat-label {
  color: #909399;
  margin-top: 8px;
}

.info-content {
  padding: 10px 0;
}

.info-content p {
  margin: 10px 0;
  line-height: 1.8;
}

.quick-actions {
  display: flex;
  gap: 10px;
  padding: 10px 0;
}
</style>