import request from '@/utils/request'

// 创建NVMe-oF映射目标
export const createMapTarget = (data) => {
  return request.post('/maptargets/add_lun', [{
    lun: {
      name: data.name,
      clstDev: data.devicePath,
      capacity: data.capacity
    },
    number: data.number,
    type: data.type
  }])
}

// 查询单个映射详情
export const getMapInfo = (data) => {
  return request.post('/maptargets/info_lun', [{
    lun: {
      name: data.name,
      clstDev: data.devicePath
    }
  }])
}

export const removeMapTarget = (data) => {
  const requestBody = [{
    lun: {
      name: data.name,
      clstDev: data.devicePath
    }
  }]

  // 直接传递 requestBody 作为请求体
  return request.delete('/maptargets/delete_lun', requestBody)
}

// 获取映射列表
export const getMapList = () => {
  return request.get('/maptargets/list_lun')
}