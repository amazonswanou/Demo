import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import HelloWorld from '../components/HelloWorld.vue'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', name: 'login', component: LoginView },
  { 
    path: '/hello', 
    name: 'hello', 
    component: HelloWorld,
    // 通过 props 将路由的 query.user 映射为 HelloWorld 的 msg
    props: (route: any) => ({ msg: route.query.user ? `欢迎 ${route.query.user} — 已登录` : '欢迎 — 已登录' })
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
