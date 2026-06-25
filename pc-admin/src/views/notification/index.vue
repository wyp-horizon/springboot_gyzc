<template>
  <div class="notification-manage">
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm">
        <el-form-item label="通知类型">
          <el-select v-model="searchForm.type" placeholder="请选择" clearable>
            <el-option label="全部" value="" />
            <el-option label="项目审核" value="project_audit" />
            <el-option label="系统公告" value="system" />
            <el-option label="捐款通知" value="donation_complete" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadData">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="action-card">
      <el-button type="primary" @click="openSendDialog">发送系统公告</el-button>
    </el-card>

    <el-card class="table-card">
      <template #header>
        <span>通知列表</span>
      </template>
      <el-table :data="tableData" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag v-if="row.type === 'project_audit'" type="warning">项目审核</el-tag>
            <el-tag v-else-if="row.type === 'system'" type="info">系统公告</el-tag>
            <el-tag v-else-if="row.type === 'donation_complete'" type="success">捐款通知</el-tag>
            <el-tag v-else>{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="接收用户" width="100" />
        <el-table-column prop="isRead" label="已读状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.isRead === 1 ? 'info' : 'warning'">
              {{ row.isRead === 1 ? '已读' : '未读' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="发送时间" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="viewDetail(row)">查看详情</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.pageSize"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>

    <el-dialog
      v-model="sendDialogVisible"
      title="发送系统公告"
      width="600px"
    >
      <el-form :model="sendForm" label-width="100px">
        <el-form-item label="标题" required>
          <el-input v-model="sendForm.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="sendForm.content" type="textarea" :rows="5" placeholder="请输入公告内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sendDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSendNotification" :loading="sending">发送公告</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="detailDialogVisible"
      title="通知详情"
      width="600px"
    >
      <el-descriptions :column="1" border v-if="currentNotification">
        <el-descriptions-item label="ID">{{ currentNotification.id }}</el-descriptions-item>
        <el-descriptions-item label="标题">{{ currentNotification.title }}</el-descriptions-item>
        <el-descriptions-item label="内容">{{ currentNotification.content }}</el-descriptions-item>
        <el-descriptions-item label="类型">
          <el-tag v-if="currentNotification.type === 'project_audit'" type="warning">项目审核</el-tag>
          <el-tag v-else-if="currentNotification.type === 'system'" type="info">系统公告</el-tag>
          <el-tag v-else-if="currentNotification.type === 'donation_complete'" type="success">捐款通知</el-tag>
          <el-tag v-else>{{ currentNotification.type }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="接收用户">{{ currentNotification.userId }}</el-descriptions-item>
        <el-descriptions-item label="已读状态">
          <el-tag :type="currentNotification.isRead === 1 ? 'info' : 'warning'">
            {{ currentNotification.isRead === 1 ? '已读' : '未读' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="发送时间">{{ currentNotification.createTime }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAdminNotificationList, deleteNotification, sendSystemNotification } from '@/api'

const loading = ref(false)
const sending = ref(false)
const tableData = ref([])
const sendDialogVisible = ref(false)
const detailDialogVisible = ref(false)
const currentNotification = ref(null)

const searchForm = ref({
  type: ''
})

const sendForm = ref({
  title: '',
  content: ''
})

const pagination = ref({
  page: 1,
  pageSize: 10,
  total: 0
})

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.value.page,
      pageSize: pagination.value.pageSize,
      ...searchForm.value
    }
    const res = await getAdminNotificationList(params)
    if (res.code === 200) {
      tableData.value = res.data.records || res.data.list || []
      pagination.value.total = res.data.total || 0
    }
  } catch (error) {
    console.error('加载通知列表失败', error)
    ElMessage.error('加载通知列表失败')
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.value = {
    type: ''
  }
  pagination.value.page = 1
  loadData()
}

const openSendDialog = () => {
  sendForm.value = {
    title: '',
    content: ''
  }
  sendDialogVisible.value = true
}

const handleSendNotification = async () => {
  if (!sendForm.value.title || !sendForm.value.content) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  sending.value = true
  try {
    const res = await sendSystemNotification(sendForm.value)
    if (res.code === 200) {
      ElMessage.success('发送成功')
      sendDialogVisible.value = false
      loadData()
    }
  } catch (error) {
    console.error('发送失败', error)
    ElMessage.error('发送失败')
  } finally {
    sending.value = false
  }
}

const viewDetail = (row) => {
  currentNotification.value = row
  detailDialogVisible.value = true
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条通知吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
    await deleteNotification(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败', error)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.notification-manage {
  .search-card {
    margin-bottom: 20px;
  }
  .action-card {
    margin-bottom: 20px;
  }
  .table-card {
    .el-pagination {
      margin-top: 20px;
      display: flex;
      justify-content: flex-end;
    }
  }
}
</style>
