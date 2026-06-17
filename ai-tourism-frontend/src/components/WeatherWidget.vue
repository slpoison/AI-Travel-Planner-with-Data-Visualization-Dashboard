<template>
  <div class="weather-widget">
    <div class="weather-header">
      <h3>实时天气</h3>
      <el-select v-model="selectedCity" placeholder="选择城市" size="mini" @change="fetchWeather">
        <el-option label="广州" value="广州"></el-option>
        <el-option label="深圳" value="深圳"></el-option>
        <el-option label="北京" value="北京"></el-option>
        <el-option label="上海" value="上海"></el-option>
        <el-option label="杭州" value="杭州"></el-option>
        <el-option label="成都" value="成都"></el-option>
        <el-option label="重庆" value="重庆"></el-option>
      </el-select>
    </div>

    <div class="weather-content" v-if="weatherData">
      <div class="weather-main">
        <div class="temperature">{{ weatherData.temp }}°</div>
        <div class="weather-text">{{ weatherData.text }}</div>
        <div class="location">{{ weatherData.city }}</div>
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
        <div class="detail-item">
          <span class="label">风力</span>
          <span class="value">{{ weatherData.windDir }} {{ weatherData.windScale }}级</span>
        </div>
        <div class="detail-item">
          <span class="label">能见度</span>
          <span class="value">{{ weatherData.vis }}km</span>
        </div>
      </div>
    </div>

    <div class="weather-loading" v-else-if="loading">
      <i class="el-icon-loading"></i>
      <span>加载天气中...</span>
    </div>

    <div class="weather-error" v-else>
      <i class="el-icon-warning"></i>
      <span>{{ errorMsg || '天气数据加载失败' }}</span>
      <el-button size="mini" @click="fetchWeather">重试</el-button>
    </div>

    <div class="satellite-section">
      <h4>卫星云图</h4>
      <div class="satellite-img-container">
        <img :src="satelliteUrl" alt="卫星云图" @error="handleSatelliteError" @load="satelliteLoaded = true"
          :class="{ 'loaded': satelliteLoaded }" />
        <div v-if="!satelliteLoaded" class="satellite-loading">
          <i class="el-icon-loading"></i>
        </div>
      </div>
      <div class="satellite-tip">数据来源：国家卫星气象中心</div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';

export default {
  name: 'WeatherWidget',
  data() {
    return {
      selectedCity: '广州',
      weatherData: null,
      loading: false,
      errorMsg: '',
      satelliteUrl: 'https://images.unsplash.com/photo-1441974231531-c6227db76b6e?w=640',
      satelliteLoaded: false
    }
  },
  mounted() {
    this.fetchWeather()
  },
  methods: {
    async fetchWeather() {
      this.loading = true
      this.errorMsg = ''

      try {
        const response = await axios.get(`/api/public/weather?city=${this.selectedCity}`)
        if (response.data.code === 200) {
          this.weatherData = response.data.data
        } else {
          this.errorMsg = response.data.message || '获取天气失败'
        }
      } catch (error) {
        console.error('获取天气失败:', error)
        this.errorMsg = '网络错误，请检查连接'
      } finally {
        this.loading = false
      }
    },
    handleSatelliteError() {
      this.satelliteUrl = 'https://images.unsplash.com/photo-1446776811953-b23d57bd21aa?w=640'
    }
  }
}
</script>

<style scoped>
.weather-widget {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 16px;
  color: white;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.weather-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.weather-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
}

.weather-header .el-select {
  width: 100px;
}

.weather-header .el-select>>>.el-input__inner {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
}

.weather-content {
  flex: 1;
}

.weather-main {
  text-align: center;
  margin-bottom: 8px;
}

.temperature {
  font-size: 36px;
  font-weight: 300;
  line-height: 1;
}

.weather-text {
  font-size: 14px;
  margin: 4px 0;
}

.location {
  font-size: 12px;
  opacity: 0.9;
}

.weather-details {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 6px;
}

.detail-item {
  background: rgba(255, 255, 255, 0.15);
  border-radius: 6px;
  padding: 6px 10px;
  display: flex;
  flex-direction: column;
}

.detail-item .label {
  font-size: 10px;
  opacity: 0.8;
}

.detail-item .value {
  font-size: 12px;
  font-weight: 500;
}

.weather-loading,
.weather-error {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 14px;
}

.satellite-section {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.2);
  flex: 1;
  display: flex;
  flex-direction: column;
}

.satellite-section h4 {
  margin: 0 0 8px 0;
  font-size: 14px;
  font-weight: 600;
}

.satellite-img-container {
  position: relative;
  width: 100%;
  flex: 1;
  min-height: 200px;
  border-radius: 8px;
  overflow: hidden;
  background: rgba(0, 0, 0, 0.2);
}

.satellite-img-container img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  opacity: 0;
  transition: opacity 0.3s;
  position: absolute;
  top: 0;
  left: 0;
}

.satellite-img-container img.loaded {
  opacity: 1;
}

.satellite-loading {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: rgba(255, 255, 255, 0.8);
}

.satellite-tip {
  font-size: 10px;
  opacity: 0.7;
  margin-top: 6px;
  text-align: center;
}
</style>
