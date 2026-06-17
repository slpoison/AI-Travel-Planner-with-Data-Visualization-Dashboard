<template>
  <div class="settings-container">
    <el-card>
      <div slot="header">
        <span><i class="el-icon-setting"></i> 系统设置</span>
      </div>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="主题设置" name="theme">
          <div class="theme-settings">
            <el-form label-width="120px">
              <el-form-item label="选择主题">
                <el-radio-group v-model="currentTheme" @change="handleThemeChange">
                  <el-radio label="auto">跟随系统</el-radio>
                  <el-radio label="light">亮色主题</el-radio>
                  <el-radio label="dark">暗色主题</el-radio>
                </el-radio-group>
              </el-form-item>
              <el-form-item label="主题预览">
                <div class="theme-preview">
                  <div class="preview-card" :class="{'dark': resolvedTheme === 'dark', 'auto': currentTheme === 'auto'}">
                    <i :class="resolvedTheme === 'dark' ? 'el-icon-moon' : 'el-icon-sunny'"></i>
                    <span>{{ resolvedTheme === 'light' ? '亮色' : '暗色' }}主题预览{{ currentTheme === 'auto' ? ' (跟随系统)' : '' }}</span>
                  </div>
                </div>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>

        <el-tab-pane label="清理缓存" name="cache">
          <div class="cache-settings">
            <el-form label-width="120px">
              <el-form-item label="缓存信息">
                <div class="cache-info">
                  <p>本地存储: {{ localStorageSize }} KB</p>
                  <p>会话存储: {{ sessionStorageSize }} KB</p>
                </div>
              </el-form-item>
              <el-form-item label="清理操作">
                <el-button type="warning" @click="clearCache">清空缓存</el-button>
                <el-button type="danger" @click="clearAllData">清空所有数据</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>

        <el-tab-pane label="API Key管理" name="apikey">
          <div class="apikey-settings">
            <el-alert
              title="API Key说明"
              type="info"
              :closable="false"
              show-icon
              style="margin-bottom: 20px;">
              <template slot>
                <p>您可以配置自己的百度地图 API Key，以启用地图展示功能。</p>
                <p>获取方式: 前往 <a href="https://lbsyun.baidu.com/" target="_blank">百度地图开放平台</a> 注册并创建应用获取。</p>
              </template>
            </el-alert>

            <el-form label-width="140px">
              <el-form-item label="百度地图 AK">
                <el-input
                  v-model="apiKeys.baiduMap"
                  placeholder="请输入百度地图 API Key"
                  show-password
                  style="width: 400px;">
                </el-input>
              </el-form-item>

              <el-form-item label="天气API Key">
                <el-input
                  v-model="apiKeys.weather"
                  placeholder="请输入天气API Key（可选）"
                  show-password
                  style="width: 400px;">
                </el-input>
              </el-form-item>

              <el-form-item label="大模型 API Key">
                <el-input
                  v-model="apiKeys.llm"
                  placeholder="请输入大模型API Key（可选）"
                  show-password
                  style="width: 400px;">
                </el-input>
              </el-form-item>

              <el-form-item>
                <el-button type="primary" @click="saveApiKeys">保存配置</el-button>
                <el-button @click="resetApiKeys">重置</el-button>
              </el-form-item>
            </el-form>

            <el-divider></el-divider>

            <h4>API Key使用状态</h4>
            <el-table :data="apiKeyStatus" stripe style="width: 100%">
              <el-table-column prop="name" label="服务" width="150"></el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template slot-scope="scope">
                  <el-tag :type="scope.row.configured ? 'success' : 'info'" size="small">
                    {{ scope.row.configured ? '已配置' : '未配置' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="description" label="说明"></el-table-column>
            </el-table>
          </div>
        </el-tab-pane>

        <el-tab-pane label="意见反馈" name="feedback">
          <div class="feedback-settings">
            <el-form label-width="120px">
              <el-form-item label="反馈类型">
                <el-select v-model="feedbackForm.type" placeholder="选择反馈类型">
                  <el-option label="功能建议" value="SUGGESTION"></el-option>
                  <el-option label="问题反馈" value="BUG"></el-option>
                  <el-option label="其他咨询" value="QUESTION"></el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="反馈内容">
                <el-input
                  type="textarea"
                  v-model="feedbackForm.content"
                  :rows="4"
                  placeholder="请输入您的反馈内容"
                ></el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="submitFeedback" :loading="feedbackLoading">提交反馈</el-button>
              </el-form-item>
            </el-form>

            <el-divider></el-divider>

            <h4>我的反馈记录</h4>
            <el-table :data="feedbackList" stripe style="width: 100%">
              <el-table-column prop="type" label="类型" width="100">
                <template slot-scope="scope">
                  <el-tag :type="getTypeTag(scope.row.type)" size="small">
                    {{ getTypeLabel(scope.row.type) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="content" label="内容" show-overflow-tooltip></el-table-column>
              <el-table-column prop="status" label="状态" width="100">
                <template slot-scope="scope">
                  <el-tag :type="getStatusTag(scope.row.status)" size="small">
                    {{ getStatusLabel(scope.row.status) }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="时间" width="160">
                <template slot-scope="scope">
                  {{ formatDate(scope.row.createdAt) }}
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import { getMyFeedbacks, submitFeedback as submitFeedbackApi } from '@/api/feedback';
import { getUserApiConfigs, saveApiConfig } from '@/api/apiConfig';
import { mapActions, mapState } from 'vuex';

export default {
  name: 'Settings',
  data() {
    return {
      activeTab: 'theme',
      currentTheme: 'light',
      cacheInfo: {
        localStorage: 0,
        sessionStorage: 0
      },
      apiKeys: {
        baiduMap: '',
        weather: '',
        llm: ''
      },
      feedbackForm: {
        type: 'SUGGESTION',
        content: ''
      },
      feedbackLoading: false,
      feedbackList: []
    }
  },
  computed: {
    ...mapState(['theme']),
    resolvedTheme() {
      if (this.currentTheme === 'auto') {
        return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light'
      }
      return this.currentTheme
    },
    localStorageSize() {
      let size = 0
      for (let key in localStorage) {
        if (localStorage.hasOwnProperty(key)) {
          size += localStorage[key].length * 2
        }
      }
      return (size / 1024).toFixed(2)
    },
    sessionStorageSize() {
      let size = 0
      for (let key in sessionStorage) {
        if (sessionStorage.hasOwnProperty(key)) {
          size += sessionStorage[key].length * 2
        }
      }
      return (size / 1024).toFixed(2)
    },
    apiKeyStatus() {
      return [
        { name: '百度地图', configured: !!this.apiKeys.baiduMap, description: '用于地图展示和位置服务' },
        { name: '天气API', configured: !!this.apiKeys.weather, description: '用于获取天气预报数据' },
        { name: '大模型API', configured: !!this.apiKeys.llm, description: '用于AI对话和行程规划' }
      ]
    }
  },
  watch: {
    resolvedTheme: {
      handler(newTheme) {
        if (newTheme === 'dark') {
          document.documentElement.classList.add('dark-theme')
          document.documentElement.classList.remove('light-theme')
        } else {
          document.documentElement.classList.add('light-theme')
          document.documentElement.classList.remove('dark-theme')
        }
      },
      immediate: true
    }
  },
  created() {
    this.currentTheme = this.theme
    this.loadApiKeys()
    this.loadMyFeedbacks()
  },
  methods: {
    ...mapActions(['setTheme']),
    handleThemeChange(theme) {
      this.setTheme(theme)
      
      // 立即应用主题
      if (theme === 'dark') {
        document.documentElement.classList.add('dark-theme')
        document.documentElement.classList.remove('light-theme')
      } else {
        document.documentElement.classList.add('light-theme')
        document.documentElement.classList.remove('dark-theme')
      }
      
      const messages = {
        auto: '已切换为跟随系统主题',
        light: '已切换为亮色主题',
        dark: '已切换为暗色主题'
      }
      this.$message.success(messages[theme] || '主题已切换')
    },
    clearCache() {
      this.$confirm('确定要清空缓存吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        sessionStorage.clear()
        this.$message.success('缓存已清空')
      })
    },
    clearAllData() {
      this.$confirm('确定要清空所有数据吗?这将退出登录。', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.clear()
        sessionStorage.clear()
        this.$store.dispatch('logout')
        this.$message.success('所有数据已清空')
        this.$router.push('/login')
      })
    },
    async loadApiKeys() {
      // 先从localStorage加载
      const stored = localStorage.getItem('apiKeys')
      if (stored) {
        try {
          this.apiKeys = JSON.parse(stored)
        } catch (e) {
          console.error('Failed to parse stored API keys')
        }
      }
      
      // 尝试从后端加载
      try {
        const configs = await getUserApiConfigs()
        if (configs && configs.length > 0) {
          configs.forEach(config => {
            if (config.apiKeyName === 'BAIDU_MAP' || config.apiKeyName === 'BAIDU') {
              this.apiKeys.baiduMap = config.apiKey
            } else if (config.apiKeyName === 'WEATHER') {
              this.apiKeys.weather = config.apiKey
            } else if (config.apiKeyName === 'LLM' || config.apiKeyName === 'DEEPSEEK') {
              this.apiKeys.llm = config.apiKey
            }
          })
          // 保存到localStorage
          localStorage.setItem('apiKeys', JSON.stringify(this.apiKeys))
          // 应用到系统
          this.applyApiKeys()
        }
      } catch (e) {
        console.log('从后端加载API配置失败，使用本地配置')
      }
    },
    applyApiKeys() {
      // 将API Key应用到localStorage，供系统其他部分使用
      localStorage.setItem('baiduMapAk', this.apiKeys.baiduMap || '')
      localStorage.setItem('weatherApiKey', this.apiKeys.weather || '')
      localStorage.setItem('llmApiKey', this.apiKeys.llm || '')
      
      // 标记已配置
      localStorage.setItem('apiConfigured', 'true')
    },
    async saveApiKeys() {
      try {
        // 保存到localStorage
        localStorage.setItem('apiKeys', JSON.stringify(this.apiKeys))
        
        // 保存到后端数据库
        const configs = []
        if (this.apiKeys.baiduMap) {
          configs.push({
            apiKeyName: 'BAIDU_MAP',
            apiKey: this.apiKeys.baiduMap,
            isEnabled: 1
          })
        }
        if (this.apiKeys.weather) {
          configs.push({
            apiKeyName: 'WEATHER',
            apiKey: this.apiKeys.weather,
            isEnabled: 1
          })
        }
        if (this.apiKeys.llm) {
          configs.push({
            apiKeyName: 'LLM',
            apiKey: this.apiKeys.llm,
            isEnabled: 1
          })
        }
        
        // 逐个保存到后端
        for (const config of configs) {
          await saveApiConfig(config)
        }
        
        // 应用到系统
        this.applyApiKeys()
        
        this.$message.success('API Key配置已保存并应用到系统')
      } catch (error) {
        console.error('保存API配置失败:', error)
        this.$message.error('保存失败，请稍后重试')
      }
    },
    resetApiKeys() {
      this.$confirm('确定要重置所有API Key吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.apiKeys = {
          baiduMap: '',
          weather: '',
          llm: ''
        }
        localStorage.removeItem('apiKeys')
        localStorage.removeItem('baiduMapAk')
        localStorage.removeItem('weatherApiKey')
        localStorage.removeItem('llmApiKey')
        localStorage.removeItem('apiConfigured')
        this.$message.success('API Key已重置')
      })
    },
    async submitFeedback() {
      if (!this.feedbackForm.content) {
        this.$message.error('请输入反馈内容')
        return
      }

      this.feedbackLoading = true
      try {
        await submitFeedbackApi(this.feedbackForm)
        this.$message.success('反馈提交成功')
        this.feedbackForm.content = ''
        this.loadMyFeedbacks()
      } catch (error) {
        this.$message.error('反馈提交失败')
      } finally {
        this.feedbackLoading = false
      }
    },
    async loadMyFeedbacks() {
      try {
        const res = await getMyFeedbacks()
        if (res.code === 200) {
          this.feedbackList = res.data
        }
      } catch (error) {
        console.error('加载反馈列表失败', error)
      }
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    },
    getTypeLabel(type) {
      const map = {
        'SUGGESTION': '建议',
        'BUG': '问题',
        'QUESTION': '咨询'
      }
      return map[type] || type
    },
    getTypeTag(type) {
      const map = {
        'SUGGESTION': 'success',
        'BUG': 'danger',
        'QUESTION': 'info'
      }
      return map[type] || 'info'
    },
    getStatusLabel(status) {
      const map = {
        'PENDING': '待处理',
        'PROCESSED': '已处理',
        'REJECTED': '已拒绝'
      }
      return map[status] || status
    },
    getStatusTag(status) {
      const map = {
        'PENDING': 'warning',
        'PROCESSED': 'success',
        'REJECTED': 'info'
      }
      return map[status] || 'info'
    }
  }
}
</script>

<style scoped>
.settings-container {
  padding: 20px;
}

.theme-settings,
.cache-settings,
.apikey-settings,
.feedback-settings {
  padding: 20px;
}

.theme-preview {
  margin-top: 10px;
}

.preview-card {
  padding: 20px;
  border-radius: 8px;
  background: #f5f7fa;
  color: #606266;
  display: inline-block;
}

.preview-card.dark {
  background: #2d2d2d;
  color: #e0e0e0;
}

.preview-card i {
  margin-right: 8px;
  font-size: 20px;
}

.cache-info {
  background: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
}

.cache-info p {
  margin: 5px 0;
}
</style>