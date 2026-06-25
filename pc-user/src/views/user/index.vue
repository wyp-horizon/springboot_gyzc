<template>
  <div class="user-center">
    <div class="container">
      <el-row :gutter="30">
        <el-col :span="6">
          <div class="profile-card card">
            <div class="profile-header">
              <div class="avatar-wrapper" @click="openCropper">
                <el-avatar :size="100" :src="userInfo.avatar" icon="UserFilled" />
                <div class="avatar-mask">
                  <el-icon><Camera /></el-icon>
                  <span>更换头像</span>
                </div>
              </div>
              <h3 class="username">{{ userInfo.nickname || '爱心人士' }}</h3>
              <p class="user-level">爱心等级: Lv.{{ userInfo.level || 1 }}</p>
            </div>
            <div class="profile-stats">
              <div class="stat-item">
                <div class="stat-value">{{ userInfo.totalDonate || 0 }}</div>
                <div class="stat-label">捐款(元)</div>
              </div>
              <div class="stat-item">
                <div class="stat-value">{{ userInfo.donateCount || 0 }}</div>
                <div class="stat-label">捐赠次数</div>
              </div>
            </div>
          </div>

          <div class="menu-card card" style="margin-top: 20px;">
            <el-menu
              :default-active="activeMenu"
              @select="handleMenuSelect"
            >
              <el-menu-item index="my-donate">
                <el-icon><Coin /></el-icon>
                <span>我的捐款</span>
              </el-menu-item>
              <el-menu-item index="my-project">
                <el-icon><Document /></el-icon>
                <span>我的项目</span>
              </el-menu-item>
              <el-menu-item index="my-donation">
                <el-icon><Box /></el-icon>
                <span>我的捐赠</span>
              </el-menu-item>
              <el-menu-item index="profile">
                <el-icon><User /></el-icon>
                <span>个人资料</span>
              </el-menu-item>
              <el-menu-item index="security">
                <el-icon><Lock /></el-icon>
                <span>安全设置</span>
              </el-menu-item>
            </el-menu>
          </div>
        </el-col>

        <el-col :span="18">
          <div class="content-card card">
            <template v-if="activeMenu === 'my-donate'">
              <h3 class="section-title">我的捐款</h3>
              <el-table :data="donateList" border>
                <el-table-column prop="projectName" label="项目名称" min-width="200" />
                <el-table-column prop="amount" label="捐款金额" width="120">
                  <template #default="{ row }">
                    <span style="color: #f56c6c; font-weight: bold;">¥{{ row.amount }}</span>
                  </template>
                </el-table-column>
                <el-table-column prop="createTime" label="捐款时间" width="180">
                  <template #default="{ row }">
                    {{ formatDateTime(row.createTime) }}
                  </template>
                </el-table-column>
                <el-table-column prop="payStatus" label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="row.payStatus === 'paid' ? 'success' : 'danger'">
                      {{ row.payStatus === 'paid' ? '成功' : '失败' }}
                    </el-tag>
                  </template>
                </el-table-column>
              </el-table>
            </template>

            <template v-else-if="activeMenu === 'my-project'">
              <h3 class="section-title">我的项目</h3>
              <el-table :data="projectList" border>
                <el-table-column prop="title" label="项目标题" min-width="200" />
                <el-table-column prop="category" label="分类" width="100">
                  <template #default="{ row }">
                    {{ getCategoryLabel(row.category) }}
                  </template>
                </el-table-column>
                <el-table-column label="筹款进度" width="180">
                  <template #default="{ row }">
                    <div>
                      <el-progress 
                        :percentage="getProgress(row.currentAmount, row.targetAmount)" 
                        :color="getProgressColor(row.currentAmount, row.targetAmount)"
                      />
                      <div style="font-size: 12px; margin-top: 5px;">
                        ¥{{ formatAmount(row.currentAmount) }} / ¥{{ formatAmount(row.targetAmount) }}
                      </div>
                    </div>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)">
                      {{ getStatusLabel(row.status) }}
                    </el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createTime" label="发布时间" width="180">
                  <template #default="{ row }">
                    {{ formatDateTime(row.createTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="120" fixed="right">
                  <template #default="{ row }">
                    <el-button 
                      type="primary" 
                      size="small" 
                      link 
                      @click="editProject(row)"
                      v-if="row.status === 'rejected' || row.status === 'pending'"
                    >
                      编辑
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              <el-empty v-if="projectList.length === 0" description="暂无项目" />
            </template>

            <template v-else-if="activeMenu === 'my-donation'">
              <h3 class="section-title">我的旧物捐赠</h3>
              <el-table :data="donationList" border>
                <el-table-column prop="title" label="物品名称" width="150" />
                <el-table-column prop="category" label="分类" width="100">
                  <template #default="{ row }">
                    {{ getCategoryLabel(row.category) }}
                  </template>
                </el-table-column>
                <el-table-column prop="condition" label="成色" width="100">
                  <template #default="{ row }">
                    {{ getConditionLabel(row.condition) }}
                  </template>
                </el-table-column>
                <el-table-column prop="quantity" label="数量" width="80" />
                <el-table-column prop="receiverName" label="联系人" width="120" />
                <el-table-column label="物流信息" width="150">
                  <template #default="{ row }">
                    <div v-if="row.expressNo">
                      <div>{{ getExpressCompanyLabel(row.expressCompany) }}</div>
                      <div style="font-size: 12px; color: #999;">{{ row.expressNo }}</div>
                    </div>
                    <span v-else>-</span>
                  </template>
                </el-table-column>
                <el-table-column prop="status" label="状态" width="100">
                  <template #default="{ row }">
                    <el-tag :type="getStatusType(row.status)">{{ getDonationStatusLabel(row.status) }}</el-tag>
                  </template>
                </el-table-column>
                <el-table-column prop="createTime" label="捐赠时间" width="180">
                  <template #default="{ row }">
                    {{ formatDateTime(row.createTime) }}
                  </template>
                </el-table-column>
                <el-table-column label="操作" width="200" fixed="right">
                  <template #default="{ row }">
                    <el-button 
                      v-if="row.status === 'approved'"
                      type="primary" 
                      link 
                      @click="handleShip(row)"
                    >
                      发货
                    </el-button>
                    <el-button 
                      v-if="row.expressNo"
                      type="info" 
                      link 
                      @click="handleViewLogistics(row)"
                    >
                      物流
                    </el-button>
                  </template>
                </el-table-column>
              </el-table>
              <el-empty v-if="donationList.length === 0" description="暂无捐赠记录" />
            </template>

            <template v-else-if="activeMenu === 'profile'">
              <h3 class="section-title">个人资料</h3>
              <el-form :model="profileForm" label-width="100px" style="max-width: 600px;">
                <el-form-item label="用户名">
                  <el-input v-model="profileForm.username" disabled />
                </el-form-item>
                <el-form-item label="昵称">
                  <el-input v-model="profileForm.nickname" />
                </el-form-item>
                <el-form-item label="手机号">
                  <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item label="邮箱">
                  <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item label="安全认证">
                  <el-tag :type="getVerifyTagType(profileForm.verifyStatus)" style="margin-right: 10px;">
                    {{ getVerifyStatusText(profileForm.verifyStatus) }}
                  </el-tag>
                  <el-button 
                    v-if="!profileForm.isVerified || profileForm.verifyStatus === 'rejected'" 
                    type="primary" 
                    link 
                    @click="openVerifyDialog"
                  >
                    {{ profileForm.verifyStatus === 'rejected' ? '重新认证' : '去认证' }}
                  </el-button>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" @click="handleSaveProfile">保存修改</el-button>
                </el-form-item>
              </el-form>
            </template>

            <template v-else-if="activeMenu === 'security'">
              <h3 class="section-title">安全设置</h3>
              <el-form label-width="100px" style="max-width: 600px;">
                <el-form-item label="登录密码">
                  <el-button type="primary" @click="openPasswordDialog">修改密码</el-button>
                </el-form-item>
                <el-form-item label="绑定手机">
                  <span style="margin-right: 10px;">已绑定: {{ securityForm.phone ? securityForm.phone : '未绑定' }}</span>
                  <el-button type="primary" link @click="openEditPhone">修改</el-button>
                </el-form-item>
                <el-form-item label="绑定邮箱">
                  <span style="margin-right: 10px;">已绑定: {{ securityForm.email ? securityForm.email : '未绑定' }}</span>
                  <el-button type="primary" link @click="openEditEmail">修改</el-button>
                </el-form-item>
              </el-form>
            </template>
          </div>
        </el-col>
      </el-row>
    </div>

    <el-dialog
      v-model="showCropper"
      title="裁剪头像"
      width="600px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div class="cropper-container">
        <div class="cropper-wrapper">
          <vue-cropper
            ref="cropperRef"
            :img="cropperImg"
            :info="true"
            :info-true="true"
            :output-size="1"
            :output-type="'png'"
            :can-scale="true"
            :can-move="true"
            :can-move-box="true"
            :fixed-box="false"
            :fixed="true"
            :fixed-number="[1, 1]"
            :original="false"
            :auto-crop="true"
            :auto-crop-width="200"
            :auto-crop-height="200"
            :center-box="true"
            mode="contain"
            @realTime="realTime"
          />
        </div>
        <div class="cropper-preview">
          <div class="preview-title">预览</div>
          <div class="preview-box">
            <div class="preview-item large">
              <div class="preview-inner">
                <img :src="previewUrl" alt="" />
              </div>
              <div class="preview-label">100x100</div>
            </div>
          </div>
        </div>
      </div>
      <div class="cropper-actions">
        <el-button @click="rotateLeft" icon="RefreshLeft">左旋转</el-button>
        <el-button @click="rotateRight" icon="RefreshRight">右旋转</el-button>
        <el-button @click="scaleX" icon="Plus">放大</el-button>
        <el-button @click="scaleY" icon="Minus">缩小</el-button>
        <input type="file" ref="fileInput" @change="uploadImg" style="display: none" accept="image/*" />
        <el-button type="primary" @click="chooseFile">重新选择</el-button>
      </div>
      <template #footer>
        <el-button @click="showCropper = false; cropperImg = ''">取消</el-button>
        <el-button type="primary" @click="confirmCrop">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editPhoneDialog" title="修改手机号" width="500px">
      <el-form :model="securityForm" label-width="80px">
        <el-form-item label="新手机号">
          <el-input v-model="securityForm.phone" placeholder="请输入新手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editPhoneDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSavePhone">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="editEmailDialog" title="修改邮箱" width="500px">
      <el-form :model="securityForm" label-width="80px">
        <el-form-item label="新邮箱">
          <el-input v-model="securityForm.email" placeholder="请输入新邮箱" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editEmailDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSaveEmail">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="verifyDialog" title="安全认证" width="600px">
      <el-form :model="verifyForm" label-width="100px">
        <el-form-item label="真实姓名">
          <el-input v-model="verifyForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="身份证号">
          <el-input v-model="verifyForm.idCardNo" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item label="身份证正面">
          <el-upload
            class="avatar-uploader"
            :show-file-list="false"
            :on-success="handleIdCardFrontSuccess"
            :before-upload="beforeIdCardUpload"
            :http-request="handleIdCardFrontUpload"
          >
            <img v-if="verifyForm.idCardFront" :src="verifyForm.idCardFront" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon">
              <Plus />
            </el-icon>
          </el-upload>
          <div style="margin-top: 10px; color: #999; font-size: 12px;">请上传身份证正面照片</div>
        </el-form-item>
        <el-form-item label="身份证反面">
          <el-upload
            class="avatar-uploader"
            :show-file-list="false"
            :on-success="handleIdCardBackSuccess"
            :before-upload="beforeIdCardUpload"
            :http-request="handleIdCardBackUpload"
          >
            <img v-if="verifyForm.idCardBack" :src="verifyForm.idCardBack" class="avatar" />
            <el-icon v-else class="avatar-uploader-icon">
              <Plus />
            </el-icon>
          </el-upload>
          <div style="margin-top: 10px; color: #999; font-size: 12px;">请上传身份证反面照片</div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="verifyDialog = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitVerify">提交认证</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="shipDialog" title="发货" width="500px">
      <el-form :model="shipForm" label-width="100px">
        <el-form-item label="快递公司">
          <el-select v-model="shipForm.expressCompany" placeholder="请选择快递公司" style="width: 100%;">
            <el-option label="顺丰速运" value="shunfeng" />
            <el-option label="韵达快递" value="yunda" />
            <el-option label="中通快递" value="zhongtong" />
            <el-option label="圆通快递" value="yuantong" />
            <el-option label="申通快递" value="shentong" />
            <el-option label="京东物流" value="jd" />
            <el-option label="EMS" value="ems" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="快递单号">
          <el-input v-model="shipForm.expressNo" placeholder="请输入快递单号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="shipDialog = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmShip">确定发货</el-button>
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

    <el-dialog v-model="passwordDialogVisible" title="修改密码" width="500px">
      <el-form ref="passwordFormRef" :model="passwordForm" label-width="100px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码（至少6位）" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Coin, User, Document, Box, Lock, Camera, RefreshLeft, RefreshRight, Plus, Minus } from '@element-plus/icons-vue'
import { VueCropper } from 'vue-cropper'
import 'vue-cropper/dist/index.css'
import { userInfo as globalUserInfo } from '@/utils/globalState'
import { getUserDonations, getUserInfo, updateUserInfo, getUserProjects, updateAvatar, submitVerify, getUserDonateList, userShipDonate, getLogistics, changePassword } from '@/api'

const router = useRouter()

const activeMenu = ref('my-donate')
const userInfo = ref({})
const profileForm = ref({})
const securityForm = ref({
  phone: '',
  email: ''
})
const donateList = ref([])
const donationList = ref([])
const projectList = ref([])
const showCropper = ref(false)
const cropperRef = ref(null)
const fileInput = ref(null)
const cropperImg = ref('')
const previewUrl = ref('')
const editPhoneDialog = ref(false)
const editEmailDialog = ref(false)
const verifyDialog = ref(false)
const verifyForm = ref({
  realName: '',
  idCardNo: '',
  idCardFront: '',
  idCardBack: ''
})
const shipDialog = ref(false)
const shipForm = ref({
  id: null,
  expressCompany: '',
  expressNo: ''
})
const logisticsVisible = ref(false)
const logisticsData = ref(null)
const passwordDialogVisible = ref(false)
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const loadUserInfo = async () => {
  try {
    const res = await getUserInfo()
    if (res && res.data) {
      userInfo.value = res.data
      profileForm.value = {
        username: res.data.username,
        nickname: res.data.nickname || '',
        phone: res.data.phone || '',
        email: res.data.email || '',
        isVerified: res.data.isVerified || false,
        verifyStatus: res.data.verifyStatus || null
      }
      securityForm.value = {
        phone: res.data.phone || '',
        email: res.data.email || ''
      }
      if (globalUserInfo.value) {
        globalUserInfo.value = res.data
      }
      localStorage.setItem('userInfo', JSON.stringify(res.data))
    }
  } catch (error) {
    console.error('加载用户信息失败:', error)
  }
}

const loadDonations = async () => {
  try {
    const res = await getUserDonations()
    if (res.data) {
      donateList.value = res.data || []
    }
  } catch (error) {
    console.error('加载捐款列表失败:', error)
  }
}

const loadItemDonations = async () => {
  console.log('开始加载物品捐赠列表')
  try {
    const res = await getUserDonateList()
    if (res && res.data) {
      if (Array.isArray(res.data)) {
        donationList.value = res.data
      } else if (res.data.records) {
        donationList.value = res.data.records
      }
    }
  } catch (error) {
    console.error('加载物品捐赠列表失败:', error)
  }
}

const loadMyProjects = async () => {
  console.log('开始加载我的项目列表')
  try {
    console.log('调用getUserProjects API')
    const res = await getUserProjects()
    console.log('加载我的项目响应:', res)
    if (res && res.code === 200) {
      console.log('响应成功，data:', res.data)
      projectList.value = res.data || []
      console.log('项目列表数据:', projectList.value)
      console.log('项目列表长度:', projectList.value.length)
    } else {
      console.error('加载失败:', res ? res.message : '未知错误')
    }
  } catch (error) {
    console.error('加载我的项目失败:', error)
    console.error('错误详情:', error.message)
  }
  console.log('加载我的项目完成')
}

const getDonationStatusType = (status) => {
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

const getStatusType = (status) => {
  const map = { 
    '待审核': 'warning', 
    '已完成': 'success',
    'pending': 'warning',
    'approved': 'success',
    'rejected': 'danger',
    'fundraising': 'primary',
    'ended': 'info'
  }
  return map[status] || 'info'
}

const getCategoryLabel = (category) => {
    const map = {
        'disease': '医疗救助',
        'poverty': '扶贫助困',
        'disaster': '灾害救援',
        'education': '教育救助',
        'elderly': '养老救助',
        'other': '其他',
        'clothes': '衣物',
        'books': '书籍',
        'stationery': '文具',
        'daily': '生活用品'
    }
    return map[category] || category
}

const getConditionLabel = (condition) => {
    const map = {
        'new': '全新',
        'good': '九成新',
        'normal': '八成新'
    }
    return map[condition] || condition
}

const getStatusLabel = (status) => {
  const map = {
    'pending': '待审核',
    'approved': '已审核',
    'rejected': '已拒绝',
    'fundraising': '筹款中',
    'ended': '已结束'
  }
  return map[status] || status
}

const getDonationStatusLabel = (status) => {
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

const getProgress = (current, target) => {
  if (!current || !target) return 0
  return Math.min(100, Math.round((current / target) * 100))
}

const getProgressColor = (current, target) => {
  const progress = getProgress(current, target)
  if (progress >= 100) return '#67c23a'
  if (progress >= 50) return '#409eff'
  return '#e6a23c'
}

const formatAmount = (amount) => {
  if (!amount) return '0'
  return Number(amount).toLocaleString()
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  const date = new Date(dateTime)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

const getVerifyTagType = (status) => {
  const map = { 
    'pending': 'warning', 
    'approved': 'success', 
    'rejected': 'danger' 
  }
  return map[status] || 'info'
}

const getVerifyStatusText = (status) => {
  if (!status) return '未认证'
  const map = { 
    'pending': '待审核', 
    'approved': '已通过', 
    'rejected': '已拒绝' 
  }
  return map[status] || status
}

const handleMenuSelect = (index) => {
  activeMenu.value = index
  if (index === 'my-donation') {
    loadItemDonations()
  } else if (index === 'my-project') {
    loadMyProjects()
  }
}

const editProject = (project) => {
  router.push(`/project/edit/${project.id}`)
}

const handleSaveProfile = async () => {
  try {
    const data = {
      id: userInfo.value.id,
      nickname: profileForm.value.nickname,
      phone: profileForm.value.phone,
      email: profileForm.value.email
    }
    
    await updateUserInfo(data)
    
    if (globalUserInfo.value) {
      globalUserInfo.value.nickname = data.nickname
      globalUserInfo.value.phone = data.phone
      globalUserInfo.value.email = data.email
    }
    
    const savedUserInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    savedUserInfo.nickname = data.nickname
    savedUserInfo.phone = data.phone
    savedUserInfo.email = data.email
    localStorage.setItem('userInfo', JSON.stringify(savedUserInfo))
    
    await loadUserInfo()
    
    ElMessage.success('保存成功')
    
    // 延迟1秒后刷新页面
    setTimeout(() => {
      window.location.reload()
    }, 1000)
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

const openEditPhone = () => {
  securityForm.value.phone = userInfo.value.phone || ''
  editPhoneDialog.value = true
}

const handleSavePhone = async () => {
  try {
    const data = {
      id: userInfo.value.id,
      phone: securityForm.value.phone
    }
    
    await updateUserInfo(data)
    
    if (globalUserInfo.value) {
      globalUserInfo.value.phone = data.phone
    }
    
    const savedUserInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    savedUserInfo.phone = data.phone
    localStorage.setItem('userInfo', JSON.stringify(savedUserInfo))
    
    profileForm.value.phone = data.phone
    
    await loadUserInfo()
    
    ElMessage.success('保存成功')
    editPhoneDialog.value = false
    
    // 延迟1秒后刷新页面
    setTimeout(() => {
      window.location.reload()
    }, 1000)
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

const openEditEmail = () => {
  securityForm.value.email = userInfo.value.email || ''
  editEmailDialog.value = true
}

const handleSaveEmail = async () => {
  try {
    const data = {
      id: userInfo.value.id,
      email: securityForm.value.email
    }
    
    await updateUserInfo(data)
    
    if (globalUserInfo.value) {
      globalUserInfo.value.email = data.email
    }
    
    const savedUserInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
    savedUserInfo.email = data.email
    localStorage.setItem('userInfo', JSON.stringify(savedUserInfo))
    
    profileForm.value.email = data.email
    
    await loadUserInfo()
    
    ElMessage.success('保存成功')
    editEmailDialog.value = false
    
    // 延迟1秒后刷新页面
    setTimeout(() => {
      window.location.reload()
    }, 1000)
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  }
}

const openPasswordDialog = () => {
  passwordForm.value = {
    oldPassword: '',
    newPassword: '',
    confirmPassword: ''
  }
  passwordDialogVisible.value = true
}

const handleChangePassword = async () => {
  if (!passwordForm.value.oldPassword) {
    ElMessage.warning('请输入原密码')
    return
  }
  if (!passwordForm.value.newPassword) {
    ElMessage.warning('请输入新密码')
    return
  }
  if (passwordForm.value.newPassword.length < 6) {
    ElMessage.warning('新密码长度不能少于6位')
    return
  }
  if (!passwordForm.value.confirmPassword) {
    ElMessage.warning('请输入确认密码')
    return
  }
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }

  try {
    await changePassword(passwordForm.value)
    ElMessage.success('密码修改成功')
    passwordDialogVisible.value = false
    
    // 延迟1秒后刷新页面
    setTimeout(() => {
      window.location.reload()
    }, 1000)
  } catch (error) {
    console.error('密码修改失败:', error)
  }
}

const openCropper = () => {
  cropperImg.value = ''
  previewUrl.value = ''
  showCropper.value = true
}

const realTime = (data) => {
  previewUrl.value = data.url
}

const uploadImg = (e) => {
  const file = e.target.files[0]
  if (!file) return
  
  const isImage = file.type.startsWith('image/')
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB!')
    return
  }

  const reader = new FileReader()
  reader.onload = (event) => {
    cropperImg.value = ''
    nextTick(() => {
      cropperImg.value = event.target.result
      nextTick(() => {
        updatePreview()
      })
    })
  }
  reader.readAsDataURL(file)
}

const chooseFile = () => {
  fileInput.value.value = ''
  fileInput.value.click()
}

const updatePreview = () => {
  if (cropperRef.value) {
    cropperRef.value.getCropData((data) => {
      previewUrl.value = data
    })
  }
}

const rotateLeft = () => {
  if (cropperRef.value) {
    cropperRef.value.rotateLeft()
  }
}

const rotateRight = () => {
  if (cropperRef.value) {
    cropperRef.value.rotateRight()
  }
}

const scaleX = () => {
  if (cropperRef.value) {
    cropperRef.value.changeScale(1.1)
  }
}

const scaleY = () => {
  if (cropperRef.value) {
    cropperRef.value.changeScale(0.9)
  }
}

const confirmCrop = async () => {
  if (cropperRef.value) {
    cropperRef.value.getCropBlob(async (data) => {
      const reader = new FileReader()
      reader.onload = async (event) => {
        const avatarData = event.target.result
        
        try {
          await updateAvatar({ avatar: avatarData })
          
          userInfo.value.avatar = avatarData
          
          if (globalUserInfo.value) {
            globalUserInfo.value.avatar = avatarData
          }
          
          const savedUserInfo = JSON.parse(localStorage.getItem('userInfo') || '{}')
          savedUserInfo.avatar = avatarData
          localStorage.setItem('userInfo', JSON.stringify(savedUserInfo))
          
          ElMessage.success('头像更新成功')
          showCropper.value = false
          cropperImg.value = ''
          previewUrl.value = ''
        } catch (error) {
          ElMessage.error('头像更新失败')
        }
      }
      reader.readAsDataURL(data)
    })
  }
}

const openVerifyDialog = () => {
  verifyForm.value = {
    realName: '',
    idCardNo: '',
    idCardFront: '',
    idCardBack: ''
  }
  verifyDialog.value = true
}

const compressImage = (file, quality = 0.6, maxWidth = 800) => {
  return new Promise((resolve, reject) => {
    const reader = new FileReader()
    reader.readAsDataURL(file)
    reader.onload = (e) => {
      const img = new Image()
      img.src = e.target.result
      img.onload = () => {
        const canvas = document.createElement('canvas')
        let width = img.width
        let height = img.height
        
        if (width > maxWidth) {
          height = (maxWidth / width) * height
          width = maxWidth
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

const beforeIdCardUpload = (file) => {
  const isImage = file.type.startsWith('image/')
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB!')
    return false
  }
  return true
}

const handleIdCardFrontUpload = async (param) => {
  try {
    const compressedData = await compressImage(param.file, 0.5, 800)
    verifyForm.value.idCardFront = compressedData
    param.onSuccess()
  } catch (error) {
    console.error('图片压缩失败:', error)
    const reader = new FileReader()
    reader.readAsDataURL(param.file)
    reader.onload = () => {
      verifyForm.value.idCardFront = reader.result
      param.onSuccess()
    }
  }
}

const handleIdCardBackUpload = async (param) => {
  try {
    const compressedData = await compressImage(param.file, 0.5, 800)
    verifyForm.value.idCardBack = compressedData
    param.onSuccess()
  } catch (error) {
    console.error('图片压缩失败:', error)
    const reader = new FileReader()
    reader.readAsDataURL(param.file)
    reader.onload = () => {
      verifyForm.value.idCardBack = reader.result
      param.onSuccess()
    }
  }
}

const handleIdCardFrontSuccess = () => {
  ElMessage.success('身份证正面上传成功')
}

const handleIdCardBackSuccess = () => {
  ElMessage.success('身份证反面上传成功')
}

const handleSubmitVerify = async () => {
  if (!verifyForm.value.realName) {
    ElMessage.error('请输入真实姓名')
    return
  }
  if (!verifyForm.value.idCardNo) {
    ElMessage.error('请输入身份证号')
    return
  }
  if (!verifyForm.value.idCardFront) {
    ElMessage.error('请上传身份证正面')
    return
  }
  if (!verifyForm.value.idCardBack) {
    ElMessage.error('请上传身份证反面')
    return
  }

  try {
    const data = {
      realName: verifyForm.value.realName,
      idCard: verifyForm.value.idCardNo,
      idCardFront: verifyForm.value.idCardFront,
      idCardBack: verifyForm.value.idCardBack
    }
    
    await submitVerify(data)
    
    ElMessage.success('认证信息已提交，请等待管理员审核')
    verifyDialog.value = false
    
    await loadUserInfo()
    
    // 延迟1秒后刷新页面
    setTimeout(() => {
      window.location.reload()
    }, 1000)
  } catch (error) {
    console.error('认证失败:', error)
    ElMessage.error('认证提交失败')
  }
}

const handleShip = (row) => {
  shipForm.value = {
    id: row.id,
    expressCompany: '',
    expressNo: ''
  }
  shipDialog.value = true
}

const handleConfirmShip = async () => {
  if (!shipForm.value.expressCompany) {
    ElMessage.warning('请选择快递公司')
    return
  }
  if (!shipForm.value.expressNo) {
    ElMessage.warning('请输入快递单号')
    return
  }
  try {
    await userShipDonate(shipForm.value)
    ElMessage.success('发货成功')
    shipDialog.value = false
    loadItemDonations()
    
    // 延迟1秒后刷新页面
    setTimeout(() => {
      window.location.reload()
    }, 1000)
  } catch (error) {
    console.error('发货失败:', error)
    ElMessage.error('发货失败')
  }
}

const handleViewLogistics = async (row) => {
  try {
    const res = await getLogistics(row.id)
    if (res.data) {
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

onMounted(() => {
  loadUserInfo()
  loadDonations()
})
</script>

<style scoped>
.user-center {
  padding: 40px 0;
}

.avatar-uploader .avatar {
  width: 178px;
  height: 178px;
  display: block;
  border-radius: 6px;
  object-fit: cover;
}

.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
  line-height: 178px;
}

.profile-card,
.menu-card,
.content-card {
  padding: 30px;
}

.profile-header {
  text-align: center;
  padding-bottom: 25px;
  border-bottom: 1px solid #eee;
}

.avatar-wrapper {
  display: inline-block;
  position: relative;
  cursor: pointer;
}

.username {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-top: 15px;
  margin-bottom: 5px;
}

.user-level {
  color: #666;
  font-size: 14px;
}

.profile-stats {
  display: flex;
  justify-content: space-around;
  padding-top: 20px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 36px;
  font-weight: bold;
  color: #409eff;
}

.stat-label {
  color: #666;
  margin-top: 8px;
  font-size: 14px;
}

.section-title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin-bottom: 25px;
  padding-bottom: 10px;
  border-bottom: 2px solid #409eff;
}

.avatar-mask {
  position: absolute;
  top: 0;
  left: 0;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  opacity: 0;
  transition: opacity 0.3s;
}

.avatar-wrapper:hover .avatar-mask {
  opacity: 1;
}

.avatar-mask .el-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

.avatar-mask span {
  font-size: 12px;
}

.cropper-container {
  display: flex;
  gap: 20px;
}

.cropper-wrapper {
  flex: 1;
  height: 400px;
  border: 1px solid #eee;
}

.cropper-preview {
  width: 150px;
}

.preview-title {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 10px;
  color: #333;
}

.preview-box {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.preview-item {
  border: 1px solid #eee;
  overflow: hidden;
}

.preview-item.large {
  width: 100px;
  height: 100px;
  border-radius: 50%;
}

.preview-inner {
  width: 100%;
  height: 100%;
}

.preview-inner img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-label {
  font-size: 14px;
  color: #999;
  text-align: center;
  margin-top: 5px;
}

.cropper-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
}
</style>
