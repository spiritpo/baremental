import { ipmiRequest } from "../utils/request"

// 获取服务器状态
export const GetServerStatus = (nodeId) => {
    return ipmiRequest.get(`/status/${nodeId}`);
};
// 软重启
export const SoftReboot = (nodeId) => {
    return ipmiRequest.post(`/reset-reboot/${nodeId}`);
};

// 循环开机
export const HardReboot = (nodeId) => {
    return ipmiRequest.post(`/cycle-reboot/${nodeId}`);
};

// 关机
export const PowerOff = (nodeId) => {
    return ipmiRequest.post(`/power/soft/${nodeId}`);
};

// 强制关机
export const ForcePowerOff = (nodeId) => {
    return ipmiRequest.post(`/power/off/${nodeId}`);
};

// 开机
export const PowerOn = (nodeId) => {
    return ipmiRequest.post(`/power/on/${nodeId}`);
};
