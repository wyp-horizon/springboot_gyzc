import { ref, provide, inject } from 'vue'

export const AUTH_KEY = Symbol('auth')

export function provideAuth() {
  const isLoggedIn = ref(!!localStorage.getItem('token'))
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || '{}'))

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

  provide(AUTH_KEY, {
    isLoggedIn,
    userInfo,
    login,
    logout
  })
}

export function useAuth() {
  const auth = inject(AUTH_KEY)
  if (!auth) {
    throw new Error('useAuth must be used within provideAuth')
  }
  return auth
}
