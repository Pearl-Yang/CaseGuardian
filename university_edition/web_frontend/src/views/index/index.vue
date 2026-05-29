<template>
	<view class="content">
		<view class="header-section">
			<text class="app-title">青朗法治智能平台</text>
			<text class="app-subtitle">法院办案流程全流程监控</text>
		</view>

		<view class="quick-entry">
			<view class="entry-card" @click="goToProcessMonitor">
				<view class="card-icon" style="background: linear-gradient(135deg, #409eff, #67c23a);">
					<text class="icon-text">⚖️</text>
				</view>
				<view class="card-content">
					<text class="card-title">办案流程监控</text>
					<text class="card-desc">民事、刑事、行政案件全流程追踪</text>
				</view>
				<view class="card-arrow">›</view>
			</view>

			<view class="entry-card" @click="goToDashboard">
				<view class="card-icon" style="background: linear-gradient(135deg, #e6a23c, #f56c6c);">
					<text class="icon-text">📊</text>
				</view>
				<view class="card-content">
					<text class="card-title">数据看板</text>
					<text class="card-desc">案件统计分析与可视化</text>
				</view>
				<view class="card-arrow">›</view>
			</view>

			<view class="entry-card" @click="goToCaseLibrary">
				<view class="card-icon" style="background: linear-gradient(135deg, #67c23a, #409eff);">
					<text class="icon-text">📚</text>
				</view>
				<view class="card-content">
					<text class="card-title">案例知识库</text>
					<text class="card-desc">海量案例与法律知识</text>
				</view>
				<view class="card-arrow">›</view>
			</view>

			<view class="entry-card" @click="goToCompetition">
				<view class="card-icon" style="background: linear-gradient(135deg, #1a365d, #2d5a87);">
					<text class="icon-text">🏆</text>
				</view>
				<view class="card-content">
					<text class="card-title">知识竞赛</text>
					<text class="card-desc">法律知识竞赛与排名</text>
				</view>
				<view class="card-arrow">›</view>
			</view>
		</view>

		<view class="stats-overview">
			<view class="stats-title">今日数据概览</view>
			<view class="stats-grid">
				<view class="stat-item">
					<text class="stat-num">42</text>
					<text class="stat-label">在办案件</text>
				</view>
				<view class="stat-item">
					<text class="stat-num warning">8</text>
					<text class="stat-label">即将超期</text>
				</view>
				<view class="stat-item">
					<text class="stat-num danger">3</text>
					<text class="stat-label">已超期</text>
				</view>
				<view class="stat-item">
					<text class="stat-num success">15</text>
					<text class="stat-label">今日办结</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script>
	export default {
		data() {
			return {
				title: 'Hello'
			}
		},
		onLoad() {

		},
		methods: {
			goToProcessMonitor() {
				uni.navigateTo({
					url: '/pages/process-monitor/index'
				})
			},
			goToDashboard() {
				uni.switchTab({
					url: '/pages/dashboard/index'
				})
			},
			goToCaseLibrary() {
				uni.switchTab({
					url: '/pages/case-library/index'
				})
			},
			goToCompetition() {
				uni.switchTab({
					url: '/pages/competition/index'
				})
			}
		}
	}
</script>

<style>
	.content {
		min-height: 100vh;
		background: #f0f4f8;
		padding: 20rpx;
	}

	.header-section {
		display: flex;
		flex-direction: column;
		align-items: center;
		margin-bottom: 40rpx;
		margin-top: 40rpx;
	}

	.app-title {
		font-size: 40rpx;
		font-weight: bold;
		color: #1a365d;
		margin-bottom: 12rpx;
	}

	.app-subtitle {
		font-size: 26rpx;
		color: #666;
	}

	.quick-entry {
		display: flex;
		flex-direction: column;
		gap: 20rpx;
		margin-bottom: 40rpx;
	}

	.entry-card {
		background: #fff;
		border-radius: 16rpx;
		padding: 24rpx;
		display: flex;
		align-items: center;
		gap: 20rpx;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
		transition: all 0.3s;
	}

	.entry-card:active {
		transform: scale(0.98);
		box-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.1);
	}

	.card-icon {
		width: 80rpx;
		height: 80rpx;
		border-radius: 16rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.icon-text {
		font-size: 48rpx;
	}

	.card-content {
		flex: 1;
		display: flex;
		flex-direction: column;
		gap: 8rpx;
	}

	.card-title {
		font-size: 30rpx;
		font-weight: 600;
		color: #333;
	}

	.card-desc {
		font-size: 24rpx;
		color: #999;
	}

	.card-arrow {
		font-size: 48rpx;
		color: #d9d9d9;
		font-weight: 300;
	}

	.stats-overview {
		background: #fff;
		border-radius: 16rpx;
		padding: 24rpx;
		box-shadow: 0 4rpx 12rpx rgba(0, 0, 0, 0.05);
	}

	.stats-title {
		font-size: 28rpx;
		font-weight: 600;
		color: #333;
		margin-bottom: 20rpx;
	}

	.stats-grid {
		display: grid;
		grid-template-columns: repeat(2, 1fr);
		gap: 16rpx;
	}

	.stat-item {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 20rpx;
		background: #f9fafc;
		border-radius: 12rpx;
	}

	.stat-num {
		font-size: 36rpx;
		font-weight: bold;
		color: #333;
		margin-bottom: 6rpx;
	}

	.stat-num.warning {
		color: #e6a23c;
	}

	.stat-num.danger {
		color: #f56c6c;
	}

	.stat-num.success {
		color: #67c23a;
	}

	.stat-label {
		font-size: 24rpx;
		color: #999;
	}
</style>
