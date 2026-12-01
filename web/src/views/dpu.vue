<template>
  <div class="dpu-manage">
    <div class="page-title-bar">
      <span class="page-title">DPU管理</span>
    </div>
    <div class="action-group">
      <button class="action-btn" @click="refreshList">刷新</button>
    </div>
    <table class="dpu-table">
      <thead>
        <tr>
          <th>节点名称</th>
          <th>主机IP</th>
          <th>dpu os IP2(实例)</th>
          <th>挂载的卷</th>
          <th>挂载的实例</th>
          <th>状态</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="dpuNodes.length === 0">
          <td colspan="7" style="text-align: center;">暂无数据</td>
        </tr>
        <tr v-for="node in dpuNodes" :key="node.node_id">
          <td>{{ node.name }}</td>
          <td>{{ node.management_ip || '-' }}</td>
          <td>{{ node.storage_network || '-' }}</td>
          <td>{{ node.dpu_host_IP || '-' }}</td>
          <td>{{ node.dpu_os_IP || '-' }}</td>
          <td>{{ node.mounted ? '有挂载' : '无' }}</td>
          <td>
            <button class="table-btn" @click="openMountDrawer(node)">卷挂载</button>
            <button class="table-btn" @click="handleUnmount(node)">解挂载</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 卷挂载抽屉 -->
    <div v-if="showMountDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>卷挂载</span>
          <span class="drawer-close" @click="showMountDrawer = false">×</span>
        </div>
        <div class="drawer-body">
          <div class="form-item">
            <label>卷映射名称</label>
            <select v-model="mountForm.name" @change="handleVolumeChange" class="select-input">
              <option value="" disabled>请选择卷映射</option>
              <option v-for="option in volumeOptions" :key="option.name" :value="option.name">
                {{ option.name }}
              </option>
            </select>
            <div v-if="isFetchingVolumes" class="field-hint">加载中...</div>
            <div v-else-if="!volumeOptions.length" class="field-hint">暂无可用卷</div>
          </div>
          <div class="form-item">
            <label>节点</label>
            <input :value="mountForm.nodeId ? (dpuNodes.find(n => n.node_id === mountForm.nodeId)?.name || '未知节点') : '请先选择节点'" readonly class="select-input" />
          </div>
          <div class="form-item">
            <label>设备路径</label>
            <input v-model="mountForm.devicePath" placeholder="请选择卷映射后自动填充" readonly />
          </div>
          <div class="form-item">
            <label>IP地址</label>
            <select v-model="mountForm.volumeNodeIp" @change="handleVolumeNodeIpChange" class="select-input" :disabled="!mountForm.name || !volumeNodeOptions.length">
              <option value="" disabled>请先选择卷映射</option>
              <option v-for="option in volumeNodeOptions" :key="option.ip" :value="option.ip">
                {{ option.ip }}:{{ option.port }}
              </option>
            </select>
            <div v-if="!mountForm.name" class="field-hint">请先选择卷映射</div>
            <div v-else-if="!volumeNodeOptions.length" class="field-hint">当前卷无可用节点IP</div>
          </div>
          <div v-if="mountError" class="error-message">{{ mountError }}</div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="showMountDrawer = false">取消</button>
          <button class="drawer-btn primary" @click="handleMount">确定</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getDpuStatus, bindLun, unbindLun } from '@/api/dpuApi'
import { getMapList } from '@/api/volumnApi'
import { getDpuNodeListApi, updateDpuHostMountApi, updateDpuOsMountApi } from '@/api/nodeApi'
import { getBMSInstanceList } from '@/api/BMSInstanceApi'

export default {
  name: 'DpuManage',
  setup() {
    const loading = ref(false)
    const dpuNodes = ref([])
    const showMountDrawer = ref(false)
    const mountError = ref('')
    const volumeOptions = ref([])
    const isFetchingVolumes = ref(false)
    const mountForm = ref({
      name: '',
      nodeId: '',
      devicePath: '',
      volumeNodeIp: '', // 卷的节点IP（用于addrs.ip）
      volumeNodePort: 4421, // 卷的节点端口（用于addrs.port）
      dpuHostIp: '' // DPU节点的dpu os IP2(实例)（用于host参数）
    })
    const volumeNodeOptions = ref([]) // 卷的节点IP选项列表

    const fetchVolumeOptions = async () => {
      isFetchingVolumes.value = true
      try {
        // 获取实例列表，用于过滤
        let instanceNameSet = new Set()
        try {
          const instanceRes = await getBMSInstanceList()
          const instanceList = Array.isArray(instanceRes?.data) ? instanceRes.data : []
          instanceNameSet = new Set(instanceList.map(inst => inst?.name).filter(Boolean))
        } catch (e) {
          console.warn('获取实例列表失败，将显示所有卷:', e)
        }

        // 获取卷列表
        const res = await getMapList()
        const list = Array.isArray(res?.data) ? res.data : []
        volumeOptions.value = list
          .map(item => ({
            name: item?.lun?.name || '',
            devicePath: item?.lun?.clstDev || '',
            nodes: Array.isArray(item?.nodes) ? item.nodes.map(node => ({
              name: node?.name || '',
              addrs: Array.isArray(node?.addrs) ? node.addrs.map(addr => ({
                ip: addr?.ip || '',
                port: addr?.port || ''
              })) : []
            })) : [],
            defaultAddr: {
              ip: item?.addrs?.[0]?.ip || '',
              port: item?.addrs?.[0]?.port || ''
            }
          }))
          .filter(option => option.name && !instanceNameSet.has(option.name)) // 过滤掉实例
      } catch (error) {
        ElMessage.error('获取可用卷列表失败')
        console.error(error)
      } finally {
        isFetchingVolumes.value = false
      }
    }

    const getDpuNodeList = async () => {
      loading.value = true
      try {
        const res = await getDpuNodeListApi()
        const raw = res?.data?.nodes ?? res?.data ?? []
        dpuNodes.value = Array.isArray(raw)
          ? raw.map(n => {
              const storage_network = Array.isArray(n?.addrs?.map) ? (n.addrs.map[0] || '') : ''
              return {
                node_id: Number(n.node_id ?? n.id),
                name: n.name || '',
                management_ip: n.management_ip || '',
                storage_network: storage_network,
                dpu_host_IP: n.dpu_host_IP || '',
                dpu_os_IP: n.dpu_os_IP || '',
                mounted: false
              }
            }).filter(n => n.node_id)
          : []
        await refreshDpuStatuses()
      } catch (error) {
        console.error('获取DPU节点列表失败:', error)
        dpuNodes.value = []
      } finally {
        loading.value = false
      }
    }

    const refreshDpuStatuses = async () => {
      if (!dpuNodes.value.length) return
      await Promise.all(
        dpuNodes.value.map(async (node) => {
          if (!node.storage_network) {
            node.mounted = false
            node.dpu_host_IP = ''
            node.dpu_os_IP = ''
            // 同步清空数据库中的挂载信息
            try {
              await updateDpuHostMountApi({
                storage_network: node.storage_network || '',
                volume_name: ''
              })
              if (node.node_id) {
                await updateDpuOsMountApi({
                  node_id: node.node_id,
                  instance_name: ''
                })
              }
            } catch (e) {
              console.error('清空数据库挂载信息失败:', e)
            }
            return
          }
          try {
            const res = await getDpuStatus(node.storage_network)
            const body = res?.data ?? res
            const descriptive = body?.descriptive
            const ctrls = descriptive?.NvmeCtrls
            const hasCtrls = Array.isArray(ctrls) ? ctrls.length > 0 : !!ctrls
            const statusCode = body?.status
            const statusMounted = statusCode === 3 || hasCtrls
            node.mounted = !!statusMounted
            
            // 如果状态变为无挂载，同步清空数据库中的挂载信息
            if (!statusMounted) {
              node.dpu_host_IP = ''
              node.dpu_os_IP = ''
              try {
                await updateDpuHostMountApi({
                  storage_network: node.storage_network,
                  volume_name: ''
                })
                if (node.node_id) {
                  await updateDpuOsMountApi({
                    node_id: node.node_id,
                    instance_name: ''
                  })
                }
              } catch (e) {
                console.error('清空数据库挂载信息失败:', e)
              }
            }
          } catch (e) {
            console.error('获取DPU状态失败:', e)
            try {
              const is500 = e?.response?.status === 500
              const url = e?.response?.config?.url || ''
              const path = e?.response?.data?.path || ''
              const isListDpu = url.includes('/initiator/list_dpu') || path === '/initiator/list_dpu'
              if (is500 && isListDpu) {
                await ElMessageBox.alert(`对应服务器可能未开机: ${node.storage_network}`, '提醒', { type: 'warning' })
              }
            } catch (_) {}
            node.mounted = false
            node.dpu_host_IP = ''
            node.dpu_os_IP = ''
            // 同步清空数据库中的挂载信息
            try {
              await updateDpuHostMountApi({
                storage_network: node.storage_network || '',
                volume_name: ''
              })
              if (node.node_id) {
                await updateDpuOsMountApi({
                  node_id: node.node_id,
                  instance_name: ''
                })
              }
            } catch (e) {
              console.error('清空数据库挂载信息失败:', e)
            }
          }
        })
      )
    }

    // 刷新列表
    const refreshList = async () => {
      await getDpuNodeList()
    }

    // 显示挂载抽屉
    const openMountDrawer = async (node) => {
      if (!node) {
        // 如果没有传入节点，使用旧的逻辑（从顶部按钮打开）
        mountForm.value = {
          name: '',
          nodeId: '',
          devicePath: '',
          volumeNodeIp: '',
          volumeNodePort: 4421,
          dpuHostIp: ''
        }
        volumeNodeOptions.value = []
        mountError.value = ''
        showMountDrawer.value = true
        await fetchVolumeOptions()
        return
      }
      
      // 从操作列打开，自动填充节点信息
      mountForm.value = {
        name: '',
        nodeId: node.node_id || '',
        devicePath: '',
        volumeNodeIp: '',
        volumeNodePort: 4421,
        dpuHostIp: node.storage_network || '' // DPU节点的dpu os IP2(实例)
      }
      volumeNodeOptions.value = []
      mountError.value = ''
      showMountDrawer.value = true
      await fetchVolumeOptions()
    }

    // 挂载卷
    const handleMount = async () => {
      mountError.value = ''
      if (!mountForm.value.name) {
        mountError.value = '请选择要挂载的卷'
        return
      }
      if (!mountForm.value.nodeId) {
        mountError.value = '请选择DPU节点'
        return
      }
      if (!mountForm.value.dpuHostIp) {
        mountError.value = 'DPU节点dpu os IP2(实例)不能为空'
        return
      }
      if (!mountForm.value.volumeNodeIp) {
        mountError.value = '请选择IP地址'
        return
      }

      try {
        await bindLun({
          name: mountForm.value.name,
          devicePath: mountForm.value.devicePath,
          volumeNodeIp: mountForm.value.volumeNodeIp, // 卷的节点IP（用于addrs.ip）
          volumeNodePort: mountForm.value.volumeNodePort, // 卷的节点端口（用于addrs.port）
          host: mountForm.value.dpuHostIp // DPU节点的dpu os IP2(实例)（用于host参数）
        })
        // 记录挂载到 dpu_nodes 表的 dpu_host_IP 字段（存储卷名称）
        try {
          await updateDpuHostMountApi({
            storage_network: mountForm.value.dpuHostIp,
            volume_name: mountForm.value.name
          })
        } catch (e) {
          console.error('更新DPU挂载记录失败:', e)
        }
        showMountDrawer.value = false
        await refreshList()
        ElMessage.success('挂载成功')
      } catch (error) {
        mountError.value = error?.response?.data?.msg || '挂载失败'
        console.error(error)
      }
    }

    const handleVolumeChange = () => {
      const selected = volumeOptions.value.find(item => item.name === mountForm.value.name)
      if (selected) {
        mountForm.value.devicePath = selected.devicePath
        
        // 收集卷的所有节点IP选项
        const nodeIpList = []
        // 从nodes中收集所有IP
        if (Array.isArray(selected.nodes)) {
          selected.nodes.forEach(node => {
            if (Array.isArray(node.addrs)) {
              node.addrs.forEach(addr => {
                if (addr.ip) {
                  nodeIpList.push({
                    ip: addr.ip,
                    port: addr.port || 4421
                  })
                }
              })
            }
          })
        }
        // 如果没有从nodes获取到，使用defaultAddr
        if (nodeIpList.length === 0 && selected.defaultAddr?.ip) {
          nodeIpList.push({
            ip: selected.defaultAddr.ip,
            port: selected.defaultAddr.port || 4421
          })
        }
        
        volumeNodeOptions.value = nodeIpList
        
        // 如果有选项，默认选择第一个
        if (nodeIpList.length > 0) {
          mountForm.value.volumeNodeIp = nodeIpList[0].ip
          mountForm.value.volumeNodePort = nodeIpList[0].port
        } else {
          mountForm.value.volumeNodeIp = ''
          mountForm.value.volumeNodePort = 4421
        }
      } else {
        mountForm.value.devicePath = ''
        volumeNodeOptions.value = []
        mountForm.value.volumeNodeIp = ''
        mountForm.value.volumeNodePort = 4421
      }
    }

    const handleVolumeNodeIpChange = () => {
      const selected = volumeNodeOptions.value.find(opt => opt.ip === mountForm.value.volumeNodeIp)
      if (selected) {
        mountForm.value.volumeNodePort = selected.port
      }
    }

    // 解挂载
    const handleUnmount = async (node) => {
      if (!node?.storage_network) {
        ElMessage.error('该节点未配置dpu os IP2(实例)，无法解挂载')
        return
      }
      try {
        await ElMessageBox.confirm(
          '确定要解挂载该卷吗？此操作为强制操作，存在风险。',
          '提示',
          { type: 'warning' }
        )
        await unbindLun(node.storage_network)
        
        // 清空 dpu_host_IP（卷挂载信息）
        try {
          await updateDpuHostMountApi({
            storage_network: node.storage_network,
            volume_name: '' // 传入空字符串清空
          })
        } catch (e) {
          console.error('清空DPU挂载记录失败:', e)
        }
        
        // 清空 dpu_os_IP（实例挂载信息）- 如果节点有实例挂载，也一并清空
        if (node.node_id) {
          try {
            await updateDpuOsMountApi({
              node_id: node.node_id,
              instance_name: '' // 传入空字符串清空
            })
          } catch (e) {
            console.error('清空DPU实例挂载记录失败:', e)
            // 清空失败不阻塞解挂载流程
          }
        }
        
        ElMessage.success('解挂载成功')
        await refreshList()
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('解挂载失败')
          console.error('解挂载错误详情:', error)
        }
      }
    }
    onMounted(() => {
      getDpuNodeList()
    })

    return {
      loading,
      dpuNodes,
      showMountDrawer,
      mountForm,
      mountError,
      refreshList,
      openMountDrawer,
      handleMount,
      handleUnmount,
      volumeOptions,
      isFetchingVolumes,
      handleVolumeChange,
      handleVolumeNodeIpChange,
      volumeNodeOptions
    }
  }
}
</script>

<style scoped>
.dpu-manage {
  width: 100%;
  height: 100%;
  background: #f5f6fa;
  padding: 0;
}
.page-title-bar {
  background: #2c3e66;
  color: #fff;
  padding: 12px 24px;
  font-size: 18px;
  font-weight: bold;
  border-radius: 4px 4px 0 0;
}
.page-title {
  border-left: 4px solid #4e8cff;
  padding-left: 12px;
  font-size: 18px;
}
.action-group {
  display: flex;
  gap: 8px;
  background: #fff;
  padding: 16px 24px 0 24px;
  border-radius: 0 0 0 0;
  margin-bottom: 0;
}
.action-btn {
  background: #3a5ea7;
  color: #fff;
  border: none;
  border-radius: 4px 4px 0 0;
  padding: 6px 18px;
  font-size: 15px;
  cursor: pointer;
  margin-left: 2px;
  transition: background 0.2s;
}
.action-btn:hover {
  background: #2c3e66;
}
.dpu-table {
  width: 100%;
  background: #fff;
  border-radius: 0 0 8px 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
  border-collapse: collapse;
  margin-top: 0;
}
.dpu-table th, .dpu-table td {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  text-align: left;
  font-size: 15px;
}
.dpu-table th {
  background: #f5f6fa;
  color: #2c3e66;
  font-weight: 600;
}
.dpu-table tr:last-child td {
  border-bottom: none;
}
.table-btn {
  background: #fff;
  border: 1px solid #2c3e66;
  color: #2c3e66;
  border-radius: 4px;
  padding: 4px 12px;
  cursor: pointer;
  margin-right: 8px;
  transition: background 0.2s;
}
.table-btn:hover {
  background: #2c3e66;
  color: #fff;
}

/* 抽屉样式 */
.drawer-mask {
  position: fixed;
  top: 0; right: 0; bottom: 0; left: 0;
  background: rgba(0,0,0,0.05);
  z-index: 999;
  display: flex;
  justify-content: flex-end;
}
.drawer {
  width: 400px;
  height: 100%;
  background: #fff;
  box-shadow: -2px 0 8px rgba(0,0,0,0.08);
  display: flex;
  flex-direction: column;
  animation: drawer-in 0.2s;
}
@keyframes drawer-in {
  from { transform: translateX(100%); }
  to   { transform: translateX(0); }
}
.drawer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 24px 0 24px;
  font-size: 18px;
  font-weight: bold;
}
.drawer-close {
  font-size: 22px;
  cursor: pointer;
  color: #888;
}
.drawer-body {
  flex: 1;
  padding: 24px;
}
.form-item {
  margin-bottom: 18px;
  display: flex;
  flex-direction: column;
}
.form-item label {
  margin-bottom: 6px;
  color: #333;
  font-size: 15px;
}
.form-item input {
  padding: 8px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  font-size: 15px;
}
.drawer-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 0 24px 24px 24px;
}
.drawer-btn {
  padding: 8px 24px;
  border-radius: 4px;
  border: none;
  background: #e0e0e0;
  color: #2c3e66;
  font-size: 15px;
  cursor: pointer;
  transition: background 0.2s;
}
.drawer-btn.primary {
  background: #2c3e66;
  color: #fff;
}
.drawer-btn:hover {
  background: #3a5ea7;
  color: #fff;
}
.error-message {
  color: #e74c3c;
  margin-top: 10px;
  font-size: 15px;
}
.select-input {
  padding: 8px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  font-size: 15px;
}
.select-input:focus {
  outline: none;
  border-color: #2c3e66;
}
.field-hint {
  margin-top: 4px;
  font-size: 13px;
  color: #999;
}
</style>



