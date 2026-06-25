<template>
  <div class="log">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>系统日志</span>
          <div>
            <el-select v-model="logType" placeholder="日志类型" style="width: 150px; margin-right: 10px">
              <el-option label="全部" value="" />
              <el-option label="登录日志" value="login" />
              <el-option label="操作日志" value="operation" />
              <el-option label="异常日志" value="error" />
            </el-select>
            <el-date-picker
              v-model="dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              style="width: 300px; margin-right: 10px"
            />
            <el-button type="primary" @click="loadData">查询</el-button>
            <el-button type="success" @click="handleExport">导出</el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getLogType(row.type)">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="username" label="操作人" width="120" />
        <el-table-column prop="module" label="模块" width="120" />
        <el-table-column prop="description" label="描述" />
        <el-table-column prop="ip" label="IP地址" width="140" />
        <el-table-column prop="createTime" label="操作时间" width="180" />
      </el-table>
      <el-pagination
        v-model:current-page="page"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const logType = ref('')
const dateRange = ref([])

const getLogType = (type) => {
  const map = { '登录日志': 'success', '操作日志': 'primary', '异常日志': 'danger' }
  return map[type] || 'info'
}

const loadData = async () => {
  tableData.value = [
    { id: 1, type: '登录日志', username: 'admin', module: '系统', description: '管理员登录系统', ip: '192.168.1.100', createTime: '2024-01-15 10:30:00' },
    { id: 2, type: '操作日志', username: 'admin', module: '轮播图', description: '新增轮播图', ip: '192.168.1.100', createTime: '2024-01-15 10:35:00' },
    { id: 3, type: '操作日志', username: 'operator', module: '众筹项目', description: '审核通过众筹项目', ip: '192.168.1.101', createTime: '2024-01-15 11:00:00' },
    { id: 4, type: '异常日志', username: 'system', module: '系统', description: '数据库连接异常', ip: '127.0.0.1', createTime: '2024-01-14 23:00:00' }
  ]
  total.value = tableData.value.length
}

const handleExport = () => {
  ElMessage.success('导出成功')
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
</style>