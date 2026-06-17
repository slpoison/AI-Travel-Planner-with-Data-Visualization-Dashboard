<template>
  <div class="home-container">
    <el-container>
      <el-aside width="200px">
        <div class="logo">
          <h3>AI旅游规划</h3>
        </div>

        <el-menu :default-active="$route.path" router background-color="#304156" text-color="#bfcbd9"
          active-text-color="#409EFF">
          <el-menu-item index="/dashboard">
            <i class="el-icon-data-analysis"></i>
            <span>数据看板</span>
          </el-menu-item>

          <el-menu-item index="/personal-stats">
            <i class="el-icon-pie-chart"></i>
            <span>我的统计</span>
          </el-menu-item>

          <el-menu-item index="/app/itineraries">
            <i class="el-icon-s-order"></i>
            <span>我的行程</span>
          </el-menu-item>

          <el-menu-item index="/profile">
            <i class="el-icon-user"></i>
            <span>个人中心</span>
          </el-menu-item>

          <el-menu-item index="/settings">
            <i class="el-icon-setting"></i>
            <span>系统设置</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <el-container>
        <el-header>
          <div class="header-content">
            <h2>{{ pageTitle }}</h2>

            <div class="user-info">
              <el-dropdown v-if="currentUser" @command="handleCommand">
                <span class="el-dropdown-link">
                  <i class="el-icon-user-solid"></i>
                  {{ displayUsername }}
                  <i class="el-icon-arrow-down el-icon--right"></i>
                </span>
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="settings">系统设置</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
              <span v-else class="guest-info">
                <i class="el-icon-user"></i> {{ displayUsername }}
              </span>
            </div>
          </div>
        </el-header>

        <el-main>
          <router-view />
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import { mapActions, mapGetters } from 'vuex';

export default {
  name: 'Home',
  computed: {
    ...mapGetters(['currentUser']),

    pageTitle() {
      const titles = {
        '/app/dashboard': '旅游数据可视化看板',
        '/personal-stats': '我的出行统计',
        '/itineraries': '我的行程',
        '/profile': '个人中心',
        '/settings': '系统设置'
      }
      return titles[this.$route.path] || 'AI旅游规划'
    },

    displayUsername() {
      return this.currentUser ? this.currentUser.username : '游客'
    }
  },
  methods: {
    ...mapActions(['logout']),

    handleCommand(command) {
      if (command === 'logout') {
        this.$confirm('确定要退出登录吗?', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.logout()
          this.$message.success('已退出登录')
          this.$router.push('/')
        })
      } else if (command === 'profile') {
        this.$router.push('/profile')
      } else if (command === 'settings') {
        this.$router.push('/settings')
      }
    }
  }
}
</script>

<style scoped>
.home-container {
  height: 100vh;
}

.el-aside {
  background-color: #304156;
  color: #fff;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #2b3a4c;
}

.logo h3 {
  color: #fff;
  margin: 0;
  font-size: 18px;
}

.el-header {
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  padding: 0 20px;
}

.header-content {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-content h2 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.user-info {
  cursor: pointer;
}

.guest-info {
  color: #909399;
  font-size: 14px;
}

.el-dropdown-link {
  color: #409EFF;
  font-size: 14px;
}

.el-main {
  background-color: #f5f7fa;
  padding: 20px;
}
</style>