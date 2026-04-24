NEW_FILE_CODE
<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ArrowLeft, Picture, ChatDotRound, Star, StarFilled } from '@element-plus/icons-vue';
import { ElMessage } from 'element-plus';
import defaultavatar from '../assets/img/默认头像.png';

const router = useRouter();
const userInfo = ref({
  username: '用户',
  avatar: defaultavatar
});
const myPosts = ref([]);

const loadMyPosts = () => {
  const stored = localStorage.getItem('publishedPosts');
  if (stored) {
    myPosts.value = JSON.parse(stored);
  }
};

const viewDetail = (item) => {
  router.push({
    path: `/post/${item.id}`,
    query: {
      img: item.img,
      text: item.text,
      author: item.author,
      category: item.category,
      likes: item.likes
    }
  });
};

const formatLikes = (num) => {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w';
  }
  if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k';
  }
  return num;
};

const goBack = () => {
  router.back();
};

onMounted(() => {
  const storedUserInfo = localStorage.getItem('userInfo');
  if (storedUserInfo) {
    const user = JSON.parse(storedUserInfo);
    userInfo.value.username = user.username || '用户';
    userInfo.value.avatar = user.avatar || defaultavatar;
  }
  loadMyPosts();
  
  window.addEventListener('storage', loadMyPosts);
});
</script>

<template>
  <div class="space-container">
    <div class="space-header">
      <el-button @click="goBack" circle>
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <span class="title">个人空间</span>
    </div>

    <div class="profile-section">
      <img :src="userInfo.avatar" alt="" class="profile-avatar">
      <div class="profile-info">
        <h2 class="profile-name">{{ userInfo.username }}</h2>
        <p class="profile-stats">
          <span>作品 {{ myPosts.length }}</span>
        </p>
      </div>
    </div>

    <div class="my-posts">
      <h3 class="section-title">我的作品</h3>
      
      <div v-if="myPosts.length === 0" class="empty-posts">
        <el-empty description="还没有发布作品" />
        <el-button type="primary" @click="router.push('/publish')">
          去发布
        </el-button>
      </div>

      <div v-else class="posts-grid">
        <div 
          v-for="post in myPosts" 
          :key="post.id" 
          class="post-card"
          @click="viewDetail(post)"
        >
          <div class="post-image" v-if="post.img">
            <img :src="post.img" alt="">
          </div>
          <div class="post-content">
            <p class="post-text">{{ post.text }}</p>
            <div class="post-meta">
              <span class="post-category">{{ post.category }}</span>
              <span class="post-time">{{ post.publishTime }}</span>
            </div>
            <div class="post-stats">
              <span class="stat-item">
                <el-icon><Star /></el-icon>
                {{ formatLikes(post.likes) }}
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.space-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20px;
}

.space-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
  max-width: 1200px;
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

.profile-section {
  max-width: 1200px;
  margin: 0 auto 30px;
  background: #fff;
  padding: 30px;
  border-radius: 16px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  gap: 20px;
}

.profile-avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  object-fit: cover;
  border: 3px solid #409eff;
}

.profile-info {
  flex: 1;
}

.profile-name {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}

.profile-stats {
  font-size: 14px;
  color: #909399;
}

.profile-stats span {
  margin-right: 20px;
}

.my-posts {
  max-width: 1200px;
  margin: 0 auto;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  padding-left: 10px;
  border-left: 4px solid #409eff;
}

.empty-posts {
  text-align: center;
  padding: 60px 20px;
  background: #fff;
  border-radius: 16px;
}

.posts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.post-card {
  background: #fff;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  cursor: pointer;
  transition: all 0.3s ease;
}

.post-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.post-image {
  width: 100%;
  height: 200px;
  overflow: hidden;
}

.post-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.post-card:hover .post-image img {
  transform: scale(1.05);
}

.post-content {
  padding: 16px;
}

.post-text {
  font-size: 15px;
  color: #303133;
  line-height: 1.6;
  margin-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  font-size: 12px;
  color: #909399;
}

.post-category {
  background: #f0f0f0;
  padding: 2px 8px;
  border-radius: 10px;
}

.post-stats {
  display: flex;
  gap: 15px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #909399;
}

.stat-item .el-icon {
  font-size: 16px;
}
</style>