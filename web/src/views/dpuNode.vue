<template>
  <div class="node-manage">
    <div class="page-title-bar">
      <span class="page-title">dpu裸金属节点</span>
    </div>
    <div class="action-group">
      <button class="action-btn" @click="openCreateDrawer">创建节点</button>
      <button class="action-btn" @click="handleBatchDelete">批量删除</button>
      <button class="action-btn" @click="refreshList">刷新</button>
    </div>
    <table class="node-table">
      <thead>
        <tr>
          <th><input type="checkbox" :checked="isAllChecked" :indeterminate="isIndeterminate" @change="toggleAll" /></th>
          <th>名称</th>
          <th>主机IP</th>
          <th>dpu os IP2(实例)</th>
          <th>BMC IP</th>
          <th>型号</th>
          <th>SN号</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="nodeList.length === 0">
          <td colspan="8" style="text-align: center;">暂无数据</td>
        </tr>
        <tr v-for="node in nodeList" :key="node.id || node.name">
          <td>
            <input type="checkbox" :checked="selectedRows.includes(node)" @change="toggleOne(node)" />
          </td>
          <td>{{ node.name }}</td>
          <td>{{ formatValue(node.management_ip) }}</td>
          <td>{{ formatValue(node.storage_network) }}</td>
          <td>{{ formatValue(node.bmc_ip) }}</td>
          <td>{{ formatValue(node.model) }}</td>
          <td>{{ formatValue(node.sn_number) }}</td>
          <td>
            <button class="table-btn" @click="handleInfo(node)">详情</button>
            <button class="table-btn" @click="handleEdit(node)">编辑</button>
            <button class="table-btn" @click="handleDelete(node)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 创建节点抽屉 -->
    <div v-if="showCreateDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>创建节点</span>
          <span class="drawer-close" @click="showCreateDrawer = false">×</span>
        </div>
        <div class="drawer-body">
          <div class="form-item">
            <label>名称</label>
            <input v-model="createForm.name" placeholder="请输入节点名称" />
          </div>
          <div class="form-item">
            <label>主机IP</label>
            <input v-model="createForm.manageIp" placeholder="请输入主机IP，多个用逗号分隔" />
          </div>
          <div class="form-item">
            <label>dpu os IP2(实例)</label>
            <input v-model="createForm.storageIp" placeholder="请输入dpu os IP2(实例)，多个用逗号分隔" />
          </div>
          <div class="form-item">
            <label>BMC IP</label>
            <input v-model="createForm.bmcIp" placeholder="请输入BMC IP，多个用逗号分隔" />
          </div>
          <div class="form-item">
            <label>用户名</label>
            <input v-model="createForm.ipmiName" placeholder="请输入IPMI用户名" />
          </div>
          <div class="form-item">
            <label>密码</label>
            <div class="password-field">
              <input
                :type="createPasswordVisible ? 'text' : 'password'"
                v-model="createForm.ipmiPassword"
                placeholder="请输入IPMI密码"
                class="password-input"
              />
              <button
                type="button"
                class="password-toggle"
                @click="createPasswordVisible = !createPasswordVisible"
              >
                <img :src="createPasswordVisible ? eyeOpenIcon : eyeCloseIcon" alt="toggle password" class="eye-icon" />
              </button>
            </div>
          </div>
          <div class="form-item">
            <label>型号 <span style="color: #999;">(选填)</span></label>
            <input v-model="createForm.model" placeholder="请输入DPU型号" />
          </div>
          <div class="form-item">
            <label>SN号 <span style="color: #999;">(选填)</span></label>
            <input v-model="createForm.snNumber" placeholder="请输入DPU序列号" />
          </div>
          <div v-if="createError" class="error-message">{{ createError }}</div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="showCreateDrawer = false">取消</button>
          <button class="drawer-btn primary" @click="handleCreate">确定</button>
        </div>
      </div>
    </div>

    <!-- 详情抽屉 -->
    <div v-if="showInfoDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>节点详情</span>
          <span class="drawer-close" @click="showInfoDrawer = false">×</span>
        </div>
        <div class="drawer-body">
          <div class="info-item">
            <label>名称：</label>
            <span>{{ currentInfo.name }}</span>
          </div>
          <div class="info-item">
            <label>主机IP：</label>
            <span>{{ formatValue(currentInfo.management_ip) }}</span>
          </div>
          <div class="info-item">
            <label>dpu os IP2(实例)：</label>
            <span>{{ formatValue(currentInfo.storage_network) }}</span>
          </div>
          <div class="info-item">
            <label>BMC IP：</label>
            <span>{{ formatValue(currentInfo.bmc_ip) }}</span>
          </div>
          <div class="info-item">
            <label>用户名：</label>
            <span>{{ formatValue(currentInfo.ipmi_username) }}</span>
          </div>
          <div class="info-item">
            <label>密码：</label>
            <div class="password-field inline">
              <span class="password-text">
                {{ infoPasswordVisible ? formatValue(currentInfo.ipmi_password) : '••••••••' }}
              </span>
              <button
                type="button"
                class="password-toggle"
                @click="infoPasswordVisible = !infoPasswordVisible"
              >
                <img :src="infoPasswordVisible ? eyeOpenIcon : eyeCloseIcon" alt="toggle password" class="eye-icon" />
              </button>
            </div>
          </div>
          <div class="info-item">
            <label>型号：</label>
            <span>{{ formatValue(currentInfo.model) }}</span>
          </div>
          <div class="info-item">
            <label>SN号：</label>
            <span>{{ formatValue(currentInfo.sn_number) }}</span>
          </div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="showInfoDrawer = false">关闭</button>
        </div>
      </div>
    </div>

    <!-- 编辑节点抽屉 -->
    <div v-if="showEditDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>编辑节点</span>
          <span class="drawer-close" @click="showEditDrawer = false">×</span>
        </div>
        <div class="drawer-body">
          <div class="form-item">
            <label>名称</label>
            <input v-model="editForm.name" placeholder="请输入节点名称" />
          </div>
          <div class="form-item">
            <label>主机IP</label>
            <input v-model="editForm.manageIp" placeholder="请输入主机IP，多个用逗号分隔" />
          </div>
          <div class="form-item">
            <label>dpu os IP2(实例)</label>
            <input v-model="editForm.storageIp" placeholder="请输入dpu os IP2(实例)，多个用逗号分隔" />
          </div>
          <div class="form-item">
            <label>BMC IP</label>
            <input v-model="editForm.bmcIp" placeholder="请输入BMC IP，多个用逗号分隔" />
          </div>
          <div class="form-item">
            <label>用户名</label>
            <input v-model="editForm.ipmiName" placeholder="请输入IPMI用户名" />
          </div>
          <div class="form-item">
            <label>密码</label>
            <div class="password-field">
              <input
                :type="editPasswordVisible ? 'text' : 'password'"
                v-model="editForm.ipmiPassword"
                placeholder="请输入IPMI密码"
                class="password-input"
              />
              <button
                type="button"
                class="password-toggle"
                @click="editPasswordVisible = !editPasswordVisible"
              >
                <img :src="editPasswordVisible ? eyeOpenIcon : eyeCloseIcon" alt="toggle password" class="eye-icon" />
              </button>
            </div>
          </div>
          <div class="form-item">
            <label>型号 <span style="color: #999;">(选填)</span></label>
            <input v-model="editForm.model" placeholder="请输入DPU型号" />
          </div>
          <div class="form-item">
            <label>SN号 <span style="color: #999;">(选填)</span></label>
            <input v-model="editForm.snNumber" placeholder="请输入DPU序列号" />
          </div>
          <div v-if="editError" class="error-message">{{ editError }}</div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="showEditDrawer = false">取消</button>
          <button class="drawer-btn primary" @click="handleSaveEdit">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getDpuNodeListApi, postDpuNodeAddApi, putDpuNodeEditApi, deleteDpuNodeDelApi } from '@/api/nodeApi.js'
import { validateIPAddress } from '@/utils/validators'
import eyeOpenIcon from '@/assets/icons/eye-open.svg'
import eyeCloseIcon from '@/assets/icons/eye-close.svg'

export default {
  name: 'DpuManage',
  setup() {
    const nodeList = ref([])
    const selectedRows = ref([])
    const showCreateDrawer = ref(false)
    const showInfoDrawer = ref(false)
    const showEditDrawer = ref(false)
    const currentInfo = ref({})
    const createError = ref('')
    const editError = ref('')
    const originalNodeList = ref([])
    const createForm = ref({
      name: '',
      manageIp: '',
      storageIp: '',
      bmcIp: '',
      ipmiName: '',
      ipmiPassword: '',
      model: '',
      snNumber: ''
    })
    const editForm = ref({
      name: '',
      manageIp: '',
      storageIp: '',
      bmcIp: '',
      ipmiName: '',
      ipmiPassword: '',
      model: '',
      snNumber: ''
    })

    const createPasswordVisible = ref(false)
    const infoPasswordVisible = ref(false)
    const editPasswordVisible = ref(false)

    const isAllChecked = computed(() => {
      return nodeList.value.length > 0 && selectedRows.value.length === nodeList.value.length
    })
    const isIndeterminate = computed(() => {
      return selectedRows.value.length > 0 && selectedRows.value.length < nodeList.value.length
    })

    // 获取节点列表
    const getNodeList = async () => {
      try {
        const res = await getDpuNodeListApi()
        console.log('res', res)
        const raw = res?.data?.nodes ?? []
        const normalized = Array.isArray(raw) ? raw.map(n => {
          const toStr = (v) => {
            if (!v) return ''
            if (Array.isArray(v)) {
              return v.map(item => (typeof item === 'object' && item !== null) ? (item.ip || item.addr || JSON.stringify(item)) : String(item)).join(',')
            }
            return String(v)
          }
          const idNum = Number(n.node_id)
          return {
            id: Number.isNaN(idNum) ? undefined : idNum,
            name: n.name || '',
            management_ip: toStr(n.addrs?.manage) || toStr(n.management_ip),
            storage_network: toStr(n.addrs?.map) || toStr(n.storage_network),
            bmc_ip: n.ipmi_host || toStr(n.bmc_ip),
            ipmi_username: n.ipmi_username || '',
            ipmi_password: n.ipmi_password || '',
            model: n.model || '',
            sn_number: n.sn_number || n.snNumber || ''
          }
        }) : []
        nodeList.value = normalized
        originalNodeList.value = normalized
        selectedRows.value = []
      } catch (err) {
        console.error('完整错误信息:', err)
        nodeList.value = []
      }
    }

    // 刷新列表
    const refreshList = () => {
      getNodeList()
    }

    // 显示创建抽屉
    const openCreateDrawer = () => {
      createForm.value = {
        name: '',
        manageIp: '',
        storageIp: '',
        bmcIp: '',
        ipmiName: '',
        ipmiPassword: '',
        model: '',
        snNumber: ''
      }
      createError.value = ''
      showCreateDrawer.value = true
    }

    // 创建节点
    const handleCreate = async () => {
      createError.value = ''
      if (!createForm.value.name || !createForm.value.manageIp || !createForm.value.storageIp || !createForm.value.bmcIp) {
        createError.value = '请填写完整信息'
        return
      }
      
      // 验证主机IP格式
      const manageIpResult = validateIPAddress(createForm.value.manageIp)
      if (!manageIpResult.valid) {
        createError.value = `主机IP：${manageIpResult.message}`
        return
      }

      // 验证dpu os IP2(实例)格式
      const storageIpResult = validateIPAddress(createForm.value.storageIp)
      if (!storageIpResult.valid) {
        createError.value = `dpu os IP2(实例)：${storageIpResult.message}`
        return
      }

      // 验证BMC IP格式
      const bmcIpResult = validateIPAddress(createForm.value.bmcIp)
      if (!bmcIpResult.valid) {
        createError.value = `BMC IP：${bmcIpResult.message}`
        return
      }
      
      try {
        await postDpuNodeAddApi({
          name: createForm.value.name,
          management_ip: String(createForm.value.manageIp ?? ''),
          storage_network: String(createForm.value.storageIp ?? ''),
          bmc_ip: String(createForm.value.bmcIp ?? ''),
          ipmi_username: String(createForm.value.ipmiName ?? ''),
          ipmi_password: String(createForm.value.ipmiPassword ?? ''),
          model: String(createForm.value.model ?? ''),
          snNumber: String(createForm.value.snNumber ?? '')
        })
        ElMessage.success('创建成功')
        showCreateDrawer.value = false
        createForm.value = { name: '', manageIp: '', storageIp: '', bmcIp: '', ipmiName: '', ipmiPassword: '', model: '', snNumber: '' }
        await getNodeList()
      } catch (e) {
        createError.value = e?.message || '创建失败'
      }
    }

    // 查看详情
    const handleInfo = (row) => {
      currentInfo.value = row
      showInfoDrawer.value = true
    }

    // 编辑详情
    const handleEdit = (row) => {
      currentInfo.value = row
      editForm.value = {
        name: row.name,
        manageIp: formatValue(row.management_ip),
        storageIp: formatValue(row.storage_network),
        bmcIp: formatValue(row.bmc_ip),
        ipmiName: formatValue(row.ipmi_username),
        ipmiPassword: formatValue(row.ipmi_password),
        model: formatValue(row.model),
        snNumber: formatValue(row.sn_number || row.snNumber)
      }
      showEditDrawer.value = true
    }

    // 保存编辑
    const handleSaveEdit = async () => {
      editError.value = ''
      if (!editForm.value.name || !editForm.value.manageIp || !editForm.value.storageIp || !editForm.value.bmcIp) {
        editError.value = '请填写完整信息'
        return
      }
      
      // 验证主机IP格式
      const manageIpResult = validateIPAddress(editForm.value.manageIp)
      if (!manageIpResult.valid) {
        editError.value = `主机IP：${manageIpResult.message}`
        return
      }
      
      // 验证BMC IP格式
      const storageIpResult = validateIPAddress(editForm.value.storageIp)
      if (!storageIpResult.valid) {
        editError.value = `dpu os IP2(实例)：${storageIpResult.message}`
        return
      }

      const bmcIpResult = validateIPAddress(editForm.value.bmcIp)
      if (!bmcIpResult.valid) {
        editError.value = `BMC IP：${bmcIpResult.message}`
        return
      }
      
      try {
        const nodeId = Number(currentInfo.value.id)
        await putDpuNodeEditApi({
          node_id: Number.isNaN(nodeId) ? undefined : nodeId,
          name: editForm.value.name,
          management_ip: String(editForm.value.manageIp ?? ''),
          storage_network: String(editForm.value.storageIp ?? ''),
          bmc_ip: String(editForm.value.bmcIp ?? ''),
          ipmi_username: String(editForm.value.ipmiName ?? ''),
          ipmi_password: String(editForm.value.ipmiPassword ?? ''),
          model: String(editForm.value.model ?? ''),
          snNumber: String(editForm.value.snNumber ?? '')
        })
        ElMessage.success('保存成功')
        showEditDrawer.value = false
        await getNodeList()
      } catch (e) {
        editError.value = e?.message || '保存失败'
      }
    }

    // 删除节点
    const handleDelete = async (row) => {
      if (!window.confirm('确定要删除该节点吗？')) {
        return
      }
      try {
        const nodeId = Number(row.id)
        if (Number.isNaN(nodeId)) {
          alert('无效的节点ID')
          return
        }
        await deleteDpuNodeDelApi(nodeId)
        await getNodeList()
      } catch (e) {
        alert(e?.message || '删除失败')
      }
    }

    // 批量删除
    const handleBatchDelete = async () => {
      if (selectedRows.value.length === 0) {
        alert('请选择要删除的节点')
        return
      }
      if (!window.confirm(`确定要删除选中的 ${selectedRows.value.length} 个节点吗？`)) {
        return
      }
      try {
        const ids = selectedRows.value
          .map(row => Number(row.id))
          .filter(id => !Number.isNaN(id))
        if (ids.length === 0) {
          alert('未找到有效的节点ID')
          return
        }
        await Promise.all(ids.map(id => deleteDpuNodeDelApi(id)))
        selectedRows.value = []
        await getNodeList()
      } catch (e) {
        alert(e?.message || '批量删除失败')
      }
    }

    // 全选/取消全选
    const toggleAll = (e) => {
      if (e.target.checked) {
        selectedRows.value = [...nodeList.value]
      } else {
        selectedRows.value = []
      }
    }

    // 选择单个
    const toggleOne = (row) => {
      const index = selectedRows.value.indexOf(row)
      if (index === -1) {
        selectedRows.value.push(row)
      } else {
        selectedRows.value.splice(index, 1)
      }
    }

    const formatValue = (arr) => {
      if (arr === undefined || arr === null) return ''
      if (Array.isArray(arr)) return arr.join(',')
      return String(arr)
    }

    onMounted(() => {
      getNodeList()
    })

    return {
      nodeList,
      selectedRows,
      showCreateDrawer,
      showInfoDrawer,
      showEditDrawer,
      currentInfo,
      createForm,
      createError,
      editError,
      editForm,
      isAllChecked,
      isIndeterminate,
      refreshList,
      openCreateDrawer,
      handleCreate,
      handleInfo,
      handleEdit,
      handleSaveEdit,
      handleDelete,
      handleBatchDelete,
      toggleAll,
      toggleOne,
      formatValue,
      createPasswordVisible,
      infoPasswordVisible,
      editPasswordVisible,
      eyeOpenIcon,
      eyeCloseIcon
    }
  }
}
</script>

<style scoped>
.node-manage {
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
.search-box {
  display: flex;
  gap: 8px;
  margin-right: auto;
}
.search-input {
  padding: 6px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  font-size: 15px;
  width: 200px;
}
.search-input:focus {
  outline: none;
  border-color: #2c3e66;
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
.node-table {
  width: 100%;
  background: #fff;
  border-radius: 0 0 8px 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
  border-collapse: collapse;
  margin-top: 0;
}
.node-table th, .node-table td {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  text-align: left;
  font-size: 15px;
}
.node-table th {
  background: #f5f6fa;
  color: #2c3e66;
  font-weight: 600;
}
.node-table tr:last-child td {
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
  overflow: hidden;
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
  flex-shrink: 0;
}
.drawer-close {
  font-size: 22px;
  cursor: pointer;
  color: #888;
}
.drawer-body {
  flex: 1;
  padding: 24px;
  position: relative;
  overflow-y: auto;
  min-height: 0;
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
  padding: 16px 24px;
  border-top: 1px solid #e8e8e8;
  flex-shrink: 0;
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
.info-item {
  margin-bottom: 16px;
}
.info-item label {
  color: #666;
  margin-right: 8px;
}
.info-item span {
  color: #333;
}
.password-field {
  position: relative;
  display: inline-flex;
  align-items: center;
  width: 100%;
}

.password-field.inline {
  width: auto;
  position: relative;
  display: inline-flex;
  align-items: center;
}

.password-field input.password-input {
  width: 100%;
  padding-right: 40px;
  box-sizing: border-box;
}

.password-text {
  padding-right: 32px;
  display: inline-block;
}

.password-toggle {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  border: none;
  background: transparent;
  cursor: pointer;
  padding: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  color: #666;
  flex-shrink: 0;
}

.password-toggle:hover {
  color: #2c3e66;
}

.eye-icon {
  width: 18px;
  height: 18px;
  display: block;
  flex-shrink: 0;
  object-fit: contain;
}
</style>

