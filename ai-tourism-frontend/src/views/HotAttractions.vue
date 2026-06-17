<template>
  <div class="hot-attractions">
    <div class="page-header">
      <h1><i class="el-icon-fire"></i> 热门景点分布</h1>
      <p>探索全国各省份城市的热门旅游景点</p>
    </div>

    <div class="filter-section">
      <el-row :gutter="20">
        <el-col :span="8">
          <el-select v-model="selectedProvince" placeholder="选择省份" @change="handleProvinceChange">
            <el-option label="全部省份" value="" />
            <el-option v-for="province in provinces" :key="province" :label="province" :value="province" />
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-select v-model="selectedCity" placeholder="选择城市" :disabled="!selectedProvince">
            <el-option label="全部城市" value="" />
            <el-option v-for="city in cities" :key="city" :label="city" :value="city" />
          </el-select>
        </el-col>
        <el-col :span="8">
          <el-select v-model="selectedCategory" placeholder="选择类型">
            <el-option label="全部类型" value="" />
            <el-option v-for="category in categories" :key="category" :label="category" :value="category" />
          </el-select>
        </el-col>
      </el-row>
    </div>

    <div class="action-bar">
      <el-button type="primary" @click="loadAttractions">
        <i class="el-icon-search"></i> 查询景点
      </el-button>
      <el-button type="success" @click="saveAttractions">
        <i class="el-icon-download"></i> 保存到数据库
      </el-button>
      <el-button type="warning" @click="loadAllAttractions">
        <i class="el-icon-refresh"></i> 加载全部
      </el-button>
    </div>

    <div class="stats-row">
      <el-statistic title="当前查询景点数" :value="filteredAttractions.length" />
      <el-statistic title="累计景点数" :value="totalAttractions" />
      <el-statistic title="覆盖省份" :value="provinces.length" />
      <el-statistic title="覆盖城市" :value="totalCities" />
    </div>

    <div class="attractions-grid">
      <el-card
        v-for="attraction in filteredAttractions"
        :key="attraction.name + '-' + attraction.city"
        class="attraction-card"
        @click="goToDetail(attraction)"
      >
        <div class="card-image">
          <img :src="attraction.imageUrl" :alt="attraction.name" @error="handleImageError($event)" />
          <div class="rating-badge">
            <i class="el-icon-star"></i> {{ attraction.rating }}
          </div>
        </div>
        <div class="card-content">
          <div class="card-header">
            <h3>{{ attraction.name }}</h3>
            <span class="category-tag">{{ attraction.category }}</span>
          </div>
          <div class="card-info">
            <span class="location">
              <i class="el-icon-map-marker"></i> {{ attraction.city }}
            </span>
            <span class="price">
              <i class="el-icon-money"></i> 
              {{ attraction.ticketPrice ? attraction.ticketPrice + '元' : '免费' }}
            </span>
          </div>
          <p class="card-desc">{{ attraction.description }}</p>
          <div class="card-footer">
            <span class="visit-time">
              <i class="el-icon-clock"></i> 建议游玩 {{ Math.floor(attraction.visitDuration / 60) }}小时
            </span>
            <el-button type="text" class="view-detail">查看详情 <i class="el-icon-arrow-right"></i></el-button>
          </div>
        </div>
      </el-card>
    </div>

    <div v-if="filteredAttractions.length === 0" class="empty-state">
      <i class="el-icon-location-outline"></i>
      <p>暂无景点数据</p>
      <el-button type="primary" @click="loadAllAttractions">点击加载全部景点</el-button>
    </div>

    <div class="pagination-section">
      <el-pagination
        :current-page="currentPage"
        :page-size="pageSize"
        :total="filteredAttractions.length"
        :page-sizes="[12, 24, 36, 48]"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
  </div>
</template>

<script>
import {
  getProvinces,
  getCities,
  crawlAttractionsByCity,
  crawlAttractionsByProvince,
  crawlAllAttractions,
  saveAttractionsByProvince,
  saveAllAttractions
} from '@/api/attraction'

export default {
  name: 'HotAttractions',
  data() {
    return {
      provinces: [],
      cities: [],
      categories: ['历史古迹', '自然景观', '主题乐园', '地标建筑', '园林景观', '文化场馆', '购物商圈', '海滨浴场'],
      selectedProvince: '',
      selectedCity: '',
      selectedCategory: '',
      attractions: [],
      currentPage: 1,
      pageSize: 12,
      totalAttractions: 0,
      totalCities: 0
    }
  },
  computed: {
    filteredAttractions() {
      let result = this.attractions

      if (this.selectedProvince) {
        result = result.filter(a => {
          const provinceCities = this.provinceCityMap[this.selectedProvince] || []
          return provinceCities.includes(a.city)
        })
      }

      if (this.selectedCity) {
        result = result.filter(a => a.city === this.selectedCity)
      }

      if (this.selectedCategory) {
        result = result.filter(a => a.category === this.selectedCategory)
      }

      return result
    },
    paginatedAttractions() {
      const start = (this.currentPage - 1) * this.pageSize
      const end = start + this.pageSize
      return this.filteredAttractions.slice(start, end)
    },
    provinceCityMap() {
      const map = {}
      const provinceCities = {
        '北京': ['北京'],
        '上海': ['上海'],
        '广东': ['广州', '深圳', '珠海', '佛山'],
        '浙江': ['杭州', '宁波', '温州', '绍兴'],
        '江苏': ['南京', '苏州', '无锡', '常州'],
        '四川': ['成都', '重庆', '绵阳', '乐山'],
        '云南': ['昆明', '大理', '丽江', '香格里拉'],
        '陕西': ['西安', '咸阳', '宝鸡', '延安'],
        '河南': ['郑州', '洛阳', '开封', '安阳'],
        '山东': ['济南', '青岛', '烟台', '威海'],
        '湖南': ['长沙', '张家界', '岳阳', '衡阳'],
        '湖北': ['武汉', '宜昌', '襄阳', '荆州'],
        '福建': ['福州', '厦门', '泉州', '漳州'],
        '安徽': ['合肥', '黄山', '芜湖', '安庆'],
        '江西': ['南昌', '九江', '景德镇', '上饶'],
        '广西': ['南宁', '桂林', '北海', '柳州'],
        '贵州': ['贵阳', '遵义', '安顺', '凯里'],
        '甘肃': ['兰州', '敦煌', '嘉峪关', '天水'],
        '新疆': ['乌鲁木齐', '喀什', '伊犁', '吐鲁番'],
        '西藏': ['拉萨', '日喀则', '林芝', '山南']
      }
      return provinceCities
    }
  },
  async created() {
    await this.loadProvinces()
    await this.loadAllAttractions()
  },
  methods: {
    async loadProvinces() {
      try {
        const res = await getProvinces()
        if (res.code === 200) {
          this.provinces = res.data
        }
      } catch (error) {
        console.error('加载省份失败:', error)
      }
    },
    async handleProvinceChange() {
      this.selectedCity = ''
      if (this.selectedProvince) {
        try {
          const res = await getCities(this.selectedProvince)
          if (res.code === 200) {
            this.cities = res.data
          }
        } catch (error) {
          console.error('加载城市失败:', error)
        }
      } else {
        this.cities = []
      }
    },
    async loadAttractions() {
      try {
        if (this.selectedCity) {
          const res = await crawlAttractionsByCity(this.selectedCity)
          if (res.code === 200) {
            this.attractions = res.data
          }
        } else if (this.selectedProvince) {
          const res = await crawlAttractionsByProvince(this.selectedProvince)
          if (res.code === 200) {
            this.attractions = res.data
          }
        } else {
          await this.loadAllAttractions()
        }
        this.updateStats()
      } catch (error) {
        console.error('加载景点失败:', error)
        this.$message.error('加载景点失败')
      }
    },
    async loadAllAttractions() {
      try {
        const res = await crawlAllAttractions()
        if (res.code === 200) {
          this.attractions = []
          Object.values(res.data).forEach(provinceAttractions => {
            this.attractions.push(...provinceAttractions)
          })
          this.updateStats()
        }
      } catch (error) {
        console.error('加载全部景点失败:', error)
        this.$message.error('加载全部景点失败')
      }
    },
    async saveAttractions() {
      try {
        let res
        if (this.selectedProvince) {
          res = await saveAttractionsByProvince(this.selectedProvince)
        } else {
          res = await saveAllAttractions()
        }
        if (res.code === 200) {
          this.$message.success(res.data)
        }
      } catch (error) {
        console.error('保存景点失败:', error)
        this.$message.error('保存景点失败')
      }
    },
    updateStats() {
      this.totalAttractions = this.attractions.length
      const citySet = new Set(this.attractions.map(a => a.city))
      this.totalCities = citySet.size
    },
    handleSizeChange(val) {
      this.pageSize = val
      this.currentPage = 1
    },
    handleCurrentChange(val) {
      this.currentPage = val
    },
    handleImageError(event) {
      event.target.src = 'data:image/svg+xml,%3Csvg xmlns="http://www.w3.org/2000/svg" width="400" height="250" viewBox="0 0 400 250"%3E%3Crect fill="%23f5f5f5" width="400" height="250"/%3E%3Ctext fill="%23999" font-family="sans-serif" font-size="14" x="50%25" y="50%25" text-anchor="middle" dy=".3em"%3E景点图片%3C/text%3E%3C/svg%3E'
    },
    goToDetail(attraction) {
      this.$router.push({
        path: '/attraction/detail',
        query: {
          name: attraction.name,
          city: attraction.city
        }
      })
    }
  }
}
</script>

<style scoped>
.hot-attractions {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-header h1 {
  font-size: 28px;
  color: #303133;
  margin: 0 0 10px 0;
}

.page-header p {
  color: #909399;
  margin: 0;
}

.filter-section {
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  margin-bottom: 20px;
}

.action-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.stats-row {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.stats-row .el-statistic {
  flex: 1;
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  text-align: center;
}

.attractions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(380px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.attraction-card {
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 12px;
  overflow: hidden;
}

.attraction-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.card-image {
  position: relative;
  height: 180px;
  overflow: hidden;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.rating-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  background: rgba(0, 0, 0, 0.6);
  color: #ffd700;
  padding: 4px 10px;
  border-radius: 16px;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 4px;
}

.card-content {
  padding: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.category-tag {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
}

.card-info {
  display: flex;
  gap: 16px;
  margin-bottom: 10px;
}

.location, .price {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #606266;
}

.card-desc {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #909399;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.visit-time {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #c0c4cc;
}

.view-detail {
  color: #667eea;
  font-size: 13px;
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
}

.empty-state i {
  font-size: 64px;
  color: #e4e7ed;
  margin-bottom: 20px;
}

.empty-state p {
  color: #909399;
  margin: 0 0 20px 0;
}

.pagination-section {
  display: flex;
  justify-content: center;
  padding: 20px;
}

@media (max-width: 768px) {
  .attractions-grid {
    grid-template-columns: 1fr;
  }
  
  .stats-row {
    flex-direction: column;
  }
  
  .action-bar {
    flex-wrap: wrap;
  }
}
</style>