<template>
  <div class="donate-page">
    <div class="container">
      <div class="back-btn" @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </div>
      
      <div class="donate-content">
        <h1 class="page-title">我要捐赠</h1>
        
        <el-form :model="form" :rules="rules" ref="formRef" label-width="120px" class="donate-form">
          <div class="form-section">
            <h3 class="section-title">选择捐赠项目</h3>
            <el-form-item label="捐赠项目" prop="needId">
              <el-select v-model="form.needId" placeholder="请选择捐赠项目" style="width: 100%" @change="handleNeedChange">
                <el-option 
                  v-for="need in needList" 
                  :key="need.id" 
                  :label="need.title" 
                  :value="need.id"
                />
              </el-select>
            </el-form-item>
            <div v-if="selectedNeed" class="selected-need">
              <p><strong>项目描述：</strong>{{ selectedNeed.description?.substring(0, 100) }}...</p>
              <p><strong>所需物品：</strong>{{ selectedNeed.items }}</p>
            </div>
          </div>
          
          <div class="form-section">
            <h3 class="section-title">捐赠物品信息</h3>
            <el-form-item label="物品名称" prop="itemName">
              <el-input v-model="form.itemName" placeholder="请输入捐赠物品名称" />
            </el-form-item>
            <el-form-item label="物品数量" prop="quantity">
              <el-input-number v-model="form.quantity" :min="1" :max="1000" style="width: 100%" />
            </el-form-item>
            <el-form-item label="物品描述" prop="itemDesc">
              <el-input
                v-model="form.itemDesc"
                type="textarea"
                :rows="4"
                placeholder="请描述物品的新旧程度、尺寸等信息..."
              />
            </el-form-item>
          </div>
          
          <div class="form-section">
            <h3 class="section-title">捐赠人信息</h3>
            <el-form-item label="姓名" prop="donorName">
              <el-input v-model="form.donorName" placeholder="请输入您的姓名" />
            </el-form-item>
            <el-form-item label="电话" prop="donorPhone">
              <el-input v-model="form.donorPhone" placeholder="请输入您的联系电话" />
            </el-form-item>
            <el-form-item label="是否匿名" prop="isAnonymous">
              <el-switch v-model="form.isAnonymous" />
              <span style="margin-left: 10px; color: #666;">匿名后您的信息将不会被公开</span>
            </el-form-item>
          </div>
          
          <div class="form-section">
            <h3 class="section-title">物流方式</h3>
            <el-form-item label="物流方式" prop="shippingType">
              <el-radio-group v-model="form.shippingType">
                <el-radio label="self">自行寄送</el-radio>
                <el-radio label="pickup">上门取件</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item v-if="form.shippingType === 'self'" label="物流单号" prop="trackingNo">
              <el-input v-model="form.trackingNo" placeholder="请输入物流单号" />
            </el-form-item>
            <el-form-item v-if="form.shippingType === 'pickup'" label="取件地址" prop="pickupAddress">
              <el-input v-model="form.pickupAddress" placeholder="请输入取件地址" />
            </el-form-item>
            <el-form-item v-if="form.shippingType === 'pickup'" label="取件时间" prop="pickupTime">
              <el-date-picker
                v-model="form.pickupTime"
                type="datetime"
                placeholder="选择取件时间"
                style="width: 100%"
                :disabled-date="disabledDate"
              />
            </el-form-item>
          </div>
          
          <el-form-item>
            <el-button type="primary" size="large" @click="handleSubmit" :loading="loading" style="width: 200px;">
              提交捐赠
            </el-button>
            <el-button size="large" @click="router.back()" style="width: 120px;">
              取消
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getDonateNeedEnabled, submitItemDonation } from '@/api'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const loading = ref(false)
const needList = ref([])

const form = ref({
  needId: null,
  itemName: '',
  quantity: 1,
  itemDesc: '',
  donorName: '',
  donorPhone: '',
  isAnonymous: false,
  shippingType: 'self',
  trackingNo: '',
  pickupAddress: '',
  pickupTime: null
})

const rules = {
  needId: [{ required: true, message: '请选择捐赠项目', trigger: 'change' }],
  itemName: [{ required: true, message: '请输入物品名称', trigger: 'blur' }],
  quantity: [{ required: true, message: '请输入物品数量', trigger: 'blur' }],
  donorName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  donorPhone: [
    { required: true, message: '请输入电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  shippingType: [{ required: true, message: '请选择物流方式', trigger: 'change' }],
  trackingNo: [
    { required: true, message: '请输入物流单号', trigger: 'blur' }
  ],
  pickupAddress: [
    { required: true, message: '请输入取件地址', trigger: 'blur' }
  ],
  pickupTime: [
    { required: true, message: '请选择取件时间', trigger: 'change' }
  ]
}

const selectedNeed = computed(() => {
  return needList.value.find(n => n.id === form.value.needId)
})

const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7
}

const loadNeedList = async () => {
  try {
    const res = await getDonateNeedEnabled()
    if (res.data) {
      needList.value = res.data
    }
  } catch (error) {
    console.error('加载需求列表失败:', error)
  }
}

const handleNeedChange = () => {
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  const currentRules = { ...rules }
  if (form.value.shippingType === 'self') {
    delete currentRules.pickupAddress
    delete currentRules.pickupTime
  } else {
    delete currentRules.trackingNo
  }
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await submitItemDonation(form.value)
        ElMessage.success('捐赠提交成功！请按照提示寄送物品')
        router.push('/user')
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('提交失败，请重试')
      } finally {
        loading.value = false
      }
    }
  })
}

onMounted(() => {
  loadNeedList()
  if (route.query.needId) {
    form.value.needId = parseInt(route.query.needId)
  }
})
</script>

<style scoped>
.donate-page {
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

.donate-content {
  background: white;
  padding: 50px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.page-title {
  font-size: 32px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 40px;
  color: #333;
}

.donate-form {
  max-width: 700px;
  margin: 0 auto;
}

.form-section {
  margin-bottom: 40px;
  padding-bottom: 30px;
  border-bottom: 1px solid #eee;
}

.form-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.section-title {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 25px;
  padding-left: 12px;
  border-left: 4px solid #667eea;
}

.selected-need {
  background: #f8f9fa;
  padding: 15px 20px;
  border-radius: 8px;
  margin-top: -10px;
}

.selected-need p {
  margin: 8px 0;
  font-size: 14px;
  color: #666;
}
</style>
