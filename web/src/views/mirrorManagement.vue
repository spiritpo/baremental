<!-- src/views/MirrorFileManagement.vue -->
<template>
  <div class="mirror-manage">
    <div class="page-title-bar">
      <span class="page-title">镜像文件管理</span>
    </div>

    <div class="action-group">
      <button class="action-btn" @click="openUploadDrawer">上传镜像</button>
      <button class="action-btn" @click="refreshMirrorList">刷新</button>
    </div>

    <table class="mirror-table">
      <thead>
        <tr>
          <th>镜像文件名</th>
          <th>描述</th>
          <th>大小</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="mirrorList.length === 0">
          <td colspan="4" style="text-align: center;">暂无数据</td>
        </tr>
        <template v-else>
          <tr v-for="mirror in mirrorList" :key="mirror.imageId || mirror.id || mirror.name">
            <td>{{ mirror.name }}</td>
            <td>{{ mirror.description || '-' }}</td>
            <td>{{ formatSize(mirror.fileSize) }}</td>
            <td>
              <button class="table-btn" @click="openInfoDrawer(mirror)">详情</button>
              <button class="table-btn" @click="openEditDrawer(mirror)">编辑</button>
              <button class="table-btn" @click="handlePrepareAndDownload(mirror)">下载</button>
              <button class="table-btn danger"
                :disabled="deletingId === (mirror.imageId || mirror.id)"
                @click="handleDelete(mirror)">
                {{ deletingId === (mirror.imageId || mirror.id) ? '删除中...' : '删除' }}
              </button>
            </td>
          </tr>
        </template>
      </tbody>
    </table>

    <!-- 镜像详情抽屉 -->
    <div v-if="showInfoDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>镜像详情</span>
          <span class="drawer-close" @click="closeInfoDrawer">×</span>
        </div>
        <div class="drawer-body">
          <div class="info-item">
            <label>ID：</label>
            <span>{{ currentInfo?.imageId || '-' }}</span>
          </div>
          <div class="info-item">
            <label>名称：</label>
            <span>{{ currentInfo?.name || '-' }}</span>
          </div>
          <div class="info-item">
            <label>描述：</label>
            <span>{{ currentInfo?.description || '-' }}</span>
          </div>
          <div class="info-item">
            <label>文件名：</label>
            <span>{{ currentInfo?.fileName || '-' }}</span>
          </div>
          <div class="info-item">
            <label>文件大小：</label>
            <span>{{ formatSize(currentInfo?.fileSize || 0) }}</span>
          </div>
          <div class="info-item">
            <label>文件类型：</label>
            <span>{{ currentInfo?.fileType || '-' }}</span>
          </div>
          <div class="info-item">
            <label>创建时间：</label>
            <span>{{ currentInfo?.createTime || '-' }}</span>
          </div>
          <div class="info-item">
            <label>更新时间：</label>
            <span>{{ currentInfo?.updateTime || '-' }}</span>
          </div>
          <div class="info-item">
            <label>路径：</label>
            <span>{{ currentInfo?.filePath || '-' }}</span>
          </div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="closeInfoDrawer">关闭</button>
        </div>
      </div>
    </div>

    <!-- 上传镜像抽屉 -->
    <div v-if="showUploadDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>上传镜像</span>
          <span class="drawer-close" @click="closeUploadDrawer">×</span>
        </div>
        <div class="drawer-body">
          <div class="form-item">
            <label>选择镜像文件（仅 .img）</label>
            <input 
              type="file" 
              ref="fileInput"
              @change="handleFileSelect" 
              accept=".img"
            />
            <div v-if="selectedFile" class="file-info">
              <span>已选择: {{ selectedFile.name }}</span>
              <span>大小: {{ formatSize(selectedFile.size) }}</span>
            </div>
          </div>
          <div class="form-item">
            <label>卷名称</label>
            <input type="text" v-model="uploadMeta.volumeName" placeholder="请输入LUN名称" />
          </div>
          <div class="form-item">
            <label>存储集群</label>
            <div class="device-path-input">
              <span class="path-prefix">/dev/</span>
              <select v-model="uploadMeta.storageClusterName" class="device-select">
                <option value="">请选择设备</option>
                <option v-for="device in deviceOptions" :key="device" :value="device">
                  {{ device }}
                </option>
              </select>
            </div>
          </div>
          <div class="form-item">
            <label>容量(GB)</label>
            <input type="number" v-model="uploadMeta.capacity" min="1" placeholder="请输入容量，最小1GB" />
          </div>
          <div class="form-item">
            <label>创建节点数</label>
            <input type="number" v-model="uploadMeta.createNodeCount" min="1" :max="manageNodeCount" />
            <span class="form-hint">（裸金属管理节点数量：{{ manageNodeCount }}）</span>
          </div>
          <div class="form-item">
            <label>镜像名称</label>
            <input 
              type="text" 
              v-model="uploadMeta.name" 
              placeholder="默认使用文件名" 
            />
          </div>
          <div class="form-item">
            <label>镜像描述</label>
            <input v-model="uploadMeta.description" placeholder="请输入镜像描述" />
          </div>
          <div v-if="uploadError" class="error-message">{{ uploadError }}</div>
          <div v-if="uploadProgress > 0 && uploadProgress < 100" class="upload-progress">
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: uploadProgress + '%' }"></div>
            </div>
            <span class="progress-text">{{ uploadProgress }}%</span>
          </div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="closeUploadDrawer" :disabled="uploading">取消</button>
          <button class="drawer-btn primary" @click="handleUpload" :disabled="!selectedFile || uploading">
            {{ uploading ? '上传中...' : '确定' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 编辑镜像抽屉 -->
    <div v-if="showEditDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>编辑镜像</span>
          <span class="drawer-close" @click="closeEditDrawer">×</span>
        </div>
        <div class="drawer-body">
          <div class="form-item">
            <label>镜像文件名称</label>
            <!-- 名称仅展示，不允许编辑 -->
            <input v-model="editMeta.name" placeholder="镜像文件名称不可修改" readonly />
          </div>
          <div class="form-item">
            <label>镜像描述</label>
            <input v-model="editMeta.description" placeholder="请输入镜像描述" />
          </div>
          <div v-if="editError" class="error-message">{{ editError }}</div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="closeEditDrawer" :disabled="editing">取消</button>
          <button class="drawer-btn primary" @click="handleEdit" :disabled="!editMeta.name || editing">
            {{ editing ? '保存中...' : '确定' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 下载进度弹窗 -->
    <div v-if="showDownloadProgress" class="download-progress-modal">
      <div class="download-progress-content">
        <div class="download-progress-header">
          <span>下载镜像</span>
          <span class="drawer-close" @click="cancelDownload">×</span>
        </div>
        <div class="download-progress-body">
          <div class="download-info">
            <div class="download-item">
              <span class="download-label">镜像文件名称：</span>
              <span class="download-value">{{ downloadingImage?.name || '-' }}</span>
            </div>
            <div class="download-item">
              <span class="download-label">文件大小：</span>
              <span class="download-value">{{ downloadingImage ? formatSize(downloadingImage.fileSize) : '-' }}</span>
            </div>
          </div>
          <div class="download-progress-wrapper">
            <div class="progress-bar">
              <div class="progress-fill" :style="{ width: downloadProgress + '%' }"></div>
            </div>
            <span class="progress-text">{{ downloadProgress }}%</span>
          </div>
          <div v-if="downloadProgress === 100" class="download-complete">
            <span>下载完成，文件正在保存...</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  uploadMirror,
  getAllImages,
  updataMirrorInfo,
  deleteMirror
} from '@/api/mirrorApi'
import { service } from '@/utils/request'
import { getImageById } from '@/api/mirrorApi'
import { getMapList } from '@/api/volumnApi'
import { getStorageClusterListApi } from '@/api/storageClustersApi'
import { getStorageNodeListApi, getManageNodeListApi } from '@/api/nodeApi'
import { validatePositiveInteger } from '@/utils/validators'

const VALID_IMAGE_EXTENSIONS = ['.img']

export default {
  name: 'MirrorFileManagement',
  setup() {
    const mirrorList = ref([])
    const showUploadDrawer = ref(false)
    const selectedFile = ref(null)
    const uploadError = ref('')
    const uploadProgress = ref(0)
    const uploading = ref(false)
    const fileInput = ref(null)
    const uploadMeta = ref({ 
      name: '', 
      description: '', 
      volumeName: '',
      capacity: 100,
      storageClusterName: '',
      createNodeCount: 1
    })
    const volumeList = ref([])
    const loadingVolumes = ref(false)
    const deviceOptions = ref([])
    const manageNodeCount = ref(0)
    const storageClusters = ref([]) // Store full cluster objects to get ID
    
    // 编辑相关状态
    const showEditDrawer = ref(false)
    const editMeta = ref({ name: '', description: '' })
    const editing = ref(false)
    const editError = ref('')
    const currentEditImage = ref(null)
    const deletingId = ref(null)
    const showInfoDrawer = ref(false)
    const currentInfo = ref(null)
    
    // 下载相关状态
    const downloadProgress = ref(0)
    const downloading = ref(false)
    const downloadingImage = ref(null)
    const showDownloadProgress = ref(false)
    const downloadController = ref(null)

    // 获取镜像列表
    const getList = async () => {
      try {
        const res = await getAllImages()
        const raw = res?.data ?? res ?? []
        mirrorList.value = Array.isArray(raw) ? raw.map(img => ({
          imageId: img.imageId ?? img.id ?? img._id,
          name: img.name ?? img.fileName ?? '',
          description: img.description ?? '',
          filePath: img.filePath ?? '',
          fileName: img.fileName ?? '',
          fileSize: Number(img.fileSize ?? 0),
          fileType: img.fileType ?? '',
          status: img.status ?? '',
          createTime: img.createTime ?? '',
          updateTime: img.updateTime ?? '',
          userId: img.userId ?? ''
        })) : []
      } catch (error) {
        ElMessage.error('获取镜像列表失败')
        console.error(error)
      }
    }

    const refreshMirrorList = () => {
      getList()
    }

    // 获取卷列表
    const getVolumeList = async () => {
      loadingVolumes.value = true
      try {
        const res = await getMapList()
        const dataArr = Array.isArray(res?.data) ? res.data : []
        volumeList.value = dataArr.map(item => ({
          name: item?.lun?.name || ''
        })).filter(vol => vol.name)
      } catch (error) {
        console.error('获取卷列表失败:', error)
        // 不显示错误消息，因为这是可选字段
      } finally {
        loadingVolumes.value = false
      }
    }

    // 获取设备选项（从存储集群和存储节点获取名称）
    const getDeviceOptions = async () => {
      try {
        const deviceSet = new Set()
        storageClusters.value = []
        
        // 从存储集群获取名称
        try {
          const clusterRes = await getStorageClusterListApi()
          const clusterData = clusterRes?.data?.nodes ?? clusterRes?.data ?? []
          if (Array.isArray(clusterData)) {
            clusterData.forEach(cluster => {
              if (cluster.name) {
                deviceSet.add(cluster.name)
                // Store mapping for ID retrieval later
                storageClusters.value.push({
                    name: cluster.name,
                    id: cluster.id || cluster.clusterId || cluster.cluster_id // Try common ID fields
                })
              }
            })
          }
        } catch (error) {
          console.error('获取存储集群列表失败:', error)
        }
        
        // 从存储节点获取名称 (Note: Nodes might not be clusters, but reusing Volume.vue logic)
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

    const openUploadDrawer = async () => {
      selectedFile.value = null
      uploadError.value = ''
      uploadProgress.value = 0
      uploading.value = false
      if (fileInput.value) fileInput.value.value = ''
      
      // Get node count first
      const count = await getManageNodeCount()
      
      uploadMeta.value = { 
        name: '', 
        description: '', 
        volumeName: '',
        capacity: 100,
        storageClusterName: '',
        createNodeCount: count || 1
      }
      // 打开抽屉时获取设备选项
      await getDeviceOptions()
      showUploadDrawer.value = true
    }

    const closeUploadDrawer = () => {
      if (uploading.value) {
        ElMessage.warning('正在上传中，请稍候...')
        return
      }
      showUploadDrawer.value = false
      selectedFile.value = null
      uploadMeta.value = { name: '', description: '', volumeName: '' }
      uploadError.value = ''
      uploadProgress.value = 0
      if (fileInput.value) fileInput.value.value = ''
    }

    const isValidImageFile = (fileName) => {
      const lowerFileName = fileName.toLowerCase()
      return VALID_IMAGE_EXTENSIONS.some(ext => lowerFileName.endsWith(ext))
    }

    const handleFileSelect = (event) => {
      const file = event.target.files[0]
      uploadError.value = ''
      if (!file) {
        selectedFile.value = null
        return
      }
      if (!isValidImageFile(file.name)) {
        uploadError.value = `不支持的文件格式。仅支持: ${VALID_IMAGE_EXTENSIONS.join(', ')}`
        selectedFile.value = null
        if (fileInput.value) fileInput.value.value = ''
        return
      }
      selectedFile.value = file
    }

    const handleUpload = async () => {
      if (!selectedFile.value) {
        uploadError.value = '请选择镜像文件'
        return
      }
    
      const imageName = uploadMeta.value.name.trim() || 
                        selectedFile.value.name.replace(/\.[^.]*$/, '').trim()
    
      if (!imageName) {
        uploadError.value = '镜像文件名称不能为空'
        return
      }

      // Validate new fields
      if (!uploadMeta.value.volumeName || !uploadMeta.value.storageClusterName) {
        uploadError.value = '请填写卷名称和选择存储集群'
        return
      }
      
      const capacityResult = validatePositiveInteger(uploadMeta.value.capacity, 1)
      if (!capacityResult.valid) {
        uploadError.value = `容量：${capacityResult.message}`
        return
      }

      const nodeCountResult = validatePositiveInteger(uploadMeta.value.createNodeCount, 1)
      if (!nodeCountResult.valid) {
        uploadError.value = `节点数：${nodeCountResult.message}`
        return
      }
    
      uploadError.value = ''
      uploading.value = true
      uploadProgress.value = 0
    
      try {
      const formData = new FormData()
      formData.append('file', selectedFile.value)
      formData.append('name', imageName)
      formData.append('description', uploadMeta.value.description.trim() || '')
      formData.append('volumeName', uploadMeta.value.volumeName)
      formData.append('capacity', capacityResult.number)
      formData.append('createNodeCount', nodeCountResult.number)
      formData.append('storageClusterName', uploadMeta.value.storageClusterName)
      
      // Find storage cluster ID if available
      const cluster = storageClusters.value.find(c => c.name === uploadMeta.value.storageClusterName)
      if (cluster && cluster.id) {
          formData.append('storageClusterId', cluster.id)
      }

        await uploadMirror(formData, (progress) => {
          uploadProgress.value = progress
        })
      
        ElMessage.success('上传成功')
        uploading.value = false
        closeUploadDrawer()
        getList()
      } catch (error) {
        console.error('上传失败:', error)
        uploadError.value = error?.response?.data?.msg || error?.message || '上传失败，请重试'
        ElMessage.error(uploadError.value)
        uploading.value = false
      }
    }

    const handlePrepareAndDownload = async (image) => {
      try {
        const imgId = image.imageId ?? image.id
        if (!imgId) throw new Error('无效的镜像ID')
        
        // 初始化下载状态（使用XHR以携带令牌）
        downloading.value = true
        downloadingImage.value = image
        downloadProgress.value = 0
        showDownloadProgress.value = true
        downloadController.value = new AbortController()
        
        const res = await downloadImageById(imgId, (progress) => {
          downloadProgress.value = progress
        }, downloadController.value.signal)
        const blob = res.data || res
        
        // 解析文件名（优先后端响应头）
        const contentDisposition = res.headers['content-disposition'] || res.headers['Content-Disposition']
        let fileName = image.fileName || (image.name + '.img')
        if (contentDisposition) {
          const fileNameMatch = contentDisposition.match(/filename[^;=\n]*=((['"]).*?\2|[^;\n]*)/)
          if (fileNameMatch && fileNameMatch[1]) {
            fileName = decodeURIComponent(fileNameMatch[1].replace(/['"]/g, ''))
          }
        }
        
        // 保存到本地（支持文件选择器）
        if (window.showSaveFilePicker) {
          const handle = await window.showSaveFilePicker({
            suggestedName: fileName,
            types: [{ description: '镜像文件', accept: { 'application/octet-stream': ['.img'] } }]
          })
          const writable = await handle.createWritable()
          await writable.write(blob)
          await writable.close()
        } else {
          const url = window.URL.createObjectURL(blob)
          const link = document.createElement('a')
          link.href = url
          link.download = fileName
          document.body.appendChild(link)
          link.click()
          document.body.removeChild(link)
          window.URL.revokeObjectURL(url)
        }
        
        // 完成与复位
        downloadProgress.value = 100
        setTimeout(() => {
          showDownloadProgress.value = false
          downloading.value = false
          downloadingImage.value = null
          downloadProgress.value = 0
        }, 500)
        ElMessage.success('下载完成或已保存')
      } catch (error) {
        const errorMsg = error?.response?.data?.message || error?.response?.data?.msg || error?.message || '下载失败'
        ElMessage.error(errorMsg)
        showDownloadProgress.value = false
        downloading.value = false
        downloadingImage.value = null
        downloadProgress.value = 0
      }
    }
    
    const cancelDownload = () => {
      try {
        if (downloadController.value) {
          downloadController.value.abort()
        }
      } finally {
        showDownloadProgress.value = false
        downloading.value = false
        downloadingImage.value = null
        downloadProgress.value = 0
        downloadController.value = null
        ElMessage.success('已取消下载')
      }
    }

    // 打开编辑抽屉
    const openEditDrawer = (image) => {
      currentEditImage.value = image
      editMeta.value = {
        name: image.name || '',
        description: image.description || ''
      }
      editError.value = ''
      editing.value = false
      showEditDrawer.value = true
    }
    
    const openInfoDrawer = async (image) => {
      try {
        const imgId = image.imageId ?? image.id
        if (!imgId) {
          ElMessage.error('无效的镜像ID')
          return
        }
        const res = await getImageById(imgId)
        const data = res?.data ?? image
        currentInfo.value = {
          imageId: data.imageId ?? image.imageId ?? image.id ?? null,
          name: data.name ?? image.name ?? '',
          description: data.description ?? image.description ?? '',
          fileName: data.fileName ?? image.fileName ?? '',
          filePath: data.filePath ?? image.filePath ?? '',
          fileType: data.fileType ?? image.fileType ?? '',
          fileSize: Number(data.fileSize ?? image.fileSize ?? 0),
          createTime: data.createTime ?? image.createTime ?? '',
          updateTime: data.updateTime ?? image.updateTime ?? '',
          userId: data.userId ?? image.userId ?? ''
        }
        showInfoDrawer.value = true
      } catch (error) {
        console.error('获取镜像详情失败:', error)
        ElMessage.error(error?.response?.data?.msg || error?.message || '获取详情失败')
      }
    }
    
    const closeInfoDrawer = () => {
      showInfoDrawer.value = false
      currentInfo.value = null
    }

    // 关闭编辑抽屉
    const closeEditDrawer = () => {
      if (editing.value) {
        ElMessage.warning('正在保存中，请稍候...')
        return
      }
      showEditDrawer.value = false
      currentEditImage.value = null
      editMeta.value = { name: '', description: '' }
      editError.value = ''
    }

    // 处理编辑保存
    const handleEdit = async () => {
      if (!currentEditImage.value) {
        editError.value = '无效的镜像信息'
        return
      }

      // 名称不允许在前端修改，始终使用原始镜像文件名称
      const imageName = (currentEditImage.value.name || '').trim()
      if (!imageName) {
        editError.value = '镜像文件名称不能为空'
        return
      }

      const imgId = currentEditImage.value.imageId ?? currentEditImage.value.id
      if (!imgId) {
        editError.value = '无效的镜像ID'
        return
      }

      editError.value = ''
      editing.value = true

      try {
        await updataMirrorInfo({
          imageId: imgId,
          name: imageName,
          description: editMeta.value.description.trim() || ''
        })
        
        ElMessage.success('编辑成功')
        editing.value = false
        closeEditDrawer()
        getList()
      } catch (error) {
        console.error('编辑失败:', error)
        editError.value = error?.response?.data?.msg || error?.message || '编辑失败，请重试'
        ElMessage.error(editError.value)
      } finally {
        editing.value = false
      }
    }

    const handleDelete = async (image) => {
      const imgId = image.imageId ?? image.id
      if (!imgId) {
        ElMessage.error('无效的镜像ID')
        return
      }

      try {
        await ElMessageBox.confirm('确定要删除该镜像文件吗？删除后不可恢复。', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
      } catch (error) {
        return
      }

      deletingId.value = imgId
      try {
        await deleteMirror(imgId)
        ElMessage.success('删除成功')
        getList()
      } catch (error) {
        console.error('删除失败:', error)
        ElMessage.error(error?.response?.data?.msg || error?.message || '删除失败，请重试')
      } finally {
        deletingId.value = null
      }
    }

    const formatSize = (bytes) => {
      if (!bytes || bytes === 0) return '0 B'
      const k = 1024
      const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
      const i = Math.floor(Math.log(bytes) / Math.log(k))
      return (bytes / Math.pow(k, i)).toFixed(2) + ' ' + sizes[i]
    }

    onMounted(() => {
      getList()
    })

    return {
      mirrorList,
      showUploadDrawer,
      selectedFile,
      uploadError,
      uploadProgress,
      uploading,
      fileInput,
      uploadMeta,
      showEditDrawer,
      editMeta,
      editing,
      editError,
      refreshMirrorList,
      openUploadDrawer,
      closeUploadDrawer,
      handleFileSelect,
      handleUpload,
      handlePrepareAndDownload,
      openEditDrawer,
      closeEditDrawer,
      handleEdit,
      handleDelete,
      formatSize,
      deletingId,
      openInfoDrawer,
      closeInfoDrawer,
      showInfoDrawer,
      currentInfo,
      downloadProgress,
      downloading,
      downloadingImage,
      showDownloadProgress,
      cancelDownload,
      volumeList,
      loadingVolumes,
      deviceOptions,
      manageNodeCount
    }
  }
}
</script>

<style scoped>
.device-path-input {
  display: flex;
  align-items: center;
  border: 1px solid #ddd;
  border-radius: 4px;
  background: #fff;
}

.path-prefix {
  padding: 0 8px;
  background: #f5f7fa;
  color: #606266;
  border-right: 1px solid #ddd;
  line-height: 32px;
}

.device-select {
  flex: 1;
  border: none;
  outline: none;
  padding: 6px 10px;
  height: 32px;
}

.form-hint {
  font-size: 12px;
  color: #909399;
  margin-left: 8px;
}

.mirror-manage {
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
.mirror-table {
  width: 100%;
  background: #fff;
  border-radius: 0 0 8px 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
  border-collapse: collapse;
  margin-top: 0;
}
.mirror-table th, .mirror-table td {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  text-align: left;
  font-size: 15px;
}
.mirror-table th {
  background: #f5f6fa;
  color: #2c3e66;
  font-weight: 600;
}
.mirror-table tr:last-child td {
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
.table-btn:disabled,
.table-btn:disabled:hover {
  opacity: 0.6;
  cursor: not-allowed;
  background: #fff;
  color: #999;
  border-color: #ccc;
}

.drawer-mask {
  position: fixed;
  top: 0; right: 0; bottom: 0; left: 0;
  background: rgba(0,0,0,0.05);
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
  display: block;
  text-align: right;
  margin-top: -24px;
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
.form-item input {
  padding: 8px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  font-size: 15px;
}
.form-item input[readonly] {
  background: #f5f5f5;
  cursor: not-allowed;
}
.form-select {
  padding: 8px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  font-size: 15px;
  background: #fff;
  cursor: pointer;
  width: 100%;
}
.form-select:disabled {
  background: #f5f5f5;
  cursor: not-allowed;
}
.form-select option {
  padding: 8px;
}
.file-info {
  margin-top: 8px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  color: #666;
  font-size: 14px;
}
.error-message {
  color: #e74c3c;
  margin-top: 10px;
  font-size: 15px;
}
.upload-progress {
  margin-top: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
}
.progress-bar {
  flex: 1;
  height: 8px;
  background: #e0e0e0;
  border-radius: 4px;
  overflow: hidden;
}
.progress-fill {
  height: 100%;
  background: #4e8cff;
  transition: width 0.3s;
}
.progress-text {
  font-size: 14px;
  color: #666;
  min-width: 45px;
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

/* 下载进度弹窗样式 */
.download-progress-modal {
  position: fixed;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 1000;
  display: flex;
  justify-content: center;
  align-items: center;
  animation: fade-in 0.2s;
}
@keyframes fade-in {
  from { opacity: 0; }
  to { opacity: 1; }
}
.download-progress-content {
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.2);
  width: 400px;
  overflow: hidden;
  animation: slide-up 0.3s;
}
@keyframes slide-up {
  from {
    transform: translateY(20px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}
.download-progress-header {
  background: #2c3e66;
  color: #fff;
  padding: 16px 24px;
  font-size: 18px;
  font-weight: bold;
}
.download-progress-body {
  padding: 24px;
}
.download-info {
  margin-bottom: 20px;
}
.download-item {
  display: flex;
  margin-bottom: 12px;
  font-size: 15px;
}
.download-item:last-child {
  margin-bottom: 0;
}
.download-label {
  color: #666;
  min-width: 80px;
}
.download-value {
  color: #333;
  font-weight: 500;
}
.download-progress-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 12px;
}
.download-complete {
  text-align: center;
  color: #4e8cff;
  font-size: 14px;
  margin-top: 8px;
}

.info-item {
  margin-bottom: 16px;
}
.info-item label {
  color: #666;
  margin-right: 8px;
  font-weight: 500;
  min-width: 80px;
}
.info-item span {
  color: #333;
}
</style>

