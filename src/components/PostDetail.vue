<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { ArrowLeft, Star, StarFilled, ChatDotRound, Share } from '@element-plus/icons-vue';
import defaultavatar from '../assets/img/默认头像.png';
import axios from 'axios';
import logo from '../assets/img/logo.jpg';
const route = useRoute();
const router = useRouter();

const post = ref({
  id: route.params.id || 1,
  img: route.query.img || '',
  text: route.query.text || '详细内容加载中...',
  author: route.query.author || '作者',
  authorAvatar: defaultavatar,
  category: route.query.category || '分类',
  likes: parseInt(route.query.likes) || 0,
  isLiked: false,
  isFollowed: false,
  publishTime: '2小时前',
  content: '这里是该条微博的详细内容描述。作者在这里分享了更多关于这张照片背后的故事、拍摄技巧或者当时的心情。内容可以很长，支持富文本展示。',
  sharedBy: route.query.sharedBy || null,
  sharedAt: route.query.sharedAt || null
});

const comments = ref([]);

const newComment = ref('');

const showShareDialog = ref(false);
const selectedFriends = ref([]);
const friendList = ref([
  { id: 1, name: '摄影师小王', avatar: defaultavatar },
  { id: 2, name: '旅行家小李', avatar: defaultavatar },
  { id: 3, name: '自然爱好者', avatar: defaultavatar },
  { id: 4, name: 'EasyWeibo小助手', avatar: logo }
]);

const loadComments = () => {
  const savedComments = localStorage.getItem(`comments_post_${post.value.id}`);
  if (savedComments) {
    comments.value = JSON.parse(savedComments);
  } else {
    comments.value = [
      { id: 1, user: '用户A', avatar: defaultavatar, content: '拍得真好看！', time: '10分钟前' },
      { id: 2, user: '用户B', avatar: defaultavatar, content: '求拍摄地点📍', time: '30分钟前' }
    ];
    saveComments();
  }
};

const saveComments = () => {
  localStorage.setItem(`comments_post_${post.value.id}`, JSON.stringify(comments.value));
};
onMounted(() => {
  if (route.query.sharedBy) {
    ElMessage.info(`这是 ${route.query.sharedBy} 分享给你的内容`);
  }
  
  checkLikeStatus();
  loadComments();
});

const handleBack = () => {
  router.back();
};

const checkLikeStatus = async () => {
  try {
    const response = await axios.get('http://localhost:8080/user/has-liked', {
      params: {
        userId: localStorage.getItem('userInfo') ? JSON.parse(localStorage.getItem('userInfo')).id : 0,
        targetId: post.value.id
      }
    });
    
    if (response.data.success && response.data.data.hasLiked) {
      post.value.isLiked = true;
    }
  } catch (error) {
    console.error('检查点赞状态失败:', error);
  }
};

const handleLike = async () => {
  try {
    const userId = localStorage.getItem('userInfo') ? JSON.parse(localStorage.getItem('userInfo')).id : 0;
    
    const response = await axios.post('http://localhost:8080/user/like', null, {
      params: {
        postId: post.value.id,
        userId: userId
      }
    });

    if (response.data.success) {
      // 更新点赞数
      post.value.likes += post.value.isLiked ? -1 : 1;
      // 切换点赞状态
      post.value.isLiked = !post.value.isLiked;
      
      ElMessage.success(post.value.isLiked ? '点赞成功' : '取消点赞成功');
    } else {
      ElMessage.error(response.data.message || '操作失败');
    }
  } catch (error) {
    ElMessage.error('网络错误，请稍后重试');
    console.error('点赞失败:', error);
  }
};

const handleFollow = () => {
  post.value.isFollowed = !post.value.isFollowed;
  
  if (post.value.isFollowed) {
    ElMessage.success('关注成功');
    addFriendToStorage();
  } else {
    ElMessage.success('已取消关注');
    removeFriendFromStorage();
  }
};

const addFriendToStorage = () => {
  const storedFriends = localStorage.getItem('friendsList');
  let friends = storedFriends ? JSON.parse(storedFriends) : [];
  
  const friendExists = friends.some(f => f.name === post.value.author);
  if (!friendExists) {
    friends.push({
      id: Date.now(),
      name: post.value.author,
      avatar: post.value.authorAvatar || defaultavatar,
      lastMsg: '新添加的好友',
      time: '刚刚',
      unread: 0
    });
    localStorage.setItem('friendsList', JSON.stringify(friends));
    
    window.dispatchEvent(new Event('storage'));
  }
};

const removeFriendFromStorage = () => {
  const storedFriends = localStorage.getItem('friendsList');
  if (storedFriends) {
    let friends = JSON.parse(storedFriends);
    friends = friends.filter(f => f.name !== post.value.author);
    localStorage.setItem('friendsList', JSON.stringify(friends));
    
    window.dispatchEvent(new Event('storage'));
  }
};

const submitComment = () => {
  if (!newComment.value.trim()) {
    ElMessage.warning('请输入评论内容');
    return;
  }
  comments.value.unshift({
    id: Date.now(),
    user: '我',
    avatar: defaultavatar,
    content: newComment.value,
    time: '刚刚'
  });
  newComment.value = '';
  saveComments();
  ElMessage.success('评论成功');
  
  window.dispatchEvent(new Event('storage'));
};

const handleShareToFriend = () => {
  showShareDialog.value = true;
};

const confirmShare = () => {
  if (selectedFriends.value.length === 0) {
    ElMessage.warning('请至少选择一位好友');
    return;
  }

  const shareData = {
    postId: post.value.id,
    postImg: post.value.img,
    postText: post.value.text,
    postAuthor: post.value.author,
    postCategory: post.value.category,
    postLikes: post.value.likes,
    sharedBy: '我',
    sharedAt: new Date().toLocaleString()
  };

  const currentMessages = localStorage.getItem('messages');
  let messages = currentMessages ? JSON.parse(currentMessages) : [];

  selectedFriends.value.forEach(friendId => {
    const friend = friendList.value.find(f => f.id === friendId);
    if (friend) {
      messages.push({
        id: Date.now() + Math.random(),
        type: 'share',
        sender: '我',
        receiver: friend.name,
        title: `分享了微博给你`,
        content: post.value.text,
        time: '刚刚',
        isRead: false,
        data: shareData
      });
    }
  });

  localStorage.setItem('messages', JSON.stringify(messages));

  const unreadCount = messages.filter(m => !m.isRead).length;
  localStorage.setItem('unreadMsgCount', unreadCount);
  window.dispatchEvent(new Event('storage'));

  showShareDialog.value = false;
  selectedFriends.value = [];
  ElMessage.success(`已分享给 ${selectedFriends.value.length} 位好友`);
};

const cancelShare = () => {
  showShareDialog.value = false;
  selectedFriends.value = [];
};
</script>

<template>
  <div class="detail-container">
    <div class="header">
      <el-button @click="handleBack" circle>
        <el-icon><ArrowLeft /></el-icon>
      </el-button>
      <span class="title">微博详情</span>
    </div>

    <div class="content-wrapper">
      <div v-if="post.sharedBy" class="share-info-banner">
        <div class="share-info-content">
          <span class="share-icon">🔗</span>
          <span class="share-text">
            由 <strong>{{ post.sharedBy }}</strong> 
            <span v-if="post.sharedAt">于 {{ post.sharedAt }}</span> 
            分享给你
          </span>
        </div>
      </div>

      <div class="post-card">
        <div class="post-header">
          <img :src="post.authorAvatar" alt="" class="author-avatar">
          <div class="author-info">
            <p class="name">{{ post.author }}</p>
            <p class="time">{{ post.publishTime }} · {{ post.category }}</p>
          </div>
          <el-button 
            :type="post.isFollowed ? 'default' : 'primary'" 
            size="small"
            @click="handleFollow"
          >
            {{ post.isFollowed ? '已关注' : '关注' }}
          </el-button>
        </div>

        <div class="post-image" v-if="post.img">
          <img :src="post.img" alt="">
        </div>

        <div class="post-text">
          <h3>{{ post.text }}</h3>
          <p>{{ post.content }}</p>
        </div>

        <div class="post-actions">
          <div class="action-item" @click="handleLike">
            <el-icon :class="{ 'liked': post.isLiked }">
              <StarFilled v-if="post.isLiked" />
              <Star v-else />
            </el-icon>
            <span>{{ post.likes }}</span>
          </div>
          <div class="action-item">
            <el-icon><ChatDotRound /></el-icon>
            <span>{{ comments.length }}</span>
          </div>
          <div class="action-item" @click="handleShareToFriend">
            <el-icon><Share /></el-icon>
            <span>分享</span>
          </div>
        </div>
      </div>

      <div class="comments-section">
        <h4>评论 ({{ comments.length }})</h4>
        <div class="comment-list">
          <div v-for="comment in comments" :key="comment.id" class="comment-item">
            <img :src="comment.avatar" alt="" class="comment-avatar">
            <div class="comment-content">
              <div class="comment-header">
                <span class="user-name">{{ comment.user }}</span>
                <span class="comment-time">{{ comment.time }}</span>
              </div>
              <p class="comment-text">{{ comment.content }}</p>
            </div>
          </div>
        </div>

        <div class="comment-input-area">
          <el-input
            v-model="newComment"
            type="textarea"
            :rows="3"
            placeholder="写下你的评论..."
          />
          <div class="input-actions">
            <el-button type="primary" @click="submitComment">发表评论</el-button>
          </div>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="showShareDialog"
      title="分享给好友"
      width="400px"
      :close-on-click-modal="false"
    >
      <div class="share-dialog-content">
        <el-checkbox-group v-model="selectedFriends" class="friend-checkbox-group">
          <div v-for="friend in friendList" :key="friend.id" class="friend-option">
            <el-checkbox :label="friend.id">
              <div class="friend-item">
                <img :src="friend.avatar" alt="" class="friend-avatar">
                <span class="friend-name">{{ friend.name }}</span>
              </div>
            </el-checkbox>
          </div>
        </el-checkbox-group>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="cancelShare">取消</el-button>
          <el-button type="primary" @click="confirmShare">确认分享</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.detail-container {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20px;
}

.header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
  max-width: 800px;
  margin-left: auto;
  margin-right: auto;
}

.title {
  font-size: 18px;
  font-weight: 600;
}

.content-wrapper {
  max-width: 800px;
  margin: 0 auto;
}

.share-info-banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 15px 20px;
  margin-bottom: 20px;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.share-info-content {
  display: flex;
  align-items: center;
  gap: 10px;
  color: #fff;
}

.share-icon {
  font-size: 20px;
}

.share-text {
  font-size: 14px;
  line-height: 1.6;
}

.share-text strong {
  font-weight: 600;
}

.post-card {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
  margin-bottom: 20px;
}

.post-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 15px;
}

.author-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
}

.author-info {
  flex: 1;
}

.name {
  font-weight: 600;
  font-size: 15px;
}

.time {
  font-size: 12px;
  color: #909399;
}

.post-image img {
  width: 100%;
  border-radius: 8px;
  margin-bottom: 15px;
}

.post-text h3 {
  margin-bottom: 10px;
  font-size: 18px;
}

.post-text p {
  color: #606266;
  line-height: 1.6;
}

.post-actions {
  display: flex;
  justify-content: space-around;
  margin-top: 20px;
  padding-top: 15px;
  border-top: 1px solid #f0f0f0;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 5px;
  cursor: pointer;
  color: #909399;
}

.action-item .liked {
  color: #e6a23c;
}

.comments-section {
  background: #fff;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.05);
}

.comment-item {
  display: flex;
  gap: 10px;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f5f5f5;
}

.comment-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  margin-bottom: 4px;
}

.user-name {
  font-weight: 600;
}

.comment-time {
  color: #909399;
}

.comment-text {
  font-size: 14px;
  color: #606266;
}

.input-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 10px;
}

.share-dialog-content {
  padding: 10px 0;
}

.friend-checkbox-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.friend-option {
  width: 100%;
}

.friend-option :deep(.el-checkbox) {
  width: 100%;
  height: auto;
  margin-right: 0;
}

.friend-option :deep(.el-checkbox__label) {
  padding-left: 8px;
  width: 100%;
}

.friend-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px;
  border-radius: 8px;
  transition: background 0.2s;
}

.friend-item:hover {
  background: #f5f7fa;
}

.friend-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
}

.friend-name {
  font-size: 14px;
  color: #303133;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
