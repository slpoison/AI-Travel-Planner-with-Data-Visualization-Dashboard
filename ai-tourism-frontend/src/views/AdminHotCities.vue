<template>
  <div class="admin-hot-cities">
    <el-row :gutter="20">
      <!-- 左侧编辑区 -->
      <el-col :span="15">
        <el-card>
          <div slot="header" class="card-header">
            <span><i class="el-icon-map-location"></i> 热门城市管理</span>
            <div class="header-buttons">
              <el-button size="small" type="success" @click="syncFromStats">
                <i class="el-icon-refresh"></i> 从统计数据同步
              </el-button>
              <el-button size="small" type="primary" @click="publishToHomepage">
                <i class="el-icon-upload"></i> 发布到首页
              </el-button>
            </div>
          </div>

          <!-- 统计数据区域 -->
          <div class="stats-section">
            <h4>📊 自动统计数据（基于用户行程）</h4>
            <el-table :data="statsCities" stripe style="width: 100%" max-height="200">
              <el-table-column prop="rank" label="排名" width="60"></el-table-column>
              <el-table-column prop="cityName" label="城市" width="120"></el-table-column>
              <el-table-column prop="planCount" label="规划次数" width="100"></el-table-column>
              <el-table-column label="操作" width="100">
                <template slot-scope="scope">
                  <el-button size="mini" type="text" @click="addFromStats(scope.row)">添加</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <el-divider></el-divider>

          <!-- 已配置城市列表 -->
          <div class="configured-section">
            <h4>✨ 已配置热门城市（拖拽调整顺序）</h4>
            <el-table 
              :data="hotCities" 
              stripe 
              style="width: 100%"
              row-class-name="drag-row"
            >
              <el-table-column label="顺序" width="60">
                <template slot-scope="scope">
                  <i class="el-icon-menu" style="cursor: move; color: #ccc;"></i>
                  {{ scope.$index + 1 }}
                </template>
              </el-table-column>
              <el-table-column prop="cityName" label="城市" width="120"></el-table-column>
              <el-table-column prop="recommendPhrase" label="推荐语" width="180">
                <template slot-scope="scope">
                  <el-input 
                    v-model="scope.row.recommendPhrase" 
                    size="small" 
                    placeholder="输入推荐语"
                    @blur="updateCity(scope.row)"
                  ></el-input>
                </template>
              </el-table-column>
              <el-table-column prop="planCount" label="规划次数" width="100"></el-table-column>
              <el-table-column prop="imageUrl" label="封面图" width="200">
                <template slot-scope="scope">
                  <el-input 
                    v-model="scope.row.imageUrl" 
                    size="small" 
                    placeholder="图片URL"
                    @blur="updateCity(scope.row)"
                  ></el-input>
                </template>
              </el-table-column>
              <el-table-column label="操作" width="120">
                <template slot-scope="scope">
                  <el-button size="mini" type="danger" @click="removeCity(scope.$index)">删除</el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>

          <!-- 添加城市表单 -->
          <el-divider></el-divider>
          <div class="add-section">
            <h4>➕ 添加新城市</h4>
            <el-form :inline="true" size="small">
              <el-form-item label="城市名称">
                <el-input v-model="newCity.cityName" placeholder="城市名称" style="width: 150px;"></el-input>
              </el-form-item>
              <el-form-item label="推荐语">
                <el-input v-model="newCity.recommendPhrase" placeholder="如：美食之都" style="width: 150px;"></el-input>
              </el-form-item>
              <el-form-item label="封面图">
                <el-input v-model="newCity.imageUrl" placeholder="图片URL" style="width: 200px;"></el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="addCity">添加</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧预览区 -->
      <el-col :span="9">
        <el-card>
          <div slot="header">
            <span><i class="el-icon-eye"></i> 首页预览效果</span>
          </div>
          <div class="preview-container">
            <div class="preview-header">
              <h3>🔥 热门推荐</h3>
              <span class="preview-subtitle">精选热门城市，开启精彩旅程</span>
            </div>
            <div class="preview-grid">
              <div 
                v-for="(city, index) in hotCities.slice(0, 6)" 
                :key="index" 
                class="preview-card"
              >
                <div class="preview-image" :style="{ backgroundImage: `url(${city.imageUrl})` }">
                  <div class="preview-rank">{{ index + 1 }}</div>
                </div>
                <div class="preview-info">
                  <h4>{{ city.cityName }}</h4>
                  <span class="preview-tag">{{ city.recommendPhrase }}</span>
                  <span class="preview-count">已规划 {{ city.planCount }} 次</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: 'AdminHotCities',
  data() {
    return {
      // 统计数据（模拟）
      statsCities: [
        { rank: 1, cityName: '北京', planCount: 128 },
        { rank: 2, cityName: '上海', planCount: 96 },
        { rank: 3, cityName: '广州', planCount: 85 },
        { rank: 4, cityName: '成都', planCount: 72 },
        { rank: 5, cityName: '杭州', planCount: 68 },
        { rank: 6, cityName: '深圳', planCount: 56 },
        { rank: 7, cityName: '重庆', planCount: 48 },
        { rank: 8, cityName: '西安', planCount: 42 },
        { rank: 9, cityName: '厦门', planCount: 38 },
        { rank: 10, cityName: '南京', planCount: 35 }
      ],
      // 已配置的热门城市
      hotCities: [
        { cityName: '北京', recommendPhrase: '历史名城', planCount: 128, imageUrl: 'https://images.unsplash.com/photo-1477959858617-67f85cf4f1df?w=300&h=200&fit=crop' },
        { cityName: '上海', recommendPhrase: '魔都魅力', planCount: 96, imageUrl: 'https://images.unsplash.com/photo-1501785888041-af3ef285b470?w=300&h=200&fit=crop' },
        { cityName: '广州', recommendPhrase: '美食之都', planCount: 85, imageUrl: 'https://images.unsplash.com/photo-1556912164-568a0acd976?w=300&h=200&fit=crop' },
        { cityName: '成都', recommendPhrase: '休闲之都', planCount: 72, imageUrl: 'https://images.unsplash.com/photo-1537996194471-e657df975ab4?w=300&h=200&fit=crop' },
        { cityName: '杭州', recommendPhrase: '人间天堂', planCount: 68, imageUrl: 'https://images.unsplash.com/photo-1448630360428-65456885c650?w=300&h=200&fit=crop' },
        { cityName: '重庆', recommendPhrase: '山城雾都', planCount: 48, imageUrl: 'https://images.unsplash.com/photo-1534351590666-13e3e96b5017?w=300&h=200&fit=crop' }
      ],
      // 新城市表单
      newCity: {
        cityName: '',
        recommendPhrase: '',
        imageUrl: ''
      }
    }
  },
  methods: {
    // 从统计数据添加城市
    addFromStats(city) {
      if (this.hotCities.find(c => c.cityName === city.cityName)) {
        this.$message.warning('该城市已在列表中')
        return
      }
      this.hotCities.push({
        cityName: city.cityName,
        recommendPhrase: this.getDefaultPhrase(city.cityName),
        planCount: city.planCount,
        imageUrl: this.getDefaultImage(city.cityName)
      })
      this.$message.success('添加成功')
    },

    // 更新城市信息
    updateCity(city) {
      this.$message.success('已自动保存')
    },

    // 删除城市
    removeCity(index) {
      this.$confirm('确定要删除该城市吗？', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.hotCities.splice(index, 1)
        this.$message.success('删除成功')
      })
    },

    // 添加新城市
    addCity() {
      if (!this.newCity.cityName) {
        this.$message.warning('请输入城市名称')
        return
      }
      if (this.hotCities.find(c => c.cityName === this.newCity.cityName)) {
        this.$message.warning('该城市已在列表中')
        return
      }
      this.hotCities.push({
        cityName: this.newCity.cityName,
        recommendPhrase: this.newCity.recommendPhrase || '热门城市',
        planCount: 0,
        imageUrl: this.newCity.imageUrl || this.getDefaultImage(this.newCity.cityName)
      })
      this.newCity = { cityName: '', recommendPhrase: '', imageUrl: '' }
      this.$message.success('添加成功')
    },

    // 从统计数据同步
    syncFromStats() {
      this.$confirm('确定要从统计数据同步吗？将重置城市顺序，但保留已设置的推荐语。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }).then(() => {
        const existingPhrases = {}
        const existingImages = {}
        this.hotCities.forEach(city => {
          existingPhrases[city.cityName] = city.recommendPhrase
          existingImages[city.cityName] = city.imageUrl
        })

        this.hotCities = this.statsCities.map(city => ({
          cityName: city.cityName,
          recommendPhrase: existingPhrases[city.cityName] || this.getDefaultPhrase(city.cityName),
          planCount: city.planCount,
          imageUrl: existingImages[city.cityName] || this.getDefaultImage(city.cityName)
        }))
        this.$message.success('同步成功')
      })
    },

    // 发布到首页
    publishToHomepage() {
      if (this.hotCities.length === 0) {
        this.$message.warning('请先添加城市')
        return
      }
      this.$confirm('确定要发布到首页吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'success'
      }).then(() => {
        // 模拟发布
        localStorage.setItem('hotCities', JSON.stringify(this.hotCities))
        this.$message.success('发布成功！首页已更新')
      })
    },

    // 获取默认推荐语
    getDefaultPhrase(city) {
      const phrases = {
        '北京': '历史名城',
        '上海': '魔都魅力',
        '广州': '美食之都',
        '成都': '休闲之都',
        '杭州': '人间天堂',
        '深圳': '创新之城',
        '重庆': '山城雾都',
        '西安': '古都风韵',
        '厦门': '文艺之城',
        '南京': '六朝古都'
      }
      return phrases[city] || '热门城市'
    },

    // 获取默认图片
    getDefaultImage(city) {
      const images = {
        '北京': 'https://images.unsplash.com/photo-1477959858617-67f85cf4f1df?w=300&h=200&fit=crop',
        '上海': 'https://images.unsplash.com/photo-1501785888041-af3ef285b470?w=300&h=200&fit=crop',
        '广州': 'https://images.unsplash.com/photo-1556912164-568a0acd976?w=300&h=200&fit=crop',
        '成都': 'https://images.unsplash.com/photo-1537996194471-e657df975ab4?w=300&h=200&fit=crop',
        '杭州': 'https://images.unsplash.com/photo-1448630360428-65456885c650?w=300&h=200&fit=crop',
        '深圳': 'https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?w=300&h=200&fit=crop',
        '重庆': 'https://images.unsplash.com/photo-1534351590666-13e3e96b5017?w=300&h=200&fit=crop',
        '西安': 'https://images.unsplash.com/photo-1534351590666-13e3e96b5017?w=300&h=200&fit=crop',
        '厦门': 'https://images.unsplash.com/photo-1513407030348-c983a97b98d8?w=300&h=200&fit=crop',
        '南京': 'https://images.unsplash.com/photo-1506905925346-21bda4d32df4?w=300&h=200&fit=crop'
      }
      return images[city] || 'https://images.unsplash.com/photo-1488646953014-85cb44e25828?w=300&h=200&fit=crop'
    }
  }
}
</script>

<style scoped>
.admin-hot-cities {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-buttons {
  display: flex;
  gap: 8px;
}

.stats-section, .configured-section, .add-section {
  margin-bottom: 15px;
}

.stats-section h4, .configured-section h4, .add-section h4 {
  margin-bottom: 12px;
  color: #333;
  font-size: 15px;
}

.drag-row {
  cursor: move;
}

/* 预览区域 */
.preview-container {
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 12px;
  padding: 20px;
}

.preview-header {
  text-align: center;
  margin-bottom: 20px;
}

.preview-header h3 {
  margin: 0 0 8px 0;
  font-size: 20px;
  font-weight: 600;
  color: #333;
}

.preview-subtitle {
  font-size: 14px;
  color: #999;
}

.preview-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.preview-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.preview-image {
  height: 120px;
  background-size: cover;
  background-position: center;
  position: relative;
}

.preview-rank {
  position: absolute;
  top: 8px;
  left: 8px;
  background: rgba(255, 255, 255, 0.9);
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  color: #667eea;
}

.preview-info {
  padding: 12px;
}

.preview-info h4 {
  margin: 0 0 6px 0;
  font-size: 15px;
  font-weight: 600;
  color: #333;
}

.preview-tag {
  display: inline-block;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  margin-right: 8px;
}

.preview-count {
  font-size: 12px;
  color: #999;
}
</style>
