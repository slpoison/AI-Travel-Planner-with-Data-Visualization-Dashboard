<template>
  <div class="login-container">
    <div class="login-box">
      <h2 class="title">AI智能旅游规划平台</h2>

      <el-tabs v-model="activeTab" @tab-click="handleTabClick">
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" :rules="loginRules" ref="loginForm">
            <el-form-item prop="username">
              <el-input v-model="loginForm.username" placeholder="请输入用户名" prefix-icon="el-icon-user" />
            </el-form-item>

            <el-form-item prop="password">
              <el-input v-model="loginForm.password" type="password" placeholder="请输入密码" prefix-icon="el-icon-lock"
                @keyup.enter.native="handleLogin" />
            </el-form-item>

            <el-form-item prop="role">
              <el-radio-group v-model="loginForm.role" style="width: 100%">
                <el-radio label="USER">普通用户</el-radio>
                <el-radio label="ADMIN">管理员</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-button type="primary" style="width: 100%" :loading="loading" @click="handleLogin">
              登录
            </el-button>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="注册" name="register">
          <el-form :model="registerForm" :rules="registerRules" ref="registerForm">
            <el-form-item prop="username">
              <el-input v-model="registerForm.username" placeholder="请输入用户名" prefix-icon="el-icon-user" />
            </el-form-item>

            <el-form-item prop="email">
              <el-input v-model="registerForm.email" placeholder="请输入邮箱" prefix-icon="el-icon-message" />
            </el-form-item>

            <el-form-item prop="password">
              <el-input v-model="registerForm.password" type="password" placeholder="请输入密码"
                prefix-icon="el-icon-lock" />
            </el-form-item>

            <el-form-item prop="confirmPassword">
              <el-input v-model="registerForm.confirmPassword" type="password" placeholder="请确认密码"
                prefix-icon="el-icon-lock" />
            </el-form-item>

            <el-button type="primary" style="width: 100%" :loading="loading" @click="handleRegister">
              注册
            </el-button>

            <div class="register-tip">
              <i class="el-icon-warning"></i>
              <span>注册成功后默认为普通用户，如需管理员权限请联系系统管理员</span>
            </div>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </div>
  </div>
</template>

<script>
import { login as apiLogin } from '@/api/auth';
import { mapActions } from 'vuex';

export default {
  name: 'Login',
  data() {
    const validatePass = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('请再次输入密码'))
      } else if (value !== this.registerForm.password) {
        callback(new Error('两次输入密码不一致!'))
      } else {
        callback()
      }
    }

    return {
      activeTab: 'login',
      loading: false,
      loginForm: {
        username: '',
        password: '',
        role: 'USER'
      },
      loginRules: {
        username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
        role: [{ required: true, message: '请选择角色', trigger: 'change' }]
      },
      registerForm: {
        username: '',
        email: '',
        password: '',
        confirmPassword: ''
      },
      registerRules: {
        username: [
          { required: true, message: '请输入用户名', trigger: 'blur' },
          { min: 3, max: 20, message: '长度在 3 到 20 个字符', trigger: 'blur' }
        ],
        email: [
          { required: true, message: '请输入邮箱地址', trigger: 'blur' },
          { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能少于 6 位', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, validator: validatePass, trigger: 'blur' }
        ]
      }
    }
  },
  created() {
    this.initAdminAccount()
    const role = this.$route.query.role
    if (role) {
      this.loginForm.role = role
    }
  },
  methods: {
    ...mapActions(['login']),

    initAdminAccount() {
      const adminAccount = localStorage.getItem('adminAccount')
      if (!adminAccount) {
        const password = this.generateAdminPassword()
        const adminData = {
          username: 'admin',
          password: password,
          role: 'ADMIN'
        }
        localStorage.setItem('adminAccount', JSON.stringify(adminData))
      }
    },

    generateAdminPassword() {
      const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789!@#$%'
      let password = 'Admin@2026#'
      for (let i = 0; i < 8; i++) {
        password += chars.charAt(Math.floor(Math.random() * chars.length))
      }
      return password
    },

    handleTabClick(tab) {
      this.$refs.loginForm && this.$refs.loginForm.resetFields()
      this.$refs.registerForm && this.$refs.registerForm.resetFields()
    },

    async handleLogin() {
      try {
        await this.$refs.loginForm.validate()
        this.loading = true

        const data = await apiLogin({
          username: this.loginForm.username,
          password: this.loginForm.password
        })

        console.log('登录响应:', data)

        if (data && data.userId) {
          await this.login({
            user: {
              userId: data.userId,
              username: data.username,
              role: data.role
            },
            token: data.token
          })

          this.$message.success('登录成功')

          if (data.role === 'ADMIN') {
            this.$router.push('/admin/dashboard')
          } else {
            this.$router.push('/app/chat')
          }
        } else {
          this.$message.error('登录失败：无效的响应')
        }
      } catch (error) {
        console.error('登录失败:', error)
        this.$message.error(error.response?.data?.message || error.message || '用户名或密码错误')
      } finally {
        this.loading = false
      }
    },

    async handleRegister() {
      try {
        await this.$refs.registerForm.validate()
        this.loading = true

        const users = JSON.parse(localStorage.getItem('users') || '[]')

        if (users.some(u => u.username === this.registerForm.username)) {
          this.$message.error('用户名已存在')
          this.loading = false
          return
        }

        if (users.some(u => u.email === this.registerForm.email)) {
          this.$message.error('邮箱已被注册')
          this.loading = false
          return
        }

        const newUser = {
          id: users.length + 1,
          username: this.registerForm.username,
          email: this.registerForm.email,
          password: this.registerForm.password,
          role: 'USER',
          createdAt: new Date().toISOString()
        }

        users.push(newUser)
        localStorage.setItem('users', JSON.stringify(users))

        this.$message.success('注册成功，请登录')
        this.activeTab = 'login'
        this.loginForm.username = this.registerForm.username
      } catch (error) {
        console.error('注册失败:', error)
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-box {
  width: 400px;
  padding: 40px;
  background: white;
  border-radius: 10px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  position: relative;
}

.title {
  text-align: center;
  margin-bottom: 30px;
  color: #333;
  font-size: 24px;
}

.register-tip {
  margin-top: 15px;
  padding: 8px 12px;
  background: #fdf6ec;
  border-radius: 4px;
  color: #e6a23c;
  font-size: 12px;
  display: flex;
  align-items: flex-start;
}

.register-tip i {
  margin-right: 6px;
  margin-top: 2px;
}
</style>
