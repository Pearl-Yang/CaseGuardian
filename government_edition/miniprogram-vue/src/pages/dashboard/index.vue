<template>
  <view class="page">
    <view class="welcome-section">
      <view class="welcome-bg"></view>
      <view class="welcome-content">
        <view class="user-info">
          <view class="avatar"><text>李</text></view>
          <view class="user-text">
            <text class="greeting">{{ greeting }}</text>
            <text class="username">李检察官</text>
          </view>
        </view>
        <view class="welcome-stats">
          <view class="stat-item">
            <text class="stat-value">3</text>
            <text class="stat-label">今日新增</text>
          </view>
          <view class="stat-divider"></view>
          <view class="stat-item">
            <text class="stat-value warning">8</text>
            <text class="stat-label">待办任务</text>
          </view>
          <view class="stat-divider"></view>
          <view class="stat-item">
            <text class="stat-value danger">5</text>
            <text class="stat-label">风险预警</text>
          </view>
        </view>
      </view>
    </view>

    <view class="quick-entry-section">
      <view class="section-title"><text>快捷入口</text></view>
      <view class="quick-entry-grid">
        <view class="entry-item" bindtap="goToPage" data-url="/pages/case/index">
          <view class="entry-icon" style="background:#e3f2fd"><text>📁</text></view>
          <text class="entry-name">案件管理</text>
        </view>
        <view class="entry-item" bindtap="goToPage" data-url="/pages/knowledge/index">
          <view class="entry-icon" style="background:#e8f5e9"><text>📚</text></view>
          <text class="entry-name">知识库</text>
        </view>
        <view class="entry-item" bindtap="goToPage" data-url="/pages/case-library/index">
          <view class="entry-icon" style="background:#fff3e0"><text>📖</text></view>
          <text class="entry-name">案例库</text>
        </view>
        <view class="entry-item" bindtap="goToPage" data-url="/pages/warning/index">
          <view class="entry-icon" style="background:#fce4ec"><text>⚠️</text></view>
          <text class="entry-name">风险预警</text>
        </view>
      </view>
    </view>

    <view class="cases-section">
      <view class="section-header">
        <view class="section-title"><text>我的案件</text></view>
        <view class="section-more" bindtap="switchTab"><text>查看全部 ›</text></view>
      </view>
      <view class="case-list">
        <view class="case-card" wx:for="{{cases}}" wx:key="id">
          <view class="case-header">
            <view class="case-type {{item.type}}"><text>{{item.typeName}}</text></view>
            <text class="case-no">{{item.caseNo}}</text>
          </view>
          <text class="case-name">{{item.caseName}}</text>
          <view class="case-footer">
            <text class="case-stage">{{item.stage}}</text>
            <text class="case-days {{item.daysLeft<0?'danger':(item.daysLeft<=3?'warning':'')}}">
              {{item.daysLeft>=0?'剩余 '+item.daysLeft+' 天':'已超期 '+(-item.daysLeft)+' 天'}}
            </text>
          </view>
        </view>
      </view>
    </view>

    <view class="warning-section">
      <view class="section-header">
        <view class="section-title"><text>风险预警</text></view>
        <view class="section-more" bindtap="switchTab"><text>查看全部 ›</text></view>
      </view>
      <view class="warning-list">
        <view class="warning-card level-{{item.level}}" wx:for="{{warnings}}" wx:key="id">
          <view class="warning-indicator"></view>
          <view class="warning-content">
            <text class="warning-title">{{item.title}}</text>
            <text class="warning-desc">{{item.desc}}</text>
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
      greeting: '上午好',
      cases: [
        {id:1, caseName:'张三盗窃案', caseNo:'〔2026〕J15号', type:'criminal', typeName:'刑事', stage:'审理', progress:75, daysLeft:2},
        {id:2, caseName:'李四故意伤害案', caseNo:'〔2026〕J14号', type:'criminal', typeName:'刑事', stage:'立案', progress:25, daysLeft:5},
        {id:3, caseName:'王五诈骗案', caseNo:'〔2026〕J13号', type:'civil', typeName:'民事', stage:'裁判', progress:60, daysLeft:12},
        {id:4, caseName:'赵六合同纠纷案', caseNo:'〔2026〕J12号', type:'civil', typeName:'民事', stage:'执行', progress:90, daysLeft:-1}
      ],
      warnings: [
        {id:1, title:'案件即将超期', desc:'距离审结期限还有2天', level:'critical'},
        {id:2, title:'文书格式不规范', desc:'起诉书缺少盖章', level:'warning'},
        {id:3, title:'证据链不完整', desc:'缺少关键证人证言', level:'warning'}
      ]
    }
  },
  onLoad() {
    const h = new Date().getHours()
    if(h<6) this.greeting='凌晨好'
    else if(h<9) this.greeting='早上好'
    else if(h<12) this.greeting='上午好'
    else if(h<14) this.greeting='中午好'
    else if(h<18) this.greeting='下午好'
    else this.greeting='晚上好'
  },
  methods: {
    goToPage(e) {
      uni.navigateTo({url: e.currentTarget.dataset.url})
    },
    switchTab() {
      uni.switchTab({url: '/pages/case/index'})
    }
  }
}
</script>

<style scoped>
.page{min-height:100vh;background:#f5f7fa;padding-bottom:120rpx}
.welcome-section{position:relative;background:linear-gradient(135deg,#1a365d,#2d5a87);padding:40rpx 30rpx 60rpx}
.welcome-bg{position:absolute;top:0;left:0;right:0;height:200rpx;background:linear-gradient(135deg,#667eea,#764ba2);opacity:0.3}
.welcome-content{position:relative;z-index:1}
.user-info{display:flex;align-items:center;margin-bottom:40rpx}
.avatar{width:100rpx;height:100rpx;background:rgba(255,255,255,0.2);border-radius:50%;display:flex;align-items:center;justify-content:center;margin-right:20rpx}
.avatar text{font-size:40rpx;color:#fff;font-weight:bold}
.user-text{display:flex;flex-direction:column}
.greeting{font-size:28rpx;color:rgba(255,255,255,0.8);margin-bottom:8rpx}
.username{font-size:36rpx;color:#fff;font-weight:bold}
.welcome-stats{display:flex;background:rgba(255,255,255,0.15);border-radius:16rpx;padding:24rpx}
.stat-item{flex:1;display:flex;flex-direction:column;align-items:center}
.stat-value{font-size:40rpx;font-weight:bold;color:#fff;margin-bottom:8rpx}
.stat-value.warning{color:#ffd04b}
.stat-value.danger{color:#ff7875}
.stat-label{font-size:24rpx;color:rgba(255,255,255,0.8)}
.stat-divider{width:1rpx;height:60rpx;background:rgba(255,255,255,0.3)}
.quick-entry-section{padding:30rpx;margin-top:-40rpx}
.section-title{font-size:32rpx;font-weight:600;color:#303133;margin-bottom:24rpx}
.quick-entry-grid{display:grid;grid-template-columns:repeat(4,1fr);gap:20rpx;background:#fff;border-radius:16rpx;padding:30rpx;box-shadow:0 4rpx 16rpx rgba(0,0,0,0.05)}
.entry-item{display:flex;flex-direction:column;align-items:center}
.entry-icon{width:96rpx;height:96rpx;border-radius:24rpx;display:flex;align-items:center;justify-content:center;margin-bottom:12rpx}
.entry-icon text{font-size:48rpx}
.entry-name{font-size:24rpx;color:#606266}
.cases-section,.warning-section{padding:0 30rpx 30rpx}
.section-header{display:flex;justify-content:space-between;align-items:center;margin-bottom:20rpx}
.section-more{font-size:26rpx;color:#909399}
.case-list{background:#fff;border-radius:16rpx;padding:24rpx}
.case-card{padding:24rpx;background:#f9fafc;border-radius:12rpx;margin-bottom:16rpx}
.case-card:last-child{margin-bottom:0}
.case-header{display:flex;justify-content:space-between;align-items:center;margin-bottom:16rpx}
.case-type{padding:6rpx 16rpx;border-radius:6rpx;font-size:22rpx;color:#fff}
.case-type.criminal{background:#f56c6c}
.case-type.civil{background:#409eff}
.case-no{font-size:24rpx;color:#909399;font-family:monospace}
.case-name{display:block;font-size:30rpx;font-weight:600;color:#303133;margin-bottom:16rpx}
.case-footer{display:flex;justify-content:space-between;align-items:center}
.case-stage{font-size:24rpx;color:#606266}
.case-days{font-size:24rpx}
.case-days.warning{color:#e6a23c}
.case-days.danger{color:#f56c6c}
.warning-list{background:#fff;border-radius:16rpx;padding:24rpx}
.warning-card{display:flex;align-items:center;padding:20rpx;background:#f9fafc;border-radius:12rpx;margin-bottom:16rpx}
.warning-card:last-child{margin-bottom:0}
.warning-indicator{width:8rpx;height:80rpx;border-radius:4rpx;margin-right:20rpx}
.level-critical .warning-indicator{background:#f56c6c}
.level-warning .warning-indicator{background:#e6a23c}
.warning-content{flex:1}
.warning-title{display:block;font-size:28rpx;font-weight:600;color:#303133;margin-bottom:8rpx}
.warning-desc{display:block;font-size:24rpx;color:#606266}
</style>
