<template>
  <a-layout class="layout">
    <a-layout-sider v-model:collapsed="collapsed" :trigger="null" collapsible>
      <div class="logo">
        <h2 v-if="!collapsed">青朗法治</h2>
        <h3 v-else>青朗</h3>
      </div>
      <a-menu
        v-model:selectedKeys="selectedKeys"
        theme="dark"
        mode="inline"
      >
        <a-menu-item key="hall" @click="$router.push('/hall')">
          <template #icon><TrophyOutlined /></template>
          <span>竞赛大厅</span>
        </a-menu-item>
        <a-menu-item key="practice" @click="$router.push('/practice')">
          <template #icon><ReadOutlined /></template>
          <span>题库练习</span>
        </a-menu-item>
        <a-menu-item key="contest" @click="$router.push('/contest')">
          <template #icon><VideoPlayOutlined /></template>
          <span>在线竞赛</span>
        </a-menu-item>
        <a-menu-item key="rank" @click="$router.push('/rank')">
          <template #icon><ListOutlined /></template>
          <span>排行榜</span>
        </a-menu-item>
        <a-menu-item key="inventory" @click="$router.push('/inventory')">
          <template #icon><FileProtectOutlined /></template>
          <span>涉案财物清单</span>
        </a-menu-item>
        <a-menu-item key="user" @click="$router.push('/user')">
          <template #icon><UserOutlined /></template>
          <span>个人中心</span>
        </a-menu-item>
      </a-menu>
    </a-layout-sider>

    <a-layout>
      <a-layout-header class="header">
        <div class="header-right">
          <a-dropdown>
            <a class="ant-dropdown-link" @click.prevent>
              {{ userStore.userInfo.realName || userStore.userInfo.username }}
              <DownOutlined />
            </a>
            <template #overlay>
              <a-menu>
                <a-menu-item key="profile" @click="$router.push('/user')">
                  个人中心
                </a-menu-item>
                <a-menu-item key="logout" @click="handleLogout">
                  退出登录
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
      </a-layout-header>

      <a-layout-content class="content">
        <router-view />
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import {
  TrophyOutlined,
  ReadOutlined,
  VideoPlayOutlined,
  ListOutlined,
  FileProtectOutlined,
  UserOutlined,
  DownOutlined
} from '@ant-design/icons-vue'

const router = useRouter()
const userStore = useUserStore()
const collapsed = ref(false)
const selectedKeys = computed(() => [router.currentRoute.value.path.split('/')[1] || 'hall'])

onMounted(() => {
  if (userStore.token && !userStore.userInfo.id) {
    userStore.getUserInfo()
  }
})

const handleLogout = async () => {
  await userStore.logoutAction()
  router.push('/login')
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.logo {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  background: rgba(255, 255, 255, 0.1);
}

.header {
  background: #fff;
  padding: 0 24px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}

.content {
  margin: 24px;
  padding: 24px;
  background: #fff;
  min-height: 280px;
}

.ant-dropdown-link {
  cursor: pointer;
  color: rgba(0, 0, 0, 0.85);
}
</style>
