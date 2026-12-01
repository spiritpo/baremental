import axios from "axios";
import { ElMessage, ElLoading } from 'element-plus'

// 普通请求实例
const service = axios.create({
  baseURL: '/dev-api', // 普通请求基础路径
  timeout: 1800000,
  withCredentials: true,
})

const nodeService = axios.create({
  baseURL: '/node-api', // 普通请求基础路径
  timeout: 150000,
  withCredentials: true,
})

// DPU 专用请求实例
const dpuService = axios.create({
  baseURL: '/dpu-api', // DPU 请求基础路径
  timeout: 15000,
  withCredentials: true,
})

// ipmi 专用请求实例
const ipmiService = axios.create({
  baseURL: '/ipmi', // ipmi请求基本路径
  timeout: 50000,
  withCredentials: true
})

// 加载状态控制
let loadingInstance = null
const showLoading = () => {
  if (!loadingInstance) {
    loadingInstance = ElLoading.service({
      lock: true,
      text: '加载中...',
      background: 'rgba(0, 0, 0, 0.7)'
    })
  }
}
const hideLoading = () => {
  if (loadingInstance) {
    loadingInstance.close()
    loadingInstance = null
  }
}

// 通用请求拦截器
const setupInterceptor = (instance) => {
  instance.interceptors.request.use(config => {
    // 获取JWT令牌
    const token = localStorage.getItem('jwt_token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    
    // 对于非认证接口，仍然添加ACCESS-TOKEN（兼容现有API）
    // 认证接口(/auth/*)不需要任何令牌
    if (!config.url.includes('/auth/')) {
      config.headers['ACCESS-TOKEN'] = process.env.VUE_APP_ACCESS_TOKEN || ''
    }
    
    return config
  }, error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  })

  instance.interceptors.response.use(
    response => {
      // 如果是 blob 类型（文件下载），直接返回 response 对象
      if (response.config.responseType === 'blob') {
        return response
      }
      if (response.status === 200) return response.data
      return Promise.reject(new Error(response.msg))
    },
    error => {
      console.error('响应错误:', error)
      const cfg = error?.config || {}
      const headers = cfg?.headers || {}
      const silent = cfg?.silent === true || headers['X-SILENT-ERROR'] === true || headers['X-SILENT-ERROR'] === 'true'
      if (error.message === 'Network Error') {
        if (!silent) ElMessage.error('网络异常，请检查后端服务是否启动')
      } else if (error.response?.status === 401) {
        // 401错误时清除本地令牌并跳转到登录页
        localStorage.removeItem('jwt_token')
        localStorage.removeItem('isLogin')
        localStorage.removeItem('userInfo')
        if (!silent) ElMessage.error('认证失败，请重新登录')
        // 如果不在登录页面，则跳转到登录页
        if (window.location.hash !== '#/login') {
          window.location.hash = '#/login'
        }
      } else {
        if (!silent) ElMessage.error(error.message || '请求失败')
      }
      return Promise.reject(error)
    }
  )
}

// 为两个实例设置拦截器
setupInterceptor(service)
setupInterceptor(nodeService)
setupInterceptor(dpuService)
setupInterceptor(ipmiService)

// 封装请求方法
const createRequestMethods = (instance) => ({
  get(url, params = {}, showLoadingFlag = true, config = {}) {
    if (showLoadingFlag) showLoading()
    return instance.get(url, { params, ...config })
      .finally(() => showLoadingFlag && hideLoading())
  },
  post(url, data = {}, showLoadingFlag = true, config = {}) {
    if (showLoadingFlag) showLoading()
    return instance.post(url, data, config)
      .finally(() => showLoadingFlag && hideLoading())
  },
  put(url, data = {}, showLoadingFlag = true) {
    if (showLoadingFlag) showLoading()
    return instance.put(url, data)
      .finally(() => showLoadingFlag && hideLoading())
  },
  delete(url, data = {}, showLoadingFlag = true) {
    if (showLoadingFlag) showLoading()
    return instance.delete(url, { data })
      .finally(() => showLoadingFlag && hideLoading())
  }
})

// 创建不同实例的请求方法
const request = createRequestMethods(service)        // 普通请求
const nodeRequest = createRequestMethods(nodeService) // 节点请求
const dpuRequest = createRequestMethods(dpuService) // DPU 专用请求
const ipmiRequest = createRequestMethods(ipmiService)

export default request
export { dpuRequest, hideLoading, showLoading, nodeRequest, ipmiRequest, service }
