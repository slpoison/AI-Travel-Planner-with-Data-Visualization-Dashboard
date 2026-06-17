<template>
  <div class="home-page">
    <!-- 顶部导航 -->
    <header class="home-header">
      <div class="header-content">
        <div class="logo">
          <div class="logo-icon">
            <i class="el-icon-location-information"></i>
          </div>
          <div class="logo-text">
            <h1>AI旅游规划</h1>
            <p>智能规划，随心出行</p>
          </div>
        </div>
        <nav class="nav-links">
          <router-link to="/" class="nav-item active">
            <i class="el-icon-home"></i> 首页
          </router-link>
          <router-link to="/news/1" class="nav-item">
            <i class="el-icon-news"></i> 旅游资讯
          </router-link>
          <router-link to="/checklist" class="nav-item">
            <i class="el-icon-document-checked"></i> 出行清单
          </router-link>
          <router-link to="/ai-assistant" class="nav-item">
            <i class="el-icon-chat"></i> AI助手
          </router-link>
          
          <!-- 已登录状态 -->
          <template v-if="isLoggedIn">
            <router-link to="/app/dashboard" class="nav-btn">
              <el-button type="success" plain icon="el-icon-user">用户后台</el-button>
            </router-link>
            <router-link v-if="isAdmin" to="/admin/dashboard" class="nav-btn">
              <el-button type="warning" plain icon="el-icon-s-tools">管理后台</el-button>
            </router-link>
            <button class="nav-btn" @click="handleLogout">
              <el-button type="danger" plain icon="el-icon-log-out">退出登录</el-button>
            </button>
          </template>
          
          <!-- 未登录状态 -->
          <template v-else>
            <router-link to="/login" class="nav-btn">
              <el-button type="primary" plain>登录</el-button>
            </router-link>
            <router-link to="/register" class="nav-btn">
              <el-button type="primary">注册</el-button>
            </router-link>
          </template>
        </nav>
      </div>
    </header>

    <!-- 主要内容区 -->
    <main class="home-main">
      <div class="content-wrapper">
        <!-- Hero区域 -->
        <section class="hero-section">
          <div class="hero-content">
            <div class="hero-text">
              <h2>让AI帮你规划完美旅程</h2>
              <p>智能推荐、实时天气、热门景点，一站式旅行服务平台</p>
              <div class="hero-stats">
                <div class="stat-item">
                  <span class="stat-number">50+</span>
                  <span class="stat-label">热门城市</span>
                </div>
                <div class="stat-item">
                  <span class="stat-number">1000+</span>
                  <span class="stat-label">精选景点</span>
                </div>
                <div class="stat-item">
                  <span class="stat-number">10万+</span>
                  <span class="stat-label">用户信赖</span>
                </div>
              </div>
              <div class="hero-actions">
                <router-link to="/ai-assistant">
                  <el-button type="primary" size="large" icon="el-icon-chat">AI旅游助手</el-button>
                </router-link>
                <router-link to="/app/dashboard" v-if="isLoggedIn">
                  <el-button size="large" icon="el-icon-user">进入用户后台</el-button>
                </router-link>
                <router-link to="/news/1" v-else>
                  <el-button size="large">了解更多</el-button>
                </router-link>
              </div>
            </div>
            <div class="hero-visual">
              <div class="floating-card ai-card" @click="$router.push('/ai-assistant')">
                <i class="el-icon-chat-dot-round"></i>
                <span>AI旅游规划</span>
              </div>
              <div class="floating-card card-1">
                <i class="el-icon-location"></i>
                <span>智能推荐</span>
              </div>
              <div class="floating-card card-2">
                <i class="el-icon-cloud"></i>
                <span>实时天气</span>
              </div>
              <div class="floating-card card-3">
                <i class="el-icon-map-location"></i>
                <span>热门景点</span>
              </div>
            </div>
          </div>
        </section>

        <!-- 旅游资讯轮播区 -->
        <section class="news-section">
          <div class="section-header">
            <h3><i class="el-icon-news"></i> 旅游资讯</h3>
            <router-link to="/news/1" class="view-more">查看更多 <i class="el-icon-arrow-right"></i></router-link>
          </div>
          <news-carousel></news-carousel>
        </section>

        <!-- 核心功能区 -->
        <section class="core-section">
          <div class="section-header">
            <h3><i class="el-icon-apps"></i> 核心功能</h3>
          </div>
          <div class="core-grid">
            <div class="core-card" @click="$router.push('/app/chat')">
              <div class="core-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
                <i class="el-icon-chat-dot-round"></i>
              </div>
              <h4>AI智能规划</h4>
              <p>对话式AI帮您生成个性化旅行方案</p>
              <div class="core-arrow"><i class="el-icon-arrow-right"></i></div>
            </div>
            <div class="core-card" @click="$router.push('/checklist')">
              <div class="core-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
                <i class="el-icon-document-checked"></i>
              </div>
              <h4>出行清单</h4>
              <p>智能整理出行必备物品清单</p>
              <div class="core-arrow"><i class="el-icon-arrow-right"></i></div>
            </div>
            <div class="core-card" @click="scrollToHeatmap">
              <div class="core-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
                <i class="el-icon-map-location"></i>
              </div>
              <h4>热门景点</h4>
              <p>全国热门景点热力分布一览</p>
              <div class="core-arrow"><i class="el-icon-arrow-right"></i></div>
            </div>
            <div class="core-card" @click="$router.push('/app/itineraries')">
              <div class="core-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);">
                <i class="el-icon-s-order"></i>
              </div>
              <h4>行程管理</h4>
              <p>轻松管理您的所有旅行计划</p>
              <div class="core-arrow"><i class="el-icon-arrow-right"></i></div>
            </div>
          </div>
        </section>

        <!-- 地图和天气区域 -->
        <section class="map-weather-section">
          <div class="section-header">
            <h3><i class="el-icon-globe"></i> 实时资讯</h3>
          </div>
          <div class="map-weather-grid">
            <div class="map-container">
              <map-view></map-view>
            </div>
            <div class="weather-container">
              <weather-widget></weather-widget>
              <checklist-widget></checklist-widget>
              <div class="ai-demo-placeholder" @click="$router.push('/ai-assistant')">
                <div class="placeholder-content">
                  <i class="el-icon-chat-dot-round"></i>
                  <h4>AI旅游规划助手</h4>
                  <p>点击进入完整AI助手</p>
                  <el-button type="primary" size="small">立即体验</el-button>
                </div>
              </div>
            </div>
          </div>
        </section>

        <!-- 热力图区域 -->
        <section class="heatmap-section" ref="heatmapSection">
          <div class="section-header">
            <h3><i class="el-icon-fire"></i> 热门景点分布</h3>
            <p class="section-subtitle">点击查看景点详情</p>
          </div>
          <heat-map></heat-map>
        </section>

        <!-- 智能行程推荐 -->
        <section class="trips-section">
          <div class="section-header">
            <h3><i class="el-icon-compass"></i> 智能行程推荐</h3>
            <router-link to="/trip-preview/1" class="view-more">查看更多 <i class="el-icon-arrow-right"></i></router-link>
          </div>
          <recommended-trips></recommended-trips>
        </section>

        <!-- 旅行问答社区 -->
        <section class="faq-section">
          <div class="section-header">
            <h3><i class="el-icon-help"></i> 旅行问答</h3>
            <router-link to="/qa/1" class="view-more">查看更多 <i class="el-icon-arrow-right"></i></router-link>
          </div>
          <faq-community></faq-community>
        </section>

        <!-- CTA区域 -->
        <section class="cta-section">
          <div class="cta-content">
            <h3>开启您的智能旅行之旅</h3>
            <p>注册即可享受更多专属功能和个性化服务</p>
            <div class="cta-actions">
              <router-link to="/register">
                <el-button type="primary" size="large">免费注册</el-button>
              </router-link>
              <router-link to="/login">
                <el-button size="large">登录账号</el-button>
              </router-link>
            </div>
          </div>
        </section>
      </div>
    </main>

    <!-- 底部 -->
    <footer class="home-footer">
      <div class="footer-content">
        <div class="footer-section">
          <h4>关于我们</h4>
          <ul>
            <li><a href="#">公司介绍</a></li>
            <li><a href="#">团队成员</a></li>
            <li><a href="#">联系我们</a></li>
          </ul>
        </div>
        <div class="footer-section">
          <h4>帮助支持</h4>
          <ul>
            <li><a href="#">使用指南</a></li>
            <li><a href="#">常见问题</a></li>
            <li><a href="#">意见反馈</a></li>
          </ul>
        </div>
        <div class="footer-section">
          <h4>法律条款</h4>
          <ul>
            <li><a href="#">隐私政策</a></li>
            <li><a href="#">服务条款</a></li>
            <li><a href="#">版权声明</a></li>
          </ul>
        </div>
        <div class="footer-section">
          <h4>关注我们</h4>
          <div class="social-links">
            <a href="#"><i class="el-icon-share-alt"></i></a>
            <a href="#"><i class="el-icon-user"></i></a>
            <a href="#"><i class="el-icon-s-mail"></i></a>
          </div>
        </div>
      </div>
      <div class="footer-bottom">
        <p>© 2024 AI旅游规划系统 - 让旅行更简单</p>
      </div>
    </footer>
  </div>
</template>

<script>
import ChecklistWidget from '@/components/ChecklistWidget.vue'
import FAQCommunity from '@/components/FAQCommunity.vue'
import HeatMap from '@/components/HeatMap.vue'
import MapView from '@/components/MapView.vue'
import NewsCarousel from '@/components/NewsCarousel.vue'
import RecommendedTrips from '@/components/RecommendedTrips.vue'
import WeatherWidget from '@/components/WeatherWidget.vue'

export default {
  name: 'HomePage',
  components: {
    MapView,
    WeatherWidget,
    NewsCarousel,
    HeatMap,
    RecommendedTrips,
    FAQCommunity,
    ChecklistWidget
  },
  computed: {
    isLoggedIn() {
      const token = localStorage.getItem('token')
      return !!token
    },
    isAdmin() {
      const user = JSON.parse(localStorage.getItem('user') || 'null')
      return user && user.role === 'ADMIN'
    }
  },
  methods: {
    scrollToHeatmap() {
      this.$refs.heatmapSection.scrollIntoView({ behavior: 'smooth' })
    },
    handleLogout() {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      localStorage.removeItem('refreshToken')
      localStorage.removeItem('apiConfigured')
      this.$message.success('已退出登录')
      window.location.reload()
    }
  }
}
</script>

<style scoped>
.home-page {
  min-height: 100vh;
  background: #f5f7fa;
}

/* 顶部导航 */
.home-header {
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(10px);
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 12px 24px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 22px;
}

.logo-text h1 {
  margin: 0;
  font-size: 20px;
  font-weight: 700;
  color: #303133;
}

.logo-text p {
  margin: 2px 0 0 0;
  font-size: 12px;
  color: #909399;
}

.nav-links {
  display: flex;
  align-items: center;
  gap: 16px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  color: #606266;
  text-decoration: none;
  border-radius: 8px;
  transition: all 0.3s;
}

.nav-item:hover,
.nav-item.active {
  background: #f2f6fc;
  color: #409eff;
}

.nav-btn {
  text-decoration: none;
}

/* 主要内容区 */
.home-main {
  padding: 24px;
}

.content-wrapper {
  max-width: 1400px;
  margin: 0 auto;
}

/* Hero区域 */
.hero-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 24px;
  padding: 60px 40px;
  margin-bottom: 32px;
  position: relative;
  overflow: hidden;
}

.hero-section::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -20%;
  width: 600px;
  height: 600px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
}

.hero-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  position: relative;
  z-index: 1;
}

.hero-text h2 {
  font-size: 42px;
  font-weight: 700;
  color: white;
  margin: 0 0 16px 0;
}

.hero-text p {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0 0 32px 0;
}

.hero-stats {
  display: flex;
  gap: 48px;
  margin-bottom: 32px;
}

.stat-item {
  text-align: center;
}

.stat-number {
  display: block;
  font-size: 36px;
  font-weight: 700;
  color: white;
}

.stat-label {
  display: block;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  margin-top: 4px;
}

.hero-actions {
  display: flex;
  gap: 16px;
}

.hero-visual {
  position: relative;
  width: 300px;
  height: 300px;
}

.floating-card {
  position: absolute;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 16px;
  padding: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  animation: float 4s ease-in-out infinite;
}

.floating-card i {
  font-size: 32px;
  color: #667eea;
}

.floating-card span {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.ai-card {
  top: 10%;
  right: 20%;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.95), rgba(118, 75, 162, 0.95));
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  z-index: 10;
}

.ai-card:hover {
  transform: scale(1.1);
  box-shadow: 0 12px 40px rgba(102, 126, 234, 0.4);
}

.ai-card i {
  font-size: 40px;
  color: white;
}

.ai-card span {
  font-size: 16px;
  color: white;
  font-weight: 700;
}

.card-1 {
  top: 20%;
  left: 10%;
  animation-delay: 0s;
}

.card-2 {
  top: 50%;
  right: 0;
  animation-delay: 1.5s;
}

.card-3 {
  bottom: 20%;
  left: 30%;
  animation-delay: 3s;
}

@keyframes float {

  0%,
  100% {
    transform: translateY(0);
  }

  50% {
    transform: translateY(-15px);
  }
}

/* 通用区块样式 */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.section-header h3 {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.section-header h3 i {
  color: #667eea;
}

.section-subtitle {
  margin: 0;
  font-size: 14px;
  color: #909399;
}

.view-more {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #409eff;
  text-decoration: none;
  font-size: 14px;
  transition: all 0.3s;
}

.view-more:hover {
  color: #667eea;
}

/* 资讯轮播区 */
.news-section {
  margin-bottom: 32px;
}

/* 核心功能区 */
.core-section {
  margin-bottom: 32px;
}

.core-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.core-card {
  background: white;
  border-radius: 16px;
  padding: 28px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
}

.core-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: linear-gradient(90deg, transparent, #667eea, transparent);
  opacity: 0;
  transition: opacity 0.3s;
}

.core-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
}

.core-card:hover::before {
  opacity: 1;
}

.core-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  color: white;
  font-size: 28px;
}

.core-card h4 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.core-card p {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.core-arrow {
  margin-top: 16px;
  opacity: 0;
  transition: opacity 0.3s;
  color: #667eea;
}

.core-card:hover .core-arrow {
  opacity: 1;
}

/* 地图天气区域 */
.map-weather-section {
  margin-bottom: 32px;
}

.map-weather-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 20px;
}

.map-container {
  background: white;
  border-radius: 16px;
  overflow: hidden;
}

.weather-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.weather-container>* {
  flex: 1;
}

.ai-demo-placeholder {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
}

.ai-demo-placeholder:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.3);
}

.placeholder-content {
  text-align: center;
  color: white;
}

.placeholder-content i {
  font-size: 48px;
  margin-bottom: 12px;
}

.placeholder-content h4 {
  font-size: 18px;
  margin: 0 0 8px 0;
}

.placeholder-content p {
  font-size: 14px;
  margin: 0 0 16px 0;
  opacity: 0.9;
}

/* 热力图区域 */
.heatmap-section {
  margin-bottom: 32px;
}

/* 行程推荐区域 */
.trips-section {
  margin-bottom: 32px;
}

/* 问答区域 */
.faq-section {
  margin-bottom: 32px;
}

/* CTA区域 */
.cta-section {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 24px;
  padding: 48px;
  text-align: center;
  margin-bottom: 32px;
}

.cta-content h3 {
  font-size: 28px;
  font-weight: 700;
  color: white;
  margin: 0 0 12px 0;
}

.cta-content p {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.85);
  margin: 0 0 32px 0;
}

.cta-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}

/* 底部 */
.home-footer {
  background: #303133;
  padding: 48px 24px 24px;
}

.footer-content {
  max-width: 1400px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 40px;
  padding-bottom: 32px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.footer-section h4 {
  font-size: 16px;
  font-weight: 600;
  color: white;
  margin: 0 0 16px 0;
}

.footer-section ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.footer-section li {
  margin-bottom: 12px;
}

.footer-section a {
  color: rgba(255, 255, 255, 0.6);
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s;
}

.footer-section a:hover {
  color: white;
}

.social-links {
  display: flex;
  gap: 16px;
}

.social-links a {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
}

.social-links a:hover {
  background: #667eea;
}

.footer-bottom {
  max-width: 1400px;
  margin: 24px auto 0;
  text-align: center;
}

.footer-bottom p {
  margin: 0;
  color: rgba(255, 255, 255, 0.4);
  font-size: 14px;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .core-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .map-weather-grid {
    grid-template-columns: 1fr;
  }

  .footer-content {
    grid-template-columns: repeat(2, 1fr);
  }

  .hero-content {
    flex-direction: column;
    text-align: center;
  }

  .hero-stats {
    justify-content: center;
  }

  .hero-visual {
    margin-top: 32px;
  }
}

@media (max-width: 768px) {
  .header-content {
    padding: 12px 16px;
  }

  .nav-links {
    gap: 8px;
  }

  .nav-item span {
    display: none;
  }

  .hero-section {
    padding: 40px 20px;
  }

  .hero-text h2 {
    font-size: 28px;
  }

  .hero-stats {
    gap: 24px;
  }

  .stat-number {
    font-size: 28px;
  }

  .core-grid {
    grid-template-columns: 1fr;
  }

  .footer-content {
    grid-template-columns: 1fr;
  }
}
</style>
