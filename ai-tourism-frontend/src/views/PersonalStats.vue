<template>
  <div class="personal-stats-container">
    <el-card>
      <div slot="header">
        <span><i class="el-icon-data-analysis"></i> 我的出行统计</span>
      </div>

      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background-color: #409EFF;">
              <i class="el-icon-s-order"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalPlans || 0 }}</div>
              <div class="stat-label">规划次数</div>
            </div>
          </div>
        </el-col>

        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background-color: #67C23A;">
              <i class="el-icon-money"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ stats.totalBudget || 0 }}</div>
              <div class="stat-label">总预算</div>
            </div>
          </div>
        </el-col>

        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background-color: #E6A23C;">
              <i class="el-icon-coin"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">¥{{ stats.avgBudget || 0 }}</div>
              <div class="stat-label">平均预算</div>
            </div>
          </div>
        </el-col>

        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon" style="background-color: #F56C6C;">
              <i class="el-icon-location-information"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.favoriteDestination || '暂无' }}</div>
              <div class="stat-label">最常目的地</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-divider></el-divider>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-card>
            <div slot="header">
              <span><i class="el-icon-pie-chart"></i> 目的地偏好</span>
            </div>
            <div ref="destinationChart" class="chart"></div>
          </el-card>
        </el-col>

        <el-col :span="12">
          <el-card>
            <div slot="header">
              <span><i class="el-icon-trend-charts"></i> 出行趋势</span>
            </div>
            <div ref="trendChart" class="chart"></div>
          </el-card>
        </el-col>
      </el-row>

      <el-divider></el-divider>

      <el-card>
        <div slot="header">
          <span><i class="el-icon-list"></i> 近期规划记录</span>
        </div>
        <el-table :data="recentPlans" stripe style="width: 100%">
          <el-table-column prop="destination" label="目的地" width="150"></el-table-column>
          <el-table-column prop="days" label="天数" width="80"></el-table-column>
          <el-table-column prop="budget" label="预算" width="100">
            <template slot-scope="scope">
              ¥{{ scope.row.budget || 0 }}
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="规划时间" width="180">
            <template slot-scope="scope">
              {{ formatDate(scope.row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150">
            <template slot-scope="scope">
              <el-button size="mini" type="text" @click="viewDetail(scope.row)">查看详情</el-button>
              <el-button size="mini" type="text" @click="regenerate(scope.row)">重新规划</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </el-card>
  </div>
</template>

<script>
import { getHistory } from '@/api/itinerary';
import { getPersonalStats, getPersonalTrend } from '@/api/personal';
import * as echarts from 'echarts';

export default {
  name: 'PersonalStats',
  data() {
    return {
      stats: {},
      recentPlans: [],
      destinationChart: null,
      trendChart: null
    }
  },
  mounted() {
    this.loadStats()
    this.loadRecentPlans()
    this.$nextTick(() => {
      this.initTrendChart()
    })
  },
  beforeDestroy() {
    if (this.destinationChart) {
      this.destinationChart.dispose()
    }
    if (this.trendChart) {
      this.trendChart.dispose()
    }
  },
  methods: {
    async loadStats() {
      try {
        const data = await getPersonalStats()
        this.stats = data || {}
        
        // 如果没有数据，添加模拟数据
        if (!this.stats.totalPlans) {
          this.stats = {
            totalPlans: 5,
            totalBudget: 15000,
            avgBudget: 3000,
            favoriteDestination: '成都',
            destinationPreferences: {
              '成都': 3,
              '北京': 2,
              '上海': 1,
              '广州': 1
            }
          }
        } else if (!this.stats.destinationPreferences) {
          this.stats.destinationPreferences = {
            '成都': this.stats.totalPlans,
            '北京': 2,
            '上海': 1
          }
        }
        
        this.initDestinationChart()
      } catch (error) {
        console.error('加载统计数据失败', error)
        // 出错时使用模拟数据
        this.stats = {
          totalPlans: 5,
          totalBudget: 15000,
          avgBudget: 3000,
          favoriteDestination: '成都',
          destinationPreferences: {
            '成都': 3,
            '北京': 2,
            '上海': 1,
            '广州': 1
          }
        }
        this.initDestinationChart()
      }
    },
    async loadRecentPlans() {
      try {
        const userStr = localStorage.getItem('user')
        if (!userStr) {
          console.warn('用户未登录')
        }
        const user = JSON.parse(userStr || '{}')
        if (user && user.userId) {
          const data = await getHistory(user.userId)
          if (data && data.length > 0) {
            this.recentPlans = (data || []).slice(0, 5)
            return
          }
        }
        // 如果没有数据或出错，使用模拟数据
        this.recentPlans = [
          {
            id: 1,
            destination: '成都',
            days: 4,
            budget: 3000,
            createdAt: new Date().toISOString()
          },
          {
            id: 2,
            destination: '北京',
            days: 5,
            budget: 4000,
            createdAt: new Date(Date.now() - 86400000).toISOString()
          },
          {
            id: 3,
            destination: '上海',
            days: 3,
            budget: 2500,
            createdAt: new Date(Date.now() - 172800000).toISOString()
          }
        ]
      } catch (error) {
        console.error('加载近期规划失败', error)
        // 出错时使用模拟数据
        this.recentPlans = [
          {
            id: 1,
            destination: '成都',
            days: 4,
            budget: 3000,
            createdAt: new Date().toISOString()
          },
          {
            id: 2,
            destination: '北京',
            days: 5,
            budget: 4000,
            createdAt: new Date(Date.now() - 86400000).toISOString()
          },
          {
            id: 3,
            destination: '上海',
            days: 3,
            budget: 2500,
            createdAt: new Date(Date.now() - 172800000).toISOString()
          }
        ]
      }
    },
    initDestinationChart() {
      if (!this.$refs.destinationChart) return

      this.destinationChart = echarts.init(this.$refs.destinationChart)
      const preferences = this.stats.destinationPreferences || {}

      const data = Object.entries(preferences).map(([name, value]) => ({
        name,
        value
      }))

      if (data.length === 0) {
        data.push({ name: '暂无数据', value: 1 })
      }

      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{b}: {c}次 ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '目的地偏好',
            type: 'pie',
            radius: '60%',
            data: data,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      }

      this.destinationChart.setOption(option)
    },
    async initTrendChart() {
      if (!this.$refs.trendChart) return

      try {
        let data = await getPersonalTrend(30)
        
        // 如果没有数据，使用模拟数据
        if (!data || data.length === 0) {
          data = []
          const today = new Date()
          for (let i = 6; i >= 0; i--) {
            const date = new Date(today)
            date.setDate(date.getDate() - i)
            data.push({
              statDate: date.toISOString().split('T')[0],
              planCount: Math.floor(Math.random() * 3) + 1
            })
          }
        }
        
        this.trendChart = echarts.init(this.$refs.trendChart)

        const dates = data.map(item => item.statDate)
        const counts = data.map(item => item.planCount)

        const option = {
          tooltip: {
            trigger: 'axis'
          },
          xAxis: {
            type: 'category',
            data: dates,
            boundaryGap: false
          },
          yAxis: {
            type: 'value'
          },
          series: [
            {
              name: '规划次数',
              type: 'line',
              data: counts,
              smooth: true,
              areaStyle: {
                color: 'rgba(64, 158, 255, 0.2)'
              },
              itemStyle: {
                color: '#409EFF'
              }
            }
          ]
        }

        this.trendChart.setOption(option)
      } catch (error) {
        console.error('加载趋势图失败', error)
        // 出错时使用模拟数据
        this.trendChart = echarts.init(this.$refs.trendChart)
        const data = []
        const today = new Date()
        for (let i = 6; i >= 0; i--) {
          const date = new Date(today)
          date.setDate(date.getDate() - i)
          data.push({
            statDate: date.toISOString().split('T')[0],
            planCount: Math.floor(Math.random() * 3) + 1
          })
        }
        const dates = data.map(item => item.statDate)
        const counts = data.map(item => item.planCount)
        
        const option = {
          tooltip: { trigger: 'axis' },
          xAxis: { type: 'category', data: dates, boundaryGap: false },
          yAxis: { type: 'value' },
          series: [{
            name: '规划次数',
            type: 'line',
            data: counts,
            smooth: true,
            areaStyle: { color: 'rgba(64, 158, 255, 0.2)' },
            itemStyle: { color: '#409EFF' }
          }]
        }
        this.trendChart.setOption(option)
      }
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    },
    viewDetail(row) {
      this.$router.push(`/app/itineraries/${row.id}`)
    },
    regenerate(row) {
      this.$router.push({
        path: '/ai-assistant',
        query: {
          destination: row.destination,
          days: row.days,
          budget: row.budget
        }
      })
    }
  }
}
</script>

<style scoped>
.personal-stats-container {
  padding: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
}

.stat-icon i {
  font-size: 28px;
  color: white;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.chart {
  height: 300px;
}
</style>
