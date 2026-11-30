/**
 * 文件作用：前端静态基础路由。
 * 当前先保证基础管理页面可运行；后续接入后端动态路由时，
 * 将由 permission store 根据已授权菜单映射组件白名单并 addRoute。
 */
import { createRouter, createWebHistory } from 'vue-router'
import AdminLayout from './layout/index.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/dev-login', component: () => import('./views/DevLogin.vue'), meta: { title: 'devLogin' } },
    {
      path: '/',
      component: AdminLayout,
      redirect: '/dashboard',
      children: [
        { path: 'dashboard', component: () => import('./views/Dashboard.vue'), meta: { title: 'dashboard' } },
        { path: 'system/users', component: () => import('./views/Users.vue'), meta: { title: 'users' } },
        { path: 'system/roles', component: () => import('./views/Roles.vue'), meta: { title: 'roles' } },
        { path: 'system/menus', component: () => import('./views/Menus.vue'), meta: { title: 'menus' } },
        { path: 'system/permissions', component: () => import('./views/Permissions.vue'), meta: { title: 'permissions' } }
      ]
    }
  ]
})

router.beforeEach(to => {
  // 避免登录页被守卫重定向到自身；其余页面要求本地演示认证。
  if (to.path !== '/dev-login' && !localStorage.getItem('kzk_dev_token')) return '/dev-login'
  return true
})

export default router
