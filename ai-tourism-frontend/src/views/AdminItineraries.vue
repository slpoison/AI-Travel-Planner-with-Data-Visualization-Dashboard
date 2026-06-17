<template>
  <div class="admin-itineraries-container">
    <el-card>
      <div slot="header">
        <span><i class="el-icon-s-order"></i> 行程审核管理</span>
        <div class="header-actions">
          <el-button 
            size="small" 
            type="danger" 
            :disabled="selectedIds.length === 0"
            @click="batchDelete"
          >
            <i class="el-icon-delete"></i> 批量删除
          </el-button>
        </div>
      </div>

      <el-form :inline="true" size="small">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="输入用户名" clearable></el-input>
        </el-form-item>
        <el-form-item label="目的地">
          <el-input v-model="searchForm.destination" placeholder="输入目的地" clearable></el-input>
        </el-form-item>
        <el-form-item label="创建时间">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="yyyy-MM-dd"
            value-format="yyyy-MM-dd"
          ></el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchItineraries">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table 
        :data="itineraryList" 
        stripe 
        style="width: 100%"
        :row-key="row => row.id"
        :selectable="row => row.status !== 'DELETED'"
        @selection-change="handleSelectionChange"
      >
        <el-table-column type="selection" width="55"></el-table-column>
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="userId" label="用户ID" width="100"></el-table-column>
        <el-table-column prop="username" label="用户名" width="120"></el-table-column>
        <el-table-column prop="destination" label="目的地" width="120"></el-table-column>
        <el-table-column prop="days" label="天数" width="80"></el-table-column>
        <el-table-column prop="budget" label="预算" width="100">
          <template slot-scope="scope">
            ¥{{ scope.row.budget || 0 }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusTag(scope.row.status)" size="small">
              {{ getStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="viewDetail(scope.row)">查看详情</el-button>
            <el-button 
              v-if="scope.row.status !== 'DELETED'" 
              size="mini" 
              type="warning" 
              @click="markViolation(scope.row)"
            >
              标记违规
            </el-button>
            <el-button 
              size="mini" 
              type="danger" 
              @click="deleteItinerary(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pagination.page"
        :page-sizes="[10, 20, 50]"
        :page-size="pagination.size"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
        style="margin-top: 20px;">
      </el-pagination>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog title="行程详情" :visible.sync="detailVisible" width="700px">
      <div v-if="currentItinerary" class="itinerary-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="行程ID">{{ currentItinerary.id }}</el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ currentItinerary.userId }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ currentItinerary.username }}</el-descriptions-item>
          <el-descriptions-item label="目的地">{{ currentItinerary.destination }}</el-descriptions-item>
          <el-descriptions-item label="天数">{{ currentItinerary.days }}天</el-descriptions-item>
          <el-descriptions-item label="预算">¥{{ currentItinerary.budget }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTag(currentItinerary.status)" size="small">
              {{ getStatusLabel(currentItinerary.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatDate(currentItinerary.createdAt) }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top: 20px;">
          <h4>行程JSON内容</h4>
          <pre class="json-content">{{ currentItinerary.content || '{}' }}</pre>
        </div>
      </div>
      <div slot="footer">
        <el-button @click="detailVisible = false">关闭</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getAllItineraries, deleteItinerary, updateItineraryStatus } from '@/api/itinerary'

export default {
  name: 'AdminItineraries',
  data() {
    return {
      itineraryList: [],
      searchForm: {
        username: '',
        destination: '',
        dateRange: []
      },
      pagination: {
        page: 1,
        size: 10,
        total: 0
      },
      selectedIds: [],
      detailVisible: false,
      currentItinerary: null
    }
  },
  created() {
    this.loadItineraries()
  },
  methods: {
    async loadItineraries() {
      try {
        const params = {
          page: this.pagination.page,
          size: this.pagination.size
        }
        if (this.searchForm.username) {
          params.username = this.searchForm.username
        }
        if (this.searchForm.destination) {
          params.destination = this.searchForm.destination
        }
        if (this.searchForm.dateRange && this.searchForm.dateRange.length === 2) {
          params.startDate = this.searchForm.dateRange[0]
          params.endDate = this.searchForm.dateRange[1]
        }

        const data = await getAllItineraries(params)
        if (data) {
          if (Array.isArray(data)) {
            this.itineraryList = data
            this.pagination.total = data.length
          } else if (data.records) {
            this.itineraryList = data.records
            this.pagination.total = data.total || data.records.length
          } else {
            this.itineraryList = []
            this.pagination.total = 0
          }
        }
      } catch (error) {
        console.error('加载行程列表失败:', error)
        this.$message.error('加载行程列表失败')
      }
    },
    searchItineraries() {
      this.pagination.page = 1
      this.loadItineraries()
    },
    resetSearch() {
      this.searchForm = {
        username: '',
        destination: '',
        dateRange: []
      }
      this.selectedIds = []
      this.loadItineraries()
    },
    handleSizeChange(size) {
      this.pagination.size = size
      this.loadItineraries()
    },
    handleCurrentChange(page) {
      this.pagination.page = page
      this.loadItineraries()
    },
    handleSelectionChange(val) {
      this.selectedIds = val.map(item => item.id)
    },
    viewDetail(row) {
      this.currentItinerary = row
      this.detailVisible = true
    },
    markViolation(row) {
      this.$confirm(`确定要将行程「${row.id}」标记为违规吗？`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await updateItineraryStatus(row.id, 'DELETED')
          this.$message.success('标记成功')
          this.loadItineraries()
        } catch (error) {
          this.$message.error('标记失败')
        }
      })
    },
    deleteItinerary(row) {
      this.$confirm(`确定要删除行程「${row.id}」吗？`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await deleteItinerary(row.id)
          this.$message.success('删除成功')
          this.loadItineraries()
        } catch (error) {
          this.$message.error('删除失败')
        }
      })
    },
    batchDelete() {
      this.$confirm(`确定要删除选中的 ${this.selectedIds.length} 条行程吗？`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'danger'
      }).then(async () => {
        try {
          for (const id of this.selectedIds) {
            await deleteItinerary(id)
          }
          this.$message.success('批量删除成功')
          this.selectedIds = []
          this.loadItineraries()
        } catch (error) {
          this.$message.error('批量删除失败')
        }
      })
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    },
    getStatusLabel(status) {
      const map = {
        'DRAFT': '草稿',
        'CONFIRMED': '已确认',
        'COMPLETED': '已完成',
        'DELETED': '已删除(违规)'
      }
      return map[status] || status
    },
    getStatusTag(status) {
      const map = {
        'DRAFT': 'info',
        'CONFIRMED': 'success',
        'COMPLETED': 'primary',
        'DELETED': 'danger'
      }
      return map[status] || 'info'
    }
  }
}
</script>

<style scoped>
.admin-itineraries-container {
  padding: 20px;
}

.header-actions {
  float: right;
}

.json-content {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
  max-height: 300px;
  overflow-y: auto;
  font-size: 13px;
  color: #666;
}
</style>
