<template>
  <div class="attraction-detail-page">
    <el-card v-if="attractionName">
      <div class="attraction-header">
        <h1 class="attraction-title">{{ attractionName }}</h1>
        <div class="attraction-badges">
          <el-tag type="success" size="medium">{{ city }}</el-tag>
          <el-tag type="warning" size="medium">
            <i class="el-icon-star-on"></i> {{ rating }}
          </el-tag>
        </div>
      </div>

      <div class="attraction-content">
        <el-row :gutter="24">
          <el-col :span="16">
            <div class="info-section">
              <h3><i class="el-icon-info"></i> 基本信息</h3>
              <el-descriptions :column="2" border>
                <el-descriptions-item label="景点名称">{{ attractionName }}</el-descriptions-item>
                <el-descriptions-item label="所在城市">{{ city }}</el-descriptions-item>
                <el-descriptions-item label="建议游玩时长">{{ visitDuration }}</el-descriptions-item>
                <el-descriptions-item label="景点评分">{{ rating }}分</el-descriptions-item>
              </el-descriptions>
            </div>

            <div class="info-section">
              <h3><i class="el-icon-document"></i> 景点简介</h3>
              <div class="description">
                {{ description }}
              </div>
            </div>

            <div class="info-section">
              <h3><i class="el-icon-location-information"></i> 地图位置</h3>
              <div class="map-container" ref="mapRef"></div>
            </div>
          </el-col>

          <el-col :span="8">
            <div class="info-section">
              <h3><i class="el-icon-cloud"></i> 实时天气</h3>
              <div class="weather-card" v-if="weatherData">
                <div class="weather-main">
                  <div class="weather-icon">{{ getWeatherIcon(weatherData.text) }}</div>
                  <div class="weather-info">
                    <div class="temperature">{{ weatherData.temp }}°C</div>
                    <div class="weather-text">{{ weatherData.text }}</div>
                  </div>
                </div>
                <div class="weather-details">
                  <div class="detail-item">
                    <span class="label">体感温度</span>
                    <span class="value">{{ weatherData.feelsLike }}°</span>
                  </div>
                  <div class="detail-item">
                    <span class="label">湿度</span>
                    <span class="value">{{ weatherData.humidity }}%</span>
                  </div>
                </div>
              </div>
              <div v-else class="weather-loading">
                <i class="el-icon-loading"></i> 加载天气中...
              </div>
            </div>

            <div class="info-section">
              <h3><i class="el-icon-user"></i> 人流拥挤度</h3>
              <div class="crowd-card">
                <div class="crowd-indicator" :class="'crowd-' + crowdLevel">
                  <i :class="getCrowdIcon(crowdLevel)"></i>
                  <span>{{ getCrowdText(crowdLevel) }}</span>
                </div>
                <div class="crowd-tip">数据更新时间: {{ crowdUpdateTime }}</div>
              </div>
            </div>

            <div class="info-section">
              <h3><i class="el-icon-tickets"></i> 预算参考</h3>
              <div class="budget-card">
                <div class="budget-item">
                  <span class="budget-label">门票价格</span>
                  <span class="budget-value">¥{{ ticketPrice }}</span>
                </div>
                <div class="budget-item">
                  <span class="budget-label">建议游览时长</span>
                  <span class="budget-value">{{ visitDuration }}</span>
                </div>
              </div>
            </div>
          </el-col>
        </el-row>
      </div>

      <div class="attraction-actions">
        <el-button type="primary" size="large" @click="addToItinerary">
          <i class="el-icon-plus"></i> 将这个景点加入我的行程
        </el-button>
        <el-button size="large" @click="$router.push('/login')">
          <i class="el-icon-user"></i> 登录后操作
        </el-button>
        <el-button @click="$router.push('/')">返回首页</el-button>
      </div>
    </el-card>

    <el-card v-else class="loading-card">
      <el-skeleton :rows="10" animated></el-skeleton>
    </el-card>
  </div>
</template>

<script>
import axios from 'axios'

export default {
  name: 'AttractionDetail',
  data() {
    return {
      attractionName: '',
      city: '广州',
      rating: 4.5,
      description: '这里是景点的详细描述，介绍景点的历史背景、特色亮点、游玩攻略等信息。',
      visitDuration: '2-3小时',
      ticketPrice: 0,
      weatherData: null,
      crowdLevel: 'medium',
      crowdUpdateTime: new Date().toLocaleTimeString()
    }
  },
  created() {
    const name = this.$route.params.id
    this.attractionName = decodeURIComponent(name)
    this.fetchWeather()
  },
  mounted() {
    this.initMap()
  },
  methods: {
    async fetchWeather() {
      try {
        const response = await axios.get(`/api/public/weather?city=${this.city}`)
        if (response.data.code === 200) {
          this.weatherData = response.data.data
        }
      } catch (error) {
        console.error('获取天气失败:', error)
      }
    },
    initMap() {
      if (typeof AMap === 'undefined') {
        console.warn('高德地图 SDK 未加载')
        return
      }

      this.map = new AMap.Map(this.$refs.mapRef, {
        zoom: 12,
        center: [113.3189, 23.1062]
      })

      const marker = new AMap.Marker({
        position: [113.3189, 23.1062],
        title: this.attractionName
      })

      this.map.add(marker)
    },
    getWeatherIcon(text) {
      const iconMap = {
        '晴': '☀️',
        '多云': '⛅',
        '阴': '☁️',
        '小雨': '🌧️',
        '中雨': '🌧️',
        '大雨': '⛈️',
        '雪': '❄️'
      }
      return iconMap[text] || '🌤️'
    },
    getCrowdIcon(level) {
      const iconMap = {
        low: 'el-icon-circle-check',
        medium: 'el-icon-warning',
        high: 'el-icon-circle-close'
      }
      return iconMap[level] || 'el-icon-warning'
    },
    getCrowdText(level) {
      const textMap = {
        low: '舒适',
        medium: '一般',
        high: '拥挤'
      }
      return textMap[level] || '未知'
    },
    addToItinerary() {
      this.$message.info('请先登录后再进行操作')
      this.$router.push('/login')
    }
  }
}
</script>

<style scoped>
.attraction-detail-page {
  max-width: 1200px;
  margin: 20px auto;
  padding: 0 20px;
}

.attraction-header {
  text-align: center;
  margin-bottom: 24px;
  padding-bottom: 20px;
  border-bottom: 2px solid #f0f0f0;
}

.attraction-title {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
  margin: 0 0 16px 0;
}

.attraction-badges {
  display: flex;
  justify-content: center;
  gap: 12px;
}

.attraction-content {
  margin-bottom: 24px;
}

.info-section {
  margin-bottom: 24px;
}

.info-section h3 {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 16px 0;
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-section h3 i {
  color: #409eff;
}

.description {
  font-size: 15px;
  line-height: 1.8;
  color: #606266;
  text-align: justify;
  background: #f9fafc;
  padding: 16px;
  border-radius: 8px;
}

.map-container {
  width: 100%;
  height: 350px;
  border-radius: 8px;
  overflow: hidden;
}

.weather-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 20px;
  color: white;
}

.weather-main {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.weather-icon {
  font-size: 48px;
}

.weather-info .temperature {
  font-size: 32px;
  font-weight: 300;
}

.weather-info .weather-text {
  font-size: 16px;
  opacity: 0.9;
}

.weather-details {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.detail-item {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 8px;
  padding: 10px;
  text-align: center;
}

.detail-item .label {
  display: block;
  font-size: 12px;
  opacity: 0.8;
}

.detail-item .value {
  display: block;
  font-size: 16px;
  font-weight: 600;
  margin-top: 4px;
}

.weather-loading {
  padding: 40px;
  text-align: center;
  background: #f5f7fa;
  border-radius: 12px;
  color: #909399;
}

.crowd-card {
  background: #f9fafc;
  border-radius: 12px;
  padding: 20px;
  text-align: center;
}

.crowd-indicator {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  font-size: 24px;
  font-weight: 600;
}

.crowd-indicator i {
  font-size: 48px;
}

.crowd-low {
  color: #67c23a;
}

.crowd-medium {
  color: #e6a23c;
}

.crowd-high {
  color: #f56c6c;
}

.crowd-tip {
  margin-top: 12px;
  font-size: 12px;
  color: #909399;
}

.budget-card {
  background: #f9fafc;
  border-radius: 12px;
  padding: 16px;
}

.budget-item {
  display: flex;
  justify-content: space-between;
  padding: 12px 0;
  border-bottom: 1px dashed #e4e7ed;
}

.budget-item:last-child {
  border-bottom: none;
}

.budget-label {
  color: #606266;
}

.budget-value {
  font-weight: 600;
  color: #f56c6c;
}

.attraction-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
  padding-top: 24px;
  border-top: 2px solid #f0f0f0;
}

.loading-card {
  margin: 20px auto;
  max-width: 1200px;
}
</style>
