<template>
  <view class="app-container">
    <!-- uni-app 会自动渲染页面组件 -->
  </view>
</template>

<script>
export default {
  onLaunch() {
    console.log('App Launch - 检管家智慧法治平台')
  },
  onShow() {
    console.log('App Show')
  },
  onHide() {
    console.log('App Hide')
  }
}
</script>

<style>
page {
  background-color: #f5f7fa;
}
.app-container {
  min-height: 100vh;
}
</style>
