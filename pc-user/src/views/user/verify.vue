<template>
  <div class="verify-page">
    <div class="container">
      <el-page-header @back="router.back()" content="返回个人中心" style="margin-bottom: 20px" />
      
      <div class="verify-card card">
        <h2 class="page-title">实名认证</h2>
        
        <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
          <el-form-item label="真实姓名" prop="realName">
            <el-input v-model="form.realName" placeholder="请输入真实姓名" />
          </el-form-item>
          
          <el-form-item label="身份证号" prop="idCard">
            <el-input v-model="form.idCard" placeholder="请输入18位身份证号码" />
            <template #help>
              <div class="el-form-item__help">请输入18位身份证号码，最后一位可以是数字或X</div>
            </template>
          </el-form-item>
          
          <el-form-item label="身份证正面" prop="idCardFront">
            <el-upload
              class="uploader"
              :action="''"
              :auto-upload="false"
              :on-change="handleImageUpload"
              :limit="1"
              :file-list="idCardFrontList"
              accept="image/*"
            >
              <el-button type="primary">上传身份证正面</el-button>
              <template #tip>
                <div class="el-upload__tip">请上传清晰的身份证正面照片</div>
              </template>
            </el-upload>
          </el-form-item>
          
          <el-form-item label="身份证反面" prop="idCardBack">
            <el-upload
              class="uploader"
              :action="''"
              :auto-upload="false"
              :on-change="handleImageUpload"
              :limit="1"
              :file-list="idCardBackList"
              accept="image/*"
            >
              <el-button type="primary">上传身份证反面</el-button>
              <template #tip>
                <div class="el-upload__tip">请上传清晰的身份证反面照片</div>
              </template>
            </el-upload>
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" size="large" @click="handleSubmit" :loading="loading" style="width: 200px;">
              提交认证
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { submitVerify } from '@/api'

const router = useRouter()
const formRef = ref(null)
const loading = ref(false)

const form = ref({
  realName: '',
  idCard: '',
  idCardFront: '',
  idCardBack: ''
})

const idCardFrontList = ref([])
const idCardBackList = ref([])

const rules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  idCard: [
    { required: true, message: '请输入身份证号码', trigger: 'blur' },
    { pattern: /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[0-9Xx]$/, message: '请输入正确的身份证号码', trigger: 'blur' }
  ],
  idCardFront: [{ required: true, message: '请上传身份证正面照片', trigger: 'change' }],
  idCardBack: [{ required: true, message: '请上传身份证反面照片', trigger: 'change' }]
}

const handleImageUpload = (file, fileList) => {
  if (file.raw) {
    const reader = new FileReader()
    reader.onload = (e) => {
      if (fileList === idCardFrontList.value) {
        form.value.idCardFront = e.target.result
      } else if (fileList === idCardBackList.value) {
        form.value.idCardBack = e.target.result
      }
    }
    reader.readAsDataURL(file.raw)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        // 调用实名认证API
        await submitVerify(form.value)
        
        ElMessage.success('认证提交成功，等待审核')
        router.push('/user')
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error(error.response?.data?.message || '提交失败，请重试')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.verify-page {
  padding: 40px 0;
}

.verify-card {
  padding: 50px;
  max-width: 600px;
  margin: 0 auto;
}

.page-title {
  font-size: 32px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 40px;
  color: #333;
}

.uploader {
  width: 100%;
}

.el-upload__tip {
  margin-top: 10px;
  color: #999;
  font-size: 14px;
}
</style>