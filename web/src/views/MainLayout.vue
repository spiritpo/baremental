<template>
  <div class="layout">
    <!-- 顶部导航栏 -->
    <div class="navbar">
      <div class="navbar-left">
        <img src="@/assets/icons/logo.svg" alt="logo" class="logo-icon" />
        DPU裸金属管理系统
      </div>
      <div class="navbar-right">
        <button>{{ lang === 'zh' ? '帮助文档' : 'Help' }}</button>
        <select v-model="lang" @change="handleLangChange">
          <option value="zh">简体中文</option>
          <option value="en">English</option>
        </select>
        <div class="user-dropdown" @click.stop="toggleUserMenu">
          <button class="user-btn">{{ currentUser }} ▼</button>
          <div v-if="showUserMenu" class="user-menu" @click.stop>
            <div class="user-menu-item" @click="logout">退出登录</div>
          </div>
        </div>
      </div>
    </div>
    <div class="content-wrapper">
      <!-- 左侧导航栏 -->
      <div class="sidebar">
        <template v-for="item in filteredMenus">
          <div
            v-if="!item.children"
            :key="item.name"
            class="sidebar-item"
            :class="{ active: $route.path === '/' + item.path }"
            @click="handleMenuClick(item)"
          >
            <img v-if="item.icon" :src="item.icon" class="menu-icon" />
            {{ item.label[lang] }}
          </div>
          <div v-else :key="item.name + '-group'">
            <div
              class="sidebar-item"
              :class="{ 
                active: $route.path.startsWith('/' + item.path) || 
                        item.children.some(child => $route.path === '/' + child.path)
              }"
              @click="handleMenuClick(item)"
            >
              <img v-if="item.icon" :src="item.icon" class="menu-icon" />
              {{ item.label[lang] }}
              <span class="arrow" :class="{ expanded: expandedMenus[item.name] }">▼</span>
            </div>
            <transition name="submenu-fade">
              <div v-if="expandedMenus[item.name]" class="sidebar-submenu">
                <div
                  v-for="child in item.children"
                  :key="child.name"
                  class="sidebar-subitem"
                  :class="{ active: $route.path === '/' + child.path || $route.path.startsWith('/' + child.path + '/') }"
                  @click.stop="handleMenuClick(child)"
                >
                  <!-- 子菜单项：如果还有子菜单，则作为二级分组展示 -->
                  <template v-if="child.children && child.children.length">
                    <div 
                      class="sidebar-subitem header"
                      @click.stop="expandedMenus[child.name] = !expandedMenus[child.name]"
                    >
                      <img v-if="child.icon" :src="child.icon" class="sub-icon" />
                      {{ child.label[lang] }}
                      <span class="arrow" :class="{ expanded: expandedMenus[child.name] }">▼</span>
                    </div>
                    <transition name="submenu-fade">
                      <div v-if="expandedMenus[child.name]" class="sidebar-submenu nested">
                        <div
                          v-for="grand in child.children"
                          :key="grand.name"
                          class="sidebar-subitem"
                          :class="{ active: $route.path === '/' + grand.path || $route.path.startsWith('/' + grand.path + '/') }"
                          @click.stop="handleMenuClick(grand)"
                        >
                          <img v-if="grand.icon" :src="grand.icon" class="sub-icon" />
                          {{ grand.label[lang] }}
                        </div>
                      </div>
                    </transition>
                  </template>
                  <template v-else>
                    <img v-if="child.icon" :src="child.icon" class="sub-icon" />
                    {{ child.label[lang] }}
                  </template>
                </div>
              </div>
            </transition>
          </div>
        </template>
      </div>
      <!-- 右侧内容区 -->
      <div class="main-content">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { logout as logoutApi } from '../api/authApi'
import { ElMessage } from 'element-plus'
import nodeIcon from '@/assets/icons/logos/node-management.svg'
import clusterIcon from '@/assets/icons/logos/storage-cluster.svg'
import storageNodeIcon from '@/assets/icons/logos/storage-node.svg'
import manageNodeIcon from '@/assets/icons/logos/node-management.svg'
import dpuNodeIcon from '@/assets/icons/logos/dpu-node.svg'
import volumeIcon from '@/assets/icons/logos/volume.svg'
import dpuManageIcon from '@/assets/icons/logos/dpu-node.svg'
import serverBmcIcon from '@/assets/icons/logos/server-bmc.svg'
import instanceIcon from '@/assets/icons/logos/instance-management.svg'
import operationLogIcon from '@/assets/icons/logos/operation-log.svg'
import userManagementIcon from '@/assets/icons/logos/user-management.svg'

const router = useRouter()
const route = useRoute()

const lang = ref('zh') // 默认中文
const showUserMenu = ref(false)
const expandedMenus = ref({}) // 使用对象存储每个菜单的展开状态
const currentUser = ref('admin') // 默认用户名
const userRole = ref(null) // 用户角色名称

const menus = [
  {
    name: 'node',
    label: { zh: '节点管理', en: 'Node Manage' },
    path: 'nodemanage',
    icon: nodeIcon,
    children: [
      { 
        name: 'storageClusters',
        label: { zh: '存储集群', en: 'Storage Clusters' }, 
        path: 'nodemanage/storageClusters',
        icon: clusterIcon,
        children: [
          { name: 'storageClusterList', label: { zh: '存储集群', en: 'Storage Clusters' }, path: 'nodemanage/storageClusters', icon: clusterIcon },
          { name: 'storage', label: { zh: '存储节点', en: 'Storage Node' }, path: 'nodemanage/storageClusters/storage', icon: storageNodeIcon }
        ]
      },
      { name: 'manage', label: { zh: '裸金属管理节点', en: 'Manage Node' }, path: 'nodemanage/manage', icon: manageNodeIcon },
      { name: 'dpuNode', label: { zh: 'dpu裸金属节点', en: 'DPU Node' }, path: 'nodemanage/dpuNode', icon: dpuNodeIcon }
    ]
  },
  { name: 'volume', label: { zh: '卷映射管理', en: 'Volume Manage' }, path: 'volume', icon: volumeIcon },
  { name: 'dpu', label: { zh: 'dpu管理', en: 'DPU Manage' }, path: 'dpu', icon: dpuManageIcon },
  { name: 'server-management', label: { zh: '服务器BMC', en: 'Server Management' }, path: 'server-management', icon: serverBmcIcon },
  // { name: 'server-operation', label: { zh: '服务器开关机控制', en: 'Server Manage'}, path: 'server-operation'},
  { 
    name: 'baremetal', 
    label: { zh: '裸金属管理', en: 'Bare Metal' }, 
    path: 'rack',
    icon: instanceIcon,
    children: [
      {name: 'mirrorManagement', label: { zh: '镜像管理', en: 'Mirror Mangement'}, path: 'rack/mirrorManagement', icon: volumeIcon},
      {name: 'MasterDiskManagement', label: { zh: '母盘管理', en: 'MasterDisk Management'}, path: 'rack/MasterDiskManagement', icon: volumeIcon},
      {name: 'BMCInstanceManagement', label: { zh: '实例管理', en: 'BMS instance Management'}, path: 'rack/BMSInstanceManagement', icon: instanceIcon},
    ]
  },
 { name: 'UserManagement', label: { zh: '用户管理', en: 'User Management' }, path: 'UserManagement', requireAdmin: true, icon: userManagementIcon },
  { name: 'operation-log', label: { zh: '操作日志', en: 'Operation Log' }, path: 'operation-log', icon: operationLogIcon }
]

// 根据用户角色过滤菜单项
const filteredMenus = computed(() => {
  return menus.filter(menu => {
    // 如果菜单项需要管理员权限，检查用户角色
    if (menu.requireAdmin) {
      return userRole.value === '系统管理员' || userRole.value === 'ADMIN' // 只有管理员才能看到
    }
    return true // 其他菜单项都显示
  })
})

function handleMenuClick(item) {
  if (item.children) {
    // 保存切换前的状态
    const wasExpanded = expandedMenus.value[item.name]
    // 独立控制每个菜单的展开状态
    expandedMenus.value[item.name] = !expandedMenus.value[item.name]
    
    // 如果菜单从收起变为展开，且当前路径不匹配任何子菜单，导航到第一个子菜单
    if (!wasExpanded && expandedMenus.value[item.name] && item.children.length > 0) {
      const currentPath = route.path
      const hasActiveChild = item.children.some(child => currentPath === '/' + child.path)
      if (!hasActiveChild) {
        router.push('/' + item.children[0].path)
      }
    }
    return
  }
  if (route.path !== '/' + item.path) {
    router.push('/' + item.path)
  }
}

function handleLangChange() {
  // 这里只做前端切换，实际项目可用vue-i18n等国际化方案
}

function toggleUserMenu() {
  showUserMenu.value = !showUserMenu.value
}

async function logout(e) {
  // 阻止事件冒泡，防止菜单立刻关闭
  e.stopPropagation()
  showUserMenu.value = false
  
  try {
    // 调用后端登出API
    await logoutApi()
  } catch (error) {
    console.error('登出API调用失败:', error)
    // 即使API调用失败，也要清除本地存储
  }
  
  // 清除所有本地存储的认证信息
  localStorage.removeItem('jwt_token')
  localStorage.removeItem('isLogin')
  localStorage.removeItem('userInfo')
  
  ElMessage.success('已退出登录')
  router.push('/login')
}

// 点击页面其他地方关闭下拉菜单
function handleClickOutside() {
  showUserMenu.value = false
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
  
  // 初始化用户信息
  const userInfo = localStorage.getItem('userInfo')
  if (userInfo) {
    try {
      const user = JSON.parse(userInfo)
      currentUser.value = user.username || 'noknown'
      userRole.value = user.role_name || null // 获取用户角色名称
    } catch (error) {
      console.error('解析用户信息失败:', error)
      currentUser.value = 'noknown'
      userRole.value = null
    }
  }
  
  // 初始化菜单展开状态
  updateMenuExpansion()
})

// 根据当前路由更新菜单展开状态
function updateMenuExpansion() {
  menus.forEach(menu => {
    if (menu.children) {
      // 检查当前路由是否匹配该菜单的子菜单
      const hasActiveChild = menu.children.some(child => {
        return route.path === '/' + child.path || 
               route.path.startsWith('/' + child.path + '/') ||
               (menu.path && route.path.startsWith('/' + menu.path + '/'))
      })
      if (hasActiveChild) {
        expandedMenus.value[menu.name] = true
      }
    }
  })
}

// 监听路由变化，自动展开对应的父菜单
watch(() => route.path, () => {
  updateMenuExpansion()
})
onBeforeUnmount(() => {
  document.removeEventListener('click', handleClickOutside)
})
</script>

<style scoped>
.layout {
  height: 100vh;
  background: #67c3cd;
  display: flex;
  flex-direction: column;
}
.navbar {
  height: 56px;
  background: #2c3e66;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  flex-shrink: 0;
}
.content-wrapper {
  flex: 1;
  display: flex;
  overflow: hidden;
}
.sidebar {
  width: 220px;
  background: #ffffff;
  color: #2c3e66;
  display: flex;
  flex-direction: column;
  padding-top: 24px;
  flex-shrink: 0;
  border-right: 1px solid #e0e0e0;
}
.sidebar-item {
  padding: 16px 32px;
  cursor: pointer;
  position: relative;
  font-size: 16px;
  transition: background 0.2s;
  border-left: 4px solid transparent;
  display: flex;
  align-items: center;
}
.sidebar-item:hover,
.sidebar-item.active {
  background: #e6f7f9;
  border-left: 4px solid #4e8cff;
  color: #4e8cff;
}
.sidebar-submenu {
  padding-left: 24px;
  background: #f8fafc;
}
.sidebar-submenu.nested {
  padding-left: 24px;
}
.menu-icon {
  width: 20px;
  height: 20px;
  margin-right: 10px;
}
.sidebar-subitem {
  padding: 10px 16px;
  cursor: pointer;
  font-size: 15px;
  color: #2c3e66;
  border-left: 2px solid transparent;
  transition: background 0.2s;
  display: flex;
  align-items: center;
}
.sidebar-subitem.header {
  font-weight: 500;
}
.sub-icon {
  width: 16px;
  height: 16px;
  margin-right: 8px;
}
.sidebar-subitem.active,
.sidebar-subitem:hover {
  background: #e6f7f9;
  border-left: 2px solid #4e8cff;
  color: #4e8cff;
}
.main-content {
  flex: 1;
  background: #f5f6fa;
  padding: 32px;
  overflow-y: auto;
  overflow-x: hidden;
  height: calc(100vh - 56px);
}
.navbar-left {
  font-weight: bold;
  font-size: 20px;
}
.navbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}
.navbar-right button,
.navbar-right select,
.user-btn {
  font-size: 16px;
  height: 25px;
  line-height: 28px;
  padding: 0 16px;
  border-radius: 4px;
  border: 1px solid #e0e0e0;
  background: #fff;
  color: #2c3e66;
  margin-right: 8px;
  cursor: pointer;
  vertical-align: middle;
  box-sizing: border-box;
  transition: background 0.2s;
}

.navbar-right button:hover,
.user-btn:hover {
  background: #e6f0ff;
}

.navbar-right select {
  appearance: none;
  outline: none;
}

.user-btn {
  font-size: 16px;
  height: 36px;
  line-height: 36px;
  padding: 0 16px 0 16px;
  border-radius: 4px;
  border: 1px solid #e0e0e0;
  background: #fff;
  color: #2c3e66;
  margin-right: 0;
  cursor: pointer;
  vertical-align: middle;
  box-sizing: border-box;
  transition: background 0.2s;
  padding-right: 28px;
  position: relative;
  width: 100%;
  min-width: 100px;
}
.user-dropdown {
  position: relative;
  display: inline-block;
  margin-right: 0;
}
.user-menu {
  position: absolute;
  right: 0;
  top: 36px;
  background: #fff;
  color: #2c3e66;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.08);
  min-width: 100%;
  z-index: 100;
  text-align: left;
}
.user-menu-item {
  padding: 5px 20px;
  cursor: pointer;
  white-space: nowrap;
    font-size: 16px;
  line-height: 36px;
}
.user-menu-item:hover {
  background: #f5f6fa;
}
.logo-icon {
    width: 22px;
    height: 22px;
    margin-bottom: 0 !important;
    margin-right: 8px;
    vertical-align: middle;
}
.arrow {
  float: right;
  margin-left: 8px;
  font-size: 12px;
  transition: transform 0.2s;
}
.arrow.expanded {
  transform: rotate(180deg);
}
.submenu-fade-enter-active, .submenu-fade-leave-active {
  transition: all 0.2s;
}
.submenu-fade-enter-from, .submenu-fade-leave-to {
  opacity: 0;
  max-height: 0;
}
.submenu-fade-enter-to, .submenu-fade-leave-from {
  opacity: 1;
  max-height: 500px;
}
</style>
