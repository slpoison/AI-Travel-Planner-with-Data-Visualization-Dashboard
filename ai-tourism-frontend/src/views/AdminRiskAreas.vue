<template>
  <div class="admin-risk-areas">
    <el-card>
      <div slot="header">
        <span><i class="el-icon-warning"></i> 高危地区管理</span>
        <el-button type="primary" size="small" style="float: right" @click="showCreateDialog">
          <i class="el-icon-plus"></i> 新增地区
        </el-button>
      </div>

      <el-table :data="riskAreas" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="areaName" label="地区名称" width="180"></el-table-column>
        <el-table-column prop="riskLevel" label="风险等级" width="120">
          <template slot-scope="scope">
            <el-tag :type="getRiskLevelType(scope.row.riskLevel)" size="small">
              {{ scope.row.riskLevel }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" show-overflow-tooltip></el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="showEditDialog(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" @click="confirmDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog
      :title="isEdit ? '编辑高危地区' : '新增高危地区'"
      :visible.sync="dialogVisible"
      width="500px"
    >
      <el-form :model="form" :rules="rules" ref="form" label-width="100px">
        <el-form-item label="地区名称" prop="areaName">
          <el-input v-model="form.areaName" placeholder="请输入地区名称"></el-input>
        </el-form-item>
        <el-form-item label="风险等级" prop="riskLevel">
          <el-select v-model="form.riskLevel" placeholder="请选择风险等级" style="width: 100%">
            <el-option label="高风险" value="HIGH"></el-option>
            <el-option label="中风险" value="MEDIUM"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入备注信息"
          ></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getAllRiskAreas, createRiskArea, updateRiskArea, deleteRiskArea } from '@/api/riskArea'

export default {
  name: 'AdminRiskAreas',
  data() {
    return {
      riskAreas: [],
      dialogVisible: false,
      isEdit: false,
      form: {
        id: null,
        areaName: '',
        riskLevel: '',
        remark: ''
      },
      rules: {
        areaName: [
          { required: true, message: '地区名称不能为空', trigger: 'blur' }
        ],
        riskLevel: [
          { required: true, message: '风险等级不能为空', trigger: 'change' }
        ]
      }
    }
  },
  created() {
    this.loadRiskAreas()
  },
  methods: {
    async loadRiskAreas() {
      try {
        const res = await getAllRiskAreas()
        if (res.code === 200) {
          this.riskAreas = res.data
        }
      } catch (error) {
        this.$message.error('加载高危地区失败')
      }
    },
    showCreateDialog() {
      this.isEdit = false
      this.form = {
        id: null,
        areaName: '',
        riskLevel: '',
        remark: ''
      }
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.form && this.$refs.form.clearValidate()
      })
    },
    showEditDialog(row) {
      this.isEdit = true
      this.form = {
        id: row.id,
        areaName: row.areaName,
        riskLevel: row.riskLevel,
        remark: row.remark
      }
      this.dialogVisible = true
      this.$nextTick(() => {
        this.$refs.form && this.$refs.form.clearValidate()
      })
    },
    async handleSubmit() {
      try {
        await this.$refs.form.validate()

        if (this.isEdit) {
          await updateRiskArea(this.form.id, this.form)
          this.$message.success('更新成功')
        } else {
          await createRiskArea(this.form)
          this.$message.success('创建成功')
        }

        this.dialogVisible = false
        this.loadRiskAreas()
      } catch (error) {
        if (error !== false) {
          this.$message.error('操作失败')
        }
      }
    },
    confirmDelete(row) {
      this.$confirm(`确定要删除地区「${row.areaName}」吗？`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await deleteRiskArea(row.id)
          this.$message.success('删除成功')
          this.loadRiskAreas()
        } catch (error) {
          this.$message.error('删除失败')
        }
      }).catch(() => {})
    },
    getRiskLevelType(level) {
      const typeMap = {
        'HIGH': 'danger',
        'MEDIUM': 'warning'
      }
      return typeMap[level] || 'info'
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    }
  }
}
</script>

<style scoped>
.admin-risk-areas {
  padding: 20px;
}
</style>
