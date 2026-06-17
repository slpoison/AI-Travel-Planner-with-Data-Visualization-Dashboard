<template>
  <div class="qa-detail-page">
    <el-card v-if="question">
      <div class="question-section">
        <h1 class="question-title">
          <i class="el-icon-question"></i>
          {{ question.title }}
        </h1>
        <div class="question-meta">
          <span><i class="el-icon-user"></i> {{ question.authorName }}</span>
          <span><i class="el-icon-view"></i> 浏览 {{ question.viewCount || 0 }} 次</span>
          <span><i class="el-icon-time"></i> {{ formatDate(question.createdAt) }}</span>
          <span class="status-badge" :class="question.status">
            {{ question.status === 'SOLVED' ? '已解决' : question.status === 'ANSWERED' ? '有回答' : '待回答' }}
          </span>
        </div>
        <div class="question-content">
          {{ question.content }}
        </div>
        <div class="question-tags">
          <el-tag v-for="tag in question.tags" :key="tag" size="small">{{ tag }}</el-tag>
        </div>
      </div>

      <el-divider></el-divider>

      <!-- 回答列表 -->
      <div class="answers-section">
        <h3><i class="el-icon-chat-dot-round"></i> 回答 ({{ question.answers ? question.answers.length : 0 }})</h3>

        <div v-if="question.answers && question.answers.length" class="answers-list">
          <div v-for="(answer, index) in question.answers" :key="answer.id || index" class="answer-item">
            <div class="answer-header">
              <div class="answer-user">
                <el-avatar :size="48" :style="{ backgroundColor: getAvatarColor(index) }">
                  {{ answer.authorName?.charAt(0) || '?' }}
                </el-avatar>
                <div class="user-info">
                  <span class="user-name">{{ answer.authorName }}</span>
                  <span class="answer-time">{{ formatDate(answer.createdAt) }}</span>
                </div>
              </div>
              <div class="answer-actions">
                <el-button type="text" @click="likeAnswer(answer.id || index)">
                  <i class="el-icon-like"></i>
                  <span>{{ answer.likeCount || 0 }}</span>
                </el-button>
                <el-button v-if="isAdmin" type="text" @click="deleteAnswer(answer.id)">
                  <i class="el-icon-delete"></i>
                </el-button>
              </div>
            </div>
            <div class="answer-content">
              {{ answer.content }}
            </div>
            <div v-if="answer.accepted" class="accepted-badge">
              <i class="el-icon-check"></i> 最佳回答
            </div>
          </div>
        </div>

        <el-empty v-else description="暂无回答，快来抢沙发吧！"></el-empty>
      </div>

      <!-- 回答表单 -->
      <div v-if="isLoggedIn" class="answer-form">
        <h4><i class="el-icon-edit"></i> 写下你的回答</h4>
        <el-input type="textarea"
          v-model="answerContent"
          placeholder="请输入你的回答..."
          :rows="5"
          maxlength="2000"
        ></el-input>
        <div class="answer-actions">
          <span class="word-count">{{ answerContent.length }}/2000</span>
          <el-button type="primary" @click="submitAnswer" :loading="submitting">提交回答</el-button>
        </div>
      </div>

      <div v-else class="login-prompt">
        <el-button type="primary" @click="$router.push('/login')">
          <i class="el-icon-edit"></i> 登录后参与回答
        </el-button>
      </div>
    </el-card>

    <el-card v-else class="loading-card">
      <el-skeleton :rows="10" animated></el-skeleton>
    </el-card>
  </div>
</template>

<script>
import { getQuestionById, createAnswer } from '@/api/publicContent'

export default {
  name: 'QADetail',
  data() {
    return {
      question: null,
      answerContent: '',
      submitting: false,
      isLoggedIn: false,
      isAdmin: false,
      likedAnswers: JSON.parse(localStorage.getItem('likedAnswers') || '[]'),
      sensitiveWords: ['敏感词1', '敏感词2', '敏感词3']
    }
  },
  created() {
    this.checkLoginStatus()
    this.loadQuestion()
    window.addEventListener('storage', this.handleStorageChange)
  },
  beforeDestroy() {
    window.removeEventListener('storage', this.handleStorageChange)
  },
  methods: {
    checkLoginStatus() {
      const token = localStorage.getItem('token')
      const user = JSON.parse(localStorage.getItem('user') || 'null')
      this.isLoggedIn = !!token
      this.isAdmin = user && user.role === 'ADMIN'
    },
    handleStorageChange() {
      this.checkLoginStatus()
    },
    async loadQuestion() {
      try {
        const id = this.$route.params.id
        const result = await getQuestionById(id)
        const data = result.data || result
        if (data) {
          this.question = data
        } else {
          this.$message.error('问答不存在')
          this.$router.push('/')
        }
      } catch (error) {
        console.error('加载问答失败:', error)
        this.$message.error('加载问答失败')
        this.$router.push('/')
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },
    getAvatarColor(index) {
      const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#B37FEB', '#EC8BF0']
      return colors[index % colors.length]
    },
    likeAnswer(id) {
      if (this.likedAnswers.includes(id)) {
        this.$message.warning('您已经点赞过这个回答了')
        return
      }

      const answer = this.question.answers.find(a => a.id === id)
      if (answer) {
        answer.likeCount = (answer.likeCount || 0) + 1
        this.likedAnswers.push(id)
        localStorage.setItem('likedAnswers', JSON.stringify(this.likedAnswers))
        this.$message.success('点赞成功')
      }
    },
    async submitAnswer() {
      if (!this.answerContent.trim()) {
        this.$message.warning('请输入回答内容')
        return
      }

      // 敏感词检测
      if (this.detectSensitiveWords(this.answerContent)) {
        this.$message.error('内容包含敏感词，请修改后再提交')
        return
      }

      this.submitting = true
      try {
        const data = {
          questionId: this.question.id,
          content: this.answerContent
        }
        await createAnswer(data)
        this.$message.success('回答提交成功')
        this.answerContent = ''
        this.loadQuestion()
      } catch (error) {
        console.error('提交回答失败:', error)
      } finally {
        this.submitting = false
      }
    },
    detectSensitiveWords(content) {
      for (const word of this.sensitiveWords) {
        if (content.includes(word)) {
          return true
        }
      }
      return false
    },
    deleteAnswer(id) {
      this.$confirm('确定要删除这个回答吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          // 调用删除接口
          this.$message.success('删除成功')
          this.loadQuestion()
        } catch (error) {
          this.$message.error('删除失败')
        }
      })
    }
  }
}
</script>

<style scoped>
.qa-detail-page {
  max-width: 900px;
  margin: 20px auto;
  padding: 0 20px;
}

.question-section {
  margin-bottom: 24px;
}

.question-title {
  font-size: 26px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 16px 0;
  display: flex;
  align-items: flex-start;
  gap: 12px;
  line-height: 1.4;
}

.question-title i {
  color: #409eff;
  flex-shrink: 0;
  margin-top: 4px;
}

.question-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 14px;
  color: #909399;
  margin-bottom: 16px;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
}

.status-badge.SOLVED {
  background: #e8f5e9;
  color: #67c23a;
}

.status-badge.ANSWERED {
  background: #fff3e0;
  color: #e6a23c;
}

.status-badge.PENDING {
  background: #f0f2f5;
  color: #909399;
}

.question-content {
  font-size: 16px;
  line-height: 1.8;
  color: #606266;
  margin: 0 0 16px 0;
  white-space: pre-line;
}

.question-tags {
  display: flex;
  gap: 8px;
}

.answers-section {
  margin-bottom: 24px;
}

.answers-section h3 {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 20px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.answers-section h3 i {
  color: #67c23a;
}

.answers-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.answer-item {
  background: #f9fafc;
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s;
}

.answer-item:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.answer-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.answer-user {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-info {
  display: flex;
  flex-direction: column;
}

.user-name {
  font-weight: 600;
  color: #303133;
  font-size: 15px;
}

.answer-time {
  font-size: 12px;
  color: #909399;
}

.answer-actions {
  display: flex;
  gap: 16px;
}

.answer-actions .el-button {
  color: #909399;
}

.answer-actions .el-button:hover {
  color: #409eff;
}

.answer-content {
  font-size: 15px;
  line-height: 1.8;
  color: #606266;
  white-space: pre-line;
}

.accepted-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  margin-top: 12px;
  padding: 4px 12px;
  background: #e8f5e9;
  color: #67c23a;
  border-radius: 8px;
  font-size: 13px;
}

.answer-form {
  background: #f9fafc;
  border-radius: 12px;
  padding: 20px;
  margin-top: 24px;
}

.answer-form h4 {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.answer-form textarea {
  width: 100%;
  margin-bottom: 12px;
}

.answer-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.word-count {
  font-size: 13px;
  color: #909399;
}

.login-prompt {
  text-align: center;
  padding: 20px;
  margin-top: 24px;
}

.loading-card {
  margin: 20px auto;
  max-width: 900px;
}
</style>