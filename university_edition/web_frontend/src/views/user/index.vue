<template>
  <div class="user-center">
    <a-descriptions title="个人信息" bordered>
      <a-descriptions-item label="用户名">{{ userInfo.username }}</a-descriptions-item>
      <a-descriptions-item label="真实姓名">{{ userInfo.realName }}</a-descriptions-item>
      <a-descriptions-item label="邮箱">{{ userInfo.email }}</a-descriptions-item>
      <a-descriptions-item label="角色">{{ userInfo.role }}</a-descriptions-item>
      <a-descriptions-item label="注册时间">{{ userInfo.createTime }}</a-descriptions-item>
    </a-descriptions>

    <a-card title="我的成绩" style="margin-top: 20px">
      <a-row :gutter="16">
        <a-col :span="6">
          <a-statistic title="总积分" :value="stats.totalScore" />
        </a-col>
        <a-col :span="6">
          <a-statistic title="参赛次数" :value="stats.participationCount" />
        </a-col        <a-col :span="6">
          <a-statistic title="正确率" :value="stats.correctRate" suffix="%" />
        </a-col>
        <a-col :span="6">
          <a-statistic title="排名" :value="stats.rank" />
        </a-col>
      </a-row>
    </a-card>

    <a-card title="最近成绩" style="margin-top: 20px">
      <a-table :data-source="recentScores" :columns="columns" :pagination="false" />
    </a-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { getMyStats, getRecentScores } from '@/api/user'

const userStore = useUserStore()
const userInfo = computed(() => userStore.userInfo)
const stats = ref({
  totalScore: 0,
  participationCount: 0,
  correctRate: 0,
  rank: 0
})
const recentScores = ref([])

const columns = [
  { title: '竞赛名称', dataIndex: 'competitionName' },
  { title: '得分', dataIndex: 'score' },
  { title: '排名', dataIndex: 'rank' },
  { title: '参赛时间', dataIndex: 'createTime' }
]

onMounted(async () => {
  stats.value = await getMyStats()
  recentScores.value = await getRecentScores()
})
</script>
