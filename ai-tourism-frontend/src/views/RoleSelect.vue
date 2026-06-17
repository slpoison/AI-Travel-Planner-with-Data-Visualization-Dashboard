<template>
  <div class="role-select-container">
    <div class="role-select-box">
      <h1 class="title">🌍 AI智能旅游规划平台</h1>
      <p class="subtitle">请选择您的身份</p>
      
      <div class="role-cards">
        <!-- 普通用户卡片 -->
        <div class="role-card" @click="selectRole('USER')">
          <div class="card-icon user-icon">
            <i class="el-icon-user"></i>
          </div>
          <h3>普通用户</h3>
          <p class="role-desc">
            • AI对话生成行程<br>
            • 查看数据看板<br>
            • 管理个人行程<br>
            • 配置个人API
          </p>
          <el-button type="primary" size="large">
            选择用户身份 <i class="el-icon-right"></i>
          </el-button>
        </div>
        
        <!-- 管理员卡片 -->
        <div class="role-card" @click="selectRole('ADMIN')">
          <div class="card-icon admin-icon">
            <i class="el-icon-s-custom"></i>
          </div>
          <h3>管理员</h3>
          <p class="role-desc">
            • 系统数据统计<br>
            • 用户管理<br>
            • 景点管理<br>
            • 系统设置
          </p>
          <el-button type="danger" size="large">
            选择管理员身份 <i class="el-icon-right"></i>
          </el-button>
        </div>
      </div>
      
      <div class="tips">
        <el-alert
          title="💡 提示"
          type="info"
          :closable="false"
          show-icon
        >
          <div slot="default">
            <p>• 首次使用请先注册账号</p>
            <p>• 注册后需要配置API才能使用完整功能</p>
            <p>• 已有账号可直接登录</p>
          </div>
        </el-alert>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'RoleSelect',
  methods: {
    selectRole(role) {
      // 保存选择的角色到localStorage
      localStorage.setItem('selectedRole', role)
      // 跳转到登录页面
      this.$router.push({
        path: '/login',
        query: { role: role }
      })
    }
  }
}
</script>

<style scoped>
.role-select-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
}

.role-select-box {
  background: white;
  border-radius: 20px;
  padding: 50px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  max-width: 1000px;
  width: 100%;
}

.title {
  text-align: center;
  font-size: 36px;
  color: #333;
  margin-bottom: 10px;
}

.subtitle {
  text-align: center;
  font-size: 18px;
  color: #666;
  margin-bottom: 40px;
}

.role-cards {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 30px;
  margin-bottom: 30px;
}

.role-card {
  border: 2px solid #e0e0e0;
  border-radius: 15px;
  padding: 30px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
  background: #fafafa;
}

.role-card:hover {
  border-color: #667eea;
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(102, 126, 234, 0.3);
  background: white;
}

.card-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  font-size: 36px;
  color: white;
}

.user-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.admin-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.role-card h3 {
  font-size: 24px;
  color: #333;
  margin-bottom: 15px;
}

.role-desc {
  color: #666;
  font-size: 14px;
  line-height: 2;
  margin-bottom: 20px;
  text-align: left;
  padding-left: 20px;
}

.role-card .el-button {
  width: 100%;
  margin-top: 10px;
}

.tips {
  margin-top: 20px;
}

@media (max-width: 768px) {
  .role-cards {
    grid-template-columns: 1fr;
  }
  
  .role-select-box {
    padding: 30px 20px;
  }
  
  .title {
    font-size: 28px;
  }
}
</style>
