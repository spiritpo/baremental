import { nodeRequest } from '../utils/request'

// 查询服务器列表
export const getServerListApi = () => {
  return nodeRequest.get('/servers/list')
}

// 添加服务器
export const postServerAddApi = (data) => {
  return nodeRequest.post('/servers/add', {
    name: data.name,
    management_ip: data.management_ip,
    mapping_ip: data.mapping_ip,
  })
}

// 更新服务器
export const putServerEditApi = (data) => {
  return nodeRequest.put('/servers/edit', {
    server_id: data.server_id,
    name: data.name,
    management_ip: data.management_ip,
    mapping_ip: data.mapping_ip,
  })
}

// 删除服务器
export const deleteServerDelApi = (id) => {
  return nodeRequest.delete(`/servers/del/${id}`)
}


