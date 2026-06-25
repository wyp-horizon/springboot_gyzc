import { ref } from 'vue'

const initLocalStorage = () => {
  const token = localStorage.getItem('token')
  const userInfoStr = localStorage.getItem('userInfo')
  
  if (userInfoStr) {
    try {
      const userInfoData = JSON.parse(userInfoStr)
      if (userInfoData.nickname === '爱心人士' || userInfoData.nickname === '爱心用户') {
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        return
      }
    } catch (e) {
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
    }
  }
}

initLocalStorage()

const isLoggedIn = ref(!!localStorage.getItem('token'))
const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))
const showLoginDialog = ref(false)
const activeTab = ref('login')

const login = (token, info) => {
  localStorage.setItem('token', token)
  localStorage.setItem('userInfo', JSON.stringify(info))
  isLoggedIn.value = true
  userInfo.value = info
}

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
  isLoggedIn.value = false
  userInfo.value = {}
}

const openLoginDialog = (tab = 'login') => {
  activeTab.value = tab
  showLoginDialog.value = true
}

const closeLoginDialog = () => {
  showLoginDialog.value = false
}

export {
  isLoggedIn,
  userInfo,
  showLoginDialog,
  activeTab,
  login,
  logout,
  openLoginDialog,
  closeLoginDialog
}
