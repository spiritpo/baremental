import { nodeRequest } from '../utils/request'

// 获取裸金属实例列表
export const getBMSInstanceList = () => {
  return nodeRequest.get('/bms_instances/list')
}

// 获取裸金属实例详情
export const getBMSInstanceDetail = (instanceId) => {
  return nodeRequest.get(`/bms_instances/detail/${instanceId}`)
}

// 创建裸金属实例
export const createBMSInstance = (data) => {
  const params = {
    name: data.name,
    sourceImage: data.sourceImage,
    nodeId: data.nodeId
  }
  if (data.description) params.description = data.description
  if (data.instanceType) params.instanceType = data.instanceType
  return nodeRequest.post('/bms_instances/add', params)
}

// 更新裸金属实例
export const updateBMSInstance = (data) => {
  const params = {
    instanceId: data.instanceId,
    name: data.name
  }
  if (data.description) params.description = data.description
  if (data.instanceType) params.instanceType = data.instanceType
  if (data.nodeId) params.nodeId = data.nodeId
  return nodeRequest.put('/bms_instances/edit', params)
}

// 删除裸金属实例
export const deleteBMSInstance = (instanceId) => {
  return nodeRequest.delete(`/bms_instances/del/${instanceId}`)
}

// 挂载卷到裸金属实例
export const mountToBMS = (instanceId) => {
  return nodeRequest.post(`/bms_instances/mount?instanceId=${instanceId}`)
}

// 启动实例（后端执行业务流程）
export const startBMSInstance = (instanceId) => {
  return nodeRequest.post(`/bms_instances/start/${instanceId}`)
}

// 查询启动进度
export const getStartProgress = (instanceId) => {
  return nodeRequest.get(`/bms_instances/start/status/${instanceId}`)
}

// 同步实例运行状态（根据实际挂载更新数据库）
export const syncInstanceStatuses = () => {
  return nodeRequest.post('/bms_instances/status/sync')
}

// 卸载裸金属实例的卷
export const unmountVolumeFromBMS = (data) => {
  return nodeRequest.post('/bms_instances/unmount_volume', {
    instance_id: data.instance_id,
    volume_name: data.volume_name
  })
}

// 获取裸金属实例已挂载的卷列表
export const getBMSInstanceVolumes = (instanceId) => {
  return nodeRequest.get(`/bms_instances/volumes/${instanceId}`)
}

