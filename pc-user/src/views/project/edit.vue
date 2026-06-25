<template>
  <div class="project-edit">
    <div class="container">
      <h1 class="page-title">编辑项目</h1>
      
      <el-form :model="form" :rules="rules" ref="formRef" label-width="140px" class="edit-form">
        <el-form-item label="项目标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入项目标题" maxlength="200" show-word-limit />
        </el-form-item>
        
        <el-form-item label="项目分类" prop="category">
          <el-select v-model="form.category" placeholder="请选择项目分类" style="width: 100%" @change="handleCategoryChange">
            <el-option label="医疗救助" value="disease" />
            <el-option label="扶贫助困" value="poverty" />
            <el-option label="灾害救援" value="disaster" />
            <el-option label="教育救助" value="education" />
            <el-option label="养老救助" value="elderly" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="封面图片" prop="coverImage">
          <el-upload
            class="cover-uploader"
            action="#"
            :show-file-list="false"
            :before-upload="() => false"
            :on-change="(file) => handleCoverChange(file)"
          >
            <img v-if="form.coverImage" :src="form.coverImage" class="cover-image" />
            <el-icon v-else class="cover-uploader-icon"><Plus /></el-icon>
          </el-upload>
        </el-form-item>
        
        <el-form-item label="目标金额" prop="targetAmount">
          <el-input-number v-model="form.targetAmount" :min="100" :max="10000000" style="width: 100%" />
          <span style="margin-left: 10px; color: #999;">元</span>
        </el-form-item>
        
        <el-form-item label="筹款天数" prop="days">
          <el-input-number v-model="form.days" :min="7" :max="365" style="width: 100%" />
          <span style="margin-left: 10px; color: #999;">天</span>
        </el-form-item>
        
        <el-form-item label="项目描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="6"
            placeholder="请详细描述您的项目..."
          />
        </el-form-item>
        
        <el-divider content-position="left">受益人信息</el-divider>
        
        <el-form-item label="受益人姓名" prop="beneficiaryName">
          <el-input v-model="form.beneficiaryName" placeholder="请输入受益人姓名" />
        </el-form-item>
        
        <el-form-item label="与受益人关系" prop="beneficiaryRelation">
          <el-input v-model="form.beneficiaryRelation" placeholder="请输入与受益人关系" />
        </el-form-item>
        
        <el-form-item label="省份" prop="province">
          <el-select 
            v-model="selectedProvince" 
            placeholder="请选择省份" 
            style="width: 100%" 
            @change="handleProvinceChange"
            filterable
          >
            <el-option 
              v-for="province in sortedAreaData" 
              :key="province.name" 
              :label="province.name" 
              :value="province.name" 
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="城市" prop="city">
          <el-select 
            v-model="selectedCity" 
            placeholder="请先选择省份" 
            style="width: 100%" 
            :disabled="!selectedProvince"
            @change="handleCityChange"
            filterable
          >
            <el-option 
              v-for="city in cityOptions" 
              :key="city.name" 
              :label="city.name" 
              :value="city.name" 
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="区县" prop="district">
          <el-select 
            v-model="selectedDistrict" 
            placeholder="请先选择城市" 
            style="width: 100%" 
            :disabled="!selectedCity"
            @change="handleDistrictChange"
            filterable
          >
            <el-option 
              v-for="district in districtOptions" 
              :key="district" 
              :label="district" 
              :value="district" 
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="详细地址" prop="address">
          <el-input v-model="form.address" placeholder="请输入详细地址" />
        </el-form-item>
        
        <el-divider content-position="left">证明材料</el-divider>
        
        <div class="proof-materials" v-if="currentCategoryInfo">
          <div class="material-info">
            <h4>{{ currentCategoryInfo.name }}</h4>
            <p class="material-desc">{{ currentCategoryInfo.desc }}</p>
            
            <div class="required-materials">
              <h5>必选材料：</h5>
              <div v-for="(material, index) in currentCategoryInfo.required" :key="`required-${index}`">
                <p class="material-name">{{ material }}</p>
                <el-upload
                  class="material-uploader"
                  action="#"
                  :show-file-list="false"
                  :before-upload="() => false"
                  :on-change="(file) => handleMaterialChange(file, `required-${index}`)"
                >
                  <img v-if="form.materials[`required-${index}`]" :src="form.materials[`required-${index}`]" class="material-image" />
                  <el-icon v-else class="material-uploader-icon"><Plus /></el-icon>
                </el-upload>
              </div>
            </div>
            
            <div class="optional-materials" v-if="currentCategoryInfo.optional && currentCategoryInfo.optional.length > 0">
              <h5>补充材料（可选）：</h5>
              <div v-for="(material, index) in currentCategoryInfo.optional" :key="`optional-${index}`">
                <p class="material-name">{{ material }}</p>
                <el-upload
                  class="material-uploader"
                  action="#"
                  :show-file-list="false"
                  :before-upload="() => false"
                  :on-change="(file) => handleMaterialChange(file, `optional-${index}`)"
                >
                  <img v-if="form.materials[`optional-${index}`]" :src="form.materials[`optional-${index}`]" class="material-image" />
                  <el-icon v-else class="material-uploader-icon"><Plus /></el-icon>
                </el-upload>
              </div>
            </div>
          </div>
        </div>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">重新提交审核</el-button>
          <el-button @click="router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { createProject, getUserInfo, getProjectById, updateProject } from '@/api'
import { sortedAreaData } from '@/data/areaData.js'

const router = useRouter()
const route = useRoute()
const formRef = ref(null)
const loading = ref(false)
const userInfo = ref({})
const projectId = ref(route.params.id)

const categoryMaterials = {
  disease: {
    name: '医疗救助',
    desc: '证明受助人的患病事实和治疗费用需求，是医疗类项目的核心证明。',
    required: [
      '医院出具的疾病诊断证明书照片',
      '住院/手术通知书照片'
    ],
    optional: [
      '医院收费票据',
      '医保结算单'
    ]
  },
  poverty: {
    name: '扶贫助困',
    desc: '证明受助人家庭经济困难，符合帮扶标准。',
    required: [
      '低保证/特困人员救助供养证照片',
      '村委会/居委会开具的贫困证明照片'
    ],
    optional: [
      '家庭收入证明',
      '建档立卡贫困户证明'
    ]
  },
  disaster: {
    name: '灾害救援',
    desc: '证明灾害发生的真实性和受助人的损失情况。',
    required: [
      '当地政府/村委会出具的受灾证明',
      '现场受灾照片（房屋损毁、财产损失）'
    ],
    optional: [
      '受灾现场的新闻报道截图'
    ]
  },
  education: {
    name: '教育救助',
    desc: '证明受助人的就学需求和家庭经济困难情况。',
    required: [
      '录取通知书/学生证照片',
      '学校出具的学费缴纳通知单',
      '家庭贫困证明'
    ],
    optional: [
      '学生在校表现证明'
    ]
  },
  elderly: {
    name: '养老救助',
    desc: '证明受助人的养老护理需求和经济困难情况。',
    required: [
      '老人身份证照片',
      '养老院出具的入住/护理费用通知单',
      '无子女/失独证明（如适用）'
    ],
    optional: [
      '社区开具的独居/困难老人证明'
    ]
  },
  other: {
    name: '其他',
    desc: '根据具体项目类型提交对应证明。',
    required: [
      '项目相关证明材料1'
    ],
    optional: [
      '项目相关证明材料2'
    ]
  }
}

const form = ref({
  title: '',
  category: '',
  coverImage: '',
  targetAmount: null,
  days: 180,
  description: '',
  beneficiaryName: '',
  beneficiaryRelation: '',
  province: '',
  city: '',
  district: '',
  address: '',
  materials: {}
})

// 级联选择器相关
const selectedProvince = ref(null)
const selectedCity = ref(null)
const selectedDistrict = ref(null)

const cityOptions = computed(() => {
  if (!selectedProvince.value) return []
  const province = sortedAreaData.find(p => p.name === selectedProvince.value)
  return province ? province.children : []
})

const districtOptions = computed(() => {
  if (!selectedCity.value || !selectedProvince.value) return []
  const province = sortedAreaData.find(p => p.name === selectedProvince.value)
  if (!province) return []
  const city = province.children.find(c => c.name === selectedCity.value)
  return city ? city.children : []
})

const handleProvinceChange = (value) => {
  form.value.province = value
  selectedCity.value = null
  form.value.city = ''
  selectedDistrict.value = null
  form.value.district = ''
}

const handleCityChange = (value) => {
  form.value.city = value
  selectedDistrict.value = null
  form.value.district = ''
}

const handleDistrictChange = (value) => {
  form.value.district = value
}

const currentCategoryInfo = computed(() => {
  if (!form.value.category) return null
  return categoryMaterials[form.value.category] || null
})

const rules = computed(() => {
  const baseRules = {
    title: [{ required: true, message: '请输入项目标题', trigger: 'blur' }],
    category: [{ required: true, message: '请选择项目分类', trigger: 'change' }],
    coverImage: [{ required: true, message: '请上传封面图片', trigger: 'change' }],
    targetAmount: [{ required: true, message: '请输入目标金额', trigger: 'blur' }],
    days: [{ required: true, message: '请输入筹款天数', trigger: 'blur' }],
    description: [{ required: true, message: '请输入项目描述', trigger: 'blur' }],
    beneficiaryName: [{ required: true, message: '请输入受益人姓名', trigger: 'blur' }],
    beneficiaryRelation: [{ required: true, message: '请输入与受益人关系', trigger: 'blur' }],
    province: [{ required: true, message: '请输入省份', trigger: 'blur' }],
    city: [{ required: true, message: '请输入城市', trigger: 'blur' }]
  }
  
  return baseRules
})

const loadProjectData = async () => {
  try {
    const res = await getProjectById(projectId.value)
    if (res && res.data) {
      const project = res.data
      form.value = {
        title: project.title,
        category: project.category,
        coverImage: project.coverImage,
        targetAmount: project.targetAmount,
        days: project.days,
        description: project.description,
        beneficiaryName: project.beneficiaryName,
        beneficiaryRelation: project.beneficiaryRelation,
        province: project.province,
        city: project.city,
        district: project.district,
        address: project.address,
        materials: {}
      }
      
      if (project.otherMaterials) {
        try {
          const materials = JSON.parse(project.otherMaterials)
          materials.forEach(material => {
            form.value.materials[material.key] = material.value
          })
        } catch (e) {
          console.error('解析材料失败', e)
        }
      }
      
      if (project.medicalCertificate) {
        form.value.materials['required-0'] = project.medicalCertificate
      }
      if (project.povertyCertificate) {
        form.value.materials['required-1'] = project.povertyCertificate
      }
      
      // 初始化级联选择器
      if (project.province) {
        selectedProvince.value = project.province
      }
      if (project.city) {
        selectedCity.value = project.city
      }
      if (project.district) {
        selectedDistrict.value = project.district
      }
    }
  } catch (error) {
    console.error('加载项目数据失败:', error)
    ElMessage.error('加载项目数据失败')
  }
}

const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res && res.data) {
      userInfo.value = res.data
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

const checkVerify = async () => {
  await loadUserInfo()
  if (!userInfo.value.isVerified || userInfo.value.verifyStatus !== 'approved') {
    const { action } = await ElMessageBox.confirm(
      '发起项目需要先完成身份认证，是否现在去认证？',
      '提示',
      {
        confirmButtonText: '去认证',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    if (action === 'confirm') {
      router.push('/user')
    }
    return false
  }
  return true
}

const compressImage = (file, maxWidth = 800, maxHeight = 600, quality = 0.7) => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.readAsDataURL(file)
    reader.onload = (event) => {
      const img = new Image()
      img.src = event.target.result
      img.onload = () => {
        const canvas = document.createElement('canvas')
        let width = img.width
        let height = img.height
        
        if (width > maxWidth) {
          height = Math.round((height * maxWidth) / width)
          width = maxWidth
        }
        if (height > maxHeight) {
          width = Math.round((width * maxHeight) / height)
          height = maxHeight
        }
        
        canvas.width = width
        canvas.height = height
        const ctx = canvas.getContext('2d')
        ctx.drawImage(img, 0, 0, width, height)
        
        const result = canvas.toDataURL('image/jpeg', quality)
        resolve(result)
      }
      img.onerror = reject
    }
    reader.onerror = reject
  })
}

const handleCoverChange = async (uploadFile) => {
  if (!uploadFile || !uploadFile.raw) return
  const file = uploadFile.raw
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return
  }
  try {
    form.value.coverImage = await compressImage(file)
  } catch (error) {
    ElMessage.error('图片处理失败')
    console.error(error)
  }
}

const handleMaterialChange = async (uploadFile, key) => {
  if (!uploadFile || !uploadFile.raw) return
  const file = uploadFile.raw
  const isImage = file.type.startsWith('image/')
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return
  }
  try {
    form.value.materials[key] = await compressImage(file)
  } catch (error) {
    ElMessage.error('图片处理失败')
    console.error(error)
  }
}

const handleCategoryChange = () => {
  form.value.materials = {}
}

const validateMaterials = () => {
  if (!currentCategoryInfo.value) return true
  
  const requiredCount = currentCategoryInfo.value.required.length
  let filledCount = 0
  
  for (let i = 0; i < requiredCount; i++) {
    if (form.value.materials[`required-${i}`]) {
      filledCount++
    }
  }
  
  if (filledCount < requiredCount) {
    ElMessage.error('请上传所有必选材料')
    return false
  }
  
  return true
}

const calculateEndTime = () => {
  if (form.value.days) {
    const endTime = new Date()
    endTime.setDate(endTime.getDate() + form.value.days)
    return endTime.toISOString().slice(0, 16)
  }
  return null
}

const handleSubmit = async () => {
  const hasVerified = await checkVerify()
  if (!hasVerified) return
  
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (valid) {
      if (!validateMaterials()) return
      
      loading.value = true
      try {
        const submitData = {
          id: projectId.value,
          ...form.value,
          endTime: calculateEndTime(),
          status: 'pending',
          medicalCertificate: form.value.materials['required-0'] || '',
          povertyCertificate: form.value.materials['required-1'] || '',
          otherMaterials: JSON.stringify(Object.entries(form.value.materials).map(([k, v]) => ({ key: k, value: v })))
        }
        
        await updateProject(submitData)
        ElMessage.success('项目提交成功，请等待审核！')
        
        // 延迟1秒后刷新页面，让用户看到通知
        setTimeout(() => {
          window.location.href = '/user'
        }, 1000)
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error(error.response?.data?.message || '提交失败，请重试')
      } finally {
        loading.value = false
      }
    }
  })
}

onMounted(() => {
  checkVerify()
  loadProjectData()
})
</script>

<style scoped>
.project-edit {
  padding: 40px 0;
}

.page-title {
  font-size: 32px;
  font-weight: bold;
  text-align: center;
  margin-bottom: 40px;
  color: #333;
}

.edit-form {
  max-width: 800px;
  margin: 0 auto;
  background: white;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.cover-uploader {
  width: 200px;
  height: 150px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
}

.cover-uploader:hover {
  border-color: #409eff;
}

.cover-uploader-icon {
  font-size: 48px;
  color: #8c939d;
  width: 200px;
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-image {
  width: 200px;
  height: 150px;
  object-fit: cover;
}

.proof-materials {
  background: #f9f9f9;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.material-info h4 {
  color: #333;
  margin-bottom: 10px;
  font-size: 18px;
}

.material-desc {
  color: #666;
  font-size: 14px;
  margin-bottom: 20px;
}

.required-materials,
.optional-materials {
  margin-bottom: 20px;
}

.required-materials h5,
.optional-materials h5 {
  color: #409eff;
  margin-bottom: 15px;
  font-size: 15px;
}

.material-name {
  color: #333;
  margin-bottom: 10px;
  font-size: 14px;
}

.material-uploader {
  width: 200px;
  height: 150px;
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s;
  margin-bottom: 15px;
}

.material-uploader:hover {
  border-color: #409eff;
}

.material-uploader-icon {
  font-size: 48px;
  color: #8c939d;
  width: 200px;
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.material-image {
  width: 200px;
  height: 150px;
  object-fit: cover;
}
</style>
