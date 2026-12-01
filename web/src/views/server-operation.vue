<template>
  <div class="server-control-container">
    <!-- 表格容器 -->
    <table class="control-table">
      <!-- 表头 -->
      <thead>
        <tr>
          <th colspan="2">服务器开关机控制</th>
        </tr>
      </thead>
      <tbody>
        <!-- 状态行 -->
        <tr>
          <td class="label-cell">服务器开关机状态</td>
          <td class="value-cell">
            <div class="status-item">
              <span class="status-dot" :class="{ active: powerStatus.value === POWER_STATUS.ON }"></span>
              <span>{{ powerStatus.value === POWER_STATUS.OFF ? '关机状态' : '开机状态' }}</span>
            </div>
          </td>
        </tr>

        <!-- 控制选项行 -->
        <tr>
          <td class="label-cell">开关机控制选项</td>
          <td class="value-cell">
            <div class="option-group">
              <div class="option-item">
                <input
                  type="radio"
                  id="power-on"
                  v-model="selectedOption"
                  value="on"
                  @change="handlePowerChange"
                />
                <label for="power-on">开机</label>
              </div>
              <div class="option-item">
                <input
                  type="radio"
                  id="power-off"
                  v-model="selectedOption"
                  value="off"
                  @change="handlePowerChange"
                />
                <label for="power-off">关机</label>
              </div>
              <div class="option-item">
                <input
                  type="radio"
                  id="force-off"
                  v-model="selectedOption"
                  value="force-off"
                  @change="handlePowerChange"
                />
                <label for="force-off">强制关机</label>
              </div>
              <div class="option-item">
                <input
                  type="radio"
                  id="restart"
                  v-model="selectedOption"
                  value="restart"
                  @change="handlePowerChange"
                />
                <label for="restart">重启</label>
              </div>
              <div class="option-item">
                <input
                  type="radio"
                  id="cycle-on"
                  v-model="selectedOption"
                  value="cycle-on"
                  @change="handlePowerChange"
                />
                <label for="cycle-on">循环开机</label>
              </div>
            </div>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'

// 假设你的 ipmiApi 提供了以下方法
import { 
  SoftReboot,     // 重启
  // PowerOn,        // 开机
  // PowerOff,       // 正常关机
  // ForcePowerOff,  // 强制关机
  // CyclePowerOn    // 循环开机
} from '../api/ipmiApi' 

const nodeId = 113 // 示例 ID，实际应动态获取

// 🔹 电源状态枚举
const POWER_STATUS = {
  ON: 'on',
  OFF: 'off',
  RESTARTING: 'restarting'
}

// 🔹 操作标签映射
const ACTION_LABELS = {
  on: '开机',
  off: '关机',
  'force-off': '强制关机',
  restart: '重启',
  'cycle-on': '循环开机'
}

// 当前电源状态
const powerStatus = ref(POWER_STATUS.ON)

// 选中的操作选项
const selectedOption = ref('on')

// 映射选项到 API 调用函数
const ACTION_HANDLERS = {
  // on: () => PowerOn(nodeId),
  // off: () => PowerOff(nodeId),
  // 'force-off': () => ForcePowerOff(nodeId),
  restart: () => SoftReboot(nodeId),
  // 'cycle-on': () => CyclePowerOn(nodeId)
}

// 处理电源操作变化
const handlePowerChange = async () => {
  const action = selectedOption.value
  const actionLabel = ACTION_LABELS[action]

  try {
    await ElMessageBox.confirm(
      `确定要执行【${actionLabel}】操作吗？`,
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        center: true
      }
    )

    const apiHandler = ACTION_HANDLERS[action]
    if (!apiHandler) {
      ElMessage.error('不支持的操作')
      return
    }

    ElMessage.info(`正在执行【${actionLabel}】...`)

    // 发起请求
    const res = await apiHandler()

    // 正确判断后端返回
    if (res?.code === 200) {
      ElMessage.success(`${actionLabel}指令已发送！`)

      // 根据操作更新本地状态
      if (action === 'restart') {
        powerStatus.value = POWER_STATUS.ON
      }
      // 其他操作可类似添加
    } else {
      const errorMsg = res?.msg || res?.message || '操作失败'
      ElMessage.error(`操作失败：${errorMsg}`)
      throw new Error(errorMsg)
    }

  } catch (err) {
    if (err === 'cancel') {
      ElMessage.info('已取消操作')
    } else if (err?.message && err.message.includes('Network Error')) {
      ElMessage.error('网络错误，无法连接服务器')
    } else if (err?.message && err.message.includes('timeout')) {
      ElMessage.error('请求超时，但命令可能已在后台发送')
    } else {
      const errorMsg = err?.message || '操作失败'
      ElMessage.error(`操作失败：${errorMsg}`)
    }

    // 可选：失败后重置 radio
    selectedOption.value = powerStatus.value === POWER_STATUS.ON ? 'on' : 'off'
  }
}
</script>

<style scoped>
.server-control-container {
  font-family: Arial, sans-serif;
  margin: 20px;
}

.control-table {
  width: 100%;
  border-collapse: collapse;
  border: 1px solid #e4e7ed;
  background-color: #fff;
}

.control-table th {
  background-color: #f5f7fa;
  padding: 12px 16px;
  text-align: left;
  font-weight: bold;
  color: #606266;
  border-bottom: 1px solid #e4e7ed;
}

.control-table td {
  padding: 12px 16px;
  border-bottom: 1px solid #e4e7ed;
}

.label-cell {
  font-size: 14px;
  color: #606266;
  vertical-align: middle;
  white-space: nowrap;
}

.value-cell {
  vertical-align: middle;
}

.status-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
}

.status-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  margin-right: 8px;
  background-color: #ccc;
}

.status-dot.active {
  background-color: #409eff;
}

.option-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.option-item {
  display: flex;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #e4e7ed;
}

.option-item:last-child {
  border-bottom: none;
}

.option-item input[type="radio"] {
  margin-right: 8px;
}

.option-item label {
  font-size: 14px;
  color: #606266;
  cursor: pointer;
}

/* 响应式 */
@media (max-width: 768px) {
  .server-control-container {
    margin: 10px;
  }

  .control-table {
    font-size: 14px;
  }
}
</style>