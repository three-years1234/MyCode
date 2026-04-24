<script setup>
import logo from '../assets/img/logo.jpg'
import defaultavatar from '../assets/img/默认头像.png'
import pic1 from '../assets/img/风景1.jpg'
import pic2 from '../assets/img/风景2.jpg'
import pic3 from '../assets/img/风景3.jpg'
import pic4 from '../assets/img/风景4.jpg'
import pic5 from '../assets/img/莉奈娅.png'
import pic6 from '../assets/img/王者元歌.png'
import pic7 from '../assets/img/sbti.png'
import pic8 from '../assets/img/汽车.png'
import pic9 from '../assets/img/风景5.jpg'
import pic10 from '../assets/img/风景6.jpg'
import pic11 from '../assets/img/风景7.jpg'
import pic12 from '../assets/img/风景8.jpg'
import pic13 from '../assets/img/合照1.jpeg'
import pic14 from '../assets/img/合照2.jpeg'

import { onMounted, ref, computed } from 'vue';
import { ElMessage, ElMessageBox , ElCheckboxGroup, ElCheckbox, ElButton} from 'element-plus';
import { 
  User, Picture, ChatDotRound, Bell, Plus, UserFilled, 
  SwitchButton, Search, Star, StarFilled, Share, Lock 
} from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';

const router = useRouter();
const searchKeyword = ref('');
const searchHistory = ref([]);
const showUserMenu = ref(false);
const globalUnreadCount = ref(0);
const activeCategory = ref('全部');
const showShareDialog = ref(false);
const selectedFriends = ref([]);
const currentSharePost = ref(null);
const userInfo = ref({
  username: '用户',
  avatar: defaultavatar
});

const currentPage = ref(1);
const pageSize = 15;

const publishedPosts = ref([]);

const source = ref([
  {
    id: 1, 
    img: pic1, 
    text: '风景1', 
    category: '摄影',
    author: '摄影师小王',
    authorAvatar: defaultavatar,
    likes: 128,
    isLiked: false,
    isFollowed: false
  },
  {
    id: 2, 
    img: pic2, 
    text: '风景2', 
    category: '旅行',
    author: '旅行家小李',
    authorAvatar: defaultavatar,
    likes: 256,
    isLiked: false,
    isFollowed: false
  },
  {
    id: 3, 
    img: pic3, 
    text: '风景3', 
    category: '自然',
    author: '自然爱好者',
    authorAvatar: defaultavatar,
    likes: 89,
    isLiked: false,
    isFollowed: false
  },
  {
    id: 4, 
    img: pic1, 
    text: '城市风光', 
    category: '城市',
    author: '城市探索者',
    authorAvatar: defaultavatar,
    likes: 342,
    isLiked: false,
    isFollowed: false
  },
  {
    id: 5, 
    img: pic2, 
    text: '日落美景', 
    category: '摄影',
    author: '摄影师小王',
    authorAvatar: defaultavatar,
    likes: 567,
    isLiked: false,
    isFollowed: false
  },
  {
    id: 6, 
    img: pic3, 
    text: '山川河流', 
    category: '自然',
    author: '自然爱好者',
    authorAvatar: defaultavatar,
    likes: 198,
    isLiked: false,
    isFollowed: false
  },
  {
    id: 7, 
    img: pic4, 
    text: '原神启动', 
    category: '游戏',
    author: '夏昌金',
    authorAvatar: defaultavatar,
    likes: 423,
    isLiked: false,
    isFollowed: false
  },
  {
    id: 8, 
    img: pic4, 
    text: '早上好', 
    category: '其他',
    author: '夏昌金',
    authorAvatar: defaultavatar,
    likes: 312,
    isLiked: false,
    isFollowed: false
  },
  {
    id: 9, 
    img: pic4, 
    text: '美食探店', 
    category: '美食',
    author: '美食家',
    authorAvatar: defaultavatar,
    likes: 278,
    isLiked: false,
    isFollowed: false
  },
  {
    id: 10, 
    img: pic5, 
    text: '莉奈娅', 
    category: '游戏',
    author: '莉奈娅',
    authorAvatar: defaultavatar,
    likes: 156,
    isLiked: false,
    isFollowed: false
  },
  {
    id: 11, 
    img: pic6, 
    text: '王者元歌', 
    category: '娱乐',
    author: '王者元歌',
    authorAvatar: defaultavatar,
    likes: 423,
    isLiked: false,
    isFollowed: false
  },
  {
    id: 12, 
    img: pic7, 
    text: 'sbtian', 
    category: '娱乐',
    author: 'sbtian',
    authorAvatar: defaultavatar,
    likes: 312,
    isLiked: false,
    isFollowed: false

  },
  {
    id: 13, 
    img: pic8, 
    text: '汽车', 
    category: '其他',
    author: '汽车爱好者',
    authorAvatar: defaultavatar,
    likes: 278,
    isLiked: false,
    isFollowed: false
  },
   {
    id: 14, 
    img: pic1, 
    text: '樱花盛开', 
    category: '自然',
    author: '自然爱好者',
    authorAvatar: defaultavatar,
    likes: 678,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 15, 
    img: pic2, 
    text: '雪山之巅', 
    category: '旅行',
    author: '旅行家小李',
    authorAvatar: defaultavatar,
    likes: 892,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 16, 
    img: pic3, 
    text: '街头艺术', 
    category: '城市',
    author: '城市探索者',
    authorAvatar: defaultavatar,
    likes: 234,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 17, 
    img: pic4, 
    text: '星空银河', 
    category: '摄影',
    author: '摄影师小王',
    authorAvatar: defaultavatar,
    likes: 1023,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 18, 
    img: pic1, 
    text: '秋日落叶', 
    category: '自然',
    author: '自然爱好者',
    authorAvatar: defaultavatar,
    likes: 456,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 19, 
    img: pic2, 
    text: '海岛度假', 
    category: '旅行',
    author: '旅行家小李',
    authorAvatar: defaultavatar,
    likes: 789,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 20, 
    img: pic3, 
    text: '火锅盛宴', 
    category: '美食',
    author: '美食家',
    authorAvatar: defaultavatar,
    likes: 567,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 21, 
    img: pic4, 
    text: '电竞比赛', 
    category: '游戏',
    author: '夏昌金',
    authorAvatar: defaultavatar,
    likes: 934,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 22, 
    img: pic1, 
    text: '雨后彩虹', 
    category: '自然',
    author: '自然爱好者',
    authorAvatar: defaultavatar,
    likes: 445,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 23, 
    img: pic2, 
    text: '沙漠探险', 
    category: '旅行',
    author: '旅行家小李',
    authorAvatar: defaultavatar,
    likes: 623,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 24, 
    img: pic3, 
    text: '建筑美学', 
    category: '城市',
    author: '城市探索者',
    authorAvatar: defaultavatar,
    likes: 378,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 25, 
    img: pic4, 
    text: '猫咪日常', 
    category: '娱乐',
    author: '铲屎官',
    authorAvatar: defaultavatar,
    likes: 1234,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 26, 
    img: pic1, 
    text: '咖啡时光', 
    category: '美食',
    author: '美食家',
    authorAvatar: defaultavatar,
    likes: 345,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 27, 
    img: pic2, 
    text: '马拉松跑', 
    category: '娱乐',
    author: '运动达人',
    authorAvatar: defaultavatar,
    likes: 567,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 28, 
    img: pic3, 
    text: '极光奇观', 
    category: '旅行',
    author: '旅行家小李',
    authorAvatar: defaultavatar,
    likes: 1567,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 29, 
    img: pic4, 
    text: '书法艺术', 
    category: '其他',
    author: '文艺青年',
    authorAvatar: defaultavatar,
    likes: 234,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 30, 
    img: pic1, 
    text: '冬日雪景', 
    category: '自然',
    author: '自然爱好者',
    authorAvatar: defaultavatar,
    likes: 890,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 31, 
    img: pic9, 
    text: '湖畔晨曦', 
    category: '摄影',
    author: '摄影师小王',
    authorAvatar: defaultavatar,
    likes: 567,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 32, 
    img: pic10, 
    text: '草原牧歌', 
    category: '旅行',
    author: '旅行家小李',
    authorAvatar: defaultavatar,
    likes: 734,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 33, 
    img: pic11, 
    text: '瀑布奇观', 
    category: '自然',
    author: '自然爱好者',
    authorAvatar: defaultavatar,
    likes: 923,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 34, 
    img: pic12, 
    text: '田园风光', 
    category: '摄影',
    author: '摄影师小王',
    authorAvatar: defaultavatar,
    likes: 445,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 35, 
    img: pic13, 
    text: '团队合影', 
    category: '其他',
    author: '公司官方',
    authorAvatar: defaultavatar,
    likes: 1234,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 36, 
    img: pic14, 
    text: '朋友聚会', 
    category: '娱乐',
    author: '社交达人',
    authorAvatar: defaultavatar,
    likes: 678,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 37, 
    img: pic9, 
    text: '海边日落', 
    category: '旅行',
    author: '旅行家小李',
    authorAvatar: defaultavatar,
    likes: 1567,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 38, 
    img: pic10, 
    text: '山间云雾', 
    category: '自然',
    author: '自然爱好者',
    authorAvatar: defaultavatar,
    likes: 834,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 39, 
    img: pic11, 
    text: '城市夜景', 
    category: '城市',
    author: '城市探索者',
    authorAvatar: defaultavatar,
    likes: 1123,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 40, 
    img: pic12, 
    text: '花海漫步', 
    category: '摄影',
    author: '摄影师小王',
    authorAvatar: defaultavatar,
    likes: 2345,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 41, 
    img: pic5, 
    text: '游戏角色cos', 
    category: '游戏',
    author: '莉奈娅',
    authorAvatar: defaultavatar,
    likes: 3456,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 42, 
    img: pic6, 
    text: '王者荣耀五杀', 
    category: '游戏',
    author: '王者元歌',
    authorAvatar: defaultavatar,
    likes: 2789,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 43, 
    img: pic7, 
    text: '今日穿搭分享', 
    category: '娱乐',
    author: 'sbtian',
    authorAvatar: defaultavatar,
    likes: 1567,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 44, 
    img: pic8, 
    text: '新车体验', 
    category: '其他',
    author: '汽车爱好者',
    authorAvatar: defaultavatar,
    likes: 987,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 45, 
    img: pic13, 
    text: '毕业典礼', 
    category: '其他',
    author: '应届毕业生',
    authorAvatar: defaultavatar,
    likes: 2345,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 46, 
    img: pic14, 
    text: '生日派对', 
    category: '娱乐',
    author: '派对达人',
    authorAvatar: defaultavatar,
    likes: 1678,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 47, 
    img: pic9, 
    text: '森林徒步', 
    category: '旅行',
    author: '旅行家小李',
    authorAvatar: defaultavatar,
    likes: 1234,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 48, 
    img: pic10, 
    text: '湿地观鸟', 
    category: '自然',
    author: '自然爱好者',
    authorAvatar: defaultavatar,
    likes: 567,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 49, 
    img: pic11, 
    text: '古镇夜色', 
    category: '城市',
    author: '城市探索者',
    authorAvatar: defaultavatar,
    likes: 890,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  },
  {
    id: 50, 
    img: pic12, 
    text: '秋日丰收', 
    category: '摄影',
    author: '摄影师小王',
    authorAvatar: defaultavatar,
    likes: 1456,
    isLiked: false,
    isFollowed: false,
    commentCount: 0
  }
]);

const loadPublishedPosts = () => {
  // 所有用户发布的博客都存储在同一个地方，所有人都能看到
  const stored = localStorage.getItem('publishedPosts');
  if (stored) {
    publishedPosts.value = JSON.parse(stored);
    publishedPosts.value.forEach(post => {
      if (!post.commentCount) {
        post.commentCount = 0;
      }
    });
  } else {
    publishedPosts.value = [];
  }
};

const loadCommentCounts = () => {
  allPosts.value.forEach(post => {
    const savedComments = localStorage.getItem(`comments_post_${post.id}`);
    if (savedComments) {
      const comments = JSON.parse(savedComments);
      post.commentCount = comments.length;
    } else {
      post.commentCount = 0;
    }
  });
};

// 获取当前用户ID
const getCurrentUserId = () => {
  const storedUserInfo = localStorage.getItem('userInfo');
  if (storedUserInfo) {
    const user = JSON.parse(storedUserInfo);
    return user.id;
  }
  return null;
};

const getCurrentUsername = () => {
  const storedUserInfo = localStorage.getItem('userInfo');
  if (storedUserInfo) {
    const user = JSON.parse(storedUserInfo);
    return user.username;
  }
  return null;
};
// 更新 unreadCount
const updateUnreadCount = () => {
  const userId = getCurrentUserId();
  const count = localStorage.getItem(`unreadMsgCount_${userId}`);
  globalUnreadCount.value = count ? parseInt(count) : 0;
};

const handleClear = () => {
  searchKeyword.value = '';
  ElMessage.info('已清空搜索');
};

const handleKeyPress = (event) => {
  if (event.key === 'Enter') {
    handleSearch();
  }
};

const selectHistory = (keyword) => {
  searchKeyword.value = keyword;
  handleSearch();
};

const toggleUserMenu = (event) => {
  event.stopPropagation();
  showUserMenu.value = !showUserMenu.value;
};

const handleMenuClick = (action) => {
  showUserMenu.value = false;
  switch(action) {
    case 'space':
      router.push('/space');
      break;
    case 'avatar':
      router.push('/avatar-editor');
      break;
    case 'publish':
      router.push('/publish');
      break;
    case 'friends':
      router.push('/friends');
      break;
    case 'messages':
      router.push('/messages');
      break;
    case 'changePassword':
      router.push('/change-password');
      break;
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('userInfo');
        router.push('/login');
      });
      break;
  }
};

const handleLike = async (item) => {
  const userId = getCurrentUserId();
  
  if (!userId) {
    ElMessage.warning('请先登录');
    return;
  }
  
  try {
    const response = await fetch('http://localhost:8080/user/like', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/x-www-form-urlencoded',
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      },
      body: `postId=${item.id}`
    });
    
    const result = await response.json();
    
    if (result.success) {
      if (item.isLiked) {
        item.likes--;
        item.isLiked = false;
      } else {
        item.likes++;
        item.isLiked = true;
      }
      ElMessage.success(result.message);
    } else {
      ElMessage.error(result.message);
    }
  } catch (error) {
    console.error('点赞失败:', error);
    ElMessage.error('操作失败，请稍后重试');
  }
};

const saveLikesState = (userId) => {
  // 点赞数据按用户隔离
  const likesData = {};
  allPosts.value.forEach(post => {
    if (post.isLiked) {
      likesData[post.id] = {
        isLiked: post.isLiked,
        likes: post.likes
      };
    }
  });
  localStorage.setItem(`userLikes_${userId}`, JSON.stringify(likesData));
};

const loadLikesState = async () => {
  const userId = getCurrentUserId();
  if (!userId) return;
  
  try {
    for (const post of allPosts.value) {
      try {
        const response = await fetch(`http://localhost:8080/user/has-liked?targetId=${post.id}`, {
          headers: {
            'Authorization': `Bearer ${localStorage.getItem('token')}`
          }
        });
        
        const result = await response.json();
        
        if (result.success && result.data) {
          post.isLiked = result.data.hasLiked;
        }
      } catch (error) {
        console.error(`加载帖子${post.id}的点赞状态失败:`, error);
      }
    }
  } catch (error) {
    console.error('加载点赞状态失败:', error);
  }
};

  const saveFollowState = (userId) => {
  const followedAuthors = allPosts.value
    .filter(post => post.isFollowed)
    .map(post => post.author);
  localStorage.setItem(`userFollows_${userId}`, JSON.stringify(followedAuthors));
};

const loadFollowState = () => {
  const userId = getCurrentUserId();
  const savedFollows = localStorage.getItem(`userFollows_${userId}`);
  if (savedFollows) {
    const followedAuthors = JSON.parse(savedFollows);
    allPosts.value.forEach(post => {
      if (followedAuthors.includes(post.author)) {
        post.isFollowed = true;
      }
    });
  }
};
const handleFollow = (item) => {
  const userId = getCurrentUserId();
  
  if (item.isFollowed) {
    item.isFollowed = false;
    ElMessage.info('已取消关注');
    removeFriend(item.author, userId);
  } else {
    item.isFollowed = true;
    ElMessage.success(`已关注 ${item.author}`);
    addFriend(item, userId);
  }
  saveFollowState(userId);
};

const addFriend = (item, userId) => {
  // 好友列表按用户隔离
  const storedFriends = localStorage.getItem(`friendsList_${userId}`);
  let friends = storedFriends ? JSON.parse(storedFriends) : [];
  
  const friendExists = friends.some(f => f.name === item.author);
  if (!friendExists) {
    friends.push({
      id: Date.now(),
      name: item.author,
      avatar: item.authorAvatar || defaultavatar,
      lastMsg: '新添加的好友',
      time: '刚刚',
      unread: 0
    });
    localStorage.setItem(`friendsList_${userId}`, JSON.stringify(friends));
    
    window.dispatchEvent(new Event('storage'));
  }
};

const removeFriend = (authorName, userId) => {
  const storedFriends = localStorage.getItem(`friendsList_${userId}`);
  if (storedFriends) {
    let friends = JSON.parse(storedFriends);
    friends = friends.filter(f => f.name !== authorName);
    localStorage.setItem(`friendsList_${userId}`, JSON.stringify(friends));
    
    window.dispatchEvent(new Event('storage'));
  }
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

onMounted(() => {
  const userId = getCurrentUserId();
  const username = getCurrentUsername();
  
  if (!userId || !username) {
    router.push('/login');
    return;
  }
  
  userInfo.value.id = userId;
  userInfo.value.username = username;
  
  updateUnreadCount();
  loadPublishedPosts();
  loadLikesState();
  loadFollowState();
  loadCommentCounts();
  
  window.addEventListener('storage', (e) => {
    if (e.key && e.key.includes(userId)) {
      updateUnreadCount();
      loadPublishedPosts();
      loadLikesState();
      loadCommentCounts();
    }
    
    const storedUserInfo = localStorage.getItem('userInfo');
    if (storedUserInfo) {
      const user = JSON.parse(storedUserInfo);
      userInfo.value.username = user.username || '用户';
      
      if (user.avatar && user.avatar.startsWith('/uploads')) {
        userInfo.value.avatar = 'http://localhost:8080' + user.avatar;
      } else {
        userInfo.value.avatar = user.avatar || defaultavatar;
      }
    }
  });

  const storedUserInfo = localStorage.getItem('userInfo');
  if (storedUserInfo) {
    const user = JSON.parse(storedUserInfo);
    userInfo.value.username = user.username || '用户';
    userInfo.value.id = user.id;
    
    if (user.avatar && user.avatar.startsWith('/uploads')) {
      userInfo.value.avatar = 'http://localhost:8080' + user.avatar;
    } else {
      userInfo.value.avatar = user.avatar || defaultavatar;
    }
  } else {
    userInfo.value.avatar = defaultavatar;
  }

  document.addEventListener('click', (e) => {
    const avatarWrapper = document.querySelector('.avatar-wrapper');
    if (avatarWrapper && !avatarWrapper.contains(e.target)) {
      showUserMenu.value = false;
    }
  });
});
const handleShareClick = (item) => {
  currentSharePost.value = item;
  showShareDialog.value = true;
};

const confirmShare = () => {
  if (selectedFriends.value.length === 0) {
    ElMessage.warning('请至少选择一位好友');
    return;
  }

  const userId = getCurrentUserId();
  const shareData = {
    postId: currentSharePost.value.id,
    postImg: currentSharePost.value.img,
    postText: currentSharePost.value.text,
    postAuthor: currentSharePost.value.author,
    postCategory: currentSharePost.value.category,
    postLikes: currentSharePost.value.likes,
    sharedBy: userInfo.value.username,
    sharedAt: new Date().toLocaleString()
  };

  const currentMessages = localStorage.getItem(`messages_${userId}`);
  let messages = currentMessages ? JSON.parse(currentMessages) : [];

  selectedFriends.value.forEach(friendId => {
    const friend = friendList.value.find(f => f.id === friendId);
    if (friend) {
      messages.push({
        id: Date.now() + Math.random(),
        type: 'share',
        sender: userInfo.value.username,
        receiver: friend.name,
        title: `分享了微博给你`,
        content: currentSharePost.value.text,
        time: '刚刚',
        isRead: false,
        data: shareData
      });
    }
  });

  localStorage.setItem(`messages_${userId}`, JSON.stringify(messages));

  const unreadCount = messages.filter(m => !m.isRead).length;
  localStorage.setItem(`unreadMsgCount_${userId}`, unreadCount);
  window.dispatchEvent(new Event('storage'));

  showShareDialog.value = false;
  selectedFriends.value = [];
  currentSharePost.value = null;
  ElMessage.success(`已分享给 ${friendList.value.filter(f => selectedFriends.value.includes(f.id)).length} 位好友`);
};


const cancelShare = () => {
  showShareDialog.value = false;
  selectedFriends.value = [];
  currentSharePost.value = null;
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

const loadFriends = () => {
  const userId = getCurrentUserId();
  const storedFriends = localStorage.getItem(`friendsList_${userId}`);
  if (storedFriends) {
    return JSON.parse(storedFriends);
  }
  // 如果没有存储的好友列表，则返回默认数据
  return [
    { id: 1, name: '摄影师小王', avatar: defaultavatar },
    { id: 2, name: '旅行家小李', avatar: defaultavatar },
    { id: 3, name: '自然爱好者', avatar: defaultavatar },
    { id: 4, name: 'EasyWeibo小助手', avatar: logo }
  ];
};

// 使用 computed 计算好友列表，这样当 localStorage 变化时会自动更新
const friendList = computed(() => {
  return loadFriends();
});

const allPosts = computed(() => {
  return [...publishedPosts.value, ...source.value];
});

const filteredSource = computed(() => {
  let posts = allPosts.value;
  
  if (activeCategory.value && activeCategory.value !== '全部') {
    posts = posts.filter(item => item.category === activeCategory.value);
  }
  
  if (!searchKeyword.value.trim()) {
    return posts;
  }
  
  const keyword = searchKeyword.value.toLowerCase();
  return posts.filter(item => 
    item.text.toLowerCase().includes(keyword) || 
    item.category.toLowerCase().includes(keyword) ||
    item.author.toLowerCase().includes(keyword)
  );
});

const paginatedPosts = computed(() => {
  const start = (currentPage.value - 1) * pageSize;
  const end = start + pageSize;
  return filteredSource.value.slice(start, end);
});

const totalPages = computed(() => {
  return Math.ceil(filteredSource.value.length / pageSize);
});

const handlePageChange = (page) => {
  currentPage.value = page;
  window.scrollTo({ top: 0, behavior: 'smooth' });
};

const handleCategoryClick = (category) => {
  activeCategory.value = category;
  currentPage.value = 1;
  if (category !== '全部') {
    ElMessage.success(`已筛选: ${category}`);
  } else {
    ElMessage.info('显示全部内容');
  }
};

const handleSearch = () => {
  if (!searchKeyword.value.trim()) {
    ElMessage.warning('请输入搜索内容');
    return;
  }
  
  currentPage.value = 1;
  
  if (!searchHistory.value.includes(searchKeyword.value)) {
    searchHistory.value.unshift(searchKeyword.value);
    if (searchHistory.value.length > 5) {
      searchHistory.value.pop();
    }
  }
  
  ElMessage.success(`搜索: ${searchKeyword.value}`);
};

</script>

<template>
  <div class="top">
    <div class="logo-section">
      <img v-bind:src="logo" alt="Logo" class="logo-img">
      <span class="brand-name">EasyWeibo</span>
    </div>
    
    <div class="search">
      <div class="sea">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索感兴趣的内容..."
          clearable
          @keyup.enter="handleSearch"
          @clear="handleClear"
          class="search-input"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        <el-button type="primary" round @click="handleSearch" class="search-btn">搜索</el-button>
      </div>
      
      <div class="recommend">
        <div class="category-tags">
          <el-tag
            :type="activeCategory === '全部' ? 'primary' : ''"
            :effect="activeCategory === '全部' ? 'dark' : 'plain'"
            class="category-tag-item"
            @click="handleCategoryClick('全部')"
          >
            全部
          </el-tag>
          <el-tag
            :type="activeCategory === '摄影' ? 'primary' : ''"
            :effect="activeCategory === '摄影' ? 'dark' : 'plain'"
            class="category-tag-item"
            @click="handleCategoryClick('摄影')"
          >
            摄影
          </el-tag>
          <el-tag
            :type="activeCategory === '旅行' ? 'primary' : ''"
            :effect="activeCategory === '旅行' ? 'dark' : 'plain'"
            class="category-tag-item"
            @click="handleCategoryClick('旅行')"
          >
            旅行
          </el-tag>
          <el-tag
            :type="activeCategory === '自然' ? 'primary' : ''"
            :effect="activeCategory === '自然' ? 'dark' : 'plain'"
            class="category-tag-item"
            @click="handleCategoryClick('自然')"
          >
            自然
          </el-tag>
          <el-tag
            :type="activeCategory === '城市' ? 'primary' : ''"
            :effect="activeCategory === '城市' ? 'dark' : 'plain'"
            class="category-tag-item"
            @click="handleCategoryClick('城市')"
          >
            城市
          </el-tag>
          <el-tag
            :type="activeCategory === '娱乐' ? 'primary' : ''"
            :effect="activeCategory === '娱乐' ? 'dark' : 'plain'"
            class="category-tag-item"
            @click="handleCategoryClick('娱乐')"
          >
            娱乐
          </el-tag>
          <el-tag
            :type="activeCategory === '美食' ? 'primary' : ''"
            :effect="activeCategory === '美食' ? 'dark' : 'plain'"
            class="category-tag-item"
            @click="handleCategoryClick('美食')"
          >
            美食
          </el-tag>
          <el-tag
            :type="activeCategory === '游戏' ? 'primary' : ''"
            :effect="activeCategory === '游戏' ? 'dark' : 'plain'"
            class="category-tag-item"
            @click="handleCategoryClick('游戏')"
          >
            游戏
          </el-tag>
        </div>
      </div>
      
      <div class="search-history" v-if="searchHistory.length > 0">
        <span class="history-label">搜索历史:</span>
        <el-tag
          v-for="(item, index) in searchHistory"
          :key="index"
          size="small"
          closable
          @close="searchHistory.splice(index, 1)"
          @click="selectHistory(item)"
          class="history-tag"
        >
          {{ item }}
        </el-tag>
      </div>
    </div>

    <div class="user-section">
      <div class="avatar-wrapper" @click="toggleUserMenu">
        <img v-bind:src="userInfo.avatar" alt="Avatar" class="avatar-img">
        <div v-if="globalUnreadCount > 0" class="online-dot unread-badge">
          {{ globalUnreadCount }}
        </div>
        <div v-else class="online-dot"></div>
        
        <transition name="menu-fade">
          <div class="user-menu" v-show="showUserMenu" @click.stop>
            <div class="menu-header">
              <img :src="userInfo.avatar" alt="" class="menu-avatar">
              <div class="menu-user-info">
                <p class="menu-username">{{ userInfo.username }}</p>
                <p class="menu-status">在线</p>
              </div>
            </div>
            
            <div class="menu-divider"></div>
            
            <div class="menu-item" @click="handleMenuClick('space')">
              <el-icon><User /></el-icon>
              <span>个人空间</span>
            </div>
            
            <div class="menu-item" @click="handleMenuClick('avatar')">
              <el-icon><Picture /></el-icon>
              <span>修改头像</span>
            </div>
            
            <div class="menu-item" @click="handleMenuClick('publish')">
              <el-icon><Plus /></el-icon>
              <span>发布作品</span>
            </div>
            
            <div class="menu-item" @click="handleMenuClick('friends')">
              <el-icon><UserFilled /></el-icon>
              <span>我的朋友</span>
            </div>
            
            <div class="menu-item" @click="handleMenuClick('messages')">
              <el-icon><Bell /></el-icon>
              <span>我的消息</span>
              <span v-if="globalUnreadCount > 0" class="badge">{{ globalUnreadCount }}</span>
            </div>

            <div class="menu-item" @click="handleMenuClick('changePassword')">
              <el-icon><Lock /></el-icon>
              <span>修改密码</span>
            </div>
            
            <div class="menu-divider"></div>
            
            <div class="menu-item logout" @click="handleMenuClick('logout')">
              <el-icon><SwitchButton /></el-icon>
              <span>退出登录</span>
            </div>
          </div>
        </transition>
      </div>
    </div>
  </div>

  <div class="main-content">
    <div v-if="activeCategory !== '全部'" class="filter-info">
      <el-tag type="primary" effect="dark" closable @close="handleCategoryClick('全部')">
        当前筛选: {{ activeCategory }}
      </el-tag>
      <span class="filter-count">共 {{ filteredSource.length }} 条结果</span>
    </div>
    
      <div class="card-item" v-for="value in paginatedPosts" :key="value.id" @click="viewDetail(value)"> 
      <div class="card-image">
        <img v-bind:src="value.img" alt="">
        <div class="image-overlay">
          <span class="category-tag">{{ value.category }}</span>
          <span v-if="value.isSelfPublished" class="self-tag">我的作品</span>
        </div>
        <div class="image-gradient"></div>
      </div>
      
      <div class="card-body">
        <div class="author-info" @click.stop>
          <img :src="value.authorAvatar" alt="" class="author-avatar">
          <div class="author-details">
            <p class="author-name">{{ value.author }}</p>
            <p class="publish-time">{{ value.publishTime || '2小时前' }}</p>
          </div>
          <el-button 
            v-if="!value.isSelfPublished"
            :type="value.isFollowed ? 'default' : 'primary'" 
            size="small"
            @click="handleFollow(value)"
            class="follow-btn"
          >
            {{ value.isFollowed ? '已关注' : '关注' }}
          </el-button>
        </div>
        
        <div class="card-content">
          <p class="card-text">{{ value.text }}</p>
        </div>
        
         <div class="card-actions" @click.stop>
          <div class="action-item" @click="handleLike(value)">
            <el-icon :class="{ 'liked': value.isLiked }">
              <Star v-if="!value.isLiked" />
              <StarFilled v-else />
            </el-icon>
            <span :class="{ 'liked': value.isLiked }">{{ formatLikes(value.likes) }}</span>
          </div>
          
          <div class="action-item">
            <el-icon><ChatDotRound /></el-icon>
            <span>{{ value.commentCount || 0 }}</span>
          </div>
          
          <div class="action-item" @click="handleShareClick(value)">
            <el-icon><Share /></el-icon>
            <span>分享</span>
          </div>
        </div>
      </div>
    </div>
    
    <div v-if="paginatedPosts.length === 0" class="empty-result">
      <el-empty description="该分类下暂无内容" />
    </div>
  </div> 

  <div class="pagination">
    <el-pagination
      background
      layout="prev, pager, next, jumper, total"
      :total="filteredSource.length"
      :page-size="pageSize"
      :current-page="currentPage"
      @current-change="handlePageChange"
    />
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
</template>

<style scoped>
.top {
  display: flex;
  gap: 30px;
  padding: 20px 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  backdrop-filter: blur(10px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  min-height: 100vh;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-img {
  width: 100px;
  height: 100px;
  border-radius: 12px;
  object-fit: cover;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transition: transform 0.3s ease;
}

.logo-img:hover {
  transform: scale(1.05);
}

.brand-name {
  font-size: 28px;
  font-weight: 700;
  color: white;
  letter-spacing: 1px;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
}

.search {
  display: flex;
  flex-direction: column;
  gap: 15px;
  flex: 1;
}

.user-section {
  position: relative;
  display: flex;
  align-items: center;
}

.avatar-wrapper {
  position: relative;
  cursor: pointer;
  transition: transform 0.3s ease;
}

.avatar-wrapper:hover {
  transform: scale(1.05);
}

.avatar-img {
  border-radius: 50%;
  width: 80px;
  height: 80px;
  object-fit: cover;
  border: 3px solid rgba(255, 255, 255, 0.8);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  transition: all 0.3s ease;
}

.avatar-wrapper:hover .avatar-img {
  border-color: white;
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.3);
}

.online-dot {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 12px;
  height: 12px;
  background: #67c23a;
  border-radius: 50%;
  border: 2px solid white;
}

.unread-badge {
  background: #f56c6c;
  color: white;
  font-size: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  line-height: 1;
}

.user-menu {
  position: absolute;
  top: 65px;
  right: 0;
  background: white;
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  min-width: 220px;
  padding: 12px 0;
  z-index: 9999;
  animation: menuSlideDown 0.3s ease;
  border: 1px solid rgba(0, 0, 0, 0.05);
}

@keyframes menuSlideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.menu-fade-enter-active,
.menu-fade-leave-active {
  transition: all 0.3s ease;
}

.menu-fade-enter-from,
.menu-fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

.menu-header {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
}

.menu-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #f0f0f0;
}

.menu-user-info {
  flex: 1;
}

.menu-username {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 2px;
}

.menu-status {
  font-size: 12px;
  color: #67c23a;
}

.menu-divider {
  height: 1px;
  background: #ebeef5;
  margin: 8px 0;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 16px;
  cursor: pointer;
  transition: all 0.2s ease;
  color: #606266;
  font-size: 14px;
  position: relative;
}

.menu-item:hover {
  background: #f5f7fa;
  color: #409eff;
}

.menu-item .el-icon {
  font-size: 18px;
}

.badge {
  position: absolute;
  right: 16px;
  background: #f56c6c;
  color: white;
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 10px;
  font-weight: 600;
}

.menu-item.logout {
  color: #f56c6c;
}

.menu-item.logout:hover {
  background: #fef0f0;
  color: #f56c6c;
}

.sea {
  display: flex;
  gap: 10px;
  align-items: center;
}

.search-input {
  flex: 1;
}

.search-input :deep(.el-input__wrapper) {
  border-radius: 25px;
  padding: 10px 18px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.95);
}

.search-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  background: white;
}

.search-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 3px rgba(255, 255, 255, 0.3);
  background: white;
}

.search-btn {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  padding: 10px 24px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.search-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.4);
}

.recommend {
  display: flex;
  gap: 8px;
  padding: 8px 0;
}

.category-tags {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.category-tag-item {
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 14px;
  padding: 8px 16px;
  border-radius: 20px;
}

.category-tag-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.main-content {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 24px;
  padding: 40px;
  max-width: 1400px;
  margin: 0 auto;
}

.filter-info {
  grid-column: 1 / -1;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  margin-bottom: 8px;
}

.filter-count {
  font-size: 14px;
  color: #909399;
}

.card-item {
  background: white;
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.08);
  transition: all 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  border: 1px solid rgba(0, 0, 0, 0.05);
}

.card-item:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.15);
}

.card-image {
  position: relative;
  width: 100%;
  height: 220px;
  overflow: hidden;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}

.card-item:hover .card-image img {
  transform: scale(1.08);
}

.image-overlay {
  position: absolute;
  top: 12px;
  right: 12px;
  display: flex;
  gap: 8px;
  z-index: 2;
}

.image-gradient {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 60px;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.4), transparent);
  z-index: 1;
}

.category-tag {
  background: rgba(0, 0, 0, 0.7);
  color: white;
  padding: 6px 14px;
  border-radius: 16px;
  font-size: 12px;
  backdrop-filter: blur(8px);
  font-weight: 500;
}

.self-tag {
  background: rgba(64, 158, 255, 0.9);
  color: white;
  padding: 6px 14px;
  border-radius: 16px;
  font-size: 12px;
  backdrop-filter: blur(8px);
  font-weight: 500;
}

.card-body {
  padding: 20px;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.author-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #f0f0f0;
  transition: all 0.3s ease;
}

.author-info:hover .author-avatar {
  border-color: #409eff;
  transform: scale(1.05);
}

.author-details {
  flex: 1;
}

.author-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.publish-time {
  font-size: 12px;
  color: #909399;
}

.follow-btn {
  padding: 6px 16px;
  font-size: 13px;
  border-radius: 16px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.follow-btn:hover {
  transform: scale(1.05);
}

.card-content {
  margin-bottom: 16px;
}

.card-text {
  font-size: 15px;
  color: #303133;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 3;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-actions {
  display: flex;
  justify-content: space-around;
  padding-top: 16px;
  border-top: 1px solid #f0f0f0;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  color: #909399;
  font-size: 13px;
  transition: all 0.2s ease;
  padding: 8px 14px;
  border-radius: 12px;
}

.action-item:hover {
  background: #f5f7fa;
  color: #409eff;
}

.action-item .el-icon {
  font-size: 18px;
}

.action-item .el-icon.liked {
  color: #e6a23c;
}

.action-item span.liked {
  color: #e6a23c;
  font-weight: 600;
}

.pagination {
  display: flex;
  justify-content: center;
  margin: 40px 0;
  padding: 20px;
}

.search-history {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.history-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
  font-weight: 500;
}

.history-tag {
  cursor: pointer;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
}

.history-tag:hover {
  transform: translateY(-2px);
  background: rgba(255, 255, 255, 0.3);
}

.empty-result {
  grid-column: 1 / -1;
  display: flex;
  justify-content: center;
  padding: 40px;
}

@media (max-width: 768px) {
  .top {
    flex-direction: column;
    gap: 20px;
    padding: 20px;
  }
  
  .logo-section {
    justify-content: center;
  }
  
  .main-content {
    grid-template-columns: 1fr;
    padding: 20px;
  }
  
  .category-tags {
    justify-content: center;
  }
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

@media (max-width: 768px) {
  .top {
    flex-direction: column;
    gap: 20px;
    padding: 20px;
  }
  
  .logo-section {
    justify-content: center;
  }
  
  .main-content {
    grid-template-columns: 1fr;
    padding: 20px;
  }
  
  .category-tags {
    justify-content: center;
  }
}
</style>