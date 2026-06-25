import request from './request'

export const getBannerList = (platform = 'pc') => {
  return request.get('/banner/enabled', { params: { platform } })
}

export const getProjectList = (params) => {
  return request.get('/project/list', { params })
}

export const getProjectDetail = (id) => {
  return request.get(`/project/${id}`)
}

export const getProjectById = (id) => {
  return request.get(`/project/${id}`)
}

export const login = (data) => {
  return request.post('/user/login', data)
}

export const register = (data) => {
  return request.post('/user/register', data)
}

export const getCaptcha = () => {
  return request.get('/captcha/generate')
}

export const verifyCaptcha = (data) => {
  return request.post('/captcha/verify', data)
}

export const getDashboardStats = () => {
  return request.get('/dashboard/stats')
}

export const getDonationList = (params) => {
  return request.get('/donation/list', { params })
}

export const getDonationsByProjectId = (projectId) => {
  return request.get(`/donation/project/${projectId}`)
}

export const donateProject = (data) => {
  return request.post('/donation', data)
}

export const getNoticeList = (params) => {
  return request.get('/notice/list', { params })
}

export const getNoticeEnabled = (type) => {
  return request.get('/notice/enabled', { params: { type } })
}

export const getNoticeDetail = (id) => {
  return request.get(`/notice/${id}`)
}

export const getDonateNeedList = (params) => {
  return request.get('/donate-need/list', { params })
}

export const getDonateNeedEnabled = () => {
  return request.get('/donate-need/enabled')
}

export const getDonateNeedDetail = (id) => {
  return request.get(`/donate-need/${id}`)
}

export const submitDonation = (data) => {
  return request.post('/test/donation', data)
}

export const getUserInfo = () => {
  return request.get('/user/info')
}

export const getUserDonations = () => {
  return request.get('/user/donations')
}

export const createProject = (data) => {
  return request.post('/project', data)
}

export const updateProject = (data) => {
  return request.put('/project', data)
}

export const getUserProjects = () => {
  return request.get('/user/my-projects')
}

export const submitItemDonation = (data) => {
  console.log('提交捐赠数据:', data)
  return request.post('/donate-need/donate', data)
}

export const getUserItemDonations = () => {
  return request.get('/user/item-donations')
}

export const getChatHistory = () => {
  return request.get('/ai/chat/history')
}

export const sendChatMessage = (data) => {
  return request.post('/ai/chat', data)
}

export const submitFeedback = (data) => {
  return request.post('/ai/chat/feedback', data)
}

export const transferToHuman = (data) => {
  return request.post('/ai/chat/transfer', data)
}

export const getAdList = (platform = 'pc') => {
  return request.get('/ad/enabled', { params: { platform } })
}

export const updateAvatar = (data) => {
  return request.post('/user/avatar', data)
}

export const getLogistics = (id) => {
  return request.get(`/donate-item/logistics/${id}`)
}

export const submitVerify = (data) => {
  return request.post('/user/verify', data)
}

export const getHelpApplyList = (params) => {
  return request.get('/help-apply/list', { params })
}

export const getHelpApplyDetail = (id) => {
  return request.get(`/help-apply/${id}`)
}

export const getNotificationList = (params) => {
  return request.get('/notification/user/list', { params })
}

export const getUnreadCount = () => {
  return request.get('/notification/user/unread-count')
}

export const markAsRead = (id) => {
  return request.post(`/notification/user/mark-read/${id}`)
}

export const markAllAsRead = () => {
  return request.post('/notification/user/mark-all-read')
}

export const deleteNotification = (id) => {
  return request.delete(`/notification/user/${id}`)
}

export const updateUserInfo = (data) => {
  return request.put('/user', data)
}

export const applyProjectExtension = (data) => {
  return request.post('/project-extension/apply', data)
}

export const getMyExtensionList = (params) => {
  return request.get('/project-extension/my-list', { params })
}

export const getEnabledKnowledge = () => {
  return request.get('/ai/knowledge/enabled')
}

export const sendAIChat = (data) => {
  return request.post('/ai/chat/send', data)
}

export const getUserDonateList = (params) => {
  return request.get('/donate-item/user/list', { params })
}

export const getDonateItemDetail = (id) => {
  return request.get(`/donate-item/${id}`)
}

export const userShipDonate = (data) => {
  return request.post('/donate-item/user/ship', data)
}

export const changePassword = (data) => {
  return request.post('/user/change-password', data)
}
