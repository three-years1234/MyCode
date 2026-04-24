NEW_FILE_CODE
<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { ArrowLeft, Picture, Upload } from '@element-plus/icons-vue';
import defaultavatar from '../assets/img/默认头像.png';

const router = useRouter();
const publishForm = ref({
  text: '',
  image: null,
  imagePreview: '',
  category: '摄影'
});

const userInfo = ref({
  username: '用户',
  avatar: defaultavatar
});

const categories = ref(['摄影', '旅行', '自然', '城市', '生活', '美食', '艺术', '其他']);

const getCurrentUserId = () => {
  const storedUserInfo = localStorage.getItem('userInfo');
  if (storedUserInfo) {
    const user = JSON.parse(storedUserInfo);
    return user.id || user.username;
  }
  return 'guest';
};

const uploadImage = (event) => {
  const file = event.target.files[0];
  if (file) {
    if (file.size > 5 * 1024 * 1024) {
      ElMessage.error('图片大小不能超过 5MB');
      return;
    }
    
    const reader = new FileReader();
    reader.onload = (e) => {
      publishForm.value.image = file;
      publishForm.value.imagePreview = e.target.result;
    };
    reader.readAsDataURL(file);
  }
};

const removeImage = () => {
  publishForm.value.image = null;
  publishForm.value.imagePreview = '';
};

const validateForm = () => {
  if (!publishForm.value.text.trim() && !publishForm.value.image) {
    ElMessage.warning('请输入内容');
    return false;
  }
  return true;
};

const handlePublish = () => {
  if (!validateForm()) {
    return;
  }

  ElMessageBox.confirm(
    '确定要发布这条作品吗？',
    '发布确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'info'
    }
  ).then(() => {
    const userId = getCurrentUserId();
    
    const newPost = {
      id: Date.now(),
      text: publishForm.value.text,
      img: publishForm.value.imagePreview || '',
      category: publishForm.value.category,
      author: userInfo.value.username,
      authorAvatar: userInfo.value.avatar,
      likes: 0,
      isLiked: false,
      isFollowed: false,
      publishTime: new Date().toLocaleString(),
      isSelfPublished: false,
      userId: userId
    };

    let publishedPosts = JSON.parse(localStorage.getItem('publishedPosts') || '[]');
    publishedPosts.unshift(newPost);
    localStorage.setItem('publishedPosts', JSON.stringify(publishedPosts));

    window.dispatchEvent(new Event('storage'));

    ElMessage.success('发布成功！');
    
    setTimeout(() => {
      router.push('/index');
    }, 500);
  }).catch(() => {});
};

const goBack = () => {
  if (publishForm.value.text || publishForm.value.image) {
    ElMessageBox.confirm(
      '当前内容还未发布，确定要离开吗？',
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
    userInfo.value.id = user.id || user.username;
  }
});
</script>

<template>
  <div class="publish-container">
    <div class="publish-header">
      <el-button @click="goBack" circle>
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <span class="title">发布作品</span>
    </div>

    <div class="publish-content">
      <div class="user-info">
        <img :src="userInfo.avatar" alt="" class="avatar">
        <div class="user-details">
          <p class="username">{{ userInfo.username }}</p>
          <p class="publish-tip">分享你的精彩瞬间</p>
        </div>
      </div>

      <div class="text-area">
        <el-input
          v-model="publishForm.text"
          type="textarea"
          :rows="6"
          placeholder="分享此刻的心情、故事或想法..."
          maxlength="500"
          show-word-limit
        />
      </div>

      <div class="image-upload-area">
        <div v-if="publishForm.imagePreview" class="image-preview">
          <img :src="publishForm.imagePreview" alt="Preview">
          <div class="image-overlay">
            <el-button 
              type="danger" 
              size="small" 
              circle 
              @click="removeImage"
              class="remove-btn"
            >
              ×
            </el-button>
          </div>
        </div>

        <div v-else class="upload-placeholder" @click="$refs.fileInput.click()">
          <el-icon class="upload-icon"><Picture /></el-icon>
          <p class="upload-text">点击上传图片</p>
          <p class="upload-hint">支持 JPG、PNG 格式，不超过 5MB</p>
          <input 
            ref="fileInput" 
            type="file" 
            accept="image/*" 
            @change="uploadImage" 
            style="display: none"
          >
        </div>
      </div>

      <div class="category-select">
        <span class="label">作品分类：</span>
        <el-select v-model="publishForm.category" placeholder="选择分类" size="default">
          <el-option
            v-for="cat in categories"
            :key="cat"
            :label="cat"
            :value="cat"
          />
        </el-select>
      </div>

      <div class="publish-actions">
        <el-button 
          type="primary" 
          size="large" 
          @click="handlePublish"
          :disabled="!publishForm.text.trim() && !publishForm.image"
        >
          发布作品
        </el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.publish-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20px;
}

.publish-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
  max-width: 800px;
  margin-left: auto;
  margin-right: auto;
  background: #fff;
  padding: 15px 20px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.title {
  font-size: 18px;
  font-weight: 600;
}

.publish-content {
  max-width: 800px;
  margin: 0 auto;
  background: #fff;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  object-fit: cover;
}

.user-details {
  flex: 1;
}

.username {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.publish-tip {
  font-size: 13px;
  color: #909399;
}

.text-area {
  margin-bottom: 20px;
}

.text-area :deep(.el-textarea__inner) {
  border-radius: 12px;
  font-size: 15px;
  line-height: 1.6;
}

.image-upload-area {
  margin-bottom: 20px;
}

.image-preview {
  position: relative;
  width: 100%;
  max-height: 400px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.image-preview img {
  width: 100%;
  height: auto;
  display: block;
}

.image-overlay {
  position: absolute;
  top: 10px;
  right: 10px;
}

.remove-btn {
  background: rgba(0, 0, 0, 0.6);
  border: none;
  color: #fff;
  width: 32px;
  height: 32px;
  font-size: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.remove-btn:hover {
  background: rgba(245, 108, 108, 0.9);
}

.upload-placeholder {
  border: 2px dashed #dcdfe6;
  border-radius: 12px;
  padding: 40px 20px;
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

.category-select {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 24px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.label {
  font-size: 14px;
  color: #606266;
  font-weight: 500;
}

.publish-actions {
  display: flex;
  justify-content: center;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.publish-actions .el-button {
  min-width: 200px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 500;
}
</style>