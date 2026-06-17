<template>
  <div class="admin-settings-container">
    <el-card>
      <div slot="header">
        <span><i class="el-icon-setting"></i> 系统配置</span>
      </div>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="AI参数" name="ai">
          <el-form :model="aiConfig" label-width="150px">
            <el-form-item label="AI模型">
              <el-input v-model="aiConfig.ai_model" placeholder="输入模型名称"></el-input>
            </el-form-item>
            <el-form-item label="温度参数">
              <el-slider v-model="aiConfig.ai_temperature" :min="0" :max="1" :step="0.1" show-input></el-slider>
              <span class="config-hint">较低的值会使输出更确定性，较高的值会使输出更随机</span>
            </el-form-item>
            <el-form-item label="最大Token数">
              <el-input-number v-model="aiConfig.ai_max_tokens" :min="100" :max="8000" :step="100"></el-input-number>
              <span class="config-hint">单次请求的最大令牌数</span>
            </el-form-item>
            <el-form-item label="最大对话轮数">
              <el-input-number v-model="aiConfig.max_conversation_turns" :min="1" :max="100"></el-input-number>
              <span class="config-hint">单次对话中的最大交互轮数</span>
            </el-form-item>
            <el-form-item label="启用流式输出">
              <el-switch v-model="aiConfig.stream_enabled"></el-switch>
              <span class="config-hint">开启后AI响应将采用流式输出方式</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveAiConfig">保存AI配置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="API限制" name="api">
          <el-form :model="apiLimit" label-width="150px">
            <el-form-item label="每日调用限额">
              <el-input-number v-model="apiLimit.daily_call_limit" :min="1" :max="10000"></el-input-number>
              <span class="config-hint">每个用户每天的最大API调用次数</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveApiLimit">保存API限制</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="系统设置" name="system">
          <el-form :model="systemConfig" label-width="150px">
            <el-form-item label="允许游客访问">
              <el-switch v-model="systemConfig.allow_guest_access"></el-switch>
              <span class="config-hint">开启后未登录用户也可以使用部分功能</span>
            </el-form-item>
            <el-form-item label="系统主题">
              <el-radio-group v-model="systemConfig.theme">
                <el-radio label="light">亮色主题</el-radio>
                <el-radio label="dark">暗色主题</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveSystemConfig">保存系统设置</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import { getSystemConfigs, updateSystemConfig } from '@/api/system'

export default {
  name: 'AdminSettings',
  data() {
    return {
      activeTab: 'ai',
      aiConfig: {
        ai_model: 'deepseek-chat',
        ai_temperature: 0.7,
        ai_max_tokens: 2000,
        max_conversation_turns: 20,
        stream_enabled: true
      },
      apiLimit: {
        daily_call_limit: 100
      },
      systemConfig: {
        allow_guest_access: false,
        theme: 'light'
      }
    }
  },
  created() {
    this.loadConfigs()
  },
  methods: {
    async loadConfigs() {
      try {
        const res = await getSystemConfigs()
        if (res.code === 200) {
          const configs = res.data

          if (configs.ai_model) this.aiConfig.ai_model = configs.ai_model
          if (configs.ai_temperature) this.aiConfig.ai_temperature = parseFloat(configs.ai_temperature)
          if (configs.ai_max_tokens) this.aiConfig.ai_max_tokens = parseInt(configs.ai_max_tokens)
          if (configs.max_conversation_turns) this.aiConfig.max_conversation_turns = parseInt(configs.max_conversation_turns)
          if (configs.stream_enabled) this.aiConfig.stream_enabled = configs.stream_enabled === 'true'

          if (configs.daily_call_limit) this.apiLimit.daily_call_limit = parseInt(configs.daily_call_limit)

          if (configs.allow_guest_access) this.systemConfig.allow_guest_access = configs.allow_guest_access === 'true'
          if (configs.theme) this.systemConfig.theme = configs.theme
        }
      } catch (error) {
        this.$message.error('加载配置失败')
      }
    },
    async saveAiConfig() {
      try {
        await updateSystemConfig('ai_model', this.aiConfig.ai_model)
        await updateSystemConfig('ai_temperature', this.aiConfig.ai_temperature.toString())
        await updateSystemConfig('ai_max_tokens', this.aiConfig.ai_max_tokens.toString())
        await updateSystemConfig('max_conversation_turns', this.aiConfig.max_conversation_turns.toString())
        await updateSystemConfig('stream_enabled', this.aiConfig.stream_enabled.toString())
        this.$message.success('AI配置保存成功')
      } catch (error) {
        this.$message.error('配置保存失败')
      }
    },
    async saveApiLimit() {
      try {
        await updateSystemConfig('daily_call_limit', this.apiLimit.daily_call_limit.toString())
        this.$message.success('API限制保存成功')
      } catch (error) {
        this.$message.error('配置保存失败')
      }
    },
    async saveSystemConfig() {
      try {
        await updateSystemConfig('allow_guest_access', this.systemConfig.allow_guest_access.toString())
        await updateSystemConfig('theme', this.systemConfig.theme)
        this.$message.success('系统设置保存成功')
      } catch (error) {
        this.$message.error('配置保存失败')
      }
    }
  }
}
</script>

<style scoped>
.admin-settings-container {
  padding: 20px;
}

.config-hint {
  margin-left: 10px;
  color: #909399;
  font-size: 12px;
}
</style>