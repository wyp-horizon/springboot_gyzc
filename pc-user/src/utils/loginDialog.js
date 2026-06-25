import { ref, provide, inject } from 'vue'

export const LOGIN_DIALOG_KEY = Symbol('loginDialog')

export function provideLoginDialog() {
  const showLoginDialog = ref(false)
  const activeTab = ref('login')

  const openLogin = (tab = 'login') => {
    activeTab.value = tab
    showLoginDialog.value = true
  }

  const closeLogin = () => {
    showLoginDialog.value = false
  }

  provide(LOGIN_DIALOG_KEY, {
    showLoginDialog,
    activeTab,
    openLogin,
    closeLogin
  })
}

export function useLoginDialog() {
  const dialog = inject(LOGIN_DIALOG_KEY)
  if (!dialog) {
    throw new Error('useLoginDialog must be used within provideLoginDialog')
  }
  return dialog
}
