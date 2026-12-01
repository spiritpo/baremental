<template>
    <div class="login-container">
        <div class="login-left">
            <h1 class="title">

                极客天成DPU裸金属管理系统
            </h1>
            <p class="subtitle">{{ isRegisterMode ? '创建新账户，请填写以下信息' : '请输入您的账号和密码' }}</p>
            
            <!-- 登录表单 -->
            <div v-if="!isRegisterMode" class="form-container">
                <input v-model="loginForm.username" placeholder="账号" class="form-input" />
                <input type="password" v-model="loginForm.password" placeholder="密码" class="form-input" />
                <button @click="login" :disabled="loading" class="submit-btn">
                    {{ loading ? '登录中...' : '登录' }}
                </button>
            </div>
            
            <!-- 注册表单 -->
            <div v-else class="form-container">
                <input v-model="registerForm.username" placeholder="用户名" class="form-input" />
                <input v-model="registerForm.email" placeholder="邮箱" type="email" class="form-input" />
                <input v-model="registerForm.phone" placeholder="手机号" class="form-input" />
                <input type="password" v-model="registerForm.password" placeholder="密码" class="form-input" />
                <input type="password" v-model="registerForm.confirmPassword" placeholder="确认密码" class="form-input" />
                <button @click="register" :disabled="loading" class="submit-btn">
                    {{ loading ? '注册中...' : '注册' }}
                </button>
            </div>
            
            <!-- 模式切换按钮 -->
            <div class="mode-switch">
                <span class="switch-text">{{ isRegisterMode ? '已有账号？' : '还没有账号？' }}</span>
                <button 
                    @click="switchMode(!isRegisterMode)"
                    class="switch-btn"
                >
                    {{ isRegisterMode ? '立即登录' : '立即注册' }}
                </button>
            </div>

        </div>
        <div class="login-right">
            <img src="/server.jpeg" alt="server"  />
        </div>
    </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { login as loginApi, register as registerApi } from '../api/authApi'
import { ElMessage } from 'element-plus'

const router = useRouter()
const error = ref(false)
const loading = ref(false)
const errorMessage = ref('')
const isRegisterMode = ref(false)

// 登录表单数据
const loginForm = reactive({
    username: '',
    password: ''
})

// 注册表单数据
const registerForm = reactive({
    username: '',
    email: '',
    phone: '',
    password: '',
    confirmPassword: ''
})

// 切换登录/注册模式
function switchMode(isRegister) {
    isRegisterMode.value = isRegister
    error.value = false
    errorMessage.value = ''
    // 清空表单
    if (isRegister) {
        Object.keys(registerForm).forEach(key => {
            registerForm[key] = ''
        })
    } else {
        Object.keys(loginForm).forEach(key => {
            loginForm[key] = ''
        })
    }
}

// 表单验证
function validateLoginForm() {
    if (!loginForm.username || !loginForm.password) {
        errorMessage.value = '请输入用户名和密码'
        return false
    }
    return true
}

function validateRegisterForm() {
    if (!registerForm.username || !registerForm.email || !registerForm.phone || !registerForm.password || !registerForm.confirmPassword) {
        errorMessage.value = '请填写所有必填字段'
        ElMessage.error('请填写所有必填字段')
        return false
    }
    
    // 用户名格式验证 (对应后端: ^[a-zA-Z0-9_]{3,20}$)
    const usernameRegex = /^[a-zA-Z0-9_]{3,20}$/
    if (!usernameRegex.test(registerForm.username)) {
        errorMessage.value = '用户名只能包含字母、数字、下划线，长度3-20位'
        ElMessage.error('用户名只能包含字母、数字、下划线，长度3-20位')
        return false
    }
    
    // 邮箱格式验证
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    if (!emailRegex.test(registerForm.email)) {
        errorMessage.value = '请输入有效的邮箱地址'
        ElMessage.error('请输入有效的邮箱地址')
        return false
    }
    
    // 手机号格式验证
    const phoneRegex = /^1[3-9]\d{9}$/
    if (!phoneRegex.test(registerForm.phone)) {
        errorMessage.value = '请输入有效的手机号码'
        ElMessage.error('请输入有效的手机号码')
        return false
    }
    
    // 密码长度验证
    if (registerForm.password.length < 6) {
        errorMessage.value = '密码长度至少6位'
        ElMessage.error('密码长度至少6位')
        return false
    }
    
    // 确认密码验证
    if (registerForm.password !== registerForm.confirmPassword) {
        errorMessage.value = '两次输入的密码不一致'
        ElMessage.error('两次输入的密码不一致')
        return false
    }
    
    return true
}

async function login() {
    if (!validateLoginForm()) {
        error.value = true
        return
    }
    
    loading.value = true
    error.value = false
    
    try {
        const response = await loginApi({
            username: loginForm.username,
            password: loginForm.password
        })
        
        if (response.code === 200) {
            // 保存JWT令牌和用户信息
            localStorage.setItem('jwt_token', response.data.token)
            localStorage.setItem('isLogin', '1')
            localStorage.setItem('userInfo', JSON.stringify(response.data.user_info))
            
            ElMessage.success('登录成功')
            router.push('/nodemanage/storageClusters')
        } else {
            error.value = true
            errorMessage.value = response.msg || '登录失败'
            ElMessage.error(response.msg || '登录失败')
        }
    } catch (err) {
        // 处理网络错误或HTTP状态错误
        error.value = true
        // 检查是否是业务错误但以错误状态码返回
        if (err.response && err.response.data && err.response.data.msg) {
            errorMessage.value = err.response.data.msg
            ElMessage.error(err.response.data.msg)
        } else {
            errorMessage.value = '登录失败，请检查用户名和密码'
            ElMessage.error('登录失败，请检查用户名和密码')
        }
        console.error('登录错误:', err)
    } finally {
        loading.value = false
    }
}

async function register() {
    if (!validateRegisterForm()) {
        error.value = true
        return
    }
    
    loading.value = true
    error.value = false
    
    try {
        const response = await registerApi({
            username: registerForm.username,
            email: registerForm.email,
            phone: registerForm.phone,
            password: registerForm.password
        })

        if (response.code === 200) {
            ElMessage.success('注册成功，请登录')
            // 注册成功后切换到登录模式
            switchMode(false)
        } else {
            error.value = true
            errorMessage.value = response.msg || '注册失败'
            ElMessage.error(response.msg || '注册失败')
        }
    } catch (err) {
        error.value = true
        errorMessage.value = '注册失败，请稍后重试'
        console.error('注册错误:', err)
        ElMessage.error('注册失败，请稍后重试')
    } finally {
        loading.value = false
    }
}
</script>

<style scoped>
body {
    background: #f5f6fa;
}
.login-container {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 95vh;
    background: #f5f6fa;
}

/* 模式切换标签样式 */
.mode-tabs {
    display: flex;
    margin-bottom: 30px;
    border-radius: 8px;
    overflow: hidden;
    border: 1px solid #e0e0e0;
    background: #f8f9fa;
}

.mode-tab {
    flex: 1;
    padding: 12px 24px;
    border: none;
    background: transparent;
    color: #666;
    font-size: 16px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.3s ease;
}

.mode-tab.active {
    background: #00487a;
    color: white;
}

.mode-tab:hover:not(.active) {
    background: #e9ecef;
    color: #333;
}
.login-left, .login-right {
    background: #fff;
    height: 800px;
    display: flex;
    flex-direction: column;
    justify-content: center;
}
.login-left {
    flex: 1;
    max-width: 800px;
    padding: 0px 40px;
    border-radius: 12px 0 0 12px;
    box-shadow: 0 4px 24px rgba(0,0,0,0.08);
}
.login-left img {
    margin-bottom: 24px;
}
.login-left h2 {
    font-size: 28px;
    font-weight: bold;
    margin-bottom: 8px;
}
.login-left p {
    color: #888;
    margin-bottom: 24px;
}
.login-left input {
    margin: 12px 0;
    padding: 12px;
    font-size: 16px;
    width: 100%;
    border: 1px solid #e0e0e0;
    border-radius: 6px;
    outline: none;
    transition: border 0.2s;
}
.login-left input:focus {
    border: 1.5px solid #00487a;
}
.login-left button {
    margin-top: 18px;
    padding: 12px;
    width: 100%;
    background-color: #00487a;
    color: white;
    border: none;
    border-radius: 6px;
    font-size: 18px;
    font-weight: bold;
    cursor: pointer;
    transition: background 0.2s;
}
.login-left button:hover:not(:disabled) {
    background-color: #00345a;
}
.login-left button:disabled {
    background-color: #ccc;
    cursor: not-allowed;
    opacity: 0.6;
}
.error {
    color: #e74c3c;
    margin-top: 12px;
    font-size: 15px;
}
.login-right {
    flex: 1;
    max-width: 800px;
    border-radius: 0 12px 12px 0;
    overflow: hidden;
    box-shadow: 0 4px 24px rgba(0,0,0,0.08);
    background: #fff;
    padding: 0;
}
.login-right img {
    width: 100%;
    height: 100%;
    object-fit: cover;
}
@media (max-width: 900px) {
    .login-container {
        flex-direction: column;
        height: auto;
        padding: 40px 0;
    }
    .login-left, .login-right {
        max-width: 100%;
        border-radius: 12px;
        box-shadow: none;
    }
    .login-right {
        margin-top: 24px;
        height: 250px;
    }
}
</style>