<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElNotification } from 'element-plus';
import { User, Lock, Upload, Picture } from '@element-plus/icons-vue';
import axios from 'axios';
import defaultavatar from '../assets/img/默认头像.png';

const router = useRouter();

const registerForm = ref({
  username: '',
  password: '',
  confirmPassword: ''
});

const avatarFile = ref(null);
const previewAvatar = ref('');

const loading = ref(false);
const fileInputRef = ref(null);

const validateUsername = () => {
  if (!registerForm.value.username.trim()) {
    ElMessage.warning('请输入用户名');
    return false;
  }
  if (registerForm.value.username.length < 3 || registerForm.value.username.length > 20) {
    ElMessage.warning('用户名长度应在 3-20 个字符之间');
    return false;
  }
  return true;
};

const validatePassword = () => {
  if (!registerForm.value.password) {
    ElMessage.warning('请输入密码');
    return false;
  }
  if (registerForm.value.password.length < 6 || registerForm.value.password.length > 20) {
    ElMessage.warning('密码长度应在 6-20 个字符之间');
    return false;
  }
  return true;
};

const validateConfirmPassword = () => {
  if (!registerForm.value.confirmPassword) {
    ElMessage.warning('请确认密码');
    return false;
  }
  if (registerForm.value.password !== registerForm.value.confirmPassword) {
    ElMessage.error('密码输入不一致');
    return false;
  }
  return true;
};

const handleAvatarChange = (event) => {
  const file = event.target.files[0];
  if (!file) return;

  if (!file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件');
    return;
  }

  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 5MB');
    return;
  }

  avatarFile.value = file;

  const reader = new FileReader();
  reader.onload = (e) => {
    previewAvatar.value = e.target.result;
  };
  reader.readAsDataURL(file);
  
  ElMessage.success('头像已选择');
};

const triggerFileInput = () => {
  fileInputRef.value.click();
};

const handleRegister = async () => {
  if (!validateUsername()) return;
  if (!validatePassword()) return;
  if (!validateConfirmPassword()) return;

  loading.value = true;

  try {
    const formData = new FormData();
    formData.append('username', registerForm.value.username);
    formData.append('nickname', registerForm.value.username);
    formData.append('password', registerForm.value.password);
    
    if (avatarFile.value) {
      formData.append('avatar', avatarFile.value);
    }

    console.log('正在提交注册信息...');

    const response = await axios.post('http://localhost:8080/user/register', formData, {
      timeout: 10000
    });

    if (response.data.success === true) {
      const userData = response.data.data;
      const token = response.data.token;
      
      if (previewAvatar.value) {
        localStorage.setItem('registeredAvatar', previewAvatar.value);
      }
      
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
        loginTime: new Date().toISOString()
      }));

      localStorage.setItem('token', token);
      
      axios.defaults.headers.common['Authorization'] = `Bearer ${token}`;
      
      ElNotification({
        title: '注册成功',
        message: '欢迎加入 EasyWeibo！',
        type: 'success',
        duration: 2000
      });
      setTimeout(() => {
        router.push('/index');
      }, 1000);
    } else {
      ElMessage.error(response.data.message || '注册失败');
    }
  } catch (error) {
    console.error('注册错误:', error);
    
    if (error.response) {
      const status = error.response.status;
      const msg = error.response.data?.message || '服务器内部错误';
      
      if (status === 500) {
        ElMessage.error('服务器处理出错，请检查后端日志');
      } else {
        ElMessage.error(`注册失败 (${status}): ${msg}`);
      }
    } else if (error.request) {
      ElMessage.error('无法连接到服务器，请检查后端是否启动');
    } else {
      ElMessage.error('请求配置错误');
    }
  } finally {
    loading.value = false;
  }
};

// ... existing code ...

const handleBackToLogin = () => {
  router.push('/login');
};
</script>

<template>
  <div class="register-container">
    <div class="card">
      <div class="title">
        <p>创建你的</p>
        <strong>EasyWeibo</strong>
      </div>

      <div class="center">
        <!-- 头像上传区域 -->
        <div class="avatar-upload" @click="triggerFileInput">
          <img 
            v-if="previewAvatar" 
            :src="previewAvatar" 
            alt="Avatar Preview"
            class="avatar-preview"
          >
          <div v-else class="avatar-placeholder">
            <el-icon :size="60"><Picture /></el-icon>
            <p>点击上传头像</p>
          </div>
          <div class="upload-overlay">
            <el-icon><Upload /></el-icon>
            <span>更换头像</span>
          </div>
        </div>
        
        <!-- 隐藏的文件输入框 -->
        <input 
          ref="fileInputRef"
          type="file" 
          accept="image/*" 
          @change="handleAvatarChange"
          style="display: none;"
        >
        
        <div class="context">
          <div class="register-form">
            <el-input 
              v-model="registerForm.username" 
              placeholder="请输入用户名（3-20个字符）"
              clearable
            >
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
            
            <el-input 
              v-model="registerForm.password" 
              type="password" 
              placeholder="请输入密码（6-20个字符）" 
              show-password
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>

            <el-input 
              v-model="registerForm.confirmPassword" 
              type="password" 
              placeholder="请再次输入密码" 
              show-password
              @keyup.enter="handleRegister"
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
              @click="handleRegister"
              :loading="loading"
              :disabled="loading"
            >
              {{ loading ? '注册中...' : '立即注册' }}
            </el-button>
            <el-button 
              size="large" 
              @click="handleBackToLogin"
              :disabled="loading"
            >
              返回登录
            </el-button>
          </div>
        </div>
      </div>

      <div class="login-link">
        <p>已有账号？<a href="#" @click.prevent="handleBackToLogin">立即登录</a></p>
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

.register-container {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100vh;
  background: url('../assets/img/登录1.jpg') no-repeat center center;
  background-size: cover;
  position: relative;
}

.register-container::before {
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
  min-width: 480px;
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

.avatar-upload {
  position: relative;
  width: 150px;
  height: 150px;
  border-radius: 50%;
  overflow: hidden;
  cursor: pointer;
  border: 3px dashed rgba(255, 255, 255, 0.5);
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.1);
}

.avatar-upload:hover {
  border-color: rgba(255, 255, 255, 0.8);
  transform: scale(1.05);
}

.avatar-upload:hover .upload-overlay {
  opacity: 1;
}

.avatar-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: rgba(255, 255, 255, 0.7);
  gap: 8px;
}

.upload-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  opacity: 0;
  transition: opacity 0.3s ease;
  color: white;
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

.register-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
  min-width: 280px;
}

.register-form :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 12px 15px;
  border-radius: 10px;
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
}

.button .el-button--primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
}

.button .el-button:not(.el-button--primary) {
  background: rgba(255, 255, 255, 0.25);
  border: 1px solid rgba(255, 255, 255, 0.5);
  color: white;
}

.login-link {
  margin-top: 25px;
  text-align: center;
  color: rgba(255, 255, 255, 0.9);
}

.login-link a {
  color: #a0d2ff;
  text-decoration: none;
  margin-left: 5px;
}

@media (max-width: 768px) {
  .card {
    width: 90%;
    padding: 40px 30px;
  }
  .center {
    flex-direction: column;
  }
  .avatar-upload {
    width: 120px;
    height: 120px;
  }
}
</style>