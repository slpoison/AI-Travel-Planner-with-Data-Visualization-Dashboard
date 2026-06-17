<template>
  <div class="trip-preview-page">
    <el-card v-if="trip">
      <div class="trip-header">
        <div class="trip-cover" :style="{ backgroundImage: `url(${trip.coverImage})` }">
          <div class="trip-overlay">
            <div class="trip-badges">
              <el-tag type="success" size="medium">{{ trip.destination }}</el-tag>
              <el-tag type="warning" size="medium">{{ trip.days }}天{{ trip.nights }}夜</el-tag>
              <el-tag type="danger" size="medium">预算 ¥{{ trip.budget }}</el-tag>
            </div>
            <h1 class="trip-title">{{ trip.title }}</h1>
            <p class="trip-summary">{{ trip.summary }}</p>
          </div>
        </div>
      </div>

      <div class="trip-content">
        <div class="content-section">
          <h3><i class="el-icon-location"></i> 行程路线</h3>
          <div class="route-preview">
            {{ trip.route }}
          </div>
        </div>

        <div class="content-section">
          <h3><i class="el-icon-s-order"></i> 详细行程</h3>
          <el-timeline>
            <el-timeline-item v-for="(day, index) in getItinerary()" :key="index" :timestamp="`Day ${index + 1}`"
              placement="top" type="primary">
              <el-card>
                <h4>{{ day.theme }}</h4>
                <el-descriptions :column="2" border size="small">
                  <el-descriptions-item label="上午">{{ day.morning }}</el-descriptions-item>
                  <el-descriptions-item label="下午">{{ day.afternoon }}</el-descriptions-item>
                  <el-descriptions-item label="晚上">{{ day.evening }}</el-descriptions-item>
                  <el-descriptions-item label="预算">¥{{ day.budget }}</el-descriptions-item>
                </el-descriptions>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </div>

        <div class="content-section">
          <h3><i class="el-icon-coin"></i> 预算明细</h3>
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="budget-card">
                <div class="budget-icon"><i class="el-icon-truck"></i></div>
                <div class="budget-label">交通</div>
                <div class="budget-value">¥{{ Math.round(trip.budget * 0.15) }}</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="budget-card">
                <div class="budget-icon"><i class="el-icon-food"></i></div>
                <div class="budget-label">餐饮</div>
                <div class="budget-value">¥{{ Math.round(trip.budget * 0.3) }}</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="budget-card">
                <div class="budget-icon"><i class="el-icon-ticket"></i></div>
                <div class="budget-label">门票</div>
                <div class="budget-value">¥{{ Math.round(trip.budget * 0.35) }}</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="budget-card">
                <div class="budget-icon"><i class="el-icon-office-building"></i></div>
                <div class="budget-label">住宿</div>
                <div class="budget-value">¥{{ Math.round(trip.budget * 0.2) }}</div>
              </div>
            </el-col>
          </el-row>
          <div class="total-budget">
            <span>总预算：</span>
            <span class="amount">¥{{ trip.budget }}</span>
          </div>
        </div>

        <div class="content-section">
          <h3><i class="el-icon-warning"></i> 温馨提示</h3>
          <ul class="tips-list">
            <li>建议提前预订门票和酒店，避开周末高峰期</li>
            <li>根据天气情况准备合适的衣物和雨具</li>
            <li>热门景点建议早起错峰游览</li>
            <li>随身携带身份证件，部分景点需要实名制入园</li>
          </ul>
        </div>
      </div>

      <div class="trip-tip">
        <i class="el-icon-info"></i>
        <span>登录后可一键保存并修改此行程，创建属于你自己的旅行计划</span>
      </div>

      <div class="trip-actions">
        <el-button type="primary" size="large" @click="useTrip">
          <i class="el-icon-check"></i> 立即使用此行程
        </el-button>
        <el-button size="large" @click="$router.push('/login')">
          <i class="el-icon-user"></i> 登录后保存
        </el-button>
        <el-button size="large" @click="$router.push('/')">
          <i class="el-icon-back"></i> 返回首页
        </el-button>
      </div>
    </el-card>

    <el-card v-else class="loading-card">
      <el-skeleton :rows="10" animated></el-skeleton>
    </el-card>
  </div>
</template>

<script>
import { getRecommendedTripById } from '@/api/publicContent';
import request from '@/utils/request';

export default {
  name: 'TripPreview',
  data() {
    return {
      trip: null
    }
  },
  created() {
    this.loadTrip()
  },
  methods: {
    async loadTrip() {
      try {
        const id = this.$route.params.id
        const trip = await getRecommendedTripById(id)
        if (trip) {
          this.trip = trip
        } else {
          this.$message.error('行程不存在')
          this.$router.push('/')
        }
      } catch (error) {
        this.$message.error('加载行程失败')
        this.$router.push('/')
      }
    },
    getItinerary() {
      if (!this.trip) return []

      const destinations = {
        '广州': {
          theme: '岭南文化探索',
          morning: '陈家祠 - 欣赏岭南建筑艺术',
          afternoon: '上下九步行街 - 品尝地道美食',
          evening: '沙面 - 欧洲风情街区漫步',
          budget: 200
        },
        '北京': {
          theme: '古都文化之旅',
          morning: '天安门广场 - 升旗仪式',
          afternoon: '故宫 - 紫禁城探秘',
          evening: '王府井 - 京城小吃',
          budget: 400
        },
        '成都': {
          theme: '巴蜀休闲之旅',
          morning: '大熊猫繁育研究基地',
          afternoon: '宽窄巷子 - 老成都生活',
          evening: '锦里 - 古街夜景',
          budget: 300
        },
        '上海': {
          theme: '魔都都市风情',
          morning: '外滩 - 万国建筑博览',
          afternoon: '豫园 - 江南古典园林',
          evening: '陆家嘴 - 现代都市夜景',
          budget: 350
        },
        '厦门': {
          theme: '海岛文艺之旅',
          morning: '鼓浪屿 - 海上花园',
          afternoon: '厦门大学 - 最美校园',
          evening: '环岛路 - 海滨骑行',
          budget: 280
        },
        '丽江': {
          theme: '古城纳西风情',
          morning: '丽江古城 - 四方街',
          afternoon: '束河古镇 - 茶马古道',
          evening: '黑龙潭 - 雪山倒影',
          budget: 250
        }
      }

      const itinerary = []
      for (let i = 0; i < this.trip.days; i++) {
        const dest = destinations[this.trip.destination] || destinations['广州']
        itinerary.push({
          ...dest,
          theme: `Day ${i + 1}: ${dest.theme}`
        })
      }

      return itinerary
    },
    async useTrip() {
      const token = localStorage.getItem('token')
      if (!token) {
        this.$message.info('请先登录，登录后将自动复制此行程到您的行程列表')
        this.$router.push('/login')
        return
      }

      try {
        this.$message.info('正在创建行程...')

        const userInfo = JSON.parse(localStorage.getItem('user') || '{}')
        const userId = userInfo.userId || userInfo.id || 1

        const itineraryData = {
          userId: userId,
          destination: this.trip.destination,
          days: this.trip.days,
          budget: this.trip.budget,
          itinerary: JSON.stringify({
            title: this.trip.title,
            summary: this.trip.summary,
            route: this.trip.route,
            days: this.getItinerary()
          }),
          preferences: JSON.stringify({ source: 'recommended', tripId: this.trip.id }),
          status: 'DRAFT'
        }

        await request.post('/api/itinerary', itineraryData)

        this.$message.success('行程已保存到"我的行程"！')
        this.$router.push('/app/itineraries')
      } catch (error) {
        console.error('创建行程失败:', error)
        this.$message.error('创建行程失败：' + (error.message || '请稍后重试'))
      }
    }
  }
}
</script>

<style scoped>
.trip-preview-page {
  max-width: 1000px;
  margin: 20px auto;
  padding: 0 20px;
}

.trip-header {
  margin-bottom: 24px;
}

.trip-cover {
  position: relative;
  height: 350px;
  background-size: cover;
  background-position: center;
  border-radius: 12px;
  overflow: hidden;
}

.trip-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.8) 0%, rgba(0, 0, 0, 0.2) 100%);
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  padding: 40px;
  color: white;
}

.trip-badges {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
}

.trip-title {
  font-size: 36px;
  font-weight: 700;
  margin: 0 0 12px 0;
}

.trip-summary {
  font-size: 16px;
  margin: 0;
  opacity: 0.9;
}

.trip-content {
  margin-bottom: 24px;
}

.content-section {
  margin-bottom: 32px;
}

.content-section h3 {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.content-section h3 i {
  color: #409eff;
}

.route-preview {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
  font-size: 14px;
  line-height: 1.8;
  color: #606266;
  white-space: pre-line;
}

.tips-list {
  background: #fdf6ec;
  padding: 16px 16px 16px 36px;
  border-radius: 8px;
  color: #e6a23c;
  font-size: 14px;
  line-height: 1.8;
}

.tips-list li {
  margin: 8px 0;
}

.budget-card {
  background: white;
  border: 1px solid #ebeef5;
  border-radius: 12px;
  padding: 20px;
  text-align: center;
  transition: all 0.3s;
}

.budget-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transform: translateY(-4px);
}

.budget-icon {
  font-size: 32px;
  margin-bottom: 8px;
}

.budget-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.budget-value {
  font-size: 20px;
  font-weight: 600;
  color: #f56c6c;
}

.total-budget {
  margin-top: 20px;
  text-align: right;
  font-size: 18px;
  color: #606266;
}

.total-budget .amount {
  font-size: 28px;
  font-weight: 700;
  color: #f56c6c;
  margin-left: 8px;
}

.trip-tip {
  padding: 12px 16px;
  background: #fdf6ec;
  border-radius: 8px;
  font-size: 14px;
  color: #e6a23c;
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 24px;
}

.trip-tip i {
  font-size: 18px;
}

.trip-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
}

.loading-card {
  margin: 20px auto;
  max-width: 1000px;
}
</style>
