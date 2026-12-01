import { nodeRequest } from '@/utils/request'

// 查询存储集群列表
export const getStorageClusterListApi = () => {
  return nodeRequest.get('/storage_clusters/list')
}

// 创建存储集群
export const createStorageClusterApi = (data) => {
  return nodeRequest.post('/storage_clusters/create', data)
}

// 删除存储集群
export const deleteStorageClusterApi = (id) => {
  return nodeRequest.delete(`/storage_clusters/delete/${id}`)
}
