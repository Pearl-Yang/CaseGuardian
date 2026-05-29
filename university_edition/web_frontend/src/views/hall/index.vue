<template>
  <div class="hall-container">
    <a-row :gutter="16">
      <a-col :span="6" v-for="item in competitions" :key="item.id">
        <a-card hoverable class="competition-card">
          <template #cover>
            <div class="card-cover" :style="{ background: item.coverColor }">
              <TrophyOutlined class="cover-icon" />
            </div>
          </template>
          <a-card-meta :title="item.title" :description="item.description">
            <template #avatar>
              <a-avatar :src="item.avatar" />
            </template>
          </a-card-meta>
          <div class="card-info">
            <div class="info-item">
              <CalendarOutlined /> {{ item.startTime }}
            </div>
            <div class="info-item">
              <TeamOutlined /> {{ item.participants }}人已参加
            </div>
          </div>
          <div class="card-actions">
            <a-button type="primary" block @click="handleJoin(item)">
              立即报名
            </a-button>
          </div>
        </a-card>
      </a-col>
    </a-row>

    <a-empty v-if="competitions.length === 0" description="暂无竞赛" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import { getCompetitionList, joinCompetition } from '@/api/competition'
import { TrophyOutlined, CalendarOutlined, TeamOutlined } from '@ant-design/icons-vue'

const competitions = ref([])

const loadCompetitions = async () => {
  const data = await getCompetitionList()
  competitions.value = data
}

const handleJoin = async (item) => {
  try {
    await joinCompetition(item.id)
    message.success('报名成功')
    loadCompetitions()
  } catch (error) {
    console.error(error)
  }
}

onMounted(() => {
  loadCompetitions()
})
</script>

<style scoped>
.hall-container {
  padding: 20px;
}

.competition-card {
  margin-bottom: 16px;
}

.card-cover {
  height: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-icon {
  font-size: 48px;
  color: #fff;
}

.card-info {
  margin-top: 12px;
  padding: 12px 0;
  border-top: 1px solid #f0f0f0;
}

.info-item {
  margin-bottom: 8px;
  color: #666;
  font-size: 14px;
}
</style>
