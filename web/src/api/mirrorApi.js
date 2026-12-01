import request, { service } from '../utils/request'

// ==================== 镜像文件相关 API ====================

// 获取镜像文件列表（从 /data/images/upload 目录）
export const getMirrorList = () => {
  return request.get('/image/list')
}

// 上传镜像文件（上传到 /data/images/upload 目录）
export const uploadMirror = (formData, onUploadProgress) => {
  // 注意：不要手动设置 Content-Type，让 axios 自动设置
  // 当 data 是 FormData 时，axios 会自动设置正确的 Content-Type（包含 boundary）
  return service.post('/image/upload', formData, {
    // 不设置 headers，让 axios 自动处理 FormData 的 Content-Type
    onUploadProgress: (progressEvent) => {
      if (onUploadProgress && progressEvent.total) {
        const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total)
        onUploadProgress(percentCompleted)
      }
    },
    timeout: 30 * 60 * 1000 // 当前设置30分钟超时，可更改
  })
}

// 编辑镜像名称描述
export const updataMirrorInfo = (data) => {
  return request.put('/image/update', {
    imageId: data.imageId,
    name: data.name,
    description: data.description
  })
}

// 删除镜像
export const deleteMirror = (imageId) => {
  return request.delete(`/image/delete/${imageId}`)
}


// 导出镜像：/image/export/{imageId}
export const exportImageById = (imageId) => {
  return request.post(`/image/export/${imageId}`)
}

// 下载镜像文件：/image/download/{imageId}
export const downloadImageById = (imageId, onDownloadProgress, signal) => {
  return service.get(`/image/download/${imageId}`, {
    responseType: 'blob',
    timeout: 30 * 60 * 1000, // 文件下载可能需要更长时间
    onDownloadProgress: (progressEvent) => {
      if (onDownloadProgress && progressEvent.total) {
        const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total)
        onDownloadProgress(percentCompleted)
      }
    },
    signal
  })
}

// 镜像列表：/image/list
export const getAllImages = () => {
  return request.get('/image/list')
}

// 镜像详情：/image/{imageId}
export const getImageById = (imageId) => {
  return request.get(`/image/${imageId}`)
}

// 下载镜像文件（从 /data/images/export 目录下载）
export const downloadMirror = (mirrorName) => {
  return service.get(`/image/download/${mirrorName}`, {
    responseType: 'blob',
    timeout: 30 * 60 * 1000 // 文件下载可能需要更长时间
  })
}


// ==================== 母盘相关 API ====================

// 获取母盘列表
export const getMasterDiskList = () => {
  return request.get('/image/master/list')
}

// 从镜像文件创建母盘
// 例如：storadm cluster lun backup import -d /dev/ImgUbuntu2204 -f ubuntu2204.img
export const createMasterDiskFromImage = (data) => {
  return request.post('/image/master/create', {
    deviceName: data.deviceName,  // 例如：ImgUbuntu2204
    imageFileName: data.imageFileName  // 例如：ubuntu2204.img
  })
}

// 导出母盘为镜像文件 (POST /image/export/{templateId}?fileName=xxx.img)
// 例如：storadm cluster lun backup export -d /dev/ImgUbuntu2204 -f ubuntu2204.img
export const createImageFromMasterDisk = (templateId, fileName) => {
  return request.post(
    `/image/export/${templateId}`,
    null,
    true,
    { params: fileName ? { fileName } : {} }
  )
}

// 提升卷为母盘
export const promoteVolumeToMaster = (data) => {
  return request.post('/image/promote', data)
}

// 取消母盘状态
export const demoteVolumeFromMaster = (volumeName) => {
  return request.post('/image/demote', null, {
    params: { volumeName }
  })
}

// 删除母盘 (DELETE /image/master/delete/{templateId})
export const deleteMasterDisk = (templateId) => {
  return request.delete(`/image/master/delete/${templateId}`)
}
 
// 仅删除母盘数据库记录
export const deleteMasterDiskRecord = (templateId) => {
  return request.delete(`/image/master/delete-db/${templateId}`)
}
