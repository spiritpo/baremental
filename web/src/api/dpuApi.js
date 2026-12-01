import { dpuRequest } from "../utils/request"

// 获取 DPU 状态信息（可选传入config用于静默错误等）
export const getDpuStatus = (host, config = {}) => {
  const url = host ? `/initiator/list_dpu?host=${encodeURIComponent(host)}` : '/initiator/list_dpu'
  return dpuRequest.get(url, {}, true, config)
}

// 绑定 LUN 到 DPU
export const bindLun = (data) => {
  // host是DPU节点的存储网IP（用于构建curl命令的URL）
  // addrs.ip是卷的节点IP（在请求体中）
  const url = data.host ? `/initiator/add_dpu?host=${encodeURIComponent(data.host)}` : '/initiator/add_dpu'
  return dpuRequest.post(url, {
    Luns: [{
      nqnName: data.name,
      clstDev: data.devicePath,
      type: 'nvmeof',
      addrs: [{
        ip: data.volumeNodeIp, // 卷的节点IP
        port: data.volumeNodePort || 4421 // 卷的节点端口
      }]
    }]
  })
}

// 解除 LUN 绑定
export const unbindLun = (host) => {
  const url = host ? `/initiator/delete_dpu?host=${encodeURIComponent(host)}` : '/initiator/delete_dpu'
  return dpuRequest.delete(url)
} 
