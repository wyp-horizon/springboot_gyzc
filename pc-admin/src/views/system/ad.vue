<template>
  <div class="ad-page">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>广告管理</span>
          <el-button type="primary" @click="handleAdd">新增广告</el-button>
        </div>
      </template>
      <el-table :data="tableData" style="width: 100%">
        <el-table-column prop="title" label="标题" />
        <el-table-column label="图片" width="150">
          <template #default="{ row }">
            <el-image v-if="row.imageUrl" :src="row.imageUrl" style="width: 100px; height: 60px" fit="cover" />
            <span v-else>文字广告</span>
          </template>
        </el-table-column>
        <el-table-column prop="position" label="广告位" width="120" />
        <el-table-column prop="platform" label="平台" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" :type="row.status === 1 ? 'warning' : 'success'" @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="标题">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="广告图片">
          <el-upload
            class="ad-uploader"
            :show-file-list="false"
            :on-success="handleUploadSuccess"
            :before-upload="beforeUpload"
            action="/api/upload/image"
          >
            <img v-if="form.imageUrl" :src="form.imageUrl" class="ad-uploader-image" />
            <el-icon v-else class="ad-uploader-icon"><Plus /></el-icon>
          </el-upload>
          <div class="el-upload__tip" v-if="!form.imageUrl">上传广告图片，建议尺寸 800x400</div>
        </el-form-item>
        <el-form-item label="跳转链接">
          <el-input v-model="form.linkUrl" />
        </el-form-item>
        <el-form-item label="广告位">
          <el-input v-model="form.position" placeholder="如：home_top" />
        </el-form-item>
        <el-form-item label="平台">
          <el-select v-model="form.platform">
            <el-option label="全部" value="all" />
            <el-option label="PC端" value="pc" />
            <el-option label="小程序" value="mini" />
          </el-select>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getAdList, getAdById, createAd, updateAd, deleteAd } from '@/api/index'

const tableData = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('新增广告')
const form = ref({
  id: null,
  title: '',
  imageUrl: '',
  linkUrl: '',
  position: '',
  platform: 'all',
  sort: 0,
  status: 1
})

const loadData = async () => {
  try {
    const res = await getAdList()
    if (res.data && res.data.records) {
      tableData.value = res.data.records
    }
  } catch (error) {
    console.error('加载广告数据失败:', error)
    ElMessage.error('加载数据失败')
  }
}

const handleAdd = () => {
  dialogTitle.value = '新增广告'
  form.value = {
    id: null,
    title: '',
    imageUrl: '',
    linkUrl: '',
    position: '',
    platform: 'all',
    sort: 0,
    status: 1
  }
  dialogVisible.value = true
}

const handleEdit = async (row) => {
  dialogTitle.value = '编辑广告'
  try {
    const res = await getAdById(row.id)
    if (res.data) {
      form.value = { ...res.data }
      dialogVisible.value = true
    }
  } catch (error) {
    console.error('获取广告详情失败:', error)
    ElMessage.error('获取详情失败')
  }
}

const handleSubmit = async () => {
  try {
    if (form.value.id) {
      await updateAd(form.value)
      ElMessage.success('更新成功')
    } else {
      await createAd(form.value)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error('操作失败')
  }
}

const handleToggleStatus = async (row) => {
  try {
    const newStatus = row.status === 1 ? 0 : 1
    await updateAd({ ...row, status: newStatus })
    ElMessage.success(newStatus === 1 ? '已启用' : '已禁用')
    loadData()
  } catch (error) {
    console.error('切换状态失败:', error)
    ElMessage.error('操作失败')
  }
}

const beforeUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2
  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleUploadSuccess = (response) => {
  if (response.data && response.data.url) {
    form.value.imageUrl = response.data.url
    ElMessage.success('图片上传成功')
  }
}

const handleDelete = (row) => {
  ElMessageBox.confirm('确定要删除吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteAd(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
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

.ad-uploader {
  width: 178px;
  height: 100px;
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.ad-uploader:hover {
  border-color: var(--el-color-primary);
}

.ad-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 100px;
  text-align: center;
  line-height: 100px;
}

.ad-uploader-image {
  width: 178px;
  height: 100px;
  display: block;
  object-fit: cover;
}
</style>
