<template>
  <div class="rank-container">
    <a-tabs v-model:activeKey="activeTab">
      <a-tab-pane key="total" tab="总排行榜">
        <a-table :data-source="totalRank" :columns="columns" :pagination="false">
          <template #bodyCell="{ column, record }">
            <template v-if="column.key === 'rank'">
              <span v-if="record.rank <= 3" :class="'rank-' + record.rank">
                {{ record.rank }}
              </span>
              <span v-else>{{ record.rank }}</span>
            </template>
          </template>
        </a-table>
      </a-tab-pane>
      <a-tab-pane key="weekly" tab="周排行榜">
        <a-table :data-source="weeklyRank" :columns="columns" :pagination="false" />
      </a-tab-pane>
    </a-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getRankList } from '@/api/rank'

const activeTab = ref('total')
const totalRank = ref([])
const weeklyRank = ref([])

const columns = [
  { title: '排名', dataIndex: 'rank', key: 'rank' },
  { title: '用户名', dataIndex: 'username' },
  { title: '昵称', dataIndex: 'nickname' },
  { title: '学校', dataIndex: 'school' },
  { title: '积分', dataIndex: 'score' },
  { title: '正确率', dataIndex: 'correctRate' }
]

onMounted(async () => {
  totalRank.value = await getRankList({ type: 'total' })
  weeklyRank.value = await getRankList({ type: 'weekly' })
})
</script>

<style scoped>
.rank-container {
  padding: 20px;
  background: #fff;
}

.rank-1 { color: #FFD700; font-size: 18px; font-weight: bold; }
.rank-2 { color: #C0C0C0; font-size: 16px; font-weight: bold; }
.rank-3 { color: #CD7F32; font-size: 14px; font-weight: bold; }
</style>
