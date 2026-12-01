<template>
  <div class="user-manage">
    <div class="page-title-bar">
      <span class="page-title">用户管理</span>
    </div>
    <div class="action-group">
      <button class="action-btn" @click="handleBatchDelete">批量删除</button>
      <button class="action-btn" @click="refreshList">刷新</button>
    </div>

    <!-- 搜索条件 -->
    <div class="search-form">
      <div class="search-row">
        <div class="search-item">
          <label>用户名</label>
          <input v-model="searchForm.username" placeholder="请输入用户名" class="search-input" />
        </div>
        <div class="search-item">
          <label>邮箱</label>
          <input v-model="searchForm.email" placeholder="请输入邮箱" class="search-input" />
        </div>
        <div class="search-item">
          <label>手机号</label>
          <input v-model="searchForm.phone" placeholder="请输入手机号" class="search-input" />
        </div>
        <div class="search-item">
          <label>状态</label>
          <select v-model="searchForm.status" class="search-select">
            <option value="">全部</option>
            <option value="1">启用</option>
            <option value="0">禁用</option>
          </select>
        </div>
        <div class="search-actions">
          <button class="search-btn" @click="searchUsers">搜索</button>
          <button class="reset-btn" @click="resetSearch">重置</button>
        </div>
      </div>
    </div>

    <table class="user-table">
      <thead>
        <tr>
          <th><input type="checkbox" :checked="isAllChecked" :indeterminate="isIndeterminate" @change="toggleAll" />
          </th>
          <th>用户ID</th>
          <th>用户名</th>
          <th>邮箱</th>
          <th>手机号</th>
          <th>角色</th>
          <th>状态</th>
          <th>创建时间</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="userList.length === 0">
          <td colspan="9" style="text-align: center;">暂无数据</td>
        </tr>
        <tr v-for="user in userList" :key="user.userId">
          <td>
            <input type="checkbox" :checked="selectedRows.includes(user)" @change="toggleOne(user)" />
          </td>
          <td>{{ user.userId }}</td>
          <td>{{ user.username }}</td>
          <td>{{ user.email }}</td>
          <td>{{ user.phone }}</td>
          <td>{{ getRoleName(user.roleId) }}</td>
          <td>
            <span class="status-tag" :class="user.status === 1 ? 'enabled' : 'disabled'">
              {{ user.status === 1 ? '启用' : '禁用' }}
            </span>
          </td>
          <td>{{ formatDate(user.createTime) }}</td>
          <td>
            <button class="table-btn" @click="handleInfo(user)">详情</button>
            <button class="table-btn" @click="handleEdit(user)">编辑</button>
            <button class="table-btn" @click="handleToggleStatus(user)">{{ user.status === 1 ? '禁用' : '启用' }}</button>
            <button class="table-btn" @click="handleResetPassword(user)">重置密码</button>
            <button class="table-btn" @click="handleDelete(user)">删除</button>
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
        <button class="pagination-btn" :disabled="pagination.current <= 1"
          @click="handleCurrentChange(pagination.current - 1)">
          上一页
        </button>

        <div class="page-numbers">
          <button v-for="page in getPageNumbers()" :key="page" class="page-btn"
            :class="{ active: page === pagination.current, ellipsis: page === '...' }" :disabled="page === '...'"
            @click="page !== '...' && handleCurrentChange(page)">
            {{ page }}
          </button>
        </div>

        <button class="pagination-btn" :disabled="pagination.current >= pagination.pages"
          @click="handleCurrentChange(pagination.current + 1)">
          下一页
        </button>

        <div class="page-jumper">
          <span>跳至</span>
          <input type="number" v-model.number="jumpPage" :min="1" :max="pagination.pages" @keyup.enter="handleJumpPage">
          <span>页</span>
          <button class="jump-btn" @click="handleJumpPage">确定</button>
        </div>
      </div>
    </div>

    <!-- 详情抽屉 -->
    <div v-if="showInfoDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>用户详情</span>
          <span class="drawer-close" @click="showInfoDrawer = false">×</span>
        </div>
        <div class="drawer-body">
          <div class="info-item">
            <label>用户ID：</label>
            <span>{{ currentInfo.userId }}</span>
          </div>
          <div class="info-item">
            <label>用户名：</label>
            <span>{{ currentInfo.username }}</span>
          </div>
          <div class="info-item">
            <label>邮箱：</label>
            <span>{{ currentInfo.email }}</span>
          </div>
          <div class="info-item">
            <label>手机号：</label>
            <span>{{ currentInfo.phone }}</span>
          </div>
          <div class="info-item">
            <label>角色：</label>
            <span>{{ getRoleName(currentInfo.roleId) }}</span>
          </div>
          <div class="info-item">
            <label>状态：</label>
            <span class="status-tag" :class="currentInfo.status === 1 ? 'enabled' : 'disabled'">
              {{ currentInfo.status === 1 ? '启用' : '禁用' }}
            </span>
          </div>
          <div class="info-item">
            <label>创建时间：</label>
            <span>{{ formatDate(currentInfo.createTime) }}</span>
          </div>
          <div class="info-item">
            <label>更新时间：</label>
            <span>{{ formatDate(currentInfo.updateTime) }}</span>
          </div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="showInfoDrawer = false">关闭</button>
        </div>
      </div>
    </div>

    <!-- 编辑用户抽屉 -->
    <div v-if="showEditDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>编辑用户</span>
          <span class="drawer-close" @click="showEditDrawer = false">×</span>
        </div>
        <div class="drawer-body">
          <div class="form-item">
            <label>用户名</label>
            <input v-model="editForm.username" placeholder="请输入用户名" />
          </div>
          <div class="form-item">
            <label>邮箱</label>
            <input v-model="editForm.email" placeholder="请输入邮箱" />
          </div>
          <div class="form-item">
            <label>手机号</label>
            <input v-model="editForm.phone" placeholder="请输入手机号" />
          </div>
          <div class="form-item">
            <label>角色</label>
            <select v-model="editForm.roleId" class="role-select">
              <option value="" disabled>请选择角色</option>
              <option value="1">系统管理员</option>
              <option value="2">普通用户</option>
            </select>
          </div>
          <div class="form-item">
            <label>状态</label>
            <select v-model="editForm.status">
              <option value="1">启用</option>
              <option value="0">禁用</option>
            </select>
          </div>
          <div v-if="editError" class="error-message">{{ editError }}</div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="showEditDrawer = false">取消</button>
          <button class="drawer-btn primary" @click="handleSaveEdit">保存</button>
        </div>
      </div>
    </div>

    <!-- 重置密码抽屉 -->
    <div v-if="showPasswordDrawer" class="drawer-mask">
      <div class="drawer">
        <div class="drawer-header">
          <span>重置密码</span>
          <span class="drawer-close" @click="showPasswordDrawer = false">×</span>
        </div>
        <div class="drawer-body">
          <div class="form-item">
            <label>用户名</label>
            <input v-model="passwordForm.username" readonly />
          </div>
          <div class="form-item">
            <label>新密码</label>
            <input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码（6-20位）" />
          </div>
          <div class="form-item">
            <label>确认密码</label>
            <input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" />
          </div>
          <div v-if="passwordError" class="error-message">{{ passwordError }}</div>
        </div>
        <div class="drawer-footer">
          <button class="drawer-btn" @click="showPasswordDrawer = false">取消</button>
          <button class="drawer-btn primary" @click="handleSavePassword">确定</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getUserList,
  getUserDetail,
  updateUser,
  deleteUser,
  batchDeleteUsers,
  updateUserStatus,
  resetUserPassword
} from '../api/userManagementApi'

export default {
  name: 'UserManagement',
  setup() {
    const userList = ref([])
    const selectedRows = ref([])
    const showInfoDrawer = ref(false)
    const showEditDrawer = ref(false)
    const showPasswordDrawer = ref(false)
    const currentInfo = ref({})
    const editError = ref('')
    const passwordError = ref('')
    const loading = ref(false)

    // 获取角色名称
    const getRoleName = (roleId) => {
      const roleMap = {
        1: '系统管理员',
        2: '普通用户'
      }
      return roleMap[roleId] || '未知角色'
}


    const searchForm = reactive({
      username: '',
      email: '',
      phone: '',
      status: ''
    })

    const editForm = reactive({
      userId: 0,
      username: '',
      email: '',
      phone: '',
      roleId: 0,
      status: 1
    })

    const passwordForm = reactive({
      userId: 0,
      username: '',
      newPassword: '',
      confirmPassword: ''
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
      return userList.value.length > 0 && selectedRows.value.length === userList.value.length
    })
    
    const isIndeterminate = computed(() => {
      return selectedRows.value.length > 0 && selectedRows.value.length < userList.value.length
    })

    // 获取用户列表
    const fetchUsers = async () => {
      loading.value = true
      try {
        const params = {
          pageNum: pagination.current,
          pageSize: pagination.size,
          ...searchForm
        }
        
        const response = await getUserList(params)
        if (response.code === 200) {
          userList.value = response.data.records
          pagination.total = response.data.total
          pagination.current = response.data.current
          pagination.size = response.data.size
          pagination.pages = response.data.pages
        }
      } catch (error) {
        console.error('获取用户列表失败:', error)
      } finally {
        loading.value = false
      }
    }

    // 搜索用户
    const searchUsers = () => {
      pagination.current = 1
      fetchUsers()
    }

    // 重置搜索
    const resetSearch = () => {
      Object.keys(searchForm).forEach(key => {
        searchForm[key] = ''
      })
      pagination.current = 1
      fetchUsers()
    }

    // 刷新列表
    const refreshList = () => {
      fetchUsers()
    }

    // 查看详情
    const handleInfo = async (row) => {
      try {
        const response = await getUserDetail(row.userId)
        if (response.code === 200) {
          currentInfo.value = response.data
          showInfoDrawer.value = true
        }
      } catch (error) {
        console.error('获取用户详情失败:', error)
      }
    }

    // 编辑用户
    const handleEdit = (row) => {
      editForm.userId = row.userId
      editForm.username = row.username
      editForm.email = row.email
      editForm.phone = row.phone
      editForm.roleId = row.roleId
      editForm.status = row.status
      editError.value = ''
      showEditDrawer.value = true
    }

    // 保存编辑
    const handleSaveEdit = async () => {
      editError.value = ''
      if (!editForm.username || !editForm.email) {
        editError.value = '用户名和邮箱不能为空'
        return
      }
      
      try {
        const response = await updateUser(editForm)
        if (response.code === 200) {
          ElMessage.success('更新成功')
          showEditDrawer.value = false
          fetchUsers()
        } else {
          editError.value = response.msg || '更新失败'
        }
      } catch (error) {
        editError.value = '更新失败'
      }
    }

    // 切换用户状态
    const handleToggleStatus = async (row) => {
      const newStatus = row.status === 1 ? 0 : 1
      const action = newStatus === 1 ? '启用' : '禁用'
      
      if (!window.confirm(`确定要${action}用户 ${row.username} 吗？`)) {
        return
      }
      
      try {
        const response = await updateUserStatus(row.userId, newStatus)
        if (response.code === 200) {
          fetchUsers()
        }
      } catch (error) {
        console.error(`${action}用户失败:`, error)
      }
    }

    // 重置密码
    const handleResetPassword = (row) => {
      passwordForm.userId = row.userId
      passwordForm.username = row.username
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
      passwordError.value = ''
      showPasswordDrawer.value = true
    }

    // 保存密码
    const handleSavePassword = async () => {
      passwordError.value = ''
      
      if (!passwordForm.newPassword) {
        passwordError.value = '新密码不能为空'
        return
      }
      
      if (passwordForm.newPassword.length < 6 || passwordForm.newPassword.length > 20) {
        passwordError.value = '密码长度必须在6-20位之间'
        return
      }
      
      if (passwordForm.newPassword !== passwordForm.confirmPassword) {
        passwordError.value = '两次输入的密码不一致'
        return
      }
      
      try {
        const response = await resetUserPassword({
          userId: passwordForm.userId,
          newPassword: passwordForm.newPassword
        })
        if (response.code === 200) {
          ElMessage.success('重置密码成功')
          showPasswordDrawer.value = false
        } else {
          passwordError.value = response.msg || '重置密码失败'
        }
      } catch (error) {
        passwordError.value = '重置密码失败'
      }
    }

    // 删除用户
    const handleDelete = async (row) => {
      if (!window.confirm(`确定要删除用户 ${row.username} 吗？`)) {
        return
      }
      
      try {
        const response = await deleteUser(row.userId)
        if (response.code === 200) {
          fetchUsers()
        }
      } catch (error) {
        console.error('删除用户失败:', error)
      }
    }

    // 批量删除
    const handleBatchDelete = async () => {
      if (selectedRows.value.length === 0) {
        ElMessage.warning('请选择要删除的用户')
        return
      }

      // 检查是否包含系统管理员
      const hasAdmin = selectedRows.value.some(user => user.roleId === 1)
      if (hasAdmin) {
        ElMessage.error('选中的用户中包含系统管理员，不能删除')
        return
      }
      
      if (!window.confirm(`确定要删除选中的 ${selectedRows.value.length} 个用户吗？`)) {
        return
      }
      
      try {
        const userIds = selectedRows.value.map(user => user.userId)
        const response = await batchDeleteUsers(userIds)
        if (response.code === 200) {
          selectedRows.value = []
          fetchUsers()
        }
      } catch (error) {
        console.error('批量删除失败:', error)
      }
    }

    // 全选/取消全选
    const toggleAll = (e) => {
      if (e.target.checked) {
        selectedRows.value = [...userList.value]
      } else {
        selectedRows.value = []
      }
    }

    // 选择单个
    const toggleOne = (user) => {
      const index = selectedRows.value.indexOf(user)
      if (index === -1) {
        selectedRows.value.push(user)
      } else {
        selectedRows.value.splice(index, 1)
      }
    }

    // 分页大小变化
    const handleSizeChange = () => {
      pagination.current = 1
      fetchUsers()
    }

    // 当前页变化
    const handleCurrentChange = (current) => {
      if (current >= 1 && current <= pagination.pages) {
        pagination.current = current
        fetchUsers()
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
        for (let i = 1; i <= total; i++) {
          pages.push(i)
        }
      } else {
        if (current <= 4) {
          for (let i = 1; i <= 5; i++) {
            pages.push(i)
          }
          pages.push('...')
          pages.push(total)
        } else if (current >= total - 3) {
          pages.push(1)
          pages.push('...')
          for (let i = total - 4; i <= total; i++) {
            pages.push(i)
          }
        } else {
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

    // 格式化日期
    const formatDate = (dateString) => {
      if (!dateString) return ''
      const date = new Date(dateString)
      return date.toLocaleString('zh-CN')
    }

    onMounted(() => {
      fetchUsers()
    })

    return {
      userList,
      selectedRows,
      showInfoDrawer,
      showEditDrawer,
      showPasswordDrawer,
      currentInfo,
      editForm,
      passwordForm,
      editError,
      passwordError,
      searchForm,
      pagination,
      jumpPage,
      loading,
      isAllChecked,
      isIndeterminate,
      fetchUsers,
      searchUsers,
      resetSearch,
      refreshList,
      handleInfo,
      handleEdit,
      handleSaveEdit,
      handleToggleStatus,
      handleResetPassword,
      handleSavePassword,
      handleDelete,
      handleBatchDelete,
      toggleAll,
      toggleOne,
      handleSizeChange,
      handleCurrentChange,
      handleJumpPage,
      getPageNumbers,
      formatDate,
      getRoleName
    }
  }
}
</script>

<style scoped>
/* 保留原有样式，补充必要样式 */
.user-manage {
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

.search-form {
  background: #fff;
  padding: 16px 24px;
  border-radius: 0;
  margin-bottom: 0;
}

.search-row {
  display: flex;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.search-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.search-item label {
  font-size: 14px;
  color: #606266;
  white-space: nowrap;
}

.search-input, .search-select {
  padding: 6px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  width: 160px;
}

.search-input:focus, .search-select:focus {
  outline: none;
  border-color: #2c3e66;
}

.search-actions {
  display: flex;
  gap: 8px;
  margin-left: auto;
}

.search-btn, .reset-btn {
  padding: 6px 16px;
  border: none;
  border-radius: 4px;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.2s;
}

.search-btn {
  background: #2c3e66;
  color: #fff;
}

.search-btn:hover {
  background: #3a5ea7;
}

.reset-btn {
  background: #f5f7fa;
  color: #606266;
  border: 1px solid #dcdfe6;
}

.reset-btn:hover {
  background: #e6e8eb;
}

.user-table {
  width: 100%;
  background: #fff;
  border-radius: 0 0 8px 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.03);
  border-collapse: collapse;
  margin-top: 0;
}

.user-table th, .user-table td {
  padding: 12px 16px;
  border-bottom: 1px solid #f0f0f0;
  text-align: left;
  font-size: 15px;
}

.user-table th {
  background: #f5f6fa;
  color: #2c3e66;
  font-weight: 600;
}

.user-table tr:last-child td {
  border-bottom: none;
}

.table-btn {
  background: #fff;
  border: 1px solid #2c3e66;
  color: #2c3e66;
  border-radius: 4px;
  padding: 4px 8px;
  cursor: pointer;
  margin-right: 4px;
  transition: background 0.2s;
  font-size: 12px;
}

.table-btn:hover {
  background: #2c3e66;
  color: #fff;
}

.status-tag {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.status-tag.enabled {
  background: #f0f9ff;
  color: #67c23a;
}

.status-tag.disabled {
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

.form-item input, .form-item select {
  padding: 8px 12px;
  border: 1px solid #e0e0e0;
  border-radius: 4px;
  font-size: 15px;
}

.form-item input:focus, .form-item select:focus {
  outline: none;
  border-color: #2c3e66;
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
  display: flex;
  align-items: center;
}

.info-item label {
  color: #666;
  margin-right: 8px;
  min-width: 80px;
}

.info-item span {
  color: #333;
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
  
  .search-row {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-actions {
    margin-left: 0;
    justify-content: center;
  }
}
</style>