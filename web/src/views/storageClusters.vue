<template>
  <div class="storage-clusters">
    <div class="page-title-bar">
      <span class="page-title">存储集群</span>
    </div>

    <div class="action-group">
      <button class="action-btn" @click="openCreateDrawer">创建集群</button>
      <button class="action-btn" @click="refreshList">刷新</button>
    </div>

    <table class="storage-clusters-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>名称</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="clusterList.length === 0">
          <td colspan="3" style="text-align: center;">暂无数据</td>
        </tr>
        <tr v-for="cluster in clusterList" :key="cluster.id || cluster.name">
          <td>{{ cluster.id }}</td>
          <td>{{ cluster.name }}</td>
          <td>
            <button class="table-btn" @click="handleDelete(cluster)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 创建集群抽屉 -->
    <div v-if="showCreateDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>创建集群</span>
          <span class="drawer-close" @click="closeCreateDrawer">×</span>
        </div>
        <div class="drawer-body">
          <div class="form-item">
            <label>集群名称</label>
            <input v-model="createForm.name" placeholder="请输入集群名称" />
          </div>
          <div v-if="createError" class="error-message">{{ createError }}</div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="closeCreateDrawer">取消</button>
          <button class="drawer-btn primary" @click="handleCreate">确定</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { 
  getStorageClusterListApi, 
  createStorageClusterApi, 
  deleteStorageClusterApi 
} from '@/api/storageClustersApi.js'

export default {
  name: 'StorageClusters',
  setup() {
    const clusterList = ref([])
    const showCreateDrawer = ref(false)
    const createForm = ref({ name: '' })
    const createError = ref('')

    const getClusterList = async () => {
      try {
        const res = await getStorageClusterListApi()
        const raw = res?.data?.nodes ?? res?.data ?? []
        const normalized = Array.isArray(raw) ? raw.map(c => {
          const idRaw = c.node_id ?? c.id ?? c._id ?? c.name
          const idNum = Number(idRaw)
          return {
            id: Number.isNaN(idNum) ? (idRaw || undefined) : idNum,
            name: c.name ?? '',
            addrs: c.addrs ?? null,
            ipmi_host: c.ipmi_host ?? null,
            ipmi_username: c.ipmi_username ?? null,
            ipmi_password: c.ipmi_password ?? null,
          }
        }) : []
        clusterList.value = normalized
      } catch (e) {
        clusterList.value = []
        console.error('获取集群列表失败:', e)
      }
    }

    const refreshList = () => {
      getClusterList()
    }

    const openCreateDrawer = () => {
      createForm.value = { name: '' }
      createError.value = ''
      showCreateDrawer.value = true
    }

    const closeCreateDrawer = () => {
      showCreateDrawer.value = false
    }

    const handleCreate = async () => {
      if (!createForm.value.name.trim()) {
        createError.value = '请输入集群名称'
        return
      }
      createError.value = ''
      try {
        await createStorageClusterApi({
          name: createForm.value.name.trim()
        })
        ElMessage.success('创建成功')
        closeCreateDrawer()
        getClusterList()
      } catch (e) {
        console.error('创建集群失败:', e)
        createError.value = e?.response?.data?.msg || e?.message || '创建失败'
      }
    }

    const handleDelete = async (row) => {
      if (!row.id) {
        ElMessage.warning('无效的集群ID')
        return
      }
      if (!window.confirm(`确定要删除集群 "${row.name}" 吗？`)) {
        return
      }
      try {
        await deleteStorageClusterApi(row.id)
        ElMessage.success('删除成功')
        getClusterList()
      } catch (e) {
        console.error('删除集群失败:', e)
        ElMessage.error(e?.response?.data?.msg || e?.message || '删除失败')
      }
    }

    onMounted(() => {
      getClusterList()
    })

    return {
      clusterList,
      refreshList,
      showCreateDrawer,
      createForm,
      createError,
      openCreateDrawer,
      closeCreateDrawer,
      handleCreate,
      handleDelete
    }
  }
}
</script>

<style scoped>
.storage-clusters {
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
.action-btn:hover { background: #2c3e66; }

.storage-clusters-table {
  width: 100%;
  background: #fff;
  border-radius: 0 0 8px 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
  border-collapse: collapse;
  margin-top: 0;
}
.storage-clusters-table th, .storage-clusters-table td {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  text-align: left;
  font-size: 15px;
}
.storage-clusters-table th {
  background: #f5f6fa;
  color: #2c3e66;
  font-weight: 600;
}
.storage-clusters-table tr:last-child td { border-bottom: none; }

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
</style>
