<template>
    <div class="master-manage">
      <div class="page-title-bar">
        <span class="page-title">母盘管理</span>
      </div>
  
      <div class="action-group">
        <button class="action-btn" @click="refreshMasterList">刷新</button>
      </div>
  
      <table class="mirror-table">
        <thead>
          <tr>
            <th>母盘名称</th>
            <th>母盘大小</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="masterDiskList.length === 0">
            <td colspan="3" style="text-align: center;">暂无数据</td>
          </tr>
          <template v-else>
            <tr v-for="master in masterDiskList" :key="master.templateId || master.name">
              <td>{{ master.name }}</td>
              <td>{{ master.masterDiskSize ? master.masterDiskSize + ' GB' : formatSize(master.file_size) }}</td>
              <td>
                <button class="table-btn primary" @click="openExportImageDrawer(master)">导出镜像文件</button>
                <button class="table-btn danger" @click="handleDeleteMaster(master)">删除</button>
              </td>
            </tr>
          </template>
        </tbody>
      </table>
  
      <!-- 从母盘创建镜像抽屉 -->
      <div v-if="showExportImageDrawer" class="drawer-mask">
        <div class="drawer">
          <div class="drawer-header">
            <span>从母盘创建镜像</span>
            <span class="drawer-close" @click="closeExportImageDrawer">×</span>
          </div>
          <div class="drawer-body">
            <div class="form-item">
              <label>母盘模板ID</label>
              <input v-model="exportImageForm.templateId" placeholder="母盘模板ID" readonly />
            </div>
            <div class="form-item">
              <label>母盘名称</label>
              <input v-model="exportImageForm.deviceName" placeholder="例如：ImgUbuntu2204" readonly />
            </div>
            <div class="form-item">
              <label>镜像文件名</label>
              <input v-model="exportImageForm.imageFileName" placeholder="例如：ImgUbuntu2204.img" />
            </div>
            <div v-if="exportImageError" class="error-message">{{ exportImageError }}</div>
          </div>
          <div class="drawer-footer">
            <button class="drawer-btn" @click="closeExportImageDrawer">取消</button>
            <button class="drawer-btn primary" @click="handleExportImage">确定</button>
          </div>
        </div>
      </div>
    </div>
  </template>
  
  <script>
  import { ref, onMounted } from 'vue'
  import { ElMessage, ElMessageBox } from 'element-plus'
  import { 
    getMasterDiskList,
    createImageFromMasterDisk,
    deleteMasterDisk
  } from '@/api/mirrorApi'
  
  export default {
    name: 'MasterDiskManagement',
    setup() {
      const masterDiskList = ref([])
      const showExportImageDrawer = ref(false)
      const exportImageForm = ref({
        templateId: '',
        deviceName: '',
        imageFileName: ''
      })
      const exportImageError = ref('')
  
      const getMasterList = async () => {
        try {
          const res = await getMasterDiskList()
          const raw = res?.data ?? []
          masterDiskList.value = Array.isArray(raw) ? raw.map(item => {
            const templateId = item.templateId ?? item.id ?? item._id ?? item.imageId ?? ''
            return {
              id: templateId,
              templateId,
              imageId: item.imageId ?? templateId,
              name: item.name ?? '',
              file_size: item.fileSize ?? item.size ?? 0,
              masterDiskSize: item.masterDiskSize,
              volumeName: item.volumeName || item.name // 用于导出文件名
            }
          }) : []
        } catch (error) {
          ElMessage.error('获取母盘列表失败')
          console.error(error)
        }
      }
  
      const refreshMasterList = () => {
        getMasterList()
      }
  
      const openExportImageDrawer = (master) => {
        const templateId = master.templateId ?? master.id ?? master.imageId ?? master._id
        const masterName = master.name ?? ''
        const volumeName = master.volumeName || masterName
        const size = master.masterDiskSize || '0'
        
        if (!templateId) {
          ElMessage.error('无效的母盘模板ID')
          return
        }

        exportImageForm.value = {
          templateId,
          deviceName: masterName,
          imageFileName: `${volumeName}(${size}GB).img`
        }
        exportImageError.value = ''
        showExportImageDrawer.value = true
      }
  
      const closeExportImageDrawer = () => {
        showExportImageDrawer.value = false
        exportImageForm.value = { templateId: '', deviceName: '', imageFileName: '' }
        exportImageError.value = ''
      }
  
      const handleExportImage = async () => {
        const templateId = exportImageForm.value.templateId
        const masterName = exportImageForm.value.deviceName
        let fileName = (exportImageForm.value.imageFileName || '').trim()

        if (!templateId) {
          exportImageError.value = '无效的母盘模板ID'
          return
        }

        exportImageError.value = ''

        try {
          // 前端校验：文件名不能为空，仅允许安全字符，且以 .img 结尾
          if (!fileName) {
            exportImageError.value = '镜像文件名不能为空'
            return
          }
          const baseName = fileName.endsWith('.img') ? fileName.slice(0, -4) : fileName
          const safePattern = /^[a-zA-Z0-9._-]+$/
          if (!safePattern.test(baseName)) {
            exportImageError.value = '镜像文件名仅允许字母、数字、点、下划线和中划线'
            return
          }
          if (!fileName.endsWith('.img')) {
            fileName = baseName + '.img'
            exportImageForm.value.imageFileName = fileName
          }

          await ElMessageBox.confirm(
            `确定要从母盘 "${masterName}" 创建镜像文件吗？`,
            '提示',
            { type: 'warning' }
          )

          await createImageFromMasterDisk(templateId, fileName)
          
          ElMessage.success('创建镜像文件成功')
          closeExportImageDrawer()
          // 注意：这里只刷新母盘列表；如需刷新镜像列表，需跳转或通知
        } catch (error) {
          if (error !== 'cancel') {
            exportImageError.value = error?.response?.data?.msg || error?.message || '创建镜像文件失败'
            ElMessage.error(exportImageError.value)
            console.error(error)
          }
        }
      }
  
      const handleDeleteMaster = async (master) => {
        const templateId = master.templateId ?? master.id ?? master.imageId ?? master._id
        const masterName = master.name ?? ''
        
        if (!templateId) {
          ElMessage.error('无效的母盘模板ID')
          return
        }

        try {
          await ElMessageBox.confirm(
            `确定要删除母盘 "${masterName}" 吗？`,
            '提示',
            { type: 'warning' }
          )

          await deleteMasterDisk(templateId)
          ElMessage.success('删除成功')
          getMasterList()
        } catch (error) {
          if (error !== 'cancel') {
            ElMessage.error('删除失败')
            console.error(error)
          }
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
        getMasterList()
      })
  
      return {
        masterDiskList,
        showExportImageDrawer,
        exportImageForm,
        exportImageError,
        refreshMasterList,
        openExportImageDrawer,
        closeExportImageDrawer,
        handleExportImage,
        handleDeleteMaster,
        formatSize
      }
    }
  }
  </script>
  
  <style scoped>
  /* 复用 MirrorFileManagement 的样式 */
  .master-manage {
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
    border-color: #e74c3c;
    color: #e74c3c;
  }
  .table-btn.danger:hover {
    background: #e74c3c;
    color: #fff;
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
  .drawer-btn.primary {
    background: #2c3e66;
    color: #fff;
  }
  .drawer-btn:hover:not(:disabled) {
    background: #3a5ea7;
    color: #fff;
  }
  </style>
