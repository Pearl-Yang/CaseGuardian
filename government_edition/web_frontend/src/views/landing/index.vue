<template>
  <div class="landing-page">
    <!-- 顶部导航栏 -->
    <header class="navbar" :class="{ scrolled: isScrolled }">
      <div class="navbar-container">
        <div class="navbar-brand">
          <div class="logo-icon">
            <svg width="28" height="28" viewBox="0 0 32 32" fill="none">
              <path d="M16 2L4 8v16l12 6 12-6V8L16 2z" fill="white" fill-opacity="0.9"/>
              <path d="M16 6l-8 4v10l8 4 8-4V10l-8-4z" fill="white" fill-opacity="0.3"/>
              <circle cx="16" cy="16" r="4" fill="white"/>
            </svg>
          </div>
          <span class="logo-text">检管家</span>
        </div>

        <nav class="navbar-nav">
          <a href="#home" class="nav-link active">首页</a>
          <a href="#features" class="nav-link">功能模块</a>
          <a href="#solutions" class="nav-link">解决方案</a>
          <a href="#cases" class="nav-link">客户案例</a>
          <a href="#contact" class="nav-link">联系我们</a>
        </nav>

        <div class="navbar-actions">
          <router-link to="/login" class="btn btn-outline">登录</router-link>
          <router-link to="/register" class="btn btn-primary">立即注册</router-link>
        </div>

        <button class="mobile-menu-btn" @click="mobileMenuOpen = !mobileMenuOpen">
          <svg v-if="!mobileMenuOpen" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="3" y1="6" x2="21" y2="6"/>
            <line x1="3" y1="12" x2="21" y2="12"/>
            <line x1="3" y1="18" x2="21" y2="18"/>
          </svg>
          <svg v-else width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18"/>
            <line x1="6" y1="6" x2="18" y2="18"/>
          </svg>
        </button>
      </div>

      <div class="mobile-menu" :class="{ open: mobileMenuOpen }">
        <a href="#home" class="mobile-nav-link" @click="mobileMenuOpen = false">首页</a>
        <a href="#features" class="mobile-nav-link" @click="mobileMenuOpen = false">功能模块</a>
        <a href="#solutions" class="mobile-nav-link" @click="mobileMenuOpen = false">解决方案</a>
        <a href="#cases" class="mobile-nav-link" @click="mobileMenuOpen = false">客户案例</a>
        <a href="#contact" class="mobile-nav-link" @click="mobileMenuOpen = false">联系我们</a>
        <div class="mobile-nav-actions">
          <router-link to="/login" class="btn btn-outline" @click="mobileMenuOpen = false">登录</router-link>
          <router-link to="/register" class="btn btn-primary" @click="mobileMenuOpen = false">立即注册</router-link>
        </div>
      </div>
    </header>

    <!-- Hero区域 -->
    <section id="home" class="hero">
      <div class="hero-bg">
        <img src="https://images.unsplash.com/photo-1589829545856-d10d557cf95f?w=1920&q=80" alt="Justice Hall" class="hero-image" />
        <div class="hero-overlay"></div>
      </div>

      <div class="hero-content">
        <div class="hero-badge">
          <span class="badge-dot"></span>
          <span>智慧政法 · 数字赋能</span>
        </div>
        <h1 class="hero-title">
          智慧法治<br/>
          <span class="highlight">赋能政法工作</span>
        </h1>
        <p class="hero-subtitle">
          打造高效的政法单位案件管理系统<br/>
          实现案件全流程智慧化管理
        </p>

        <div class="hero-features">
          <div class="hero-feature">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
              <polyline points="22 4 12 14.01 9 11.01"/>
            </svg>
            <span>全流程数字化</span>
          </div>
          <div class="hero-feature">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
              <polyline points="22 4 12 14.01 9 11.01"/>
            </svg>
            <span>AI智能辅助</span>
          </div>
          <div class="hero-feature">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
              <polyline points="22 4 12 14.01 9 11.01"/>
            </svg>
            <span>数据驱动决策</span>
          </div>
        </div>

        <div class="hero-actions">
          <router-link to="/register" class="btn btn-white btn-lg">
            立即体验
          </router-link>
          <a href="#features" class="btn btn-outline-white btn-lg">
            了解更多
          </a>
        </div>
      </div>

      <!-- 右侧统计卡片 -->
      <div class="hero-stats">
        <div class="stats-card">
          <div class="stats-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
              <circle cx="9" cy="7" r="4"/>
              <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
              <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
            </svg>
          </div>
          <div class="stats-info">
            <div class="stats-value">50<span class="stats-unit">+</span></div>
            <div class="stats-label">试点单位</div>
          </div>
        </div>
        <div class="stats-card">
          <div class="stats-icon blue">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
              <polyline points="14 2 14 8 20 8"/>
            </svg>
          </div>
          <div class="stats-info">
            <div class="stats-value">2000<span class="stats-unit">+</span></div>
            <div class="stats-label">案件管理</div>
          </div>
        </div>
        <div class="stats-card">
          <div class="stats-icon green">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
            </svg>
          </div>
          <div class="stats-info">
            <div class="stats-value">99.9<span class="stats-unit">%</span></div>
            <div class="stats-label">系统稳定</div>
          </div>
        </div>
      </div>
    </section>

    <!-- 功能模块 -->
    <section id="features" class="features">
      <div class="section-container">
        <div class="section-header">
          <span class="section-badge">核心功能</span>
          <h2 class="section-title">全方位智慧解决方案</h2>
          <p class="section-desc">我们提供完整的政法智慧平台功能，帮助您实现案件全流程数字化管理</p>
        </div>

        <div class="features-grid">
          <div class="feature-card" v-for="(feature, index) in features" :key="index">
            <div class="feature-image">
              <img :src="feature.image" :alt="feature.title" />
              <div class="feature-overlay">
                <div class="overlay-icon" v-html="feature.icon"></div>
              </div>
            </div>
            <div class="feature-content">
              <h3 class="feature-title">{{ feature.title }}</h3>
              <p class="feature-desc">{{ feature.desc }}</p>
              <ul class="feature-list">
                <li v-for="(item, i) in feature.items" :key="i">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="20 6 9 17 4 12"/>
                  </svg>
                  {{ item }}
                </li>
              </ul>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 解决方案 -->
    <section id="solutions" class="solutions">
      <div class="solutions-bg">
        <img src="https://images.unsplash.com/photo-1450101499163-c8848c66ca85?w=1920&q=80" alt="Office" />
        <div class="solutions-overlay"></div>
      </div>
      <div class="section-container">
        <div class="section-header">
          <span class="section-badge light">行业方案</span>
          <h2 class="section-title light">专业解决方案</h2>
          <p class="section-desc light">针对不同政法单位的业务需求，提供定制化解决方案</p>
        </div>

        <div class="solutions-grid">
          <div class="solution-card" v-for="(solution, index) in solutions" :key="index">
            <div class="solution-icon" v-html="solution.icon"></div>
            <h3 class="solution-title">{{ solution.title }}</h3>
            <p class="solution-desc">{{ solution.desc }}</p>
            <ul class="solution-list">
              <li v-for="(item, i) in solution.items" :key="i">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="20 6 9 17 4 12"/>
                </svg>
                {{ item }}
              </li>
            </ul>
          </div>
        </div>
      </div>
    </section>

    <!-- 数据驾驶舱 -->
    <section class="dashboard">
      <div class="section-container">
        <div class="dashboard-grid">
          <div class="dashboard-content">
            <span class="section-badge">智能分析</span>
            <h2 class="dashboard-title">数据驾驶舱</h2>
            <p class="dashboard-desc">
              可视化数据大屏，全方位掌控工作态势。实时监控案件办理进度，自动分析办案效率，为决策提供数据支撑。
            </p>
            <div class="dashboard-features">
              <div class="dashboard-feature">
                <div class="df-icon">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"/>
                    <polyline points="3.27 6.96 12 12.01 20.73 6.96"/>
                    <line x1="12" y1="22.08" x2="12" y2="12"/>
                  </svg>
                </div>
                <div class="df-text">
                  <h4>多维数据统计</h4>
                  <p>多维度数据分析，全景展示工作态势</p>
                </div>
              </div>
              <div class="dashboard-feature">
                <div class="df-icon warning">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/>
                    <line x1="12" y1="9" x2="12" y2="13"/>
                    <line x1="12" y1="17" x2="12.01" y2="17"/>
                  </svg>
                </div>
                <div class="df-text">
                  <h4>风险预警提醒</h4>
                  <p>期限超期预警，提前防范风险</p>
                </div>
              </div>
              <div class="dashboard-feature">
                <div class="df-icon success">
                  <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="22 12 18 12 15 21 9 3 6 12 2 12"/>
                  </svg>
                </div>
                <div class="df-text">
                  <h4>趋势分析预测</h4>
                  <p>智能预测案件走势，辅助决策</p>
                </div>
              </div>
            </div>
          </div>
          <div class="dashboard-visual">
            <div class="dashboard-mockup">
              <div class="mockup-header">
                <div class="mockup-dots">
                  <span></span><span></span><span></span>
                </div>
                <span class="mockup-title">数据驾驶舱 - 试点运行中</span>
              </div>
              <div class="mockup-content">
                <div class="mockup-kpis">
                  <div class="kpi-card primary">
                    <div class="kpi-icon">
                      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                        <polyline points="14 2 14 8 20 8"/>
                      </svg>
                    </div>
                    <div class="kpi-info">
                      <span class="kpi-value">126</span>
                      <span class="kpi-label">试点案件</span>
                    </div>
                    <div class="kpi-trend up">↑ 12%</div>
                  </div>
                  <div class="kpi-card success">
                    <div class="kpi-icon">
                      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
                        <polyline points="22 4 12 14.01 9 11.01"/>
                      </svg>
                    </div>
                    <div class="kpi-info">
                      <span class="kpi-value">89%</span>
                      <span class="kpi-label">办结率</span>
                    </div>
                    <div class="kpi-trend up">↑ 3%</div>
                  </div>
                  <div class="kpi-card warning">
                    <div class="kpi-icon">
                      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <circle cx="12" cy="12" r="10"/>
                        <polyline points="12 6 12 12 16 14"/>
                      </svg>
                    </div>
                    <div class="kpi-info">
                      <span class="kpi-value">5.2天</span>
                      <span class="kpi-label">平均周期</span>
                    </div>
                    <div class="kpi-trend down">↓ 1.2</div>
                  </div>
                </div>
                <div class="mockup-chart">
                  <div class="chart-header">
                    <span class="chart-title">案件趋势（近6月）</span>
                    <div class="chart-legend">
                      <span class="legend-item"><span class="legend-dot primary"></span>受理</span>
                      <span class="legend-item"><span class="legend-dot success"></span>办结</span>
                    </div>
                  </div>
                  <div class="chart-area">
                    <div class="chart-line primary">
                      <svg viewBox="0 0 300 100" preserveAspectRatio="none">
                        <path d="M0,80 Q50,60 75,65 T150,45 T225,30 T300,20" fill="none" stroke="currentColor" stroke-width="2"/>
                      </svg>
                    </div>
                    <div class="chart-line success">
                      <svg viewBox="0 0 300 100" preserveAspectRatio="none">
                        <path d="M0,90 Q50,75 75,78 T150,55 T225,40 T300,25" fill="none" stroke="currentColor" stroke-width="2"/>
                      </svg>
                    </div>
                    <div class="chart-grid">
                      <span>1月</span><span>2月</span><span>3月</span><span>4月</span><span>5月</span><span>6月</span>
                    </div>
                  </div>
                </div>
                <div class="mockup-widgets">
                  <div class="widget-alert">
                    <div class="widget-header">
                      <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
                        <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
                      </svg>
                      <span>预警提醒</span>
                    </div>
                    <div class="widget-content">
                      <div class="alert-row warning">
                        <span class="alert-badge">!</span>
                        <span>3件案件即将超期</span>
                      </div>
                      <div class="alert-row info">
                        <span class="alert-badge info">i</span>
                        <span>本月新增案件12件</span>
                      </div>
                    </div>
                  </div>
                  <div class="widget-status">
                    <div class="widget-header">
                      <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <circle cx="12" cy="12" r="10"/>
                        <path d="M12 16v-4"/>
                        <path d="M12 8h.01"/>
                      </svg>
                      <span>系统状态</span>
                    </div>
                    <div class="widget-content">
                      <div class="status-item">
                        <span class="status-dot online"></span>
                        <span>系统运行正常</span>
                      </div>
                      <div class="status-item">
                        <span class="status-dot online"></span>
                        <span>数据同步正常</span>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 客户案例 -->
    <section id="cases" class="cases">
      <div class="section-container">
        <div class="section-header">
          <span class="section-badge">成功案例</span>
          <h2 class="section-title">合作案例</h2>
          <p class="section-desc">多个政法单位正在开展试点合作，共同推进智慧法治建设</p>
        </div>

        <div class="cases-grid">
          <div class="case-card" v-for="(caseItem, index) in cases" :key="index">
            <div class="case-image">
              <img :src="caseItem.image" :alt="caseItem.title" />
              <div class="case-logo">{{ caseItem.logo }}</div>
            </div>
            <div class="case-content">
              <h4 class="case-title">{{ caseItem.title }}</h4>
              <p class="case-desc">{{ caseItem.desc }}</p>
              <div class="case-stats">
                <div class="case-stat">
                  <span class="stat-num">{{ caseItem.stat1 }}</span>
                  <span class="stat-unit">{{ caseItem.unit1 }}</span>
                </div>
                <div class="case-stat">
                  <span class="stat-num">{{ caseItem.stat2 }}</span>
                  <span class="stat-unit">{{ caseItem.unit2 }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- CTA区域 -->
    <section class="cta-section">
      <div class="cta-bg">
        <img src="https://images.unsplash.com/photo-1521791136064-7986c2920216?w=1920&q=80" alt="Team" />
        <div class="cta-overlay"></div>
      </div>
      <div class="cta-content">
        <h2 class="cta-title">准备好开始了吗？</h2>
        <p class="cta-desc">立即注册，免费体验30天。无需绑定信用卡，随时可取消。</p>
        <div class="cta-actions">
          <router-link to="/register" class="btn btn-white btn-lg">
            立即开始免费试用
          </router-link>
          <a href="#contact" class="btn btn-outline-white btn-lg">
            联系我们
          </a>
        </div>
      </div>
    </section>

    <!-- 联系我们 -->
    <section id="contact" class="contact">
      <div class="section-container">
        <div class="contact-grid">
          <div class="contact-info">
            <h3 class="contact-title">联系我们</h3>
            <p class="contact-desc">如果您有任何问题或建议，欢迎随时联系我们</p>
            <div class="contact-items">
              <div class="contact-item">
                <div class="contact-icon">
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/>
                    <circle cx="12" cy="10" r="3"/>
                  </svg>
                </div>
                <span>北京市丰台区王佐镇魏各庄路27号</span>
              </div>
              <div class="contact-item">
                <div class="contact-icon">
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"/>
                  </svg>
                </div>
                <span>13466256441</span>
                <span>17687117081</span>
              </div>
              <div class="contact-item">
                <div class="contact-icon">
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z"/>
                    <polyline points="22,6 12,13 2,6"/>
                  </svg>
                </div>
                <span>m13466256441@163.com</span>
              </div>
            </div>
            <div class="contact-qr">
              <img src="@/assets/images/qrcode.png" alt="微信公众号" />
              <p>扫码关注微信公众号</p>
            </div>
          </div>
          <div class="contact-form">
            <h4 class="form-title">给我们留言</h4>
            <input type="text" placeholder="您的姓名" class="contact-input" />
            <input type="email" placeholder="您的邮箱" class="contact-input" />
            <textarea placeholder="请输入您的留言..." class="contact-textarea" rows="4"></textarea>
            <button class="btn btn-primary btn-lg">提交留言</button>
          </div>
        </div>
      </div>
    </section>

    <!-- 页脚 -->
    <footer class="footer">
      <div class="footer-container">
        <div class="footer-top">
          <div class="footer-brand">
            <div class="logo-icon">
              <svg width="28" height="28" viewBox="0 0 32 32" fill="none">
                <path d="M16 2L4 8v16l12 6 12-6V8L16 2z" fill="white" fill-opacity="0.9"/>
                <path d="M16 6l-8 4v10l8 4 8-4V10l-8-4z" fill="white" fill-opacity="0.3"/>
                <circle cx="16" cy="16" r="4" fill="white"/>
              </svg>
            </div>
            <span class="logo-text">检管家</span>
          </div>
          <p class="footer-slogan">智慧法治，赋能未来</p>
        </div>

        <div class="footer-links">
          <div class="footer-col">
            <h4>产品</h4>
            <ul>
              <li><a href="#features">功能介绍</a></li>
              <li><a href="#">产品价格</a></li>
              <li><a href="#">更新日志</a></li>
            </ul>
          </div>
          <div class="footer-col">
            <h4>支持</h4>
            <ul>
              <li><a href="#">帮助中心</a></li>
              <li><a href="#">使用文档</a></li>
              <li><a href="#">在线客服</a></li>
            </ul>
          </div>
          <div class="footer-col">
            <h4>公司</h4>
            <ul>
              <li><a href="#">关于我们</a></li>
              <li><a href="#contact">联系我们</a></li>
              <li><a href="#">加入我们</a></li>
            </ul>
          </div>
          <div class="footer-col">
            <h4>法律</h4>
            <ul>
              <li><a href="#">用户协议</a></li>
              <li><a href="#">隐私政策</a></li>
              <li><a href="#">Cookie政策</a></li>
            </ul>
          </div>
        </div>

        <div class="footer-bottom">
          <p>© 2024 检管家 版权所有 | 京ICP备12345678号</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'

const isScrolled = ref(false)
const mobileMenuOpen = ref(false)

const features = [
  {
    title: '案件全流程管理',
    desc: '从案件受理到结案归档，全流程数字化追踪管理',
    image: 'https://images.unsplash.com/photo-1589994965851-a8f479c573a9?w=600&q=80',
    icon: '<svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><polyline points="14 2 14 8 20 8"/></svg>',
    items: ['案件登记与立案', '流程节点跟踪', '文书自动生成', '结案归档管理']
  },
  {
    title: '质量评查系统',
    desc: '智能评查引擎，自动检测案件质量问题',
    image: 'https://images.unsplash.com/photo-1434030216411-0b793f4b4173?w=600&q=80',
    icon: '<svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/></svg>',
    items: ['自动评查打分', '问题智能识别', '评查报告生成', '整改建议推送']
  },
  {
    title: '风险预警中心',
    desc: '多维度风险监测，及时预警防患于未然',
    image: 'https://images.unsplash.com/photo-1551288049-bebda4e38f71?w=600&q=80',
    icon: '<svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/></svg>',
    items: ['期限超期预警', '程序异常监测', '数据异常提醒', '自定义预警规则']
  },
  {
    title: '数据驾驶舱',
    desc: '可视化数据大屏，全方位掌控工作态势',
    image: 'https://images.unsplash.com/photo-1551288049-bebda4e38f71?w=600&q=80',
    icon: '<svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><line x1="18" y1="20" x2="18" y2="10"/><line x1="12" y1="20" x2="12" y2="4"/><line x1="6" y1="20" x2="6" y2="14"/></svg>',
    items: ['多维数据统计', '趋势分析预测', '对比排名展示', '自定义报表导出']
  },
  {
    title: '智能辅助办案',
    desc: 'AI赋能办案，提升工作效率与准确性',
    image: 'https://images.unsplash.com/photo-1485827404703-89b55fcc595e?w=600&q=80',
    icon: '<svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>',
    items: ['证据链分析', '类案智能推送', '法条推荐匹配', '文书智能纠错']
  },
  {
    title: '协同工作平台',
    desc: '跨部门信息互通，实现协同联动执法',
    image: 'https://images.unsplash.com/photo-1553877522-43269d4ea984?w=600&q=80',
    icon: '<svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>',
    items: ['跨部门消息互通', '案件协查联动', '数据共享交换', '协同监督追踪']
  }
]

const solutions = [
  {
    title: '检察院解决方案',
    desc: '专为检察机关设计的案件管理方案，覆盖审查逮捕、审查起诉等全业务流程',
    icon: '<svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/></svg>',
    items: ['案件智能分流', '流程规范管理', '文书自动生成', '数据统计分析']
  },
  {
    title: '法院解决方案',
    desc: '面向人民法院的审判管理平台，实现案件全生命周期跟踪',
    icon: '<svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M3 21h18"/><path d="M5 21V7l8-4v18"/><path d="M19 21V11l-6-4"/><path d="M9 9v.01"/><path d="M9 12v.01"/><path d="M9 15v.01"/><path d="M9 18v.01"/></svg>',
    items: ['立案登记管理', '排期开庭提醒', '文书智能校对', '审判流程监控']
  },
  {
    title: '公安局解决方案',
    desc: '适配公安机关办案流程，助力规范执法、提质增效',
    icon: '<svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><path d="M12 16v-4"/><path d="M12 8h.01"/></svg>',
    items: ['案件快速录入', '证据链管理', '时限智能提醒', '协查请求互通']
  },
  {
    title: '司法局解决方案',
    desc: '为司法行政机关提供人民调解、社区矫正等业务支撑',
    icon: '<svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>',
    items: ['调解案件管理', '社区矫正跟踪', '法律援助服务', '法治宣传统计']
  }
]

const cases = [
  {
    logo: '试点',
    title: '北京市某区基层检察院',
    desc: '开展案件全流程数字化管理试点，提升办案规范化水平',
    stat1: '500',
    unit1: '案件试点',
    stat2: '30',
    unit2: '天部署',
    image: 'https://images.unsplash.com/photo-1589829545856-d10d557cf95f?w=600&q=80'
  },
  {
    logo: '合作',
    title: '某市司法局',
    desc: '共建社区矫正管理平台，实现矫正对象精细化管理',
    stat1: '1,200',
    unit1: '矫正对象',
    stat2: '24',
    unit2: '小时监控',
    image: 'https://images.unsplash.com/photo-1450101499163-c8848c66ca85?w=600&q=80'
  },
  {
    logo: '共建',
    title: '某区人民法院',
    desc: '打造审判辅助系统，提高审判质量和效率',
    stat1: '800',
    unit1: '案件测试',
    stat2: '45%',
    unit2: '效率提升',
    image: 'https://images.unsplash.com/photo-1505664194779-8beaceb93744?w=600&q=80'
  }
]

const handleScroll = () => {
  isScrolled.value = window.scrollY > 50
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll)
  document.body.style.overflow = 'auto'
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style lang="scss" scoped>
// ==================== 变量 ====================
$primary: #1e40af;
$primary-light: #2563eb;
$accent: #06b6d4;
$text-primary: #1e293b;
$text-secondary: #64748b;
$text-muted: #94a3b8;
$bg-gray: #f8fafc;
$bg-dark: #0f172a;

$font-family: "Source Han Sans SC", "PingFang SC", "Microsoft YaHei", sans-serif;
$spacing-lg: 24px;
$spacing-xl: 32px;
$spacing-2xl: 48px;
$spacing-3xl: 64px;

$radius-lg: 12px;
$radius-xl: 16px;
$radius-2xl: 24px;

$shadow-lg: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -4px rgba(0, 0, 0, 0.1);
$shadow-xl: 0 25px 50px -12px rgba(0, 0, 0, 0.15);

// ==================== 全局样式 ====================
.landing-page {
  font-family: $font-family;
  color: $text-primary;
  background: #fff;
}

// ==================== 导航栏 ====================
.navbar {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  transition: all 0.3s ease;

  &.scrolled {
    background: rgba(255, 255, 255, 0.95);
    backdrop-filter: blur(10px);
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);

    .logo-text,
    .nav-link {
      color: $text-primary;
    }
  }
}

.navbar-container {
  max-width: 1280px;
  margin: 0 auto;
  padding: 16px 24px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.navbar-brand {
  display: flex;
  align-items: center;
  gap: 12px;

  .logo-icon {
    width: 40px;
    height: 40px;
    background: $primary;
    border-radius: 10px;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .logo-text {
    font-size: 20px;
    font-weight: 700;
    color: #fff;
    letter-spacing: 1px;

    .navbar.scrolled & {
      color: $primary;
    }
  }
}

.navbar-nav {
  display: flex;
  gap: 32px;

  @media (max-width: 1024px) {
    display: none;
  }

  .nav-link {
    font-size: 15px;
    color: rgba(255, 255, 255, 0.9);
    text-decoration: none;
    transition: color 0.2s;

    &:hover,
    &.active {
      color: $accent;
    }
  }
}

.navbar-actions {
  display: flex;
  gap: 12px;

  @media (max-width: 768px) {
    display: none;
  }
}

.mobile-menu-btn {
  display: none;
  background: none;
  border: none;
  color: #fff;
  cursor: pointer;
  padding: 8px;

  .navbar.scrolled & {
    color: $text-primary;
  }

  @media (max-width: 768px) {
    display: block;
  }
}

.mobile-menu {
  display: none;
  flex-direction: column;
  padding: 16px 24px;
  background: #fff;
  border-top: 1px solid #e2e8f0;

  @media (max-width: 768px) {
    &.open {
      display: flex;
    }
  }

  .mobile-nav-link {
    padding: 12px 0;
    color: $text-primary;
    text-decoration: none;
    border-bottom: 1px solid #f1f5f9;
  }

  .mobile-nav-actions {
    display: flex;
    gap: 12px;
    margin-top: 16px;
  }
}

// ==================== 按钮 ====================
.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 10px 20px;
  font-size: 14px;
  font-weight: 500;
  border-radius: $radius-lg;
  text-decoration: none;
  transition: all 0.2s;
  cursor: pointer;
  border: none;

  &.btn-primary {
    background: $primary;
    color: #fff;
    box-shadow: 0 4px 14px 0 rgba($primary, 0.35);

    &:hover {
      background: $primary-light;
      transform: translateY(-1px);
    }
  }

  &.btn-outline {
    background: transparent;
    color: #fff;
    border: 1px solid rgba(255, 255, 255, 0.3);

    &:hover {
      background: rgba(255, 255, 255, 0.1);
    }
  }

  &.btn-white {
    background: #fff;
    color: $primary;

    &:hover {
      background: #f8fafc;
    }
  }

  &.btn-outline-white {
    background: transparent;
    color: #fff;
    border: 2px solid #fff;

    &:hover {
      background: rgba(255, 255, 255, 0.1);
    }
  }

  &.btn-lg {
    padding: 14px 28px;
    font-size: 16px;
  }
}

// ==================== Hero区域 ====================
.hero {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  padding: 120px 24px 80px;
  overflow: hidden;
}

.hero-bg {
  position: absolute;
  inset: 0;
  z-index: 0;

  .hero-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .hero-overlay {
    position: absolute;
    inset: 0;
    background: linear-gradient(
      135deg,
      rgba(15, 23, 42, 0.85) 0%,
      rgba(30, 64, 175, 0.75) 50%,
      rgba(6, 182, 212, 0.6) 100%
    );
  }
}

.hero-content {
  position: relative;
  z-index: 1;
  max-width: 640px;
  margin-left: 10%;

  .hero-badge {
    display: inline-flex;
    align-items: center;
    gap: 8px;
    padding: 8px 16px;
    background: rgba(255, 255, 255, 0.1);
    backdrop-filter: blur(10px);
    border-radius: 50px;
    color: #fff;
    font-size: 14px;
    margin-bottom: 24px;

    .badge-dot {
      width: 8px;
      height: 8px;
      background: $accent;
      border-radius: 50%;
      animation: pulse 2s infinite;
    }
  }

  @keyframes pulse {
    0%, 100% { opacity: 1; transform: scale(1); }
    50% { opacity: 0.5; transform: scale(1.2); }
  }
}

.hero-title {
  font-size: 56px;
  font-weight: 800;
  color: #fff;
  line-height: 1.2;
  margin-bottom: 24px;

  @media (max-width: 768px) {
    font-size: 40px;
  }

  .highlight {
    background: linear-gradient(135deg, #60a5fa, #22d3ee);
    -webkit-background-clip: text;
    -webkit-text-fill-color: transparent;
    background-clip: text;
  }
}

.hero-subtitle {
  font-size: 20px;
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.8;
  margin-bottom: 32px;
}

.hero-features {
  display: flex;
  gap: 24px;
  margin-bottom: 40px;
  flex-wrap: wrap;
}

.hero-feature {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 15px;

  svg {
    color: $accent;
  }
}

.hero-actions {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

// 右侧统计卡片
.hero-stats {
  position: absolute;
  right: 10%;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  flex-direction: column;
  gap: 16px;
  z-index: 1;

  @media (max-width: 1024px) {
    display: none;
  }

  .stats-card {
    display: flex;
    align-items: center;
    gap: 16px;
    background: rgba(255, 255, 255, 0.95);
    backdrop-filter: blur(10px);
    padding: 20px 24px;
    border-radius: $radius-xl;
    box-shadow: $shadow-xl;
    min-width: 200px;
    animation: slideIn 0.6s ease forwards;
    opacity: 0;

    &:nth-child(1) { animation-delay: 0.2s; }
    &:nth-child(2) { animation-delay: 0.4s; }
    &:nth-child(3) { animation-delay: 0.6s; }
  }

  .stats-icon {
    width: 48px;
    height: 48px;
    background: linear-gradient(135deg, rgba($primary, 0.1), rgba($primary, 0.2));
    border-radius: $radius-lg;
    display: flex;
    align-items: center;
    justify-content: center;
    color: $primary;

    &.blue {
      background: linear-gradient(135deg, rgba(59, 130, 246, 0.1), rgba(59, 130, 246, 0.2));
      color: #3b82f6;
    }

    &.green {
      background: linear-gradient(135deg, rgba(16, 185, 129, 0.1), rgba(16, 185, 129, 0.2));
      color: #10b981;
    }
  }

  .stats-value {
    font-size: 28px;
    font-weight: 700;
    color: $text-primary;

    .stats-unit {
      font-size: 18px;
      color: $primary;
    }
  }

  .stats-label {
    font-size: 13px;
    color: $text-secondary;
  }
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateX(30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

// ==================== 功能模块 ====================
.features {
  padding: 100px 24px;
  background: $bg-gray;
}

.section-container {
  max-width: 1280px;
  margin: 0 auto;
}

.section-header {
  text-align: center;
  margin-bottom: 64px;
}

.section-badge {
  display: inline-block;
  padding: 6px 16px;
  background: linear-gradient(135deg, rgba($primary, 0.1), rgba($primary, 0.2));
  color: $primary;
  font-size: 14px;
  font-weight: 500;
  border-radius: 50px;
  margin-bottom: 16px;

  &.light {
    background: rgba(255, 255, 255, 0.2);
    color: #fff;
  }
}

.section-title {
  font-size: 40px;
  font-weight: 700;
  color: $text-primary;
  margin-bottom: 16px;

  @media (max-width: 768px) {
    font-size: 32px;
  }

  &.light {
    color: #fff;
  }
}

.section-desc {
  font-size: 18px;
  color: $text-secondary;
  max-width: 600px;
  margin: 0 auto;

  &.light {
    color: rgba(255, 255, 255, 0.8);
  }
}

.features-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 32px;

  @media (max-width: 1024px) {
    grid-template-columns: repeat(2, 1fr);
  }

  @media (max-width: 640px) {
    grid-template-columns: 1fr;
  }
}

.feature-card {
  background: #fff;
  border-radius: $radius-xl;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;

  &:hover {
    transform: translateY(-8px);
    box-shadow: $shadow-xl;

    .feature-image img {
      transform: scale(1.1);
    }
  }

  .feature-image {
    position: relative;
    height: 180px;
    overflow: hidden;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
      transition: transform 0.5s;
    }

    .feature-overlay {
      position: absolute;
      inset: 0;
      background: linear-gradient(to top, rgba($primary, 0.9) 0%, transparent 100%);
      display: flex;
      align-items: flex-end;
      padding: 16px;

      .overlay-icon {
        color: #fff;
      }
    }
  }

  .feature-content {
    padding: 24px;
  }

  .feature-title {
    font-size: 20px;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 8px;
  }

  .feature-desc {
    font-size: 14px;
    color: $text-secondary;
    line-height: 1.6;
    margin-bottom: 16px;
  }

  .feature-list {
    list-style: none;
    padding: 0;
    margin: 0;
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 8px;

    li {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 13px;
      color: $text-secondary;

      svg {
        color: $accent;
        flex-shrink: 0;
      }
    }
  }
}

// ==================== 解决方案 ====================
.solutions {
  position: relative;
  padding: 100px 24px;
  color: #fff;
}

.solutions-bg {
  position: absolute;
  inset: 0;
  z-index: 0;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .solutions-overlay {
    position: absolute;
    inset: 0;
    background: linear-gradient(135deg, rgba($primary, 0.95) 0%, rgba($bg-dark, 0.95) 100%);
  }
}

.solutions .section-container {
  position: relative;
  z-index: 1;
}

.solutions-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;

  @media (max-width: 1024px) {
    grid-template-columns: repeat(2, 1fr);
  }

  @media (max-width: 640px) {
    grid-template-columns: 1fr;
  }
}

.solution-card {
  background: rgba(255, 255, 255, 0.1);
  backdrop-filter: blur(10px);
  border-radius: $radius-xl;
  padding: 32px;
  border: 1px solid rgba(255, 255, 255, 0.1);
  transition: all 0.3s;

  &:hover {
    background: rgba(255, 255, 255, 0.15);
    transform: translateY(-5px);
  }

  .solution-icon {
    width: 56px;
    height: 56px;
    background: rgba(255, 255, 255, 0.1);
    border-radius: $radius-lg;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 20px;
    color: $accent;
  }

  .solution-title {
    font-size: 18px;
    font-weight: 600;
    margin-bottom: 12px;
  }

  .solution-desc {
    font-size: 14px;
    color: rgba(255, 255, 255, 0.7);
    line-height: 1.6;
    margin-bottom: 16px;
  }

  .solution-list {
    list-style: none;
    padding: 0;
    margin: 0;

    li {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 13px;
      color: rgba(255, 255, 255, 0.8);
      padding: 6px 0;

      svg {
        color: $accent;
        flex-shrink: 0;
      }
    }
  }
}

// ==================== 数据驾驶舱 ====================
.dashboard {
  padding: 100px 24px;
  background: #fff;
}

.dashboard-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 64px;
  align-items: center;

  @media (max-width: 1024px) {
    grid-template-columns: 1fr;
  }
}

.dashboard-content {
  .dashboard-title {
    font-size: 40px;
    font-weight: 700;
    color: $text-primary;
    margin-bottom: 20px;
  }

  .dashboard-desc {
    font-size: 16px;
    color: $text-secondary;
    line-height: 1.8;
    margin-bottom: 32px;
  }
}

.dashboard-features {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.dashboard-feature {
  display: flex;
  gap: 16px;

  .df-icon {
    width: 48px;
    height: 48px;
    background: linear-gradient(135deg, rgba($primary, 0.1), rgba($primary, 0.2));
    border-radius: $radius-lg;
    display: flex;
    align-items: center;
    justify-content: center;
    color: $primary;
    flex-shrink: 0;
  }

  .df-text {
    h4 {
      font-size: 16px;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 4px;
    }

    p {
      font-size: 14px;
      color: $text-secondary;
    }
  }
}

.dashboard-visual {
  @media (max-width: 1024px) {
    order: -1;
  }
}

.dashboard-mockup {
  background: #fff;
  border-radius: $radius-2xl;
  box-shadow: $shadow-xl;
  overflow: hidden;
  border: 1px solid #e2e8f0;

  .mockup-header {
    background: linear-gradient(135deg, $primary, $primary-light);
    padding: 12px 16px;
    display: flex;
    align-items: center;
    gap: 12px;

    .mockup-dots {
      display: flex;
      gap: 6px;

      span {
        width: 10px;
        height: 10px;
        border-radius: 50%;
        background: rgba(255, 255, 255, 0.3);

        &:nth-child(1) { background: #ef4444; }
        &:nth-child(2) { background: #fbbf24; }
        &:nth-child(3) { background: #22c55e; }
      }
    }

    .mockup-title {
      color: #fff;
      font-size: 13px;
    }
  }

  .mockup-content {
    padding: 24px;
  }

  .mockup-kpis {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 12px;
    margin-bottom: 16px;
  }

  .kpi-card {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 12px;
    border-radius: $radius-lg;
    background: linear-gradient(135deg, rgba($primary, 0.08), rgba($primary, 0.02));
    border: 1px solid rgba($primary, 0.1);
    
    &.success {
      background: linear-gradient(135deg, rgba(#10b981, 0.08), rgba(#10b981, 0.02));
      border-color: rgba(#10b981, 0.1);
      
      .kpi-icon { color: #10b981; }
      .kpi-value { color: #10b981; }
      .kpi-trend { background: rgba(#10b981, 0.1); color: #10b981; }
    }
    
    &.warning {
      background: linear-gradient(135deg, rgba(#f59e0b, 0.08), rgba(#f59e0b, 0.02));
      border-color: rgba(#f59e0b, 0.1);
      
      .kpi-icon { color: #f59e0b; }
      .kpi-value { color: #f59e0b; }
      .kpi-trend { background: rgba(#f59e0b, 0.1); color: #f59e0b; }
    }

    .kpi-icon {
      color: $primary;
      flex-shrink: 0;
    }

    .kpi-info {
      flex: 1;
      min-width: 0;
      
      .kpi-value {
        display: block;
        font-size: 18px;
        font-weight: 700;
        color: $primary;
        line-height: 1.2;
      }
      
      .kpi-label {
        display: block;
        font-size: 11px;
        color: $text-muted;
      }
    }

    .kpi-trend {
      font-size: 11px;
      font-weight: 600;
      padding: 2px 6px;
      border-radius: 4px;
      background: rgba($primary, 0.1);
      color: $primary;
      
      &.up { background: rgba(#10b981, 0.1); color: #10b981; }
      &.down { background: rgba(#ef4444, 0.1); color: #ef4444; }
    }
  }

  .mockup-chart {
    margin-bottom: 16px;
    background: #fff;
    border-radius: $radius-lg;
    padding: 14px;
    border: 1px solid #e2e8f0;

    .chart-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 12px;
      
      .chart-title {
        font-size: 13px;
        font-weight: 600;
        color: $text-primary;
      }
      
      .chart-legend {
        display: flex;
        gap: 12px;
        
        .legend-item {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 11px;
          color: $text-secondary;
          
          .legend-dot {
            width: 8px;
            height: 8px;
            border-radius: 2px;
            
            &.primary { background: $primary; }
            &.success { background: #10b981; }
          }
        }
      }
    }

    .chart-area {
      position: relative;
      height: 100px;
      
      .chart-line {
        position: absolute;
        width: 100%;
        height: 100%;
        
        &.primary svg {
          color: $primary;
        }
        
        &.success svg {
          color: #10b981;
        }
        
        svg {
          width: 100%;
          height: 100%;
        }
      }
      
      .chart-grid {
        position: absolute;
        bottom: 0;
        left: 0;
        right: 0;
        display: flex;
        justify-content: space-between;
        padding-top: 20px;
        
        span {
          font-size: 10px;
          color: $text-muted;
        }
      }
    }
  }

  .mockup-widgets {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 12px;
  }

  .widget-alert, .widget-status {
    background: #fff;
    border-radius: $radius-lg;
    padding: 12px;
    border: 1px solid #e2e8f0;

    .widget-header {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 12px;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 10px;
      
      svg {
        color: $text-muted;
      }
    }

    .widget-content {
      .alert-row {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 6px 8px;
        border-radius: 6px;
        font-size: 11px;
        margin-bottom: 4px;
        
        &.warning {
          background: #fef3c7;
          color: #92400e;
          
          .alert-badge {
            background: #f59e0b;
            color: #fff;
          }
        }
        
        &.info {
          background: #dbeafe;
          color: #1e40af;
          
          .alert-badge {
            background: #3b82f6;
            color: #fff;
          }
        }
        
        .alert-badge {
          width: 16px;
          height: 16px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 10px;
          font-weight: 700;
        }
      }

      .status-item {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 4px 0;
        font-size: 11px;
        color: $text-secondary;
        
        .status-dot {
          width: 6px;
          height: 6px;
          border-radius: 50%;
          
          &.online { background: #10b981; }
          &.offline { background: #ef4444; }
        }
      }
    }
  }

  .mockup-alerts {
    background: #fffbeb;
    border-radius: 8px;
    padding: 12px;
    
    .alert-title {
      display: flex;
      align-items: center;
      gap: 6px;
      font-size: 12px;
      font-weight: 600;
      color: #92400e;
      margin-bottom: 8px;
      
      svg {
        color: #f59e0b;
      }
    }
    
    .alert-item {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 12px;
      color: #78350f;
      padding: 4px 0;
      
      .alert-dot {
        width: 6px;
        height: 6px;
        border-radius: 50%;
        
        &.warning {
          background: #f59e0b;
        }
        
        &.info {
          background: #3b82f6;
        }
      }
    }
  }
}

@keyframes growUp {
  from { height: 0; }
}

// ==================== 客户案例 ====================
.cases {
  padding: 100px 24px;
  background: $bg-gray;
}

.cases-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 32px;

  @media (max-width: 1024px) {
    grid-template-columns: 1fr;
  }
}

.case-card {
  background: #fff;
  border-radius: $radius-xl;
  overflow: hidden;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  transition: all 0.3s;

  &:hover {
    transform: translateY(-5px);
    box-shadow: $shadow-xl;
  }

  .case-image {
    position: relative;
    height: 200px;
    overflow: hidden;

    img {
      width: 100%;
      height: 100%;
      object-fit: cover;
    }

    .case-logo {
      position: absolute;
      bottom: 16px;
      left: 16px;
      background: $primary;
      color: #fff;
      padding: 8px 16px;
      border-radius: $radius-lg;
      font-size: 16px;
      font-weight: 600;
    }
  }

  .case-content {
    padding: 24px;
  }

  .case-title {
    font-size: 18px;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 8px;
  }

  .case-desc {
    font-size: 14px;
    color: $text-secondary;
    line-height: 1.6;
    margin-bottom: 20px;
  }

  .case-stats {
    display: flex;
    gap: 32px;

    .case-stat {
      .stat-num {
        font-size: 24px;
        font-weight: 700;
        color: $primary;
      }

      .stat-unit {
        font-size: 12px;
        color: $text-muted;
        display: block;
        margin-top: 2px;
      }
    }
  }
}

// ==================== CTA区域 ====================
.cta-section {
  position: relative;
  padding: 120px 24px;
  overflow: hidden;
}

.cta-bg {
  position: absolute;
  inset: 0;
  z-index: 0;

  img {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .cta-overlay {
    position: absolute;
    inset: 0;
    background: linear-gradient(135deg, rgba($primary, 0.9) 0%, rgba($bg-dark, 0.9) 100%);
  }
}

.cta-content {
  position: relative;
  z-index: 1;
  text-align: center;
  max-width: 600px;
  margin: 0 auto;
}

.cta-title {
  font-size: 42px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 16px;

  @media (max-width: 768px) {
    font-size: 32px;
  }
}

.cta-desc {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 40px;
}

.cta-actions {
  display: flex;
  gap: 16px;
  justify-content: center;
  flex-wrap: wrap;
}

// ==================== 联系区域 ====================
.contact {
  padding: 100px 24px;
  background: #fff;
}

.contact-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 64px;
  align-items: start;

  @media (max-width: 1024px) {
    grid-template-columns: 1fr;
  }
}

.contact-info {
  .contact-title {
    font-size: 32px;
    font-weight: 700;
    color: $text-primary;
    margin-bottom: 16px;
  }

  .contact-desc {
    font-size: 16px;
    color: $text-secondary;
    margin-bottom: 32px;
  }

  .contact-items {
    display: flex;
    flex-direction: column;
    gap: 20px;
    margin-bottom: 32px;
  }

  .contact-item {
    display: flex;
    align-items: center;
    gap: 16px;
    font-size: 15px;
    color: $text-primary;

    .contact-icon {
      width: 44px;
      height: 44px;
      background: linear-gradient(135deg, rgba($primary, 0.1), rgba($primary, 0.2));
      border-radius: $radius-lg;
      display: flex;
      align-items: center;
      justify-content: center;
      color: $primary;
    }
  }

  .contact-qr {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 16px;
    background: $bg-gray;
    border-radius: $radius-lg;
    max-width: 200px;

    img {
      width: 80px;
      height: 80px;
    }

    p {
      font-size: 13px;
      color: $text-secondary;
    }
  }
}

.contact-form {
  background: $bg-gray;
  border-radius: $radius-xl;
  padding: 40px;

  .form-title {
    font-size: 20px;
    font-weight: 600;
    color: $text-primary;
    margin-bottom: 24px;
  }

  .contact-input,
  .contact-textarea {
    width: 100%;
    padding: 14px 16px;
    border: 1px solid #e2e8f0;
    border-radius: $radius-lg;
    font-size: 15px;
    margin-bottom: 16px;
    transition: all 0.2s;
    font-family: inherit;
    background: #fff;

    &:focus {
      outline: none;
      border-color: $primary;
      box-shadow: 0 0 0 3px rgba($primary, 0.1);
    }

    &::placeholder {
      color: $text-muted;
    }
  }

  .contact-textarea {
    resize: vertical;
    min-height: 120px;
  }
}

// ==================== 页脚 ====================
.footer {
  background: $bg-dark;
  padding: 64px 24px 32px;
}

.footer-container {
  max-width: 1200px;
  margin: 0 auto;
}

.footer-top {
  text-align: center;
  margin-bottom: 48px;

  .footer-brand {
    display: inline-flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 16px;

    .logo-icon {
      width: 40px;
      height: 40px;
      background: $primary;
      border-radius: 10px;
      display: flex;
      align-items: center;
      justify-content: center;
    }

    .logo-text {
      font-size: 20px;
      font-weight: 700;
      color: #fff;
    }
  }

  .footer-slogan {
    font-size: 16px;
    color: rgba(255, 255, 255, 0.6);
  }
}

.footer-links {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 48px;
  margin-bottom: 48px;

  @media (max-width: 768px) {
    grid-template-columns: repeat(2, 1fr);
  }

  .footer-col {
    h4 {
      font-size: 16px;
      font-weight: 600;
      color: #fff;
      margin-bottom: 20px;
    }

    ul {
      list-style: none;
      padding: 0;
      margin: 0;

      li {
        margin-bottom: 12px;

        a {
          font-size: 14px;
          color: rgba(255, 255, 255, 0.6);
          text-decoration: none;
          transition: color 0.2s;

          &:hover {
            color: #fff;
          }
        }
      }
    }
  }
}

.footer-bottom {
  text-align: center;
  padding-top: 32px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);

  p {
    font-size: 14px;
    color: rgba(255, 255, 255, 0.5);
  }
}
</style>
