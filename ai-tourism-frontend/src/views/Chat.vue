<template>
  <div class="chat-container">
    <el-card class="chat-card">
      <!-- 聊天记录区域 -->
      <div class="chat-messages" ref="messageContainer">
        <div 
          v-for="(msg, index) in messages" 
          :key="index"
          :class="['message', msg.role]"
        >
          <div class="message-avatar">
            <i :class="msg.role === 'user' ? 'el-icon-user' : 'el-icon-s-promotion'"></i>
          </div>
          <div class="message-content">
            <div class="message-text">{{ msg.content }}</div>
            <div class="message-time">{{ msg.time }}</div>
          </div>
        </div>
        
        <!-- 加载状态 -->
        <div v-if="loading" class="message ai">
          <div class="message-avatar">
            <i class="el-icon-s-promotion"></i>
          </div>
          <div class="message-content">
            <div class="message-text">
              <i class="el-icon-loading"></i> AI正在思考中...
            </div>
          </div>
        </div>
        
        <!-- 保存行程按钮 -->
        <div v-if="messages.length > 0 && messages[messages.length - 1].role === 'ai'" class="save-itinerary">
          <el-button 
            type="success" 
            size="small"
            :loading="saving"
            @click="saveCurrentItinerary"
          >
            <i class="el-icon-save"></i> 保存行程
          </el-button>
        </div>
      </div>
      
      <!-- 输入区域 -->
      <div class="chat-input">
        <el-input
          v-model="inputMessage"
          type="textarea"
          :rows="3"
          placeholder="请输入您的旅行需求，例如：我想去广州玩3天，预算2000，喜欢美食和历史文化"
          @keyup.ctrl.enter.native="sendMessage"
        />
        
        <div class="input-actions">
          <el-button size="small" @click="clearChat">
            <i class="el-icon-delete"></i> 清空对话
          </el-button>
          
          <el-button 
            type="primary" 
            size="small"
            :loading="loading"
            :disabled="!inputMessage.trim()"
            @click="sendMessage"
          >
            <i class="el-icon-position"></i> 发送 (Ctrl+Enter)
          </el-button>
        </div>
      </div>
    </el-card>
    
    <!-- 快速提示 -->
    <el-card class="tips-card">
      <div slot="header">
        <span><i class="el-icon-lightbulb"></i> 使用提示</span>
      </div>
      <div class="tips-content">
        <p>💡 您可以这样提问：</p>
        <ul>
          <li @click="fillQuestion('我想去北京玩3天，预算3000元')">我想去北京玩3天，预算3000元</li>
          <li @click="fillQuestion('推荐一个适合情侣的周末短途旅行')">推荐一个适合情侣的周末短途旅行</li>
          <li @click="fillQuestion('帮我规划一个家庭亲子游行程')">帮我规划一个家庭亲子游行程</li>
          <li @click="fillQuestion('第二天能不能加一个博物馆？')">第二天能不能加一个博物馆？</li>
        </ul>
        
        <el-divider></el-divider>
        
        <div class="quick-links">
          <p>🔗 快捷入口：</p>
          <el-button size="small" type="primary" plain @click="$router.push('/app/itineraries')">
            <i class="el-icon-s-order"></i> 查看我的行程
          </el-button>
          <el-button size="small" type="success" plain @click="$router.push('/app/dashboard')">
            <i class="el-icon-data-analysis"></i> 数据看板
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { chat, generateItinerary } from '@/api/ai';
import { createItinerary } from '@/api/itinerary';
import { mapMutations, mapState } from 'vuex';

export default {
  name: 'Chat',
  data() {
    return {
      inputMessage: '',
      loading: false,
      messages: [],
      saving: false
    }
  },
  computed: {
    ...mapState(['chatHistory'])
  },
  mounted() {
    // 恢复历史消息
    if (this.chatHistory.length > 0) {
      this.messages = [...this.chatHistory]
      this.$nextTick(() => {
        this.scrollToBottom()
      })
    }
  },
  methods: {
    ...mapMutations(['ADD_CHAT_MESSAGE']),
    
    async sendMessage() {
      if (!this.inputMessage.trim() || this.loading) return
      
      const userMessage = {
        role: 'user',
        content: this.inputMessage.trim(),
        time: this.formatTime(new Date())
      }
      
      // 添加用户消息
      this.messages.push(userMessage)
      this.ADD_CHAT_MESSAGE(userMessage)
      this.inputMessage = ''
      
      this.$nextTick(() => {
        this.scrollToBottom()
      })
      
      // 调用AI行程生成接口
      try {
        this.loading = true
        
        const response = await generateItinerary({
          message: userMessage.content
        })
        
        // 解析响应
        let aiContent = ''
        if (response.data && response.data.itinerary) {
          aiContent = this.formatItineraryResponse(response.data)
          // 保存行程数据用于后续保存
          this.lastItineraryData = {
            destination: response.data.destination,
            days: response.data.days,
            budget: this.extractBudget(userMessage.content),
            itinerary: response.data.itinerary,
            weather: response.data.weather
          }
        } else {
          aiContent = response.data || response || '很抱歉，暂时无法生成行程，请稍后重试'
        }
        
        const aiMessage = {
          role: 'ai',
          content: aiContent,
          rawData: response.data,
          time: this.formatTime(new Date())
        }
        
        this.messages.push(aiMessage)
        this.ADD_CHAT_MESSAGE(aiMessage)
        
        this.$nextTick(() => {
          this.scrollToBottom()
        })
      } catch (error) {
        console.error('AI对话失败:', error)
        // 如果行程生成失败，尝试使用普通聊天接口
        try {
          const response = await chat({
            message: userMessage.content
          })
          const aiMessage = {
            role: 'ai',
            content: response,
            time: this.formatTime(new Date())
          }
          this.messages.push(aiMessage)
          this.ADD_CHAT_MESSAGE(aiMessage)
          this.$nextTick(() => {
            this.scrollToBottom()
          })
        } catch (e) {
          this.$message.error('AI服务暂时不可用，请稍后重试')
        }
      } finally {
        this.loading = false
      }
    },
    
    clearChat() {
      this.$confirm('确定要清空对话记录吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.messages = []
        this.$message.success('已清空对话')
      })
    },
    
    fillQuestion(question) {
      this.inputMessage = question
      // 聚焦到输入框
      this.$nextTick(() => {
        const textarea = this.$el.querySelector('textarea')
        if (textarea) {
          textarea.focus()
        }
      })
    },
    
    scrollToBottom() {
      const container = this.$refs.messageContainer
      if (container) {
        container.scrollTop = container.scrollHeight
      }
    },
    
    formatTime(date) {
      const hours = date.getHours().toString().padStart(2, '0')
      const minutes = date.getMinutes().toString().padStart(2, '0')
      return `${hours}:${minutes}`
    },
    
    async saveCurrentItinerary() {
      if (this.saving) return
      
      const aiMessage = this.messages[this.messages.length - 1]
      if (!aiMessage || aiMessage.role !== 'ai') {
        this.$message.warning('没有可保存的行程')
        return
      }
      
      this.saving = true
      
      try {
        // 从对话历史中提取行程信息
        const itineraryData = {
          destination: this.extractDestination(aiMessage.content),
          days: this.extractDays(aiMessage.content),
          budget: this.extractBudget(aiMessage.content),
          content: aiMessage.content,
          status: 'DRAFT'
        }
        
        const response = await createItinerary(itineraryData)
        
        if (response.code === 200) {
          this.$message.success('行程保存成功！')
          // 清空对话，准备下一次创建
          this.messages = []
        } else {
          this.$message.error('保存失败：' + response.message)
        }
      } catch (error) {
        console.error('保存行程失败:', error)
        this.$message.error('保存行程失败，请稍后重试')
      } finally {
        this.saving = false
      }
    },
    
    extractDestination(content) {
      // 简单提取目的地，实际可以用更复杂的正则
      const matches = content.match(/(?:去|到|前往)?([\u4e00-\u9fa5]{2,8})(?:玩|旅游|旅行)/)
      return matches ? matches[1] : '未知目的地'
    },
    
    extractDays(content) {
      const matches = content.match(/(\d+)\s*天/)
      return matches ? parseInt(matches[1]) : 3
    },
    
    extractBudget(content) {
      const matches = content.match(/预算\s*[￥¥]\s*(\d+)/)
      return matches ? parseInt(matches[1]) : 2000
    }
  }
}
</script>

<style scoped>
.chat-container {
  display: flex;
  gap: 20px;
  height: calc(100vh - 140px);
}

.chat-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  margin-bottom: 20px;
}

.message {
  display: flex;
  margin-bottom: 20px;
  animation: fadeIn 0.3s ease-in;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #409EFF;
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.message.ai .message-avatar {
  background-color: #67C23A;
}

.message-content {
  max-width: 70%;
  margin: 0 15px;
}

.message.user .message-content {
  text-align: right;
}

.message-text {
  background-color: #f0f2f5;
  padding: 12px 16px;
  border-radius: 8px;
  line-height: 1.6;
  word-wrap: break-word;
  white-space: pre-wrap;
}

.message.user .message-text {
  background-color: #409EFF;
  color: white;
}

.message-time {
  font-size: 12px;
  color: #999;
  margin-top: 5px;
}

.chat-input {
  border-top: 1px solid #e6e6e6;
  padding-top: 20px;
}

.input-actions {
  display: flex;
  justify-content: space-between;
  margin-top: 10px;
}

.tips-card {
  width: 300px;
  flex-shrink: 0;
}

.tips-content p {
  margin-bottom: 10px;
  font-weight: bold;
  color: #333;
}

.tips-content ul {
  list-style: none;
  padding: 0;
}

.tips-content li {
  padding: 8px 12px;
  margin-bottom: 8px;
  background-color: #f5f7fa;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
}

.tips-content li:hover {
  background-color: #e6f7ff;
  color: #409EFF;
}

.quick-links {
  margin-top: 15px;
}

.quick-links p {
  margin-bottom: 10px;
  font-weight: bold;
  color: #333;
}

.quick-links .el-button {
  width: 100%;
  margin-bottom: 8px;
}

.tips-content li:hover {
  background-color: #e6f7ff;
  color: #409EFF;
  transition: all 0.3s;
}

.save-itinerary {
  display: flex;
  justify-content: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px dashed #e6e6e6;
}
</style>
