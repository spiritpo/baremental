<template>
  <div class="server-manage">
    <div class="page-title-bar">
      <span class="page-title">服务器BMC</span>
    </div>
    <div class="action-group">
      <button class="action-btn" @click="refreshList">刷新</button>
    </div>
    <table class="server-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>服务器名称</th>
          <th>主机IP</th>
          <th>dpu os IP2(实例)</th>
          <th>BMC IP</th>
          <th>节点状态</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="serverList.length === 0">
          <td colspan="7" style="text-align: center;">暂无数据</td>
        </tr>
        <tr v-for="row in serverList" :key="row.node_id || row.id || row.name">
          <td>{{ row.node_id }}</td>
          <td>{{ row.name }}</td>
          <td>{{ row.management_ip }}</td>
          <td>{{ row.mapping_ip }}</td>
          <td>{{ row.bmc_ip || '-' }}</td>
          <td>{{ row.nodeStatus || '未知' }}</td>
          <td>
            <button class="table-btn" @click="openOperation(row)">操作</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 操作弹窗（IPMI开关机控制） -->
    <div v-if="showOperateDialog" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>服务器操作</span>
          <span class="drawer-close" @click="showOperateDialog = false">×</span>
        </div>
        <div class="drawer-body">
          <div class="info-item" style="margin-bottom:16px;">
            <label>服务器：</label>
            <span>{{ currentOperate?.name }}</span>
          </div>
          <div class="info-item" style="margin-bottom:16px;">
            <label>当前状态：</label>
            <span>{{ operateStatus || '未知' }}</span>
          </div>
          <div style="display:flex; gap:8px; flex-wrap:wrap;">
            <button class="table-btn" :disabled="operateLoading" @click="doPowerOn">开机</button>
            <button class="table-btn" :disabled="operateLoading" @click="doSoftReboot">软重启</button>
            <button class="table-btn" :disabled="operateLoading" @click="doHardReboot">循环开机</button>
            <button class="table-btn" :disabled="operateLoading" @click="doPowerOff">关机</button>
            <button class="table-btn" :disabled="operateLoading" @click="doForcePowerOff">强制关机</button>
          </div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="showOperateDialog = false">关闭</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { getDpuNodeListApi } from '@/api/nodeApi.js'
import { GetServerStatus, PowerOn, SoftReboot, HardReboot, PowerOff, ForcePowerOff } from '@/api/ipmiApi.js'
import { ElMessage } from 'element-plus'

export default {
  name: 'ServerManagement',
  setup() {
    const serverList = ref([])
    const showOperateDialog = ref(false)
    const currentOperate = ref(null)
    const operateStatus = ref('')
    const operateLoading = ref(false)
    const toStr = (v) => Array.isArray(v) ? v.join(',') : String(v ?? '')
    const toId = (row) => Number(row.node_id ?? row.id ?? row.name)

    const parseIpmiPowerStatus = (raw) => {
      const text = (raw ?? '').toString().trim()
      if (!text) return '未知'
      const lower = text.toLowerCase()
      if (lower.includes('on')) return '开机'
      if (lower.includes('off')) return '关机'
      return text
    }

    const getList = async () => {
      try {
        const res = await getDpuNodeListApi()
        const raw = res?.data?.nodes ?? res?.data ?? []
        const normalized = Array.isArray(raw) ? raw.map(s => {
          const idRaw = s.id ?? s._id ?? s.node_id ?? s.name
          const idNum = Number(idRaw)
          const nodeIdRaw = s.node_id ?? s.id ?? s._id
          const nodeIdNum = Number(nodeIdRaw)
          return {
            id: Number.isNaN(idNum) ? (idRaw ?? s.name) : idNum,
            node_id: Number.isNaN(nodeIdNum) ? undefined : nodeIdNum,
            name: s.name ?? '',
            management_ip: toStr(s.management_ip ?? s.addrs?.manage),
            mapping_ip: toStr(s.mapping_ip ?? s.addrs?.map),
            bmc_ip: s.bmc_ip ?? s.ipmi_host ?? '',
            nodeStatus: '未知',
            created_at: s.created_at ?? s.create_time ?? '',
            updated_at: s.updated_at ?? s.update_time ?? '',
          }
        }) : []
        serverList.value = normalized

        // 为每个节点查询当前电源状态
        await Promise.all(
          serverList.value.map(async (row) => {
            const nodeId = Number(row.node_id ?? row.id)
            if (Number.isNaN(nodeId)) {
              row.nodeStatus = '未知'
              return
            }
            try {
              const res = await GetServerStatus(nodeId)
              row.nodeStatus = parseIpmiPowerStatus(res?.data)
            } catch (e) {
              console.error('获取节点状态失败:', e)
              row.nodeStatus = '未知'
            }
          })
        )
      } catch (e) {
        console.error(e)
        serverList.value = []
      }
    }

    const refreshList = () => getList()

    const openOperation = async (row) => {
      currentOperate.value = row
      operateStatus.value = ''
      showOperateDialog.value = true
      try {
        const nodeId = Number(row.node_id ?? row.id)
        if (Number.isNaN(nodeId)) {
          operateStatus.value = '未知'
          return
        }
        const res = await GetServerStatus(nodeId)
        operateStatus.value = parseIpmiPowerStatus(res?.data)
      } catch (e) {
        console.error('获取服务器状态失败:', e)
        operateStatus.value = '未知'
      }
    }

    const doPowerOn = async () => {
      operateLoading.value = true
      try {
        await PowerOn(toId(currentOperate.value))
        ElMessage.success('开机成功')
        await openOperation(currentOperate.value)
      } catch (e) {
        ElMessage.error('开机失败')
      } finally { operateLoading.value = false }
    }
    const doSoftReboot = async () => {
      operateLoading.value = true
      try {
        await SoftReboot(toId(currentOperate.value))
        ElMessage.success('软重启成功')
        await openOperation(currentOperate.value)
      } catch (e) {
        ElMessage.error('软重启失败')
      } finally { operateLoading.value = false }
    }
    const doHardReboot = async () => {
      operateLoading.value = true
      try {
        await HardReboot(toId(currentOperate.value))
        ElMessage.success('循环开机成功')
        await openOperation(currentOperate.value)
      } catch (e) {
        ElMessage.error('循环开机失败')
      } finally { operateLoading.value = false }
    }
    const doPowerOff = async () => {
      operateLoading.value = true
      try {
        await PowerOff(toId(currentOperate.value))
        ElMessage.success('关机成功')
        await openOperation(currentOperate.value)
      } catch (e) {
        ElMessage.error('关机失败')
      } finally { operateLoading.value = false }
    }
    const doForcePowerOff = async () => {
      operateLoading.value = true
      try {
        await ForcePowerOff(toId(currentOperate.value))
        ElMessage.success('强制关机成功')
        await openOperation(currentOperate.value)
      } catch (e) {
        ElMessage.error('强制关机失败')
      } finally { operateLoading.value = false }
    }

    onMounted(() => {
      getList()
    })

    return {
      serverList,
      showOperateDialog,
      currentOperate,
      operateStatus,
      operateLoading,
      refreshList,
      openOperation,
      doPowerOn,
      doSoftReboot,
      doHardReboot,
      doPowerOff,
      doForcePowerOff,
    }
  }
}
</script>

<style scoped>
.server-manage {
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
  align-items: center;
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
.server-table {
  width: 100%;
  background: #fff;
  border-radius: 0 0 8px 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
  border-collapse: collapse;
  margin-top: 0;
}
.server-table th, .server-table td {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  text-align: left;
  font-size: 15px;
}
.server-table th {
  background: #f5f6fa;
  color: #2c3e66;
  font-weight: 600;
}
.server-table tr:last-child td { border-bottom: none; }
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
.table-btn:hover { background: #2c3e66; color: #fff; }

/* 对齐 Volume 页面交互色与圆角 */
.server-table th {
  background: #f5f6fa;
  color: #2c3e66;
  font-weight: 600;
}
.server-table tr:last-child td { border-bottom: none; }

/* 抽屉/弹窗样式 */
.drawer-mask {
  position: fixed;
  top: 0; right: 0; bottom: 0; left: 0;
  background: rgba(0,0,0,0.05);
  z-index: 999;
  display: flex;
  justify-content: flex-end;
}
.drawer {
  width: 480px;
  height: 100%;
  background: #fff;
  box-shadow: -2px 0 8px rgba(0,0,0,0.08);
  display: flex;
  flex-direction: column;
  animation: drawer-in 0.2s;
}
@keyframes drawer-in { from { transform: translateX(100%);} to { transform: translateX(0);} }
.drawer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 24px 0 24px;
  font-size: 18px;
  font-weight: bold;
}
.drawer-close { font-size: 22px; cursor: pointer; color: #888; }
.drawer-body { flex: 1; padding: 24px; }
.form-item { margin-bottom: 18px; display: flex; flex-direction: column; }
.form-item label { margin-bottom: 6px; color: #333; font-size: 15px; }
.form-item input { padding: 8px 12px; border: 1px solid #e0e0e0; border-radius: 4px; font-size: 15px; }
.info-item { margin-bottom: 16px; }
.info-item label { color: #666; margin-right: 8px; font-weight: 500; }
.info-item span { color: #333; }
.drawer-footer { display: flex; justify-content: flex-end; gap: 12px; padding: 0 24px 24px 24px; }
.drawer-btn { padding: 8px 24px; border-radius: 4px; border: none; background: #e0e0e0; color: #2c3e66; font-size: 15px; cursor: pointer; transition: background 0.2s; }
.drawer-btn.primary { background: #2c3e66; color: #fff; }
.drawer-btn:hover { background: #3a5ea7; color: #fff; }
.error-message { color: #e74c3c; margin-top: 10px; font-size: 15px; }
.table-btn:disabled { opacity: 0.5; cursor: not-allowed; }
</style>

