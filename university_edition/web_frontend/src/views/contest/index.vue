<template>
  <div class="contest-container">
    <el-card shadow="never">
      <template #header>
        <span>进行中的竞赛</span>
      </template>

      <div class="contest-list">
        <el-card v-for="item in activeContests" :key="item.id" class="contest-card">
          <div class="contest-header">
            <h3>{{ item.title }}</h3>
            <el-tag type="success">进行中</el-tag>
          </div>
          <div class="contest-info">
            <p>剩余时间: <span class="highlight">{{ item.remainingTime }}</span></p>
            <p>已作答: {{ item.answered }}/{{ item.total }}</p>
          </div>
          <div class="contest-actions">
            <el-button type="primary" @click="continueContest(item)">
              继续答题
            </el-button>
          </div>
        </el-card>
      </div>

      <el-empty v-if="activeContests.length === 0" description="暂无进行中的竞赛" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getActiveContests, continueContest } from '@/api/contest'

const activeContests = ref([])

const loadContests = async () => {
  activeContests.value = await getActiveContests()
}

const continueContest = (item) => {
  window.open(`/contest/${item.id}`, '_blank')
}

onMounted(() => {
  loadContests()
})
</script>

<style scoped>
.contest-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
}

.contest-card {
  margin-bottom: 16px;
}

.contest-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.contest-info {
  margin: 16px 0;
}

.highlight {
  color: #409EFF;
  font-weight: bold;
}
</style>
