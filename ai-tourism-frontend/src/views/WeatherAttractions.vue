<template>
  <div class="weather-attractions">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="weather-card" shadow="hover">
          <div slot="header">
            <span>天气查询</span>
          </div>

          <el-select v-model="selectedCity" filterable placeholder="请输入城市名称搜索" :filter-method="filterCities"
            @change="handleCityChange" size="medium" style="width: 100%; margin-bottom: 20px;">
            <el-option v-for="city in filteredCities" :key="city.id" :label="city.name" :value="city.name">
              <span style="float: left">{{ city.name }}</span>
              <span style="float: right; color: #8492a6; font-size: 12px;">{{ city.adm1 }}</span>
            </el-option>
          </el-select>

          <div v-if="currentWeather" class="weather-info">
            <div class="weather-main">
              <div class="weather-temp">{{ currentWeather.temp }}°</div>
              <div class="weather-text">{{ currentWeather.text }}</div>
            </div>

            <el-row :gutter="10" class="weather-details">
              <el-col :span="12">
                <div class="detail-item">
                  <i class="el-icon-orange"></i>
                  <span>体感温度</span>
                  <strong>{{ currentWeather.feelsLike }}°</strong>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="detail-item">
                  <i class="el-icon-heavy-rain"></i>
                  <span>湿度</span>
                  <strong>{{ currentWeather.humidity }}%</strong>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="detail-item">
                  <i class="el-icon-wind"></i>
                  <span>风向</span>
                  <strong>{{ currentWeather.windDir }}</strong>
                </div>
              </el-col>
              <el-col :span="12">
                <div class="detail-item">
                  <i class="el-icon-tickets"></i>
                  <span>风速</span>
                  <strong>{{ currentWeather.windScale }}级</strong>
                </div>
              </el-col>
            </el-row>

            <div class="weather-tip" v-if="weatherTip">
              <i class="el-icon-info"></i>
              {{ weatherTip }}
            </div>
          </div>

          <div v-else-if="loading" class="weather-loading">
            <i class="el-icon-loading"></i>
            <span>加载天气中...</span>
          </div>

          <div v-else class="weather-empty">
            <i class="el-icon-cloudy"></i>
            <span>请选择城市查询天气</span>
          </div>
        </el-card>

        <el-card class="forecast-card" shadow="hover" v-if="forecast" style="margin-top: 20px;">
          <div slot="header">
            <span>未来{{ forecast.daily ? forecast.daily.length : 3 }}天预报</span>
          </div>
          <div class="forecast-list">
            <div v-for="(day, index) in forecast.daily" :key="index" class="forecast-item">
              <span class="forecast-date">{{ formatDate(day.date, index) }}</span>
              <span class="forecast-text">{{ day.textDay }}</span>
              <span class="forecast-temp">{{ day.tempMin }}° ~ {{ day.tempMax }}°</span>
            </div>
          </div>
        </el-card>

        <el-card class="hourly-card" shadow="hover" style="margin-top: 20px;">
          <div slot="header">
            <span>逐小时预报</span>
            <el-select v-model="hourlyRange" size="mini" style="float: right; width: 100px;"
              @change="loadHourlyWeather">
              <el-option label="24小时" value="24h"></el-option>
              <el-option label="72小时" value="72h"></el-option>
              <el-option label="168小时" value="168h"></el-option>
            </el-select>
          </div>
          <div class="hourly-weather" v-if="hourlyWeather.length > 0">
            <div class="hourly-scroll">
              <div v-for="(hour, index) in hourlyWeather" :key="index" class="hourly-item">
                <div class="hourly-time">{{ formatHour(hour.time) }}</div>
                <div class="hourly-icon">{{ getWeatherEmoji(hour.text) }}</div>
                <div class="hourly-temp">{{ hour.temp }}°</div>
                <div class="hourly-wind">{{ hour.windScale }}级</div>
              </div>
            </div>
          </div>
          <div v-else-if="hourlyLoading" class="hourly-loading">
            <i class="el-icon-loading"></i> 加载中...
          </div>
          <div v-else class="hourly-empty">
            <i class="el-icon-cloudy"></i>
            <span>请选择城市查看逐小时预报</span>
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card class="map-card" shadow="hover">
          <div slot="header">
            <span>{{ selectedCity || '全国' }}热门景点</span>
          </div>
          <div class="attractions-grid" v-if="attractions.length > 0">
            <div v-for="attraction in filteredAttractions.slice(0, 6)" :key="attraction.id"
              class="attraction-mini-item">
              <div class="attraction-mini-image"
                :style="{ backgroundImage: attraction.imageUrl ? `url(${attraction.imageUrl})` : 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' }">
              </div>
              <div class="attraction-mini-info">
                <h4>{{ attraction.name }}</h4>
                <p>{{ attraction.category }}</p>
              </div>
            </div>
          </div>
          <div v-else class="hourly-empty">
            <i class="el-icon-location"></i>
            <span>请选择城市查看热门景点</span>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="attractions-card" shadow="hover" style="margin-top: 20px;">
      <div slot="header">
        <span>{{ selectedCity || '全国' }}热门景点推荐</span>
        <el-select v-model="categoryFilter" placeholder="景点分类" size="mini" clearable
          style="float: right; width: 120px;">
          <el-option label="全部" value=""></el-option>
          <el-option label="历史文化" value="历史文化"></el-option>
          <el-option label="自然风光" value="自然风光"></el-option>
          <el-option label="美食" value="美食"></el-option>
          <el-option label="娱乐" value="娱乐"></el-option>
        </el-select>
      </div>

      <div v-if="attractions.length > 0" class="attractions-grid">
        <div v-for="attraction in filteredAttractions" :key="attraction.id" class="attraction-item"
          @click="showOnMap(attraction)">
          <div class="attraction-image"
            :style="{ backgroundImage: attraction.imageUrl ? `url(${attraction.imageUrl})` : 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' }">
            <el-tag size="mini" type="success" class="attraction-category">{{ attraction.category }}</el-tag>
          </div>
          <div class="attraction-info">
            <h4>{{ attraction.name }}</h4>
            <p class="attraction-address">
              <i class="el-icon-location"></i>
              {{ attraction.city }} · {{ attraction.address || '详情地址' }}
            </p>
            <div class="attraction-meta">
              <span v-if="attraction.rating">
                <i class="el-icon-star-on"></i>
                {{ attraction.rating }}
              </span>
              <span v-if="attraction.ticketPrice > 0">
                <i class="el-icon-coin"></i>
                ¥{{ attraction.ticketPrice }}
              </span>
              <span v-if="attraction.visitDuration">
                <i class="el-icon-time"></i>
                约{{ attraction.visitDuration }}小时
              </span>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="attractions-empty">
        <i class="el-icon-picture-outline"></i>
        <span>暂无景点数据</span>
      </div>
    </el-card>
  </div>
</template>

<script>
import request from '@/utils/request';

export default {
  name: 'WeatherAttractions',
  data() {
    return {
      selectedCity: '',
      filteredCities: [],
      categoryFilter: '',
      currentWeather: null,
      forecast: null,
      weatherTip: '',
      loading: false,
      hourlyWeather: [],
      hourlyRange: '24h',
      hourlyLoading: false,
      attractions: [],
      markers: [],
      cityCoordinates: {
        '北京': { lng: 116.407394, lat: 39.904211 },
        '上海': { lng: 121.473701, lat: 31.230416 },
        '广州': { lng: 113.264385, lat: 23.129163 },
        '深圳': { lng: 114.085947, lat: 22.547 },
        '杭州': { lng: 120.155070, lat: 30.274085 },
        '成都': { lng: 104.066541, lat: 30.572269 },
        '重庆': { lng: 106.551556, lat: 29.563010 },
        '武汉': { lng: 114.305539, lat: 30.592759 },
        '西安': { lng: 108.946295, lat: 34.341574 },
        '南京': { lng: 118.796870, lat: 32.060254 },
        '天津': { lng: 117.200983, lat: 39.134114 },
        '苏州': { lng: 120.585315, lat: 31.298886 },
        '郑州': { lng: 113.650823, lat: 34.756610 },
        '长沙': { lng: 112.938814, lat: 28.228209 },
        '青岛': { lng: 120.382640, lat: 36.067082 },
        '济南': { lng: 116.994117, lat: 36.667543 },
        '大连': { lng: 121.614624, lat: 38.914020 },
        '厦门': { lng: 118.089423, lat: 24.479833 },
        '福州': { lng: 119.296472, lat: 26.074507 },
        '昆明': { lng: 102.712250, lat: 25.040609 },
        '贵阳': { lng: 106.630184, lat: 26.647661 },
        '南宁': { lng: 108.366960, lat: 22.817002 },
        '海口': { lng: 110.199890, lat: 20.044140 },
        '太原': { lng: 112.548879, lat: 37.870590 },
        '石家庄': { lng: 114.514862, lat: 38.042307 },
        '哈尔滨': { lng: 126.534967, lat: 45.803755 },
        '长春': { lng: 125.326675, lat: 43.896804 },
        '兰州': { lng: 103.834304, lat: 36.061380 },
        '乌鲁木齐': { lng: 87.617737, lat: 43.826630 },
        '拉萨': { lng: 91.114500, lat: 29.652000 },
        '呼和浩特': { lng: 111.765617, lat: 40.817498 },
        '银川': { lng: 106.232480, lat: 38.486440 },
        '西宁': { lng: 101.778205, lat: 36.617134 }
      },
      popularCities: [
        { id: '101010100', name: '北京', adm1: '北京市', lat: '39.90499', lon: '116.40529' },
        { id: '101020100', name: '上海', adm1: '上海市', lat: '31.23171', lon: '121.47264' },
        { id: '101280101', name: '广州', adm1: '广东省', lat: '23.12911', lon: '113.26438' },
        { id: '101280601', name: '深圳', adm1: '广东省', lat: '22.54700', lon: '114.08595' },
        { id: '101210101', name: '杭州', adm1: '浙江省', lat: '30.27408', lon: '120.15517' },
        { id: '101270101', name: '成都', adm1: '四川省', lat: '30.57281', lon: '104.06680' },
        { id: '101040100', name: '重庆', adm1: '重庆市', lat: '29.43163', lon: '106.91230' },
        { id: '101200101', name: '武汉', adm1: '湖北省', lat: '30.59285', lon: '114.30555' },
        { id: '101110101', name: '西安', adm1: '陕西省', lat: '34.26198', lon: '108.94630' },
        { id: '101190101', name: '南京', adm1: '江苏省', lat: '32.06029', lon: '118.79690' },
        { id: '101030100', name: '天津', adm1: '天津市', lat: '39.12558', lon: '117.19087' },
        { id: '101190401', name: '苏州', adm1: '江苏省', lat: '31.29888', lon: '120.58531' },
        { id: '101180101', name: '郑州', adm1: '河南省', lat: '34.74661', lon: '113.65082' },
        { id: '101250101', name: '长沙', adm1: '湖南省', lat: '28.22820', lon: '112.93881' },
        { id: '101120201', name: '青岛', adm1: '山东省', lat: '36.06708', lon: '120.38264' },
        { id: '101230201', name: '厦门', adm1: '福建省', lat: '24.47983', lon: '118.08942' },
        { id: '101290101', name: '昆明', adm1: '云南省', lat: '25.04060', lon: '102.71225' },
        { id: '101280701', name: '珠海', adm1: '广东省', lat: '22.27650', lon: '113.56270' }
      ]
    }
  },
  computed: {
    filteredAttractions() {
      if (!this.categoryFilter) {
        return this.attractions
      }
      return this.attractions.filter(a => a.category === this.categoryFilter)
    }
  },
  mounted() {
    this.filteredCities = this.popularCities
    this.initMap()
    this.loadAttractions()
  },
  beforeDestroy() {
    if (this.map && typeof this.map.destroy === 'function') {
      this.map.destroy()
    }
    // 清除地图引用
    this.map = null
  },
  methods: {
    filterCities(query) {
      if (!query) {
        this.filteredCities = this.popularCities
        return
      }
      this.filteredCities = this.popularCities.filter(city =>
        city.name.toLowerCase().includes(query.toLowerCase())
      )
    },

    async handleCityChange(cityName) {
      this.loading = true
      await this.getWeather(cityName)
      this.loading = false
      this.loadHourlyWeather()
      this.loadAttractions(cityName)
    },

    async getWeather(cityName) {
      try {
        const data = await request.get(`/api/weather/current?city=${encodeURIComponent(cityName)}`)
        this.currentWeather = data
        this.generateWeatherTip(data)
      } catch (error) {
        console.error('获取天气失败:', error)
        this.$message.error('获取天气失败，请稍后重试')
      }

      try {
        const data = await request.get(`/api/weather/3d?city=${encodeURIComponent(cityName)}`)
        this.forecast = data
      } catch (error) {
        console.error('获取预报失败:', error)
      }
    },

    async loadHourlyWeather() {
      if (!this.selectedCity) {
        this.hourlyWeather = []
        return
      }
      this.hourlyLoading = true
      try {
        const data = await request.get(`/api/weather/hourly?city=${encodeURIComponent(this.selectedCity)}&hours=${this.hourlyRange}`)
        this.hourlyWeather = data.hourly || []
      } catch (error) {
        console.error('获取逐小时预报失败:', error)
        this.hourlyWeather = []
      } finally {
        this.hourlyLoading = false
      }
    },

    formatHour(timeStr) {
      if (!timeStr) return ''
      const date = new Date(timeStr)
      const hours = date.getHours().toString().padStart(2, '0')
      const minutes = date.getMinutes().toString().padStart(2, '0')
      return `${hours}:${minutes}`
    },

    getWeatherEmoji(text) {
      if (!text) return '☀️'
      const weatherMap = {
        '晴': '☀️', '多云': '⛅', '阴': '☁️', '小雨': '🌧️', '中雨': '🌧️',
        '大雨': '⛈️', '暴雨': '⛈️', '雷阵雨': '⛈️', '小雪': '🌨️', '中雪': '❄️',
        '大雪': '❄️', '暴雪': '❄️', '雾': '🌫️', '霾': '🌫️', '沙尘': '💨',
        '阵雨': '🌦️', '阵雪': '🌨️', '冻雨': '🌨️', '雨夹雪': '🌨️'
      }
      return weatherMap[text] || '🌤️'
    },

    generateWeatherTip(weather) {
      const temp = parseInt(weather.temp)
      const text = weather.text
      const windScale = parseInt(weather.windScale)

      let tip = ''
      if (temp > 30) {
        tip = '天气炎热，建议携带防晒用品，多补充水分'
      } else if (temp < 10) {
        tip = '天气较冷，建议穿着保暖衣物'
      } else if (temp >= 10 && temp <= 25) {
        tip = '天气舒适，适合户外活动'
      }

      if (text.includes('雨') || text.includes('雪')) {
        tip += '，请携带雨具'
      }

      if (windScale >= 6) {
        tip += '，风力较大，请注意安全'
      }

      this.weatherTip = tip
    },

    formatDate(dateStr, index) {
      if (index === 0) return '今天'
      if (index === 1) return '明天'
      const date = new Date(dateStr)
      const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
      return weekDays[date.getDay()]
    },

    initMap() {
      const loadBMapSDK = () => {
        return new Promise((resolve, reject) => {
          if (typeof BMap !== 'undefined') {
            resolve()
            return
          }

          // 定义全局回调函数
          window.baiduMapAttractionInitCallback = () => {
            console.log('百度地图SDK加载成功')
            resolve()
          }

          const script = document.createElement('script')
          script.type = 'text/javascript'
          const baiduMapAk = localStorage.getItem('baiduMapAk') || 'tuIbQKU6XTBAJk0H1p4n5EoRwPSh214K'
          script.src = `https://api.map.baidu.com/api?v=2.0&ak=${baiduMapAk}&callback=baiduMapAttractionInitCallback`
          script.onerror = (error) => {
            console.error('百度地图SDK加载失败:', error)
            reject(new Error('地图加载失败'))
          }
          document.head.appendChild(script)
        })
      }

      const initMapAfterLoad = () => {
        if (typeof BMap !== 'undefined') {
          try {
            // 确保地图容器存在
            const mapContainer = document.getElementById('attraction_map')
            if (!mapContainer) {
              console.error('地图容器未找到')
              return
            }
            
            // 确保容器有尺寸
            if (mapContainer.offsetWidth === 0 || mapContainer.offsetHeight === 0) {
              console.warn('地图容器尺寸为0，等待重新渲染')
              setTimeout(initMapAfterLoad, 200)
              return
            }

            this.map = new BMap.Map('attraction_map')
            this.map.centerAndZoom(new BMap.Point(116.404, 39.915), 12)
            this.map.enableScrollWheelZoom(true)
            
            // 尝试添加控件，如果失败就跳过
            try {
              if (BMap.ScaleControl) {
                this.map.addControl(new BMap.ScaleControl())
              }
            } catch (e) {
              console.warn('添加ScaleControl失败:', e)
            }
            
            try {
              if (BMap.NavigationControl) {
                this.map.addControl(new BMap.NavigationControl())
              }
            } catch (e) {
              console.warn('添加NavigationControl失败:', e)
            }
          } catch (error) {
            console.error('地图初始化失败:', error)
          }
        } else {
          setTimeout(initMapAfterLoad, 200)
        }
      }

      loadBMapSDK().then(() => {
        setTimeout(initMapAfterLoad, 100)
      }).catch((error) => {
        console.error('加载SDK失败:', error)
      })
    },

    centerOnCity() {
      if (!this.selectedCity || !this.map) return

      const coords = this.cityCoordinates[this.selectedCity]
      if (coords) {
        this.map.centerAndZoom(new BMap.Point(coords.lng, coords.lat), 12)
      } else {
        this.map.centerAndZoom(new BMap.Point(116.404, 39.915), 10)
      }
    },

    setMapType(type) {
      if (!this.map) return
      this.mapType = type
      this.map.setMapType(window.BMap[type])
    },

    async loadAttractions(cityName) {
      try {
        const params = cityName ? `?city=${encodeURIComponent(cityName)}&page=1&size=50` : '?page=1&size=50'
        const pageData = await request.get(`/api/attractions${params}`)
        this.attractions = pageData.records || pageData || []
        this.updateMapMarkers()
      } catch (error) {
        console.error('获取景点失败:', error)
        this.attractions = []
        this.updateMapMarkers()
      }
    },

    updateMapMarkers() {
      if (!this.map) return

      this.markers.forEach(marker => this.map.removeOverlay(marker))
      this.markers = []

      this.attractions.forEach(attraction => {
        if (attraction.longitude && attraction.latitude) {
          const point = new BMap.Point(
            parseFloat(attraction.longitude),
            parseFloat(attraction.latitude)
          )

          const marker = new BMap.Marker(point)

          const infoWindow = new BMap.InfoWindow(`
            <div class="map-info-window">
              <h4>${attraction.name}</h4>
              <p>${attraction.city} · ${attraction.category}</p>
              <p>评分: ${attraction.rating || '暂无'}</p>
              <p>门票: ${attraction.ticketPrice > 0 ? '¥' + attraction.ticketPrice : '免费'}</p>
            </div>
          `, { width: 200, height: 100 })

          marker.addEventListener('click', () => {
            this.map.openInfoWindow(infoWindow, point)
          })

          this.map.addOverlay(marker)
          this.markers.push(marker)
        }
      })
    },

    showOnMap(attraction) {
      if (!this.map) return

      if (attraction.longitude && attraction.latitude) {
        this.map.centerAndZoom(
          new BMap.Point(
            parseFloat(attraction.longitude),
            parseFloat(attraction.latitude)
          ),
          15
        )
      } else {
        this.$message.warning('该景点暂无坐标信息')
      }
    }
  }
}
</script>

<style scoped>
.weather-attractions {
  padding: 20px;
}

.weather-card,
.forecast-card,
.map-card,
.attractions-card {
  border-radius: 12px;
}

.weather-info {
  padding: 10px 0;
}

.weather-main {
  text-align: center;
  padding: 20px 0;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
  margin-bottom: 20px;
}

.weather-temp {
  font-size: 48px;
  font-weight: bold;
}

.weather-text {
  font-size: 18px;
  margin-top: 5px;
}

.weather-details {
  margin-top: 15px;
}

.detail-item {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 8px;
  margin-bottom: 10px;
  text-align: center;
}

.detail-item i {
  display: block;
  font-size: 20px;
  color: #409eff;
  margin-bottom: 5px;
}

.detail-item span {
  display: block;
  font-size: 12px;
  color: #909399;
}

.detail-item strong {
  display: block;
  font-size: 14px;
  color: #303133;
  margin-top: 3px;
}

.weather-tip {
  margin-top: 15px;
  padding: 10px;
  background: #fdf6ec;
  border-radius: 8px;
  color: #e6a23c;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.weather-loading,
.weather-empty {
  text-align: center;
  padding: 40px 0;
  color: #909399;
}

.weather-loading i,
.weather-empty i {
  font-size: 48px;
  display: block;
  margin-bottom: 10px;
}

.forecast-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.forecast-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 8px;
}

.forecast-date {
  font-weight: 600;
  color: #303133;
  width: 50px;
}

.forecast-text {
  flex: 1;
  text-align: center;
  color: #606266;
}

.forecast-temp {
  color: #409eff;
  font-weight: 600;
}

.hourly-weather {
  width: 100%;
  height: 280px;
  overflow: hidden;
}

.hourly-scroll {
  display: flex;
  overflow-x: auto;
  gap: 10px;
  padding: 10px 0;
  height: 100%;
}

.hourly-scroll::-webkit-scrollbar {
  height: 6px;
}

.hourly-scroll::-webkit-scrollbar-thumb {
  background: #dcdfe6;
  border-radius: 3px;
}

.hourly-item {
  flex-shrink: 0;
  width: 90px;
  padding: 12px 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: white;
  text-align: center;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.hourly-time {
  font-size: 13px;
  font-weight: 600;
}

.hourly-icon {
  font-size: 28px;
  margin: 4px 0;
}

.hourly-temp {
  font-size: 20px;
  font-weight: bold;
}

.hourly-wind {
  font-size: 11px;
  opacity: 0.9;
}

.hourly-humidity {
  font-size: 11px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 3px;
}

.hourly-loading,
.hourly-empty {
  height: 280px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 14px;
}

.hourly-loading i,
.hourly-empty i {
  font-size: 48px;
  margin-bottom: 10px;
}

.attractions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.attraction-mini-item {
  display: flex;
  gap: 10px;
  padding: 10px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.attraction-mini-item:hover {
  background: #e4e7ed;
  transform: translateX(5px);
}

.attraction-mini-image {
  width: 60px;
  height: 60px;
  border-radius: 8px;
  background-size: cover;
  background-position: center;
  flex-shrink: 0;
}

.attraction-mini-info {
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.attraction-mini-info h4 {
  margin: 0 0 4px 0;
  font-size: 14px;
  color: #303133;
}

.attraction-mini-info p {
  margin: 0;
  font-size: 12px;
  color: #909399;
}

.attraction-item {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
  border: 1px solid #ebeef5;
}

.attraction-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
}

.attraction-image {
  height: 150px;
  background-size: cover;
  background-position: center;
  position: relative;
}

.attraction-category {
  position: absolute;
  top: 10px;
  right: 10px;
}

.attraction-info {
  padding: 15px;
}

.attraction-info h4 {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #303133;
}

.attraction-address {
  font-size: 12px;
  color: #909399;
  margin: 0 0 10px 0;
  display: flex;
  align-items: center;
  gap: 4px;
}

.attraction-meta {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #606266;
}

.attraction-meta span {
  display: flex;
  align-items: center;
  gap: 3px;
}

.attraction-meta .el-icon-star-on {
  color: #f56c6c;
}

.attractions-empty {
  text-align: center;
  padding: 60px 0;
  color: #909399;
}

.attractions-empty i {
  font-size: 64px;
  display: block;
  margin-bottom: 15px;
}

:deep(.map-info-window) {
  padding: 5px;
}

:deep(.map-info-window h4) {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: #303133;
}

:deep(.map-info-window p) {
  margin: 3px 0;
  font-size: 12px;
  color: #606266;
}
</style>
