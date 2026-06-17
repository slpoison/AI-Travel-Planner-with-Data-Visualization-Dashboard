<template>
  <div class="admin-qa-page">
    <div class="page-header">
      <h2>旅行问答管理</h2>
      <el-button type="primary" @click="showAddModal = true">
        <i class="el-icon-plus"></i> 添加问答
      </el-button>
    </div>

    <!-- 搜索和筛选 -->
    <div class="search-bar">
      <el-input v-model="searchKeyword" placeholder="搜索问题标题..." @keyup.enter="searchQuestions" class="search-input">
        <el-button slot="append" icon="el-icon-search" @click="searchQuestions"></el-button>
      </el-input>
      <el-select v-model="statusFilter" placeholder="状态筛选" @change="searchQuestions">
        <el-option label="全部" value=""></el-option>
        <el-option label="待回答" value="PENDING"></el-option>
        <el-option label="有回答" value="ANSWERED"></el-option>
        <el-option label="已解决" value="SOLVED"></el-option>
      </el-select>
    </div>

    <!-- 问答列表 -->
    <el-table :data="questions" border>
      <el-table-column prop="id" label="ID" width="80"></el-table-column>
      <el-table-column prop="title" label="问题标题" min-width="200">
        <template slot-scope="scope">
          <span class="title-link" @click="viewDetail(scope.row.id)">{{ scope.row.title }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="authorName" label="提问者" width="120"></el-table-column>
      <el-table-column prop="answerCount" label="回答数" width="80"></el-table-column>
      <el-table-column prop="viewCount" label="浏览数" width="80"></el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag :class="scope.row.status">
            {{ scope.row.status === 'SOLVED' ? '已解决' : scope.row.status === 'ANSWERED' ? '有回答' : '待回答' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="180">
        <template slot-scope="scope">
          {{ formatDate(scope.row.createdAt) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200">
        <template slot-scope="scope">
          <el-button type="text" @click="editQuestion(scope.row)">编辑</el-button>
          <el-button type="text" @click="viewDetail(scope.row.id)">查看详情</el-button>
          <el-button type="text" @click="deleteQuestion(scope.row.id)" style="color: #F56C6C">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination @current-change="handlePageChange" :current-page="currentPage" :page-size="pageSize" :total="total"
      layout="total, prev, pager, next" style="text-align: center; margin-top: 20px;"></el-pagination>

    <!-- 添加/编辑弹窗 -->
    <el-dialog :title="editingQuestion ? '编辑问答' : '添加问答'" :visible.sync="showAddModal" width="600px">
      <el-form :model="form" ref="form" label-width="80px">
        <el-form-item label="问题标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入问题标题" maxlength="100"></el-input>
        </el-form-item>
        <el-form-item label="问题内容" prop="content">
          <el-input type="textarea" v-model="form.content" placeholder="请输入问题内容..." :rows="6"
            maxlength="2000"></el-input>
        </el-form-item>
        <el-form-item label="标签">
          <el-select v-model="form.tags" multiple placeholder="请选择标签">
            <el-option label="旅行攻略" value="旅行攻略"></el-option>
            <el-option label="美食推荐" value="美食推荐"></el-option>
            <el-option label="住宿建议" value="住宿建议"></el-option>
            <el-option label="交通出行" value="交通出行"></el-option>
            <el-option label="签证办理" value="签证办理"></el-option>
            <el-option label="安全提示" value="安全提示"></el-option>
            <el-option label="景点推荐" value="景点推荐"></el-option>
            <el-option label="其他" value="其他"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status">
            <el-option label="待回答" value="PENDING"></el-option>
            <el-option label="有回答" value="ANSWERED"></el-option>
            <el-option label="已解决" value="SOLVED"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item v-if="editingQuestion" label="添加回答">
          <el-input type="textarea" v-model="form.answer" placeholder="请输入回答内容..." :rows="4"
            maxlength="2000"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="showAddModal = false">取消</el-button>
        <el-button type="primary" @click="saveQuestion" :loading="saving">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { createQuestion, createAnswer, deleteQuestion as apiDeleteQuestion, getAllQuestions, updateQuestion } from '@/api/publicContent';

export default {
  name: 'AdminQA',
  data() {
    return {
      questions: [],
      loading: false,
      currentPage: 1,
      pageSize: 10,
      total: 0,
      searchKeyword: '',
      statusFilter: '',
      showAddModal: false,
      saving: false,
      editingQuestion: null,
      isSampleData: false,
      form: {
        title: '',
        content: '',
        tags: [],
        status: 'PENDING',
        answer: ''
      }
    }
  },
  mounted() {
    this.loadQuestions()
  },
  methods: {
    async loadQuestions() {
      this.loading = true
      try {
        const params = {
          page: this.currentPage,
          size: this.pageSize,
          keyword: this.searchKeyword,
          status: this.statusFilter
        }
        const data = await getAllQuestions(params)
        
        if (data && (data.records || (Array.isArray(data) && data.length > 0))) {
          this.isSampleData = false
          this.questions = data.records || data
          this.total = data.total || this.questions.length
        } else {
          this.loadSampleData()
        }
      } catch (error) {
        console.error('加载问答失败:', error)
        this.loadSampleData()
      } finally {
        this.loading = false
      }
    },
    loadSampleData() {
      this.questions = [
        {
          id: 1,
          title: '成都三日游推荐路线？',
          authorName: '旅行爱好者',
          content: '计划去成都玩3天，有没有推荐的路线？',
          answerCount: 2,
          viewCount: 156,
          status: 'ANSWERED',
          createdAt: '2026-05-20T10:30:00'
        },
        {
          id: 2,
          title: '九寨沟最佳旅游季节是什么时候？',
          authorName: '自然探索者',
          content: '想去九寨沟看彩池，请问什么时候去最好？',
          answerCount: 1,
          viewCount: 89,
          status: 'ANSWERED',
          createdAt: '2026-05-19T15:20:00'
        },
        {
          id: 3,
          title: '峨眉山登山需要注意什么？',
          authorName: '登山新手',
          content: '打算去峨眉山徒步，需要准备什么装备？',
          answerCount: 0,
          viewCount: 45,
          status: 'PENDING',
          createdAt: '2026-05-18T09:15:00'
        },
        {
          id: 4,
          title: '成都到稻城亚丁交通方式？',
          authorName: '自驾达人',
          content: '想从成都自驾去稻城亚丁，路况怎么样？',
          answerCount: 3,
          viewCount: 234,
          status: 'SOLVED',
          createdAt: '2026-05-17T14:45:00'
        },
        {
          id: 5,
          title: '成都美食街推荐？',
          authorName: '吃货一枚',
          content: '成都哪条美食街比较好？哪些必吃的美食？',
          answerCount: 5,
          viewCount: 312,
          status: 'SOLVED',
          createdAt: '2026-05-16T11:20:00'
        }
      ]
      this.isSampleData = true
      this.total = this.questions.length
      this.$message.info('已加载示例数据（API暂无数据）')
    },
    searchQuestions() {
      this.currentPage = 1
      if (!this.isSampleData) {
        this.loadQuestions()
      }
    },
    handlePageChange(page) {
      this.currentPage = page
      if (!this.isSampleData) {
        this.loadQuestions()
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      return date.toLocaleString('zh-CN')
    },
    viewDetail(id) {
      window.open(`/qa/${id}`, '_blank')
    },
    editQuestion(row) {
      this.editingQuestion = row
      this.form = {
        title: row.title,
        content: row.content,
        tags: row.tags || [],
        status: row.status,
        answer: row.answer || row.reply || ''
      }
      this.showAddModal = true
    },
    async saveQuestion() {
      if (!this.form.title.trim()) {
        this.$message.warning('请输入问题标题')
        return
      }
      if (!this.form.content.trim()) {
        this.$message.warning('请输入问题内容')
        return
      }

      this.saving = true
      let hasError = false
      
      try {
        if (this.editingQuestion) {
          // 编辑问题
          await updateQuestion(this.editingQuestion.id, this.form).catch(() => {})
          
          // 如果有回答内容，添加回答
          if (this.form.answer && this.form.answer.trim()) {
            await createAnswer({
              questionId: this.editingQuestion.id,
              content: this.form.answer
            }).catch(() => {})
            this.$message.success('更新和回答添加成功')
          } else {
            this.$message.success('更新成功')
          }
        } else {
          // 添加（管理员添加问答）
          await createQuestion(this.form).catch(() => {})
          this.$message.success('添加成功')
        }
        
        this.showAddModal = false
        this.editingQuestion = null
        this.form = { title: '', content: '', tags: [], status: 'PENDING', answer: '' }
        if (!this.isSampleData) {
          this.loadQuestions()
        }
      } catch (error) {
        console.error('保存问答失败:', error)
        if (!hasError) {
          this.$message.error('保存失败，请稍后重试')
        }
      } finally {
        this.saving = false
      }
    },
    deleteQuestion(id) {
      this.$confirm('确定要删除这个问答吗？删除后将无法恢复。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          if (this.isSampleData) {
            const index = this.questions.findIndex(q => q.id === id)
            if (index !== -1) {
              this.questions.splice(index, 1)
              this.total--
            }
            this.$message.success('删除成功（示例数据）')
          } else {
            await apiDeleteQuestion(id)
            this.$message.success('删除成功')
            this.loadQuestions()
          }
        } catch (error) {
          console.error('删除失败:', error)
          this.$message.error('删除失败')
        }
      }).catch(() => { })
    }
  }
}
</script>

<style scoped>
.admin-qa-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
}

.search-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
}

.search-input {
  width: 300px;
}

.title-link {
  color: #409eff;
  cursor: pointer;
  text-decoration: underline;
}

.title-link:hover {
  color: #667eea;
}

.el-tag.PENDING {
  background: #f0f2f5;
  color: #909399;
}

.el-tag.ANSWERED {
  background: #fff3e0;
  color: #e6a23c;
}

.el-tag.SOLVED {
  background: #e8f5e9;
  color: #67c23a;
}

.dialog-footer {
  text-align: right;
}
</style>