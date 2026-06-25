<template>
  <div class="chat">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>咨询记录</span>
          <div>
            <el-select v-model="filterType" placeholder="筛选类型" style="width: 150px; margin-right: 10px">
              <el-option label="全部" value="" />
              <el-option label="AI回复" value="0" />
              <el-option label="转人工" value="1" />
            </el-select>
            <el-button type="primary" @click="loadData">查询</el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" border v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="100" />
        <el-table-column prop="title" label="会话标题" min-width="180" show-overflow-tooltip />
        <el-table-column prop="lastMessage" label="最后消息" min-width="200" show-overflow-tooltip />
        <el-table-column prop="messageCount" label="消息数" width="100" />
        <el-table-column prop="isManual" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isManual === 1 ? 'warning' : 'success'">{{ row.isManual === 1 ? '转人工' : 'AI回复' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">查看对话</el-button>
            <el-button v-if="row.isManual === 0" type="warning" link @click="handleTransfer(row)">转人工</el-button>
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

    <el-dialog v-model="detailDialogVisible" title="对话详情" width="800px">
      <div class="chat-detail">
        <div class="detail-messages">
          <div v-for="(msg, index) in detailMessages" :key="index" :class="['detail-message', msg.role]">
            <div class="message-avatar">
              <el-avatar :size="32" :icon="msg.role === 'user' ? User : ChatDotRound" />
            </div>
            <div class="message-content">
              <div class="message-bubble">{{ msg.content }}</div>
              <div class="message-time">{{ formatTime(msg.createTime) }}</div>
            </div>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, ChatDotRound } from '@element-plus/icons-vue'
import { getChatRecordList, getChatMessages, transferToHuman } from '@/api'

const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterType = ref('')
const loading = ref(false)
const detailDialogVisible = ref(false)
const detailMessages = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const params = { page: page.value, pageSize: pageSize.value }
    if (filterType.value) {
      params.isManual = filterType.value
    }
    const res = await getChatRecordList(params)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

const handleDetail = async (row) => {
  try {
    const res = await getChatMessages(row.id)
    if (res.code === 200) {
      detailMessages.value = res.data || []
      detailDialogVisible.value = true
    }
  } catch (error) {
    console.error('获取对话详情失败:', error)
    ElMessage.error('获取对话详情失败')
  }
}

const handleTransfer = async (row) => {
  ElMessageBox.confirm('确定要将此对话转接人工客服吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await transferToHuman({ sessionId: row.id })
      ElMessage.success('转接成功')
      loadData()
    } catch (error) {
      console.error('转接失败:', error)
      ElMessage.error('转接失败')
    }
  }).catch(() => {})
}

const formatTime = (time) => {
  if (!time) return ''
  return time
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

.chat-detail {
  max-height: 500px;
  overflow-y: auto;
}

.detail-messages {
  padding: 10px 0;
}

.detail-message {
  display: flex;
  margin-bottom: 20px;
  gap: 10px;
}

.detail-message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.message-content {
  max-width: 70%;
}

.message-bubble {
  padding: 10px 14px;
  border-radius: 8px;
  line-height: 1.5;
}

.detail-message.user .message-bubble {
  background: #409eff;
  color: white;
  border-bottom-right-radius: 2px;
}

.detail-message.assistant .message-bubble {
  background: #f0f2f5;
  color: #333;
  border-bottom-left-radius: 2px;
}

.message-time {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}
</style>