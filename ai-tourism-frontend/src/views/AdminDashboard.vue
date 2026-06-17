<template>
  <div class="admin-container">
    <el-row :gutter="20">
      <!-- 统计卡片 -->
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #409EFF;">
              <i class="el-icon-user"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.userCount }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #67C23A;">
              <i class="el-icon-s-order"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.itineraryCount }}</div>
              <div class="stat-label">行程总数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #E6A23C;">
              <i class="el-icon-chat-dot-round"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.pendingFeedbacks }}</div>
              <div class="stat-label">待处理工单</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon" style="background-color: #F56C6C;">
              <i class="el-icon-calendar"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.todayItineraries }}</div>
              <div class="stat-label">今日新增行程</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <div slot="header">
            <span><i class="el-icon-trending-up"></i> 热门城市TOP5</span>
          </div>
          <div ref="cityChart" class="chart-container"></div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <div slot="header">
            <span><i class="el-icon-pie-chart"></i> 工单处理率</span>
          </div>
          <div ref="feedbackChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 快捷操作 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <div slot="header">
            <span><i class="el-icon-user-solid"></i> 最近注册用户</span>
            <el-button size="small" type="primary" @click="$router.push('/admin/users')">
              <i class="el-icon-arrow-right"></i> 查看全部
            </el-button>
          </div>
          <el-table :data="recentUsers" stripe style="width: 100%">
            <el-table-column prop="username" label="用户名"></el-table-column>
            <el-table-column prop="email" label="邮箱"></el-table-column>
            <el-table-column prop="role" label="角色">
              <template slot-scope="scope">
                <el-tag :type="scope.row.role === 'ADMIN' ? 'danger' : 'success'" size="small">
                  {{ scope.row.role === 'ADMIN' ? '管理员' : '普通用户' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="注册时间">
              <template slot-scope="scope">
                {{ formatDate(scope.row.createdAt) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <div slot="header">
            <span><i class="el-icon-s-comment"></i> 待处理工单</span>
            <el-button size="small" type="primary" @click="$router.push('/admin/feedbacks')">
              <i class="el-icon-arrow-right"></i> 处理工单
            </el-button>
          </div>
          <el-table :data="pendingFeedbacks" stripe style="width: 100%">
            <el-table-column prop="id" label="工单ID"></el-table-column>
            <el-table-column prop="userId" label="用户ID"></el-table-column>
            <el-table-column prop="content" label="问题" show-overflow-tooltip></el-table-column>
            <el-table-column prop="createdAt" label="提交时间">
              <template slot-scope="scope">
                {{ formatDate(scope.row.createdAt) }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
  name: 'AdminDashboard',
  data() {
    return {
      stats: {
        userCount: 0,
        itineraryCount: 0,
        pendingFeedbacks: 0,
        todayItineraries: 0
      },
      recentUsers: [],
      pendingFeedbacks: [],
      cityChart: null,
      feedbackChart: null
    }
  },
  mounted() {
    this.loadStats()
    this.loadRecentUsers()
    this.loadPendingFeedbacks()
    this.$nextTick(() => {
      this.initCharts()
    })
  },
  beforeDestroy() {
    if (this.cityChart) {
      this.cityChart.dispose()
    }
    if (this.feedbackChart) {
      this.feedbackChart.dispose()
    }
  },
  methods: {
    loadStats() {
      // 模拟数据
      this.stats = {
        userCount: 156,
        itineraryCount: 328,
        pendingFeedbacks: 12,
        todayItineraries: 15
      }
    },
    
    loadRecentUsers() {
      this.recentUsers = [
        { id: 1, username: 'traveler_2026', email: 'user1@example.com', role: 'USER', createdAt: '2026-05-24 14:30:00' },
        { id: 2, username: 'wanderlust', email: 'user2@example.com', role: 'USER', createdAt: '2026-05-24 11:20:00' },
        { id: 3, username: 'explorer', email: 'user3@example.com', role: 'USER', createdAt: '2026-05-23 16:45:00' },
        { id: 4, username: 'globetrotter', email: 'user4@example.com', role: 'USER', createdAt: '2026-05-23 09:15:00' },
        { id: 5, username: 'admin_new', email: 'admin2@example.com', role: 'ADMIN', createdAt: '2026-05-22 15:00:00' }
      ]
    },
    
    loadPendingFeedbacks() {
      this.pendingFeedbacks = [
        { id: 'FB001', userId: 101, content: '无法生成行程，请求帮助', createdAt: '2026-05-24 14:20:00' },
        { id: 'FB002', userId: 102, content: '希望增加更多景点推荐', createdAt: '2026-05-24 10:30:00' },
        { id: 'FB003', userId: 103, content: '地图加载失败', createdAt: '2026-05-23 17:45:00' },
        { id: 'FB004', userId: 104, content: '行程导出功能问题', createdAt: '2026-05-23 11:00:00' }
      ]
    },
    
    initCharts() {
      // 热门城市TOP5柱状图
      const cityChartDom = this.$refs.cityChart
      this.cityChart = echarts.init(cityChartDom)
      const cityOption = {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: ['北京', '上海', '广州', '成都', '杭州'],
          axisLabel: {
            color: '#666'
          }
        },
        yAxis: {
          type: 'value',
          name: '规划次数',
          axisLabel: {
            color: '#666'
          }
        },
        series: [
          {
            name: '规划次数',
            type: 'bar',
            data: [128, 96, 85, 72, 68],
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#667eea' },
                { offset: 1, color: '#764ba2' }
              ]),
              borderRadius: [4, 4, 0, 0]
            }
          }
        ]
      }
      this.cityChart.setOption(cityOption)
      
      // 工单处理率环形图
      const feedbackChartDom = this.$refs.feedbackChart
      this.feedbackChart = echarts.init(feedbackChartDom)
      const feedbackOption = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          top: 'center'
        },
        series: [
          {
            name: '工单状态',
            type: 'pie',
            radius: ['40%', '70%'],
            center: ['55%', '50%'],
            avoidLabelOverlap: false,
            itemStyle: {
              borderRadius: 10,
              borderColor: '#fff',
              borderWidth: 2
            },
            label: {
              show: true,
              formatter: '{d}%'
            },
            emphasis: {
              label: {
                show: true,
                fontSize: 18,
                fontWeight: 'bold'
              }
            },
            data: [
              { value: 12, name: '待处理', itemStyle: { color: '#E6A23C' } },
              { value: 28, name: '处理中', itemStyle: { color: '#409EFF' } },
              { value: 260, name: '已解决', itemStyle: { color: '#67C23A' } },
              { value: 15, name: '已拒绝', itemStyle: { color: '#909399' } }
            ]
          }
        ]
      }
      this.feedbackChart.setOption(feedbackOption)
      
      // 响应式
      window.addEventListener('resize', () => {
        this.cityChart && this.cityChart.resize()
        this.feedbackChart && this.feedbackChart.resize()
      })
    },
    
    formatDate(dateStr) {
      if (!dateStr) return '-'
      return dateStr.substring(0, 16)
    }
  }
}
</script>

<style scoped>
.admin-container {
  padding: 20px;
}

.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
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

.stat-info {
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

.chart-container {
  height: 280px;
}
</style>
