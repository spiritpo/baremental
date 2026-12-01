// 图标索引文件 - 统一管理所有logo图标
import NodeManagementIcon from './logos/node-management.svg'
import StorageClusterIcon from './logos/storage-cluster.svg'
import StorageNodeIcon from './logos/storage-node.svg'
import VolumeIcon from './logos/volume.svg'
import DpuNodeIcon from './logos/dpu-node.svg'
import ServerBmcIcon from './logos/server-bmc.svg'
import InstanceManagementIcon from './logos/instance-management.svg'
import UserManagementIcon from './logos/user-management.svg'
import OperationLogIcon from './logos/operation-log.svg'

// 导出所有图标组件
export {
  NodeManagementIcon,
  StorageClusterIcon,
  StorageNodeIcon,
  VolumeIcon,
  DpuNodeIcon,
  ServerBmcIcon,
  InstanceManagementIcon,
  UserManagementIcon,
  OperationLogIcon
}

// 图标映射函数 - 根据菜单名称返回对应的图标组件
export function getMenuIcon(menuName) {
  const iconMap = {
    'node': NodeManagementIcon,
    'storageClusters': StorageClusterIcon,
    'storage': StorageNodeIcon,
    'volume': VolumeIcon,
    'dpu': DpuNodeIcon,
    'dpuNode': DpuNodeIcon,
    'server-management': ServerBmcIcon,
    'BMCInstanceManagement': InstanceManagementIcon,
    'UserManagement': UserManagementIcon,
    'operation-log': OperationLogIcon,
    'baremetal': InstanceManagementIcon, // 裸金属管理使用实例管理图标
    'mirrorManagement': StorageNodeIcon, // 镜像管理使用存储节点图标
    'MasterDiskManagement': StorageNodeIcon // 母盘管理使用存储节点图标
  }
  return iconMap[menuName] || null
}
