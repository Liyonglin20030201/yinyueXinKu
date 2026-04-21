import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/',
    name: 'Layout',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/home/index.vue'),
        meta: { title: '首页' }
      },
      {
        path: 'player/:id',
        name: 'Player',
        component: () => import('@/views/player/index.vue'),
        meta: { title: '音乐播放' }
      },
      {
        path: 'songlist',
        name: 'SongListSquare',
        component: () => import('@/views/songlist/index.vue'),
        meta: { title: '歌单广场' }
      },
      {
        path: 'songlist/:id',
        name: 'SongListDetail',
        component: () => import('@/views/songlist/detail.vue'),
        meta: { title: '歌单详情' }
      },
      {
        path: 'category',
        name: 'Category',
        component: () => import('@/views/category/index.vue'),
        meta: { title: '音乐分类' }
      },
      {
        path: 'category/:id',
        name: 'CategoryDetail',
        component: () => import('@/views/category/detail.vue'),
        meta: { title: '分类详情' }
      },
      {
        path: 'search',
        name: 'Search',
        component: () => import('@/views/search/index.vue'),
        meta: { title: '搜索' }
      },
      {
        path: 'user',
        name: 'UserCenter',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '个人中心', requiresAuth: true }
      },
      {
        path: 'user/collect',
        name: 'UserCollect',
        component: () => import('@/views/user/collect.vue'),
        meta: { title: '我的收藏', requiresAuth: true }
      },
      {
        path: 'user/songlist',
        name: 'UserSongList',
        component: () => import('@/views/user/songlist.vue'),
        meta: { title: '我的歌单', requiresAuth: true }
      },
      {
        path: 'user/history',
        name: 'UserHistory',
        component: () => import('@/views/user/history.vue'),
        meta: { title: '播放历史', requiresAuth: true }
      }
    ]
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { title: '注册' }
  },
  {
    path: '/admin',
    name: 'AdminLayout',
    component: () => import('@/layouts/AdminLayout.vue'),
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/dashboard/index.vue'),
        meta: { title: '控制台' }
      },
      {
        path: 'music',
        name: 'AdminMusic',
        component: () => import('@/views/admin/music/index.vue'),
        meta: { title: '音乐管理' }
      },
      {
        path: 'songlist',
        name: 'AdminSongList',
        component: () => import('@/views/admin/songlist/index.vue'),
        meta: { title: '歌单管理' }
      },
      {
        path: 'user',
        name: 'AdminUser',
        component: () => import('@/views/admin/user/index.vue'),
        meta: { title: '用户管理' }
      },
      {
        path: 'comment',
        name: 'AdminComment',
        component: () => import('@/views/admin/comment/index.vue'),
        meta: { title: '评论管理' }
      },
      {
        path: 'category',
        name: 'AdminCategory',
        component: () => import('@/views/admin/category/index.vue'),
        meta: { title: '分类管理' }
      },
      {
        path: 'banner',
        name: 'AdminBanner',
        component: () => import('@/views/admin/banner/index.vue'),
        meta: { title: '轮播图管理' }
      }
    ]
  },
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/views/admin/login/index.vue'),
    meta: { title: '管理员登录' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 鑫酷音乐` : '鑫酷音乐'
  
  const userStore = useUserStore()
  const isLoggedIn = userStore.isLoggedIn
  const isAdmin = userStore.isAdmin

  if (to.meta.requiresAuth && !isLoggedIn) {
    next({ name: 'Login', query: { redirect: to.fullPath } })
    return
  }

  if (to.meta.requiresAdmin && !isAdmin) {
    next({ name: 'Home' })
    return
  }

  if ((to.name === 'Login' || to.name === 'AdminLogin') && isLoggedIn) {
    next({ name: 'Home' })
    return
  }

  next()
})

export default router
