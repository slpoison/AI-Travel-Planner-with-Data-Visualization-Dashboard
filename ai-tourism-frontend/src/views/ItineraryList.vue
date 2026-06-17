<template>
  <div class="itinerary-container">
    <el-card>
      <div slot="header" class="card-header">
        <span><i class="el-icon-s-order"></i> 我的行程</span>
        <div>
          <el-button type="success" size="small" @click="$router.push('/app/dashboard')">
            <i class="el-icon-data-analysis"></i> 数据看板
          </el-button>
          <el-button type="primary" size="small" @click="$router.push('/app/create-itinerary')">
            <i class="el-icon-plus"></i> 新建行程
          </el-button>
        </div>
      </div>

      <!-- 行程列表 -->
      <div v-loading="loading">
        <el-empty v-if="!loading && itineraries.length === 0" description="暂无行程，快去AI对话创建吧！" />

        <div v-else class="itinerary-list">
          <el-card v-for="item in itineraries" :key="item.id" class="itinerary-item" shadow="hover">
            <div class="itinerary-header">
              <h3>{{ item.destination }}</h3>
              <el-tag size="small">{{ item.days }}天</el-tag>
            </div>

            <div class="itinerary-info">
              <p><i class="el-icon-wallet"></i> 预算：¥{{ item.budget }}</p>
              <p><i class="el-icon-time"></i> 创建时间：{{ formatDate(item.createdAt) }}</p>
            </div>

            <div class="itinerary-preview">
              <p class="preview-text">{{ item.itinerary ? formatItineraryPreview(item.itinerary) : '暂无行程详情' }}</p>
            </div>

            <div class="itinerary-actions">
              <el-button size="small" type="primary" @click="viewDetail(item)">
                <i class="el-icon-view"></i> 查看详情
              </el-button>
              <el-button size="small" type="danger" @click="handleDelete(item.id)">
                <i class="el-icon-delete"></i> 删除
              </el-button>
            </div>
          </el-card>
        </div>
      </div>

      <!-- 分页 -->
      <el-pagination v-if="total > 0" @current-change="handlePageChange" :current-page="currentPage"
        :page-size="pageSize" :total="total" layout="total, prev, pager, next"
        style="margin-top: 20px; text-align: center" />
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog title="行程详情" :visible.sync="dialogVisible" width="70%">
      <div v-if="currentItinerary" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="目的地">
            {{ currentItinerary.destination }}
          </el-descriptions-item>
          <el-descriptions-item label="天数">
            {{ currentItinerary.days }}天
          </el-descriptions-item>
          <el-descriptions-item label="预算">
            ¥{{ currentItinerary.budget }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDate(currentItinerary.createdAt) }}
          </el-descriptions-item>
        </el-descriptions>

        <div class="itinerary-content">
          <h4>行程安排：</h4>
          <div class="content-text" v-html="formatContent(currentItinerary.itinerary)"></div>
        </div>
      </div>

      <span slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="exportItinerary">
          <i class="el-icon-download"></i> 导出
        </el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { deleteItinerary, getItineraries } from '@/api/itinerary';

export default {
  name: 'ItineraryList',
  data() {
    return {
      loading: false,
      itineraries: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      dialogVisible: false,
      currentItinerary: null
    }
  },
  mounted() {
    this.loadItineraries()
  },
  methods: {
    async loadItineraries() {
      try {
        this.loading = true

        const userInfo = JSON.parse(localStorage.getItem('user') || '{}')
        const userId = userInfo.userId || userInfo.id

        const result = await getItineraries({
          userId: userId,
          page: this.currentPage,
          size: this.pageSize
        })

        const data = result.data || result
        this.itineraries = data.records || data || []
        this.total = data.total || this.itineraries.length
      } catch (error) {
        console.error('加载行程失败:', error)
      } finally {
        this.loading = false
      }
    },

    handlePageChange(page) {
      this.currentPage = page
      this.loadItineraries()
    },

    viewDetail(item) {
      this.currentItinerary = item
      this.dialogVisible = true
    },

    async handleDelete(id) {
      try {
        await this.$confirm('确定要删除这个行程吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })

        await deleteItinerary(id)
        this.$message.success('删除成功')
        this.loadItineraries()
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除失败:', error)
        }
      }
    },

    exportItinerary() {
      // 简单实现：复制到剪贴板
      const content = `
目的地：${this.currentItinerary.destination}
天数：${this.currentItinerary.days}天
预算：¥${this.currentItinerary.budget}

行程安排：
${this.formatContent(this.currentItinerary.itinerary)}
      `.trim()

      navigator.clipboard.writeText(content).then(() => {
        this.$message.success('已复制到剪贴板')
      }).catch(() => {
        this.$message.error('复制失败')
      })
    },

    formatDate(dateStr) {
      if (!dateStr) return '-'
      const date = new Date(dateStr)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    },

    formatItineraryPreview(itineraryStr) {
      if (!itineraryStr) return '暂无行程详情'
      try {
        const itinerary = JSON.parse(itineraryStr)
        let preview = ''
        
        if (itinerary.days && Array.isArray(itinerary.days)) {
          itinerary.days.forEach((dayPlan, index) => {
            if (index >= 3) return
            preview += `第${index + 1}天: ${dayPlan.morning || ''}${dayPlan.morning && dayPlan.afternoon ? '、' : ''}${dayPlan.afternoon || ''}`
            if (index < 2 && index < itinerary.days.length - 1) {
              preview += '；'
            }
          })
        } else {
          let dayCount = 1
          for (const key in itinerary) {
            if (key.startsWith('day')) {
              const dayPlan = itinerary[key]
              preview += `第${dayCount}天: ${dayPlan.morning || ''}${dayPlan.morning && dayPlan.afternoon ? '、' : ''}${dayPlan.afternoon || ''}`
              dayCount++
              if (dayCount > 3) break
              preview += '；'
            }
          }
        }
        
        if (preview) return preview.length > 100 ? preview.substring(0, 100) + '...' : preview
        if (itinerary.content) return itinerary.content.substring(0, 100) + '...'
        return JSON.stringify(itinerary).substring(0, 100) + '...'
      } catch (e) {
        return itineraryStr.substring(0, 100) + '...'
      }
    },

    formatContent(itineraryStr) {
      if (!itineraryStr) return ''
      try {
        const itinerary = JSON.parse(itineraryStr)
        let html = ''
        let dayCount = 1
        
        if (itinerary.days && Array.isArray(itinerary.days)) {
          itinerary.days.forEach((dayPlan, index) => {
            html += `<h5>第${index + 1}天</h5>`
            if (dayPlan.theme) html += `<p style="color: #409EFF; font-weight: bold;">${dayPlan.theme}</p>`
            html += `<ul>`
            if (dayPlan.morning) html += `<li><strong>上午：</strong>${dayPlan.morning}</li>`
            if (dayPlan.afternoon) html += `<li><strong>下午：</strong>${dayPlan.afternoon}</li>`
            if (dayPlan.evening) html += `<li><strong>晚上：</strong>${dayPlan.evening}</li>`
            if (dayPlan.budget) html += `<li><strong>预算：</strong>¥${dayPlan.budget}</li>`
            html += `</ul>`
          })
        }
        
        if (!html) {
          for (const key in itinerary) {
            if (key.startsWith('day')) {
              const dayPlan = itinerary[key]
              html += `<h5>第${dayCount}天</h5>`
              html += `<ul>`
              if (dayPlan.morning) html += `<li><strong>上午：</strong>${dayPlan.morning}</li>`
              if (dayPlan.afternoon) html += `<li><strong>下午：</strong>${dayPlan.afternoon}</li>`
              if (dayPlan.evening) html += `<li><strong>晚上：</strong>${dayPlan.evening}</li>`
              html += `</ul>`
              dayCount++
            }
          }
        }
        
        if (html) return html
        if (itinerary.content) return itinerary.content.replace(/\n/g, '<br>')
        return JSON.stringify(itinerary, null, 2)
      } catch (e) {
        return itineraryStr.replace(/\n/g, '<br>')
      }
    }
  }
}
</script>

<style scoped>
.itinerary-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.itinerary-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.itinerary-item {
  transition: all 0.3s;
}

.itinerary-item:hover {
  transform: translateY(-5px);
}

.itinerary-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.itinerary-header h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
}

.itinerary-info {
  margin-bottom: 15px;
}

.itinerary-info p {
  margin: 8px 0;
  color: #666;
  font-size: 14px;
}

.itinerary-info i {
  margin-right: 5px;
  color: #409EFF;
}

.itinerary-preview {
  margin-bottom: 15px;
  padding: 10px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.preview-text {
  margin: 0;
  color: #999;
  font-size: 13px;
  line-height: 1.6;
}

.itinerary-actions {
  display: flex;
  gap: 10px;
}

.detail-content {
  max-height: 60vh;
  overflow-y: auto;
}

.itinerary-content {
  margin-top: 20px;
}

.itinerary-content h4 {
  margin-bottom: 10px;
  color: #333;
}

.content-text {
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
  line-height: 1.8;
  white-space: pre-wrap;
}
</style>
