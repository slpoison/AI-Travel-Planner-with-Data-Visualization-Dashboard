<template>
  <div class="map-view">
    <div class="map-header">
      <h3>旅游景点地图</h3>
      <div class="map-controls">
        <el-button size="mini" :type="isSatellite ? 'primary' : 'default'" @click="toggleMapStyle" :disabled="!map">
          {{ isSatellite ? '普通模式' : '卫星模式' }}
        </el-button>
        <el-button size="mini" :type="hasLocation ? 'primary' : 'default'" @click="locateMe"
          :disabled="!map || locating">
          <i class="el-icon-location"></i> {{ locating ? '定位中...' : (hasLocation ? '重新定位' : '定位') }}
        </el-button>
        <el-button size="mini" @click="resetMap" :disabled="!map">
          重置
        </el-button>
      </div>
    </div>
    <div ref="mapContainer" id="map_container" class="map-container">
      <div v-if="mapLoading" class="map-loading">
        <i class="el-icon-loading"></i>
        <span>正在加载地图...</span>
      </div>
      <div v-else-if="mapError" class="map-error">
        <i class="el-icon-error"></i>
        <span>地图加载失败，请检查网络连接</span>
        <el-button size="mini" @click="initMap">重试</el-button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'MapView',
  data() {
    return {
      map: null,
      isSatellite: false,
      cityCenter: {
        lng: 113.280637,
        lat: 23.125178
      },
      defaultZoom: 12,
      mapLoading: false,
      mapError: false,
      locating: false,
      hasLocation: false,
      currentLocation: null,
      locationMarker: null
    }
  },
  mounted() {
    this.initMap()
  },
  beforeDestroy() {
    if (this.map && typeof this.map.destroy === 'function') {
      this.map.destroy()
    }
    // 清除地图引用
    this.map = null
    if (this.locationMarker) {
      this.locationMarker = null
    }
  },
  methods: {
    initMap() {
      this.mapLoading = true
      this.mapError = false

      const loadBMapSDK = () => {
        return new Promise((resolve, reject) => {
          if (typeof BMap !== 'undefined') {
            resolve()
            return
          }

          // 定义全局回调函数
          window.baiduMapInitCallback = () => {
            console.log('百度地图SDK加载成功')
            resolve()
          }

          const script = document.createElement('script')
          script.type = 'text/javascript'
          const baiduMapAk = localStorage.getItem('baiduMapAk') || 'tuIbQKU6XTBAJk0H1p4n5EoRwPSh214K'
          script.src = `https://api.map.baidu.com/api?v=2.0&ak=${baiduMapAk}&callback=baiduMapInitCallback`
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
            const mapContainer = document.getElementById('map_container')
            if (!mapContainer) {
              console.error('地图容器未找到')
              this.mapError = true
              this.mapLoading = false
              return
            }
            
            // 确保容器有尺寸
            if (mapContainer.offsetWidth === 0 || mapContainer.offsetHeight === 0) {
              console.warn('地图容器尺寸为0，等待重新渲染')
              setTimeout(initMapAfterLoad, 200)
              return
            }

            this.map = new BMap.Map('map_container')
            this.map.centerAndZoom(new BMap.Point(this.cityCenter.lng, this.cityCenter.lat), this.defaultZoom)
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

            this.mapLoading = false
            this.addMarkers()
          } catch (error) {
            console.error('地图初始化失败:', error)
            this.mapError = true
            this.mapLoading = false
          }
        } else {
          setTimeout(initMapAfterLoad, 200)
        }
      }

      loadBMapSDK().then(() => {
        setTimeout(initMapAfterLoad, 100)
      }).catch((error) => {
        console.error('加载SDK失败:', error)
        this.mapError = true
        this.mapLoading = false
      })
    },

    addMarkers() {
      const markers = [
        {
          position: [113.263031, 23.129114],
          title: '陈家祠',
          content: '广东最著名的祠堂建筑'
        },
        {
          position: [113.258469, 23.119129],
          title: '上下九步行街',
          content: '广州最繁华的商业街'
        },
        {
          position: [113.243565, 23.109192],
          title: '沙面',
          content: '充满欧洲风情的历史街区'
        },
        {
          position: [113.319332, 23.113889],
          title: '广州塔',
          content: '广州地标建筑'
        }
      ]

      markers.forEach(marker => {
        const point = new BMap.Point(marker.position[0], marker.position[1])
        const bmapMarker = new BMap.Marker(point)

        const infoWindow = new BMap.InfoWindow(`<div class="info-window">
          <h4>${marker.title}</h4>
          <p>${marker.content}</p>
        </div>`, {
          width: 200,
          height: 80,
          title: ''
        })

        bmapMarker.addEventListener('click', () => {
          this.map.openInfoWindow(infoWindow, point)
        })

        this.map.addOverlay(bmapMarker)
      })
    },

    toggleMapStyle() {
      this.isSatellite = !this.isSatellite
      try {
        if (this.isSatellite) {
          this.map.setMapType(BMAP_SATELLITE_MAP)
        } else {
          this.map.setMapType(BMAP_NORMAL_MAP)
        }
      } catch (e) {
        console.warn('切换地图模式失败:', e)
      }
    },

    resetMap() {
      this.map.centerAndZoom(new BMap.Point(this.cityCenter.lng, this.cityCenter.lat), this.defaultZoom)
      this.isSatellite = false
      try {
        this.map.setMapType(BMAP_NORMAL_MAP)
      } catch (e) {
        console.warn('重置地图模式失败:', e)
      }
    },

    setCenter(lng, lat, zoom = 12) {
      if (this.map) {
        this.map.centerAndZoom(new BMap.Point(lng, lat), zoom)
      }
    },

    searchPlace(keyword) {
      return new Promise((resolve, reject) => {
        const local = new BMap.LocalSearch(this.map, {
          renderOptions: { map: this.map, panel: null }
        })
        local.search(keyword)
        local.setSearchCompleteCallback((results) => {
          if (local.getStatus() === BMAP_STATUS_SUCCESS) {
            const pois = []
            for (let i = 0; i < results.getCurrentNumPois(); i++) {
              const poi = results.getPoi(i)
              pois.push({
                title: poi.title,
                address: poi.address,
                lat: poi.lat,
                lng: poi.lng
              })
            }
            resolve(pois)
          } else {
            reject(new Error('搜索失败'))
          }
        })
      })
    },

    locateMe() {
      if (this.locating) return
      
      this.locating = true
      
      // 尝试使用浏览器Geolocation API获取位置
      if (navigator.geolocation) {
        navigator.geolocation.getCurrentPosition(
          (position) => {
            this.handleLocationSuccess(position)
          },
          (error) => {
            this.handleLocationError(error)
          },
          {
            enableHighAccuracy: true,
            timeout: 10000,
            maximumAge: 0
          }
        )
      } else {
        // 如果浏览器不支持Geolocation，使用百度地图定位
        this.tryBMapLocation()
      }
    },

    handleLocationSuccess(position) {
      const lng = position.coords.longitude
      const lat = position.coords.latitude
      
      this.currentLocation = { lng, lat }
      this.hasLocation = true
      this.locating = false
      
      // 移动到用户位置
      this.map.centerAndZoom(new BMap.Point(lng, lat), 15)
      
      // 添加用户位置标记
      this.addLocationMarker(lng, lat)
      
      // 搜索附近景点
      this.searchNearbyAttractions(lng, lat)
      
      this.$emit('location-change', { lng, lat })
    },

    handleLocationError(error) {
      console.error('定位失败:', error)
      this.locating = false
      
      // 尝试使用百度地图定位作为备选方案
      this.tryBMapLocation()
    },

    tryBMapLocation() {
      if (!this.map) return
      
      const geolocation = new BMap.Geolocation()
      geolocation.getCurrentPosition(
        (result) => {
          if (geolocation.getStatus() === BMAP_STATUS_SUCCESS) {
            const lng = result.point.lng
            const lat = result.point.lat
            
            this.currentLocation = { lng, lat }
            this.hasLocation = true
            this.locating = false
            
            this.map.centerAndZoom(new BMap.Point(lng, lat), 15)
            this.addLocationMarker(lng, lat)
            this.searchNearbyAttractions(lng, lat)
            
            this.$emit('location-change', { lng, lat })
          } else {
            this.locating = false
            this.$message.warning('无法获取您的位置，请手动选择城市')
          }
        },
        { enableHighAccuracy: true }
      )
    },

    addLocationMarker(lng, lat) {
      // 移除之前的位置标记
      if (this.locationMarker) {
        this.map.removeOverlay(this.locationMarker)
      }
      
      const point = new BMap.Point(lng, lat)
      
      // 创建自定义定位标记
      const icon = new BMap.Icon('data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="%23409eff" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"%3E%3Cpath d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/%3E%3Ccircle cx="12" cy="10" r="3"/%3E%3C/svg%3E', new BMap.Size(40, 40))
      
      this.locationMarker = new BMap.Marker(point, { icon })
      this.map.addOverlay(this.locationMarker)
      
      // 添加定位提示信息窗口
      const infoWindow = new BMap.InfoWindow(`<div class="info-window">
        <h4>📍 我的位置</h4>
        <p>点击查看附近景点</p>
      </div>`, {
        width: 150,
        height: 60,
        title: ''
      })
      
      this.locationMarker.addEventListener('click', () => {
        this.map.openInfoWindow(infoWindow, point)
      })
    },

    searchNearbyAttractions(lng, lat) {
      // 在用户位置附近搜索景点
      const local = new BMap.LocalSearch(this.map, {
        renderOptions: { map: this.map, panel: null },
        pageCapacity: 10
      })
      
      const center = new BMap.Point(lng, lat)
      const radius = 3000 // 搜索半径3公里
      
      local.searchNearby('景点', center, radius)
      
      local.setSearchCompleteCallback((results) => {
        if (local.getStatus() === BMAP_STATUS_SUCCESS) {
          const count = results.getCurrentNumPois()
          if (count > 0) {
            this.$message.success(`已找到 ${count} 个附近景点`)
          }
        }
      })
    }
  }
}
</script>

<style scoped>
.map-view {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.map-header {
  padding: 12px 16px;
  background: #f5f7fa;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e4e7ed;
}

.map-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.map-controls {
  display: flex;
  gap: 8px;
}

.map-container {
  flex: 1;
  min-height: 300px;
  height: 400px;
  position: relative;
}

#map_container {
  width: 100%;
  height: 100%;
}

.map-loading,
.map-error {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #909399;
  font-size: 14px;
  gap: 8px;
}

.map-loading i,
.map-error i {
  font-size: 32px;
}

.map-error i {
  color: #f56c6c;
}

:deep(.custom-marker) {
  background: #409eff;
  color: white;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
  white-space: nowrap;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
}

:deep(.info-window) {
  padding: 8px;
}

:deep(.info-window h4) {
  margin: 0 0 8px 0;
  font-size: 14px;
  color: #303133;
}

:deep(.info-window p) {
  margin: 0;
  font-size: 12px;
  color: #606266;
}
</style>
