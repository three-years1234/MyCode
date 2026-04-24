<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElNotification } from 'element-plus';
import { Lock, ArrowLeft } from '@element-plus/icons-vue';
import axios from 'axios';

const router = useRouter();

const passwordForm = ref({
  username: '',
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
});

const loading = ref(false);

const validateForm = () => {
  if (!passwordForm.value.username.trim()) {
    ElMessage.warning('请输入用户名');
    return false;
  }

  if (!passwordForm.value.oldPassword) {
    ElMessage.warning('请输入旧密码');
    return false;
  }

  if (!passwordForm.value.newPassword) {
    ElMessage.warning('请输入新密码');
    return false;
  }

  if (passwordForm.value.newPassword.length < 6) {
    ElMessage.warning('新密码长度至少6位');
    return false;
  }

  if (!passwordForm.value.confirmPassword) {
    ElMessage.warning('请确认新密码');
    return false;
  }

  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.warning('两次输入的新密码不一致');
    return false;
  }

  if (passwordForm.value.oldPassword === passwordForm.value.newPassword) {
    ElMessage.warning('新密码不能与旧密码相同');
    return false;
  }

  return true;
};

const handleChangePassword = async () => {
  if (!validateForm()) {
    return;
  }

  loading.value = true;

  try {
    const response = await axios.post('http://localhost:8080/user/change-password', null, {
      params: {
        username: passwordForm.value.username,
        oldPassword: passwordForm.value.oldPassword,
        newPassword: passwordForm.value.newPassword
      }
    });

    if (response.data.success === true) {
      ElNotification({
        title: '修改成功',
        message: '密码修改成功，请使用新密码登录',
        type: 'success',
        duration: 3000
      });

      setTimeout(() => {
        router.push('/login');
      }, 1500);
    } else {
      ElMessage.error(response.data.message || '密码修改失败');
    }
  } catch (error) {
    if (error.response && error.response.data && error.response.data.message) {
      ElMessage.error(error.response.data.message);
    } else {
      ElMessage.error('操作失败，请稍后重试');
    }
    console.error('Change password error:', error);
  } finally {
    loading.value = false;
  }
};

const handleBackToLogin = () => {
  router.push('/login');
};

const handleKeyPress = (event) => {
  if (event.key === 'Enter') {
    handleChangePassword();
  }
};
</script>

<template>
  <div class="change-password-container">
    <div class="card">
      <div class="header">
        <el-button 
          class="back-btn" 
          @click="handleBackToLogin"
          :icon="ArrowLeft"
          circle
        />
        <div class="title">
          <p>修改密码</p>
          <strong>EasyWeibo</strong>
        </div>
      </div>

      <div class="content">
        <div class="instruction">
          <p>请输入您的用户名和密码信息</p>
          <p class="sub-text">修改后请使用新密码登录</p>
        </div>

        <div class="form-section">
          <el-input 
            v-model="passwordForm.username" 
            placeholder="请输入用户名"
            clearable
            @keyup.enter="handleKeyPress"
            :prefix-icon="Lock"
            size="large"
          >
          </el-input>

          <el-input 
            v-model="passwordForm.oldPassword" 
            type="password"
            placeholder="请输入旧密码"
            show-password
            @keyup.enter="handleKeyPress"
            :prefix-icon="Lock"
            size="large"
          >
          </el-input>
          
          <el-input 
            v-model="passwordForm.newPassword" 
            type="password"
            placeholder="请输入新密码（至少6位）"
            show-password
            @keyup.enter="handleKeyPress"
            :prefix-icon="Lock"
            size="large"
          >
          </el-input>

          <el-input 
            v-model="passwordForm.confirmPassword" 
            type="password"
            placeholder="请再次输入新密码"
            show-password
            @keyup.enter="handleChangePassword"
            :prefix-icon="Lock"
            size="large"
          >
          </el-input>
          
          <el-button 
            type="primary" 
            size="large" 
            @click="handleChangePassword"
            :loading="loading"
            :disabled="loading"
            class="submit-btn"
          >
            {{ loading ? '修改中...' : '确认修改' }}
          </el-button>
        </div>
      </div>

      <div class="footer">
        <p>想起密码了？<a href="#" @click.prevent="handleBackToLogin">返回登录</a></p>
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

.change-password-container {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100vh;
  background: url('../assets/img/登录1.jpg') no-repeat center center;
  background-size: cover;
  position: relative;
}

.change-password-container::before {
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
  min-width: 500px;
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

.header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
  width: 100%;
}

.back-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  transition: all 0.3s ease;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateX(-3px);
}

.title {
  display: flex;
  flex-direction: column;
  gap: 5px;
  color: white;
  text-align: center;
  flex: 1;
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

.content {
  width: 100%;
  display: flex;
  flex-direction: column;
  gap: 30px;
}

.instruction {
  text-align: center;
  color: white;
}

.instruction p {
  font-size: 16px;
  margin: 5px 0;
  opacity: 0.95;
}

.instruction .sub-text {
  font-size: 14px;
  opacity: 0.7;
}

.form-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
  width: 100%;
}

.form-section :deep(.el-input) {
  --el-input-border-radius: 10px;
}

.form-section :deep(.el-input__wrapper) {
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  padding: 12px 15px;
  transition: all 0.3s ease;
}

.form-section :deep(.el-input__wrapper:hover) {
  background: rgba(255, 255, 255, 1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.form-section :deep(.el-input__wrapper.is-focus) {
  background: rgba(255, 255, 255, 1);
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.3);
}

.submit-btn {
  width: 100%;
  border-radius: 10px;
  font-weight: 500;
  font-size: 16px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  margin-top: 10px;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5);
}

.submit-btn:active:not(:disabled) {
  transform: translateY(0);
}

.footer {
  margin-top: 25px;
  text-align: center;
}

.footer p {
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
}

.footer a {
  color: #a0d2ff;
  text-decoration: none;
  font-weight: 500;
  transition: all 0.3s ease;
  margin-left: 5px;
}

.footer a:hover {
  color: #fff;
  text-shadow: 0 0 10px rgba(255, 255, 255, 0.5);
}

@media (max-width: 768px) {
  .card {
    min-width: auto;
    width: 90%;
    padding: 40px 30px;
  }

  .title strong {
    font-size: 36px;
  }

  .header {
    gap: 15px;
  }
}
</style>