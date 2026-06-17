<template>
  <div class="user-layout">
    <el-container>
      <el-aside width="200px">
        <div class="logo">
          <h3>AI旅游规划</h3>
        </div>

        <el-menu :default-active="$route.path" router background-color="#304156" text-color="#bfcbd9"
          active-text-color="#409EFF">
          <el-menu-item index="/app/dashboard">
            <i class="el-icon-data-analysis"></i>
            <span>数据看板</span>
          </el-menu-item>

          <el-menu-item index="/app/personal-stats">
            <i class="el-icon-pie-chart"></i>
            <span>我的统计</span>
          </el-menu-item>

          <el-menu-item index="/app/itineraries">
            <i class="el-icon-s-order"></i>
            <span>我的行程</span>
          </el-menu-item>

          <el-menu-item index="/app/profile">
            <i class="el-icon-user"></i>
            <span>个人中心</span>
          </el-menu-item>

          <el-menu-item index="/app/settings">
            <i class="el-icon-setting"></i>
            <span>系统设置</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <el-container>
        <el-header>
          <div class="header-content">
            <div class="header-left">
              <el-button type="text" @click="goHome" class="home-btn">
                <i class="el-icon-s-home"></i>
                返回首页
              </el-button>
              <h2>{{ pageTitle }}</h2>
            </div>
            <div class="header-right">
              <span class="username">{{ username }}</span>
              <el-dropdown @command="handleCommand" trigger="click">
                <el-button type="text" class="user-dropdown-btn">
                  <i class="el-icon-user"></i>
                  {{ username }}
                  <i class="el-icon-arrow-down el-icon--right"></i>
                </el-button>
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item command="home">
                    <i class="el-icon-s-home"></i> 返回首页
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <i class="el-icon-switch-button"></i> 退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
            </div>
          </div>
        </el-header>

        <el-main>
          <router-view></router-view>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
export default {
  name: 'UserLayout',
  computed: {
    username() {
      const user = JSON.parse(localStorage.getItem('user') || '{}')
      return user.username || '用户'
    },
    pageTitle() {
      const routeName = this.$route.name
      const titleMap = {
        'Chat': 'AI智能规划',
        'WeatherAttractions': '天气与景点',
        'Dashboard': '数据看板',
        'PersonalStats': '我的统计',
        'ItineraryList': '我的行程',
        'ItineraryDetail': '行程详情',
        'Profile': '个人中心',
        'Settings': '系统设置'
      }
      return titleMap[routeName] || 'AI旅游规划'
    }
  },
  methods: {
    goHome() {
      this.$router.push('/')
    },
    handleCommand(command) {
      if (command === 'home') {
        this.$router.push('/')
      } else if (command === 'logout') {
        this.$confirm('确定要退出登录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          localStorage.removeItem('token')
          localStorage.removeItem('user')
          localStorage.removeItem('apiConfigured')
          this.$router.push('/')
          this.$message.success('已退出登录')
        }).catch(() => { })
      }
    },
    handleLogout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        localStorage.removeItem('apiConfigured')
        this.$router.push('/')
        this.$message.success('已退出登录')
      }).catch(() => { })
    }
  }
}
</script>

<style scoped>
.user-layout {
  height: 100vh;
}

.el-container {
  height: 100%;
}

.el-aside {
  background-color: #304156;
  overflow: hidden;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #2b3a4d;
}

.logo h3 {
  margin: 0;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
}

.el-menu {
  border: none;
  height: calc(100vh - 60px);
  overflow-y: auto;
}

.el-header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
}

.header-content {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.header-left h2 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-dropdown-btn {
  color: #409EFF;
  font-size: 14px;
  padding: 8px 12px;
  border: 1px solid #409EFF;
  border-radius: 4px;
}

.user-dropdown-btn:hover {
  background-color: #ecf5ff;
}

.username {
  display: none;
}

.logout-btn {
  color: #f56c6c;
  font-size: 14px;
}

.logout-btn i {
  margin-right: 4px;
}

.el-main {
  background-color: #f5f7fa;
  padding: 20px;
  overflow-y: auto;
}
</style>
