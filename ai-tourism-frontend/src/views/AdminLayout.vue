<template>
  <div class="admin-layout">
    <el-container>
      <!-- 侧边栏 -->
      <el-aside width="200px">
        <div class="logo">
          <h3>管理后台</h3>
        </div>

        <el-menu :default-active="$route.path" router background-color="#304156" text-color="#bfcbd9"
          active-text-color="#409EFF">
          <el-menu-item index="/admin/dashboard">
            <i class="el-icon-s-home"></i>
            <span>控制台</span>
          </el-menu-item>

          <el-menu-item index="/admin/users">
            <i class="el-icon-user"></i>
            <span>用户管理</span>
          </el-menu-item>

          <el-menu-item index="/admin/attractions">
            <i class="el-icon-location"></i>
            <span>景点管理</span>
          </el-menu-item>

          <el-menu-item index="/admin/itineraries">
            <i class="el-icon-s-order"></i>
            <span>行程管理</span>
          </el-menu-item>

          <el-menu-item index="/admin/feedbacks">
            <i class="el-icon-s-comment"></i>
            <span>工单管理</span>
          </el-menu-item>

          <el-menu-item index="/admin/risk-areas">
            <i class="el-icon-warning"></i>
            <span>高危地区</span>
          </el-menu-item>

          <el-menu-item index="/admin/hot-cities">
            <i class="el-icon-fire"></i>
            <span>热门城市</span>
          </el-menu-item>

          <el-menu-item index="/admin/news">
            <i class="el-icon-document"></i>
            <span>旅游资讯</span>
          </el-menu-item>

          <el-menu-item index="/admin/qa">
            <i class="el-icon-chat-dot-round"></i>
            <span>问答管理</span>
          </el-menu-item>

          <el-menu-item index="/admin/logs">
            <i class="el-icon-document"></i>
            <span>系统日志</span>
          </el-menu-item>

          <el-menu-item index="/admin/ai-assistant">
            <i class="el-icon-bot"></i>
            <span>AI智能规划</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- 主内容区 -->
      <el-container>
        <!-- 顶部导航 -->
        <el-header>
          <div class="header-content">
            <h2>{{ pageTitle }}</h2>

            <div class="user-info">
              <el-dropdown @command="handleCommand">
                <span class="el-dropdown-link">
                  <i class="el-icon-user-solid"></i>
                  {{ currentUser.username }} (管理员)
                  <i class="el-icon-arrow-down el-icon--right"></i>
                </span>
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item command="home">返回前台</el-dropdown-item>
                  <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
            </div>
          </div>
        </el-header>

        <!-- 内容区域 -->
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
  name: 'AdminLayout',
  computed: {
    ...mapGetters(['currentUser']),

    pageTitle() {
      const titles = {
        '/admin/dashboard': '管理控制台',
        '/admin/users': '用户管理',
        '/admin/attractions': '景点管理',
        '/admin/itineraries': '行程管理',
        '/admin/feedbacks': '工单管理',
        '/admin/risk-areas': '高危地区',
        '/admin/hot-cities': '热门城市管理',
        '/admin/news': '旅游资讯管理',
        '/admin/qa': '问答管理',
        '/admin/logs': '系统日志',
        '/admin/ai-assistant': 'AI智能规划',
        '/admin/settings': '系统设置'
      }
      return titles[this.$route.path] || '管理后台'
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
      } else if (command === 'home') {
        this.$router.push('/')
      }
    }
  }
}
</script>

<style scoped>
.admin-layout {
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

.el-dropdown-link {
  color: #F56C6C;
  font-size: 14px;
  font-weight: bold;
}

.el-main {
  background-color: #f5f7fa;
  padding: 20px;
}
</style>
