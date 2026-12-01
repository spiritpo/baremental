<template>
  <div class="bms-instance-manage">
    <div class="page-title-bar">
      <span class="page-title">裸金属实例管理</span>
    </div>
    <div class="action-group">
      <button class="action-btn" @click="openCreateDrawer">创建实例</button>
      <button class="action-btn" @click="handleBatchDelete">批量删除</button>
      <button class="action-btn" @click="refreshList">刷新</button>
      <div v-if="showStartStatus" class="status-banner">
        <div class="progress-wrap">
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: progressPercentage + '%' }"></div>
          </div>
          <span class="progress-text">{{ progressPercentage }}%</span>
        </div>
        <div class="progress-message">{{ startStatusMessage }}</div>
      </div>
    </div>
    <table class="bms-table">
      <thead>
        <tr>
          <th><input type="checkbox" :checked="isAllChecked" :indeterminate="isIndeterminate" @change="toggleAll" /></th>
          <th>名称</th>
          <th>节点名称</th>
          <th>节点状态</th>
          <th>源镜像</th>
          <th>描述</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="instanceList.length === 0">
          <td colspan="6" style="text-align: center;">暂无数据</td>
        </tr>
        <tr v-for="instance in instanceList" :key="instance.instanceId">
          <td>
            <input type="checkbox" :checked="selectedRows.includes(instance)" @change="toggleOne(instance)" />
          </td>
          <td>{{ instance.name }}</td>
          <td>{{ resolveNodeName(instance.nodeId) }}</td>
          <td>
            <span :class="getStatusClass(instance.status, instance.nodeId)">{{ formatStatus(instance.status, instance.nodeId) }}</span>
          </td>
          <td>{{ instance.sourceImage || '-' }}</td>
          <td>{{ instance.description || '-' }}</td>
          <td>
            <button class="table-btn" @click="handleInfo(instance)">详情</button>
            <button class="table-btn" @click="handleEdit(instance)">编辑</button>
            <button
              class="table-btn primary"
              @click="startInstanceWorkflow(instance)"
              :disabled="isNodeRunning(instance.nodeId)"
            >
              启动实例
            </button>
            <button
              class="table-btn"
              @click="handleHardForcePowerOff(instance)"
            >
              硬关机
            </button>
            <button class="table-btn danger" @click="handleDelete(instance)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 创建实例抽屉 -->
    <div v-if="showCreateDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>创建裸金属实例</span>
          <span class="drawer-close" @click="closeCreateDrawer">×</span>
        </div>
        <div class="drawer-body">
          <div class="form-item">
            <label>名称</label>
            <input v-model="createForm.name" placeholder="请输入实例名称" />
          </div>
          <div class="form-item">
            <label>选择镜像文件</label>
            <select v-model="createForm.sourceImage" class="image-select">
              <option value="">请选择镜像文件</option>
              <option v-for="image in imageList" :key="image.imageId" :value="image.fileName">
                {{ image.name }} ({{ image.fileName }}) {{ image.storageClusterName ? ` - [${image.storageClusterName}]` : '' }}
              </option>
            </select>
          </div>
          <div class="form-item">
            <label>描述</label>
            <textarea v-model="createForm.description" placeholder="请输入实例描述" rows="4"></textarea>
          </div>
          <div class="form-item">
            <label>实例类型</label>
            <input v-model="createForm.instanceType" placeholder="请输入实例类型（可选）" />
          </div>
          <div class="form-item">
            <label>选择DPU节点</label>
            <select v-model="createForm.nodeId" class="image-select">
              <option value="">请选择节点</option>
              <option v-for="n in dpuNodesOptions" :key="n.node_id" :value="n.node_id">
                {{ n.name }} ({{ n.storage_network }})
              </option>
            </select>
          </div>
          <div v-if="createError" class="error-message">{{ createError }}</div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="closeCreateDrawer">取消</button>
          <button class="drawer-btn primary" @click="handleCreate" :disabled="creating">
            {{ creating ? '创建中...' : '确定' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 编辑实例抽屉 -->
    <div v-if="showEditDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>编辑裸金属实例</span>
          <span class="drawer-close" @click="closeEditDrawer">×</span>
        </div>
        <div class="drawer-body">
          <div class="form-item">
            <label>名称</label>
            <!-- 名称仅展示，不允许编辑 -->
            <input v-model="editForm.name" placeholder="实例名称不可修改" readonly />
          </div>
          <div class="form-item">
            <label>实例类型</label>
            <input v-model="editForm.instanceType" placeholder="请输入实例类型（可选）" />
          </div>
          <div class="form-item">
            <label>选择DPU节点</label>
            <select v-model="editForm.nodeId" class="image-select">
              <option value="">请选择节点</option>
              <option v-for="n in dpuNodesOptions" :key="n.node_id" :value="n.node_id">
                {{ n.name }} ({{ n.storage_network }})
              </option>
            </select>
          </div>
          <div class="form-item">
            <label>描述</label>
            <textarea v-model="editForm.description" placeholder="请输入实例描述" rows="4"></textarea>
          </div>
          <div v-if="editError" class="error-message">{{ editError }}</div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="closeEditDrawer">取消</button>
          <button class="drawer-btn primary" @click="handleSaveEdit" :disabled="editing">
            {{ editing ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 详情抽屉 -->
    <div v-if="showInfoDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>实例详情</span>
          <span class="drawer-close" @click="showInfoDrawer = false">×</span>
        </div>
        <div class="drawer-body">
          <div class="info-item">
            <label>ID：</label>
            <span>{{ currentInfo.instanceId || currentInfo.instance_id || currentInfo.id || '-' }}</span>
          </div>
          <div class="info-item">
            <label>名称：</label>
            <span>{{ currentInfo.name || '-' }}</span>
          </div>
          <div class="info-item">
            <label>节点状态：</label>
            <span :class="getStatusClass(currentInfo.status, currentInfo.nodeId)">{{ formatStatus(currentInfo.status, currentInfo.nodeId) }}</span>
          </div>
          <div class="info-item">
            <label>节点：</label>
            <span>{{ resolveNodeName(currentInfo.nodeId) }}</span>
          </div>
          <div class="info-item">
            <label>源镜像：</label>
            <span>{{ currentInfo.sourceImage || '-' }}</span>
          </div>
          <div class="info-item">
            <label>实例类型：</label>
            <span>{{ currentInfo.instanceType || '-' }}</span>
          </div>
          <div class="info-item">
            <label>描述：</label>
            <span>{{ currentInfo.description || '-' }}</span>
          </div>
          <div class="info-item">
            <label>创建时间：</label>
            <span>{{ formatTime(currentInfo.createTime) || '-' }}</span>
          </div>
          <div class="info-item">
            <label>更新时间：</label>
            <span>{{ formatTime(currentInfo.updateTime) || '-' }}</span>
          </div>
          <div class="info-item" v-if="currentInfo.volumes && currentInfo.volumes.length > 0">
            <label>已挂载卷：</label>
            <div class="volume-list">
              <div v-for="(volume, index) in currentInfo.volumes" :key="index" class="volume-item">
                <span>{{ volume.name || volume }}</span>
                <button class="table-btn danger small" @click="handleUnmountVolume(volume, currentInfo)">卸载</button>
              </div>
            </div>
          </div>
          <div class="info-item" v-else>
            <label>已挂载卷：</label>
            <span>无</span>
          </div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="showInfoDrawer = false">关闭</button>
        </div>
      </div>
    </div>

    <!-- 挂载卷抽屉 -->
    <div v-if="showMountDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>挂载卷</span>
          <span class="drawer-close" @click="closeMountDrawer">×</span>
        </div>
        <div class="drawer-body">
          <div class="info-item" style="margin-bottom: 16px;">
            <label>实例名称：</label>
            <span>{{ currentMountInstance?.name || '-' }}</span>
          </div>
          <div v-if="mountError" class="error-message">{{ mountError }}</div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="closeMountDrawer">取消</button>
          <button class="drawer-btn primary" @click="handleMountVolume" :disabled="mounting">
            {{ mounting ? '挂载中...' : '确定' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  getBMSInstanceList,
  createBMSInstance,
  updateBMSInstance,
  deleteBMSInstance,
  mountToBMS,
  unmountVolumeFromBMS,
  startBMSInstance,
  getStartProgress,
  syncInstanceStatuses
} from '@/api/BMSInstanceApi'
import { getAllImages } from '@/api/mirrorApi'
import { getDpuNodeListApi, updateDpuOsMountApi } from '@/api/nodeApi'
import { getDpuStatus, unbindLun } from '@/api/dpuApi'
import { ForcePowerOff } from '@/api/ipmiApi'
export default {
  name: 'BMSInstanceManagement',
  setup() {
    const instanceList = ref([])
    const selectedRows = ref([])
    const showCreateDrawer = ref(false)
    const showEditDrawer = ref(false)
    const showInfoDrawer = ref(false)
    const showMountDrawer = ref(false)
    const currentInfo = ref({})
    const currentMountInstance = ref(null)
    const imageList = ref([])
    const creating = ref(false)
    const editing = ref(false)
    const mounting = ref(false)
    const createError = ref('')
    const editError = ref('')
    const mountError = ref('')
    const showStartStatus = ref(false)
    const startStatusMessage = ref('')
    const progressPercentage = ref(0)
    const pollTimers = new Map()

    const createForm = ref({
      name: '',
      sourceImage: '',
      description: '',
      instanceType: '',
      nodeId: ''
    })
    const dpuNodesOptions = ref([])
    const dpuNodeNameMap = ref({})
    const dpuNodeHostMap = ref({})
    const mountedNodeIds = ref(new Set())

    const editForm = ref({
      instanceId: '',
      name: '',
      description: '',
      instanceType: '',
      nodeId: ''
    })

    const isAllChecked = computed(() => {
      return instanceList.value.length > 0 && selectedRows.value.length === instanceList.value.length
    })

    const isIndeterminate = computed(() => {
      return selectedRows.value.length > 0 && selectedRows.value.length < instanceList.value.length
    })

    // 获取实例列表
    const getInstanceList = async () => {
      try {
        const res = await getBMSInstanceList()
        const raw = res?.data ?? []
        instanceList.value = Array.isArray(raw) ? raw.map(inst => ({
          instanceId: inst.instanceId,
          name: inst.name,
          status: inst.status,
          sourceImage: inst.sourceImage,
          description: inst.description,
          nodeId: inst.nodeId,
          instanceType: inst.instanceType,
          createTime: inst.createTime,
          updateTime: inst.updateTime,
          userId: inst.userId,
          volumes: inst.volumes || []
        })) : []
      } catch (error) {
        ElMessage.error('获取实例列表失败')
        instanceList.value = []
      }
    }

    // 获取镜像列表
    const getImageList = async () => {
      try {
        const res = await getAllImages()
        const raw = res?.data ?? res ?? []
        imageList.value = Array.isArray(raw) ? raw.map(img => ({
          imageId: img.imageId ?? img.id ?? img._id,
          name: img.name ?? '',
          fileName: img.fileName ?? '',
          storageClusterName: img.storageClusterName ?? ''
        })) : []
      } catch (e) {
        imageList.value = []
      }
    }

    // 刷新列表
    const refreshList = async () => {
      await getInstanceList()
      await refreshNodeStatuses()
    }
    
    const loadDpuNodeNameMap = async () => {
      try {
        const res = await getDpuNodeListApi()
        const raw = res?.data?.nodes ?? []
        const nameMap = {}
        const hostMap = {}
        if (Array.isArray(raw)) {
          raw.forEach(n => {
            const id = Number(n.node_id ?? n.id)
            if (!Number.isNaN(id) && id) {
              nameMap[id] = String(n.name ?? '')
              const mapList = Array.isArray(n?.addrs?.map) ? n.addrs.map : []
              hostMap[id] = String((mapList[0] ?? '')).trim()
            }
          })
        }
        dpuNodeNameMap.value = nameMap
        dpuNodeHostMap.value = hostMap
      } catch (e) {
        dpuNodeNameMap.value = {}
        dpuNodeHostMap.value = {}
      }
    }
    
    const resolveNodeName = (nodeId) => {
      const idNum = Number(nodeId)
      if (Number.isNaN(idNum) || !idNum) return '-'
      return dpuNodeNameMap.value[idNum] || `#${idNum}`
    }
    
    const refreshNodeStatuses = async () => {
      try {
        try {
          await syncInstanceStatuses()
        } catch (e) {
          // 同步失败不影响前端状态刷新
        }
        if (!instanceList.value.length) {
          mountedNodeIds.value = new Set()
          return
        }
        // 先确保有 host 映射
        if (!Object.keys(dpuNodeHostMap.value).length) {
          await loadDpuNodeNameMap()
        }
        const nodesInUse = [...new Set(instanceList.value.map(i => i.nodeId).filter(Boolean))]
        const mountedSet = new Set()
        for (const nodeId of nodesInUse) {
          const host = dpuNodeHostMap.value[Number(nodeId)]
          if (!host) continue
          try {
            const res = await getDpuStatus(host, { headers: { 'X-SILENT-ERROR': 'true' } })
            const body = res?.data ?? res
            const descriptive = body?.data?.descriptive ?? body?.descriptive
            const ctrls = descriptive?.NvmeCtrls
            const mounted = Array.isArray(ctrls) ? ctrls.length > 0 : !!ctrls
            if (mounted) mountedSet.add(Number(nodeId))
          } catch (e) {
            const is500 = e?.response?.status === 500
            const url = e?.response?.config?.url || ''
            const path = e?.response?.data?.path || ''
            const isListDpu = url.includes('/initiator/list_dpu') || path === '/initiator/list_dpu'
            if (is500 && isListDpu) {
              // 标记为未挂载（关闭），不弹出错误
            }
          }
        }
        mountedNodeIds.value = mountedSet
      } catch (e) {
        mountedNodeIds.value = new Set()
      }
    }

    // 打开创建抽屉
    const openCreateDrawer = async () => {
      createForm.value = { name: '', sourceImage: '', description: '', instanceType: '', nodeId: '' }
      createError.value = ''
      await getImageList()
      try {
        const res = await getDpuNodeListApi()
        const raw = res?.data?.nodes ?? []
        dpuNodesOptions.value = Array.isArray(raw) ? raw.map(n => ({
          node_id: Number(n.node_id ?? n.id),
          name: String(n.name ?? ''),
          storage_network: String((Array.isArray(n?.addrs?.map) ? (n.addrs.map[0] ?? '') : '')).trim()
        })).filter(n => n.node_id && n.name) : []
      } catch (e) {
        dpuNodesOptions.value = []
      }
      showCreateDrawer.value = true
    }
    

    // 关闭创建抽屉
    const closeCreateDrawer = () => {
      if (creating.value) {
        ElMessage.warning('正在创建中，请稍候...')
        return
      }
      showCreateDrawer.value = false
      createForm.value = { name: '', sourceImage: '', description: '', instanceType: '', nodeId: '' }
      createError.value = ''
    }

    // 创建实例
    const handleCreate = async () => {
      createError.value = ''
      if (!createForm.value.name || !createForm.value.sourceImage) {
        createError.value = '名称和镜像文件不能为空'
        return
      }
      if (!createForm.value.nodeId) {
        createError.value = '请选择节点'
        return
      }

      creating.value = true
      try {
        await createBMSInstance({
          name: createForm.value.name.trim(),
          sourceImage: createForm.value.sourceImage,
          description: createForm.value.description.trim() || undefined,
          instanceType: createForm.value.instanceType || undefined,
          nodeId: createForm.value.nodeId
        })
        ElMessage.success('创建成功')
        creating.value = false
        closeCreateDrawer()
        getInstanceList()
      } catch (error) {
        console.error('创建失败:', error)
        createError.value = error?.response?.data?.msg || error?.message || '创建失败，请重试'
        ElMessage.error(createError.value)
        creating.value = false
      }
    }

    // 打开编辑抽屉
    const handleEdit = (instance) => {
      currentInfo.value = instance
      editForm.value = {
        instanceId: instance.instanceId,
        name: instance.name || '',
        description: instance.description || '',
        instanceType: instance.instanceType || '',
        nodeId: instance.nodeId || ''
      }
      editError.value = ''
      ;(async () => {
        try {
          const res = await getDpuNodeListApi()
          const raw = res?.data?.nodes ?? []
          dpuNodesOptions.value = Array.isArray(raw) ? raw.map(n => ({
            node_id: Number(n.node_id ?? n.id),
            name: String(n.name ?? ''),
            storage_network: String((Array.isArray(n?.addrs?.map) ? (n.addrs.map[0] ?? '') : '')).trim()
          })).filter(n => n.node_id && n.name) : []
        } catch (e) {
          dpuNodesOptions.value = []
        }
      })()
      showEditDrawer.value = true
    }

    // 关闭编辑抽屉
    const closeEditDrawer = () => {
      if (editing.value) {
        ElMessage.warning('正在保存中，请稍候...')
        return
      }
      showEditDrawer.value = false
      currentInfo.value = {}
      editForm.value = { instanceId: '', name: '', description: '', instanceType: '', nodeId: '' }
      editError.value = ''
    }

    // 保存编辑
    const handleSaveEdit = async () => {
      editError.value = ''
      if (!editForm.value.name) {
        editError.value = '名称不能为空'
        return
      }

      editing.value = true
      try {
        await updateBMSInstance({
          instanceId: editForm.value.instanceId,
          name: editForm.value.name.trim(),
          description: editForm.value.description.trim() || undefined,
          instanceType: editForm.value.instanceType || undefined,
          nodeId: editForm.value.nodeId || undefined
        })
        ElMessage.success('保存成功')
        editing.value = false
        closeEditDrawer()
        getInstanceList()
      } catch (error) {
        console.error('保存失败:', error)
        editError.value = error?.response?.data?.msg || error?.message || '保存失败，请重试'
        ElMessage.error(editError.value)
        editing.value = false
      }
    }

    // 查看详情
    const handleInfo = async (instance) => {
      const instanceId = instance.instanceId
      currentInfo.value = {
        instanceId: instanceId,
        name: instance.name,
        status: instance.status,
        nodeId: instance.nodeId,
        sourceImage: instance.sourceImage,
        instanceType: instance.instanceType ?? null,
        description: instance.description ?? '',
        createTime: instance.createTime,
        updateTime: instance.updateTime,
        userId: instance.userId,
        volumes: instance.volumes || []
      }

      showInfoDrawer.value = true
    }

    // 打开挂载卷抽屉
    const openMountVolumeDrawer = async (instance) => {
      currentMountInstance.value = instance
      mountError.value = ''
      showMountDrawer.value = true
    }

    // 关闭挂载卷抽屉
    const closeMountDrawer = () => {
      if (mounting.value) {
        ElMessage.warning('正在挂载中，请稍候...')
        return
      }
      showMountDrawer.value = false
      currentMountInstance.value = null
      mountError.value = ''
    }

    // 挂载卷
    const handleMountVolume = async () => {
      mountError.value = ''

      const instanceId = currentMountInstance.value.instanceId
      if (!instanceId) {
        mountError.value = '无效的实例ID'
        return
      }

      mounting.value = true
      try {
        await mountToBMS(instanceId)
        ElMessage.success('挂载成功')
        mounting.value = false
        closeMountDrawer()
        getInstanceList()
      } catch (error) {
        console.error('挂载失败:', error)
        mountError.value = error?.response?.data?.msg || error?.message || '挂载失败，请重试'
        ElMessage.error(mountError.value)
        mounting.value = false
      }
    }

    const startInstanceWorkflow = async (instance) => {
      try {
        const instanceId = instance.instanceId
        if (!instanceId) {
          ElMessage.error('无效的实例ID')
          return
        }
        const existing = pollTimers.get(instanceId)
        if (existing) {
          clearTimeout(existing)
          pollTimers.delete(instanceId)
        }
        await startBMSInstance(instanceId)
        ElMessage.success('启动流程已受理')
        showStartStatus.value = true
        startStatusMessage.value = '已触发启动流程'
        progressPercentage.value = 10
        const stageToProgress = (stage) => {
          switch (stage) {
            case 'power_on': return { p: 33, m: '正在开机' }
            case 'cycle': return { p: 33, m: '正在进行cycle重启' }
            case 'wait_60s': return { p: 33, m: '正在进行cycle重启' }
            case 'pinging': return { p: 66, m: '正在连通节点' }
            case 'ping_ok': return { p: 66, m: '正在连通节点' }
            case 'mounting': return { p: 90, m: '正在进行实例挂载' }
            case 'mounted': return { p: 100, m: '实例挂载成功' }
            case 'timeout': return { p: 0, m: '启动超时，已停止流程' }
            case 'error': return { p: 0, m: '启动流程出现错误' }
            default: return { p: progressPercentage.value, m: '执行中' }
          }
        }
        const poll = async () => {
          let completed = false
          try {
            const res = await getStartProgress(instanceId)
            const body = res?.data ?? res
            // 兼容后端返回格式：ApiResponse{code,msg,data{stage,...}}；若拦截器已展开，也尝试直接读取 body.stage
            const data = body?.data ?? body ?? {}
            const stageRaw = data.stage ?? body?.stage
            const stage = typeof stageRaw === 'string' ? stageRaw.trim().toLowerCase() : String(stageRaw || '').trim().toLowerCase()
            const message = data.message || body?.msg
            startStatusMessage.value = message || startStatusMessage.value
            if (stage) {
              const { p, m } = stageToProgress(stage)
              progressPercentage.value = p
              if (!message) {
                startStatusMessage.value = m
              }
            }
            const success = body?.success === true || data?.success === true || body?.code === 200
            const terminal = data?.terminal === true || ['mounted', 'timeout', 'error'].includes(stage)
            if (terminal || (success && stage === 'mounted')) {
              const t = pollTimers.get(instanceId)
              if (t) {
                clearTimeout(t)
                pollTimers.delete(instanceId)
              }
              completed = true
              if (stage === 'mounted' || data?.mounted === true) {
                showStartStatus.value = false
                progressPercentage.value = 0
                await refreshList()
                await ElMessageBox.alert('实例挂载成功', '提示', { confirmButtonText: '确定' })
              } else {
                await refreshList()
                setTimeout(() => { showStartStatus.value = false; startStatusMessage.value = ''; progressPercentage.value = 0 }, 2000)
              }
              return
            }
            const next = setTimeout(poll, 10000)
            pollTimers.set(instanceId, next)
          } catch (e) {
            if (!completed) {
              const next = setTimeout(poll, 10000)
              pollTimers.set(instanceId, next)
            }
          }
        }
        const first = setTimeout(poll, 10000)
        pollTimers.set(instanceId, first)
      } catch (error) {
        ElMessage.error(error?.response?.data?.msg || error?.message || '启动失败')
        showStartStatus.value = false
        startStatusMessage.value = ''
        progressPercentage.value = 0
      }
    }

    // 格式化状态
    const formatStatus = (status, nodeId) => {
      const idNum = Number(nodeId)
      return idNum && mountedNodeIds.value.has(idNum) ? '已启动' : '关闭'
    }

    // 获取状态样式类
    const getStatusClass = (status, nodeId) => {
      const idNum = Number(nodeId)
      return idNum && mountedNodeIds.value.has(idNum) ? 'status-running' : 'status-stopped'
    }
    
    const isNodeRunning = (nodeId) => {
      const idNum = Number(nodeId)
      return idNum && mountedNodeIds.value.has(idNum)
    }

    // 格式化时间
    const formatTime = (timeStr) => {
      if (!timeStr) return ''
      try {
        const date = new Date(timeStr)
        return date.toLocaleString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit',
          second: '2-digit'
        })
      } catch (e) {
        return timeStr
      }
    }

    // 卸载卷
    const handleUnmountVolume = async (volume, instance) => {
      try {
        await ElMessageBox.confirm(
          `确定要卸载卷 "${volume.name || volume}" 吗？`,
          '提示',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        const instanceId = instance.instanceId
        if (!instanceId) {
          ElMessage.error('无效的实例ID')
          return
        }

        await unmountVolumeFromBMS({
          instance_id: instanceId,
          volume_name: volume.name || volume
        })
        ElMessage.success('卸载成功')
        // 刷新详情
        if (showInfoDrawer.value) {
          handleInfo(instance)
        }
        getInstanceList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('卸载失败:', error)
          ElMessage.error(error?.response?.data?.msg || error?.message || '卸载失败')
        }
      }
    }

    // 删除实例
    const handleDelete = async (instance) => {
      const instanceId = instance.instanceId
      if (!instanceId) {
        ElMessage.error('无效的实例ID')
        return
      }

      try {
        await ElMessageBox.confirm(
          `确定要删除实例 "${instance.name}" 吗？删除后不可恢复。`,
          '提示',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        try {
          if (!Object.keys(dpuNodeHostMap.value).length) {
            await loadDpuNodeNameMap()
          }
          const nodeId = Number(instance.nodeId)
          const host = nodeId ? dpuNodeHostMap.value[nodeId] : ''
          if (host) {
            await unbindLun(host)
          }
        } catch (e) {
          // 取消挂载失败不阻塞删除流程
        }
        
        // 清空 dpu_os_IP（实例挂载信息）
        if (instance.nodeId) {
          try {
            await updateDpuOsMountApi({
              node_id: Number(instance.nodeId),
              instance_name: '' // 传入空字符串清空
            })
          } catch (e) {
            console.error('清空DPU实例挂载记录失败:', e)
            // 清空失败不阻塞删除流程
          }
        }
        
        await deleteBMSInstance(instanceId)
        ElMessage.success('删除成功')
        getInstanceList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error)
          ElMessage.error(error?.response?.data?.msg || error?.message || '删除失败')
        }
      }
    }

    // 批量删除
    const handleBatchDelete = async () => {
      if (selectedRows.value.length === 0) {
        ElMessage.warning('请选择要删除的实例')
        return
      }

      try {
        await ElMessageBox.confirm(
          `确定要删除选中的 ${selectedRows.value.length} 个实例吗？删除后不可恢复。`,
          '提示',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )

        const promises = selectedRows.value.map(instance => {
          const instanceId = instance.instanceId ?? instance.instance_id ?? instance.id
          return deleteBMSInstance(instanceId)
        })
        await Promise.all(promises)
        ElMessage.success('批量删除成功')
        selectedRows.value = []
        getInstanceList()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('批量删除失败:', error)
          ElMessage.error('批量删除失败')
        }
      }
    }

    // 全选/取消全选
    const toggleAll = (e) => {
      if (e.target.checked) {
        selectedRows.value = [...instanceList.value]
      } else {
        selectedRows.value = []
      }
    }

    // 选择单个
    const toggleOne = (instance) => {
      const index = selectedRows.value.indexOf(instance)
      if (index === -1) {
        selectedRows.value.push(instance)
      } else {
        selectedRows.value.splice(index, 1)
      }
    }

    const handleHardForcePowerOff = async (instance) => {
      const nodeIdNum = Number(instance.nodeId)
      if (!nodeIdNum) {
        ElMessage.error('实例未绑定节点，无法执行硬关机')
        return
      }
      const nodeLabel = resolveNodeName(instance.nodeId)
      try {
        await ElMessageBox.confirm(
          `确定对节点 "${nodeLabel}" 执行硬关机操作吗？`,
          '提示',
          {
            confirmButtonText: '确定',
            cancelButtonText: '取消',
            type: 'warning'
          }
        )
        await ForcePowerOff(nodeIdNum)
        ElMessage.success('硬关机指令已发送')
      } catch (error) {
        if (error !== 'cancel') {
          console.error('硬关机失败:', error)
          ElMessage.error(error?.response?.data?.msg || error?.message || '硬关机失败')
        }
      }
    }

    onMounted(async () => {
      await refreshList()
      await loadDpuNodeNameMap()
    })
    
    onBeforeUnmount(() => {
      for (const [, t] of pollTimers) {
        clearTimeout(t)
      }
      pollTimers.clear()
    })

    return {
      instanceList,
      selectedRows,
      showCreateDrawer,
      showEditDrawer,
      showInfoDrawer,
      showMountDrawer,
      currentInfo,
      currentMountInstance,
      imageList,
      creating,
      editing,
      mounting,
      createError,
      editError,
      mountError,
      showStartStatus,
      startStatusMessage,
      createForm,
      editForm,
      isAllChecked,
      isIndeterminate,
      refreshList,
      openCreateDrawer,
      closeCreateDrawer,
      handleCreate,
      handleEdit,
      closeEditDrawer,
      handleSaveEdit,
      handleInfo,
      openMountVolumeDrawer,
      closeMountDrawer,
      handleMountVolume,
      handleUnmountVolume,
      startInstanceWorkflow,
      handleHardForcePowerOff,
      handleDelete,
      handleBatchDelete,
      toggleAll,
      toggleOne,
      formatStatus,
      getStatusClass,
      formatTime,
      dpuNodesOptions,
      resolveNodeName,
      isNodeRunning
    }
  }
}
</script>

<style scoped>
.bms-instance-manage {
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
}
.status-banner {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-left: auto;
}
.progress-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
}
.progress-bar {
  width: 160px;
  height: 8px;
  background: #eef1f5;
  border-radius: 4px;
  overflow: hidden;
}
.progress-fill {
  height: 100%;
  background: #4e8cff;
  transition: width 0.3s ease;
}
.progress-text {
  font-size: 12px;
  color: #2c3e66;
}
.progress-message {
  font-size: 14px;
  color: #2c3e66;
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
.bms-table {
  width: 100%;
  background: #fff;
  border-radius: 0 0 8px 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
  border-collapse: collapse;
  margin-top: 0;
}
.bms-table th, .bms-table td {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  text-align: left;
  font-size: 15px;
}
.bms-table th {
  background: #f5f6fa;
  color: #2c3e66;
  font-weight: 600;
}
.bms-table tr:last-child td {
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
  font-size: 14px;
}
.table-btn:hover {
  background: #2c3e66;
  color: #fff;
}
.table-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  filter: grayscale(30%);
}
.table-btn.primary {
  background: #4e8cff;
  color: #fff;
  border-color: #4e8cff;
}
.table-btn.primary:hover {
  background: #3a5ea7;
}
.table-btn.danger {
  color: #e74c3c;
  border-color: #e74c3c;
}
.table-btn.danger:hover {
  background: #e74c3c;
  color: #fff;
}
.table-btn.small {
  padding: 2px 8px;
  font-size: 12px;
  margin-left: 8px;
}

.drawer-mask {
  position: fixed;
  top: 0; right: 0; bottom: 0; left: 0;
  background: rgba(0,0,0,0.5);
  z-index: 999;
  display: flex;
  justify-content: flex-end;
}
.drawer {
  width: 500px;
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
.drawer-close:hover {
  color: #333;
}
.drawer-body {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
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
.form-item input,
.form-item textarea,
.form-item select {
  padding: 8px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  font-size: 15px;
  font-family: inherit;
}
.form-item textarea {
  resize: vertical;
}
.volume-select,
.image-select {
  width: 100%;
}
.error-message {
  color: #e74c3c;
  margin-top: 10px;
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
.drawer-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
.drawer-btn.primary {
  background: #2c3e66;
  color: #fff;
}
.drawer-btn:hover:not(:disabled) {
  background: #3a5ea7;
  color: #fff;
}

.info-item {
  margin-bottom: 16px;
}
.info-item label {
  color: #666;
  margin-right: 8px;
  font-weight: 500;
}
.info-item span {
  color: #333;
}
.volume-list {
  margin-top: 8px;
}
.volume-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: #f5f6fa;
  border-radius: 4px;
  margin-bottom: 8px;
}
.volume-item:last-child {
  margin-bottom: 0;
}

/* 状态样式 */
.status-creating {
  color: #409eff;
  font-weight: 500;
}
.status-running {
  color: #67c23a;
  font-weight: 500;
}
.status-stopped {
  color: #909399;
  font-weight: 500;
}
.status-error {
  color: #f56c6c;
  font-weight: 500;
}
.status-deleting {
  color: #e6a23c;
  font-weight: 500;
}
.status-unknown {
  color: #909399;
}
</style>
