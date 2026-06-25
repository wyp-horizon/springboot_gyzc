import request from './request'

export const healthCheck = () => {
  return request.get('/test/health')
}

export const uploadImage = (file, onUploadProgress) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/upload/image', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    onUploadProgress
  })
}

export const login = (data) => {
  return request.post('/test/login', data)
}

export const getDashboardStats = (period) => {
  return request.get('/dashboard/stats', { params: { period } })
}

export const getDashboardChartData = (period) => {
  return request.get('/dashboard/chart-data', { params: { period } })
}

export const getBannerList = (params) => {
  return request.get('/banner/list', { params })
}

export const getBannerById = (id) => {
  return request.get(`/banner/${id}`)
}

export const createBanner = (data) => {
  return request.post('/banner', data)
}

export const updateBanner = (data) => {
  return request.put('/banner', data)
}

export const deleteBanner = (id) => {
  return request.delete(`/banner/${id}`)
}

export const getNoticeList = (params) => {
  return request.get('/notice/list', { params })
}

export const getNoticeById = (id) => {
  return request.get(`/notice/${id}`)
}

export const createNotice = (data) => {
  return request.post('/notice', data)
}

export const updateNotice = (data) => {
  return request.put('/notice', data)
}

export const deleteNotice = (id) => {
  return request.delete(`/notice/${id}`)
}

export const getProjectList = (params) => {
  return request.get('/project/list', { params })
}

export const getProjectById = (id) => {
  return request.get(`/project/${id}`)
}

export const updateProject = (data) => {
  return request.put('/project', data)
}

export const auditProject = (data) => {
  return request.post('/project/audit', data)
}

export const getUserList = (params) => {
  return request.get('/user/list', { params })
}

export const getUserById = (id) => {
  return request.get(`/user/${id}`)
}

export const updateUser = (data) => {
  return request.put('/user', data)
}

export const getDonateNeedList = (params) => {
  return request.get('/donate-need/list', { params })
}

export const getDonateNeedById = (id) => {
  return request.get(`/donate-need/${id}`)
}

export const createDonateNeed = (data) => {
  return request.post('/donate-need', data)
}

export const updateDonateNeed = (data) => {
  return request.put('/donate-need', data)
}

export const deleteDonateNeed = (id) => {
  return request.delete(`/donate-need/${id}`)
}

export const auditDonateNeed = (data) => {
  return request.post('/donate-need/audit', data)
}

export const getKnowledgeList = (params) => {
  return request.get('/ai/knowledge/list', { params })
}

export const createKnowledge = (data) => {
  return request.post('/ai/knowledge', data)
}

export const updateKnowledge = (data) => {
  return request.put('/ai/knowledge', data)
}

export const deleteKnowledge = (id) => {
  return request.delete(`/ai/knowledge/${id}`)
}

export const getChatRecordList = (params) => {
  return request.get('/ai/chat/list', { params })
}

export const transferToHuman = (data) => {
  return request.post('/ai/chat/transfer', data)
}

export const getAIStats = () => {
  return request.get('/ai/stats')
}

export const getAdList = (params) => {
  return request.get('/ad/list', { params })
}

export const getAdById = (id) => {
  return request.get(`/ad/${id}`)
}

export const createAd = (data) => {
  return request.post('/ad', data)
}

export const updateAd = (data) => {
  return request.put('/ad', data)
}

export const deleteAd = (id) => {
  return request.delete(`/ad/${id}`)
}

export const getDonationList = (params) => {
  return request.get('/donation/list', { params })
}

export const getDonationById = (id) => {
  return request.get(`/donation/${id}`)
}

export const updateDonation = (data) => {
  return request.put('/donation', data)
}

export const auditDonation = (data) => {
  return request.post('/donation/audit', data)
}

export const getStats = () => {
  return request.get('/dashboard/stats')
}

export const getConfigList = (params) => {
  return request.get('/config/list', { params })
}

export const getConfigById = (id) => {
  return request.get(`/config/${id}`)
}

export const createConfig = (data) => {
  return request.post('/config', data)
}

export const updateConfig = (data) => {
  return request.put('/config', data)
}

export const deleteConfig = (id) => {
  return request.delete(`/config/${id}`)
}

export const getLogList = (params) => {
  return request.get('/log/list', { params })
}

export const getLogById = (id) => {
  return request.get(`/log/${id}`)
}

export const deleteLog = (id) => {
  return request.delete(`/log/${id}`)
}

export const clearLog = () => {
  return request.delete('/log/clear')
}

export const getWithdrawList = (params) => {
  return request.get('/withdraw/list', { params })
}

export const getWithdrawById = (id) => {
  return request.get(`/withdraw/${id}`)
}

export const updateWithdraw = (data) => {
  return request.put('/withdraw', data)
}

export const auditWithdraw = (data) => {
  return request.post('/withdraw/audit', data)
}

export const payWithdraw = (data) => {
  return request.post('/withdraw/pay', data)
}

export const getHelpApplyList = (params) => {
  return request.get('/help-apply/list', { params })
}

export const getHelpApplyById = (id) => {
  return request.get(`/help-apply/${id}`)
}

export const updateHelpApply = (data) => {
  return request.put('/help-apply', data)
}

export const auditHelpApply = (data) => {
  return request.post('/help-apply/audit', data)
}

export const helpApply = (data) => {
  return request.post('/help-apply/help', data)
}

export const getDonateItemList = (params) => {
  return request.get('/donate-item/list', { params })
}

export const getDonateItemById = (id) => {
  return request.get(`/donate-item/${id}`)
}

export const updateDonateItem = (data) => {
  return request.put('/donate-item', data)
}

export const auditDonateItem = (data) => {
  return request.post('/donate-item/audit', data)
}

export const sortingDonateItem = (data) => {
  return request.post('/donate-item/sorting', data)
}

export const deliverDonateItem = (data) => {
  return request.post('/donate-item/deliver', data)
}

export const receiveDonateItem = (data) => {
  return request.post('/donate-item/receive', data)
}

export const getKnowledgeCategoryList = () => {
  return request.get('/ai/knowledge-category/list')
}

export const getChatMessages = (sessionId) => {
  return request.get(`/ai/chat/${sessionId}/messages`)
}

export const getAdminList = (params) => {
  return request.get('/admin/list', { params })
}

export const getAdminById = (id) => {
  return request.get(`/admin/${id}`)
}

export const createAdmin = (data) => {
  return request.post('/admin', data)
}

export const updateAdmin = (data) => {
  return request.put('/admin', data)
}

export const deleteAdmin = (id) => {
  return request.delete(`/admin/${id}`)
}

export const resetAdminPassword = (id) => {
  return request.put(`/admin/reset-password/${id}`)
}

export const changeAdminPassword = (data) => {
  return request.put('/admin/change-password', data)
}

export const getVerifyList = (params) => {
  return request.get('/user/verify/list', { params })
}

export const approveVerify = (id) => {
  return request.post(`/user/verify/approve/${id}`)
}

export const rejectVerify = (id, data) => {
  return request.post(`/user/verify/reject/${id}`, data)
}

export const resetVerify = (id) => {
  return request.post(`/user/verify/reset/${id}`)
}

export const getAdminNotificationList = (params) => {
  return request.get('/notification/admin/list', { params })
}

export const sendNotification = (data) => {
  return request.post('/notification/admin/send', data)
}

export const sendSystemNotification = (data) => {
  return request.post('/notification/admin/send-all', data)
}

export const deleteNotification = (id) => {
  return request.delete(`/notification/admin/${id}`)
}

export const getLogistics = (id) => {
  return request.get(`/donate-item/logistics/${id}`)
}

export const collectDonateItem = (data) => {
  return request.post('/donate-item/collect', data)
}

export const getExtensionList = (params) => {
  return request.get('/project-extension/admin-list', { params })
}

export const auditExtension = (data) => {
  return request.post('/project-extension/audit', data)
}

export const getExtensionById = (id) => {
  return request.get(`/project-extension/${id}`)
}

export const exportDonationData = (period) => {
  return request.get('/donation/export', { params: { period } })
}
