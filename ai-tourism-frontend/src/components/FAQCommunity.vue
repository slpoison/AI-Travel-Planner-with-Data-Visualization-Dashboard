<template>
  <div class="faq-community">
    <div class="faq-header">
      <h3><i class="el-icon-help"></i> 热门问答</h3>
      <router-link to="/qa" class="view-all">查看全部 →</router-link>
    </div>
    
    <div class="location-filter">
      <el-select v-model="selectedLocation" placeholder="按地区筛选" @change="loadFAQs">
        <el-option label="全部地区" value=""></el-option>
        <el-option label="北京" value="北京"></el-option>
        <el-option label="上海" value="上海"></el-option>
        <el-option label="广州" value="广州"></el-option>
        <el-option label="深圳" value="深圳"></el-option>
        <el-option label="杭州" value="杭州"></el-option>
        <el-option label="成都" value="成都"></el-option>
        <el-option label="重庆" value="重庆"></el-option>
        <el-option label="西安" value="西安"></el-option>
      </el-select>
    </div>

    <div class="faq-list">
      <div v-for="faq in faqs" :key="faq.id" class="faq-item" @click="goToDetail(faq.id)">
        <div class="faq-icon">
          <i class="el-icon-help"></i>
        </div>
        <div class="faq-content">
          <h4 class="faq-question">{{ faq.title || faq.question }}</h4>
          <p class="faq-answer">{{ faq.content || faq.answer }}</p>
        </div>
        <div class="faq-meta">
          <span class="meta-item">
            <i class="el-icon-eye"></i> {{ faq.viewCount || faq.views }}
          </span>
          <span class="meta-item">
            <i class="el-icon-thumbs-up"></i> {{ faq.likeCount || faq.likes }}
          </span>
          <span class="meta-item">
            <i class="el-icon-comment"></i> {{ faq.answerCount || faq.answers }}
          </span>
        </div>
        <div class="faq-arrow">
          <i class="el-icon-arrow-right"></i>
        </div>
      </div>
    </div>
    <div class="faq-promo">
      <div class="promo-content">
        <div class="promo-icon">
          <i class="el-icon-message-circle"></i>
        </div>
        <h4>有疑问？来提问</h4>
        <template v-if="isLoggedIn">
          <p>欢迎参与问答互动</p>
          <router-link to="/qa">
            <el-button type="primary" size="small">立即提问</el-button>
          </router-link>
        </template>
        <template v-else>
          <p>登录后即可参与问答互动</p>
          <router-link to="/login">
            <el-button type="primary" size="small">立即登录</el-button>
          </router-link>
        </template>
      </div>
    </div>
  </div>
</template>

<script>
import { getQuestions } from '@/api/publicContent'

export default {
  name: 'FAQCommunity',
  data() {
    return {
      isLoggedIn: false,
      faqs: [],
      selectedLocation: '',
      loading: false
    }
  },
  mounted() {
    this.checkLoginStatus()
    this.loadFAQs()
    window.addEventListener('storage', this.handleStorageChange)
  },
  beforeDestroy() {
    window.removeEventListener('storage', this.handleStorageChange)
  },
  methods: {
    checkLoginStatus() {
      const token = localStorage.getItem('token')
      this.isLoggedIn = !!token
    },
    handleStorageChange() {
      this.checkLoginStatus()
    },
    async loadFAQs() {
      this.loading = true
      try {
        const params = {
          page: 1,
          size: 5,
          location: this.selectedLocation
        }
        const result = await getQuestions(params)
        const data = result.data || result
        if (data.records && data.records.length > 0) {
          this.faqs = data.records
        } else {
          // 备用数据
          this.faqs = [
            {
              id: 1,
              title: '去重庆需要准备什么？',
              content: '重庆是山城，建议穿舒适的运动鞋。夏季炎热潮湿，冬季阴冷...',
              viewCount: 2341,
              likeCount: 156,
              answerCount: 23
            },
            {
              id: 2,
              title: '国内旅游需要提前多久预订酒店？',
              content: '旺季建议提前1-2周预订，热门景点周边建议提前1个月...',
              viewCount: 1892,
              likeCount: 98,
              answerCount: 15
            },
            {
              id: 3,
              title: '旅行时如何保护个人财物安全？',
              content: '建议使用防盗背包，重要物品随身携带，避免携带大量现金...',
              viewCount: 1567,
              likeCount: 124,
              answerCount: 18
            },
            {
              id: 4,
              title: '带老人旅行需要注意什么？',
              content: '选择轻松的行程，避免长时间步行，准备常用药品...',
              viewCount: 1234,
              likeCount: 89,
              answerCount: 12
            },
            {
              id: 5,
              title: '如何选择合适的旅行保险？',
              content: '根据行程选择，包含医疗、意外、行李丢失等保障...',
              viewCount: 987,
              likeCount: 67,
              answerCount: 9
            }
          ]
        }
      } catch (error) {
        console.error('加载问答失败:', error)
        // 使用备用数据
        this.faqs = [
          {
            id: 1,
            title: '去重庆需要准备什么？',
            content: '重庆是山城，建议穿舒适的运动鞋。夏季炎热潮湿，冬季阴冷...',
            viewCount: 2341,
            likeCount: 156,
            answerCount: 23
          },
          {
            id: 2,
            title: '国内旅游需要提前多久预订酒店？',
            content: '旺季建议提前1-2周预订，热门景点周边建议提前1个月...',
            viewCount: 1892,
            likeCount: 98,
            answerCount: 15
          },
          {
            id: 3,
            title: '旅行时如何保护个人财物安全？',
            content: '建议使用防盗背包，重要物品随身携带，避免携带大量现金...',
            viewCount: 1567,
            likeCount: 124,
            answerCount: 18
          },
          {
            id: 4,
            title: '带老人旅行需要注意什么？',
            content: '选择轻松的行程，避免长时间步行，准备常用药品...',
            viewCount: 1234,
            likeCount: 89,
            answerCount: 12
          },
          {
            id: 5,
            title: '如何选择合适的旅行保险？',
            content: '根据行程选择，包含医疗、意外、行李丢失等保障...',
            viewCount: 987,
            likeCount: 67,
            answerCount: 9
          }
        ]
      } finally {
        this.loading = false
      }
    },
    goToDetail(id) {
      this.$router.push(`/qa/${id}`)
    }
  }
}
</script>

<style scoped>
.faq-community {
  display: flex;
  gap: 20px;
  margin-top: 8px;
}

.faq-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.faq-header h3 {
  margin: 0;
  font-size: 16px;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.faq-header h3 i {
  color: #667eea;
}

.view-all {
  font-size: 13px;
  color: #409eff;
}

.location-filter {
  margin-bottom: 16px;
}

.location-filter .el-select {
  width: 150px;
}

.faq-list {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.faq-item {
  background: white;
  border-radius: 12px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 16px;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.faq-item:hover {
  background: #f8f9fa;
  transform: translateX(4px);
}

.faq-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
  flex-shrink: 0;
}

.faq-content {
  flex: 1;
  min-width: 0;
}

.faq-question {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 6px 0;
}

.faq-answer {
  font-size: 13px;
  color: #909399;
  margin: 0;
  display: -webkit-box;
  -webkit-line-clamp: 1;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.faq-meta {
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex-shrink: 0;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #c0c4cc;
}

.faq-arrow {
  color: #c0c4cc;
  transition: all 0.3s;
}

.faq-item:hover .faq-arrow {
  color: #667eea;
  transform: translateX(4px);
}

.faq-promo {
  width: 280px;
  flex-shrink: 0;
}

.promo-content {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 24px;
  text-align: center;
  color: white;
}

.promo-icon {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  font-size: 28px;
}

.promo-content h4 {
  font-size: 18px;
  font-weight: 600;
  margin: 0 0 8px 0;
}

.promo-content p {
  font-size: 14px;
  opacity: 0.9;
  margin: 0 0 20px 0;
}

.promo-content .el-button {
  background: white;
  color: #667eea;
  border: none;
}

.promo-content .el-button:hover {
  background: rgba(255, 255, 255, 0.9);
}

@media (max-width: 1024px) {
  .faq-community {
    flex-direction: column;
  }

  .faq-promo {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .faq-item {
    flex-wrap: wrap;
  }

  .faq-meta {
    flex-direction: row;
    gap: 16px;
    order: 3;
    width: 100%;
  }

  .faq-arrow {
    display: none;
  }
}
</style>