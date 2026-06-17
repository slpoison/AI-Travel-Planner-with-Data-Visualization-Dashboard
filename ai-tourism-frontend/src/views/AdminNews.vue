<template>
  <div class="admin-news-page">
    <div class="card-header">
      <span><i class="el-icon-document"></i> 旅游资讯管理</span>
      <el-button type="primary" size="small" @click="showCreateDialog">
        <i class="el-icon-plus"></i> 发布新闻
      </el-button>
    </div>

    <div class="search-bar">
      <el-form :inline="true" size="small">
        <el-form-item label="标题">
          <el-input v-model="searchForm.title" placeholder="搜索标题" clearable></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="searchForm.category" placeholder="选择分类" clearable>
            <el-option label="全部" value=""></el-option>
            <el-option label="热门推荐" value="热门推荐"></el-option>
            <el-option label="季节推荐" value="季节推荐"></el-option>
            <el-option label="节日攻略" value="节日攻略"></el-option>
            <el-option label="城市攻略" value="城市攻略"></el-option>
            <el-option label="自驾游" value="自驾游"></el-option>
            <el-option label="摄影攻略" value="摄影攻略"></el-option>
            <el-option label="海岛游" value="海岛游"></el-option>
            <el-option label="小众推荐" value="小众推荐"></el-option>
            <el-option label="亲子游" value="亲子游"></el-option>
            <el-option label="出行贴士" value="出行贴士"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadNews">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <div class="news-list">
      <el-table :data="filteredNews" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="title" label="标题" width="250" show-overflow-tooltip></el-table-column>
        <el-table-column prop="category" label="分类" width="100">
          <template slot-scope="scope">
            <el-tag size="small" type="info">{{ scope.row.category }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="summary" label="摘要" show-overflow-tooltip></el-table-column>
        <el-table-column prop="date" label="发布日期" width="120"></el-table-column>
        <el-table-column prop="views" label="浏览量" width="100"></el-table-column>
        <el-table-column label="操作" width="220">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="showEditDialog(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" @click="confirmDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 创建新闻对话框 -->
    <el-dialog title="发布新闻" :visible.sync="createDialogVisible" width="700px">
      <el-form :model="createForm" :rules="createRules" ref="createForm" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="createForm.title" placeholder="请输入新闻标题"></el-input>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="createForm.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="热门推荐" value="热门推荐"></el-option>
            <el-option label="季节推荐" value="季节推荐"></el-option>
            <el-option label="节日攻略" value="节日攻略"></el-option>
            <el-option label="城市攻略" value="城市攻略"></el-option>
            <el-option label="自驾游" value="自驾游"></el-option>
            <el-option label="摄影攻略" value="摄影攻略"></el-option>
            <el-option label="海岛游" value="海岛游"></el-option>
            <el-option label="小众推荐" value="小众推荐"></el-option>
            <el-option label="亲子游" value="亲子游"></el-option>
            <el-option label="出行贴士" value="出行贴士"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="摘要" prop="summary">
          <el-input v-model="createForm.summary" type="textarea" :rows="3" placeholder="请输入新闻摘要"></el-input>
        </el-form-item>
        <el-form-item label="封面图片" prop="image">
          <el-input v-model="createForm.image" placeholder="请输入图片URL"></el-input>
        </el-form-item>
        <el-form-item label="正文内容" prop="content">
          <el-input
            v-model="createForm.content"
            type="textarea"
            :rows="10"
            placeholder="支持HTML格式"
          ></el-input>
        </el-form-item>
        <el-form-item label="关键词" prop="keywords">
          <el-input v-model="keywordsInput" placeholder="多个关键词用逗号分隔"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleCreate">发布</el-button>
      </div>
    </el-dialog>

    <!-- 编辑新闻对话框 -->
    <el-dialog title="编辑新闻" :visible.sync="editDialogVisible" width="700px">
      <el-form :model="editForm" :rules="createRules" ref="editForm" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="editForm.title" placeholder="请输入新闻标题"></el-input>
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="editForm.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="热门推荐" value="热门推荐"></el-option>
            <el-option label="季节推荐" value="季节推荐"></el-option>
            <el-option label="节日攻略" value="节日攻略"></el-option>
            <el-option label="城市攻略" value="城市攻略"></el-option>
            <el-option label="自驾游" value="自驾游"></el-option>
            <el-option label="摄影攻略" value="摄影攻略"></el-option>
            <el-option label="海岛游" value="海岛游"></el-option>
            <el-option label="小众推荐" value="小众推荐"></el-option>
            <el-option label="亲子游" value="亲子游"></el-option>
            <el-option label="出行贴士" value="出行贴士"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="摘要" prop="summary">
          <el-input v-model="editForm.summary" type="textarea" :rows="3" placeholder="请输入新闻摘要"></el-input>
        </el-form-item>
        <el-form-item label="封面图片" prop="image">
          <el-input v-model="editForm.image" placeholder="请输入图片URL"></el-input>
        </el-form-item>
        <el-form-item label="正文内容" prop="content">
          <el-input
            v-model="editForm.content"
            type="textarea"
            :rows="10"
            placeholder="支持HTML格式"
          ></el-input>
        </el-form-item>
        <el-form-item label="关键词" prop="keywords">
          <el-input v-model="editKeywordsInput" placeholder="多个关键词用逗号分隔"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleEdit">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'AdminNews',
  data() {
    return {
      newsList: [
        {
          id: 1,
          title: '2026年最值得去的15个旅游目的地',
          summary: '随着旅游业的全面复苏，我们为您精选了今年最值得探访的15个旅游胜地...',
          image: 'https://images.unsplash.com/photo-1488646953014-85cb44e25828?w=400&h=200&fit=crop',
          category: '热门推荐',
          date: '2026-05-24',
          views: 5621,
          content: '<h2>前言</h2><p>随着旅游业的全面复苏，越来越多的人开始规划自己的旅行。我们为您精选了今年最值得探访的15个旅游胜地。</p><h3>1. 云南大理</h3><p>大理古城历史悠久，苍山洱海风光秀丽。</p><h3>2. 西藏拉萨</h3><p>布达拉宫宏伟壮观，高原风光令人震撼。</p>',
          keywords: ['旅游', '目的地', '2026', '推荐']
        },
        {
          id: 2,
          title: '夏季避暑攻略：全国最佳清凉胜地',
          summary: '炎炎夏日，寻找一处清凉之地。从高山到海滨，为您整理了全国各地的避暑胜地...',
          image: 'https://images.unsplash.com/photo-1519677100203-a0e668c92439?w=400&h=200&fit=crop',
          category: '季节推荐',
          date: '2026-05-22',
          views: 4289,
          content: '<h2>夏季避暑指南</h2><p>高温来袭，想要找个凉爽的地方度假？这里为您推荐全国最佳的避暑胜地。</p><h3>1. 贵州贵阳</h3><p>被誉为"中国避暑之都"，夏季平均温度只有23度。</p><h3>2. 云南昆明</h3><p>四季如春，气候宜人，是避暑的绝佳选择。</p>',
          keywords: ['避暑', '夏季', '清凉', '攻略']
        },
        {
          id: 3,
          title: '毕业旅行推荐：致青春的完美旅程',
          summary: '毕业季来临，来一场说走就走的旅行。精选适合毕业旅行的目的地...',
          image: 'https://images.unsplash.com/photo-1503220317375-aaad61436b1b?w=400&h=200&fit=crop',
          category: '热门推荐',
          date: '2026-05-20',
          views: 3856,
          content: '<h2>毕业旅行推荐</h2><p>青春不散场，毕业快乐！来一场难忘的毕业旅行吧。</p><h3>1. 成都</h3><p>美食之都，大熊猫基地，适合好友结伴出行。</p><h3>2. 厦门</h3><p>文艺清新，鼓浪屿适合拍照打卡。</p>',
          keywords: ['毕业', '青春', '旅行', '推荐']
        },
        {
          id: 4,
          title: '端午小长假出行指南：小众古镇游',
          summary: '端午假期去哪儿？避开热门景点，探访江南水乡古镇，感受传统文化魅力...',
          image: 'https://images.unsplash.com/photo-1520085601670-ee14aa5fa3e8?w=400&h=200&fit=crop',
          category: '节日攻略',
          date: '2026-05-18',
          views: 3124,
          content: '<h2>端午古镇游</h2><p>端午假期，避开人潮，探访静谧的江南古镇。</p><h3>1. 西塘古镇</h3><p>烟雨江南，小桥流水人家。</p><h3>2. 乌镇</h3><p>枕水而居，感受传统水乡文化。</p>',
          keywords: ['端午', '古镇', '江南', '节日']
        },
        {
          id: 5,
          title: '深度游北京：发现老北京的魅力',
          summary: '来北京旅行，不只看故宫长城。带您深入胡同巷弄，探索北京的历史文化...',
          image: 'https://images.unsplash.com/photo-1508804185872-d7badad00f7d?w=400&h=200&fit=crop',
          category: '城市攻略',
          date: '2026-05-15',
          views: 4589,
          content: '<h2>北京深度游</h2><p>北京不仅仅有故宫和长城，还有更多值得探索的地方。</p><h3>1. 胡同游</h3><p>走进南锣鼓巷，感受老北京的市井气息。</p><h3>2. 798艺术区</h3><p>文艺青年必打卡的艺术圣地。</p>',
          keywords: ['北京', '深度游', '胡同', '文化']
        }
      ],
      searchForm: {
        title: '',
        category: ''
      },
      createDialogVisible: false,
      createForm: {
        title: '',
        category: '',
        summary: '',
        image: '',
        content: ''
      },
      createRules: {
        title: [
          { required: true, message: '请输入标题', trigger: 'blur' }
        ],
        category: [
          { required: true, message: '请选择分类', trigger: 'change' }
        ],
        summary: [
          { required: true, message: '请输入摘要', trigger: 'blur' }
        ]
      },
      keywordsInput: '',
      editDialogVisible: false,
      editForm: {
        id: null,
        title: '',
        category: '',
        summary: '',
        image: '',
        content: ''
      },
      editKeywordsInput: ''
    }
  },
  computed: {
    filteredNews() {
      return this.newsList.filter(news => {
        const matchTitle = !this.searchForm.title || 
          news.title.toLowerCase().includes(this.searchForm.title.toLowerCase())
        const matchCategory = !this.searchForm.category || 
          news.category === this.searchForm.category
        return matchTitle && matchCategory
      })
    }
  },
  methods: {
    loadNews() {
      const savedNews = localStorage.getItem('adminNews')
      if (savedNews) {
        this.newsList = JSON.parse(savedNews)
      }
    },
    resetSearch() {
      this.searchForm.title = ''
      this.searchForm.category = ''
    },
    showCreateDialog() {
      this.createForm = {
        title: '',
        category: '',
        summary: '',
        image: '',
        content: ''
      }
      this.keywordsInput = ''
      this.createDialogVisible = true
      this.$nextTick(() => {
        this.$refs.createForm && this.$refs.createForm.clearValidate()
      })
    },
    handleCreate() {
      this.$refs.createForm.validate(valid => {
        if (valid) {
          const newId = Math.max(...this.newsList.map(n => n.id), 0) + 1
          const today = new Date().toISOString().split('T')[0]
          const keywords = this.keywordsInput.split(',').map(k => k.trim()).filter(k => k)
          const newNews = {
            id: newId,
            title: this.createForm.title,
            category: this.createForm.category,
            summary: this.createForm.summary,
            image: this.createForm.image || 'https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=400&h=200&fit=crop',
            content: this.createForm.content || `<p>${this.createForm.summary}</p>`,
            keywords: keywords,
            date: today,
            views: 0
          }
          this.newsList.unshift(newNews)
          this.saveNews()
          this.createDialogVisible = false
          this.$message.success('新闻发布成功')
        }
      })
    },
    showEditDialog(news) {
      this.editForm = { ...news }
      this.editKeywordsInput = (news.keywords || []).join(', ')
      this.editDialogVisible = true
      this.$nextTick(() => {
        this.$refs.editForm && this.$refs.editForm.clearValidate()
      })
    },
    handleEdit() {
      this.$refs.editForm.validate(valid => {
        if (valid) {
          const keywords = this.editKeywordsInput.split(',').map(k => k.trim()).filter(k => k)
          const index = this.newsList.findIndex(n => n.id === this.editForm.id)
          if (index !== -1) {
            this.newsList[index] = {
              ...this.editForm,
              keywords: keywords
            }
            this.saveNews()
            this.editDialogVisible = false
            this.$message.success('新闻更新成功')
          }
        }
      })
    },
    confirmDelete(news) {
      this.$confirm(`确定要删除新闻「${news.title}」吗？`, '删除确认', {
        type: 'warning'
      }).then(() => {
        this.newsList = this.newsList.filter(n => n.id !== news.id)
        this.saveNews()
        this.$message.success('删除成功')
      }).catch(() => {})
    },
    saveNews() {
      localStorage.setItem('adminNews', JSON.stringify(this.newsList))
    }
  },
  created() {
    this.loadNews()
  }
}
</script>

<style scoped>
.admin-news-page {
  background: white;
  border-radius: 16px;
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
}

.search-bar {
  margin-bottom: 20px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.news-list {
  margin-top: 20px;
}
</style>
