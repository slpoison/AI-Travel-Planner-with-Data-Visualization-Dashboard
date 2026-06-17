<template>
  <div class="admin-feedbacks-container">
    <el-card>
      <div slot="header">
        <span><i class="el-icon-s-comment"></i> 工单管理</span>
        <el-button type="primary" size="small" style="float: right" @click="showCreateDialog">
          <i class="el-icon-plus"></i> 新增工单
        </el-button>
      </div>

      <el-form :inline="true" size="small">
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="选择状态" clearable>
            <el-option label="全部" value=""></el-option>
            <el-option label="待处理" value="PENDING"></el-option>
            <el-option label="处理中" value="PROCESSING"></el-option>
            <el-option label="已解决" value="PROCESSED"></el-option>
            <el-option label="已拒绝" value="REJECTED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="输入用户名" clearable></el-input>
        </el-form-item>
        <el-form-item label="时间范围">
          <el-date-picker v-model="searchForm.dateRange" type="daterange" range-separator="至" start-placeholder="开始日期"
            end-placeholder="结束日期" format="yyyy-MM-dd" value-format="yyyy-MM-dd"></el-date-picker>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchFeedbacks">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="feedbackList" stripe style="width: 100%">
        <el-table-column prop="id" label="工单ID" width="80"></el-table-column>
        <el-table-column prop="userId" label="用户ID" width="80"></el-table-column>
        <el-table-column prop="type" label="类型" width="100">
          <template slot-scope="scope">
            <el-tag :type="getTypeTag(scope.row.type)" size="small">
              {{ getTypeLabel(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="content" label="反馈内容" show-overflow-tooltip></el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusTag(scope.row.status)" size="small">
              {{ getStatusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reply" label="管理员回复" width="150" show-overflow-tooltip></el-table-column>
        <el-table-column prop="createdAt" label="提交时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="showReplyDialog(scope.row)">回复</el-button>
            <el-button size="mini" type="danger" @click="confirmDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog title="新增工单" :visible.sync="createDialogVisible" width="500px">
      <el-form :model="createForm" :rules="createRules" ref="createForm" label-width="100px">
        <el-form-item label="用户ID" prop="userId">
          <el-input v-model="createForm.userId" placeholder="请输入用户ID"></el-input>
        </el-form-item>
        <el-form-item label="用户昵称" prop="username">
          <el-input v-model="createForm.username" placeholder="请输入用户昵称"></el-input>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="createForm.title" placeholder="请输入工单标题"></el-input>
        </el-form-item>
        <el-form-item label="描述" prop="content">
          <el-input v-model="createForm.content" type="textarea" :rows="3" placeholder="请输入问题描述"></el-input>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="createForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="待处理" value="PENDING"></el-option>
            <el-option label="处理中" value="PROCESSING"></el-option>
            <el-option label="已解决" value="PROCESSED"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">确定</el-button>
      </div>
    </el-dialog>

    <el-dialog title="工单详情" :visible.sync="detailDialogVisible" width="600px">
      <el-descriptions :column="1" border v-if="currentFeedback">
        <el-descriptions-item label="工单ID">{{ currentFeedback.id }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ currentFeedback.userId }}</el-descriptions-item>
        <el-descriptions-item label="用户昵称">{{ currentFeedback.username }}</el-descriptions-item>
        <el-descriptions-item label="标题">{{ currentFeedback.title }}</el-descriptions-item>
        <el-descriptions-item label="描述">{{ currentFeedback.content }}</el-descriptions-item>
        <el-descriptions-item label="处理状态">
          <el-tag :type="getStatusTag(currentFeedback.status)" size="small">
            {{ getStatusLabel(currentFeedback.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="管理员回复">{{ currentFeedback.reply || '暂无回复' }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ formatDate(currentFeedback.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ formatDate(currentFeedback.updatedAt) }}</el-descriptions-item>
      </el-descriptions>
      <div slot="footer">
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="showReplyDialog(currentFeedback)">回复</el-button>
      </div>
    </el-dialog>

    <el-dialog title="回复工单" :visible.sync="replyDialogVisible" width="500px">
      <el-form :model="replyForm" label-width="100px">
        <el-form-item label="原问题">
          <div class="feedback-content">{{ replyForm.content }}</div>
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select v-model="replyForm.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="处理中" value="PROCESSING"></el-option>
            <el-option label="已解决" value="PROCESSED"></el-option>
            <el-option label="已拒绝" value="REJECTED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="回复内容">
          <el-input type="textarea" v-model="replyForm.reply" :rows="4" placeholder="请输入回复内容"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="replyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply">提交回复</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { createFeedback, deleteFeedback, getAllFeedbacks, getFeedbackById, updateFeedback } from '@/api/feedback';

export default {
  name: 'AdminFeedbacks',
  data() {
    return {
      feedbackList: [],
      isSampleData: false,
      searchForm: {
        status: '',
        username: '',
        dateRange: []
      },
      createDialogVisible: false,
      createForm: {
        userId: '',
        username: '',
        title: '',
        content: '',
        status: 'PENDING'
      },
      createRules: {
        userId: [
          { required: true, message: '用户ID不能为空', trigger: 'blur' }
        ],
        username: [
          { required: true, message: '用户昵称不能为空', trigger: 'blur' }
        ],
        title: [
          { required: true, message: '标题不能为空', trigger: 'blur' }
        ],
        content: [
          { required: true, message: '描述不能为空', trigger: 'blur' }
        ]
      },
      detailDialogVisible: false,
      currentFeedback: null,
      replyDialogVisible: false,
      replyForm: {
        id: null,
        content: '',
        status: 'PROCESSED',
        reply: ''
      }
    }
  },
  created() {
    this.loadFeedbacks()
  },
  methods: {
    async loadFeedbacks() {
      try {
        if (this.feedbackList.length > 0 && this.isSampleData) {
          console.log('已有示例数据，无需重新加载')
          return
        }
        
        const params = {}
        if (this.searchForm.status) params.status = this.searchForm.status
        if (this.searchForm.username) params.keyword = this.searchForm.username
        
        console.log('请求工单列表，参数:', params)
        const data = await getAllFeedbacks(params)
        console.log('工单列表返回数据:', data)
        
        if (data && data.length > 0) {
          this.isSampleData = false
          if (Array.isArray(data)) {
            this.feedbackList = data
          } else if (data.records) {
            this.feedbackList = data.records
          } else if (data.data) {
            this.feedbackList = Array.isArray(data.data) ? data.data : []
          } else {
            console.log('无法识别数据格式，加载示例数据')
            this.loadSampleData()
          }
          console.log('最终设置的数据条数:', this.feedbackList.length)
        } else {
          console.log('API返回空数据，加载示例数据')
          this.loadSampleData()
        }
      } catch (error) {
        console.error('加载工单列表失败:', error)
        this.$message.error('加载工单列表失败，使用示例数据')
        this.loadSampleData()
      }
    },
    loadSampleData() {
      this.feedbackList = [
        {
          id: 1,
          userId: 101,
          type: 'BUG',
          content: '无法生成行程，请求帮助',
          status: 'PENDING',
          reply: '',
          createdAt: '2026-05-24T14:20:00'
        },
        {
          id: 2,
          userId: 102,
          type: 'SUGGESTION',
          content: '希望增加更多景点推荐',
          status: 'PENDING',
          reply: '',
          createdAt: '2026-05-24T10:30:00'
        },
        {
          id: 3,
          userId: 103,
          type: 'BUG',
          content: '地图加载失败',
          status: 'PROCESSING',
          reply: '已收到您的问题，正在处理中',
          createdAt: '2026-05-23T17:45:00'
        },
        {
          id: 4,
          userId: 104,
          type: 'BUG',
          content: '行程导出功能问题',
          status: 'PENDING',
          reply: '',
          createdAt: '2026-05-23T11:00:00'
        },
        {
          id: 5,
          userId: 105,
          type: 'QUESTION',
          content: '天气数据不准确',
          status: 'PROCESSED',
          reply: '已更新天气数据源',
          createdAt: '2026-05-22T16:30:00'
        }
      ]
      this.isSampleData = true
      this.$message.info('已加载示例数据（API暂无数据）')
    },
    searchFeedbacks() {
      if (!this.isSampleData) {
        this.loadFeedbacks()
      }
    },
    resetSearch() {
      this.searchForm.status = ''
      this.searchForm.username = ''
      this.searchForm.dateRange = []
      if (!this.isSampleData) {
        this.loadFeedbacks()
      }
    },
    showCreateDialog() {
      this.createForm = {
        userId: '',
        username: '',
        title: '',
        content: '',
        status: 'PENDING'
      }
      this.createDialogVisible = true
      this.$nextTick(() => {
        this.$refs.createForm && this.$refs.createForm.clearValidate()
      })
    },
    async handleCreate() {
      try {
        await this.$refs.createForm.validate()
        
        if (this.isSampleData) {
          const newFeedback = {
            id: this.feedbackList.length + 1,
            userId: parseInt(this.createForm.userId) || 101,
            type: 'SUGGESTION',
            content: this.createForm.content,
            status: 'PENDING',
            reply: '',
            createdAt: new Date().toISOString()
          }
          this.feedbackList.unshift(newFeedback)
          this.$message.success('创建成功（示例数据）')
          this.createDialogVisible = false
        } else {
          const result = await createFeedback(this.createForm)
          if (result) {
            this.$message.success('创建成功')
            this.createDialogVisible = false
            this.loadFeedbacks()
          } else {
            this.$message.error('创建失败')
          }
        }
      } catch (error) {
        if (error !== false) {
          this.$message.error('创建失败')
        }
      }
    },
    async showDetailDialog(row) {
      try {
        const data = await getFeedbackById(row.id)
        if (data) {
          this.currentFeedback = data
          this.detailDialogVisible = true
        } else {
          this.currentFeedback = row
          this.detailDialogVisible = true
        }
      } catch (error) {
        this.currentFeedback = row
        this.detailDialogVisible = true
        console.error('获取详情失败，使用列表数据', error)
      }
    },
    showReplyDialog(row) {
      this.detailDialogVisible = false
      this.replyForm = {
        id: row.id,
        content: row.content,
        status: row.status === 'PENDING' ? 'PROCESSED' : row.status,
        reply: row.reply || ''
      }
      this.replyDialogVisible = true
    },
    async submitReply() {
      try {
        if (this.isSampleData) {
          const index = this.feedbackList.findIndex(f => f.id === this.replyForm.id)
          if (index !== -1) {
            this.feedbackList[index].reply = this.replyForm.reply
            this.feedbackList[index].status = this.replyForm.status
          }
          this.$message.success('回复成功（示例数据）')
          this.replyDialogVisible = false
        } else {
          const result = await updateFeedback(this.replyForm.id, {
            status: this.replyForm.status,
            reply: this.replyForm.reply
          })
          if (result) {
            this.$message.success('回复成功')
            this.loadFeedbacks()
          } else {
            this.$message.error('回复失败')
          }
        }
      } catch (error) {
        console.error('回复失败:', error)
        this.$message.error('回复失败')
      }
    },
    confirmDelete(row) {
      this.$confirm(`确定要删除工单「${row.id}」吗？`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          if (this.isSampleData) {
            const index = this.feedbackList.findIndex(f => f.id === row.id)
            if (index !== -1) {
              this.feedbackList.splice(index, 1)
            }
            this.$message.success('删除成功（示例数据）')
          } else {
            const result = await deleteFeedback(row.id)
            if (result) {
              this.$message.success('删除成功')
              this.loadFeedbacks()
            } else {
              this.$message.error('删除失败')
            }
          }
        } catch (error) {
          console.error('删除失败:', error)
          this.$message.error('删除失败')
        }
      }).catch(() => { })
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    },
    getTypeLabel(type) {
      const map = {
        'SUGGESTION': '建议',
        'BUG': '问题',
        'QUESTION': '咨询'
      }
      return map[type] || type
    },
    getTypeTag(type) {
      const map = {
        'SUGGESTION': 'success',
        'BUG': 'danger',
        'QUESTION': 'info'
      }
      return map[type] || 'info'
    },
    getStatusLabel(status) {
      const map = {
        'PENDING': '待处理',
        'PROCESSING': '处理中',
        'PROCESSED': '已解决',
        'REJECTED': '已拒绝'
      }
      return map[status] || status
    },
    getStatusTag(status) {
      const map = {
        'PENDING': 'warning',
        'PROCESSING': 'primary',
        'PROCESSED': 'success',
        'REJECTED': 'info'
      }
      return map[status] || 'info'
    }
  }
}
</script>

<style scoped>
.admin-feedbacks-container {
  padding: 20px;
}

.feedback-content {
  background: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  max-height: 100px;
  overflow-y: auto;
}
</style>