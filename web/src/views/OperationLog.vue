<template>
  <div class="operation-log">
    <div class="page-title-bar">
      <span class="page-title">操作日志</span>
    </div>
    <div class="action-group">
      <button class="action-btn" @click="showCleanDialog">
        清理过期日志
      </button>
      <button class="action-btn" @click="batchDelete" :disabled="selectedLogs.length === 0">
        批量删除
      </button>
    </div>

    <!-- 搜索条件 -->
    <div class="search-form">
      <el-form :model="searchForm" inline>
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="操作类型" style="width: 15%;">
          <el-select 
            v-model="searchForm.operationType" 
            placeholder="请选择操作类型" 
            clearable
            class="operation-type-select"
          >
            <el-option 
              v-for="option in operationTypeOptions"
              :key="option.value"
              :label="option.label"
              :value="option.value"
            >
              <span class="option-content">
                <i :class="option.icon"></i>
                <span>{{ option.label }}</span>
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="操作模块">
          <el-input v-model="searchForm.operationModule" placeholder="请输入操作模块" clearable />
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchLogs">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 日志表格 -->
    <table class="operation-table">
      <thead>
        <tr>
          <th><input type="checkbox" :checked="isAllChecked" :indeterminate="isIndeterminate" @change="toggleAll" /></th>
          <th>日志ID</th>
          <th>用户名</th>
          <th>操作类型</th>
          <th>操作模块</th>
          <th>操作描述</th>
          <th>IP地址</th>
          <th>操作时间</th>
          <th>状态</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="logList.length === 0">
          <td colspan="10" style="text-align: center;">暂无数据</td>
        </tr>
        <tr v-for="log in logList" :key="log.logId">
          <td>
            <input type="checkbox" :checked="selectedLogs.includes(log)" @change="toggleOne(log)" />
          </td>
          <td>{{ log.logId }}</td>
          <td>{{ log.username }}</td>
          <td>
            <span class="operation-type-tag" :class="getOperationTypeClass(log.operationType)">
              {{ getOperationTypeName(log.operationType) }}
            </span>
          </td>
          <td>{{ log.operationModule }}</td>
          <td :title="log.operationDesc">{{ log.operationDesc }}</td>
          <td>{{ log.ipAddress }}</td>
          <td>{{ log.operationTime }}</td>
          <td>
            <span class="status-tag" :class="log.status === 1 ? 'success' : 'danger'">
              {{ log.status === 1 ? '成功' : '失败' }}
            </span>
          </td>
          <td>
            <button class="table-btn" @click="viewDetail(log)">详情</button>
            <button class="table-btn" @click="deleteLog(log.logId)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>

    <!-- 自定义分页 -->
    <div class="custom-pagination">
      <div class="pagination-info">
        <span>共 {{ pagination.total }} 条记录</span>
        <div class="page-size-selector">
          <span>每页显示</span>
          <select v-model="pagination.size" @change="handleSizeChange">
            <option value="10">10</option>
            <option value="20">20</option>
            <option value="50">50</option>
            <option value="100">100</option>
          </select>
          <span>条</span>
        </div>
      </div>
      
      <div class="pagination-controls">
        <button 
          class="pagination-btn" 
          :disabled="pagination.current <= 1"
          @click="handleCurrentChange(pagination.current - 1)"
        >
          上一页
        </button>
        
        <div class="page-numbers">
          <button 
            v-for="page in getPageNumbers()"
            :key="page"
            class="page-btn"
            :class="{ active: page === pagination.current, ellipsis: page === '...' }"
            :disabled="page === '...'"
            @click="page !== '...' && handleCurrentChange(page)"
          >
            {{ page }}
          </button>
        </div>
        
        <button 
          class="pagination-btn" 
          :disabled="pagination.current >= pagination.pages"
          @click="handleCurrentChange(pagination.current + 1)"
        >
          下一页
        </button>
        
        <div class="page-jumper">
          <span>跳至</span>
          <input 
            type="number" 
            v-model.number="jumpPage"
            :min="1"
            :max="pagination.pages"
            @keyup.enter="handleJumpPage"
          >
          <span>页</span>
          <button class="jump-btn" @click="handleJumpPage">确定</button>
        </div>
      </div>
    </div>

    <!-- 清理过期日志对话框 -->
    <el-dialog v-model="cleanDialogVisible" title="清理过期日志" width="400px">
      <el-form :model="cleanForm" label-width="120px">
        <el-form-item label="保留天数">
          <el-input-number
            v-model="cleanForm.retentionDays"
            :min="1"
            :max="365"
            placeholder="请输入保留天数"
          />
          <div style="font-size: 12px; color: #999; margin-top: 5px;">
            将删除 {{ cleanForm.retentionDays }} 天前的所有日志
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="cleanDialogVisible = false">取消</el-button>
        <el-button type="danger" @click="confirmCleanLogs">确认清理</el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="操作日志详情" width="60%" :close-on-click-modal="false">
      <div v-if="currentLog">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="日志ID">{{ currentLog.logId }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ currentLog.username }}</el-descriptions-item>
          <el-descriptions-item label="操作类型">
            <el-tag :type="getOperationTypeColor(currentLog.operationType)">
              {{ getOperationTypeName(currentLog.operationType) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="操作模块">{{ currentLog.operationModule }}</el-descriptions-item>
          <el-descriptions-item label="操作描述" :span="2">{{ currentLog.operationDesc }}</el-descriptions-item>
          <el-descriptions-item label="IP地址">{{ currentLog.ipAddress }}</el-descriptions-item>
          <el-descriptions-item label="操作时间">{{ currentLog.operationTime }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="currentLog.status === 1 ? 'success' : 'danger'">
              {{ currentLog.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
        
        <div v-if="currentLog.operationParams" style="margin-top: 20px;">
          <h4>请求参数：</h4>
          <el-input
            type="textarea"
            :rows="4"
            :value="currentLog.operationParams"
            readonly
          />
        </div>
        
        <div v-if="currentLog.operationResult" style="margin-top: 20px;">
          <h4>操作结果：</h4>
          <el-input
            type="textarea"
            :rows="4"
            :value="currentLog.operationResult"
            readonly
          />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getOperationLogs,
  getOperationLogDetail,
  deleteOperationLog,
  batchDeleteOperationLogs,
  cleanExpiredLogs
} from '../api/operationLogApi'

export default {
  name: 'OperationLog',
  setup() {
    const loading = ref(false)
    const logList = ref([])
    const selectedLogs = ref([])
    const detailVisible = ref(false)
    const currentLog = ref(null)
    const dateRange = ref([])
    const cleanDialogVisible = ref(false)
    const cleanForm = reactive({
      retentionDays: 30
    })

    const searchForm = reactive({
      username: '',
      operationType: '',
      operationModule: ''
    })

    const pagination = reactive({
      current: 1,
      size: 10,
      total: 0,
      pages: 0
    })
    
    const jumpPage = ref(1)

    // 计算属性
    const isAllChecked = computed(() => {
      return logList.value.length > 0 && selectedLogs.value.length === logList.value.length
    })
    
    const isIndeterminate = computed(() => {
      return selectedLogs.value.length > 0 && selectedLogs.value.length < logList.value.length
    })

    // 操作类型选项
    const operationTypeOptions = ref([
      { label: '新增', value: 'CREATE', icon: 'el-icon-plus' },
      { label: '修改', value: 'UPDATE', icon: 'el-icon-edit' },
      { label: '删除', value: 'DELETE', icon: 'el-icon-delete' },
      { label: '登录', value: 'LOGIN', icon: 'el-icon-user' },
      { label: '登出', value: 'LOGOUT', icon: 'el-icon-logout' },
      { label: '注册', value: 'REGISTER', icon: 'el-icon-key' }
    ])

    // 获取操作日志列表
    const fetchLogs = async () => {
      loading.value = true
      try {
        const params = {
          pageNum: pagination.current,
          pageSize: pagination.size,
          ...searchForm
        }
        
        if (dateRange.value && dateRange.value.length === 2) {
          params.startTime = dateRange.value[0]
          params.endTime = dateRange.value[1]
        }

        const response = await getOperationLogs(params)
        if (response.code === 200) {
          logList.value = response.data.records
          pagination.total = response.data.total
          pagination.current = response.data.current
          pagination.size = response.data.size
          pagination.pages = response.data.pages
        }
      } catch (error) {
        ElMessage.error('获取操作日志失败')
      } finally {
        loading.value = false
      }
    }

    // 搜索日志
    const searchLogs = () => {
      pagination.current = 1
      fetchLogs()
    }

    // 重置搜索
    const resetSearch = () => {
      Object.keys(searchForm).forEach(key => {
        searchForm[key] = ''
      })
      dateRange.value = []
      pagination.current = 1
      fetchLogs()
    }

    // 查看详情
    const viewDetail = async (row) => {
      try {
        const response = await getOperationLogDetail(row.logId)
        if (response.code === 200) {
          currentLog.value = response.data
          detailVisible.value = true
        }
      } catch (error) {
        ElMessage.error('获取日志详情失败')
      }
    }

    // 删除日志
    const deleteLog = async (logId) => {
      try {
        await ElMessageBox.confirm('确定要删除这条操作日志吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const response = await deleteOperationLog(logId)
        if (response.code === 200) {
          ElMessage.success('删除成功')
          fetchLogs()
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    }

    // 批量删除
    const batchDelete = async () => {
      if (selectedLogs.value.length === 0) {
        ElMessage.warning('请选择要删除的日志')
        return
      }
      
      try {
        await ElMessageBox.confirm(`确定要删除选中的 ${selectedLogs.value.length} 条操作日志吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const logIds = selectedLogs.value.map(log => log.logId)
        const response = await batchDeleteOperationLogs(logIds)
        if (response.code === 200) {
          ElMessage.success('批量删除成功')
          selectedLogs.value = []
          fetchLogs()
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('批量删除失败')
        }
      }
    }

    // 显示清理对话框
    const showCleanDialog = () => {
      cleanDialogVisible.value = true
    }

    // 确认清理过期日志
    const confirmCleanLogs = async () => {
      try {
        const response = await cleanExpiredLogs(cleanForm.retentionDays)
        if (response.code === 200) {
          ElMessage.success('清理过期日志成功')
          cleanDialogVisible.value = false
          fetchLogs()
        } else {
          ElMessage.error(response.msg || '清理过期日志失败')
        }
      } catch (error) {
        ElMessage.error('清理过期日志失败')
      }
    }

    // 表格选择变化
    const handleSelectionChange = (selection) => {
      selectedLogs.value = selection
    }

    // 全选/取消全选
    const toggleAll = (e) => {
      if (e.target.checked) {
        selectedLogs.value = [...logList.value]
      } else {
        selectedLogs.value = []
      }
    }

    // 选择单个
    const toggleOne = (log) => {
      const index = selectedLogs.value.indexOf(log)
      if (index === -1) {
        selectedLogs.value.push(log)
      } else {
        selectedLogs.value.splice(index, 1)
      }
    }

    // 分页大小变化
    const handleSizeChange = () => {
      pagination.current = 1
      fetchLogs()
    }

    // 当前页变化
    const handleCurrentChange = (current) => {
      if (current >= 1 && current <= pagination.pages) {
        pagination.current = current
        fetchLogs()
      }
    }
    
    // 页面跳转
    const handleJumpPage = () => {
      if (jumpPage.value >= 1 && jumpPage.value <= pagination.pages) {
        handleCurrentChange(jumpPage.value)
      }
    }
    
    // 获取页码数组
    const getPageNumbers = () => {
      const pages = []
      const total = pagination.pages
      const current = pagination.current
      
      if (total <= 7) {
        // 总页数小于等于7，显示所有页码
        for (let i = 1; i <= total; i++) {
          pages.push(i)
        }
      } else {
        // 总页数大于7，显示省略号
        if (current <= 4) {
          // 当前页在前面
          for (let i = 1; i <= 5; i++) {
            pages.push(i)
          }
          pages.push('...')
          pages.push(total)
        } else if (current >= total - 3) {
          // 当前页在后面
          pages.push(1)
          pages.push('...')
          for (let i = total - 4; i <= total; i++) {
            pages.push(i)
          }
        } else {
          // 当前页在中间
          pages.push(1)
          pages.push('...')
          for (let i = current - 1; i <= current + 1; i++) {
            pages.push(i)
          }
          pages.push('...')
          pages.push(total)
        }
      }
      
      return pages
    }

    // 获取操作类型颜色
    const getOperationTypeColor = (type) => {
      const colorMap = {
        'QUERY': '',
        'CREATE': 'success',
        'UPDATE': 'warning',
        'DELETE': 'danger',
      }
      return colorMap[type] || ''
    }

    // 获取操作类型名称
    const getOperationTypeName = (type) => {
      const nameMap = {
        'QUERY': '查询',
        'CREATE': '新增',
        'UPDATE': '修改',
        'DELETE': '删除',
        'LOGIN': '登录',
        'LOGOUT': '登出',
        'REGISTER': '注册'
      }
      return nameMap[type] || type
    }

    // 获取操作类型样式类名
    const getOperationTypeClass = (type) => {
      const classMap = {
        'QUERY': 'query',
        'CREATE': 'create',
        'UPDATE': 'update',
        'DELETE': 'delete',
        'LOGIN': 'login',
        'LOGOUT': 'logout',
        'REGISTER': 'register'
      }
      return classMap[type] || 'query'
    }

    onMounted(() => {
      fetchLogs()
    })

    return {
      loading,
      logList,
      selectedLogs,
      detailVisible,
      currentLog,
      dateRange,
      cleanDialogVisible,
      cleanForm,
      searchForm,
      pagination,
      jumpPage,
      isAllChecked,
      isIndeterminate,
      fetchLogs,
      searchLogs,
      resetSearch,
      viewDetail,
      deleteLog,
      batchDelete,
      showCleanDialog,
      confirmCleanLogs,
      handleSelectionChange,
      toggleAll,
      toggleOne,
      handleSizeChange,
      handleCurrentChange,
      handleJumpPage,
      getPageNumbers,
      getOperationTypeColor,
      getOperationTypeName,
      getOperationTypeClass,
      operationTypeOptions
    }
  }
}
</script>

<style scoped>
.operation-log {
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

.action-btn:disabled {
  background: #c0c4cc;
  cursor: not-allowed;
}

.search-form {
  background: #fff;
  padding: 16px 24px;
  border-radius: 0;
  margin-bottom: 0;
}

/* 表格样式 */
.operation-table {
  width: 100%;
  background: #fff;
  border-radius: 0 0 8px 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
  border-collapse: collapse;
  margin-top: 0;
}

.operation-table th, .operation-table td {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  text-align: left;
  font-size: 15px;
}

.operation-table th {
  background: #f5f6fa;
  color: #2c3e66;
  font-weight: 600;
}

.operation-table tr:last-child td {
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

.operation-type-tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.operation-type-tag.query {
  background: #f4f4f5;
  color: #909399;
}

.operation-type-tag.create {
  background: #f0f9ff;
  color: #67c23a;
}

.operation-type-tag.update {
  background: #fdf6ec;
  color: #e6a23c;
}

.operation-type-tag.delete {
  background: #fef0f0;
  color: #f56c6c;
}

.operation-type-tag.login {
  background: #f0f9ff;
  color: #409eff;
}

.operation-type-tag.logout {
  background: #f4f4f5;
  color: #909399;
}

.operation-type-tag.register {
  background: #f0f9ff;
  color: #409eff;
}

.status-tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.status-tag.success {
  background: #f0f9ff;
  color: #67c23a;
}

.status-tag.danger {
  background: #fef0f0;
  color: #f56c6c;
}

/* 自定义分页样式 */
.custom-pagination {
  margin-top: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
  background: #fff;
  padding: 16px 24px;
  border-radius: 0 0 8px 8px;
}

.pagination-info {
  display: flex;
  align-items: center;
  gap: 20px;
  color: #606266;
  font-size: 14px;
}

.page-size-selector {
  display: flex;
  align-items: center;
  gap: 8px;
}

.page-size-selector select {
  padding: 4px 8px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background: white;
  color: #606266;
  font-size: 14px;
  outline: none;
}

.page-size-selector select:focus {
  border-color: #2c3e66;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pagination-btn {
  padding: 8px 12px;
  border: 1px solid #2c3e66;
  border-radius: 4px;
  background: white;
  color: #2c3e66;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.pagination-btn:hover:not(:disabled) {
  background: #2c3e66;
  color: #fff;
}

.pagination-btn:disabled {
  background: #f5f7fa;
  color: #c0c4cc;
  cursor: not-allowed;
  border-color: #dcdfe6;
}

.page-numbers {
  display: flex;
  gap: 4px;
}

.page-btn {
  min-width: 32px;
  height: 32px;
  padding: 0 8px;
  border: 1px solid #2c3e66;
  border-radius: 4px;
  background: white;
  color: #2c3e66;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.page-btn:hover:not(:disabled):not(.ellipsis) {
  background: #2c3e66;
  color: #fff;
}

.page-btn.active {
  background: #2c3e66;
  border-color: #2c3e66;
  color: white;
}

.page-btn.ellipsis {
  border: none;
  background: transparent;
  cursor: default;
  color: #909399;
}

.page-btn:disabled {
  cursor: not-allowed;
}

.page-jumper {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
  font-size: 14px;
}

.page-jumper input {
  width: 50px;
  padding: 4px 8px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  text-align: center;
  font-size: 14px;
  outline: none;
}

.page-jumper input:focus {
  border-color: #2c3e66;
}

.jump-btn {
  padding: 4px 8px;
  border: 1px solid #2c3e66;
  border-radius: 4px;
  background: white;
  color: #2c3e66;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.jump-btn:hover {
  background: #2c3e66;
  color: #fff;
}

/* 操作类型下拉框样式 */
.operation-type-select {
  width: 160px;
}

.operation-type-select .el-input__inner {
  font-weight: 500;
}

.option-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.option-content i {
  font-size: 14px;
  width: 16px;
  text-align: center;
}

.option-content i.el-icon-search {
  color: #909399;
}

.option-content i.el-icon-plus {
  color: #67c23a;
}

.option-content i.el-icon-edit {
  color: #e6a23c;
}

.option-content i.el-icon-delete {
  color: #f56c6c;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .custom-pagination {
    flex-direction: column;
    align-items: stretch;
  }
  
  .pagination-controls {
    justify-content: center;
    flex-wrap: wrap;
  }
  
  .page-jumper {
    justify-content: center;
  }
}
</style>