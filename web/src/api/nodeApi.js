import { nodeRequest } from "../utils/request"

// export const getNodeListApi = () => {
//   return nodeRequest.get('/node/node_list')
// }

// 查询管理节点列表
export const getManageNodeListApi = () => {
  return nodeRequest.get('/manage_nodes/list')
}

// 添加管理节点
export const postManageNodeAddApi = (data) => {
  return nodeRequest.post('/manage_nodes/add', {
    "name": data.name,
    "management_ip": data.management_ip,
    "mapping_ip": data.mapping_ip
  })
}

// 更新管理节点
export const putManageNodeEditApi = (data) => {
  return nodeRequest.put('/manage_nodes/edit', {
    "node_id": data.node_id,
    "name": data.name,
    "management_ip": data.management_ip,
    "mapping_ip": data.mapping_ip
  })
}


// 删除管理节点
export const deleteManageNodeDelApi = (node_id) => {
  return nodeRequest.delete(`/manage_nodes/del/${node_id}`)
}


// 查询存储节点列表
export const getStorageNodeListApi = () => {
  return nodeRequest.get('/storage_nodes/list')
}

// 添加存储节点
export const postStorageNodeAddApi = (data) => {
  return nodeRequest.post('/storage_nodes/add', {
    "name": data.name,
    "management_ip": data.management_ip,
    "mapping_ip": data.mapping_ip  
  })
}

// 更新存储节点
export const putStorageNodeEditApi = (data) => {
  return nodeRequest.put('/storage_nodes/edit', {
    "node_id": data.node_id,
    "name": data.name,
    "management_ip": data.management_ip,
    "mapping_ip": data.mapping_ip
  
  })
}


// 删除存储节点
export const deleteStorageNodeDelApi = (node_id) => {
  return nodeRequest.delete(`/storage_nodes/del/${node_id}`)
}

// Ping 存储节点
export const getStorageNodePingApi = (node_id) => {
  return nodeRequest.get(`/storage_nodes/ping/${node_id}`)
}

// 查询Dpu节点列表
export const getDpuNodeListApi = () => {
  return nodeRequest.get('/dpu_nodes/list')
}

// 添加Dpu节点
export const postDpuNodeAddApi = (data) => {
  return nodeRequest.post('/dpu_nodes/add', {
    "name": data.name,
    "management_ip": data.management_ip,
    "storage_network": data.storage_network,
    "bmc_ip": data.bmc_ip,
    "ipmi_username": data.ipmi_username,
    "ipmi_password": data.ipmi_password,
    "model": data.model,
    "sn_number": data.snNumber
  })
}

// 更新Dpu节点
export const putDpuNodeEditApi = (data) => {
  return nodeRequest.put('/dpu_nodes/edit', {
    "node_id": data.node_id,
    "name": data.name,
    "management_ip": data.management_ip,
    "storage_network": data.storage_network,
    "bmc_ip": data.bmc_ip,
    "ipmi_username": data.ipmi_username,
    "ipmi_password": data.ipmi_password,
    "model": data.model,
    "sn_number": data.snNumber
  })
}


// 删除Dpu节点
export const deleteDpuNodeDelApi = (id) => {
  return nodeRequest.delete(`/dpu_nodes/del/${id}`)
}

// 根据存储网地址更新 DPU host 挂载记录（dpu_host_IP 存储卷名称）
export const updateDpuHostMountApi = (data) => {
  const params = new URLSearchParams()
  params.append('storage_network', data.storage_network)
  params.append('volume_name', data.volume_name || '')
  return nodeRequest.post(`/dpu_nodes/update_host_mount?${params.toString()}`)
}

// 根据节点ID更新 DPU os 挂载记录（dpu_os_IP 存储实例名称）
export const updateDpuOsMountApi = (data) => {
  const params = new URLSearchParams()
  params.append('node_id', data.node_id)
  params.append('instance_name', data.instance_name || '')
  return nodeRequest.post(`/dpu_nodes/update_os_mount?${params.toString()}`)
}