<template>
  <div class="qa-home-page">
    <div class="qa-header">
      <div class="header-content">
        <h1>旅行问答社区</h1>
        <p>分享旅行经验，解答旅途疑问</p>
      </div>
      <template v-if="isLoggedIn">
        <el-button type="primary" @click="showPublishModal = true">
          <i class="el-icon-edit"></i> 发布问题
        </el-button>
      </template>
      <template v-else>
        <router-link to="/login">
          <el-button type="primary">登录后发布问题</el-button>
        </router-link>
      </template>
    </div>

    <div class="qa-content">
      <!-- 筛选栏 -->
      <div class="filter-bar">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="全部" name="all"></el-tab-pane>
          <el-tab-pane label="待回答" name="unanswered"></el-tab-pane>
          <el-tab-pane label="已解决" name="solved"></el-tab-pane>
        </el-tabs>
        <div class="search-box">
          <el-input v-model="searchKeyword" placeholder="搜索问题..." @keyup.enter="searchQuestions">
            <el-button slot="append" icon="el-icon-search" @click="searchQuestions"></el-button>
          </el-input>
        </div>
      </div>

      <!-- 问答列表 -->
      <div class="questions-list">
        <el-card v-for="question in questions" :key="question.id" class="question-card"
          @click="goToDetail(question.id)">
          <div class="question-header">
            <div class="question-stats">
              <div class="stat-item">
                <span class="stat-value">{{ question.answerCount || 0 }}</span>
                <span class="stat-label">回答</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ question.viewCount || 0 }}</span>
                <span class="stat-label">浏览</span>
              </div>
              <div class="stat-item">
                <span class="stat-value">{{ question.likeCount || 0 }}</span>
                <span class="stat-label">点赞</span>
              </div>
            </div>
            <div class="question-badge" :class="question.status">
              {{ question.status === 'SOLVED' ? '已解决' : question.status === 'ANSWERED' ? '有回答' : '待回答' }}
            </div>
          </div>
          <h3 class="question-title">{{ question.title }}</h3>
          <p class="question-content">{{ question.content }}</p>
          <div class="question-footer">
            <span class="author-info">
              <el-avatar :size="24" :style="{ backgroundColor: getAvatarColor(question.id) }">
                {{ question.authorName?.charAt(0) || '?' }}
              </el-avatar>
              {{ question.authorName }}
            </span>
            <span class="create-time">{{ formatDate(question.createdAt) }}</span>
            <div class="question-tags">
              <el-tag v-for="tag in question.tags" :key="tag" size="small">{{ tag }}</el-tag>
            </div>
          </div>
        </el-card>

        <el-empty v-if="!loading && questions.length === 0" description="暂无问题，快来发布第一个问题吧！"></el-empty>
      </div>

      <!-- 分页 -->
      <el-pagination v-if="total > 0" @current-change="handlePageChange" :current-page="currentPage"
        :page-size="pageSize" :total="total" layout="total, prev, pager, next"
        style="text-align: center; margin-top: 20px;"></el-pagination>
    </div>

    <!-- 发布问题弹窗 -->
    <el-dialog title="发布问题" :visible.sync="showPublishModal" width="600px">
      <el-form :model="publishForm" ref="publishForm" label-width="80px">
        <el-form-item label="问题标题" prop="title">
          <el-input v-model="publishForm.title" placeholder="请输入问题标题" maxlength="100"></el-input>
        </el-form-item>
        <el-form-item label="问题描述" prop="content">
          <el-input type="textarea" v-model="publishForm.content" placeholder="请详细描述您的问题..." :rows="6"
            maxlength="2000"></el-input>
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="publishForm.tags" multiple placeholder="请选择标签">
            <el-option label="旅行攻略" value="旅行攻略"></el-option>
            <el-option label="美食推荐" value="美食推荐"></el-option>
            <el-option label="住宿建议" value="住宿建议"></el-option>
            <el-option label="交通出行" value="交通出行"></el-option>
            <el-option label="签证办理" value="签证办理"></el-option>
            <el-option label="安全提示" value="安全提示"></el-option>
            <el-option label="景点推荐" value="景点推荐"></el-option>
            <el-option label="其他" value="其他"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="showPublishModal = false">取消</el-button>
        <el-button type="primary" @click="publishQuestion" :loading="publishing">发布</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { checkSensitiveWords, createQuestion, getQuestions } from '@/api/publicContent';

export default {
  name: 'QAHome',
  data() {
    return {
      questions: [],
      loading: false,
      currentPage: 1,
      pageSize: 10,
      total: 0,
      activeTab: 'all',
      searchKeyword: '',
      showPublishModal: false,
      publishing: false,
      isLoggedIn: false,
      publishForm: {
        title: '',
        content: '',
        tags: []
      },
      sensitiveWords: ['敏感词1', '敏感词2', '敏感词3'] // 本地敏感词列表，实际应从后端获取
    }
  },
  mounted() {
    this.checkLoginStatus()
    this.loadQuestions()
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
    async loadQuestions() {
      this.loading = true
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize,
          status: this.activeTab === 'all' ? '' : this.activeTab.toUpperCase(),
          keyword: this.searchKeyword
        }
        const result = await getQuestions(params)
        const data = result.data || result
        this.questions = data.records || []
        this.total = data.total || 0
      } catch (error) {
        console.error('加载问题失败:', error)
        this.$message.error('加载问题失败')
      } finally {
        this.loading = false
      }
    },
    searchQuestions() {
      this.currentPage = 1
      this.loadQuestions()
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadQuestions()
    },
    goToDetail(id) {
      this.$router.push(`/qa/${id}`)
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleDateString('zh-CN')
    },
    getAvatarColor(id) {
      const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#B37FEB', '#EC8BF0']
      return colors[id % colors.length]
    },
    async publishQuestion() {
      if (!this.publishForm.title.trim()) {
        this.$message.warning('请输入问题标题')
        return
      }
      if (!this.publishForm.content.trim()) {
        this.$message.warning('请输入问题描述')
        return
      }

      // 敏感词检测
      const hasSensitive = await this.detectSensitiveWords(this.publishForm.title + this.publishForm.content)
      if (hasSensitive) {
        this.$message.error('内容包含敏感词，请修改后再发布')
        return
      }

      this.publishing = true
      try {
        const data = {
          title: this.publishForm.title,
          content: this.publishForm.content,
          tags: this.publishForm.tags
        }
        const result = await createQuestion(data)
        if (result && (result.code === 200 || result.success)) {
          this.$message.success('问题发布成功')
          this.showPublishModal = false
          this.publishForm = { title: '', content: '', tags: [] }
          this.loadQuestions()
        } else {
          this.$message.error('发布失败，请稍后重试')
        }
      } catch (error) {
        console.error('发布问题失败:', error)
        this.$message.error('发布失败，请稍后重试')
      } finally {
        this.publishing = false
      }
    },
    async detectSensitiveWords(content) {
      // 本地敏感词检测
      for (const word of this.sensitiveWords) {
        if (content.includes(word)) {
          return true
        }
      }
      // 后端敏感词检测
      try {
        const result = await checkSensitiveWords(content)
        return result && result.hasSensitive
      } catch (error) {
        console.error('敏感词检测失败:', error)
        return false
      }
    }
  }
}
</script>

<style scoped>
.qa-home-page {
  min-height: 100vh;
  background: #f5f7fa;
  padding-bottom: 40px;
}

.qa-header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 40px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 20px;
}

.header-content h1 {
  margin: 0 0 8px 0;
  font-size: 28px;
}

.header-content p {
  margin: 0;
  opacity: 0.9;
}

.qa-content {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.filter-bar {
  background: white;
  padding: 16px 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.search-box {
  width: 300px;
}

.questions-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.question-card {
  cursor: pointer;
  transition: all 0.3s;
}

.question-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.question-stats {
  display: flex;
  gap: 20px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 18px;
  font-weight: 700;
  color: #409eff;
}

.stat-label {
  font-size: 12px;
  color: #909399;
}

.question-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
}

.question-badge.SOLVED {
  background: #e8f5e9;
  color: #67c23a;
}

.question-badge.ANSWERED {
  background: #fff3e0;
  color: #e6a23c;
}

.question-badge.PENDING {
  background: #f0f2f5;
  color: #909399;
}

.question-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 8px 0;
}

.question-content {
  font-size: 14px;
  color: #606266;
  line-height: 1.6;
  margin: 0 0 12px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.question-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}

.author-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #909399;
}

.create-time {
  font-size: 13px;
  color: #c0c4cc;
}

.question-tags {
  display: flex;
  gap: 8px;
}

.dialog-footer {
  text-align: right;
}
</style>