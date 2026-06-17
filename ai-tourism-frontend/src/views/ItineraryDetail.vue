<template>
  <div class="itinerary-detail-container">
    <el-card v-if="itinerary">
      <div slot="header">
        <span><i class="el-icon-s-order"></i> 行程详情</span>
        <el-button size="small" style="float: right;" @click="$router.back()">返回</el-button>
      </div>

      <div class="itinerary-info">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="目的地">{{ itinerary.destination }}</el-descriptions-item>
          <el-descriptions-item label="行程天数">{{ itinerary.days }}天</el-descriptions-item>
          <el-descriptions-item label="预算">¥{{ itinerary.budget || 0 }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDate(itinerary.createdAt) }}</el-descriptions-item>
        </el-descriptions>
      </div>

      <el-divider></el-divider>

      <div class="weather-section" v-if="weatherData">
        <h3><i class="el-icon-cloud"></i> 目的地天气</h3>
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card class="weather-card">
              <div class="weather-icon">{{ getWeatherIcon(weatherData.text) }}</div>
              <div class="weather-temp">{{ weatherData.temp }}°C</div>
              <div class="weather-text">{{ weatherData.text }}</div>
            </el-card>
          </el-col>
          <el-col :span="18">
            <el-descriptions :column="4" border>
              <el-descriptions-item label="体感温度">{{ weatherData.feelsLike }}°C</el-descriptions-item>
              <el-descriptions-item label="风向">{{ weatherData.windDir }} {{ weatherData.windScale
              }}级</el-descriptions-item>
              <el-descriptions-item label="湿度">{{ weatherData.humidity }}%</el-descriptions-item>
              <el-descriptions-item label="能见度">{{ weatherData.vis }}km</el-descriptions-item>
            </el-descriptions>
          </el-col>
        </el-row>

        <div class="daily-weather" v-if="dailyWeather">
          <h4>未来3天预报</h4>
          <el-row :gutter="20">
            <el-col :span="8" v-for="(day, index) in dailyWeather.daily" :key="index">
              <el-card class="daily-card">
                <div class="daily-date">{{ formatWeatherDate(day.fxDate) }}</div>
                <div class="daily-icon">{{ getWeatherIcon(day.textDay) }}</div>
                <div class="daily-temp">{{ day.tempMin }}° ~ {{ day.tempMax }}°</div>
                <div class="daily-text">{{ day.textDay }}</div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </div>

      <el-divider></el-divider>

      <div class="itinerary-content">
        <h3>行程安排</h3>
        <div class="itinerary-text" v-html="formattedItinerary"></div>
      </div>

      <el-divider></el-divider>

      <div class="itinerary-actions">
        <el-button type="primary" @click="regenerate">重新规划</el-button>
        <el-button @click="exportAsText">导出为文本</el-button>
        <el-button @click="exportAsHtml">导出为HTML</el-button>
      </div>
    </el-card>

    <el-empty v-else-if="loading" description="加载中..."></el-empty>
    <el-empty v-else-if="notFound" description="行程不存在"></el-empty>
    <el-empty v-else description="行程不存在"></el-empty>
  </div>
</template>

<script>
import { exportAsHtml as exportHtml, exportAsText as exportText } from '@/api/export';
import { getItineraryDetail } from '@/api/itinerary';
import { getCurrentWeather, getDailyWeather } from '@/api/weather';

export default {
  name: 'ItineraryDetail',
  data() {
    return {
      itinerary: null,
      weatherData: null,
      dailyWeather: null,
      loading: true,
      notFound: false
    }
  },
  computed: {
    formattedItinerary() {
      if (!this.itinerary || !this.itinerary.itinerary) {
        return '<p style="text-align: center; color: #999;">暂无行程安排</p>'
      }

      try {
        const itineraryStr = this.itinerary.itinerary
        const itinerary = JSON.parse(itineraryStr)
        let html = ''
        
        // 检查是否有days数组（智能行程推荐的格式）
        if (itinerary.days && Array.isArray(itinerary.days)) {
          itinerary.days.forEach((dayPlan, index) => {
            html += `<div class="day-block"><h4>第${index + 1}天${dayPlan.theme ? '：' + dayPlan.theme : ''}</h4>`
            if (dayPlan.morning) html += `<p><strong>上午：</strong>${dayPlan.morning}</p>`
            if (dayPlan.afternoon) html += `<p><strong>下午：</strong>${dayPlan.afternoon}</p>`
            if (dayPlan.evening) html += `<p><strong>晚上：</strong>${dayPlan.evening}</p>`
            if (dayPlan.budget) html += `<p><strong>预算：</strong>¥${dayPlan.budget}</p>`
            html += `</div>`
          })
        }
        // 检查是否有day1/day2格式（旧格式）
        else {
          for (const [day, content] of Object.entries(itinerary)) {
            if (day.startsWith('day')) {
              html += `<div class="day-block"><h4>${day}</h4>`
              if (typeof content === 'object') {
                if (content.morning) html += `<p><strong>上午：</strong>${content.morning}</p>`
                if (content.afternoon) html += `<p><strong>下午：</strong>${content.afternoon}</p>`
                if (content.evening) html += `<p><strong>晚上：</strong>${content.evening}</p>`
              } else {
                html += `<p>${content}</p>`
              }
              html += `</div>`
            }
          }
        }
        
        // 如果没有解析出内容，返回原始内容
        if (!html) {
          if (itinerary.content) {
            return `<p>${itinerary.content.replace(/\n/g, '<br>')}</p>`
          }
          return `<p>${JSON.stringify(itinerary, null, 2).replace(/\n/g, '<br>')}</p>`
        }
        
        return html
      } catch (e) {
        // 如果不是JSON格式，直接返回原文
        return `<p>${itineraryStr.replace(/\n/g, '<br>')}</p>`
      }
    }
  },
  created() {
    this.loadItinerary()
  },
  methods: {
    async loadItinerary() {
      this.loading = true
      this.notFound = false
      try {
        const id = this.$route.params.id
        const itinerary = await getItineraryDetail(id)
        if (itinerary) {
          this.itinerary = itinerary
          await this.loadWeather()
        } else {
          this.notFound = true
        }
      } catch (error) {
        this.notFound = true
        console.error('加载行程详情失败:', error)
      } finally {
        this.loading = false
      }
    },
    async loadWeather() {
      if (!this.itinerary || !this.itinerary.destination) return

      try {
        try {
          const currentRes = await getCurrentWeather(this.itinerary.destination)
          if (currentRes) {
            this.weatherData = currentRes
          }
        } catch (e) {
          console.log('加载天气信息失败', e)
        }

        try {
          const dailyRes = await getDailyWeather(this.itinerary.destination)
          if (dailyRes) {
            this.dailyWeather = dailyRes
          }
        } catch (e) {
          console.log('加载天气预报失败', e)
        }
      } catch (error) {
        console.log('加载天气信息失败', error)
      }
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    },
    formatWeatherDate(dateStr) {
      const date = new Date(dateStr)
      const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
      return weekDays[date.getDay()]
    },
    getWeatherIcon(text) {
      if (!text) return '🌤️'
      const iconMap = {
        '晴': '☀️',
        '多云': '⛅',
        '阴': '☁️',
        '小雨': '🌧️',
        '中雨': '🌧️',
        '大雨': '⛈️',
        '暴雨': '⛈️',
        '雪': '❄️',
        '雾': '🌫️',
        '雷阵雨': '⛈️',
        '冰雹': '🧊'
      }
      for (const [key, icon] of Object.entries(iconMap)) {
        if (text.includes(key)) {
          return icon
        }
      }
      return '🌤️'
    },
    regenerate() {
      this.$router.push({
        path: '/ai-assistant',
        query: {
          destination: this.itinerary.destination,
          days: this.itinerary.days,
          budget: this.itinerary.budget
        }
      })
    },
    async exportAsText() {
      try {
        const res = await exportText(this.itinerary.id)
        const blob = new Blob([res], { type: 'text/plain;charset=utf-8' })
        this.downloadBlob(blob, `itinerary_${this.itinerary.destination}.txt`)
      } catch (error) {
        this.$message.error('导出失败')
      }
    },
    async exportAsHtml() {
      try {
        const res = await exportHtml(this.itinerary.id)
        const blob = new Blob([res], { type: 'text/html;charset=utf-8' })
        this.downloadBlob(blob, `itinerary_${this.itinerary.destination}.html`)
      } catch (error) {
        this.$message.error('导出失败')
      }
    },
    downloadBlob(blob, filename) {
      const url = window.URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = filename
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      window.URL.revokeObjectURL(url)
    }
  }
}
</script>

<style scoped>
.itinerary-detail-container {
  padding: 20px;
}

.itinerary-info {
  margin-bottom: 15px;
}

.weather-section {
  margin-bottom: 20px;
}

.weather-card {
  text-align: center;
}

.weather-icon {
  font-size: 48px;
  margin-bottom: 10px;
}

.weather-temp {
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
}

.weather-text {
  color: #606266;
}

.daily-weather {
  margin-top: 15px;
}

.daily-card {
  text-align: center;
}

.daily-date {
  color: #909399;
  font-size: 12px;
}

.daily-icon {
  font-size: 24px;
  margin: 10px 0;
}

.daily-temp {
  font-weight: bold;
  color: #303133;
}

.daily-text {
  font-size: 12px;
  color: #606266;
}

.itinerary-content {
  margin-bottom: 15px;
}

.itinerary-text {
  white-space: pre-wrap;
  background: #f9fafc;
  padding: 15px;
  border-radius: 8px;
  min-height: 200px;
}

.day-block {
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px dashed #dcdfe6;
}

.day-block:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.day-block h4 {
  color: #409EFF;
  margin-bottom: 8px;
}

.itinerary-actions {
  text-align: right;
}

.itinerary-actions button {
  margin-left: 10px;
}
</style>