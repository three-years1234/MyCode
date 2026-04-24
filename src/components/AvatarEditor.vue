
<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { ArrowLeft, Upload, Picture, Check, RefreshLeft } from '@element-plus/icons-vue';
import defaultavatar from '../assets/img/默认头像.png';
import pic1 from '../assets/img/风景1.jpg';
import pic2 from '../assets/img/风景2.jpg';
import pic3 from '../assets/img/风景3.jpg';
import axios from 'axios';

const router = useRouter();
const currentAvatar = ref(defaultavatar);
const selectedAvatar = ref('');
const customAvatar = ref('');
const customAvatarFile = ref(null);
const activeTab = ref('preset');
const saving = ref(false);

const presetAvatars = ref([
  defaultavatar,
  pic1,
  pic2,
  pic3
]);

const userInfo = ref({
  username: '用户',
  avatar: defaultavatar
});

const selectPresetAvatar = (avatar) => {
  selectedAvatar.value = avatar;
  customAvatar.value = '';
  customAvatarFile.value = null;
};

const uploadCustomAvatar = (event) => {
  const file = event.target.files[0];
  if (!file) return;

  if (!file.type.startsWith('image/')) {
    ElMessage.error('请选择图片文件');
    return;
  }

  if (file.size > 2 * 1024 * 1024) {
    ElMessage.error('头像大小不能超过 2MB');
    return;
  }

  customAvatarFile.value = file;

  const reader = new FileReader();
  reader.onload = (e) => {
    customAvatar.value = e.target.result;
    selectedAvatar.value = '';
    activeTab.value = 'custom';
  };
  reader.readAsDataURL(file);
  
  ElMessage.success('头像已选择');
};

const resetSelection = () => {
  selectedAvatar.value = '';
  customAvatar.value = '';
  customAvatarFile.value = null;
};

const handleSaveAvatar = async () => {
  const newAvatar = customAvatar.value || selectedAvatar.value;
  
  if (!newAvatar) {
    ElMessage.warning('请先选择或上传头像');
    return;
  }

  ElMessageBox.confirm(
    '确定要修改头像吗？',
    '提示',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(async () => {
    saving.value = true;
    
    try {
      let avatarUrl = newAvatar;
      
      if (customAvatarFile.value) {
        const formData = new FormData();
        formData.append('avatar', customAvatarFile.value);
        formData.append('username', userInfo.value.username);
        
        const response = await axios.post('http://localhost:8080/user/updateAvatar', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        });
        
        if (response.data.success) {
          avatarUrl = response.data.data.avatar || newAvatar;
        }
      }
      
      userInfo.value.avatar = avatarUrl;
      currentAvatar.value = avatarUrl;
      
      const storedUserInfo = localStorage.getItem('userInfo');
      if (storedUserInfo) {
        const user = JSON.parse(storedUserInfo);
        user.avatar = avatarUrl;
        localStorage.setItem('userInfo', JSON.stringify(user));
      }
      
      window.dispatchEvent(new Event('storage'));
      
      ElMessage.success('头像修改成功！');
      
      setTimeout(() => {
        router.back();
      }, 500);
    } catch (error) {
      console.error('头像上传失败:', error);
      ElMessage.error('头像上传失败，请稍后重试');
    } finally {
      saving.value = false;
    }
  }).catch(() => {});
};

const goBack = () => {
  if (selectedAvatar.value || customAvatar.value) {
    ElMessageBox.confirm(
      '当前修改还未保存，确定要离开吗？',
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    ).then(() => {
      router.back();
    }).catch(() => {});
  } else {
    router.back();
  }
};

onMounted(() => {
  const storedUserInfo = localStorage.getItem('userInfo');
  if (storedUserInfo) {
    const user = JSON.parse(storedUserInfo);
    userInfo.value.username = user.username || '用户';
    userInfo.value.avatar = user.avatar || defaultavatar;
    currentAvatar.value = userInfo.value.avatar;
  } else {
    currentAvatar.value = defaultavatar;
  }
});
</script>

<template>
  <div class="avatar-editor-container">
    <div class="editor-header">
      <el-button @click="goBack" circle>
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <span class="title">修改头像</span>
    </div>

    <div class="editor-content">
      <div class="current-avatar-section">
        <h3 class="section-title">当前头像</h3>
        <div class="current-avatar-wrapper">
          <img :src="currentAvatar" alt="Current Avatar" class="current-avatar">
          <div class="avatar-badge">
            <el-icon><Check /></el-icon>
          </div>
        </div>
        <p class="username">{{ userInfo.username }}</p>
      </div>

      <div class="avatar-tabs">
        <el-tabs v-model="activeTab" class="custom-tabs">
          <el-tab-pane label="预设头像" name="preset">
            <div class="preset-grid">
              <div 
                v-for="(avatar, index) in presetAvatars" 
                :key="index"
                class="avatar-option"
                :class="{ 'selected': selectedAvatar === avatar }"
                @click="selectPresetAvatar(avatar)"
              >
                <img :src="avatar" alt="">
                <div v-if="selectedAvatar === avatar" class="selected-overlay">
                  <el-icon class="check-icon"><Check /></el-icon>
                </div>
              </div>
            </div>
          </el-tab-pane>

          <el-tab-pane label="自定义上传" name="custom">
            <div class="upload-section">
              <div v-if="!customAvatar" class="upload-placeholder" @click="$refs.fileInput.click()">
                <el-icon class="upload-icon"><Upload /></el-icon>
                <p class="upload-text">点击上传头像</p>
                <p class="upload-hint">支持 JPG、PNG 格式，不超过 2MB</p>
                <input 
                  ref="fileInput" 
                  type="file" 
                  accept="image/*" 
                  @change="uploadCustomAvatar" 
                  style="display: none"
                >
              </div>

              <div v-else class="custom-preview">
                <img :src="customAvatar" alt="Custom Avatar" class="preview-image">
                <div class="preview-actions">
                  <el-button @click="resetSelection" size="small">
                    <el-icon><RefreshLeft /></el-icon>
                    重新选择
                  </el-button>
                </div>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>

      <div class="preview-section">
        <h3 class="section-title">效果预览</h3>
        <div class="preview-container">
          <div class="preview-item">
            <img :src="customAvatar || selectedAvatar || currentAvatar" alt="Preview" class="preview-large">
            <span class="preview-label">大头像</span>
          </div>
          <div class="preview-item">
            <img :src="customAvatar || selectedAvatar || currentAvatar" alt="Preview" class="preview-medium">
            <span class="preview-label">中头像</span>
          </div>
          <div class="preview-item">
            <img :src="customAvatar || selectedAvatar || currentAvatar" alt="Preview" class="preview-small">
            <span class="preview-label">小头像</span>
          </div>
        </div>
      </div>

      <div class="action-buttons">
        <el-button @click="goBack" size="large" :disabled="saving">取消</el-button>
        <el-button 
          type="primary" 
          size="large" 
          @click="handleSaveAvatar"
          :disabled="(!selectedAvatar && !customAvatar) || saving"
          :loading="saving"
        >
          {{ saving ? '保存中...' : '保存头像' }}
        </el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.avatar-editor-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20px;
}

.editor-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 30px;
  max-width: 900px;
  margin-left: auto;
  margin-right: auto;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  padding: 15px 20px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.title {
  font-size: 18px;
  font-weight: 600;
}

.editor-content {
  max-width: 900px;
  margin: 0 auto;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 16px;
  padding: 30px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.current-avatar-section {
  text-align: center;
  margin-bottom: 40px;
  padding-bottom: 30px;
  border-bottom: 2px solid #f0f0f0;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  text-align: left;
}

.current-avatar-wrapper {
  position: relative;
  display: inline-block;
  margin-bottom: 15px;
}

.current-avatar {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid #409eff;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
}

.avatar-badge {
  position: absolute;
  bottom: 5px;
  right: 5px;
  width: 32px;
  height: 32px;
  background: #67c23a;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 3px solid #fff;
}

.avatar-badge .el-icon {
  color: #fff;
  font-size: 16px;
}

.username {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.avatar-tabs {
  margin-bottom: 40px;
}

.custom-tabs :deep(.el-tabs__header) {
  margin-bottom: 20px;
}

.custom-tabs :deep(.el-tabs__item) {
  font-size: 15px;
  font-weight: 500;
}

.preset-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(100px, 1fr));
  gap: 20px;
  padding: 10px;
}

.avatar-option {
  position: relative;
  width: 100px;
  height: 100px;
  margin: 0 auto;
  border-radius: 50%;
  overflow: hidden;
  cursor: pointer;
  border: 3px solid #e4e7ed;
  transition: all 0.3s ease;
}

.avatar-option:hover {
  border-color: #409eff;
  transform: scale(1.05);
}

.avatar-option.selected {
  border-color: #409eff;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.2);
}

.avatar-option img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.selected-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(64, 158, 255, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
}

.check-icon {
  font-size: 32px;
  color: #fff;
}

.upload-section {
  padding: 20px;
}

.upload-placeholder {
  border: 2px dashed #dcdfe6;
  border-radius: 12px;
  padding: 50px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #fafafa;
}

.upload-placeholder:hover {
  border-color: #409eff;
  background: #f0f7ff;
}

.upload-icon {
  font-size: 48px;
  color: #c0c4cc;
  margin-bottom: 12px;
}

.upload-text {
  font-size: 15px;
  color: #606266;
  margin-bottom: 8px;
}

.upload-hint {
  font-size: 12px;
  color: #909399;
}

.custom-preview {
  text-align: center;
}

.preview-image {
  width: 200px;
  height: 200px;
  border-radius: 50%;
  object-fit: cover;
  border: 4px solid #409eff;
  margin-bottom: 20px;
}

.preview-actions {
  display: flex;
  justify-content: center;
  gap: 10px;
}

.preview-section {
  margin-bottom: 30px;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 12px;
}

.preview-container {
  display: flex;
  justify-content: space-around;
  align-items: flex-end;
  gap: 30px;
  flex-wrap: wrap;
}

.preview-item {
  text-align: center;
}

.preview-large {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.preview-medium {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.preview-small {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.preview-label {
  display: block;
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  padding-top: 20px;
  border-top: 2px solid #f0f0f0;
}

.action-buttons .el-button {
  min-width: 120px;
  border-radius: 10px;
  font-size: 15px;
}
</style>