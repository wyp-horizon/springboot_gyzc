<template>
  <div class="contact-page">
    <div class="container">
      <div class="back-btn" @click="router.back()">
        <el-icon><ArrowLeft /></el-icon>
        返回
      </div>
      
      <div class="contact-content">
        <h1 class="page-title">联系客服</h1>
        
        <el-row :gutter="40">
          <el-col :span="12">
            <div class="contact-info">
              <h2 class="section-title">联系方式</h2>
              
              <div class="info-item">
                <div class="info-icon">
                  <el-icon><Phone /></el-icon>
                </div>
                <div class="info-text">
                  <h3>客服热线</h3>
                  <p>400-888-8888</p>
                  <span>工作日 9:00-18:00</span>
                </div>
              </div>
              
              <div class="info-item">
                <div class="info-icon">
                  <el-icon><Message /></el-icon>
                </div>
                <div class="info-text">
                  <h3>电子邮箱</h3>
                  <p>service@charity.com</p>
                  <span>24小时内回复</span>
                </div>
              </div>
              
              <div class="info-item">
                <div class="info-icon">
                  <el-icon><Location /></el-icon>
                </div>
                <div class="info-text">
                  <h3>办公地址</h3>
                  <p>北京市朝阳区公益大厦18层</p>
                  <span>欢迎来访</span>
                </div>
              </div>
              
              <div class="info-item">
                <div class="info-icon">
                  <el-icon><ChatDotRound /></el-icon>
                </div>
                <div class="info-text">
                  <h3>在线客服</h3>
                  <p>点击右下角悬浮窗</p>
                  <span>AI客服24小时在线</span>
                </div>
              </div>
            </div>
          </el-col>
          
          <el-col :span="12">
            <div class="contact-form">
              <h2 class="section-title">留言反馈</h2>
              <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
                <el-form-item label="姓名" prop="name">
                  <el-input v-model="form.name" placeholder="请输入您的姓名" />
                </el-form-item>
                <el-form-item label="电话" prop="phone">
                  <el-input v-model="form.phone" placeholder="请输入您的电话" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="form.email" placeholder="请输入您的邮箱" />
                </el-form-item>
                <el-form-item label="类型" prop="type">
                  <el-select v-model="form.type" placeholder="请选择反馈类型" style="width: 100%">
                    <el-option label="项目咨询" value="project" />
                    <el-option label="捐款问题" value="donation" />
                    <el-option label="投诉建议" value="suggestion" />
                    <el-option label="其他" value="other" />
                  </el-select>
                </el-form-item>
                <el-form-item label="内容" prop="content">
                  <el-input
                    v-model="form.content"
                    type="textarea"
                    :rows="6"
                    placeholder="请详细描述您的问题或建议..."
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleSubmit" :loading="loading" style="width: 100%">
                    提交留言
                  </el-button>
                </el-form-item>
              </el-form>
            </div>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft, Phone, Message, Location, ChatDotRound } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = ref({
  name: '',
  phone: '',
  email: '',
  type: '',
  content: ''
})

const rules = {
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [
    { required: true, message: '请输入电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  type: [{ required: true, message: '请选择反馈类型', trigger: 'change' }],
  content: [
    { required: true, message: '请输入留言内容', trigger: 'blur' },
    { min: 10, message: '留言内容至少10个字符', trigger: 'blur' }
  ]
}

const handleSubmit = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        await new Promise(resolve => setTimeout(resolve, 1000))
        ElMessage.success('留言提交成功，我们会尽快与您联系！')
        form.value = {
          name: '',
          phone: '',
          email: '',
          type: '',
          content: ''
        }
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('提交失败，请重试')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.contact-page {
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

.contact-content {
  background: white;
  padding: 50px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.page-title {
  font-size: 36px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 50px;
  color: #333;
}

.section-title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 30px;
}

.contact-info {
  padding-right: 20px;
}

.info-item {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
  transition: all 0.3s;
}

.info-item:hover {
  transform: translateX(5px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.info-icon {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.info-icon .el-icon {
  font-size: 28px;
  color: white;
}

.info-text h3 {
  font-size: 16px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.info-text p {
  font-size: 18px;
  color: #667eea;
  font-weight: bold;
  margin-bottom: 5px;
}

.info-text span {
  font-size: 13px;
  color: #999;
}

.contact-form {
  padding-left: 20px;
  border-left: 1px solid #eee;
}
</style>
