<script setup>
import { ref, watch, nextTick, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { ArrowLeft } from '@element-plus/icons-vue';
import defaultavatar from '../assets/img/默认头像.png';
import logo from '../assets/img/logo.jpg';

const router = useRouter();
const route = useRoute();
const activeTab = ref('list');
const selectedFriend = ref(null);
const pendingShare = ref(null);
const messageListRef = ref(null);

const friends = ref([]);

const getCurrentUserId = () => {
  const storedUserInfo = localStorage.getItem('userInfo');
  if (storedUserInfo) {
    const user = JSON.parse(storedUserInfo);
    return user.id || user.username;
  }
  return 'guest';
};

const loadFriends = () => {
  const userId = getCurrentUserId();
  const storedFriends = localStorage.getItem(`friendsList_${userId}`);
  if (storedFriends) {
    friends.value = JSON.parse(storedFriends);
  } else {
    // 如果没有存储的好友列表，则初始化默认数据
    friends.value = [
      { id: 1, name: '摄影师小王', avatar: defaultavatar, lastMsg: '这张光影绝了！', time: '刚刚', unread: 1 },
      { id: 2, name: '旅行家小李', avatar: defaultavatar, lastMsg: '下周去云南吗？', time: '10分钟前', unread: 0 },
      { id: 3, name: '自然爱好者', avatar: defaultavatar, lastMsg: '谢谢分享', time: '昨天', unread: 0 },
      { id: 4, name: 'EasyWeibo小助手', avatar: logo, lastMsg: '欢迎使用 EasyWeibo', time: '前天', unread: 0 }
    ];
    localStorage.setItem(`friendsList_${userId}`, JSON.stringify(friends.value));
  }
};

const chatHistory = {
  1: [
    { id: 101, sender: 'friend', content: '嗨！看到你新发的风景照了。', time: '10:00' },
    { id: 102, sender: 'me', content: '哈哈，谢谢！那是上周去山顶拍的。', time: '10:02' },
    { id: 103, sender: 'friend', content: '构图非常棒，尤其是前景的那棵树。用的什么镜头？', time: '10:05' },
    { id: 104, sender: 'me', content: '用的是 24-70mm f/2.8 的头。', time: '10:06' }
  ],
  2: [
    { id: 201, sender: 'friend', content: '最近有出行计划吗？', time: '昨天 14:00' },
    { id: 202, sender: 'me', content: '正打算去趟大理呢。', time: '昨天 14:30' },
    { id: 203, sender: 'friend', content: '太巧了！我下个月也准备去，要不要一起做个攻略？', time: '昨天 15:00' }
  ],
  3: [
    { id: 301, sender: 'me', content: '你好，关注你很久了，很喜欢你的自然风光片。', time: '前天 09:00' },
    { id: 302, sender: 'friend', content: '谢谢支持！以后多交流呀。', time: '前天 09:15' }
  ],
  4: [
    { id: 401, sender: 'friend', content: '欢迎来到 EasyWeibo！在这里你可以分享生活点滴。', time: '前天 08:00' },
    { id: 402, sender: 'friend', content: '如果遇到任何问题，欢迎随时反馈。', time: '前天 08:01' }
  ]
};

const messages = ref([]);
const inputMsg = ref('');

const autoReplies = {
  1: ['确实，光线是摄影的灵魂。', '我也觉得那个角度很有张力。', '下次有机会一起去采风吧！', '这色调调得真舒服。'],
  2: ['好呀，我正愁没人商量呢。', '听说那边的米线特别好吃！', '我们可以租辆车环湖游。', '记得带上防晒霜哦。'],
  3: ['不客气，共同进步。', '你也多发点作品呀。', '大自然的鬼斧神工。'],
  4: ['感谢您的使用。', '祝您在社区玩得开心。', '记得完善个人资料哦。']
};

const loadMessages = () => {
  const userId = getCurrentUserId();
  const storedMessages = localStorage.getItem(`messages_${userId}`);
  if (storedMessages) {
    const allMessages = JSON.parse(storedMessages);
    
    if (selectedFriend.value) {
      const friendMessages = allMessages.filter(msg => 
        msg.receiver === selectedFriend.value.name || 
        (msg.sender === selectedFriend.value.name && msg.type !== 'share')
      );
      
      const historyMessages = chatHistory[selectedFriend.value.id] || [];
      messages.value = [...historyMessages, ...friendMessages].sort((a, b) => a.id - b.id);
    }
  }
};

watch(() => route.query.shareId, (newVal) => {
  if (newVal) {
    pendingShare.value = { id: newVal, img: route.query.shareImg, text: route.query.shareText, author: route.query.shareAuthor };
    activeTab.value = 'list';
    selectedFriend.value = null;
  }
}, { immediate: true });

watch(() => selectedFriend.value, (newVal) => {
  if (newVal) {
    loadMessages();
    setTimeout(() => {
      scrollToBottom();
    }, 100);
  }
});

onMounted(() => {
  loadFriends();
  
  window.addEventListener('storage', (e) => {
    const userId = getCurrentUserId();
    if (e.key && e.key.includes(userId)) {
      loadFriends();
      
      if (selectedFriend.value) {
        loadMessages();
        setTimeout(() => {
          scrollToBottom();
        }, 100);
      }
    }
  });
});

const selectFriend = (friend) => {
  selectedFriend.value = friend;
  activeTab.value = 'chat';
  
  messages.value = [];
  setTimeout(() => {
    loadMessages();
    scrollToBottom();
  }, 0);

  friend.unread = 0;
  updateUnreadCount();

  if (pendingShare.value) {
    sendShareMessage(pendingShare.value);
    pendingShare.value = null;
    router.replace({ path: '/friends', query: {} });
  }
};

const updateUnreadCount = () => {
  const userId = getCurrentUserId();
  const storedMessages = localStorage.getItem(`messages_${userId}`);
  if (storedMessages) {
    const allMessages = JSON.parse(storedMessages);
    const unreadCount = allMessages.filter(m => !m.isRead).length;
    localStorage.setItem(`unreadMsgCount_${userId}`, unreadCount);
    window.dispatchEvent(new Event('storage'));
  }
};

const sendMessage = () => {
  if (!inputMsg.value.trim()) return;
  
  const userId = getCurrentUserId();
  const msg = {
    id: Date.now(),
    sender: userInfo.value?.username || '我',
    receiver: selectedFriend.value.name,
    type: 'text',
    content: inputMsg.value,
    time: new Date().toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})
  };
  
  messages.value.push(msg);
  saveMessageToStorage(msg, userId);
  inputMsg.value = '';
  
  if (selectedFriend.value) {
    selectedFriend.value.lastMsg = msg.content;
    selectedFriend.value.time = '刚刚';
  }

  setTimeout(() => {
    scrollToBottom();
  }, 100);

  triggerAutoReply(selectedFriend.value.id);
};


const saveMessageToStorage = (msg, userId) => {
  const storedMessages = localStorage.getItem(`messages_${userId}`);
  let allMessages = storedMessages ? JSON.parse(storedMessages) : [];
  allMessages.push(msg);
  localStorage.setItem(`messages_${userId}`, JSON.stringify(allMessages));
};

const sendShareMessage = (shareItem) => {
  const userId = getCurrentUserId();
  const shareMsg = {
    id: Date.now(),
    sender: userInfo.value?.username || '我',
    receiver: selectedFriend.value.name,
    type: 'share',
    data: shareItem,
    time: new Date().toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})
  };
  messages.value.push(shareMsg);
  saveMessageToStorage(shareMsg, userId);
  
  setTimeout(() => {
    scrollToBottom();
  }, 100);
  
  setTimeout(() => {
    const replyMsg = {
      id: Date.now() + 1,
      sender: 'friend',
      receiver: selectedFriend.value.name,
      content: '收到！我这就去看看这篇博文。',
      time: new Date().toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})
    };
    messages.value.push(replyMsg);
    saveMessageToStorage(replyMsg, userId);
    scrollToBottom();
  }, 1500);
};

const triggerAutoReply = (friendId) => {
  const userId = getCurrentUserId();
  const replies = autoReplies[friendId];
  if (!replies) return;

  setTimeout(() => {
    const randomReply = replies[Math.floor(Math.random() * replies.length)];
    const replyMsg = {
      id: Date.now(),
      sender: 'friend',
      receiver: selectedFriend.value.name,
      content: randomReply,
      time: new Date().toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})
    };
    messages.value.push(replyMsg);
    saveMessageToStorage(replyMsg, userId);
    
    if (selectedFriend.value && selectedFriend.value.id === friendId) {
      selectedFriend.value.lastMsg = randomReply;
      selectedFriend.value.time = '刚刚';
    }
    
    scrollToBottom();
  }, 1000 + Math.random() * 1000);
};

const scrollToBottom = () => {
  nextTick(() => {
    if (messageListRef.value) {
      messageListRef.value.scrollTop = messageListRef.value.scrollHeight;
    }
  });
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

const handleDeleteFriend = (event, friend) => {
  event.preventDefault();
  const userId = getCurrentUserId();
  
  ElMessageBox.confirm(`确定要删除好友 "${friend.name}" 吗？`, '删除确认', {
    confirmButtonText: '是', cancelButtonText: '否', type: 'warning'
  }).then(() => {
    friends.value = friends.value.filter(f => f.id !== friend.id);
    localStorage.setItem(`friendsList_${userId}`, JSON.stringify(friends.value));
    delete chatHistory[friend.id];
    ElMessage.success('已删除该好友');
  }).catch(() => {});
};


const goBack = () => {
  if (activeTab.value === 'chat') {
    activeTab.value = 'list';
    selectedFriend.value = null;
  } else {
    router.back();
  }
};


</script>

<template>
  <div class="friends-container">
    <div class="header">
      <el-button @click="goBack" circle><el-icon><ArrowLeft /></el-icon></el-button>
      <span class="title">{{ activeTab === 'list' ? '我的朋友' : (selectedFriend?.name || '聊天') }}</span>
    </div>

    <div v-if="activeTab === 'list'" class="friend-list">
      <div 
        v-for="friend in friends" 
        :key="friend.id" 
        class="friend-item" 
        @click="selectFriend(friend)"
        @contextmenu.prevent="handleDeleteFriend($event, friend)"
      >
        <div class="avatar-wrap">
          <img :src="friend.avatar" alt="">
          <span v-if="friend.unread > 0" class="badge">{{ friend.unread }}</span>
        </div>
        <div class="info">
          <div class="top"><span class="name">{{ friend.name }}</span><span class="time">{{ friend.time }}</span></div>
          <div class="bottom">{{ friend.lastMsg }}</div>
        </div>
      </div>
    </div>

    <div v-else class="chat-window" :key="selectedFriend?.id">
      <div class="message-list" ref="messageListRef">
        <div v-for="msg in messages" :key="msg.id" :class="['msg-item', msg.sender]">
          <div v-if="msg.sender === 'friend'" class="msg-wrapper-left">
            <img :src="selectedFriend?.avatar" class="msg-avatar">
            <div class="msg-bubble">
              <p class="msg-content">{{ msg.content }}</p>
              <p class="msg-time">{{ msg.time }}</p>
            </div>
          </div>

          <div v-else-if="msg.type === 'share'" class="msg-wrapper-right">
            <div class="msg-bubble share-bubble" @click="handleViewSharedPost(msg)">
              <div class="share-preview">
                <img v-if="msg.data.postImg" :src="msg.data.postImg" class="share-img">
                <div class="share-info">
                  <p class="share-title">{{ msg.data.postText }}</p>
                  <p class="share-author">by {{ msg.data.postAuthor }}</p>
                </div>
              </div>
              <p class="msg-time">{{ msg.time }}</p>
            </div>
            <img src="../assets/img/默认头像.png" class="msg-avatar">
          </div>

          <div v-else class="msg-wrapper-right">
            <div class="msg-bubble">
              <p class="msg-content">{{ msg.content }}</p>
              <p class="msg-time">{{ msg.time }}</p>
            </div>
            <img src="../assets/img/默认头像.png" class="msg-avatar">
          </div>
        </div>
      </div>
      <div class="chat-input">
        <el-input v-model="inputMsg" placeholder="输入消息..." @keyup.enter="sendMessage">
          <template #append><el-button @click="sendMessage">发送</el-button></template>
        </el-input>
      </div>
    </div>
  </div>
</template>

<style scoped>
.friends-container { min-height: 100vh; background: #f5f7fa; }
.header { background: #fff; padding: 15px 20px; display: flex; align-items: center; gap: 15px; box-shadow: 0 1px 4px rgba(0,0,0,0.05); }
.friend-list { padding: 10px; }
.friend-item { display: flex; align-items: center; gap: 12px; padding: 12px; background: #fff; border-radius: 10px; margin-bottom: 10px; cursor: pointer; transition: background 0.2s; }
.friend-item:hover { background: #f0f2f5; }
.avatar-wrap { position: relative; }
.avatar-wrap img { width: 48px; height: 48px; border-radius: 50%; }
.badge { position: absolute; top: -5px; right: -5px; background: #f56c6c; color: #fff; font-size: 10px; padding: 2px 6px; border-radius: 10px; }
.info { flex: 1; }
.top { display: flex; justify-content: space-between; margin-bottom: 4px; }
.name { font-weight: 600; }
.time { font-size: 12px; color: #909399; }
.bottom { font-size: 13px; color: #909399; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

.chat-window { display: flex; flex-direction: column; height: calc(100vh - 70px); }
.message-list { flex: 1; padding: 20px; overflow-y: auto; scroll-behavior: smooth; }
.msg-item { display: flex; align-items: flex-start; gap: 10px; margin-bottom: 15px; }
.msg-item.me { flex-direction: row-reverse; }

.msg-wrapper-left {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.msg-wrapper-right {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  flex-direction: row-reverse;
}

.msg-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
}

.msg-bubble {
  background: #fff;
  padding: 10px 14px;
  border-radius: 12px;
  max-width: 70%;
  font-size: 14px;
  box-shadow: 0 1px 2px rgba(0,0,0,0.05);
}

.msg-item.me .msg-bubble {
  background: #409eff;
  color: #fff;
}

.share-bubble {
  cursor: pointer;
  transition: transform 0.2s;
  padding: 0;
  overflow: hidden;
}

.share-bubble:hover {
  transform: scale(1.02);
}

.share-preview {
  display: flex;
  flex-direction: column;
}

.share-img {
  width: 100%;
  height: 150px;
  object-fit: cover;
  border-radius: 12px 12px 0 0;
}

.share-info {
  padding: 10px 14px;
  background: #fff;
}

.share-title {
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.share-author {
  font-size: 12px;
  color: #909399;
}

.share-bubble .msg-time {
  padding: 4px 14px 8px;
  background: #fff;
  border-radius: 0 0 12px 12px;
}

.msg-content {
  margin-bottom: 4px;
}

.msg-time {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.chat-input { padding: 15px; background: #fff; border-top: 1px solid #ebeef5; }
</style>