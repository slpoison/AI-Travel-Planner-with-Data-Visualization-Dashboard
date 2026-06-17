<template>
  <div class="ai-demo">
    <div class="ai-demo-header">
      <h3>AI旅游规划助手</h3>
      <span class="demo-badge">演示版</span>
    </div>

    <div class="ai-demo-content">
      <div class="chat-area" ref="chatArea">
        <div
          v-for="(message, index) in messages"
          :key="index"
          :class="['message', message.role]"
        >
          <div class="message-avatar">
            <div v-if="message.role === 'user'" class="avatar user-avatar">
              <i class="el-icon-user"></i>
            </div>
            <div v-else class="avatar ai-avatar">
              <i class="el-icon-service"></i>
            </div>
          </div>
          <div class="message-content">
            <div class="message-text" v-if="message.type === 'text'">
              {{ message.content }}
            </div>
            <div class="message-card" v-else-if="message.type === 'trip'">
              <trip-card :trip="message.tripData" :isDemo="true"></trip-card>
            </div>
          </div>
        </div>

        <div v-if="messages.length === 0" class="empty-state">
          <div class="empty-icon">
            <i class="el-icon-chat-line-round"></i>
          </div>
          <p>试试输入"帮我规划广州2天行程"</p>
        </div>
      </div>

      <div class="particle-area">
        <ai-particle :status="particleStatus" :size="150"></ai-particle>
        <div class="particle-hint">
          <span v-if="particleStatus === 'idle'">待机中</span>
          <span v-else-if="particleStatus === 'listening'">正在聆听...</span>
          <span v-else-if="particleStatus === 'thinking'">思考中...</span>
          <span v-else-if="particleStatus === 'speaking'">回复中...</span>
        </div>
      </div>
    </div>

    <div class="input-area">
      <el-input
        v-model="userInput"
        type="text"
        placeholder="描述你的旅行需求..."
        @keyup.enter="sendMessage"
        :disabled="isProcessing"
      >
        <template slot="append">
          <el-button
            :class="['voice-btn', { listening: particleStatus === 'listening' }]"
            @click="toggleVoice"
            :disabled="isProcessing"
          >
            <i :class="isListening ? 'el-icon-microphone' : 'el-icon-mic'"></i>
          </el-button>
        </template>
      </el-input>
      <el-button
        type="primary"
        @click="sendMessage"
        :loading="isProcessing"
        :disabled="!userInput.trim()"
      >
        发送
      </el-button>
    </div>

    <div class="demo-notice">
      <i class="el-icon-info"></i>
      <span>登录后可使用完整的AI规划功能，包括真实景点数据和个性化推荐</span>
    </div>
  </div>
</template>

<script>
import axios from 'axios';
import AIParticle from './AIParticle.vue';
import TripCard from './TripCard.vue';

export default {
  name: 'AIDemo',
  components: {
    AIParticle,
    TripCard
  },
  data() {
    return {
      userInput: '',
      messages: [],
      isProcessing: false,
      particleStatus: 'idle',
      isListening: false,
      recognition: null
    }
  },
  mounted() {
    this.initSpeechRecognition()
  },
  beforeDestroy() {
    if (this.recognition) {
      this.recognition.stop()
    }
  },
  methods: {
    initSpeechRecognition() {
      if ('webkitSpeechRecognition' in window || 'SpeechRecognition' in window) {
        const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition
        this.recognition = new SpeechRecognition()
        this.recognition.continuous = false
        this.recognition.interimResults = false
        this.recognition.lang = 'zh-CN'

        this.recognition.onstart = () => {
          this.isListening = true
          this.particleStatus = 'listening'
        }

        this.recognition.onresult = (event) => {
          const transcript = event.results[0][0].transcript
          this.userInput = transcript
          this.isListening = false
          this.sendMessage()
        }

        this.recognition.onerror = (event) => {
          console.error('Speech recognition error:', event.error)
          this.isListening = false
          this.particleStatus = 'idle'
        }

        this.recognition.onend = () => {
          this.isListening = false
          if (this.particleStatus === 'listening') {
            this.particleStatus = 'idle'
          }
        }
      }
    },

    toggleVoice() {
      if (!this.recognition) {
        this.$message.warning('您的浏览器不支持语音识别功能')
        return
      }

      if (this.isListening) {
        this.recognition.stop()
      } else {
        try {
          this.recognition.start()
        } catch (e) {
          console.error('Speech recognition start error:', e)
        }
      }
    },

    async sendMessage() {
      if (!this.userInput.trim() || this.isProcessing) return

      const userMessage = this.userInput.trim()
      this.messages.push({
        role: 'user',
        type: 'text',
        content: userMessage
      })

      this.userInput = ''
      this.isProcessing = true
      this.particleStatus = 'thinking'

      this.scrollToBottom()

      try {
        const response = await axios.post('/api/public/demo/chat', {
          message: userMessage
        })

        if (response.data.code === 200) {
          setTimeout(() => {
            this.particleStatus = 'speaking'

            this.messages.push({
              role: 'assistant',
              type: 'trip',
              content: '这是为您生成的演示行程：',
              tripData: response.data.data
            })

            this.scrollToBottom()

            setTimeout(() => {
              this.particleStatus = 'idle'
              this.isProcessing = false
            }, 1000)
          }, 1000)
        } else {
          throw new Error(response.data.message || '获取演示数据失败')
        }
      } catch (error) {
        console.error('Demo chat error:', error)
        this.$message.error('演示服务暂时不可用，请稍后重试')

        setTimeout(() => {
          this.messages.push({
            role: 'assistant',
            type: 'text',
            content: '抱歉，演示功能暂时不可用。登录后可以使用完整的AI规划服务。'
          })
          this.particleStatus = 'idle'
          this.isProcessing = false
          this.scrollToBottom()
        }, 1000)
      }
    },

    scrollToBottom() {
      this.$nextTick(() => {
        if (this.$refs.chatArea) {
          this.$refs.chatArea.scrollTop = this.$refs.chatArea.scrollHeight
        }
      })
    }
  }
}
</script>

<style scoped>
.ai-demo {
  background: white;
  border-radius: 12px;
  padding: 20px;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.ai-demo-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e4e7ed;
}

.ai-demo-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.demo-badge {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.ai-demo-content {
  flex: 1;
  display: flex;
  gap: 16px;
  min-height: 0;
}

.chat-area {
  flex: 1;
  overflow-y: auto;
  padding-right: 8px;
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
}

.user-avatar {
  background: #409eff;
  color: white;
}

.ai-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.message-content {
  max-width: 70%;
}

.message-text {
  background: #f5f7fa;
  padding: 10px 14px;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.5;
  color: #303133;
}

.message.user .message-text {
  background: #409eff;
  color: white;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #909399;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-state p {
  margin: 0;
  font-size: 14px;
}

.particle-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 16px;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e8f0 100%);
  border-radius: 12px;
  min-width: 180px;
}

.particle-hint {
  margin-top: 12px;
  font-size: 12px;
  color: #606266;
}

.input-area {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #e4e7ed;
}

.input-area .el-input {
  flex: 1;
}

.voice-btn {
  padding: 8px 12px;
}

.voice-btn.listening {
  background: #f56c6c;
  color: white;
  border-color: #f56c6c;
}

.demo-notice {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 12px;
  padding: 8px 12px;
  background: #fdf6ec;
  border-radius: 6px;
  font-size: 12px;
  color: #e6a23c;
}

.demo-notice i {
  font-size: 14px;
}
</style>
