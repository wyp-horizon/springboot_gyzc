import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const userInfo = ref(null)

  const setUserInfo = (info) => {
    userInfo.value = info
    if (info) {
      localStorage.setItem('userInfo', JSON.stringify(info))
    }
  }

  const clearUserInfo = () => {
    userInfo.value = null
    localStorage.removeItem('userInfo')
  }

  const initUserInfo = () => {
    const stored = localStorage.getItem('userInfo')
    if (stored) {
      userInfo.value = JSON.parse(stored)
    }
  }

  const getRoleType = () => {
    return userInfo.value?.roleType || 2
  }

  const isSuperAdmin = () => {
    return getRoleType() === 1
  }

  const isAdmin = () => {
    return getRoleType() === 2
  }

  const isAuditor = () => {
    return getRoleType() === 3
  }

  // 定义角色权限 - 更精细的权限控制
  const rolePermissions = {
    1: ['/dashboard', '/system', '/user', '/crowd', '/donation', '/notification', '/ai'],
    2: ['/dashboard', '/system', '/user', '/crowd', '/donation', '/notification', '/ai'],
    3: ['/dashboard', '/crowd/audit', '/crowd/withdraw', '/crowd/extension', '/user/verify']
  }

  // 定义菜单权限 - 更详细的菜单配置
  const menuConfig = [
    {
      key: 'dashboard',
      path: '/dashboard',
      icon: 'DataLine',
      title: '数据大盘',
      permission: '/dashboard',
      roles: [1, 2, 3]
    },
    {
      key: 'system',
      title: '系统管理',
      icon: 'Setting',
      permission: '/system',
      roles: [1, 2],
      children: [
        { path: '/system/banner', title: '轮播图管理', roles: [1, 2] },
        { path: '/system/ad', title: '广告管理', roles: [1, 2] },
        { path: '/system/notice', title: '公告管理', roles: [1, 2] },
        { path: '/system/admin', title: '管理员管理', roles: [1] },
        { path: '/system/config', title: '系统配置', roles: [1, 2] }
      ]
    },
    {
      key: 'user',
      title: '用户管理',
      icon: 'User',
      permission: '/user',
      roles: [1, 2, 3],
      children: [
        { path: '/user/index', title: '用户列表', roles: [1, 2] },
        { path: '/user/verify', title: '实名认证审核', roles: [1, 2, 3] }
      ]
    },
    {
      key: 'crowd',
      title: '众筹管理',
      icon: 'Coin',
      permission: '/crowd',
      roles: [1, 2, 3],
      children: [
        { path: '/crowd/project', title: '项目管理', roles: [1, 2] },
        { path: '/crowd/audit', title: '项目审核', roles: [1, 2, 3] },
        { path: '/crowd/withdraw', title: '提现审核', roles: [1, 2, 3] },
        { path: '/crowd/extension', title: '延期审核', roles: [1, 2, 3] }
      ]
    },
    {
      key: 'donation',
      title: '旧物捐赠',
      icon: 'Box',
      permission: '/donation',
      roles: [1, 2],
      children: [
        { path: '/donation/index', title: '捐赠管理', roles: [1, 2] },
        { path: '/donation/demand', title: '需求管理', roles: [1, 2] }
      ]
    },
    {
      key: 'notification',
      title: '消息通知',
      icon: 'Bell',
      permission: '/notification',
      roles: [1, 2],
      children: [
        { path: '/notification/index', title: '通知管理', roles: [1, 2] }
      ]
    },
    {
      key: 'ai',
      title: 'AI智能',
      icon: 'ChatDotRound',
      permission: '/ai',
      roles: [1, 2],
      children: [
        { path: '/ai/chat', title: 'AI客服对话', roles: [1, 2] },
        { path: '/ai/knowledge', title: '知识库管理', roles: [1, 2] },
        { path: '/ai/stats', title: 'AI数据统计', roles: [1, 2] }
      ]
    }
  ]

  const hasPermission = (path) => {
    const role = getRoleType()
    const permissions = rolePermissions[role] || []
    
    for (const permission of permissions) {
      if (path.startsWith(permission)) {
        return true
      }
    }
    return false
  }

  const hasMenuPermission = (menu) => {
    const role = getRoleType()
    return menu.roles && menu.roles.includes(role)
  }

  const getVisibleMenus = () => {
    const role = getRoleType()

    const filterMenu = (menus) => {
      return menus.filter(menu => {
        // 检查当前角色是否有权限访问这个菜单
        if (!hasMenuPermission(menu)) {
          return false
        }
        
        // 如果有子菜单，过滤子菜单
        if (menu.children) {
          menu.children = filterMenu(menu.children)
          return menu.children.length > 0
        }
        return true
      })
    }

    return filterMenu(JSON.parse(JSON.stringify(menuConfig)))
  }

  // 检查是否可以访问系统管理
  const canAccessSystem = () => {
    return isSuperAdmin() || isAdmin()
  }

  // 检查是否可以访问用户管理
  const canAccessUser = () => {
    return isSuperAdmin() || isAdmin() || isAuditor()
  }

  // 检查是否可以访问管理员管理
  const canAccessAdminManage = () => {
    return isSuperAdmin()
  }

  // 检查是否可以编辑超级管理员
  const canEditSuperAdmin = () => {
    return isSuperAdmin()
  }

  return {
    userInfo,
    setUserInfo,
    clearUserInfo,
    initUserInfo,
    getRoleType,
    isSuperAdmin,
    isAdmin,
    isAuditor,
    hasPermission,
    hasMenuPermission,
    getVisibleMenus,
    canAccessSystem,
    canAccessUser,
    canAccessAdminManage,
    canEditSuperAdmin
  }
})
