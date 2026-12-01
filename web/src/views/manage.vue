<template>
  <div class="node-manage">
    <div class="page-title-bar">
      <span class="page-title">裸金属管理节点</span>
    </div>
    <div class="action-group">
      <!-- <button class="action-btn" @click="openCreateDrawer">创建节点</button>
      <button class="action-btn" @click="handleBatchDelete">批量删除</button> -->
      <button class="action-btn" @click="refreshList">刷新</button>
    </div>
    <table class="node-table">
      <thead>
        <tr>
          <!-- <th><input type="checkbox" :checked="isAllChecked" :indeterminate="isIndeterminate" @change="toggleAll" /></th> -->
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
          <!-- <td>
            <input type="checkbox" :checked="selectedRows.includes(node)" @change="toggleOne(node)" />
          </td> -->
          <td>{{ node.name }}</td>
          <td>{{ formatValue(node.addrs?.manage) }}</td>
          <td>{{ formatValue(node.addrs?.map) }}</td>
          <td>
            <button class="table-btn" @click="handleInfo(node)">详情</button>
            <!-- <button class="table-btn" @click="handleEdit(node)">编辑</button> -->
            <!-- <button class="table-btn" @click="handleDelete(node)">删除</button> -->
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 创建节点抽屉 -->
    <div v-if="showCreateDrawer" class="drawer-mask" @click.self="showCreateDrawer = false">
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
            <span>{{ formatValue(currentInfo.addrs?.manage) }}</span>
          </div>
          <div class="info-item">
            <label>存储网IP：</label>
            <span>{{ formatValue(currentInfo.addrs?.map) }}</span>
          </div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="showInfoDrawer = false">关闭</button>
        </div>
      </div>
    </div>

    <!-- 编辑节点抽屉 -->
    <!-- <div v-if="showEditDrawer" class="drawer-mask" @click.self="showEditDrawer = false">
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
    </div> -->
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { getManageNodeListApi } from '@/api/nodeApi.js'

export default {
  name: 'NodeManage',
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
      mapIp: ''
    })
    const editForm = ref({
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

    // 工具函数：格式化数组为逗号分隔字符串
    const formatValue = (arr) => {
      if (arr === undefined || arr === null) return ''
      if (Array.isArray(arr)) return arr.join(',')
      return String(arr)
    }

    // 获取节点列表
    const getNodeList = async () => {
      try {
        const res = await getManageNodeListApi()
        console.log('res', res)
        // 检查业务状态码
        if (res.code !== 200) {
          ElMessage.error(res.msg || '获取节点列表失败')
          nodeList.value = []
          return
        }
        const raw = res?.data?.nodes ?? res?.data ?? []
        const normalized = Array.isArray(raw) ? raw.map(n => {
          const nodeIdRaw = n.node_id ?? n.id ?? n._id
          const nodeIdNum = Number(nodeIdRaw)
          const toArr = (v) => Array.isArray(v) ? v : (v === undefined || v === null || v === '') ? [] : String(v).split(',')
          const manage = n.addrs?.manage ?? n.management_ip ?? n.manageIp
          const map = n.addrs?.map ?? n.mapping_ip ?? n.mapIp
          return {
            id: nodeIdRaw ?? n.name,
            node_id: Number.isNaN(nodeIdNum) ? undefined : nodeIdNum,
            name: n.name ?? '',
            addrs: {
              manage: toArr(manage),
              map: toArr(map),
            }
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

    // 查看详情
    const handleInfo = (row) => {
      currentInfo.value = row
      showInfoDrawer.value = true
    }

    // 页面加载时获取数据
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
      editForm,
      createError,
      editError,
      isAllChecked,
      isIndeterminate,
      refreshList,
      handleInfo,
      formatValue // ✅ 关键：必须返回 formatValue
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
