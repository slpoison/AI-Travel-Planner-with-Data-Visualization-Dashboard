<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <!-- 用户信息卡片 -->
      <el-col :span="8">
        <el-card>
          <div slot="header">
            <span><i class="el-icon-user"></i> 个人信息</span>
          </div>

          <div class="user-info">
            <div class="avatar">
              <i class="el-icon-user-solid"></i>
            </div>

            <h3>{{ displayUsername }}</h3>
            <p class="role-tag">
              <el-tag size="small" type="success">{{ currentUser ? (currentUser.role || '普通用户') : '游客' }}</el-tag>
            </p>

            <el-divider></el-divider>

            <div class="info-item">
              <span class="label">用户ID：</span>
              <span class="value">{{ currentUser ? currentUser.userId : '-' }}</span>
            </div>

            <div class="info-item">
              <span class="label">注册时间：</span>
              <span class="value">{{ formatDate(currentUser ? currentUser.createdAt : null) }}</span>
            </div>

            <el-divider></el-divider>

            <div class="action-buttons">
              <el-button type="primary" size="small" @click="showEditNameDialog">
                <i class="el-icon-edit"></i> 修改昵称
              </el-button>
              <el-button type="warning" size="small" @click="showChangePasswordDialog">
                <i class="el-icon-key"></i> 修改密码
              </el-button>
              <el-button type="danger" size="small" @click="handleDeleteAccount">
                <i class="el-icon-delete"></i> 注销账号
              </el-button>
            </div>
          </div>
        </el-card>
      </el-col>

      <!-- 统计信息 -->
      <el-col :span="16">
        <el-card>
          <div slot="header">
            <span><i class="el-icon-s-data"></i> 数据统计</span>
          </div>

          <el-row :gutter="20">
            <el-col :span="8">
              <div class="stat-card">
                <div class="stat-icon" style="background-color: #409EFF;">
                  <i class="el-icon-s-order"></i>
                </div>
                <div class="stat-content">
                  <div class="stat-value">{{ stats.itineraryCount }}</div>
                  <div class="stat-label">行程总数</div>
                </div>
              </div>
            </el-col>

            <el-col :span="8">
              <div class="stat-card">
                <div class="stat-icon" style="background-color: #67C23A;">
                  <i class="el-icon-chat-dot-round"></i>
                </div>
                <div class="stat-content">
                  <div class="stat-value">{{ stats.chatCount }}</div>
                  <div class="stat-label">对话次数</div>
                </div>
              </div>
            </el-col>

            <el-col :span="8">
              <div class="stat-card">
                <div class="stat-icon" style="background-color: #E6A23C;">
                  <i class="el-icon-star-on"></i>
                </div>
                <div class="stat-content">
                  <div class="stat-value">{{ stats.favoriteCount }}</div>
                  <div class="stat-label">收藏数量</div>
                </div>
              </div>
            </el-col>
          </el-row>

          <el-divider></el-divider>

          <div class="quick-actions">
            <h4>快捷操作</h4>
            <el-button type="primary" style="width: 100%; margin-bottom: 10px;" @click="$router.push('/chat')">
              <i class="el-icon-chat-dot-round"></i> AI对话规划
            </el-button>
            <el-button type="success" style="width: 100%; margin-bottom: 10px;" @click="$router.push('/app/itineraries')">
              <i class="el-icon-s-order"></i> 查看行程
            </el-button>
            <el-button type="warning" style="width: 100%;" @click="$router.push('/app/dashboard')">
              <i class="el-icon-data-analysis"></i> 数据看板
            </el-button>
          </div>
        </el-card>

        <!-- API配置 -->
        <el-card style="margin-top: 20px;">
          <div slot="header">
            <span><i class="el-icon-setting"></i> API配置</span>
            <el-button size="small" type="primary" @click="showAddDialog">
              <i class="el-icon-plus"></i> 添加API
            </el-button>
          </div>

          <el-alert title="💡 如何配置API？" type="info" :closable="false" show-icon>
            <div slot="default" style="line-height: 1.8;">
              <p><strong>支持的API类型：</strong></p>
              <ul style="margin-left: 20px;">
                <li><strong>AI对话API</strong>：DeepSeek、OpenAI、Claude、通义千问等任意大模型API</li>
                <li><strong>地图服务API</strong>：高德、百度、腾讯、Google Maps、Mapbox等任意地图API</li>
                <li><strong>天气服务API</strong>：和风天气、OpenWeather、AccuWeather等任意天气API</li>
                <li><strong>其他API</strong>：任何您需要的第三方服务API</li>
              </ul>

              <p style="margin-top: 10px;"><strong>配置步骤：</strong></p>
              <ol style="margin-left: 20px;">
                <li>点击右上角“添加API”按钮</li>
                <li>选择或输入API名称（如：DEEPSEEK、AMAP、OPENAI等）</li>
                <li>填入您的API Key（从对应平台获取）</li>
                <li>可选：填写API Secret和自定义API地址</li>
                <li>点击保存，系统会自动应用配置</li>
              </ol>

              <p style="margin-top: 10px;"><strong>💡 提示：</strong></p>
              <ul style="margin-left: 20px;">
                <li>API Key请妥善保管，不要泄露给他人</li>
                <li>可以配置多个相同类型的API，通过开关控制使用哪个</li>
                <li>系统会优先使用您配置的个人API，未配置时使用系统默认API</li>
                <li>国内外API均可使用，不受地域限制</li>
              </ul>
            </div>
          </el-alert>

          <!-- API配置列表 -->
          <div v-loading="apiLoading" style="margin-top: 20px;">
            <el-empty v-if="!apiLoading && apiConfigs.length === 0" description="暂无API配置，点击右上角添加" />

            <el-table v-else :data="apiConfigs" stripe>
              <el-table-column prop="apiKeyName" label="API类型" width="120">
                <template slot-scope="scope">
                  <el-tag size="mini" type="info">{{ getApiCategory(scope.row.apiKeyName) }}</el-tag>
                </template>
              </el-table-column>

              <el-table-column prop="apiKeyName" label="API名称" width="130">
                <template slot-scope="scope">
                  <el-tag :type="getApiTypeColor(scope.row.apiKeyName)">
                    {{ getApiDisplayName(scope.row.apiKeyName) }}
                  </el-tag>
                </template>
              </el-table-column>

              <el-table-column prop="apiKey" label="Key" min-width="180">
                <template slot-scope="scope">
                  <span class="api-key">{{ scope.row.apiKey ? scope.row.apiKey.substring(0, 12) + '...' : '' }}</span>
                </template>
              </el-table-column>

              <el-table-column label="状态" width="100">
                <template slot-scope="scope">
                  <el-switch v-model="scope.row.isEnabled" :active-value="1" :inactive-value="0"
                    @change="handleToggle(scope.row)"></el-switch>
                </template>
              </el-table-column>

              <el-table-column label="操作" width="150">
                <template slot-scope="scope">
                  <el-button size="mini" type="primary" @click="editConfig(scope.row)">编辑</el-button>
                  <el-button size="mini" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-card>

        <!-- 最近行程 -->
        <el-card style="margin-top: 20px;">
          <div slot="header">
            <span><i class="el-icon-time"></i> 最近行程</span>
            <el-button size="small" type="text" @click="$router.push('/itineraries')">
              查看全部
            </el-button>
          </div>

          <el-timeline v-if="recentItineraries.length > 0">
            <el-timeline-item v-for="item in recentItineraries" :key="item.id" :timestamp="formatDate(item.createdAt)"
              placement="top">
              <el-card>
                <h4>{{ item.destination }}</h4>
                <p>{{ item.days }}天 · 预算¥{{ item.budget }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>

          <el-empty v-else description="暂无行程记录" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 修改昵称对话框 -->
    <el-dialog title="修改昵称" :visible.sync="editNameVisible" width="400px">
      <el-form :model="editNameForm" label-width="80px">
        <el-form-item label="新昵称" required>
          <el-input v-model="editNameForm.username" placeholder="请输入新昵称" maxlength="20" />
        </el-form-item>
      </el-form>

      <span slot="footer" class="dialog-footer">
        <el-button @click="editNameVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEditName">确定</el-button>
      </span>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog title="修改密码" :visible.sync="changePasswordVisible" width="400px">
      <el-form :model="changePasswordForm" label-width="100px">
        <el-form-item label="旧密码" required>
          <el-input v-model="changePasswordForm.oldPassword" type="password" placeholder="请输入旧密码" show-password />
        </el-form-item>
        <el-form-item label="新密码" required>
          <el-input v-model="changePasswordForm.newPassword" type="password" placeholder="请输入新密码（至少6位）" show-password />
        </el-form-item>
        <el-form-item label="确认密码" required>
          <el-input v-model="changePasswordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
        </el-form-item>
      </el-form>

      <span slot="footer" class="dialog-footer">
        <el-button @click="changePasswordVisible = false">取消</el-button>
        <el-button type="primary" @click="handleChangePassword">确定</el-button>
      </span>
    </el-dialog>

    <!-- API配置对话框 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px" @close="resetForm">
      <el-form :model="apiForm" label-width="120px">
        <el-form-item label="API类型" required>
          <el-select v-model="apiForm.apiKeyName" placeholder="选择API类型" style="width: 100%;"
            @change="handleApiTypeChange">
            <el-option-group label="AI大模型">
              <el-option label="DeepSeek" value="DEEPSEEK"></el-option>
              <el-option label="MiniMax" value="MINIMAX"></el-option>
              <el-option label="OpenAI" value="OPENAI"></el-option>
              <el-option label="Claude" value="CLAUDE"></el-option>
              <el-option label="通义千问" value="QWEN"></el-option>
              <el-option label="智谱AI" value="ZHIPU"></el-option>
              <el-option label="百度文心" value="ERNIE"></el-option>
              <el-option label="讯飞星火" value="SPARK"></el-option>
              <el-option label="Kimi" value="KIMI"></el-option>
            </el-option-group>
            <el-option-group label="地图服务">
              <el-option label="高德地图" value="AMAP"></el-option>
              <el-option label="百度地图" value="BAIDU"></el-option>
              <el-option label="Google Maps" value="GOOGLE_MAPS"></el-option>
              <el-option label="Mapbox" value="MAPBOX"></el-option>
            </el-option-group>
            <el-option-group label="天气服务">
              <el-option label="和风天气" value="QWEATHER"></el-option>
              <el-option label="OpenWeather" value="OPENWEATHER"></el-option>
            </el-option-group>
            <el-option-group label="其他服务">
              <el-option label="自定义API" value="CUSTOM"></el-option>
            </el-option-group>
          </el-select>
        </el-form-item>

        <el-form-item label="API Key" required>
          <el-input v-model="apiForm.apiKey" type="password" placeholder="请输入您的API Key" show-password />
        </el-form-item>

        <el-form-item v-if="showSecretField" label="API Secret">
          <el-input v-model="apiForm.apiSecret" type="password" placeholder="可选，某些API需要Secret" show-password />
        </el-form-item>

        <el-form-item v-if="showUrlField" label="API地址">
          <el-input v-model="apiForm.apiUrl" placeholder="可选，自定义API地址（留空使用默认）" />
        </el-form-item>

        <el-form-item label="启用状态">
          <el-switch v-model="apiForm.isEnabled" :active-value="1" :inactive-value="0"></el-switch>
          <span style="margin-left: 10px;">{{ apiForm.isEnabled === 1 ? '已启用' : '已禁用' }}</span>
        </el-form-item>
      </el-form>

      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { deleteApiConfig, getUserApiConfigs, saveApiConfig, toggleApiConfig } from '@/api/apiConfig';
import { getItineraries } from '@/api/itinerary';
import { mapGetters } from 'vuex';

export default {
  name: 'Profile',
  data() {
    return {
      stats: {
        itineraryCount: 0,
        chatCount: 0,
        favoriteCount: 0
      },
      recentItineraries: [],
      apiLoading: false,
      apiConfigs: [],
      dialogVisible: false,
      dialogTitle: '添加API配置',
      isEdit: false,
      apiForm: {
        id: null,
        apiKeyName: '',
        apiKey: '',
        apiSecret: '',
        apiUrl: '',
        isEnabled: 1
      },
      editNameVisible: false,
      editNameForm: {
        username: ''
      },
      changePasswordVisible: false,
      changePasswordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
    }
  },
  computed: {
    ...mapGetters(['currentUser']),

    displayUsername() {
      return this.currentUser ? this.currentUser.username : '游客'
    },

    showSecretField() {
      const name = this.apiForm.apiKeyName
      return ['AMAP', 'BAIDU', 'QWEATHER', 'OPENWEATHER', 'DEEPSEEK', 'MINIMAX', 'ZHIPU', 'ERNIE', 'SPARK'].includes(name)
    },

    showUrlField() {
      const name = this.apiForm.apiKeyName
      return ['OPENAI', 'CLAUDE', 'QWEN', 'KIMI', 'CUSTOM'].includes(name)
    }
  },
  mounted() {
    this.loadStats()
    this.loadApiConfigs()
  },
  methods: {
    async loadStats() {
      try {
        // 加载行程统计
        const result = await getItineraries({ page: 1, size: 5 })
        this.stats.itineraryCount = result.total || 0
        this.recentItineraries = result.records || []

        // TODO: 从后端获取真实的统计数据
        this.stats.chatCount = Math.floor(Math.random() * 50) + 10
        this.stats.favoriteCount = Math.floor(Math.random() * 20)
      } catch (error) {
        console.error('加载统计数据失败:', error)
      }
    },

    formatDate(dateStr) {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hours = String(date.getHours()).padStart(2, '0')
      const minutes = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day} ${hours}:${minutes}`
    },

    // API配置相关方法
    async loadApiConfigs() {
      this.apiLoading = true
      try {
        const res = await getUserApiConfigs()
        if (res.code === 200) {
          this.apiConfigs = res.data || []
          // 检查是否已配置API
          const hasConfigured = this.apiConfigs.some(config => config.isEnabled === 1)
          localStorage.setItem('apiConfigured', hasConfigured ? 'true' : 'false')
        }
      } catch (error) {
        console.error('加载API配置失败:', error)
      } finally {
        this.apiLoading = false
      }
    },

    showAddDialog() {
      this.dialogTitle = '添加API配置'
      this.isEdit = false
      this.apiForm = {
        id: null,
        apiKeyName: '',
        apiKey: '',
        apiSecret: '',
        apiUrl: '',
        isEnabled: 1
      }
      this.dialogVisible = true
    },

    editConfig(row) {
      this.dialogTitle = '编辑API配置'
      this.isEdit = true
      this.apiForm = {
        id: row.id,
        apiKeyName: row.apiKeyName,
        apiKey: '', // 不显示完整Key
        apiSecret: row.apiSecret || '',
        apiUrl: row.apiUrl || '',
        isEnabled: row.isEnabled
      }
      this.dialogVisible = true
    },

    async handleSubmit() {
      if (!this.apiForm.apiKeyName || !this.apiForm.apiKey) {
        this.$message.warning('请填写API名称和API Key')
        return
      }

      try {
        await saveApiConfig(this.apiForm)
        this.$message.success(this.isEdit ? '更新成功' : '添加成功')
        this.dialogVisible = false
        this.loadApiConfigs()

        // 如果配置成功，设置标志并提示用户
        if (this.apiForm.isEnabled === 1) {
          localStorage.setItem('apiConfigured', 'true')
          this.$notify({
            title: '🎉 配置完成',
            message: 'API配置成功！现在可以开始使用AI对话功能了',
            type: 'success',
            duration: 3000
          })

          // 延迟跳转到AI对话页面
          setTimeout(() => {
            this.$router.push('/chat')
          }, 2000)
        }
      } catch (error) {
        this.$message.error('操作失败: ' + error.message)
      }
    },

    async handleDelete(id) {
      this.$confirm('确定要删除此API配置吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await deleteApiConfig(id)
          this.$message.success('删除成功')
          this.loadApiConfigs()
        } catch (error) {
          this.$message.error('删除失败: ' + error.message)
        }
      })
    },

    async handleToggle(row) {
      try {
        await toggleApiConfig(row.id, row.isEnabled)
        this.$message.success(row.isEnabled === 1 ? '已启用' : '已禁用')
      } catch (error) {
        this.$message.error('操作失败: ' + error.message)
        // 恢复状态
        row.isEnabled = row.isEnabled === 1 ? 0 : 1
      }
    },

    getApiDisplayName(name) {
      const names = {
        'DEEPSEEK': 'DeepSeek',
        'MINIMAX': 'MiniMax',
        'OPENAI': 'OpenAI',
        'CLAUDE': 'Claude',
        'QWEN': '通义千问',
        'ZHIPU': '智谱AI',
        'ERNIE': '文心一言',
        'SPARK': '讯飞星火',
        'KIMI': 'Kimi',
        'AMAP': '高德地图',
        'BAIDU': '百度地图',
        'GOOGLE_MAPS': 'Google Maps',
        'MAPBOX': 'Mapbox',
        'QWEATHER': '和风天气',
        'OPENWEATHER': 'OpenWeather',
        'CUSTOM': '自定义'
      }
      return names[name] || name
    },

    getApiTypeColor(name) {
      const colors = {
        'DEEPSEEK': 'primary',
        'MINIMAX': 'danger',
        'OPENAI': 'success',
        'CLAUDE': 'warning',
        'QWEN': 'info',
        'ZHIPU': 'primary',
        'ERNIE': 'warning',
        'SPARK': 'success',
        'KIMI': 'info',
        'AMAP': 'success',
        'BAIDU': 'primary',
        'GOOGLE_MAPS': 'warning',
        'MAPBOX': 'info',
        'QWEATHER': 'success',
        'OPENWEATHER': 'info',
        'CUSTOM': ''
      }
      return colors[name] || ''
    },

    getApiCategory(name) {
      const aiApis = ['DEEPSEEK', 'MINIMAX', 'OPENAI', 'CLAUDE', 'QWEN', 'ZHIPU', 'ERNIE', 'SPARK', 'KIMI']
      const mapApis = ['AMAP', 'BAIDU', 'GOOGLE_MAPS', 'MAPBOX']
      const weatherApis = ['QWEATHER', 'OPENWEATHER']

      if (aiApis.includes(name)) return 'AI大模型'
      if (mapApis.includes(name)) return '地图服务'
      if (weatherApis.includes(name)) return '天气服务'
      return '其他'
    },

    handleApiTypeChange(value) {
      this.apiForm.apiSecret = ''
      this.apiForm.apiUrl = ''
    },

    resetForm() {
      this.apiForm = {
        id: null,
        apiKeyName: '',
        apiKey: '',
        apiSecret: '',
        apiUrl: '',
        isEnabled: 1
      }
    },

    // 修改昵称
    showEditNameDialog() {
      this.editNameForm.username = this.currentUser ? this.currentUser.username : ''
      this.editNameVisible = true
    },

    async handleEditName() {
      if (!this.editNameForm.username.trim()) {
        this.$message.warning('请输入昵称')
        return
      }

      try {
        // 调用后端API修改昵称
        await this.$store.dispatch('updateUser', { username: this.editNameForm.username })
        this.$message.success('昵称修改成功')
        this.editNameVisible = false
      } catch (error) {
        this.$message.error('修改失败: ' + error.message)
      }
    },

    // 修改密码
    showChangePasswordDialog() {
      this.changePasswordForm = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
      this.changePasswordVisible = true
    },

    async handleChangePassword() {
      if (!this.changePasswordForm.oldPassword) {
        this.$message.warning('请输入旧密码')
        return
      }
      if (!this.changePasswordForm.newPassword) {
        this.$message.warning('请输入新密码')
        return
      }
      if (this.changePasswordForm.newPassword.length < 6) {
        this.$message.warning('新密码至少需要6位')
        return
      }
      if (this.changePasswordForm.newPassword !== this.changePasswordForm.confirmPassword) {
        this.$message.warning('两次输入的密码不一致')
        return
      }

      try {
        // 调用后端API修改密码
        await this.$store.dispatch('changePassword', this.changePasswordForm)
        this.$message.success('密码修改成功，请重新登录')
        this.changePasswordVisible = false
        this.$store.dispatch('logout')
        this.$router.push('/login')
      } catch (error) {
        this.$message.error('修改失败: ' + error.message)
      }
    },

    // 注销账号
    handleDeleteAccount() {
      this.$confirm('确定要注销账号吗？此操作不可恢复！', '警告', {
        confirmButtonText: '确定注销',
        cancelButtonText: '取消',
        type: 'danger'
      }).then(async () => {
        try {
          await this.$store.dispatch('deleteAccount')
          this.$message.success('账号已注销')
          this.$store.dispatch('logout')
          this.$router.push('/')
        } catch (error) {
          this.$message.error('注销失败: ' + error.message)
        }
      })
    }
  }
}
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

.user-info {
  text-align: center;
}

.avatar {
  width: 100px;
  height: 100px;
  margin: 0 auto 20px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 50px;
  color: white;
}

.user-info h3 {
  margin: 10px 0;
  font-size: 20px;
  color: #333;
}

.role-tag {
  margin-bottom: 20px;
}

.api-key {
  font-family: Consolas, Monaco, monospace;
  font-size: 12px;
  color: #909399;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
}

.info-item .label {
  color: #999;
  font-size: 14px;
}

.info-item .value {
  color: #333;
  font-size: 14px;
  font-weight: 500;
}

.action-buttons {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.action-buttons .el-button {
  width: 100%;
}

.quick-actions h4 {
  margin-bottom: 15px;
  color: #333;
  font-size: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 20px;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: white;
  margin-right: 15px;
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #999;
}
</style>
