<template>
  <div class="document-upload-container">
    <!-- 上传区域 -->
    <el-upload
        ref="uploadRef"
        :auto-upload="false"
        :accept="acceptTypes"
        :before-upload="handleBeforeUpload"
        :on-change="handleFileChange"
        :on-remove="handleFileRemove"
        :file-list="fileList"
        drag
        action="#"
        multiple
    >
      <el-icon class="el-icon--upload"><upload-filled /></el-icon>
      <div class="el-upload__text">
        拖拽文件到此处或 <em>点击上传</em>
      </div>
      <template #tip>
        <div class="el-upload__tip">
          支持 {{ acceptTypes }} 格式，单个文件不超过 {{ maxSize }}MB
        </div>
      </template>
    </el-upload>

    <!-- 操作按钮 -->
    <div class="action-buttons">
      <el-button type="primary" @click="handleUpload" :loading="uploading">
        <el-icon><Upload /></el-icon>
        开始上传
      </el-button>
      <el-button @click="handleClear">
        <el-icon><Delete /></el-icon>
        清空列表
      </el-button>
    </div>

    <!-- 上传进度 -->
    <el-dialog v-model="progressDialogVisible" title="上传进度" width="400px">
      <div v-for="file in uploadingFiles" :key="file.name" class="progress-item">
        <div class="file-name">{{ file.name }}</div>
        <el-progress :percentage="file.progress" />
        <div class="status-text">{{ file.statusText }}</div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { UploadFilled, Upload, Delete } from '@element-plus/icons-vue'

// Props
const props = defineProps({
  caseId: {
    type: String,
    required: true
  },
  triggerMode: {
    type: String,
    default: 'auto' // auto/manual
  }
})

// Emits
const emit = defineEmits(['upload-success', 'upload-error', 'upload-complete'])

// 响应式数据
const uploadRef = ref(null)
const fileList = ref([])
const uploading = ref(false)
const progressDialogVisible = ref(false)
const uploadingFiles = ref([])

// 配置
const acceptTypes = '.pdf,.docx,.doc,.jpg,.jpeg,.png'
const maxSize = 10 // MB

// 上传前校验
const handleBeforeUpload = (rawFile) => {
  // 文件大小校验
  const sizeInMB = rawFile.size / 1024 / 1024
  if (sizeInMB > maxSize) {
    ElMessage.error(`文件大小不能超过 ${maxSize}MB`)
    return false
  }

  // 文件格式校验
  const ext = rawFile.name.substring(rawFile.name.lastIndexOf('.')).toLowerCase()
  if (!acceptTypes.includes(ext)) {
    ElMessage.error(`不支持的文件格式: ${ext}`)
    return false
  }

  return true
}

// 文件变更
const handleFileChange = (uploadFile, uploadFiles) => {
  fileList.value = uploadFiles
}

// 文件移除
const handleFileRemove = (uploadFile, uploadFiles) => {
  fileList.value = uploadFiles
}

// 开始上传
const handleUpload = async () => {
  if (fileList.value.length === 0) {
    ElMessage.warning('请选择要上传的文件')
    return
  }

  uploading.value = true
  progressDialogVisible.value = true
  uploadingFiles.value = fileList.value.map(f => ({
    name: f.name,
    progress: 0,
    statusText: '等待中...'
  }))

  const formData = new FormData()

  for (let i = 0; i < fileList.value.length; i++) {
    const file = fileList.value[i]
    formData.append('files', file.raw)

    // 更新进度
    const fileProgress = uploadingFiles.value[i]
    fileProgress.statusText = '上传中...'

    try {
      // TODO: 调用真实API
      // const response = await axios.post(
      //   `/api/card-fill/upload?caseId=${props.caseId}&triggerMode=${props.triggerMode}`,
      //   formData,
      //   {
      //     onUploadProgress: (progressEvent) => {
      //       const percent = Math.round((progressEvent.loaded * 100) / progressEvent.total)
      //       fileProgress.progress = percent
      //     }
      //   }
      // )

      // 模拟上传
      await simulateUpload(file, i)

      fileProgress.progress = 100
      fileProgress.statusText = '上传完成'
      fileProgress.status = 'success'

      ElMessage.success(`${file.name} 上传成功`)
      emit('upload-success', { fileName: file.name, documentId: Date.now() })

    } catch (error) {
      fileProgress.statusText = '上传失败'
      fileProgress.status = 'error'
      ElMessage.error(`${file.name} 上传失败`)
      emit('upload-error', { fileName: file.name, error })
    }
  }

  uploading.value = false
  emit('upload-complete', { caseId: props.caseId, fileCount: fileList.value.length })

  // 3秒后关闭进度弹窗
  setTimeout(() => {
    progressDialogVisible.value = false
  }, 3000)
}

// 清空列表
const handleClear = () => {
  ElMessageBox.confirm('确定要清空文件列表吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    fileList.value = []
    ElMessage.success('已清空')
  }).catch(() => {})
}

// 模拟上传进度
const simulateUpload = (file, index) => {
  return new Promise((resolve) => {
    let progress = 0
    const timer = setInterval(() => {
      progress += Math.random() * 30
      if (progress >= 100) {
        progress = 100
        clearInterval(timer)
        resolve()
      }
      uploadingFiles.value[index].progress = Math.round(progress)
    }, 500)
  })
}
</script>

<style scoped lang="scss">
.document-upload-container {
  .el-upload {
    width: 100%;

    .el-upload-dragger {
      width: 100%;
      min-height: 200px;
    }
  }

  .action-buttons {
    margin-top: 20px;
    display: flex;
    gap: 10px;
    justify-content: center;
  }

  .progress-item {
    margin-bottom: 20px;

    .file-name {
      font-weight: bold;
      margin-bottom: 5px;
    }

    .status-text {
      font-size: 12px;
      color: #666;
      margin-top: 5px;
    }
  }
}
</style>
