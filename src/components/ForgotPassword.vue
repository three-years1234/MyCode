<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElNotification } from 'element-plus';
import { Phone, ArrowLeft } from '@element-plus/icons-vue';
import axios from 'axios';

const router = useRouter();

const phoneForm = ref({
  phone: ''
});

const loading = ref(false);
const resultVisible = ref(false);
const passwordInfo = ref('');

const validatePhone = (phone) => {
  const phoneRegex = /^1[3-9]\d{9}$/;
  return phoneRegex.test(phone);
};

const handleForgotPassword = async () => {
  if (!phoneForm.value.phone.trim()) {
    ElMessage.warning('请输入手机号');
    return;
  }

  if (!validatePhone(phoneForm.value.phone)) {
    ElMessage.warning('请输入正确的手机号格式');
    return;
  }

  loading.value = true;

  try {
    const response = await axios.post('http://localhost:8080/user/forgot-password', null, {
      params: {
        phone: phoneForm.value.phone
      }
    });

    if (response.data.success === true) {
      passwordInfo.value = response.data.data.password;
      resultVisible.value = true;
      
      ElNotification({
        title: '密码找回成功',
        message: '密码已显示在下方，请妥善保管',
        type: 'success',
        duration: 3000
      });
    } else {
      ElMessage.error(response.data.message || '手机号不存在');
    }
  } catch (error) {
    if (error.response && error.response.data && error.response.data.message) {
      ElMessage.error(error.response.data.message);
    } else {
      ElMessage.error('操作失败，请稍后重试');
    }
    console.error('Forgot password error:', error);
  } finally {
    loading.value = false;
  }
};

const handleBackToLogin = () => {
  router.push('/login');
};

const handleKeyPress = (event) => {
  if (event.key === 'Enter') {
    handleForgotPassword();
  }
};

const copyPassword = () => {
  navigator.clipboard.writeText(passwordInfo.value).then(() => {
    ElMessage.success('密码已复制到剪贴板');
  }).catch(() => {
    ElMessage.error('复制失败，请手动复制');
  });
};
</script>

<template>
  <div class="forgot-password-container">
    <div class="card">
      <div class="header">
        <el-button 
          class="back-btn" 
          @click="handleBackToLogin"
          :icon="ArrowLeft"
          circle
        />
        <div class="title">
          <p>找回密码</p>
          <strong>EasyWeibo</strong>
        </div>
      </div>

      <div class="content">
        <div class="instruction">
          <p>请输入您注册时使用的手机号</p>
          <p class="sub-text">系统将为您找回对应的密码</p>
        </div>

        <div class="form-section">
          <el-input 
            v-model="phoneForm.phone" 
            placeholder="请输入手机号"
            clearable
            @keyup.enter="handleKeyPress"
            :prefix-icon="Phone"
            size="large"
          >
          </el-input>
          
          <el-button 
            type="primary" 
            size="large" 
            @click="handleForgotPassword"
            :loading="loading"
            :disabled="loading"
            class="submit-btn"
          >
            {{ loading ? '查询中...' : '找回密码' }}
          </el-button>
        </div>

        <div v-if="resultVisible" class="result-section">
          <div class="result-card">
            <div class="result-header">
              <span class="result-title">您的密码</span>
              <el-button 
                size="small" 
                @click="copyPassword"
                type="primary"
                link
              >
                复制
              </el-button>
            </div>
            <div class="password-display">
              {{ passwordInfo }}
            </div>
            <p class="result-tip">请妥善保管您的密码，建议登录后及时修改</p>
          </div>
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

.forgot-password-container {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100vh;
  background: url('../assets/img/登录1.jpg') no-repeat center center;
  background-size: cover;
  position: relative;
}

.forgot-password-container::before {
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
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.5);
}

.submit-btn:active:not(:disabled) {
  transform: translateY(0);
}

.result-section {
  width: 100%;
  animation: fadeIn 0.4s ease-out;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.result-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

.result-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.result-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.password-display {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 8px;
  font-family: 'Courier New', monospace;
  font-size: 18px;
  color: #333;
  word-break: break-all;
  border: 1px solid #e4e7ed;
  margin-bottom: 10px;
}

.result-tip {
  font-size: 12px;
  color: #909399;
  margin: 0;
  text-align: center;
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