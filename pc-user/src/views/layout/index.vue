<template>
  <div class="layout">
    <header class="header">
      <div class="container header-content">
        <div class="logo" @click="router.push('/')">
          <el-icon><Coin /></el-icon>
          <span>公益众筹平台</span>
        </div>
        <nav class="nav">
          <router-link to="/">首页</router-link>
          <router-link to="/project">众筹项目</router-link>
          <router-link to="/donation">旧物捐赠</router-link>
          <router-link to="/chat">AI客服</router-link>
          <router-link to="/about">关于我们</router-link>
        </nav>
        <div class="user-actions">
          <template v-if="localIsLoggedIn">
            <router-link to="/notification" class="notification-link">
              <el-icon><Bell /></el-icon>
              <span class="notification-badge" v-if="notificationUnreadCount > 0">{{ notificationUnreadCount }}</span>
            </router-link>
            <router-link to="/user" class="user-link">
              <el-avatar :size="32" :src="localUserInfo.avatar" icon="UserFilled" />
              <span>{{ localUserInfo.nickname || '用户' }}</span>
            </router-link>
            <el-button link type="primary" @click="handleLogout">退出</el-button>
          </template>
          <template v-else>
            <el-button @click="openRegister">注册</el-button>
            <el-button type="primary" @click="openLogin">登录</el-button>
          </template>
        </div>
      </div>
    </header>

    <main class="main">
      <router-view />
    </main>

    <footer class="footer">
      <div class="container">
        <div class="footer-links">
          <router-link to="/about">关于我们</router-link>
          <span>|</span>
          <router-link to="/contact">联系客服</router-link>
          <span>|</span>
          <router-link to="/rules">平台规则</router-link>
        </div>
        <p>© 2024 公益众筹与社会救助平台 版权所有</p>
        <p>联系我们：400-888-8888 | 邮箱：service@charity.com</p>
      </div>
    </footer>

    <el-dialog v-model="localShowLoginDialog" width="450px" class="login-dialog" :close-on-click-modal="false">
      <div class="dialog-header">
        <div class="welcome-text">
          <div class="welcome-title">欢迎回来</div>
          <div class="welcome-subtitle">开启您的公益之旅</div>
        </div>
        <div class="header-tabs">
          <span :class="['tab-item', localActiveTab === 'login' ? 'active' : '']" @click="localActiveTab = 'login'">登录</span>
          <span :class="['tab-item', localActiveTab === 'register' ? 'active' : '']" @click="localActiveTab = 'register'">注册</span>
        </div>
      </div>
      <div class="form-container">
        <el-form :model="loginForm" label-width="0px" v-if="localActiveTab === 'login'">
          <el-form-item>
            <el-input v-model="loginForm.username" placeholder="请输入用户名" size="large">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" size="large" show-password>
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-button type="primary" size="large" style="width: 100%; margin-top: 10px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none; height: 48px; font-size: 16px;" @click="handleLogin" :loading="loginLoading">
            立即登录
          </el-button>
        </el-form>
        <el-form :model="registerForm" label-width="0px" v-if="localActiveTab === 'register'">
          <el-form-item>
            <el-input v-model="registerForm.username" placeholder="请输入用户名" size="large">
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-input v-model="registerForm.password" type="password" placeholder="请输入密码（至少6位）" size="large" show-password>
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请再次输入密码" size="large" show-password>
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-input v-model="registerForm.phone" placeholder="请输入手机号" size="large">
              <template #prefix>
                <el-icon><Phone /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-input v-model="registerForm.email" placeholder="请输入邮箱" size="large">
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item>
            <div class="captcha-wrapper">
              <el-input v-model="registerForm.captcha" placeholder="请输入验证码" size="large" style="flex: 1;">
                <template #prefix>
                  <el-icon><Key /></el-icon>
                </template>
              </el-input>
              <div class="captcha-code" @click="refreshCaptcha">{{ captchaCode }}</div>
            </div>
          </el-form-item>
          <el-button type="primary" size="large" style="width: 100%; margin-top: 10px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); border: none; height: 48px; font-size: 16px;" @click="handleRegister" :loading="registerLoading">
            立即注册
          </el-button>
        </el-form>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, Phone, Message, Key, Coin, Bell } from '@element-plus/icons-vue'
import { login, register, getCaptcha, getUnreadCount } from '@/api'
import {
  isLoggedIn,
  userInfo,
  login as globalLogin,
  logout as globalLogout
} from '@/utils/globalState'

const router = useRouter()

const localIsLoggedIn = ref(false)
const localUserInfo = ref({})
const localShowLoginDialog = ref(false)
const localActiveTab = ref('login')
const notificationUnreadCount = ref(0)

const loginLoading = ref(false)
const registerLoading = ref(false)

const loginForm = ref({
  username: '',
  password: ''
})

const registerForm = ref({
  username: '',
  password: '',
  confirmPassword: '',
  phone: '',
  email: '',
  captcha: '',
  captchaKey: ''
})

const captchaCode = ref('')

const loadNotificationCount = async () => {
  if (!localIsLoggedIn.value) {
    notificationUnreadCount.value = 0
    return
  }
  try {
    const res = await getUnreadCount()
    if (res.code === 200) {
      notificationUnreadCount.value = res.data
    }
  } catch (error) {
    console.error('加载通知数量失败', error)
  }
}

const initFromStorage = () => {
  const token = localStorage.getItem('token')
  const userInfoStr = localStorage.getItem('userInfo')
  
  if (userInfoStr) {
    try {
      const userInfoData = JSON.parse(userInfoStr)
      if (userInfoData.nickname === '爱心人士' || userInfoData.nickname === '爱心用户' || !userInfoData.id) {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        localIsLoggedIn.value = false
        localUserInfo.value = {}
        isLoggedIn.value = false
        userInfo.value = {}
        return
      }
    } catch (e) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    }
  }
  
  if (token) {
    localIsLoggedIn.value = true
    try {
      const userData = JSON.parse(userInfoStr || '{}')
      localUserInfo.value = userData
      isLoggedIn.value = true
      userInfo.value = userData
      loadNotificationCount()
    } catch (e) {
      localUserInfo.value = {}
      isLoggedIn.value = false
      userInfo.value = {}
    }
  } else {
    localIsLoggedIn.value = false
    localUserInfo.value = {}
    isLoggedIn.value = false
    userInfo.value = {}
  }
}

const openLogin = () => {
  console.log('点击登录按钮')
  localActiveTab.value = 'login'
  localShowLoginDialog.value = true
}

const openRegister = () => {
  console.log('点击注册按钮')
  localActiveTab.value = 'register'
  localShowLoginDialog.value = true
}

const closeLoginDialog = () => {
  localShowLoginDialog.value = false
}

const refreshCaptcha = async () => {
  try {
    console.log('刷新验证码')
    const res = await getCaptcha()
    console.log('验证码响应:', res)
    registerForm.value.captchaKey = res.data.captchaKey
    captchaCode.value = res.data.captchaCode
  } catch (error) {
    console.error('获取验证码失败:', error)
  }
}

const handleLogin = async () => {
  console.log('提交登录表单')
  if (!loginForm.value.username || !loginForm.value.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loginLoading.value = true
  try {
    console.log('请求登录:', loginForm.value)
    const res = await login(loginForm.value)
    console.log('登录响应:', res)
    
    const userToken = `user-${res.data.id}`
    globalLogin(userToken, res.data)
    localIsLoggedIn.value = true
    localUserInfo.value = res.data
    loadNotificationCount()
    
    ElMessage.success('登录成功')
    closeLoginDialog()
    loginForm.value = { username: '', password: '' }
  } catch (error) {
    console.error('登录失败:', error)
    ElMessage.error(error.message || '登录失败')
  } finally {
    loginLoading.value = false
  }
}

const handleRegister = async () => {
  console.log('提交注册表单')
  if (!registerForm.value.username) {
    ElMessage.warning('请输入用户名')
    return
  }
  if (!registerForm.value.password || registerForm.value.password.length < 6) {
    ElMessage.warning('密码长度不能少于6位')
    return
  }
  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  if (!registerForm.value.captcha) {
    ElMessage.warning('请输入验证码')
    return
  }
  registerLoading.value = true
  try {
    console.log('请求注册:', registerForm.value)
    const res = await register(registerForm.value)
    console.log('注册响应:', res)
    
    const userToken = `user-${res.data.id}`
    globalLogin(userToken, res.data)
    localIsLoggedIn.value = true
    localUserInfo.value = res.data
    
    ElMessage.success('注册成功')
    closeLoginDialog()
    registerForm.value = { username: '', password: '', confirmPassword: '', phone: '', email: '', captcha: '', captchaKey: '' }
  } catch (error) {
    console.error('注册失败:', error)
    ElMessage.error(error.message || '注册失败')
    refreshCaptcha()
  } finally {
    registerLoading.value = false
  }
}

const handleLogout = () => {
  console.log('点击退出登录')
  globalLogout()
  localIsLoggedIn.value = false
  localUserInfo.value = {}
  ElMessage.success('已退出登录')
  router.push('/')
}

onMounted(() => {
  console.log('Layout组件已挂载')
  initFromStorage()
  refreshCaptcha()
  
  window.openLoginDialogGlobal = (tab = 'login') => {
    localActiveTab.value = tab
    localShowLoginDialog.value = true
  }
  
  window.checkIsLoggedIn = () => {
    return !!localStorage.getItem('token')
  }
  
  window.getUserInfoGlobal = () => {
    try {
      return JSON.parse(localStorage.getItem('userInfo') || '{}')
    } catch (e) {
      return {}
    }
  }
})
</script>

<style scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.login-dialog :deep(.el-dialog) {
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.login-dialog :deep(.el-dialog__header) {
  display: none;
}

.login-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.dialog-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 30px 20px 20px;
}

.welcome-text {
  text-align: center;
  color: white;
  margin-bottom: 20px;
}

.welcome-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 8px;
}

.welcome-subtitle {
  font-size: 14px;
  opacity: 0.9;
}

.header-tabs {
  display: flex;
  gap: 10px;
  background: rgba(255, 255, 255, 0.2);
  padding: 5px;
  border-radius: 10px;
}

.tab-item {
  flex: 1;
  text-align: center;
  padding: 12px;
  font-size: 16px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.8);
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 8px;
}

.tab-item:hover {
  color: white;
  background: rgba(255, 255, 255, 0.1);
}

.tab-item.active {
  color: #667eea;
  background: white;
  font-weight: 600;
}

.form-container {
  padding: 30px;
}

.captcha-wrapper {
  display: flex;
  gap: 10px;
  align-items: center;
}

.captcha-code {
  width: 120px;
  height: 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  font-weight: bold;
  letter-spacing: 4px;
  border-radius: 8px;
  cursor: pointer;
  user-select: none;
  transition: all 0.3s;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.captcha-code:hover {
  opacity: 0.9;
  transform: scale(1.02);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.5);
}

.header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 0;
  position: sticky;
  top: 0;
  z-index: 1000;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
}

.header-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 70px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 24px;
  font-weight: bold;
  cursor: pointer;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.logo .el-icon {
  font-size: 32px;
}

.nav {
  display: flex;
  gap: 40px;
}

.nav a {
  color: white;
  text-decoration: none;
  font-size: 16px;
  opacity: 0.9;
  transition: all 0.3s;
  padding: 8px 0;
  position: relative;
}

.nav a::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 0;
  height: 2px;
  background: white;
  transition: width 0.3s;
}

.nav a:hover,
.nav a.router-link-active {
  opacity: 1;
  font-weight: bold;
}

.nav a:hover::after,
.nav a.router-link-active::after {
  width: 100%;
}

.user-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-link {
  display: flex;
  align-items: center;
  gap: 8px;
  color: white;
  text-decoration: none;
  transition: opacity 0.3s;
}

.notification-link {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  transition: all 0.3s;
}

.notification-link:hover {
  background: rgba(255, 255, 255, 0.3);
}

.notification-badge {
  position: absolute;
  top: -5px;
  right: -5px;
  background: #f56c6c;
  color: white;
  font-size: 12px;
  min-width: 18px;
  height: 18px;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 0 5px;
  font-weight: bold;
  box-shadow: 0 2px 8px rgba(245, 108, 108, 0.4);
}

.user-link:hover {
  opacity: 0.9;
}

.main {
  flex: 1;
  background: #f5f7fa;
}

.footer {
  background: linear-gradient(135deg, #2c3e50 0%, #34495e 100%);
  color: #95a5a6;
  padding: 40px 0;
  text-align: center;
}

.footer-links {
  margin-bottom: 15px;
}

.footer-links a {
  color: #bdc3c7;
  text-decoration: none;
  margin: 0 10px;
  transition: color 0.3s;
}

.footer-links a:hover {
  color: white;
}

.footer-links span {
  color: #7f8c8d;
}

.footer p {
  margin: 8px 0;
}
</style>
