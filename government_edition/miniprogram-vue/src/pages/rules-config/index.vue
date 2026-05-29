<template>
  <view class="page">
    <!-- 顶部说明 -->
    <view class="intro-section">
      <view class="intro-icon">
        <text>&#9881;</text>
      </view>
      <view class="intro-text">
        <text class="intro-title">规则引擎配置</text>
        <text class="intro-desc">配置案件预警规则、阈值和触发条件，系统将根据规则自动识别风险。</text>
      </view>
    </view>

    <!-- 配置级别说明 -->
    <view class="config-notice">
      <text class="notice-label">配置说明：</text>
      <text class="notice-text">案件管理部门配置为基础规则，承办人可在部门规则基础上进行个性化修改</text>
    </view>

    <!-- 规则分类 -->
    <view class="category-section">
      <view class="category-list">
        <view 
          class="category-item {{ currentCategory === item.key ? 'active' : '' }}"
          wx:for="{{ categories }}"
          wx:key="key"
          bindtap="onCategoryChange"
          data-key="{{ item.key }}"
        >
          <text class="cat-icon">{{ item.icon }}</text>
          <text class="cat-name">{{ item.name }}</text>
          <text class="cat-count">{{ getCategoryCount(item.key) }}条</text>
        </view>
      </view>
    </view>

    <!-- 二级分类切换 -->
    <view class="sub-tabs" wx:if="{{ currentCategory === 'deadline' || currentCategory === 'procedure' }}">
      <view 
        class="sub-tab {{ subCategory === 'dept' ? 'active' : '' }}"
        bindtap="onSubCategoryChange"
        data-type="dept"
      >
        <text>部门基础配置</text>
      </view>
      <view 
        class="sub-tab {{ subCategory === 'personal' ? 'active' : '' }}"
        bindtap="onSubCategoryChange"
        data-type="personal"
      >
        <text>承办人个性化</text>
      </view>
    </view>

    <!-- 规则列表 - 部门配置 -->
    <view class="rules-section" wx:if="{{ subCategory === 'dept' }}">
      <view class="rules-header">
        <text class="rules-title">{{ currentCategoryName }} - 部门基础配置</text>
        <view class="add-btn" bindtap="onShowAdd">
          <text>+ 新增规则</text>
        </view>
      </view>

      <view class="rule-card" wx:for="{{ filteredRules }}" wx:key="id">
        <view class="rule-header">
          <view class="rule-info">
            <text class="rule-name">{{ item.name }}</text>
            <view class="rule-tags">
              <view class="tag {{ item.enabled ? 'success' : 'info' }}">
                <text>{{ item.enabled ? '已启用' : '已禁用' }}</text>
              </view>
              <view class="tag warning" wx:if="{{ item.allowPersonalize }}">
                <text>允许个性化</text>
              </view>
            </view>
          </view>
          <view class="rule-actions">
            <view class="action-btn" bindtap="onEdit" data-id="{{ item.id }}">
              <text>编辑</text>
            </view>
            <view class="action-btn danger" bindtap="onDelete" data-id="{{ item.id }}">
              <text>删除</text>
            </view>
          </view>
        </view>

        <text class="rule-desc">{{ item.description }}</text>

        <!-- 参数配置 -->
        <view class="rule-params" wx:if="{{ item.params.length > 0 }}">
          <view class="param-item" wx:for="{{ item.params }}" wx:key="key" wx:for-item="param">
            <text class="param-label">{{ param.label }}</text>
            <input 
              wx:if="{{ param.type === 'number' }}"
              type="number"
              value="{{ param.value }}"
              class="param-input"
              bindchange="onParamChange"
              data-rule-id="{{ item.id }}"
              data-param-key="{{ param.key }}"
            />
            <picker 
              wx:elif="{{ param.type === 'select' }}"
              value="{{ param.value }}"
              range="{{ param.options }}"
              bindchange="onParamSelectChange"
              data-rule-id="{{ item.id }}"
              data-param-key="{{ param.key }}"
            >
              <view class="param-picker">
                <text>{{ param.options[param.value] }}</text>
                <text class="arrow">›</text>
              </view>
            </picker>
          </view>
        </view>

        <view class="rule-footer">
          <text class="trigger-count">最近30天触发：{{ item.triggerCount }}次</text>
          <switch 
            checked="{{ item.enabled }}"
            bindchange="onToggleRule"
            data-id="{{ item.id }}"
            color="#1a365d"
          />
        </view>
      </view>
    </view>

    <!-- 规则列表 - 个人配置 -->
    <view class="rules-section personal-mode" wx:else>
      <view class="rules-header">
        <text class="rules-title">{{ currentCategoryName }} - 承办人个性化配置</text>
      </view>

      <view class="personal-notice">
        <text>以下规则允许承办人进行个性化调整。红色项表示沿用部门配置，绿色项表示已自定义。</text>
      </view>

      <view class="rule-card personal" wx:for="{{ personalizableRules }}" wx:key="id">
        <view class="rule-header">
          <view class="rule-info">
            <text class="rule-name">{{ item.name }}</text>
            <view class="tag {{ item.personalized ? 'success' : 'warning' }}">
              <text>{{ item.personalized ? '已自定义' : '使用部门配置' }}</text>
            </view>
          </view>
          <view class="rule-actions">
            <view class="action-btn" bindtap="onEditPersonal" data-id="{{ item.id }}">
              <text>{{ item.personalized ? '修改' : '自定义' }}</text>
            </view>
            <view class="action-btn" wx:if="{{ item.personalized }}" bindtap="onResetDefault" data-id="{{ item.id }}">
              <text>恢复默认</text>
            </view>
          </view>
        </view>

        <view class="personal-params">
          <view class="param-item" wx:for="{{ item.params }}" wx:key="key" wx:for-item="param">
            <text class="param-label">{{ param.label }}</text>
            <view class="param-value">
              <view class="tag {{ item.personalized ? 'success' : 'error' }}">
                <text>{{ param.type === 'select' ? param.options[param.value] : param.value }}</text>
              </view>
              <text class="value-note {{ item.personalized ? 'customized' : 'default' }}">
                {{ item.personalized ? '已自定义' : '部门默认' }}
              </text>
            </view>
          </view>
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
        { key: 'deadline', name: '期限规则', icon: '⏰' },
        { key: 'document', name: '文书规范', icon: '📄' },
        { key: 'property', name: '财物管理', icon: '💰' },
        { key: 'procedure', name: '程序合规', icon: '📋' }
      ],
      rules: [
        { id: 1, name: '案件超期预警', category: 'deadline', description: '距离法定办案期限剩余N天时触发预警', enabled: true, allowPersonalize: true, triggerCount: 45, personalized: false, params: [
          { key: 'days', label: '预警提前天数', type: 'number', value: 3 },
          { key: 'level', label: '风险等级', type: 'select', value: 0, options: ['高风险', '中风险', '低风险'] }
        ]},
        { id: 2, name: '退查重报提醒', category: 'deadline', description: '案件退查后重新报捕时进行提醒', enabled: true, allowPersonalize: true, triggerCount: 12, personalized: false, params: [
          { key: 'hours', label: '提醒时限(小时)', type: 'number', value: 24 }
        ]},
        { id: 3, name: '文书格式检查', category: 'document', description: '检测起诉书、讯问笔录等文书格式是否规范', enabled: true, allowPersonalize: false, triggerCount: 23, params: []},
        { id: 4, name: '涉案财物异常', category: 'property', description: '监控涉案财物标签缺失、台账不符等异常情况', enabled: true, allowPersonalize: true, triggerCount: 12, personalized: false, params: [
          { key: 'checkFrequency', label: '检查频率', type: 'select', value: 0, options: ['实时', '每日', '每周'] }
        ]}
      ]
    }
  },

  computed: {
    filteredRules() {
      return this.rules.filter(r => r.category === this.currentCategory)
    },
    personalizableRules() {
      return this.rules.filter(r => r.allowPersonalize && r.category === this.currentCategory)
    }
  },

  methods: {
    getCategoryCount(cat) {
      return this.rules.filter(r => r.category === cat).length
    },

    onCategoryChange(e) {
      this.currentCategory = e.currentTarget.dataset.key
      this.subCategory = 'dept'
      this.currentCategoryName = this.categories.find(c => c.key === this.currentCategory)?.name || ''
      this.$forceUpdate && this.$forceUpdate()
    },

    onSubCategoryChange(e) {
      this.subCategory = e.currentTarget.dataset.type
      this.$forceUpdate && this.$forceUpdate()
    },

    onShowAdd() {
      uni.showToast({ title: '新增规则开发中', icon: 'none' })
    },

    onEdit(e) {
      uni.showToast({ title: '编辑规则开发中', icon: 'none' })
    },

    onDelete(e) {
      uni.showModal({
        title: '确认删除',
        content: '删除后无法恢复，确认删除该规则？',
        success: (res) => {
          if (res.confirm) {
            uni.showToast({ title: '删除成功', icon: 'success' })
          }
        }
      })
    },

    onToggleRule(e) {
      const id = e.currentTarget.dataset.id
      const rule = this.rules.find(r => r.id === id)
      if (rule) {
        rule.enabled = e.detail.value
        uni.showToast({ title: rule.enabled ? '规则已启用' : '规则已禁用', icon: 'success' })
      }
    },

    onParamChange(e) {
      const ruleId = e.currentTarget.dataset.ruleId
      const paramKey = e.currentTarget.dataset.paramKey
      const rule = this.rules.find(r => r.id === ruleId)
      if (rule) {
        const param = rule.params.find(p => p.key === paramKey)
        if (param) param.value = parseInt(e.detail.value) || 0
      }
    },

    onParamSelectChange(e) {
      const ruleId = e.currentTarget.dataset.ruleId
      const paramKey = e.currentTarget.dataset.paramKey
      const rule = this.rules.find(r => r.id === ruleId)
      if (rule) {
        const param = rule.params.find(p => p.key === paramKey)
        if (param) param.value = e.detail.value
      }
    },

    onEditPersonal(e) {
      uni.showToast({ title: '自定义配置开发中', icon: 'none' })
    },

    onResetDefault(e) {
      const id = e.currentTarget.dataset.id
      const rule = this.rules.find(r => r.id === id)
      if (rule) {
        rule.personalized = false
        this.$forceUpdate && this.$forceUpdate()
        uni.showToast({ title: '已恢复默认配置', icon: 'success' })
      }
    }
  }
}
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20rpx 30rpx 120rpx;
}

.intro-section {
  background: linear-gradient(135deg, #1a365d 0%, #2d5a87 100%);
  border-radius: 16rpx;
  padding: 30rpx;
  margin-bottom: 20rpx;
  display: flex;
  gap: 24rpx;
}

.intro-icon {
  width: 80rpx;
  height: 80rpx;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 16rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  
  text {
    font-size: 40rpx;
  }
}

.intro-text {
  flex: 1;
}

.intro-title {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8rpx;
}

.intro-desc {
  display: block;
  font-size: 24rpx;
  color: rgba(255, 255, 255, 0.85);
  line-height: 1.5;
}

.config-notice {
  background: #e6f7ff;
  border-radius: 12rpx;
  padding: 20rpx 24rpx;
  margin-bottom: 20rpx;
  border-left: 6rpx solid #1890ff;
}

.notice-label {
  display: block;
  font-size: 26rpx;
  font-weight: 500;
  color: #1890ff;
  margin-bottom: 6rpx;
}

.notice-text {
  display: block;
  font-size: 24rpx;
  color: #606266;
}

.category-section {
  margin-bottom: 20rpx;
}

.category-list {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16rpx;
}

.category-item {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx 16rpx;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
  
  &.active {
    background: linear-gradient(135deg, #1a365d 0%, #2d5a87 100%);
    
    .cat-name, .cat-count {
      color: rgba(255, 255, 255, 0.85);
    }
  }
}

.cat-icon {
  font-size: 40rpx;
}

.cat-name {
  font-size: 24rpx;
  color: #666;
  font-weight: 500;
}

.cat-count {
  font-size: 20rpx;
  color: #909399;
}

.sub-tabs {
  display: flex;
  background: #fff;
  border-radius: 12rpx;
  padding: 8rpx;
  margin-bottom: 20rpx;
}

.sub-tab {
  flex: 1;
  padding: 20rpx;
  text-align: center;
  font-size: 28rpx;
  color: #666;
  border-radius: 8rpx;
  
  &.active {
    background: linear-gradient(135deg, #1a365d 0%, #2d5a87 100%);
    color: #fff;
  }
}

.rules-section {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
}

.rules-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20rpx;
  padding-bottom: 20rpx;
  border-bottom: 1rpx solid #f0f0f0;
}

.rules-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #303133;
}

.add-btn {
  background: linear-gradient(135deg, #1a365d 0%, #2d5a87 100%);
  color: #fff;
  padding: 12rpx 24rpx;
  border-radius: 8rpx;
  font-size: 26rpx;
}

.rule-card {
  background: #f9fafc;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  
  &.personal {
    border-left: 6rpx solid #e6a23c;
  }
}

.rule-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16rpx;
}

.rule-info {
  display: flex;
  flex-direction: column;
  gap: 10rpx;
}

.rule-name {
  font-size: 30rpx;
  font-weight: 600;
  color: #303133;
}

.rule-tags {
  display: flex;
  gap: 10rpx;
}

.rule-actions {
  display: flex;
  gap: 16rpx;
}

.action-btn {
  font-size: 26rpx;
  color: #409eff;
  
  &.danger {
    color: #f56c6c;
  }
}

.rule-desc {
  display: block;
  font-size: 26rpx;
  color: #606266;
  line-height: 1.6;
  margin-bottom: 20rpx;
}

.rule-params {
  background: #fff;
  border-radius: 12rpx;
  padding: 16rpx 20rpx;
  margin-bottom: 16rpx;
}

.param-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16rpx 0;
  border-bottom: 1rpx solid #f0f0f0;
  
  &:last-child {
    border-bottom: none;
  }
}

.param-label {
  font-size: 28rpx;
  color: #606266;
}

.param-input {
  width: 140rpx;
  background: #f5f5f5;
  border: 1rpx solid #dcdfe6;
  border-radius: 6rpx;
  padding: 10rpx 16rpx;
  font-size: 26rpx;
  text-align: center;
}

.param-picker {
  display: flex;
  align-items: center;
  gap: 8rpx;
  padding: 10rpx 20rpx;
  background: #f5f5f5;
  border-radius: 6rpx;
  font-size: 26rpx;
  color: #303133;
}

.arrow {
  font-size: 28rpx;
  color: #909399;
}

.rule-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 16rpx;
  border-top: 1rpx solid #ebeef5;
}

.trigger-count {
  font-size: 24rpx;
  color: #909399;
}

.tag {
  display: inline-block;
  padding: 6rpx 16rpx;
  border-radius: 4rpx;
  font-size: 22rpx;
  
  text {
    color: inherit;
  }
  
  &.success { background: #f6ffed; color: #52c41a; }
  &.warning { background: #fffbe6; color: #faad14; }
  &.error { background: #fff1f0; color: #f5222d; }
  &.info { background: #f5f5f5; color: #909399; }
}

.personal-notice {
  background: #fffbe6;
  border-radius: 12rpx;
  padding: 20rpx 24rpx;
  margin-bottom: 20rpx;
  border-left: 6rpx solid #faad14;
  
  text {
    font-size: 24rpx;
    color: #606266;
  }
}

.personal-params {
  display: flex;
  flex-direction: column;
  gap: 12rpx;
}

.param-value {
  display: flex;
  align-items: center;
  gap: 12rpx;
}

.value-note {
  font-size: 22rpx;
  
  &.default { color: #f56c6c; }
  &.customized { color: #67c23a; }
}
</style>
