<template>
  <div class="withdraw">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>提现审核</span>
          <div>
            <el-select v-model="status" placeholder="审核状态" style="width: 150px; margin-right: 10px">
              <el-option label="全部" value="" />
              <el-option label="待审核" value="pending" />
              <el-option label="已通过" value="approved" />
              <el-option label="已拒绝" value="rejected" />
            </el-select>
            <el-button type="primary" @click="loadData">查询</el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="orderNo" label="提现单号" width="180" />
        <el-table-column prop="projectTitle" label="项目名称" min-width="200" />
        <el-table-column prop="initiator" label="发起人" width="120" />
        <el-table-column prop="amount" label="提现金额" width="120">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold">¥{{ row.amount }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="bankName" label="收款银行" width="120" />
        <el-table-column prop="bankAccount" label="银行账号" width="180" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="250" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button v-if="row.status === '待审核'" type="success" link @click="handleApprove(row)">通过打款</el-button>
            <el-button v-if="row.status === '待审核'" type="danger" link @click="handleReject(row)">拒绝</el-button>
          </template>
        </el-table-column>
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
import { ElMessage, ElMessageBox } from 'element-plus'

const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const status = ref('')

const getStatusType = (status) => {
  const map = { '待审核': 'warning', '已通过': 'success', '已拒绝': 'danger', '已打款': 'primary' }
  return map[status] || 'info'
}

const loadData = async () => {
  tableData.value = [
    { id: 1, orderNo: 'WD20240115001', projectTitle: '白血病患儿求助', initiator: '张三', amount: 100000, bankName: '中国工商银行', bankAccount: '6222021234567890123', status: '待审核', createTime: '2024-01-15 10:00:00' },
    { id: 2, orderNo: 'WD20240114001', projectTitle: '贫困山区校舍重建', initiator: '李四', amount: 50000, bankName: '中国建设银行', bankAccount: '6227001234567890456', status: '已打款', createTime: '2024-01-14 14:00:00' },
    { id: 3, orderNo: 'WD20240113001', projectTitle: '孤寡老人赡养', initiator: '王五', amount: 30000, bankName: '中国农业银行', bankAccount: '6228481234567890789', status: '已拒绝', createTime: '2024-01-13 09:00:00' }
  ]
  total.value = tableData.value.length
}

const handleDetail = (row) => {
  ElMessage.info('查看提现详情: ' + row.orderNo)
}

const handleApprove = (row) => {
  ElMessageBox.confirm(`确定要通过该提现申请并打款 ¥${row.amount} 吗?`, '提示', {
    confirmButtonText: '确定打款',
    cancelButtonText: '取消',
    type: 'success'
  }).then(() => {
    ElMessage.success('打款成功')
  })
}

const handleReject = (row) => {
  ElMessageBox.prompt('请输入拒绝原因', '拒绝提现', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /\S+/,
    inputErrorMessage: '拒绝原因不能为空'
  }).then(({ value }) => {
    ElMessage.success('已拒绝，原因: ' + value)
  })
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