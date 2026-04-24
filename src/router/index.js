import { createRouter, createWebHistory } from 'vue-router'
import Login from '../components/Login.vue'
import Register from '../components/register.vue'
import Index from '../components/index.vue'
import PostDetail from '../components/PostDetail.vue'
import Friends from '../components/Friends.vue'
import Messages from '../components/Messages.vue'
import Publish from '../components/Publish.vue'
import Space from '../components/Space.vue'
import AvatarEditor from '../components/AvatarEditor.vue'
import ForgotPassword from '../components/ForgotPassword.vue'
import ChangePassword from '../components/ChangePassword.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/login'
    },
    {
      path: '/login',
      name: 'login',
      component: Login
    },
    {
      path: '/register',
      name: 'register',
      component: Register
    },
    {
      path: '/index',
      name: 'index',
      component: Index
    },
    {
      path: '/publish',
      name: 'publish',
      component: Publish
    },
    {
      path: '/space',
      name: 'space',
      component: Space
    },
    {
      path: '/avatar-editor',
      name: 'avatar-editor',
      component: AvatarEditor
    },
    {
      path: '/post/:id',
      name: 'post-detail',
      component: PostDetail
    },
    {
      path: '/friends',
      name: 'friends',
      component: Friends
    },
    {
      path: '/messages',
      name: 'messages',
      component: Messages
    },
    {
      path: '/forgot-password',
      name: 'forgot-password',
      component: ForgotPassword
    },
    {
      path: '/change-password',
      name: 'change-password',
      component: ChangePassword
    }
  ]
})

export default router