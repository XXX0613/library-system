import { createRouter, createWebHistory } from 'vue-router'

// 懒加载组件
const LoginView = () => import('@/views/login/LoginView.vue')
const AdminLayout = () => import('@/layouts/AdminLayout.vue')
const ReaderLayout = () => import('@/layouts/ReaderLayout.vue')

// 管理端页面
const AdminDashboard = () => import('@/views/admin/DashboardView.vue')
const AdminBooks = () => import('@/views/admin/BooksView.vue')
const AdminReaders = () => import('@/views/admin/ReadersView.vue')
const AdminLends = () => import('@/views/admin/LendsView.vue')
const AdminAnnouncements = () => import('@/views/admin/AnnouncementsView.vue')
const AdminAdmins = () => import('@/views/admin/AdminsView.vue')

// 读者端页面
const ReaderDashboard = () => import('@/views/reader/DashboardView.vue')
const ReaderBooks = () => import('@/views/reader/BooksView.vue')
const ReaderLends = () => import('@/views/reader/LendsView.vue')
const ReaderProfile = () => import('@/views/reader/ProfileView.vue')
const ReaderMessages = () => import('@/views/reader/MessagesView.vue')

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: LoginView,
    meta: { title: '登录', noAuth: true }
  },
  // 管理端
  {
    path: '/admin',
    component: AdminLayout,
    redirect: '/admin/dashboard',
    meta: { requiresAuth: true, role: 'admin' },
    children: [
      { path: 'dashboard', name: 'AdminDashboard', component: AdminDashboard, meta: { title: '管理仪表盘' } },
      { path: 'books', name: 'AdminBooks', component: AdminBooks, meta: { title: '图书管理' } },
      { path: 'readers', name: 'AdminReaders', component: AdminReaders, meta: { title: '读者管理' } },
      { path: 'lends', name: 'AdminLends', component: AdminLends, meta: { title: '借阅管理' } },
      { path: 'announcements', name: 'AdminAnnouncements', component: AdminAnnouncements, meta: { title: '公告管理' } },
      { path: 'admins', name: 'AdminAdmins', component: AdminAdmins, meta: { title: '管理员列表' } }
    ]
  },
  // 读者端
  {
    path: '/reader',
    component: ReaderLayout,
    redirect: '/reader/dashboard',
    meta: { requiresAuth: true, role: 'reader' },
    children: [
      { path: 'dashboard', name: 'ReaderDashboard', component: ReaderDashboard, meta: { title: '读者首页' } },
      { path: 'books', name: 'ReaderBooks', component: ReaderBooks, meta: { title: '图书查询' } },
      { path: 'lends', name: 'ReaderLends', component: ReaderLends, meta: { title: '我的借阅' } },
      { path: 'profile', name: 'ReaderProfile', component: ReaderProfile, meta: { title: '个人信息' } },
      { path: 'messages', name: 'ReaderMessages', component: ReaderMessages, meta: { title: '消息中心' } }
    ]
  },
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/login'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

// 路由守卫：认证与权限控制
router.beforeEach((to, from, next) => {
  // 设置页面标题
  document.title = to.meta.title ? `${to.meta.title} - 图书管理系统` : '图书管理系统'

  // 不需要认证的页面（如登录页）
  if (to.meta.noAuth) {
    // 已登录用户访问登录页，直接跳转到对应首页
    const token = localStorage.getItem('accessToken')
    const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')
    if (token && userInfo) {
      if (userInfo.userType === 'admin') return next('/admin/dashboard')
      if (userInfo.userType === 'reader') return next('/reader/dashboard')
    }
    return next()
  }

  // 需要认证的页面
  const token = localStorage.getItem('accessToken')
  const userInfo = JSON.parse(localStorage.getItem('userInfo') || 'null')

  if (!token || !userInfo) {
    // 无 Token 或用户信息，跳转登录页
    return next('/login')
  }

  // 检查角色权限
  if (to.meta.role && to.meta.role !== userInfo.userType) {
    // 角色不匹配，跳转到对应的首页
    if (userInfo.userType === 'admin') return next('/admin/dashboard')
    if (userInfo.userType === 'reader') return next('/reader/dashboard')
    return next('/login')
  }

  next()
})

export default router