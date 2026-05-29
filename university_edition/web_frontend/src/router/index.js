<script setup>
  import {createRouter, createWebHistory} from 'vue-router'
  import Layout from '@/components/Layout.vue'

  const routes = [
  {
    path: '/',
  component: Layout,
  redirect: '/hall',
  children: [
  {
    path: 'hall',
  name: 'Hall',
        component: () => import('@/views/hall/index.vue'),
  meta: {title: '竞赛大厅', icon: 'Trophy' }
      },
  {
    path: 'practice',
  name: 'Practice',
        component: () => import('@/views/practice/index.vue'),
  meta: {title: '题库练习', icon: 'Read' }
      },
  {
    path: 'contest',
  name: 'Contest',
        component: () => import('@/views/contest/index.vue'),
  meta: {title: '在线竞赛', icon: 'VideoPlay' }
      },
  {
    path: 'rank',
  name: 'Rank',
        component: () => import('@/views/rank/index.vue'),
  meta: {title: '排行榜', icon: 'List' }
      },
  {
    path: 'user',
  name: 'User',
        component: () => import('@/views/user/index.vue'),
  meta: {title: '个人中心', icon: 'User' }
      },
  {
    path: 'inventory',
  name: 'Inventory',
        component: () => import('@/views/inventory/index.vue'),
  meta: {title: '涉案财物清单', icon: 'FileProtect' }
      }
  ]
  },
  {
    path: '/login',
  name: 'Login',
    component: () => import('@/views/Login.vue')
  },
  {
    path: '/print',
  name: 'Print',
    component: () => import('@/views/inventory/PrintView.vue'),
  meta: {title: '打印预览' }
  }
  ]

  const router = createRouter({
    history: createWebHistory(),
  routes
})

  export default router
