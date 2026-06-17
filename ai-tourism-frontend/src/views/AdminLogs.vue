<template>
  <div class="admin-logs-container">
    <el-card>
      <div slot="header">
        <span><i class="el-icon-document"></i> 日志查看</span>
      </div>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="操作日志" name="operation">
          <el-form :inline="true" size="small">
            <el-form-item label="用户ID">
              <el-input v-model="operationForm.userId" placeholder="输入用户ID" clearable></el-input>
            </el-form-item>
            <el-form-item label="时间范围">
              <el-date-picker
                v-model="operationForm.dateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="yyyy-MM-dd">
              </el-date-picker>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="searchOperationLogs">查询</el-button>
              <el-button @click="resetOperationSearch">重置</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="operationLogs" stripe style="width: 100%">
            <el-table-column prop="id" label="ID" width="80"></el-table-column>
            <el-table-column prop="username" label="用户名" width="120"></el-table-column>
            <el-table-column prop="operation" label="操作" width="150"></el-table-column>
            <el-table-column prop="method" label="请求方法" width="200" show-overflow-tooltip></el-table-column>
            <el-table-column prop="ip" label="IP地址" width="130"></el-table-column>
            <el-table-column prop="result" label="结果" width="100">
              <template slot-scope="scope">
                <el-tag :type="scope.row.result === 'SUCCESS' ? 'success' : 'danger'" size="small">
                  {{ scope.row.result }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="时间" width="180">
              <template slot-scope="scope">
                {{ formatDate(scope.row.createdAt) }}
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
            @current-change="handleOperationPageChange"
            :current-page="operationPagination.page"
            :page-size="operationPagination.size"
            layout="total, prev, pager, next"
            :total="operationPagination.total"
            style="margin-top: 20px;">
          </el-pagination>
        </el-tab-pane>

        <el-tab-pane label="API调用日志" name="api">
          <el-form :inline="true" size="small">
            <el-form-item label="API类型">
              <el-select v-model="apiForm.apiType" placeholder="选择类型" clearable>
                <el-option label="全部" value=""></el-option>
                <el-option label="DeepSeek" value="DEEPSEEK"></el-option>
                <el-option label="地图" value="MAP"></el-option>
                <el-option label="天气" value="WEATHER"></el-option>
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="searchApiLogs">查询</el-button>
              <el-button @click="resetApiSearch">重置</el-button>
            </el-form-item>
          </el-form>

          <el-table :data="apiLogs" stripe style="width: 100%">
            <el-table-column prop="id" label="ID" width="80"></el-table-column>
            <el-table-column prop="userId" label="用户ID" width="100"></el-table-column>
            <el-table-column prop="apiType" label="API类型" width="120"></el-table-column>
            <el-table-column prop="endpoint" label="端点" show-overflow-tooltip></el-table-column>
            <el-table-column prop="callCount" label="调用次数" width="100"></el-table-column>
            <el-table-column prop="cost" label="消耗费用" width="100">
              <template slot-scope="scope">
                ¥{{ scope.row.cost || 0 }}
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="时间" width="180">
              <template slot-scope="scope">
                {{ formatDate(scope.row.createdAt) }}
              </template>
            </el-table-column>
          </el-table>

          <el-row :gutter="20" style="margin-top: 20px;">
            <el-col :span="8">
              <el-card shadow="hover">
                <div class="api-stat">
                  <div class="stat-label">总调用次数</div>
                  <div class="stat-value">{{ apiStats.totalCalls || 0 }}</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card shadow="hover">
                <div class="api-stat">
                  <div class="stat-label">总消耗费用</div>
                  <div class="stat-value">¥{{ apiStats.totalCost || 0 }}</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card shadow="hover">
                <div class="api-stat">
                  <div class="stat-label">调用记录数</div>
                  <div class="stat-value">{{ apiStats.callCount || 0 }}</div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
import { getOperationLogs, getApiCallLogs } from '@/api/logs'

export default {
  name: 'AdminLogs',
  data() {
    return {
      activeTab: 'operation',
      operationLogs: [],
      operationForm: {
        userId: null,
        dateRange: null
      },
      operationPagination: {
        page: 1,
        size: 20,
        total: 0
      },
      apiLogs: [],
      apiForm: {
        apiType: ''
      },
      apiStats: {}
    }
  },
  created() {
    this.loadOperationLogs()
    this.loadApiLogs()
  },
  methods: {
    async loadOperationLogs() {
      try {
        const params = {
          page: this.operationPagination.page,
          size: this.operationPagination.size
        }
        if (this.operationForm.userId) {
          params.userId = this.operationForm.userId
        }
        if (this.operationForm.dateRange && this.operationForm.dateRange.length === 2) {
          params.startDate = this.operationForm.dateRange[0]
          params.endDate = this.operationForm.dateRange[1]
        }

        const data = await getOperationLogs(params)
        if (data) {
          this.operationLogs = data.logs || data.records || (Array.isArray(data) ? data : [])
          this.operationPagination.total = data.total || (Array.isArray(data) ? data.length : 0)
        }
      } catch (error) {
        console.error('加载操作日志失败:', error)
        this.$message.error('加载操作日志失败')
      }
    },
    async loadApiLogs() {
      try {
        const data = await getApiCallLogs(this.apiForm)
        if (data) {
          this.apiLogs = data.logs || data.records || (Array.isArray(data) ? data : [])
          this.apiStats = {
            totalCalls: data.totalCalls || 0,
            totalCost: data.totalCost || 0,
            callCount: data.callCount || 0
          }
        }
      } catch (error) {
        console.error('加载API调用日志失败:', error)
        this.$message.error('加载API调用日志失败')
      }
    },
    searchOperationLogs() {
      this.operationPagination.page = 1
      this.loadOperationLogs()
    },
    resetOperationSearch() {
      this.operationForm = {
        userId: null,
        dateRange: null
      }
      this.loadOperationLogs()
    },
    handleOperationPageChange(page) {
      this.operationPagination.page = page
      this.loadOperationLogs()
    },
    searchApiLogs() {
      this.loadApiLogs()
    },
    resetApiSearch() {
      this.apiForm.apiType = ''
      this.loadApiLogs()
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    }
  }
}
</script>

<style scoped>
.admin-logs-container {
  padding: 20px;
}

.api-stat {
  text-align: center;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-bottom: 10px;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
}
</style>