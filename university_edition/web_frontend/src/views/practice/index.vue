<template>
  <div class="practice-container">
    <div class="practice-header">
      <a-select
        v-model:value="category"
        style="width: 200px"
        placeholder="选择分类"
        @change="loadQuestions"
      >
        <a-select-option value="">全部</a-select-option>
        <a-select-option value="criminal">刑法</a-select-option>
        <a-select-option value="civil">民法</a-select-option>
        <a-select-option value="administrative">行政法</a-select-option>
        <a-select-option value="procedural">诉讼法</a-select-option>
      </a-select>
      <a-radio-group v-model:value="questionType" @change="loadQuestions">
        <a-radio-button value="">全部</a-radio-button>
        <a-radio-button value="choice">选择题</a-radio-button>
        <a-radio-button value="truefalse">判断题</a-radio-button>
        <a-radio-button value="analysis">案例题</a-radio-button>
      </a-radio-group>
    </div>

    <a-list
      :data-source="questions"
      :loading="loading"
      item-layout="horizontal"
      :pagination="pagination"
    >
      <template #renderItem="{ item }">
        <a-list-item>
          <a-list-item-meta :description="item.category">
            <template #title>
              <span>{{ item.content }}</span>
            </template>
          </a-list-item-meta>
          <template #actions>
            <a-tag :color="getDifficultyColor(item.difficulty)">
              {{ getDifficultyText(item.difficulty) }}
            </a-tag>
            <a-button type="link" @click="handlePractice(item)">
              开始练习
            </a-button>
          </template>
        </a-list-item>
      </template>
    </a-list>

    <!-- 答题对话框 -->
    <a-modal
      v-model:open="modalVisible"
      title="答题练习"
      width="800px"
      @ok="handleSubmitAnswer"
    >
      <div class="question-content">
        <h3>{{ currentQuestion.content }}</h3>
        <a-radio-group v-model:value="userAnswer" v-if="currentQuestion.type === 'choice'">
          <a-radio
            v-for="(option, index) in currentQuestion.options"
            :key="index"
            :value="option.key"
            style="display: block; margin: 10px 0"
          >
            {{ option.key }}. {{ option.value }}
          </a-radio>
        </a-radio-group>
        <a-radio-group v-model:value="userAnswer" v-if="currentQuestion.type === 'truefalse'">
          <a-radio value="true" style="display: block; margin: 10px 0">正确</a-radio>
          <a-radio value="false" style="display: block; margin: 10px 0">错误</a-radio>
        </a-radio-group>
        <a-textarea v-model:value="userAnswer" v-if="currentQuestion.type === 'analysis'" rows="6" />
      </div>
    </a-modal>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getQuestionList, submitAnswer } from '@/api/question'

const loading = ref(false)
const questions = ref([])
const category = ref('')
const questionType = ref('')
const modalVisible = ref(false)
const currentQuestion = ref({})
const userAnswer = ref('')

const pagination = reactive({
  page: 1,
  pageSize: 10,
  total: 0,
  onChange: (page) => {
    pagination.page = page
    loadQuestions()
  }
})

const getDifficultyColor = (level) => {
  const map = { 1: 'green', 2: 'cyan', 3: 'blue', 4: 'orange', 5: 'red' }
  return map[level] || 'default'
}

const getDifficultyText = (level) => {
  const map = { 1: '入门', 2: '简单', 3: '中等', 4: '困难', 5: '专家' }
  return map[level] || '未知'
}

const loadQuestions = async () => {
  loading.value = true
  try {
    const data = await getQuestionList({
      category: category.value,
      type: questionType.value,
      page: pagination.page,
      pageSize: pagination.pageSize
    })
    questions.value = data.list
    pagination.total = data.total
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handlePractice = (item) => {
  currentQuestion.value = item
  userAnswer.value = ''
  modalVisible.value = true
}

const handleSubmitAnswer = async () => {
  await submitAnswer({
    questionId: currentQuestion.value.id,
    answer: userAnswer.value
  })
  modalVisible.value = false
}

onMounted(() => {
  loadQuestions()
})
</script>

<style scoped>
.practice-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  padding: 16px;
  background: #fff;
  border-radius: 4px;
}

.question-content h3 {
  margin-bottom: 20px;
}
</style>
