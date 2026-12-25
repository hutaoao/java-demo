import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuth } from '../store/auth'
import MainLayout from '../layout/MainLayout.vue'
import LoginView from '../views/LoginView.vue'
import ArticleListView from '../views/ArticleListView.vue'
import UserListView from '../views/UserListView.vue'

const routes = [
  {
    path: '/login',
    name: 'login',
    component: LoginView,
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    component: MainLayout,
    redirect: '/articles',
    children: [
      {
        path: 'articles',
        name: 'articles',
        component: ArticleListView,
        meta: { title: '文章管理' }
      },
      {
        path: 'users',
        name: 'users',
        component: UserListView,
        meta: { title: '账号管理', roles: ['ADMIN'] }
      }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/articles' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const { state } = useAuth()
  if (!to.meta.public && !state.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.path === '/login' && state.token) {
    return { path: '/articles' }
  }
  if (to.meta.roles && !to.meta.roles.includes(state.user?.role)) {
    ElMessage.warning('没有权限访问该页面')
    return { path: '/articles' }
  }
  return true
})

export default router
