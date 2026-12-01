<template>
  <div class="volume-manage">
    <div class="page-title-bar">
      <span class="page-title">卷映射管理</span>
    </div>
    <div class="action-group">
      <div class="search-box">
        <input type="text" v-model="searchQuery" placeholder="搜索卷映射名称" class="search-input" />
        <button class="action-btn" @click="handleSearch">查询</button>
      </div>
      <button class="action-btn" @click="openCreateDrawer">创建映射</button>
      <button class="action-btn" @click="handleBatchDelete">批量删除</button>
      <button class="action-btn" @click="refreshList">刷新</button>
    </div>
    <table class="volume-table">
      <thead>
        <tr>
          <th><input type="checkbox" :checked="isAllChecked" :indeterminate="isIndeterminate" @change="toggleAll" /></th>
          <th>卷映射名称</th>
          <th>存储集群</th>
          <th>容量(GB)</th>
          <th>节点IP</th>
          <th>端口</th>
          <th>是否为母盘</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="volumeList.length === 0">
          <td colspan="8" style="text-align: center;">暂无数据</td>
        </tr>
        <tr v-for="item in volumeList" :key="item.name">
          <td>
            <input type="checkbox" :checked="selectedRows.includes(item)" @change="toggleOne(item)" />
          </td>
          <td>{{ item.name }}</td>
          <td>{{ item.devicePath }}</td>
          <td>{{ item.capacity }}</td>
          <td>{{ item.nodeIp }}</td>
          <td>{{ item.port }}</td>
          <td>{{ isMasterDisk(item.name) ? '是' : '否' }}</td>
          <td>
            <button class="table-btn" @click="handleInfo(item)">详情</button>
            <button class="table-btn" @click="handleDelete(item)">删除</button>
            <button v-if="!isMasterDisk(item.name)" class="table-btn primary" @click="openBecomeMasterDrawer(item)">成为母盘</button>
            <button v-if="isMasterDisk(item.name)" class="table-btn danger" @click="handleCancelMaster(item)">取消母盘</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 创建映射抽屉 -->
    <div v-if="showCreateDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>创建映射</span>
          <span class="drawer-close" @click="showCreateDrawer = false">×</span>
        </div>
        <div class="drawer-body">
          <div class="form-item">
            <label>卷映射名称</label>
            <input v-model="createForm.name" placeholder="请输入卷映射名称" />
          </div>
          <div class="form-item">
            <label>存储集群</label>
            <div class="device-path-input">
              <span class="path-prefix">/dev/</span>
              <select v-model="createForm.devicePath" class="device-select">
                <option value="">请选择设备</option>
                <option v-for="device in deviceOptions" :key="device" :value="device">
                  {{ device }}
                </option>
              </select>
            </div>
          </div>
          <div class="form-item">
            <label>容量(GB)</label>
            <input type="number" v-model="createForm.capacity" min="1" placeholder="请输入容量，最小1GB" />
          </div>
          <div class="form-item">
            <label>创建节点数</label>
            <input type="number" v-model="createForm.number" min="1" :max="manageNodeCount" placeholder="请输入创建节点数" />
            <span class="form-hint">（裸金属管理节点数量上限：{{ manageNodeCount }}）</span>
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
          <span>映射详情</span>
          <span class="drawer-close" @click="showInfoDrawer = false">×</span>
        </div>
        <div class="drawer-body">
          <div class="info-item">
            <label>卷映射名称：</label>
            <span>{{ currentInfo.name }}</span>
          </div>
          <div class="info-item">
            <label>存储集群：</label>
            <span>{{ currentInfo.devicePath }}</span>
          </div>
          <div class="info-item">
            <label>容量(GB)：</label>
            <span>{{ currentInfo.capacity }}</span>
          </div>
          <div class="info-item">
            <label>类型：</label>
            <span>{{ currentInfo.type }}</span>
          </div>
          <div class="info-item">
            <label>节点数：</label>
            <span>{{ currentInfo.number }}</span>
          </div>
          <div class="info-item" v-if="currentInfo.addrs && currentInfo.addrs.length">
            <label>地址信息：</label>
            <div v-for="(addr, index) in currentInfo.addrs" :key="'addr-'+index" class="addr-info">
              <div>IP地址：{{ addr.ip }}</div>
              <div>端口：{{ addr.port }}</div>
            </div>
          </div>
          <div class="info-item" v-if="currentInfo.nodes && currentInfo.nodes.length">
            <label>节点信息：</label>
            <div v-for="(node, index) in currentInfo.nodes" :key="'node-'+index" class="node-info">
              <div>节点名称：{{ node.name }}</div>
              <div v-for="(addr, addrIndex) in node.addrs" :key="'node-addr-'+addrIndex" class="node-addr">
                <div>IP地址：{{ addr.ip }}</div>
                <div>端口：{{ addr.port }}</div>
              </div>
            </div>
          </div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="showInfoDrawer = false">关闭</button>
        </div>
      </div>
    </div>
    <!-- 设为母盘抽屉 -->
    <div v-if="showBecomeMasterDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>设为母盘</span>
          <span class="drawer-close" @click="showBecomeMasterDrawer = false">×</span>
        </div>
        <div class="drawer-body">
          <div class="form-item">
            <label>卷映射名称</label>
            <input v-model="becomeMasterForm.volumeName" readonly disabled class="readonly-input" />
          </div>
          <div class="form-item">
            <label>存储集群</label>
            <input v-model="becomeMasterForm.storageClusterName" readonly disabled class="readonly-input" />
          </div>
          <div class="form-item">
            <label>容量(GB)</label>
            <input v-model="becomeMasterForm.capacity" readonly disabled class="readonly-input" />
          </div>
          <div class="form-item">
            <label>母盘名称</label>
            <input v-model="becomeMasterForm.name" placeholder="请输入母盘名称" />
          </div>
          <div class="form-item">
            <label>描述</label>
            <textarea v-model="becomeMasterForm.description" placeholder="请输入描述" rows="4"></textarea>
          </div>
          <div v-if="becomeMasterError" class="error-message">{{ becomeMasterError }}</div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="showBecomeMasterDrawer = false">取消</button>
          <button class="drawer-btn primary" @click="handleBecomeMaster">确定</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { createMapTarget, getMapInfo, removeMapTarget, getMapList } from '@/api/volumnApi'
import { getStorageClusterListApi } from '@/api/storageClustersApi'
import { getStorageNodeListApi, getManageNodeListApi } from '@/api/nodeApi'
import { validatePositiveInteger } from '@/utils/validators'
import { getMasterDiskList, promoteVolumeToMaster, deleteMasterDiskRecord } from '@/api/mirrorApi'

export default {
  name: 'VolumeManage', 
  setup() {
    const loading = ref(false)
    const volumeList = ref([])
    const selectedRows = ref([])
    const showCreateDrawer = ref(false)
    const showInfoDrawer = ref(false)
    const showBecomeMasterDrawer = ref(false)
    const currentInfo = ref({})
    const createError = ref('')
    const becomeMasterError = ref('')
    const searchQuery = ref('')
    const originalVolumeList = ref([])
    const deviceOptions = ref([])
    const manageNodeCount = ref(0)
    const masterDiskNameSet = ref(new Set())

    const createForm = ref({
      name: '',
      devicePath: '',
      capacity: 100,
      number: 1,
      type: 'nvmeof'
    })

    const becomeMasterForm = ref({
      volumeName: '',
      capacity: 0,
      storageClusterName: '',
      name: '',
      description: ''
    })

    const isAllChecked = computed(() => {
      return volumeList.value.length > 0 && selectedRows.value.length === volumeList.value.length
    })

    const isIndeterminate = computed(() => {
      return selectedRows.value.length > 0 && selectedRows.value.length < volumeList.value.length
    })

    // 判断是否为母盘
    // const isMasterDisk = (name) => {
    //   return masterDiskNameSet.value.has(name)
    // }

    // 打开设为母盘抽屉
    const openBecomeMasterDrawer = (item) => {
      let clusterName = item.devicePath || ''
      if (clusterName.startsWith('/dev/')) {
        clusterName = clusterName.substring(5)
      }

      becomeMasterForm.value = {
        volumeName: item.name,
        capacity: item.capacity,
        storageClusterName: clusterName,
        name: item.name, // 默认使用卷名
        description: ''
      }
      becomeMasterError.value = ''
      showBecomeMasterDrawer.value = true
    }

    // 处理设为母盘
    const handleBecomeMaster = async () => {
      // 简单验证
      if (!becomeMasterForm.value.name) {
        becomeMasterError.value = '请输入母盘名称'
        return
      }

      try {
        await promoteVolumeToMaster(becomeMasterForm.value)
        ElMessage.success('设置母盘成功')
        showBecomeMasterDrawer.value = false
        // 刷新母盘状态
        await loadMasterDiskNames()
      } catch (error) {
        console.error(error)
        becomeMasterError.value = error?.response?.data?.msg || error?.message || '设置母盘失败'
      }
    }

    // 处理取消母盘
    const handleCancelMaster = async (item) => {
      try {
        await ElMessageBox.confirm(
          `确定要取消卷 "${item.name}" 的母盘状态吗？该操作将仅删除母盘数据库记录。`,
          '提示',
          { type: 'warning' }
        )
        const res = await getMasterDiskList()
        const list = Array.isArray(res?.data) ? res.data : []
        const target = list.find(m => {
          const vol = m?.volumeName || m?.name
          return typeof vol === 'string' && vol === item.name
        })
        if (!target?.templateId && !target?.id && !target?.imageId) {
          ElMessage.warning('未找到对应母盘记录')
          return
        }
        const templateId = Number(target.templateId ?? target.id)
        if (!templateId) {
          ElMessage.warning('母盘ID无效，取消操作中止')
          return
        }
        await deleteMasterDiskRecord(templateId)
        ElMessage.success('取消母盘成功')
        await loadMasterDiskNames()
      } catch (error) {
        if (error !== 'cancel') {
          console.error(error)
          ElMessage.error(error?.response?.data?.msg || error?.message || '取消母盘失败')
        }
      }
    }

    // 获取管理节点数量
    const getManageNodeCount = async () => {
      try {
        const res = await getManageNodeListApi()
        const raw = res?.data?.nodes ?? res?.data ?? []
        const count = Array.isArray(raw) ? raw.length : 0
        manageNodeCount.value = count
        return count
      } catch (error) {
        console.error('获取管理节点数量失败:', error)
        manageNodeCount.value = 0
        return 0
      }
    }

    // 获取设备选项（从存储集群和存储节点获取名称）
    const getDeviceOptions = async () => {
      try {
        const deviceSet = new Set()
        
        // 从存储集群获取名称
        try {
          const clusterRes = await getStorageClusterListApi()
          const clusterData = clusterRes?.data?.nodes ?? clusterRes?.data ?? []
          if (Array.isArray(clusterData)) {
            clusterData.forEach(cluster => {
              if (cluster.name) {
                deviceSet.add(cluster.name)
              }
            })
          }
        } catch (error) {
          console.error('获取存储集群列表失败:', error)
        }
        
        // 从存储节点获取名称
        try {
          const nodeRes = await getStorageNodeListApi()
          const nodeData = nodeRes?.data ?? []
          if (Array.isArray(nodeData)) {
            nodeData.forEach(node => {
              if (node.name) {
                deviceSet.add(node.name)
              }
            })
          }
        } catch (error) {
          console.error('获取存储节点列表失败:', error)
        }
        
        deviceOptions.value = Array.from(deviceSet).sort()
      } catch (error) {
        console.error('获取设备选项失败:', error)
        deviceOptions.value = []
      }
    }

    // 获取母盘名称集合（用于判断卷是否为母盘）
    const loadMasterDiskNames = async () => {
      try {
        const res = await getMasterDiskList()
        const raw = res?.data ?? []
        const names = Array.isArray(raw) ? raw
          .map(item => item?.volumeName || item?.name)
          .filter(name => typeof name === 'string' && name.trim().length > 0)
          : []
        masterDiskNameSet.value = new Set(names)
      } catch (error) {
        console.error('获取母盘列表失败:', error)
        masterDiskNameSet.value = new Set()
      }
    }

    // 获取卷映射列表
    const getVolumeList = async () => {
      loading.value = true
      try {
        const res = await getMapList()
        // 安全判断
        const dataArr = Array.isArray(res.data) ? res.data : []
        const processedData = dataArr.map(item => ({
          name: item.lun.name,
          devicePath: item.lun.clstDev,
          capacity: item.lun.capacity,
          nodeIp: item.addrs.map(addr => addr.ip).join(', '),
          port: item.addrs[0]?.port || '',
          type: item.type,
          number: item.number,
          nodes: item.nodes
        }))
        originalVolumeList.value = processedData
        volumeList.value = processedData
      } catch (error) {
        ElMessage.error('获取卷映射列表失败')
        console.error(error)
      } finally {
        loading.value = false
      }
    }

    // 搜索功能
    const handleSearch = () => {
      if (!searchQuery.value.trim()) {
        volumeList.value = originalVolumeList.value
        return
      }
      const query = searchQuery.value.toLowerCase()
      volumeList.value = originalVolumeList.value.filter(item => 
        item.name.toLowerCase().includes(query)
      )
    }

    // 刷新列表
    const refreshList = () => {
      getVolumeList()
    }

    // 显示创建抽屉
    const openCreateDrawer = async () => {
      createError.value = ''
      // 获取管理节点数量并设置为节点个数
      const count = await getManageNodeCount()
      createForm.value = {
        name: '',
        devicePath: '',
        capacity: 100,
        number: count || 1,
        type: 'nvmeof'
      }
      // 打开抽屉时获取最新的设备选项
      await getDeviceOptions()
      showCreateDrawer.value = true
    }

    // 创建映射
    const handleCreate = async () => {
      createError.value = ''
      if (!createForm.value.name || !createForm.value.devicePath || !createForm.value.capacity || !createForm.value.number) {
        createError.value = '请填写完整信息'
        return
      }

      // 验证卷映射名：只能包含数字、字母（大小写）、“-”和“_”
      const nameRegex = /^[a-zA-Z0-9_-]+$/
      if (!nameRegex.test(createForm.value.name)) {
        createError.value = '卷映射名称只能包含数字、字母（大小写）、“-”和“_”'
        return
      }

      // 验证容量必须是正整数
      const capacityResult = validatePositiveInteger(createForm.value.capacity, 1)
      if (!capacityResult.valid) {
        createError.value = `容量：${capacityResult.message}`
        return
      }

      // 验证节点数必须是正整数
      const numberResult = validatePositiveInteger(createForm.value.number, 1)
      if (!numberResult.valid) {
        createError.value = `创建节点数：${numberResult.message}`
        return
      }
      if (manageNodeCount.value && numberResult.number > manageNodeCount.value) {
        createError.value = `创建节点数不能超过管理节点数量（${manageNodeCount.value}）`
        return
      }

      try {
        const params = {
          name: createForm.value.name,
          devicePath: `/dev/${createForm.value.devicePath}`,
          capacity: capacityResult.number,
          number: numberResult.number,
          type: 'nvmeof'
        }
        const res = await createMapTarget(params)
        if (res.data && res.data[0] && res.data[0].result && res.data[0].result.code === 1) {
          ElMessage.success('创建成功')
          showCreateDrawer.value = false
          getVolumeList()
        } else {
          createError.value = '创建失败'
        }
      } catch (error) {
        createError.value = '创建失败'
        console.error(error)
      }
    }

    // 查看详情
    const handleInfo = async (row) => {
      try {
        const res = await getMapInfo({
          name: row.name,
          devicePath: row.devicePath
        })
        
        currentInfo.value = {
          name: res.data[0].lun.name,
          devicePath: res.data[0].lun.clstDev,
          capacity: res.data[0].lun.capacity,
          type: res.data[0].type,
          number: res.data[0].number,
          addrs: res.data[0].addrs,
          nodes: res.data[0].nodes.map(node => ({
            name: node.name,
            addrs: node.addrs
          }))
        }
        showInfoDrawer.value = true
      } catch (error) {
        ElMessage.error('获取详情失败')
        console.error(error)
      }
    }

    // 删除映射
    const handleDelete = async (row) => {
      try {
        if (!window.confirm('确定要删除该映射吗？')) {
          return
        }
        const res = await removeMapTarget({
          name: row.name,
          devicePath: row.devicePath
        })
        if (res.data && res.data[0] && res.data[0].result && res.data[0].result.code === 1) {
          ElMessage.success('删除成功')
          getVolumeList()
        } else {
          ElMessage.error('删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
          console.error(error)
        }
      }
    }

    // 批量删除
    const handleBatchDelete = async () => {
      if (selectedRows.value.length === 0) {
        ElMessage.warning('请选择要删除的映射')
        return
      }
      
      try {
        if (!window.confirm(`确定要删除选中的 ${selectedRows.value.length} 个映射吗？`)) {
          return
        }
        const promises = selectedRows.value.map(row => 
          removeMapTarget({
            name: row.name,
            devicePath: row.devicePath
          })
        )
        const results = await Promise.all(promises)
        const allSuccess = results.every(res => 
          res.data && res.data[0] && res.data[0].result && res.data[0].result.code === 1
        )
        if (allSuccess) {
          ElMessage.success('批量删除成功')
          getVolumeList()
        } else {
          ElMessage.error('部分删除失败')
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('批量删除失败')
          console.error(error)
        }
      }
    }

    // 全选/取消全选
    const toggleAll = (e) => {
      if (e.target.checked) {
        selectedRows.value = [...volumeList.value]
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

    const isMasterDisk = (lunName) => {
      if (!lunName) return false
      return masterDiskNameSet.value.has(lunName)
    }

    onMounted(() => {
      getVolumeList()
      getDeviceOptions()
      getManageNodeCount()
      loadMasterDiskNames()
    })

    return {
      loading,
      volumeList,
      selectedRows,
      showCreateDrawer,
      showInfoDrawer,
      currentInfo,
      createForm,
      createError,
      isAllChecked,
      isIndeterminate,
      searchQuery,
      deviceOptions,
      manageNodeCount,
      refreshList,
      openCreateDrawer,
      handleCreate,
      handleInfo,
      handleDelete,
      handleBatchDelete,
      toggleAll,
      toggleOne,
      handleSearch,
      isMasterDisk,
      openBecomeMasterDrawer,
      handleCancelMaster,
      showBecomeMasterDrawer,
      becomeMasterForm,
      becomeMasterError,
      handleBecomeMaster
    }
  }
}
</script>

<style scoped>
.volume-manage {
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
.volume-table {
  width: 100%;
  background: #fff;
  border-radius: 0 0 8px 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
  border-collapse: collapse;
  margin-top: 0;
}
.volume-table th, .volume-table td {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  text-align: left;
  font-size: 15px;
}
.volume-table th {
  background: #f5f6fa;
  color: #2c3e66;
  font-weight: 600;
}
.volume-table tr:last-child td {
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
.form-item input:disabled {
  background: #f5f6fa;
  color: #666;
  cursor: not-allowed;
}
.form-hint {
  margin-top: 4px;
  font-size: 13px;
  color: #999;
}
.device-path-input {
  display: flex;
  align-items: center;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  overflow: hidden;
}
.path-prefix {
  background: #f5f6fa;
  padding: 8px 12px;
  color: #666;
  font-size: 15px;
  border-right: 1px solid #e0e0e0;
  white-space: nowrap;
}
.device-path-input input,
.device-path-input select {
  border: none;
  border-radius: 0;
  flex: 1;
}
.device-path-input input:focus,
.device-path-input select:focus {
  outline: none;
}
.device-select {
  padding: 8px 12px;
  font-size: 15px;
  background: #fff;
  cursor: pointer;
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
.addr-info, .node-info {
  margin-left: 20px;
  margin-top: 8px;
  padding: 8px;
  background: #f5f6fa;
  border-radius: 4px;
}
.addr-info div, .node-info div {
  margin-bottom: 4px;
}
.addr-info div:last-child, .node-info div:last-child {
  margin-bottom: 0;
}
.node-addr {
  margin-left: 16px;
  margin-top: 8px;
  padding: 8px;
  background: #fff;
  border-radius: 4px;
  border: 1px solid #e0e0e0;
}
</style>
