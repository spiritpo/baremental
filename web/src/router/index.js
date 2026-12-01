import { createRouter, createWebHashHistory } from 'vue-router'
import Login from '../views/Login.vue'
import MainLayout from '../views/MainLayout.vue' // 主框架（含导航栏）
import Storage from '../views/storage.vue'
import Manage from '../views/manage.vue'
import DpuNode from '../views/dpuNode.vue'
import Volume from '../views/Volume.vue'
import Dpu from '../views/dpu.vue'
// import Rack from '../views/rack.vue'
import UserManagement from '../views/UserManagement.vue'
import OperationLog from '../views/OperationLog.vue'
// import ServerOperation from '../views/server-operation.vue'
import ServerManagement from '../views/ServerManagement.vue'
import MirrorManagement from '../views/mirrorManagement.vue'
import storageClusters from '../views/storageClusters.vue'
import MasterDiskManagement from '../views/MasterDiskManagement.vue'
import BMSInstanceManagement from '../views/BMSInstanceManagement.vue'

const routes = [
  { path: '/login', component: Login },
  {
    path: '/',
    component: MainLayout,
    children: [
      { path: 'nodemanage/storageClusters', component: storageClusters},
      { path: 'nodemanage/storageClusters/storage', component: Storage },
      { path: 'nodemanage/manage', component: Manage },
      { path: 'nodemanage/dpuNode', component: DpuNode },
      { path: 'volume', component: Volume },
      { path: 'dpu', component: Dpu },
      // { path: 'rack', component: Rack },
      { path: 'server-management', component: ServerManagement },
      { path: 'UserManagement', component: UserManagement },
      { path: 'operation-log', component: OperationLog },
      { path: 'rack/mirrorManagement', component: MirrorManagement },
      { path: 'rack/MasterDiskManagement', component: MasterDiskManagement},
      { path: 'rack/BMSInstanceManagement', component: BMSInstanceManagement },
      { path: '', redirect: '/nodemanage/storageClusters' }
      // { path: 'server-operation', component: ServerOperation}
    ]
  }
]

const router = createRouter({
  history: createWebHashHistory(),  
  routes
})

router.beforeEach((to, from, next) => {
  if (to.path === '/login') {
    return next()
  }
  
  // 检查JWT令牌
  const token = localStorage.getItem('jwt_token')
  const isLogin = localStorage.getItem('isLogin')
  
  if (!token || !isLogin) {
    // 清除可能存在的无效登录状态
    localStorage.removeItem('isLogin')
    localStorage.removeItem('jwt_token')
    localStorage.removeItem('userInfo')
    return next('/login')
  }
  
  next()
})

export default router