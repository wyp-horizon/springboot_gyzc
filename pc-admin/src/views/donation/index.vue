<template>
  <div class="donation">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>旧物捐赠管理</span>
          <div>
            <el-select v-model="status" placeholder="状态" style="width: 150px; margin-right: 10px">
              <el-option label="全部" value="" />
              <el-option label="待审核" value="pending" />
              <el-option label="已通过" value="approved" />
              <el-option label="收集中" value="collecting" />
              <el-option label="分拣中" value="sorting" />
              <el-option label="运送中" value="delivering" />
              <el-option label="已完成" value="completed" />
            </el-select>
            <el-button type="primary" @click="loadData">查询</el-button>
          </div>
        </div>
      </template>
      <el-table :data="tableData" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="图片" width="100">
          <template #default="{ row }">
            <el-image v-if="row.images" style="width: 60px; height: 60px" :src="getFirstImage(row.images)" fit="cover" />
          </template>
        </el-table-column>
        <el-table-column prop="title" label="物品名称" width="180" />
        <el-table-column prop="category" label="分类" width="100">
          <template #default="{ row }">
            {{ getCategoryLabel(row.category) }}
          </template>
        </el-table-column>
        <el-table-column prop="userId" label="捐赠人ID" width="120" />
        <el-table-column prop="quantity" label="数量" width="80" />
        <el-table-column prop="condition" label="成色" width="100">
          <template #default="{ row }">
            {{ getConditionLabel(row.condition) }}
          </template>
        </el-table-column>
        <el-table-column label="快递信息" width="180">
          <template #default="{ row }">
            <div v-if="row.expressNo">
              <div>{{ getExpressCompanyLabel(row.expressCompany) }}</div>
              <div style="font-size: 12px; color: #909399;">{{ row.expressNo }}</div>
            </div>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="捐赠时间" width="180" />
        <el-table-column label="操作" width="500" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleDetail(row)">详情</el-button>
            <el-button v-if="row.expressNo" type="info" link @click="handleViewLogistics(row)">物流</el-button>
            <el-button v-if="row.status === 'pending'" type="success" link @click="handleApprove(row)">通过</el-button>
            <el-button v-if="row.status === 'pending'" type="danger" link @click="handleReject(row)">拒绝</el-button>
            <el-button v-if="row.status === 'shipped'" type="primary" link @click="handleCollect(row)">收货</el-button>
            <el-button v-if="row.status === 'collecting'" type="info" link @click="handleSorting(row)">分拣</el-button>
            <el-button v-if="row.status === 'sorting'" type="success" link @click="handleDeliver(row)">运送</el-button>
            <el-button v-if="row.status === 'delivering'" type="primary" link @click="handleReceive(row)">完成</el-button>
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

    <el-dialog v-model="detailVisible" title="捐赠详情" width="700px">
      <el-descriptions v-if="currentItem" :column="2" border>
        <el-descriptions-item label="物品名称">{{ currentItem.title }}</el-descriptions-item>
        <el-descriptions-item label="物品分类">{{ getCategoryLabel(currentItem.category) }}</el-descriptions-item>
        <el-descriptions-item label="捐赠人ID">{{ currentItem.userId }}</el-descriptions-item>
        <el-descriptions-item label="数量">{{ currentItem.quantity }}</el-descriptions-item>
        <el-descriptions-item label="成色">{{ getConditionLabel(currentItem.condition) }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ getStatusLabel(currentItem.status) }}</el-descriptions-item>
        <el-descriptions-item label="捐赠方式">{{ getDonateTypeLabel(currentItem.donateType) }}</el-descriptions-item>
        <el-descriptions-item label="地区">{{ currentItem.province }} {{ currentItem.city }} {{ currentItem.district }}</el-descriptions-item>
        <el-descriptions-item label="收件人">{{ currentItem.receiverName }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ currentItem.receiverPhone }}</el-descriptions-item>
        <el-descriptions-item label="快递公司" v-if="currentItem.expressCompany">{{ getExpressCompanyLabel(currentItem.expressCompany) }}</el-descriptions-item>
        <el-descriptions-item label="快递单号" v-if="currentItem.expressNo">{{ currentItem.expressNo }}</el-descriptions-item>
        <el-descriptions-item label="物品描述" :span="2">{{ currentItem.description }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="deliverFormVisible" title="发货" width="500px">
      <el-form :model="deliverForm" label-width="100px">
        <el-form-item label="快递公司">
          <el-select v-model="deliverForm.expressCompany" placeholder="请选择快递公司" style="width: 100%;">
            <el-option v-for="item in expressCompanyOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="快递单号">
          <el-input v-model="deliverForm.expressNo" placeholder="请输入快递单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="deliverFormVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmDeliver">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="logisticsVisible" title="物流信息" width="600px">
      <div v-if="logisticsData">
        <el-descriptions :column="2" border style="margin-bottom: 20px;">
          <el-descriptions-item label="快递公司">{{ getExpressCompanyLabel(logisticsData.expressCompany) }}</el-descriptions-item>
          <el-descriptions-item label="快递单号">{{ logisticsData.expressNo }}</el-descriptions-item>
        </el-descriptions>
        <el-timeline>
          <el-timeline-item
            v-for="(item, index) in logisticsData.traces"
            :key="index"
            :timestamp="item.time"
            :type="index === logisticsData.traces.length - 1 ? 'primary' : ''"
          >
            <div>
              <div style="font-weight: bold;">{{ item.status }}</div>
              <div style="color: #666;">{{ item.desc }}</div>
            </div>
          </el-timeline-item>
        </el-timeline>
      </div>
      <template #footer>
        <el-button @click="logisticsVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDonateItemList, getDonateItemById, auditDonateItem, sortingDonateItem, deliverDonateItem, receiveDonateItem, updateDonateItem, getLogistics, collectDonateItem } from '@/api/index'

const tableData = ref([])
const page = ref(1)
const pageSize = ref(10)
const total = ref(0)
const status = ref('')
const detailVisible = ref(false)
const currentItem = ref(null)
const logisticsVisible = ref(false)
const logisticsData = ref(null)
const expressCompanyOptions = ref([
  { value: 'shunfeng', label: '顺丰速运' },
  { value: 'yunda', label: '韵达快递' },
  { value: 'zhongtong', label: '中通快递' },
  { value: 'yuantong', label: '圆通快递' },
  { value: 'shentong', label: '申通快递' },
  { value: 'jd', label: '京东物流' },
  { value: 'ems', label: 'EMS' },
  { value: 'other', label: '其他' }
])
const deliverFormVisible = ref(false)
const deliverForm = ref({
  id: null,
  expressCompany: '',
  expressNo: ''
})

const getCategoryLabel = (category) => {
  const map = { 'clothes': '衣物', 'books': '书籍', 'stationery': '文具', 'daily': '生活用品', 'toys': '玩具', 'other': '其他' }
  return map[category] || category
}

const getConditionLabel = (condition) => {
  const map = { 'new': '全新', 'good': '良好', 'normal': '一般' }
  return map[condition] || condition
}

const getStatusLabel = (status) => {
  const map = { 
    'pending': '待审核', 
    'approved': '待发货', 
    'rejected': '已拒绝', 
    'shipped': '已发货',
    'collecting': '已收货', 
    'sorting': '分拣中', 
    'delivering': '运送中', 
    'completed': '已完成' 
  }
  return map[status] || status
}

const getStatusType = (status) => {
  const map = { 
    'pending': 'warning', 
    'approved': 'success', 
    'rejected': 'danger', 
    'shipped': 'primary',
    'collecting': 'info', 
    'sorting': 'info', 
    'delivering': 'warning', 
    'completed': 'success' 
  }
  return map[status] || 'info'
}

const getDonateTypeLabel = (type) => {
  const map = { 'express': '快递上门', 'pickup': '上门网点', 'self': '自行邮寄' }
  return map[type] || type
}

const getFirstImage = (images) => {
  if (!images) return ''
  try {
    const list = JSON.parse(images)
    return list[0] || ''
  } catch (e) {
    return ''
  }
}

const loadData = async () => {
  try {
    const params = {
      page: page.value,
      pageSize: pageSize.value
    }
    if (status.value) {
      params.status = status.value
    }
    const res = await getDonateItemList(params)
    if (res.data) {
      tableData.value = res.data.records || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载数据失败:', error)
    ElMessage.error('加载数据失败')
  }
}

const handleDetail = async (row) => {
  try {
    const res = await getDonateItemById(row.id)
    if (res.data) {
      currentItem.value = res.data
      detailVisible.value = true
    }
  } catch (error) {
    console.error('获取详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

const handleApprove = (row) => {
  ElMessageBox.confirm('确定要通过该捐赠吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      await auditDonateItem({ ...row, status: 'approved' })
      ElMessage.success('审核通过')
      loadData()
    } catch (error) {
      console.error('操作失败:', error)
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleReject = (row) => {
  ElMessageBox.prompt('请输入拒绝原因', '拒绝捐赠', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /\S+/,
    inputErrorMessage: '拒绝原因不能为空'
  }).then(async ({ value }) => {
    try {
      await auditDonateItem({ ...row, status: 'rejected', auditOpinion: value })
      ElMessage.success('已拒绝，原因: ' + value)
      loadData()
    } catch (error) {
      console.error('操作失败:', error)
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleCollect = (row) => {
  ElMessageBox.confirm('确定已收到该捐赠吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await collectDonateItem({ ...row, status: 'collecting' })
      ElMessage.success('收货成功')
      loadData()
    } catch (error) {
      console.error('操作失败：', error)
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleSorting = (row) => {
  ElMessageBox.confirm('确定要开始分拣吗?', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await sortingDonateItem({ ...row, status: 'sorting' })
      ElMessage.success('已开始分拣')
      loadData()
    } catch (error) {
      console.error('操作失败:', error)
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const handleDeliver = (row) => {
  ElMessageBox.confirm('确定要开始运送吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    try {
      await deliverDonateItem({ 
        id: row.id, 
        status: 'delivering', 
        expressCompany: row.expressCompany,
        expressNo: row.expressNo 
      })
      ElMessage.success('已开始运送')
      loadData()
    } catch (error) {
      console.error('操作失败：', error)
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
}

const confirmDeliver = async () => {
  // 这个函数现在不用了，保留着以防后面需要
  if (!deliverForm.value.expressCompany) {
    ElMessage.warning('请选择快递公司')
    return
  }
  if (!deliverForm.value.expressNo) {
    ElMessage.warning('请输入快递单号')
    return
  }
  try {
    await deliverDonateItem({ 
      id: deliverForm.value.id, 
      status: 'delivering', 
      expressCompany: deliverForm.value.expressCompany,
      expressNo: deliverForm.value.expressNo 
    })
    ElMessage.success('发货成功')
    deliverFormVisible.value = false
    loadData()
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  }
}

const handleViewLogistics = async (row) => {
  if (!row.expressNo) {
    ElMessage.warning('暂无物流信息')
    return
  }
  try {
    const res = await getLogistics(row.id)
    if (res.code === 200) {
      logisticsData.value = res.data
      logisticsVisible.value = true
    }
  } catch (error) {
    console.error('获取物流信息失败:', error)
    ElMessage.error('获取物流信息失败')
  }
}

const getExpressCompanyLabel = (code) => {
  const map = {
    'shunfeng': '顺丰速运',
    'yunda': '韵达快递',
    'zhongtong': '中通快递',
    'yuantong': '圆通快递',
    'shentong': '申通快递',
    'jd': '京东物流',
    'ems': 'EMS',
    'other': '其他'
  }
  return map[code] || code
}

const handleReceive = (row) => {
  ElMessageBox.confirm('确定该捐赠已完成吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'success'
  }).then(async () => {
    try {
      await receiveDonateItem({ ...row, status: 'completed' })
      ElMessage.success('捐赠已完成')
      loadData()
    } catch (error) {
      console.error('操作失败：', error)
      ElMessage.error('操作失败')
    }
  }).catch(() => {})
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
