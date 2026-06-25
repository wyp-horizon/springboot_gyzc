<template>
  <div class="aid-detail">
    <div class="container">
      <el-page-header @back="router.back()" content="返回救助项目" style="margin-bottom: 20px" />
      
      <div class="detail-card card" v-loading="loading">
        <div class="cover-section" v-if="aidItem.id">
          <el-image :src="aidItem.coverImage" fit="cover" style="width: 100%; height: 450px; border-radius: 12px; background: #f0f0f0;" />
        </div>
        
        <h1 class="aid-title">{{ aidItem.title }}</h1>
        
        <div class="aid-meta">
          <el-tag :type="getUrgencyType(aidItem.urgency)" size="large">
            {{ getUrgencyText(aidItem.urgency) }}
          </el-tag>
          <span><el-icon><Location /></el-icon> {{ aidItem.location }}</span>
          <span><el-icon><Clock /></el-icon> {{ formatTime(aidItem.createTime) }}</span>
        </div>

        <div class="content-section">
          <h3 class="section-title">救助详情</h3>
          <div class="aid-content">
            <p>{{ aidItem.description }}</p>
          </div>
        </div>

        <div class="action-section" v-if="aidItem.id">
          <el-button type="primary" size="large" style="width: 200px;" @click="handleAid">
            立即救助
          </el-button>
        </div>
      </div>
      
      <el-empty v-else description="救助项目不存在" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Location, Clock } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const loading = ref(false)

const aidItem = ref({})

const formatTime = (timeStr) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
}

const getUrgencyText = (urgency) => {
  const map = {
    'urgent': '紧急',
    'normal': '普通',
    'low': '一般'
  }
  return map[urgency] || '普通'
}

const getUrgencyType = (urgency) => {
  const map = {
    'urgent': 'danger',
    'normal': 'warning',
    'low': 'info'
  }
  return map[urgency] || 'info'
}

const loadData = async () => {
  loading.value = true
  try {
    console.log('社会救助详情页面，路由参数:', route.params)
    
    const aidId = route.params.id
    
    if (!aidId || aidId === 'undefined') {
      ElMessage.error('救助项目ID不能为空')
      return
    }
    
    // 模拟数据 - 实际应调用API
    const mockData = {
      1: {
        id: 1,
        title: '白血病儿童紧急救助',
        description: '小明今年8岁，不幸患上急性淋巴细胞白血病，急需大量医疗费用进行骨髓移植手术。经过医院的初步诊断，手术成功率约为70%，但需要约80万元的医疗费用。目前家庭已倾尽所有，希望能够得到社会各界的帮助。',
        coverImage: 'https://picsum.photos/400/300?random=1',
        location: '北京市朝阳区',
        urgency: 'urgent',
        createTime: new Date().toISOString()
      },
      2: {
        id: 2,
        title: '地震灾区物资援助',
        description: '某地区发生地震，急需帐篷、食品、饮用水等生活物资，请大家伸出援手。目前灾区通讯已基本恢复，但仍有大量群众需要临时安置和生活物资援助。',
        coverImage: 'https://picsum.photos/400/300?random=2',
        location: '四川省雅安市',
        urgency: 'urgent',
        createTime: new Date(Date.now() - 86400000).toISOString()
      },
      3: {
        id: 3,
        title: '贫困山区助学计划',
        description: '为云南贫困山区的孩子们提供学习用品和营养餐，帮助他们完成学业。该地区有200多名学生，很多孩子因为家庭贫困而面临辍学的风险。',
        coverImage: 'https://picsum.photos/400/300?random=3',
        location: '云南省昆明市',
        urgency: 'normal',
        createTime: new Date(Date.now() - 259200000).toISOString()
      }
    }
    
    aidItem.value = mockData[aidId] || {}
    
    if (!aidItem.value.id) {
      ElMessage.error('未找到救助项目')
    }
  } catch (error) {
    console.error('加载救助项目详情失败:', error)
    ElMessage.error('加载救助项目详情失败')
  } finally {
    loading.value = false
  }
}

const handleAid = () => {
  ElMessage.success('感谢您的爱心！救助功能开发中...')
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.aid-detail {
  padding: 40px 0;
}

.detail-card {
  padding: 30px;
}

.cover-section {
  margin-bottom: 25px;
}

.aid-title {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 15px;
}

.aid-meta {
  display: flex;
  gap: 20px;
  align-items: center;
  margin-bottom: 30px;
  color: #666;
  font-size: 14px;
}

.aid-meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.section-title {
  font-size: 20px;
  font-weight: bold;
  color: #333;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409eff;
}

.aid-content {
  color: #555;
  line-height: 1.8;
  font-size: 16px;
}

.action-section {
  text-align: center;
  margin-top: 40px;
  padding-top: 30px;
  border-top: 1px solid #eee;
}
</style>
