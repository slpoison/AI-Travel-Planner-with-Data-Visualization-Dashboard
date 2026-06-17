<template>
  <div class="news-detail-page">
    <el-card v-if="news">
      <div class="news-header">
        <h1 class="news-title">{{ news.title }}</h1>
        <div class="news-meta">
          <span><i class="el-icon-time"></i> {{ news.date }}</span>
          <span class="news-source">旅游资讯</span>
          <span><i class="el-icon-view"></i> {{ news.views }} 次浏览</span>
        </div>
      </div>

      <div class="news-cover">
        <img :src="news.image" :alt="news.title" />
      </div>

      <div class="news-body" v-html="news.content"></div>

      <div class="news-keywords" v-if="news.keywords && news.keywords.length">
        <span class="keywords-label">关键词：</span>
        <el-tag v-for="keyword in news.keywords" :key="keyword" size="small" type="info" class="keyword-tag">
          {{ keyword }}
        </el-tag>
      </div>

      <div class="news-tip">
        <i class="el-icon-info"></i>
        <span>登录后可收藏新闻，获取更多个性化推荐</span>
      </div>

      <div class="news-actions">
        <el-button type="primary" @click="$router.push('/login')">登录后收藏</el-button>
        <el-button @click="$router.push('/')">返回首页</el-button>
      </div>
    </el-card>

    <el-card v-else class="loading-card">
      <el-skeleton :rows="10" animated></el-skeleton>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'NewsDetail',
  data() {
    return {
      news: null
    }
  },
  created() {
    this.loadNews()
  },
  methods: {
    loadNews() {
      try {
        const id = parseInt(this.$route.params.id)
        const savedNews = localStorage.getItem('adminNews')
        let newsList = []

        if (savedNews) {
          newsList = JSON.parse(savedNews)
        } else {
          newsList = [
            {
              id: 1,
              title: '2026年最值得去的15个旅游目的地',
              summary: '随着旅游业的全面复苏，我们为您精选了今年最值得探访的15个旅游胜地...',
              image: 'https://images.unsplash.com/photo-1488646953014-85cb44e25828?w=400&h=200&fit=crop',
              category: '热门推荐',
              date: '2026-05-24',
              views: 5621,
              content: '<h2>前言</h2><p>随着旅游业的全面复苏，越来越多的人开始规划自己的旅行。我们为您精选了今年最值得探访的15个旅游胜地。</p><h3>1. 云南大理</h3><p>大理古城历史悠久，苍山洱海风光秀丽。</p><h3>2. 西藏拉萨</h3><p>布达拉宫宏伟壮观，高原风光令人震撼。</p>',
              keywords: ['旅游', '目的地', '2026', '推荐']
            },
            {
              id: 2,
              title: '夏季避暑攻略：全国最佳清凉胜地',
              summary: '炎炎夏日，寻找一处清凉之地。从高山到海滨，为您整理了全国各地的避暑胜地...',
              image: 'https://images.unsplash.com/photo-1519677100203-a0e668c92439?w=400&h=200&fit=crop',
              category: '季节推荐',
              date: '2026-05-22',
              views: 4289,
              content: '<h2>夏季避暑指南</h2><p>高温来袭，想要找个凉爽的地方度假？这里为您推荐全国最佳的避暑胜地。</p><h3>1. 贵州贵阳</h3><p>被誉为"中国避暑之都"，夏季平均温度只有23度。</p><h3>2. 云南昆明</h3><p>四季如春，气候宜人，是避暑的绝佳选择。</p>',
              keywords: ['避暑', '夏季', '清凉', '攻略']
            }
          ]
        }

        const foundNews = newsList.find(n => n.id === id)
        if (foundNews) {
          this.news = foundNews
          this.incrementViews(id, newsList)
        } else {
          this.$message.error('新闻不存在')
          this.$router.push('/')
        }
      } catch (error) {
        this.$message.error('加载新闻失败')
        this.$router.push('/')
      }
    },
    incrementViews(id, newsList) {
      const index = newsList.findIndex(n => n.id === id)
      if (index !== -1) {
        newsList[index].views = (newsList[index].views || 0) + 1
        localStorage.setItem('adminNews', JSON.stringify(newsList))
      }
    }
  }
}
</script>

<style scoped>
.news-detail-page {
  max-width: 900px;
  margin: 20px auto;
  padding: 0 20px;
}

.news-header {
  text-align: center;
  margin-bottom: 24px;
}

.news-title {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  line-height: 1.4;
  margin: 0 0 16px 0;
}

.news-meta {
  display: flex;
  justify-content: center;
  gap: 20px;
  font-size: 14px;
  color: #909399;
}

.news-source {
  background: #409eff;
  color: white;
  padding: 2px 12px;
  border-radius: 12px;
}

.news-cover {
  margin-bottom: 24px;
  border-radius: 12px;
  overflow: hidden;
}

.news-cover img {
  width: 100%;
  height: 400px;
  object-fit: cover;
}

.news-body {
  font-size: 16px;
  line-height: 1.8;
  color: #606266;
  margin-bottom: 24px;
}

.news-body h2 {
  font-size: 22px;
  color: #303133;
  margin: 24px 0 16px 0;
  font-weight: 600;
}

.news-body h3 {
  font-size: 18px;
  color: #303133;
  margin: 20px 0 12px 0;
  font-weight: 600;
}

.news-body p {
  margin: 12px 0;
  text-align: justify;
}

.news-body ul,
.news-body ol {
  margin: 12px 0;
  padding-left: 24px;
}

.news-body li {
  margin: 8px 0;
}

.news-keywords {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 24px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.keywords-label {
  font-weight: 600;
  color: #606266;
}

.keyword-tag {
  cursor: pointer;
}

.keyword-tag:hover {
  opacity: 0.8;
}

.news-tip {
  padding: 12px 16px;
  background: #fdf6ec;
  border-radius: 8px;
  font-size: 14px;
  color: #e6a23c;
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 24px;
}

.news-tip i {
  font-size: 18px;
}

.news-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
}

.loading-card {
  margin: 20px auto;
  max-width: 900px;
}
</style>
