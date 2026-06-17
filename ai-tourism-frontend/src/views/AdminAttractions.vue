<template>
  <div class="admin-attractions-container">
    <el-card>
      <div slot="header">
        <span><i class="el-icon-location"></i> 景点管理</span>
        <el-button type="primary" size="small" style="float: right;" @click="addAttraction">
          <i class="el-icon-plus"></i> 添加景点
        </el-button>
      </div>

      <el-form :inline="true" size="small">
        <el-form-item label="景点名称">
          <el-input v-model="searchForm.name" placeholder="输入景点名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="searchForm.city" placeholder="输入城市" clearable></el-input>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchAttractions">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="attractionList" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="name" label="景点名称" width="150"></el-table-column>
        <el-table-column prop="city" label="城市" width="100"></el-table-column>
        <el-table-column prop="category" label="分类" width="100"></el-table-column>
        <el-table-column prop="rating" label="评分" width="80"></el-table-column>
        <el-table-column prop="ticketPrice" label="门票价格" width="100">
          <template slot-scope="scope">
            ¥{{ scope.row.ticketPrice }}
          </template>
        </el-table-column>
        <el-table-column prop="visitDuration" label="建议游览时长" width="120">
          <template slot-scope="scope">
            {{ scope.row.visitDuration }}小时
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="editAttraction(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" @click="deleteAttraction(scope.row)">删除</el-button>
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

    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="600px">
      <el-form :model="attractionForm" label-width="100px">
        <el-form-item label="景点名称">
          <el-input v-model="attractionForm.name" placeholder="请输入景点名称"></el-input>
        </el-form-item>
        <el-form-item label="城市">
          <el-input v-model="attractionForm.city" placeholder="请输入城市"></el-input>
        </el-form-item>
        <el-form-item label="地址">
          <el-input v-model="attractionForm.address" placeholder="请输入详细地址"></el-input>
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="attractionForm.category" placeholder="选择分类">
            <el-option label="历史文化" value="历史文化"></el-option>
            <el-option label="自然风光" value="自然风光"></el-option>
            <el-option label="美食" value="美食"></el-option>
            <el-option label="娱乐" value="娱乐"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="评分">
          <el-input-number v-model="attractionForm.rating" :min="0" :max="5" :step="0.1"></el-input-number>
        </el-form-item>
        <el-form-item label="门票价格">
          <el-input-number v-model="attractionForm.ticketPrice" :min="0" :precision="2"></el-input-number>
        </el-form-item>
        <el-form-item label="游览时长">
          <el-input-number v-model="attractionForm.visitDuration" :min="1"></el-input-number>
        </el-form-item>
        <el-form-item label="描述">
          <el-input type="textarea" v-model="attractionForm.description" :rows="3"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAttraction">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getAttractions, addAttraction, updateAttraction, deleteAttraction } from '@/api/attraction'

export default {
  name: 'AdminAttractions',
  data() {
    return {
      attractionList: [],
      searchForm: {
        name: '',
        city: ''
      },
      pagination: {
        page: 1,
        size: 10,
        total: 0
      },
      dialogVisible: false,
      dialogTitle: '添加景点',
      attractionForm: {
        id: null,
        name: '',
        city: '',
        address: '',
        category: '',
        rating: 0,
        ticketPrice: 0,
        visitDuration: 2,
        description: ''
      }
    }
  },
  created() {
    this.loadAttractions()
  },
  methods: {
    async loadAttractions() {
      try {
        const data = await getAttractions()
        if (data) {
          if (Array.isArray(data)) {
            this.attractionList = data
            this.pagination.total = data.length
          } else if (data.records) {
            this.attractionList = data.records
            this.pagination.total = data.total || data.records.length
          } else {
            this.attractionList = []
            this.pagination.total = 0
          }
        }
      } catch (error) {
        console.error('加载景点列表失败:', error)
        this.$message.error('加载景点列表失败')
      }
    },
    searchAttractions() {
      this.loadAttractions()
    },
    resetSearch() {
      this.searchForm = {
        name: '',
        city: ''
      }
      this.loadAttractions()
    },
    handleSizeChange(size) {
      this.pagination.size = size
      this.loadAttractions()
    },
    handleCurrentChange(page) {
      this.pagination.page = page
      this.loadAttractions()
    },
    addAttraction() {
      this.dialogTitle = '添加景点'
      this.attractionForm = {
        id: null,
        name: '',
        city: '',
        address: '',
        category: '',
        rating: 0,
        ticketPrice: 0,
        visitDuration: 2,
        description: ''
      }
      this.dialogVisible = true
    },
    editAttraction(row) {
      this.dialogTitle = '编辑景点'
      this.attractionForm = { ...row }
      this.dialogVisible = true
    },
    async saveAttraction() {
      try {
        if (this.attractionForm.id) {
          await updateAttraction(this.attractionForm.id, this.attractionForm)
          this.$message.success('更新成功')
        } else {
          await addAttraction(this.attractionForm)
          this.$message.success('添加成功')
        }
        this.dialogVisible = false
        this.loadAttractions()
      } catch (error) {
        console.error('保存景点失败:', error)
        this.$message.error('保存失败')
      }
    },
    deleteAttraction(row) {
      this.$confirm('确定要删除景点 ' + row.name + ' 吗?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await deleteAttraction(row.id)
          this.$message.success('删除成功')
          this.loadAttractions()
        } catch (error) {
          console.error('删除景点失败:', error)
          this.$message.error('删除失败')
        }
      }).catch(() => {
        // 用户取消操作，不做任何处理
      })
    }
  }
}
</script>

<style scoped>
.admin-attractions-container {
  padding: 20px;
}
</style>