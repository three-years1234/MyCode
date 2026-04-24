<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue';
import defaultavatar from '../assets/img/默认头像.png';
import logo from '../assets/img/logo.jpg';

const router = useRouter();
const selectedMessage = ref(null);

const messages = ref([]);

const loadMessages = () => {
  const storedMessages = localStorage.getItem('messages');
  if (storedMessages) {
    messages.value = JSON.parse(storedMessages);
  } else {
    messages.value = [
      { id: 1, type: 'friend', sender: '摄影师小王', avatar: defaultavatar, title: '点赞了你的微博', content: '你的作品真棒！', time: '10分钟前', isRead: false },
      { id: 2, type: 'system', sender: 'EasyWeibo官方', avatar: logo, title: '欢迎加入', content: '欢迎加入 EasyWeibo 大家庭！', time: '1小时前', isRead: false },
      { id: 3, type: 'friend', sender: '旅行家小李', avatar: defaultavatar, title: '评论了你的微博', content: '求拍摄地点📍', time: '昨天', isRead: true }
    ];
    localStorage.setItem('messages', JSON.stringify(messages.value));
  }
};

const unreadCount = computed(() => messages.value.filter(m => !m.isRead).length);

const syncUnreadCount = () => {
  localStorage.setItem('unreadMsgCount', unreadCount.value);
  window.dispatchEvent(new Event('storage'));
};

const handleDeleteMessage = (event, msg) => {
  event.preventDefault();
  
  ElMessageBox.confirm(
    `确定要删除来自 "${msg.sender}" 的这条消息吗？`,
    '删除确认',
    {
      confirmButtonText: '是',
      cancelButtonText: '否',
      type: 'warning',
    }
  )
    .then(() => {
      messages.value = messages.value.filter(m => m.id !== msg.id);
      localStorage.setItem('messages', JSON.stringify(messages.value));
      syncUnreadCount();
      ElMessage.success('消息已删除');
    })
    .catch(() => {});
};

const selectMessage = (msg) => {
  selectedMessage.value = msg;
  if (!msg.isRead) {
    msg.isRead = true;
    syncUnreadCount();
    localStorage.setItem('messages', JSON.stringify(messages.value));
  }
};

const handleViewSharedPost = (msg) => {
  if (msg.type === 'share' && msg.data) {
    router.push({
      path: `/post/${msg.data.postId}`,
      query: {
        img: msg.data.postImg,
        text: msg.data.postText,
        author: msg.data.postAuthor,
        category: msg.data.postCategory,
        likes: msg.data.postLikes,
        sharedBy: msg.data.sharedBy,
        sharedAt: msg.data.sharedAt
      }
    });
  }
};

const goBack = () => {
  if (selectedMessage.value) selectedMessage.value = null;
  else router.back();
};

onMounted(() => { 
  loadMessages();
  syncUnreadCount(); 
});
</script>

<template>
  <div class="messages-container">
    <div class="header">
      <el-button @click="goBack" circle><el-icon><ArrowLeft /></el-icon></el-button>
      <span class="title">{{ selectedMessage ? '消息详情' : '我的消息' }}</span>
      <span v-if="!selectedMessage && unreadCount > 0" class="unread-total">{{ unreadCount }} 条未读</span>
    </div>

    <div v-if="!selectedMessage" class="message-list">
      <div 
        v-for="msg in messages" 
        :key="msg.id" 
        class="message-item" 
        :class="{ 'unread': !msg.isRead, 'share-type': msg.type === 'share' }"
        @click="selectMessage(msg)"
        @contextmenu.prevent="handleDeleteMessage($event, msg)"
      >
        <div class="msg-avatar-wrap">
          <img :src="msg.avatar || msg.senderAvatar" class="msg-avatar">
          <div v-if="!msg.isRead" class="red-dot"></div>
        </div>
        <div class="msg-content">
          <div class="msg-header"><span class="sender-name">{{ msg.sender }}</span><span class="msg-time">{{ msg.time }}</span></div>
          <div class="msg-title">{{ msg.title }}</div>
          <div class="msg-preview">{{ msg.content }}</div>
        </div>
        <el-icon class="arrow-icon"><ArrowRight /></el-icon>
      </div>
      <el-empty v-if="messages.length === 0" description="暂无消息" />
    </div>

    <div v-else class="message-detail">
      <div class="detail-header">
        <img :src="selectedMessage.avatar || selectedMessage.senderAvatar" class="detail-avatar">
        <div class="detail-info">
          <p class="detail-sender">{{ selectedMessage.sender }}</p>
          <p class="detail-time">{{ selectedMessage.time }}</p>
        </div>
      </div>
      
      <div class="detail-body">
        <h3>{{ selectedMessage.title }}</h3>
        
        <div v-if="selectedMessage.type === 'share' && selectedMessage.data" class="share-content">
          <div class="shared-post-card" @click="handleViewSharedPost(selectedMessage)">
            <img :src="selectedMessage.data.postImg" alt="">
            <div class="shared-post-info">
              <p class="shared-text">{{ selectedMessage.data.postText }}</p>
              <p class="shared-meta">
                <span class="shared-author">{{ selectedMessage.data.postAuthor }}</span>
                <span class="shared-category">{{ selectedMessage.data.postCategory }}</span>
              </p>
              <p class="shared-hint">点击查看完整内容</p>
            </div>
          </div>
          <p class="share-note" v-if="selectedMessage.data.sharedBy">
            由 {{ selectedMessage.data.sharedBy }} 于 {{ selectedMessage.data.sharedAt }} 分享
          </p>
        </div>
        
        <p v-else class="detail-text">{{ selectedMessage.content }}</p>
      </div>
      
      <div class="detail-actions">
        <el-button v-if="selectedMessage.type === 'share'" type="primary" @click="handleViewSharedPost(selectedMessage)">查看博文</el-button>
        <el-button v-else type="primary" @click="ElMessage.info('回复功能开发中')">回复</el-button>
        <el-button @click="selectedMessage = null">返回列表</el-button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.messages-container { min-height: 100vh; background: #f5f7fa; display: flex; flex-direction: column; }
.header { background: #fff; padding: 15px 20px; display: flex; align-items: center; gap: 15px; box-shadow: 0 1px 4px rgba(0,0,0,0.05); }
.title { font-size: 18px; font-weight: 600; flex: 1; }
.unread-total { font-size: 12px; color: #f56c6c; background: #fef0f0; padding: 2px 8px; border-radius: 10px; }

.message-list { flex: 1; overflow-y: auto; }
.message-item {
  display: flex; align-items: center; gap: 12px; padding: 15px 20px; background: #fff;
  border-bottom: 1px solid #f0f0f0; cursor: pointer; transition: background 0.2s;
}
.message-item:hover { background: #fafafa; }
.message-item.unread { background: #f9fcff; }
.message-item.share-type { background: #fff9f0; }
.message-item.share-type:hover { background: #fff5e6; }

.msg-avatar-wrap { position: relative; }
.msg-avatar { width: 48px; height: 48px; border-radius: 50%; object-fit: cover; }
.red-dot { position: absolute; top: 0; right: 0; width: 10px; height: 10px; background: #f56c6c; border-radius: 50%; border: 1px solid #fff; }
.msg-content { flex: 1; overflow: hidden; }
.msg-header { display: flex; justify-content: space-between; margin-bottom: 4px; }
.sender-name { font-weight: 600; font-size: 14px; }
.msg-time { font-size: 12px; color: #909399; }
.msg-title { font-size: 13px; color: #606266; margin-bottom: 2px; font-weight: 500; }
.msg-preview { font-size: 12px; color: #909399; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.arrow-icon { color: #c0c4cc; }

.message-detail { flex: 1; padding: 20px; background: #fff; margin: 10px; border-radius: 12px; box-shadow: 0 2px 12px rgba(0,0,0,0.05); }
.detail-header { display: flex; align-items: center; gap: 12px; margin-bottom: 20px; padding-bottom: 15px; border-bottom: 1px solid #ebeef5; }
.detail-avatar { width: 50px; height: 50px; border-radius: 50%; }
.detail-sender { font-weight: 600; font-size: 16px; }
.detail-time { font-size: 12px; color: #909399; }
.detail-body h3 { margin-bottom: 15px; font-size: 18px; }
.detail-text { line-height: 1.8; color: #606266; font-size: 15px; }
.detail-actions { margin-top: 30px; display: flex; gap: 15px; }

.share-content {
  margin: 20px 0;
}

.shared-post-card {
  display: flex;
  gap: 15px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.shared-post-card:hover {
  background: #e8f4ff;
  border-color: #409eff;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.2);
}

.shared-post-card img {
  width: 100px;
  height: 100px;
  border-radius: 8px;
  object-fit: cover;
}

.shared-post-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.shared-text {
  font-size: 14px;
  color: #303133;
  line-height: 1.6;
  margin-bottom: 8px;
}

.shared-meta {
  display: flex;
  gap: 10px;
  font-size: 12px;
}

.shared-author {
  color: #606266;
  font-weight: 500;
}

.shared-category {
  color: #909399;
  background: #f0f0f0;
  padding: 2px 8px;
  border-radius: 10px;
}

.shared-hint {
  font-size: 12px;
  color: #409eff;
  font-weight: 500;
}

.share-note {
  font-size: 12px;
  color: #909399;
  margin-top: 10px;
  font-style: italic;
}
</style>