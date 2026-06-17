<template>
  <div class="news-carousel">
    <el-carousel :interval="5000" type="card" height="200px">
      <el-carousel-item v-for="news in newsList" :key="news.id">
        <div class="news-card" @click="goToDetail(news.id)">
          <div class="news-image">
            <img :src="news.image" :alt="news.title" />
            <div class="news-category">{{ news.category }}</div>
          </div>
          <div class="news-content">
            <h4 class="news-title">{{ news.title }}</h4>
            <p class="news-summary">{{ news.summary }}</p>
            <div class="news-meta">
              <span class="news-date">{{ news.date }}</span>
              <span class="news-views"><i class="el-icon-eye"></i> {{ news.views }}</span>
            </div>
          </div>
        </div>
      </el-carousel-item>
    </el-carousel>
  </div>
</template>

<script>
export default {
  name: 'NewsCarousel',
  data() {
    return {
      newsList: []
    }
  },
  created() {
    this.loadNews()
  },
  methods: {
    loadNews() {
      const savedNews = localStorage.getItem('adminNews')
      if (savedNews) {
        this.newsList = JSON.parse(savedNews)
      } else {
        this.newsList = [
          {
            id: 1,
            title: '2026年最值得去的15个旅游目的地',
            summary: '随着旅游业的全面复苏，我们为您精选了今年最值得探访的15个旅游胜地...',
            image: 'https://images.unsplash.com/photo-1488646953014-85cb44e25828?w=400&h=200&fit=crop',
            category: '热门推荐',
            date: '2026-05-24',
            views: 5621
          },
          {
            id: 2,
            title: '夏季避暑攻略：全国最佳清凉胜地',
            summary: '炎炎夏日，寻找一处清凉之地。从高山到海滨，为您整理了全国各地的避暑胜地...',
            image: 'https://images.unsplash.com/photo-1519677100203-a0e668c92439?w=400&h=200&fit=crop',
            category: '季节推荐',
            date: '2026-05-22',
            views: 4289
          },
          {
            id: 3,
            title: '毕业旅行推荐：致青春的完美旅程',
            summary: '毕业季来临，来一场说走就走的旅行。精选适合毕业旅行的目的地...',
            image: 'https://images.unsplash.com/photo-1503220317375-aaad61436b1b?w=400&h=200&fit=crop',
            category: '热门推荐',
            date: '2026-05-20',
            views: 3856
          },
          {
            id: 4,
            title: '端午小长假出行指南：小众古镇游',
            summary: '端午假期去哪儿？避开热门景点，探访江南水乡古镇...',
            image: 'https://images.unsplash.com/photo-1520085601670-ee14aa5fa3e8?w=400&h=200&fit=crop',
            category: '节日攻略',
            date: '2026-05-18',
            views: 3124
          },
          {
            id: 5,
            title: '深度游北京：发现老北京的魅力',
            summary: '来北京旅行，不只看故宫长城。带您深入胡同巷弄...',
            image: 'https://images.unsplash.com/photo-1508804185872-d7badad00f7d?w=400&h=200&fit=crop',
            category: '城市攻略',
            date: '2026-05-15',
            views: 4589
          },
          {
            id: 6,
            title: '云南自驾游：从昆明到香格里拉',
            summary: '云南是自驾游的天堂。为您规划从昆明出发，经大理、丽江...',
            image: 'https://images.unsplash.com/photo-1445308394109-4ec2920981b1?w=400&h=200&fit=crop',
            category: '自驾游',
            date: '2026-05-12',
            views: 5213
          },
          {
            id: 7,
            title: '摄影爱好者的天堂：川西秘境',
            summary: '川西高原拥有绝美的自然风光，是摄影爱好者的创作圣地...',
            image: 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=400&h=200&fit=crop',
            category: '摄影攻略',
            date: '2026-05-10',
            views: 2897
          },
          {
            id: 8,
            title: '海岛度假指南：三亚vs厦门vs青岛',
            summary: '想要去海边度假？对比三亚、厦门、青岛三座海滨城市的特色...',
            image: 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=400&h=200&fit=crop',
            category: '海岛游',
            date: '2026-05-08',
            views: 3745
          }
        ]
      }
    },
    goToDetail(id) {
      this.$router.push(`/news/${id}`)
    }
  }
}
</script>

<style scoped>
.news-carousel {
  background: white;
  border-radius: 16px;
  padding: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.el-carousel__item {
  background: transparent !important;
}

.news-card {
  display: flex;
  gap: 20px;
  height: 100%;
  cursor: pointer;
  transition: all 0.3s;
}

.news-card:hover {
  transform: scale(1.02);
}

.news-image {
  position: relative;
  width: 200px;
  flex-shrink: 0;
  border-radius: 12px;
  overflow: hidden;
}

.news-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.news-category {
  position: absolute;
  top: 8px;
  left: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.news-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.news-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.news-summary {
  font-size: 14px;
  color: #909399;
  margin: 0 0 12px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
}

.news-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #c0c4cc;
  font-size: 12px;
}

.news-views {
  display: flex;
  align-items: center;
  gap: 4px;
}

.el-carousel__indicator button {
  background: rgba(102, 126, 234, 0.3) !important;
  width: 12px !important;
  height: 12px !important;
  border-radius: 50% !important;
}

.el-carousel__indicator.is-active button {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%) !important;
}

@media (max-width: 768px) {
  .news-card {
    flex-direction: column;
  }

  .news-image {
    width: 100%;
    height: 120px;
  }

  .news-title {
    font-size: 16px;
  }
}
</style>
