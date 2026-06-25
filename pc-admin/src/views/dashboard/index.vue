<template>
  <div class="dashboard">
    <div class="period-selector">
      <el-radio-group v-model="currentPeriod" @change="loadAllData">
        <el-radio-button label="all">全部</el-radio-button>
        <el-radio-button label="day">今日</el-radio-button>
        <el-radio-button label="week">本周</el-radio-button>
        <el-radio-button label="month">本月</el-radio-button>
        <el-radio-button label="year">本年</el-radio-button>
      </el-radio-group>
      <el-button type="primary" @click="exportDonationData" style="margin-left: 20px;">
        <el-icon><Download /></el-icon>导出捐款数据
      </el-button>
    </div>
    
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #409eff">
              <el-icon><Coin /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ formatNumber(stats.totalAmount) }}</div>
              <div class="stat-label">筹款金额</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #67c23a">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ formatNumber(stats.totalUsers) }}</div>
              <div class="stat-label">新增用户</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #e6a23c">
              <el-icon><Box /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ formatNumber(stats.totalProjects) }}</div>
              <div class="stat-label">新增项目</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background: #f56c6c">
              <el-icon><ChatDotRound /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ formatNumber(stats.totalDonations) }}</div>
              <div class="stat-label">捐款次数</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>筹款趋势</span>
            </div>
          </template>
          <div ref="trendChartRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>项目类型分布</span>
            </div>
          </template>
          <div ref="pieChartRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="mt-20">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>待审核项目</span>
              <el-button type="primary" link size="small" @click="goToAudit">查看更多</el-button>
            </div>
          </template>
          <el-table :data="pendingProjects" style="width: 100%">
            <el-table-column prop="title" label="项目标题" />
            <el-table-column prop="targetAmount" label="目标金额" width="120" />
            <el-table-column prop="createTime" label="申请时间" width="180" />
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button type="primary" size="small" @click="goToProjectDetail(row.id)">审核</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { getDashboardStats, getDashboardChartData, getProjectList, getDonationList, exportDonationData as fetchExportData } from '@/api'

// 导出Excel功能 - 获取时间段文本
const getPeriodText = (period) => {
  const map = {
    'all': '全部',
    'day': '今日',
    'week': '本周',
    'month': '本月',
    'year': '本年'
  }
  return map[period] || '全部'
}

// 导出Excel功能
const exportDonationData = async () => {
  try {
    ElMessage.info('正在导出数据，请稍候...')
    
    const res = await fetchExportData(currentPeriod.value)
    
    if (res && res.data) {
      const dataList = res.data
      
      if (!dataList || dataList.length === 0) {
        ElMessage.warning('当前时间段没有捐款数据')
        return
      }
      
      // 创建CSV内容
      let csvContent = '\uFEFF'
      csvContent += 'ID,捐款人,捐款金额,支付方式,支付状态,留言,是否匿名,捐款时间\n'
      
      dataList.forEach(item => {
        const donorName = item.donorName || (item.isAnonymous === 1 ? '匿名用户' : '未知')
        const isAnonymousText = item.isAnonymous === 1 ? '是' : '否'
        const payTypeText = item.payType === 'wechat' ? '微信' : item.payType === 'alipay' ? '支付宝' : item.payType || '未知'
        const payStatusText = item.payStatus === 'success' ? '成功' : item.payStatus === 'pending' ? '处理中' : item.payStatus === 'fail' ? '失败' : '未知'
        const timeText = item.createTime || ''
        
        csvContent += `${item.id},${donorName},${item.amount},${payTypeText},${payStatusText},"${item.message || ''}",${isAnonymousText},${timeText}\n`
      })
      
      // 创建下载链接
      const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' })
      const link = document.createElement('a')
      const url = URL.createObjectURL(blob)
      const periodText = getPeriodText(currentPeriod.value)
      link.setAttribute('href', url)
      link.setAttribute('download', `捐款数据_${periodText}_${new Date().toLocaleDateString().replace(/\//g, '-')}.csv`)
      link.style.visibility = 'hidden'
      document.body.appendChild(link)
      link.click()
      document.body.removeChild(link)
      
      ElMessage.success(`成功导出 ${dataList.length} 条捐款数据！`)
    } else {
      ElMessage.error('获取数据失败，请重试')
    }
  } catch (error) {
    console.error('导出失败:', error)
    ElMessage.error('导出失败，请重试！')
  }
}

const router = useRouter()

const trendChartRef = ref(null)
const pieChartRef = ref(null)
const currentPeriod = ref('all')
let trendChart = null
let pieChart = null

const stats = reactive({
  totalAmount: 0,
  totalUsers: 0,
  totalProjects: 0,
  totalDonations: 0
})

const pendingProjects = ref([])

const loadStats = async () => {
  try {
    console.log('请求统计数据, period:', currentPeriod.value)
    const res = await getDashboardStats(currentPeriod.value)
    console.log('统计数据响应:', res)
    if (res && res.data) {
      stats.totalAmount = res.data.totalAmount || 0
      stats.totalUsers = res.data.totalUsers || 0
      stats.totalProjects = res.data.totalProjects || 0
      stats.totalDonations = res.data.totalDonations || 0
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const loadChartData = async () => {
  try {
    console.log('请求图表数据, period:', currentPeriod.value)
    const res = await getDashboardChartData(currentPeriod.value)
    console.log('图表数据响应:', res)
    if (res && res.data) {
      const chartData = res.data
      console.log('trendLabels:', chartData.trendLabels)
      console.log('trendData:', chartData.trendData)
      console.log('categoryLabels:', chartData.categoryLabels)
      console.log('categoryData:', chartData.categoryData)
      
      if (chartData.trendLabels && chartData.trendData && trendChart) {
        updateTrendChart(chartData.trendLabels, chartData.trendData)
      }
      if (chartData.categoryLabels && chartData.categoryData && pieChart) {
        updatePieChart(chartData.categoryLabels, chartData.categoryData)
      }
    }
  } catch (error) {
    console.error('加载图表数据失败:', error)
  }
}

const loadPendingProjects = async () => {
  try {
    const res = await getProjectList({ status: 'pending', page: 1, pageSize: 5 })
    if (res && res.data && res.data.records) {
      pendingProjects.value = res.data.records.map(item => ({
        id: item.id,
        title: item.title,
        targetAmount: '¥' + Number(item.targetAmount).toLocaleString(),
        createTime: item.createTime
      }))
    }
  } catch (error) {
    console.error('加载待审核项目失败:', error)
  }
}

const goToAudit = () => {
  router.push('/crowd/audit')
}

const goToProjectDetail = (projectId) => {
  router.push(`/crowd/audit?id=${projectId}`)
}

const loadAllData = async () => {
  await loadStats()
  await loadChartData()
}

const formatNumber = (num) => {
  if (!num) return '0'
  return num.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ',')
}

const initTrendChart = () => {
  if (!trendChartRef.value) return
  console.log('初始化趋势图')
  trendChart = echarts.init(trendChartRef.value)
  const defaultLabels = ['1月', '2月', '3月', '4月', '5月', '6月']
  const defaultData = [120000, 230000, 180000, 340000, 290000, 450000]
  updateTrendChart(defaultLabels, defaultData)
}

const updateTrendChart = (labels, data) => {
  if (!trendChart) {
    console.log('趋势图未初始化')
    return
  }
  const numericData = (data || []).map(item => Number(item) || 0)
  console.log('更新趋势图，labels:', labels, 'data:', numericData)
  const option = {
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', data: labels || [] },
    yAxis: { type: 'value' },
    series: [{
      name: '筹款金额',
      type: 'line',
      smooth: true,
      data: numericData,
      areaStyle: { opacity: 0.3 }
    }]
  }
  trendChart.setOption(option, true)
}

const initPieChart = () => {
  if (!pieChartRef.value) return
  console.log('初始化饼图')
  pieChart = echarts.init(pieChartRef.value)
  const defaultLabels = ['医疗救助', '扶贫助困', '灾害救援', '教育救助', '养老救助', '其他']
  const defaultData = [1048, 735, 580, 320, 280, 180]
  updatePieChart(defaultLabels, defaultData)
}

const updatePieChart = (labels, data) => {
  if (!pieChart) {
    console.log('饼图未初始化')
    return
  }
  const numericData = (data || []).map(item => Number(item) || 0)
  console.log('更新饼图，labels:', labels, 'data:', numericData)
  const seriesData = labels.map((label, index) => ({
    name: label,
    value: numericData[index]
  }))
  const option = {
    tooltip: { trigger: 'item' },
    series: [{
      name: '项目类型',
      type: 'pie',
      radius: '60%',
      data: seriesData
    }]
  }
  pieChart.setOption(option, true)
}

onMounted(() => {
  nextTick(() => {
    console.log('初始化图表')
    initTrendChart()
    initPieChart()
    console.log('加载数据')
    loadAllData()
    loadPendingProjects()
  })
})
</script>

<style scoped>
.dashboard {
  padding: 0;
}

.period-selector {
  margin-bottom: 20px;
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  border: none;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 28px;
}

.stat-info {
  margin-left: 20px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-top: 5px;
}

.chart-row {
  margin-bottom: 20px;
}

.chart {
  height: 300px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mt-20 {
  margin-top: 20px;
}
</style>
