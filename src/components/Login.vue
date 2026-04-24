<script setup>
import { onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElNotification } from 'element-plus';
import { User, Lock } from '@element-plus/icons-vue';
import defaultavatar from '../assets/img/默认头像.png';
import axios from 'axios';

const loginForm = ref({
  username: '',
  password: ''
});

const loading = ref(false);
const router = useRouter();


const rules = {
  username: [
    { required: true, message: '请输入账号/手机号', trigger: 'blur' },
    { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '长度在 6 到 20 个字符', trigger: 'blur' }
  ]
};

const validateForm = () => {
  if (!loginForm.value.username.trim()) {
    ElMessage.warning('请输入账号/手机号');
    return false;
  }
  if (loginForm.value.username.length < 3 || loginForm.value.username.length > 20) {
    ElMessage.warning('账号长度应在 3-20 个字符之间');
    return false;
  }
  if (!loginForm.value.password) {
    ElMessage.warning('请输入密码');
    return false;
  }
  if (loginForm.value.password.length < 6 || loginForm.value.password.length > 20) {
    ElMessage.warning('密码长度应在 6-20 个字符之间');
    return false;
  }
  return true;
};

const handleLogin = async () => {
  if (!validateForm()) {
    return;
  }

  loading.value = true;

  try {
    const response = await axios.post('http://localhost:8080/user/login', null, {
      params: {
        username: loginForm.value.username,
        password: loginForm.value.password
      }
    });

    if (response.data.success === true) {
      const userData = response.data.data;
      const token = response.data.token;
      
      let avatarUrl = defaultavatar;
      
      if (userData.avatar && userData.avatar.startsWith('/uploads')) {
        avatarUrl = 'http://localhost:8080' + userData.avatar;
      } else {
        avatarUrl = userData.avatar || defaultavatar;
      }
      
      localStorage.setItem('userInfo', JSON.stringify({
        id: userData.id,
        username: userData.username,
        nickname: userData.nickname,
        avatar: avatarUrl,
        phone: userData.phone,
        loginTime: new Date().toISOString()
      }));

      localStorage.setItem('token', token);
      
      axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;

      localStorage.removeItem('registeredAvatar');
      
       ElNotification({
        title: '登录成功',
        message: `欢迎回来，${userData.nickname || userData.username}！`,
        type: 'success',
        duration: 2000
      });

      setTimeout(() => {
        router.push('/index');
      }, 500);
    } else {
      ElMessage.error(response.data.message || '账号或密码错误，请重试');
    }
  } catch (error) {
    ElMessage.error('登录失败，请稍后重试');
    console.error('Login error:', error);
  } finally {
    loading.value = false;
  }
};

// ... existing code ...

const handleForgotPassword = () => {
   router.push('/forgot-password');
};

const handleRegister = () => {
  router.push('/register');
};

const handleKeyPress = (event) => {
  if (event.key === 'Enter') {
    handleLogin();
  }
};

onMounted(() => {
  const userInfo = localStorage.getItem('userInfo');
  if (userInfo) {
    const user = JSON.parse(userInfo);
    ElNotification({
      title: '提示',
      message: `检测到已登录用户：${user.username}`,
      type: 'info',
      duration: 3000
    });
  }
});
</script>

<template>
  <div class="login-container">
    <div class="card">
      <div class="title">
        <p>欢迎来到</p>
        <strong>EasyWeibo</strong>
      </div>

      <div class="center">
        <img src="../assets/img/logo.jpg" alt="Logo">
        <div class="context">
          <div class="login">
            <el-input 
              v-model="loginForm.username" 
              placeholder="请输入账号/手机号"
              clearable
              @keyup.enter="handleKeyPress"
              :prefix-icon="User"
            >
            </el-input>
            
            <el-input 
              v-model="loginForm.password" 
              type="password" 
              placeholder="请输入密码" 
              show-password
              @keyup.enter="handleLogin"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </div>
          
          <div class="button">
            <el-button 
              type="primary" 
              size="large" 
              @click="handleLogin"
              :loading="loading"
              :disabled="loading"
            >
              {{ loading ? '登录中...' : '登录' }}
            </el-button>
            <el-button 
              size="large" 
              @click="handleForgotPassword"
              :disabled="loading"
            >
              忘记密码
            </el-button>
          </div>
        </div>
      </div>

      <div class="register">
        <p>没有账号？<a href="#" @click.prevent="handleRegister">立即注册</a></p>
      </div>
    </div>
  </div>
</template>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.login-container {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100vh;
  background: url('../assets/img/登录1.jpg') no-repeat center center;
  background-size: cover;
  position: relative;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  z-index: 1;
}

.card {
  position: relative;
  z-index: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(15px);
  padding: 50px 60px;
  border-radius: 24px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.3);
  min-width: 450px;
  animation: slideUp 0.6s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.center {
  display: flex;
  gap: 30px;
  align-items: center;
  justify-content: center;
  margin: 30px 0;
}

.center img {
  width: 180px;
  height: 180px;
  border-radius: 20px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
  transition: transform 0.3s ease;
}

.center img:hover {
  transform: scale(1.05);
}

.title {
  display: flex;
  flex-direction: column;
  gap: 5px;
  color: white;
  text-align: center;
}

.title p {
  font-size: 18px;
  opacity: 0.9;
}

.title strong {
  font-size: 48px;
  font-weight: 700;
  letter-spacing: 2px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.3);
}

.context {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.login {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-width: 280px;
}

.login :deep(.el-input) {
  --el-input-border-radius: 10px;
}

.login :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 12px 15px;
  transition: all 0.3s ease;
}

.login :deep(.el-input__wrapper:hover) {
  background: rgba(255, 255, 255, 1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.login :deep(.el-input__wrapper.is-focus) {
  background: rgba(255, 255, 255, 1);
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.3);
}

.button {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 10px;
}

.button .el-button {
  width: 140px;
  border-radius: 10px;
  font-weight: 500;
  font-size: 16px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.button .el-button--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.button .el-button--primary:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5);
}

.button .el-button--primary:active:not(:disabled) {
  transform: translateY(0);
}

.button .el-button:not(.el-button--primary) {
  background: rgba(255, 255, 255, 0.25);
  border: 1px solid rgba(255, 255, 255, 0.5);
  color: white;
}

.button .el-button:not(.el-button--primary):hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.35);
  border-color: rgba(255, 255, 255, 0.7);
  transform: translateY(-2px);
}

.register {
  margin-top: 25px;
  text-align: center;
}

.register p {
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
}

.register a {
  color: #a0d2ff;
  text-decoration: none;
  font-weight: 500;
  transition: all 0.3s ease;
  margin-left: 5px;
}

.register a:hover {
  color: #fff;
  text-shadow: 0 0 10px rgba(255, 255, 255, 0.5);
}

@media (max-width: 768px) {
  .card {
    min-width: auto;
    width: 90%;
    padding: 40px 30px;
  }

  .center {
    flex-direction: column;
    gap: 20px;
  }

  .center img {
    width: 120px;
    height: 120px;
  }

  .title strong {
    font-size: 36px;
  }

  .login {
    min-width: 100%;
  }

  .button {
    flex-direction: column;
    gap: 15px;
  }

  .button .el-button {
    width: 100%;
  }
}
</style>