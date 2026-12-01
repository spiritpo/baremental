/**
 * 验证工具函数
 */

/**
 * 验证单个IP地址是否为有效的IPv4格式
 * @param {string} ip - IP地址字符串
 * @returns {boolean} 是否为有效的IPv4地址
 */
export const validateIPv4 = (ip) => {
  if (!ip || typeof ip !== 'string') return false
  const ipRegex = /^(\d{1,3})\.(\d{1,3})\.(\d{1,3})\.(\d{1,3})$/
  const match = ip.trim().match(ipRegex)
  if (!match) return false
  
  // 检查每个段是否在0-255范围内
  for (let i = 1; i <= 4; i++) {
    const segment = parseInt(match[i], 10)
    if (segment < 0 || segment > 255) {
      return false
    }
  }
  return true
}

/**
 * 验证IP地址字符串（支持多个IP用逗号分隔）
 * @param {string} ipStr - IP地址字符串，可以是单个IP或多个IP用逗号分隔
 * @returns {object} { valid: boolean, message: string }
 */
export const validateIPAddress = (ipStr) => {
  if (!ipStr || typeof ipStr !== 'string') {
    return { valid: false, message: 'IP地址不能为空' }
  }
  
  const trimmed = ipStr.trim()
  if (!trimmed) {
    return { valid: false, message: 'IP地址不能为空' }
  }
  
  // 支持多个IP用逗号分隔
  const ipList = trimmed.split(',').map(ip => ip.trim()).filter(ip => ip)
  
  if (ipList.length === 0) {
    return { valid: false, message: 'IP地址不能为空' }
  }
  
  // 验证每个IP地址
  for (let i = 0; i < ipList.length; i++) {
    const ip = ipList[i]
    if (!validateIPv4(ip)) {
      return { 
        valid: false, 
        message: `第${i + 1}个IP地址格式不正确，请输入xxx.xxx.xxx.xxx格式` 
      }
    }
  }
  
  return { valid: true, message: '' }
}

/**
 * 验证数字类型
 * @param {any} value - 要验证的值
 * @returns {object} { valid: boolean, message: string, number: number | null }
 */
export const validateNumber = (value) => {
  if (value === null || value === undefined || value === '') {
    return { valid: false, message: '请输入数字', number: null }
  }
  
  // 如果已经是数字类型
  if (typeof value === 'number') {
    if (isNaN(value)) {
      return { valid: false, message: '请输入有效的数字', number: null }
    }
    return { valid: true, message: '', number: value }
  }
  
  // 如果是字符串，尝试转换为数字
  if (typeof value === 'string') {
    const trimmed = value.trim()
    if (!trimmed) {
      return { valid: false, message: '请输入数字', number: null }
    }
    
    // 检查是否包含非数字字符（除了负号和小数点）
    const numberRegex = /^-?\d+(\.\d+)?$/
    if (!numberRegex.test(trimmed)) {
      return { valid: false, message: '只能输入数字', number: null }
    }
    
    const num = parseFloat(trimmed)
    if (isNaN(num)) {
      return { valid: false, message: '请输入有效的数字', number: null }
    }
    
    return { valid: true, message: '', number: num }
  }
  
  return { valid: false, message: '请输入数字', number: null }
}

/**
 * 验证正整数（用于内存大小、容量等）
 * @param {any} value - 要验证的值
 * @param {number} min - 最小值，默认为1
 * @returns {object} { valid: boolean, message: string, number: number | null }
 */
export const validatePositiveInteger = (value, min = 1) => {
  const numResult = validateNumber(value)
  if (!numResult.valid) {
    return numResult
  }
  
  const num = numResult.number
  if (num < min) {
    return { 
      valid: false, 
      message: `数字必须大于等于${min}`, 
      number: null 
    }
  }
  
  // 检查是否为整数
  if (!Number.isInteger(num)) {
    return { valid: false, message: '请输入整数', number: null }
  }
  
  return { valid: true, message: '', number: num }
}

