<template>
  <view class="page">
    <view class="intro-section">
      <view class="intro-icon"><text>⚙️</text></view>
      <view class="intro-text">
        <text class="title">规则引擎配置</text>
        <text class="desc">配置案件预警规则、阈值和触发条件</text>
      </view>
    </view>

    <view class="category-section">
      <view class="category-item {{ currentCategory === item.key ? 'active' : '' }}" wx:for="{{ categories }}" wx:key="key" bindtap="onCategory" data-key="{{ item.key }}">
        <text class="cat-icon">{{ item.icon }}</text>
        <text class="cat-name">{{ item.name }}</text>
        <text class="cat-count">{{ item.count }}条</text>
      </view>
    </view>

    <view class="sub-tabs">
      <view class="sub-tab {{ subCategory === 'dept' ? 'active' : '' }}" bindtap="onSubCategory" data-type="dept"><text>部门配置</text></view>
      <view class="sub-tab {{ subCategory === 'personal' ? 'active' : '' }}" bindtap="onSubCategory" data-type="personal"><text>个性化</text></view>
    </view>

    <view class="rules-section">
      <view class="rules-header">
        <text class="rules-title">{{ currentCategoryName }}</text>
        <view class="add-btn" wx:if="{{ subCategory === 'dept' }}"><text>+ 新增规则</text></view>
      </view>

      <view class="rule-card" wx:for="{{ filteredRules }}" wx:key="id">
        <view class="rule-header">
          <text class="rule-name">{{ item.name }}</text>
          <view class="rule-tags">
            <view class="tag {{ item.enabled ? 'success' : 'info' }}"><text>{{ item.enabled ? '已启用' : '已禁用' }}</text></view>
            <view class="tag warning" wx:if="{{ item.allowPersonalize }}"><text>可个性化</text></view>
          </view>
        </view>
        <text class="rule-desc">{{ item.description }}</text>
        <view class="rule-params" wx:if="{{ item.params.length > 0 }}">
          <view class="param-item" wx:for="{{ item.params }}" wx:key="key" wx:for-item="p">
            <text class="param-label">{{ p.label }}</text>
            <input type="number" value="{{ p.value }}" class="param-input" />
          </view>
        </view>
        <view class="rule-footer">
          <text class="trigger-count">最近触发：{{ item.triggerCount }}次</text>
          <switch checked="{{ item.enabled }}" bindchange="onToggle" data-id="{{ item.id }}" color="#1a365d" />
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      currentCategory: 'deadline',
      currentCategoryName: '期限规则',
      subCategory: 'dept',
      categories: [
        { key: 'deadline', name: '期限规则', icon: '⏰', count: 3 },
        { key: 'document', name: '文书规范', icon: '📄', count: 2 },
        { key: 'property', name: '财物管理', icon: '💰', count: 2 },
        { key: 'procedure', name: '程序合规', icon: '📋', count: 2 }
      ],
      rules: [
        { id: 1, name: '案件超期预警', category: 'deadline', description: '距离法定办案期限剩余N天时触发预警', enabled: true, allowPersonalize: true, triggerCount: 45, params: [{ key: 'days', label: '预警天数', value: 3 }] },
        { id: 2, name: '退查重报提醒', category: 'deadline', description: '案件退查后重新报捕时进行提醒', enabled: true, allowPersonalize: true, triggerCount: 12, params: [{ key: 'hours', label: '提醒时限(小时)', value: 24 }] },
        { id: 3, name: '文书格式检查', category: 'document', description: '检测起诉书、讯问笔录等文书格式是否规范', enabled: true, allowPersonalize: false, triggerCount: 23, params: [] },
        { id: 4, name: '涉案财物异常', category: 'property', description: '监控涉案财物标签缺失、台账不符等异常', enabled: true, allowPersonalize: true, triggerCount: 12, params: [] }
      ]
    }
  },
  computed: {
    filteredRules() {
      return this.rules.filter(r => r.category === this.currentCategory)
    }
  },
  methods: {
    onCategory(e) {
      const key = e.currentTarget.dataset.key
      const cat = this.categories.find(c => c.key === key)
      this.currentCategory = key
      this.currentCategoryName = cat.name
      this.$forceUpdate && this.$forceUpdate()
    },
    onSubCategory(e) { this.subCategory = e.currentTarget.dataset.type },
    onToggle(e) {
      const rule = this.rules.find(r => r.id === e.currentTarget.dataset.id)
      if (rule) { rule.enabled = e.detail.value; this.$forceUpdate && this.$forceUpdate() }
    }
  }
}
</script>

<style scoped>
.page { min-height: 100vh; background: #f5f7fa; padding-bottom: 120rpx }
.intro-section { background: linear-gradient(135deg, #1a365d, #2d5a87); padding: 30rpx; display: flex; gap: 24rpx }
.intro-icon { width: 80rpx; height: 80rpx; background: rgba(255,255,255,0.2); border-radius: 16rpx; display: flex; align-items: center; justify-content: center }
.intro-icon text { font-size: 40rpx }
.intro-text { flex: 1 }
.intro-text .title { display: block; font-size: 32rpx; font-weight: 600; color: #fff; margin-bottom: 8rpx }
.intro-text .desc { display: block; font-size: 24rpx; color: rgba(255,255,255,0.85) }
.category-section { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16rpx; padding: 20rpx; background: #fff }
.category-item { background: #f5f7fa; border-radius: 16rpx; padding: 24rpx 16rpx; display: flex; flex-direction: column; align-items: center; gap: 8rpx }
.category-item.active { background: linear-gradient(135deg, #1a365d, #2d5a87) }
.cat-icon { font-size: 40rpx }
.cat-name { font-size: 24rpx; color: #666 }
.cat-count { font-size: 20rpx; color: #999 }
.category-item.active .cat-name, .category-item.active .cat-count { color: rgba(255,255,255,0.85) }
.sub-tabs { display: flex; padding: 20rpx; background: #fff; gap: 20rpx }
.sub-tab { flex: 1; padding: 20rpx; text-align: center; background: #f5f7fa; border-radius: 12rpx; font-size: 28rpx; color: #666 }
.sub-tab.active { background: linear-gradient(135deg, #1a365d, #2d5a87); color: #fff }
.rules-section { padding: 20rpx }
.rules-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20rpx }
.rules-title { font-size: 30rpx; font-weight: 600; color: #303133 }
.add-btn { background: linear-gradient(135deg, #1a365d, #2d5a87); color: #fff; padding: 12rpx 24rpx; border-radius: 8rpx; font-size: 26rpx }
.rule-card { background: #fff; border-radius: 16rpx; padding: 24rpx; margin-bottom: 20rpx }
.rule-header { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 16rpx }
.rule-name { font-size: 30rpx; font-weight: 600; color: #303133 }
.rule-tags { display: flex; gap: 10rpx }
.tag { padding: 6rpx 16rpx; border-radius: 4rpx; font-size: 22rpx }
.tag.success { background: #f6ffed; color: #52c41a }
.tag.warning { background: #fffbe6; color: #faad14 }
.tag.info { background: #f5f5f5; color: #909399 }
.rule-desc { font-size: 26rpx; color: #606266; margin-bottom: 20rpx }
.rule-params { background: #f9fafc; border-radius: 12rpx; padding: 16rpx 20rpx; margin-bottom: 16rpx }
.param-item { display: flex; justify-content: space-between; align-items: center; padding: 16rpx 0; border-bottom: 1rpx solid #f0f0f0 }
.param-item:last-child { border-bottom: none }
.param-label { font-size: 28rpx; color: #606266 }
.param-input { width: 140rpx; background: #fff; border: 1rpx solid #dcdfe6; border-radius: 6rpx; padding: 10rpx 16rpx; font-size: 26rpx; text-align: center }
.rule-footer { display: flex; justify-content: space-between; align-items: center; padding-top: 16rpx; border-top: 1rpx solid #ebeef5 }
.trigger-count { font-size: 24rpx; color: #909399 }
</style>
