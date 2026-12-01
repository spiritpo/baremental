import request from '../utils/request'

// 查询操作日志列表（分页）
export const getOperationLogs = (params) => {
  return request.get('/operation-logs/list', params)
}

// 查询操作日志详情
export const getOperationLogDetail = (logId) => {
  return request.get(`/operation-logs/${logId}`)
}

// 删除操作日志
export const deleteOperationLog = (logId) => {
  return request.delete(`/operation-logs/${logId}`)
}

// 批量删除操作日志
export const batchDeleteOperationLogs = (logIds) => {
  return request.delete('/operation-logs/batch', logIds)
}

// 清理过期日志
export const cleanExpiredLogs = (retentionDays = 30) => {
  return request.post(`/operation-logs/clean?retentionDays=${retentionDays}`, {}, false)
}

// 导出操作日志
export const exportOperationLogs = (params) => {
  return request.get('/operation-logs/export', params)
}