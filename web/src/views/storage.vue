<template>
  <div class="node-manage">
    <div class="page-title-bar">
      <span class="page-title">存储管理</span>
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
          <th>管理网IP</th>
          <th>存储网IP</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="nodeList.length === 0">
          <td colspan="5" style="text-align: center;">暂无数据</td>
        </tr>
        <tr v-for="node in nodeList" :key="node.id || node.name">
          <td>
            <input type="checkbox" :checked="selectedRows.includes(node)" @change="toggleOne(node)" />
          </td>
          <td>{{ node.name }}</td>
          <td>{{ formatValue(node.management_ip) }}</td>
          <td>{{ formatValue(node.mapping_ip) }}</td>
          <td>
            <button class="table-btn" :disabled="pingingId === (node.id ?? node.name)" @click="handlePing(node)">
              {{ pingingId === (node.id ?? node.name) ? 'Ping中...' : 'Ping' }}
            </button>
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
            <label>管理网IP</label>
            <input v-model="createForm.manageIp" placeholder="请输入管理网IP，多个用逗号分隔" />
          </div>
          <div class="form-item">
            <label>存储网IP</label>
            <input v-model="createForm.mapIp" placeholder="请输入存储网IP，多个用逗号分隔" />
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
            <label>管理网IP：</label>
            <span>{{ formatValue(currentInfo.management_ip) }}</span>
          </div>
          <div class="info-item">
            <label>存储网IP：</label>
            <span>{{ formatValue(currentInfo.mapping_ip) }}</span>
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
            <label>管理网IP</label>
            <input v-model="editForm.manageIp" placeholder="请输入管理网IP，多个用逗号分隔" />
          </div>
          <div class="form-item">
            <label>存储网IP</label>
            <input v-model="editForm.mapIp" placeholder="请输入存储网IP，多个用逗号分隔" />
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
import { getStorageNodeListApi, 
         postStorageNodeAddApi, 
         putStorageNodeEditApi,
         deleteStorageNodeDelApi, 
         getStorageNodePingApi 
       } from '@/api/nodeApi.js'
import { validateIPAddress } from '@/utils/validators'

export default {
  name: 'StorageManage',
  setup() {
    const nodeList = ref([])
    const selectedRows = ref([])
    const pingingId = ref(null)
    const showCreateDrawer = ref(false)
    const showInfoDrawer = ref(false)
    const showEditDrawer = ref(false) // Added for edit drawer
    const currentInfo = ref({})
    const createError = ref('')
    const editError = ref('') // Added for edit drawer
    const originalNodeList = ref([])
    const createForm = ref({
      name: '',
      manageIp: '',
      mapIp: ''
    })
    const editForm = ref({ // Added for edit drawer
      name: '',
      manageIp: '',
      mapIp: ''
    })

    const isAllChecked = computed(() => {
      return nodeList.value.length > 0 && selectedRows.value.length === nodeList.value.length
    })
    const isIndeterminate = computed(() => {
      return selectedRows.value.length > 0 && selectedRows.value.length < nodeList.value.length
    })

    // 获取节点列表
    const getNodeList = async () => {
      try {
        const res = await getStorageNodeListApi()
        console.log('res', res)
        // 检查业务状态码
        if (res.code !== 200) {
          ElMessage.error(res.msg || '获取节点列表失败')
          nodeList.value = []
          return
        }
        const raw = res?.data?.nodes ?? res?.data ?? []
        const normalized = Array.isArray(raw) ? raw.map(n => {
          const idRaw = n.id ?? n._id ?? n.node_id ?? n.name
          const idNum = Number(idRaw)
          
          // 处理管理网IP：优先使用 management_ip，否则从 addrs.manage 获取
          let managementIp = ''
          if (n.management_ip) {
            managementIp = Array.isArray(n.management_ip) 
              ? n.management_ip.join(',') 
              : String(n.management_ip)
          } else if (n.addrs?.manage) {
            managementIp = Array.isArray(n.addrs.manage) 
              ? n.addrs.manage.join(',') 
              : String(n.addrs.manage)
          }
          
          // 处理存储网IP：优先使用 mapping_ip，否则从 addrs.map 获取
          let mappingIp = ''
          if (n.mapping_ip) {
            mappingIp = Array.isArray(n.mapping_ip) 
              ? n.mapping_ip.join(',') 
              : String(n.mapping_ip)
          } else if (n.addrs?.map) {
            mappingIp = Array.isArray(n.addrs.map) 
              ? n.addrs.map.join(',') 
              : String(n.addrs.map)
          }
          
          return {
            id: idNum,
            name: n.name ?? '',
            management_ip: managementIp,
            mapping_ip: mappingIp,
          }
        }) : []
        nodeList.value = normalized
        originalNodeList.value = normalized
        selectedRows.value = []
      } catch (err) {
        console.error('完整错误信息:', err)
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
        mapIp: ''
      }
      createError.value = ''
      showCreateDrawer.value = true
    }

    // 创建节点
    const handleCreate = async () => {
      createError.value = ''
      if (!createForm.value.name || !createForm.value.manageIp || !createForm.value.mapIp) {
        createError.value = '请填写完整信息'
        return
      }
      
      // 验证管理网IP格式
      const manageIpResult = validateIPAddress(createForm.value.manageIp)
      if (!manageIpResult.valid) {
        createError.value = `管理网IP：${manageIpResult.message}`
        return
      }
      
      // 验证存储网IP格式
      const mapIpResult = validateIPAddress(createForm.value.mapIp)
      if (!mapIpResult.valid) {
        createError.value = `存储网IP：${mapIpResult.message}`
        return
      }
      
      try {
        await postStorageNodeAddApi({
          name: createForm.value.name,
          management_ip: String(createForm.value.manageIp ?? ''),
          mapping_ip: String(createForm.value.mapIp ?? ''),
        })
        ElMessage.success('创建成功')
        showCreateDrawer.value = false
        createForm.value = { name: '', manageIp: '', mapIp: '' }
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
        mapIp: formatValue(row.mapping_ip)
      }
      showEditDrawer.value = true
    }

    // 保存编辑
    const handleSaveEdit = async () => {
      editError.value = ''
      if (!editForm.value.name || !editForm.value.manageIp || !editForm.value.mapIp) {
        editError.value = '请填写完整信息'
        return
      }
      
      // 验证管理网IP格式
      const manageIpResult = validateIPAddress(editForm.value.manageIp)
      if (!manageIpResult.valid) {
        editError.value = `管理网IP：${manageIpResult.message}`
        return
      }
      
      // 验证存储网IP格式
      const mapIpResult = validateIPAddress(editForm.value.mapIp)
      if (!mapIpResult.valid) {
        editError.value = `存储网IP：${mapIpResult.message}`
        return
      }
      
      try {
        const nodeId = Number(currentInfo.value.id ?? currentInfo.value.name)
        await putStorageNodeEditApi({
          node_id: Number.isNaN(nodeId) ? undefined : nodeId,
          name: editForm.value.name,
          management_ip: String(editForm.value.manageIp ?? ''),
          mapping_ip: String(editForm.value.mapIp ?? ''),
        })
        ElMessage.success('保存成功')
        showEditDrawer.value = false
        await getNodeList()
      } catch (e) {
        editError.value = e?.message || '保存失败'
      }
    }

    // ping 节点
    const handlePing = async (row) => {
      if (pingingId.value) return
      const nodeId = Number(row.id ?? row.name)
      if (Number.isNaN(nodeId)) {
        ElMessage.error('无效的节点ID')
        return
      }
      pingingId.value = row.id ?? row.name ?? nodeId
      try {
        const res = await getStorageNodePingApi(nodeId)
        // 检查业务状态码
        if (res.code === 200) {
          const status = res?.data?.status ?? '成功'
          ElMessage.success(`Ping成功：${status}`)
        } else {
          // 业务逻辑失败，显示后端返回的错误消息
          ElMessage.error(res.msg || 'Ping失败')
        }
      } catch (e) {
        // HTTP 错误或网络错误
        ElMessage.error(e?.message || e?.response?.data?.msg || 'Ping失败')
      } finally {
        pingingId.value = null
      }
    }

    // 删除节点
    const handleDelete = async (row) => {
      if (!window.confirm('确定要删除该节点吗？')) {
        return
      }
      try {
        const nodeId = Number(row.id ?? row.name)
        if (Number.isNaN(nodeId)) {
          alert('无效的节点ID')
          return
        }
        await deleteStorageNodeDelApi(nodeId)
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
          .map(row => Number(row.id ?? row.name))
          .filter(id => !Number.isNaN(id))
        if (ids.length === 0) {
          alert('未找到有效的节点ID')
          return
        }
        await Promise.all(ids.map(id => deleteStorageNodeDelApi(id)))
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
      showEditDrawer, // Added for edit drawer
      currentInfo,
      createForm,
      editForm, // Added for edit drawer
      createError,
      editError, // Added for edit drawer
      isAllChecked,
      isIndeterminate,
      refreshList,
      openCreateDrawer,
      handleCreate,
      handleInfo,
      handleEdit,
      handleSaveEdit, // Added for edit drawer
      handlePing,
      handleDelete,
      handleBatchDelete,
      toggleAll,
      toggleOne,
      pingingId,
      formatValue
    }
  }
}
</script>

<style scoped>
/* 保留原有样式，补充必要样式 */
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
</style>
