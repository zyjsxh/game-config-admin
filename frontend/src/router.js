import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/login', component: () => import('./views/Login.vue') },
  {
    path: '/',
    component: () => import('./views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', component: () => import('./views/Dashboard.vue'), meta: { title: '仪表盘' } },
      { path: 'characters', component: () => import('./views/Characters.vue'), meta: { title: '角色管理' } },
      { path: 'attributes', component: () => import('./views/Attributes.vue'), meta: { title: '属性字典' } },
      { path: 'curves', component: () => import('./views/Curves.vue'), meta: { title: '成长曲线' } },
      { path: 'formulas', component: () => import('./views/Formulas.vue'), meta: { title: '公式管理' } },
      { path: 'users', component: () => import('./views/Users.vue'), meta: { title: '用户管理' } }
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })

// 路由守卫：未登录跳登录页
router.beforeEach((to) => {
  if (to.path !== '/login' && !localStorage.getItem('token')) {
    return '/login'
  }
})

export default router
