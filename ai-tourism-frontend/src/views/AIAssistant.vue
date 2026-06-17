<template>
  <div class="ai-assistant-container">
    <!-- 粒子背景 -->
    <div class="particles-bg" id="particles-js"></div>
    
    <!-- 浮动装饰 -->
    <div class="floating-decorations">
      <div class="floating-shape shape-1"></div>
      <div class="floating-shape shape-2"></div>
      <div class="floating-shape shape-3"></div>
      <div class="floating-shape shape-4"></div>
    </div>

    <!-- 主内容区 -->
    <div class="main-content">
      <!-- 头部 -->
      <div class="header-section animate-fade-in">
        <div class="header-avatar">
          <div class="avatar-glow">
            <div class="avatar-icon">🤖</div>
          </div>
          <div class="avatar-pulse-ring"></div>
        </div>
        <div class="header-content">
          <h1 class="header-title">
            <span class="title-gradient">AI旅游助手</span>
          </h1>
          <p class="header-subtitle">
            <span class="typing-dots">告诉我你想去哪里，我来为你规划完美行程</span>
          </p>
        </div>
        <div class="header-status">
          <span class="status-dot"></span>
          <span class="status-text">在线</span>
        </div>
      </div>

      <!-- 快捷建议 -->
      <div class="quick-actions animate-slide-up" style="animation-delay: 0.2s;">
        <div v-for="(action, index) in quickActions" :key="index" class="action-card" @click="quickStart(action.message)">
          <div class="action-icon">{{ action.icon }}</div>
          <div class="action-text">{{ action.text }}</div>
          <div class="action-hover-bg"></div>
        </div>
      </div>

      <!-- 消息区域 -->
      <div ref="messagesContainer" class="messages-container animate-slide-up" style="animation-delay: 0.4s;">
        <div v-if="messages.length === 0" class="empty-state">
          <div class="empty-icon-wrapper">
            <div class="empty-icon">✨</div>
            <div class="empty-ring"></div>
          </div>
          <h3 class="empty-title">开始规划你的旅程</h3>
          <p class="empty-desc">告诉我你想去的地方，我会为你推荐最佳行程</p>
        </div>
        <div v-else class="messages-list">
          <div v-for="(msg, index) in messages" :key="index" 
               :class="['message-bubble', msg.role]"
               :style="{ animationDelay: (index * 0.1) + 's' }">
            <div v-if="msg.role === 'assistant'" class="message-avatar">
              <div class="avatar-circle">
                <span>🤖</span>
              </div>
            </div>
            <div class="message-content-wrapper">
              <div class="message-bubble-inner">
                <div class="message-role" v-if="msg.role === 'assistant'">AI助手</div>
                <div class="message-text" v-html="formatContent(msg.content, index)">
                </div>
              </div>
              <div class="message-time">{{ formatTime(msg.timestamp) }}</div>
            </div>
            <div v-if="msg.role === 'user'" class="message-avatar user-avatar">
              <div class="avatar-circle">
                <span>👤</span>
              </div>
            </div>
          </div>
        </div>
        
        <!-- 加载动画 -->
        <div v-if="loading" class="loading-indicator">
          <div class="loading-dots">
            <span></span>
            <span></span>
            <span></span>
          </div>
          <span class="loading-text">AI正在思考中...</span>
        </div>
      </div>

      <!-- 输入区域 -->
      <div class="input-container animate-slide-up" style="animation-delay: 0.6s;">
        <div class="input-wrapper">
          <textarea ref="inputArea" v-model="inputMessage"
            :placeholder="isLoggedIn ? '输入你想去的地方或行程要求...' : '请先登录后使用AI助手'" 
            @keydown.enter.exact.prevent="sendMessage"
            :disabled="!isLoggedIn || loading || isRecording" 
            rows="1"
            class="glow-input"></textarea>
          
          <button class="voice-btn" @click="toggleRecording" 
                  :disabled="!isLoggedIn || loading"
                  :class="{ 'recording': isRecording }"
                  title="语音输入">
            <span v-if="!isRecording" class="voice-icon">🎤</span>
            <div v-else class="recording-animation">
              <div class="recording-bar" v-for="i in 5" :key="i" :style="{ animationDelay: (i * 0.1) + 's' }"></div>
            </div>
          </button>
          
          <button class="send-btn" @click="sendMessage" 
                  :disabled="!isLoggedIn || loading || !inputMessage.trim() || isRecording"
                  :class="{ 'sending': loading }">
            <span v-if="!loading" class="send-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M22 2L11 13"></path>
                <path d="M22 2l-7 20-4-9-9-4 20-7z"></path>
              </svg>
            </span>
            <span v-else class="loading-spinner"></span>
          </button>
        </div>
        <div class="input-hint">
          <span v-if="!isLoggedIn" class="hint-warning">
            <i class="el-icon-warning"></i> 请先
            <router-link to="/login">登录</router-link>
            或
            <router-link to="/register">注册</router-link>
            后使用AI助手
          </span>
          <span v-else-if="isRecording" class="hint-recording">
            <span class="pulse-dot"></span>
            正在录音中...请说话
          </span>
          <span v-else class="hint-info">
            <i class="el-icon-info"></i> 按Enter发送，Shift+Enter换行，点击🎤语音输入
          </span>
        </div>
      </div>
    </div>

    <!-- 保存行程对话框 -->
    <el-dialog :title="lastTripData ? '🎉 智能行程规划完成' : '💾 保存行程'" :visible.sync="saveDialogVisible" width="600px"
      class="save-dialog">
      <div v-if="lastTripData" class="trip-preview">
        <div class="trip-preview-header">
          <div class="trip-preview-icon">🗺️</div>
          <div>
            <h3>{{ lastTripData.destination }}</h3>
            <p class="trip-preview-meta">
              <span>{{ lastTripData.days }}天行程</span>
              <span v-if="lastTripData.budget"> · 预算{{ lastTripData.budget }}元</span>
            </p>
          </div>
        </div>
        <div class="trip-preview-content" v-html="formatContent(lastTripData.content)"></div>
      </div>
      <el-form :model="saveForm" label-width="80px">
        <el-form-item label="行程名称">
          <el-input v-model="saveForm.title" placeholder="为你的行程起个名字" clearable></el-input>
        </el-form-item>
        <el-form-item label="目的地">
          <el-input v-model="saveForm.destination" placeholder="例如：北京"></el-input>
        </el-form-item>
        <el-form-item label="天数">
          <el-input-number v-model="saveForm.days" :min="1" :max="30" placeholder="行程天数"></el-input-number>
        </el-form-item>
        <el-form-item label="预算(可选)">
          <el-input-number v-model="saveForm.budget" :min="0" placeholder="预算金额"></el-input-number>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="saveDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveTrip" :loading="saving">保存到我的行程</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { mapGetters } from 'vuex'
import request from '../utils/request'

export default {
  name: 'AIAssistant',
  data() {
    return {
      inputMessage: '',
      messages: [],
      loading: false,
      saving: false,
      saveDialogVisible: false,
      saveForm: {
        title: '',
        destination: '',
        days: 3,
        budget: null
      },
      lastTripData: null,
      darkMode: false,
      isRecording: false,
      recognition: null,
      recognitionSupported: false,
      typingIndex: {},
      quickActions: [
        { icon: '🏛️', text: '北京3日游', message: '北京3日游' },
        { icon: '🌆', text: '上海2日游', message: '上海2日游' },
        { icon: '🐼', text: '成都4日游', message: '成都4日游' },
        { icon: '🏖️', text: '三亚5日游', message: '三亚5日游' }
      ]
    }
  },
  computed: {
    ...mapGetters(['isLoggedIn', 'getUserInfo', 'isDarkTheme']),
    userId() {
      const user = this.getUserInfo
      return user?.id || user?.userId
    }
  },
  mounted() {
    this.darkMode = this.$store.getters.isDarkTheme
    if (this.darkMode) {
      document.body.classList.add('dark-mode')
    }
    
    // 初始化粒子效果
    this.initParticles()
    
    // 初始化语音识别
    this.initSpeechRecognition()
    
    // 处理从行程详情页传来的参数
    if (this.$route.query.destination) {
      const { destination, days, budget } = this.$route.query
      const message = `${destination}${days}天`
      if (budget) {
        this.inputMessage = message + `预算${budget}元`
      } else {
        this.inputMessage = message
      }
    }
  },
  
  beforeDestroy() {
    if (this.recognition) {
      this.recognition.stop()
    }
  },
  
  methods: {
    initParticles() {
      // 简单的粒子效果模拟
      this.createParticles()
    },
    
    createParticles() {
      const container = document.getElementById('particles-js')
      if (!container) return
      
      for (let i = 0; i < 30; i++) {
        const particle = document.createElement('div')
        particle.className = 'particle'
        particle.style.left = Math.random() * 100 + '%'
        particle.style.top = Math.random() * 100 + '%'
        particle.style.width = (Math.random() * 10 + 5) + 'px'
        particle.style.height = particle.style.width
        particle.style.animationDuration = (Math.random() * 20 + 10) + 's'
        particle.style.animationDelay = Math.random() * 5 + 's'
        container.appendChild(particle)
      }
    },
    
    initSpeechRecognition() {
      if ('webkitSpeechRecognition' in window || 'SpeechRecognition' in window) {
        const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition
        this.recognition = new SpeechRecognition()
        this.recognition.continuous = true
        this.recognition.interimResults = true
        this.recognition.lang = 'zh-CN'
        
        this.recognition.onstart = () => {
          this.isRecording = true
        }
        
        this.recognition.onresult = (event) => {
          let transcript = ''
          for (let i = event.resultIndex; i < event.results.length; i++) {
            transcript += event.results[i][0].transcript
          }
          this.inputMessage = transcript
        }
        
        this.recognition.onerror = (event) => {
          if (event.error !== 'no-speech') {
            this.$message.warning(`语音识别失败: ${event.error}`)
          }
          this.isRecording = false
        }
        
        this.recognition.onend = () => {
          this.isRecording = false
        }
        
        this.recognitionSupported = true
      }
    },
    
    toggleRecording() {
      if (!this.recognitionSupported) {
        this.$message.warning('当前浏览器不支持语音识别，请使用Chrome或Edge浏览器')
        return
      }
      if (this.isRecording) {
        this.stopRecording()
      } else {
        this.startRecording()
      }
    },
    
    startRecording() {
      if (this.recognition) {
        try {
          this.recognition.start()
        } catch (error) {
          this.$message.warning('启动录音失败')
        }
      }
    },
    
    stopRecording() {
      if (this.recognition) {
        this.recognition.stop()
      }
    },
    
    async quickStart(message) {
      this.inputMessage = message
      await this.sendMessage()
    },
    
    async sendMessage() {
      if (!this.inputMessage.trim()) return
      
      const userMessage = this.inputMessage
      this.inputMessage = ''
      
      this.messages.push({
        role: 'user',
        content: userMessage,
        timestamp: new Date()
      })
      
      this.loading = true
      this.scrollToBottom()
      
      try {
        const res = await request.post('/api/ai/chat', {
          message: userMessage,
          userId: this.userId
        })
        
        // request.js拦截器已经返回res.data，所以res就是字符串或者Result.data
        let aiResponse = res
        if (typeof aiResponse !== 'string') {
          aiResponse = aiResponse?.response || aiResponse?.message || aiResponse?.data || '抱歉，我无法生成行程规划。'
        }
        
        if (!aiResponse || aiResponse.trim() === '') {
          aiResponse = '抱歉，我无法生成行程规划。'
        }
        
        this.messages.push({
          role: 'assistant',
          content: aiResponse,
          timestamp: new Date()
        })
        
        const tripData = this.extractTripData(aiResponse, userMessage)
        if (tripData) {
          this.lastTripData = tripData
          this.saveForm = {
            title: tripData.destination + '之旅',
            destination: tripData.destination,
            days: tripData.days || 3,
            budget: tripData.budget
          }
        } else {
          this.lastTripData = null
        }
        
        if (this.lastTripData) {
          this.saveDialogVisible = true
        }
        
      } catch (error) {
        console.error('发送消息失败:', error)
        this.$message.error('请求失败，请稍后重试')
        this.messages.push({
          role: 'assistant',
          content: '抱歉，服务暂时不可用，请稍后再试。',
          timestamp: new Date()
        })
      } finally {
        this.loading = false
        this.scrollToBottom()
      }
    },
    
    formatContent(content, index) {
      if (!content) return ''
      
      // 如果是新消息，添加打字效果
      if (index !== undefined && !this.typingIndex[index]) {
        this.typingIndex[index] = true
      }
      
      let html = content
      html = html.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
      html = html.replace(/\n/g, '<br>')
      html = html.replace(/(\d+[.、]|第\d+天)/g, '<span class="highlight">$1</span>')
      
      return html
    },
    
    extractTripData(content, userInput) {
      const daysMatch = userInput.match(/(\d+)\s*天/)
      const days = daysMatch ? parseInt(daysMatch[1]) : null
      
      const destinationMatch = userInput.match(/([^\s\d]+?)(?:\d+天|游|旅行|行程|旅游|游玩)/)
      let destination = destinationMatch ? destinationMatch[1] : ''
      
      const cityKeywords = ['北京', '上海', '广州', '深圳', '成都', '杭州', '西安', '三亚', '重庆', '苏州', '南京', '厦门', '丽江', '大理']
      for (const city of cityKeywords) {
        if (userInput.includes(city)) {
          destination = city
          break
        }
      }
      
      const budgetMatch = userInput.match(/(\d+)\s*元|预算\s*(\d+)/)
      const budget = budgetMatch ? parseInt(budgetMatch[1] || budgetMatch[2]) : null
      
      if (destination) {
        return {
          destination: destination,
          days: days || 3,
          budget: budget,
          content: content
        }
      }
      
      return null
    },
    
    saveTrip() {
      if (!this.saveForm.title.trim()) {
        this.$message.warning('请输入行程名称')
        return
      }
      if (!this.saveForm.destination.trim()) {
        this.$message.warning('请输入目的地')
        return
      }
      
      this.saving = true
      
      let itineraryContent = ''
      if (this.lastTripData) {
        itineraryContent = this.lastTripData.content
      } else if (this.messages.length >= 2) {
        itineraryContent = this.messages[this.messages.length - 1].content
      }
      
      // 包装成JSON格式，和TripPreview保持一致
      const itineraryData = {
        title: this.saveForm.title,
        destination: this.saveForm.destination,
        days: this.saveForm.days,
        budget: this.saveForm.budget,
        content: itineraryContent
      }
      
      request.post('/api/itinerary', {
        userId: this.userId,
        destination: this.saveForm.destination,
        days: this.saveForm.days,
        budget: this.saveForm.budget,
        itinerary: JSON.stringify(itineraryData),
        preferences: JSON.stringify({ source: 'ai_assistant' }),
        status: 'DRAFT'
      }).then(res => {
        this.$message.success('🎉 行程保存成功！已添加到"我的行程"')
        this.saveDialogVisible = false
        setTimeout(() => {
          this.$router.push('/app/itineraries')
        }, 1000)
      }).catch(err => {
        console.error('保存失败:', err)
        this.$message.error('保存失败，请稍后重试')
      }).finally(() => {
        this.saving = false
      })
    },
    
    scrollToBottom() {
      this.$nextTick(() => {
        const container = this.$refs.messagesContainer
        if (container) {
          container.scrollTop = container.scrollHeight
        }
      })
    },
    
    formatTime(timestamp) {
      const date = new Date(timestamp)
      const now = new Date()
      const diff = now - date
      
      if (diff < 60000) {
        return '刚刚'
      } else if (diff < 3600000) {
        return Math.floor(diff / 60000) + '分钟前'
      } else if (diff < 86400000) {
        return Math.floor(diff / 3600000) + '小时前'
      } else {
        return date.toLocaleDateString('zh-CN', { month: 'numeric', day: 'numeric', hour: '2-digit', minute: '2-digit' })
      }
    }
  }
}
</script>

<style scoped>
.ai-assistant-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  position: relative;
  overflow: hidden;
}

/* 粒子背景 */
.particles-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

.particle {
  position: absolute;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  animation: float-up linear infinite;
}

@keyframes float-up {
  0% {
    transform: translateY(0) rotate(0deg);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateY(-100vh) rotate(720deg);
    opacity: 0;
  }
}

/* 浮动装饰 */
.floating-decorations {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  pointer-events: none;
}

.floating-shape {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 6s ease-in-out infinite;
}

.shape-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  left: -100px;
}

.shape-2 {
  width: 200px;
  height: 200px;
  top: 50%;
  right: -50px;
  animation-delay: -2s;
}

.shape-3 {
  width: 150px;
  height: 150px;
  bottom: 100px;
  left: 10%;
  animation-delay: -4s;
}

.shape-4 {
  width: 250px;
  height: 250px;
  bottom: -100px;
  right: 20%;
  animation-delay: -1s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px) scale(1);
  }
  50% {
    transform: translateY(-30px) scale(1.05);
  }
}

.main-content {
  position: relative;
  z-index: 10;
  max-width: 1000px;
  margin: 0 auto;
  padding: 40px 20px;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* 动画 */
@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.animate-fade-in {
  animation: fadeIn 0.8s ease-out;
}

.animate-slide-up {
  animation: slideUp 0.6s ease-out forwards;
  opacity: 0;
}

/* 头部 */
.header-section {
  text-align: center;
  margin-bottom: 30px;
}

.header-avatar {
  position: relative;
  display: inline-block;
  margin-bottom: 20px;
}

.avatar-glow {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 10px 40px rgba(102, 126, 234, 0.4);
}

.avatar-icon {
  font-size: 60px;
  animation: bounce 2s ease-in-out infinite;
}

@keyframes bounce {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

.avatar-pulse-ring {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 120px;
  height: 120px;
  border-radius: 50%;
  border: 3px solid rgba(255, 255, 255, 0.3);
  animation: pulse-ring 2s ease-out infinite;
}

@keyframes pulse-ring {
  0% {
    transform: translate(-50%, -50%) scale(1);
    opacity: 1;
  }
  100% {
    transform: translate(-50%, -50%) scale(1.5);
    opacity: 0;
  }
}

.header-title {
  margin: 0 0 10px;
  font-size: 42px;
  font-weight: 800;
}

.title-gradient {
  background: linear-gradient(135deg, #fff 0%, #f0e6ff 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.header-subtitle {
  color: rgba(255, 255, 255, 0.9);
  font-size: 16px;
}

.typing-dots::after {
  content: '';
  animation: typing-dots 1.5s infinite;
}

@keyframes typing-dots {
  0%, 20% { content: ''; }
  40% { content: '.'; }
  60% { content: '..'; }
  80%, 100% { content: '...'; }
}

.header-status {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  margin-top: 15px;
  padding: 8px 20px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  border-radius: 30px;
  color: white;
}

.status-dot {
  width: 10px;
  height: 10px;
  background: #4ade80;
  border-radius: 50%;
  animation: status-pulse 2s infinite;
}

@keyframes status-pulse {
  0%, 100% {
    box-shadow: 0 0 0 0 rgba(74, 222, 128, 0.7);
  }
  50% {
    box-shadow: 0 0 0 10px rgba(74, 222, 128, 0);
  }
}

/* 快捷操作 */
.quick-actions {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 15px;
  margin-bottom: 25px;
}

.action-card {
  position: relative;
  padding: 20px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.3s ease;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.action-card:hover {
  transform: translateY(-5px);
  background: rgba(255, 255, 255, 0.25);
}

.action-hover-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, #667eea, #764ba2);
  opacity: 0;
  transition: opacity 0.3s ease;
  z-index: 1;
}

.action-card:hover .action-hover-bg {
  opacity: 1;
}

.action-icon,
.action-text {
  position: relative;
  z-index: 2;
}

.action-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.action-text {
  color: white;
  font-weight: 600;
}

/* 消息区域 */
.messages-container {
  flex: 1;
  overflow-y: auto;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 30px;
  padding: 30px;
  margin-bottom: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  max-height: 500px;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
}

.empty-icon-wrapper {
  position: relative;
  display: inline-block;
  margin-bottom: 20px;
}

.empty-icon {
  font-size: 80px;
  animation: float 3s ease-in-out infinite;
}

.empty-ring {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 120px;
  height: 120px;
  border: 2px dashed #667eea;
  border-radius: 50%;
  animation: spin 20s linear infinite;
}

@keyframes spin {
  from { transform: translate(-50%, -50%) rotate(0deg); }
  to { transform: translate(-50%, -50%) rotate(360deg); }
}

.empty-title {
  color: #333;
  margin-bottom: 10px;
  font-size: 24px;
}

.empty-desc {
  color: #666;
  font-size: 16px;
}

.messages-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.message-bubble {
  display: flex;
  gap: 15px;
  animation: slideUp 0.4s ease-out;
}

.message-bubble.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.avatar-circle {
  width: 45px;
  height: 45px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.user-avatar .avatar-circle {
  background: linear-gradient(135deg, #f093fb, #f5576c);
}

.message-content-wrapper {
  flex: 1;
  max-width: 70%;
}

.message-bubble-inner {
  padding: 18px 22px;
  border-radius: 20px;
  background: linear-gradient(135deg, #f8f9ff, #f0f4ff);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.08);
  position: relative;
}

.message-bubble.user .message-bubble-inner {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
}

.message-role {
  font-size: 12px;
  font-weight: 700;
  color: #667eea;
  margin-bottom: 8px;
}

.message-text {
  line-height: 1.7;
}

.message-text .highlight {
  color: #667eea;
  font-weight: 600;
}

.message-bubble.user .message-text .highlight {
  color: #ffd700;
}

.message-time {
  font-size: 12px;
  color: #999;
  margin-top: 8px;
  padding-left: 8px;
}

.message-bubble.user .message-time {
  text-align: right;
  padding-right: 8px;
}

/* 加载动画 */
.loading-indicator {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 15px 20px;
}

.loading-dots {
  display: flex;
  gap: 6px;
}

.loading-dots span {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea, #764ba2);
  animation: loading-bounce 1.4s ease-in-out infinite both;
}

.loading-dots span:nth-child(1) { animation-delay: -0.32s; }
.loading-dots span:nth-child(2) { animation-delay: -0.16s; }
.loading-dots span:nth-child(3) { animation-delay: 0s; }

@keyframes loading-bounce {
  0%, 80%, 100% {
    transform: scale(0.8);
    opacity: 0.5;
  }
  40% {
    transform: scale(1);
    opacity: 1;
  }
}

.loading-text {
  color: #667eea;
  font-weight: 500;
}

/* 输入区域 */
.input-container {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 25px;
  padding: 20px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
}

.input-wrapper {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.glow-input {
  flex: 1;
  padding: 15px 20px;
  border: 2px solid #e0e0e0;
  border-radius: 20px;
  font-size: 16px;
  resize: none;
  transition: all 0.3s ease;
  background: #f8f9ff;
}

.glow-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 20px rgba(102, 126, 234, 0.3);
  background: white;
}

.voice-btn {
  width: 55px;
  height: 55px;
  border: none;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.voice-btn:hover:not(:disabled) {
  transform: scale(1.1);
  box-shadow: 0 6px 25px rgba(102, 126, 234, 0.4);
}

.voice-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.voice-btn.recording {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a5a 100%);
  animation: recording-pulse 1s infinite;
}

@keyframes recording-pulse {
  0%, 100% {
    box-shadow: 0 0 0 0 rgba(255, 107, 107, 0.7);
  }
  50% {
    box-shadow: 0 0 0 20px rgba(255, 107, 107, 0);
  }
}

.voice-icon {
  font-size: 26px;
}

.recording-animation {
  display: flex;
  gap: 4px;
  align-items: center;
  height: 30px;
}

.recording-bar {
  width: 4px;
  height: 100%;
  background: white;
  border-radius: 2px;
  animation: recording-wave 0.6s ease-in-out infinite;
}

@keyframes recording-wave {
  0%, 100% {
    transform: scaleY(0.3);
  }
  50% {
    transform: scaleY(1);
  }
}

.send-btn {
  width: 55px;
  height: 55px;
  border: none;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.send-btn:hover:not(:disabled) {
  transform: scale(1.1);
  box-shadow: 0 6px 25px rgba(102, 126, 234, 0.4);
}

.send-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.send-btn.sending {
  background: linear-gradient(135deg, #a8a8a8, #888);
}

.send-icon svg {
  width: 24px;
  height: 24px;
}

.loading-spinner {
  width: 24px;
  height: 24px;
  border: 3px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.input-hint {
  margin-top: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 14px;
}

.hint-warning {
  color: #f56c6c;
}

.hint-recording {
  color: #ff6b6b;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}

.pulse-dot {
  width: 10px;
  height: 10px;
  background: #ff6b6b;
  border-radius: 50%;
  animation: status-pulse 1s infinite;
}

.hint-info {
  color: #666;
}

.input-hint a {
  color: #667eea;
  font-weight: 600;
}

/* 对话框 */
.save-dialog {
  border-radius: 20px;
}

.trip-preview {
  background: linear-gradient(135deg, #f8f9ff, #f0f4ff);
  padding: 20px;
  border-radius: 15px;
  margin-bottom: 20px;
}

.trip-preview-header {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 15px;
}

.trip-preview-icon {
  font-size: 40px;
}

.trip-preview-header h3 {
  margin: 0;
  color: #333;
}

.trip-preview-meta {
  color: #666;
  font-size: 14px;
}

.trip-preview-content {
  max-height: 200px;
  overflow-y: auto;
}
</style>
