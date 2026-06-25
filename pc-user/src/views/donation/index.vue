<template>
  <div class="donation">
    <div class="container">
      <h2 class="page-title">旧物捐赠</h2>
      
      <el-row :gutter="30">
        <el-col :span="16">
          <div class="info-card card">
            <h3 class="section-title">捐赠需求清单</h3>
            <div class="demand-list" v-loading="loading">
              <div v-for="item in demandList" :key="item.id" class="demand-item card" 
                   :class="{ 'selected': selectedNeed && selectedNeed.id === item.id }"
                   @click="selectNeed(item)">
                <div class="demand-header">
                  <h4>{{ item.title }}</h4>
                  <el-tag :type="item.priority === '紧急' ? 'danger' : 'primary'">{{ item.priority }}</el-tag>
                </div>
                <p class="demand-desc">{{ item.description }}</p>
                <div class="demand-meta">
                  <span><el-icon><Location /></el-icon> {{ item.area }}</span>
                  <span><el-icon><Box /></el-icon> 需求: {{ item.quantity }}件</span>
                  <span><el-icon><CircleCheck /></el-icon> 已收到: {{ item.received }}件</span>
                </div>
                <el-progress :percentage="Math.min(Math.round((item.received / item.quantity) * 100), 100)" style="margin-top: 15px;" />
              </div>
              <el-empty v-if="!loading && demandList.length === 0" description="暂无捐赠需求" />
            </div>
          </div>
        </el-col>

        <el-col :span="8">
          <div class="action-card card">
            <h3 class="section-title">我要捐赠</h3>
            <el-form :model="donationForm" label-width="80px">
              <el-form-item label="物品名称">
                <el-input v-model="donationForm.title" placeholder="请输入物品名称" />
              </el-form-item>
              <el-form-item label="物品分类">
                <el-select v-model="donationForm.category" placeholder="请选择分类" style="width: 100%;">
                  <el-option label="衣物" value="clothes" />
                  <el-option label="书籍" value="books" />
                  <el-option label="文具" value="stationery" />
                  <el-option label="生活用品" value="daily" />
                  <el-option label="其他" value="other" />
                </el-select>
              </el-form-item>
              <el-form-item label="数量">
                <el-input-number v-model="donationForm.quantity" :min="1" style="width: 100%;" />
              </el-form-item>
              <el-form-item label="成色">
                <el-radio-group v-model="donationForm.condition">
                  <el-radio label="new">全新</el-radio>
                  <el-radio label="good">九成新</el-radio>
                  <el-radio label="normal">八成新</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="描述">
                <el-input v-model="donationForm.description" type="textarea" :rows="4" placeholder="请描述物品情况" />
              </el-form-item>
              <el-form-item label="捐赠方式">
                <el-radio-group v-model="donationForm.method">
                  <el-radio label="express">快递邮寄</el-radio>
                  <el-radio label="dropoff">网点捐赠</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" style="width: 100%;" size="large" @click="handleDonate">提交捐赠</el-button>
              </el-form-item>
            </el-form>
          </div>

          <div class="tips-card card" style="margin-top: 20px;">
            <h3 class="section-title">捐赠须知</h3>
            <ul class="tips-list">
              <li>请确保捐赠物品干净整洁、无破损</li>
              <li>书籍请确保内容健康、无缺页</li>
              <li>衣物请清洗干净并折叠整齐</li>
              <li>我们会对所有捐赠物品进行消毒处理</li>
              <li>捐赠成功后会有物流信息反馈</li>
            </ul>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { getDonateNeedEnabled, submitItemDonation } from '@/api'
import { Location, Box, CircleCheck } from '@element-plus/icons-vue'
import { userInfo } from '@/utils/globalState'

const loading = ref(false)

const donationForm = ref({
  title: '',
  category: '',
  quantity: 1,
  condition: 'good',
  description: '',
  method: 'express'
})

const selectedNeed = ref(null)
const demandList = ref([])

const selectNeed = (item) => {
  selectedNeed.value = item
  // 自动设置分类为需求的分类
  if (item.category) {
    donationForm.value.category = item.category
  }
}

const loadData = async () => {
  loading.value = true
  try {
    console.log('开始加载捐赠需求...')
    const res = await getDonateNeedEnabled()
    console.log('捐赠需求响应:', res)
    if (res.data && res.data.length > 0) {
      demandList.value = res.data.map(item => ({
        id: item.id,
        title: item.title,
        description: item.description,
        category: item.category,
        area: `${item.province}${item.city}${item.district || ''}`,
        quantity: item.totalQuantity,
        received: item.receivedQuantity,
        priority: item.isRecommend ? '紧急' : '普通'
      }))
    }
  } catch (error) {
    console.error('加载捐赠需求失败:', error)
  } finally {
    loading.value = false
  }
}

const handleDonate = async () => {
        const isLoggedIn = window.checkIsLoggedIn ? window.checkIsLoggedIn() : !!localStorage.getItem('token')
        if (!isLoggedIn) {
            ElMessage.warning('请先登录后再进行捐赠')
            if (window.openLoginDialogGlobal) {
                window.openLoginDialogGlobal('login')
            }
            return
        }
        
        if (!selectedNeed.value) {
            ElMessage.warning('请先点击选择要捐赠的需求')
            return
        }
        
        if (!donationForm.value.title || !donationForm.value.category) {
            ElMessage.warning('请填写完整信息')
            return
        }
        try {
            // 构建捐赠数据，匹配后端API要求
            const donateData = {
                needId: selectedNeed.value.id, // 使用选中的需求ID
                itemName: donationForm.value.title,
                itemDesc: donationForm.value.description,
                quantity: donationForm.value.quantity,
                donorName: userInfo.value.nickname || userInfo.value.username || '爱心用户',
                donorPhone: userInfo.value.phone || '未填写',
                shippingType: donationForm.value.method === 'express' ? 'self' : 'pickup',
                trackingNo: 'TEST' + Date.now(), // 模拟物流单号
                pickupAddress: '测试地址', // 模拟取件地址
                isAnonymous: false,
                category: donationForm.value.category,
                condition: donationForm.value.condition
            }
            console.log('提交捐赠数据:', donateData)
            console.log('当前用户信息:', userInfo.value)
            await submitItemDonation(donateData)
            ElMessage.success('捐赠信息提交成功！感谢您的爱心！')
            donationForm.value = {
                title: '',
                category: '',
                quantity: 1,
                condition: 'good',
                description: '',
                method: 'express'
            }
            selectedNeed.value = null
            // 重新加载数据，更新显示
            loadData()
            // 延迟1秒后刷新页面，让用户看到通知
            setTimeout(() => {
                window.location.reload()
            }, 1000)
        } catch (error) {
            console.error('提交捐赠失败:', error)
            ElMessage.error('提交失败，请重试')
        }
    }

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.donation {
  padding: 40px 0;
}

.page-title {
  font-size: 32px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 40px;
  color: #333;
}

.info-card,
.action-card,
.tips-card {
  padding: 30px;
}

.section-title {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 25px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409eff;
}

.demand-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.demand-item {
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s;
}

.demand-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.demand-item.selected {
  border: 2px solid #409eff;
  background: #ecf5ff;
}

.demand-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.demand-header h4 {
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.demand-desc {
  color: #666;
  margin-bottom: 15px;
  line-height: 1.6;
}

.demand-meta {
  display: flex;
  gap: 25px;
  color: #666;
  font-size: 14px;
}

.demand-meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.tips-list {
  list-style: none;
  padding: 0;
}

.tips-list li {
  padding: 10px 0;
  color: #666;
  line-height: 1.6;
  padding-left: 20px;
  position: relative;
}

.tips-list li::before {
  content: '•';
  position: absolute;
  left: 0;
  color: #409eff;
  font-weight: bold;
}
</style>
