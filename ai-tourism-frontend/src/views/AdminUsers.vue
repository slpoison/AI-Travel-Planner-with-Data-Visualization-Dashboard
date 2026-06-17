<template>
  <div class="admin-users-container">
    <el-card>
      <div slot="header">
        <span><i class="el-icon-user"></i> 用户管理</span>
      </div>

      <el-form :inline="true" size="small">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="输入用户名" clearable></el-input>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="searchForm.role" placeholder="选择角色" clearable>
            <el-option label="全部" value=""></el-option>
            <el-option label="普通用户" value="USER"></el-option>
            <el-option label="管理员" value="ADMIN"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="searchUsers">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="userList" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="80"></el-table-column>
        <el-table-column prop="username" label="用户名" width="120"></el-table-column>
        <el-table-column prop="email" label="邮箱" width="180"></el-table-column>
        <el-table-column prop="phone" label="手机号" width="120"></el-table-column>
        <el-table-column prop="role" label="角色" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.role === 'ADMIN' ? 'danger' : 'success'" size="small">
              {{ scope.row.role === 'ADMIN' ? '管理员' : '普通用户' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 'ACTIVE' ? 'success' : 'danger'" size="small">
              {{ scope.row.status === 'ACTIVE' ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="注册时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="300">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" @click="resetPassword(scope.row)">重置密码</el-button>
            <el-button size="mini" :type="scope.row.status === 'ACTIVE' ? 'warning' : 'success'"
              @click="toggleStatus(scope.row)">
              {{ scope.row.status === 'ACTIVE' ? '禁用' : '启用' }}
            </el-button>
            <el-button size="mini" type="danger" @click="deleteUser(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
        :current-page="pagination.page" :page-sizes="[10, 20, 50, 100]" :page-size="pagination.size"
        layout="total, sizes, prev, pager, next, jumper" :total="pagination.total" style="margin-top: 20px;">
      </el-pagination>
    </el-card>

    <el-dialog title="重置密码" :visible.sync="resetDialogVisible" width="400px">
      <el-form :model="resetForm" label-width="100px">
        <el-form-item label="新密码">
          <el-input v-model="resetForm.newPassword" type="password" placeholder="请输入新密码"></el-input>
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="resetForm.confirmPassword" type="password" placeholder="请确认新密码"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="resetDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmReset">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getAllUsers, resetUserPassword, deleteUser, enableUser, disableUser } from '@/api/admin'

export default {
  name: 'AdminUsers',
  data() {
    return {
      userList: [],
      searchForm: {
        username: '',
        role: ''
      },
      pagination: {
        page: 1,
        size: 10,
        total: 0
      },
      resetDialogVisible: false,
      resetForm: {
        userId: null,
        newPassword: '',
        confirmPassword: ''
      }
    }
  },
  created() {
    this.loadUsers()
  },
  methods: {
    async loadUsers() {
      try {
        const data = await getAllUsers()
        if (data) {
          let filtered = data

          if (this.searchForm.username) {
            filtered = filtered.filter(u => u.username && u.username.includes(this.searchForm.username))
          }
          if (this.searchForm.role) {
            filtered = filtered.filter(u => u.role === this.searchForm.role)
          }

          this.userList = filtered.map(u => ({
            id: u.id,
            username: u.username,
            email: u.email,
            phone: u.phone || '-',
            role: u.role,
            status: u.status || 'ACTIVE',
            createdAt: u.createdAt
          }))

          this.pagination.total = this.userList.length
        }
      } catch (error) {
        console.error('加载用户列表失败:', error)
        this.$message.error('加载用户列表失败')
      }
    },
    searchUsers() {
      this.loadUsers()
    },
    resetSearch() {
      this.searchForm = {
        username: '',
        role: ''
      }
      this.loadUsers()
    },
    handleSizeChange(size) {
      this.pagination.size = size
    },
    handleCurrentChange(page) {
      this.pagination.page = page
    },
    resetPassword(user) {
      this.resetForm.userId = user.id
      this.resetForm.newPassword = ''
      this.resetForm.confirmPassword = ''
      this.resetDialogVisible = true
    },
    async confirmReset() {
      if (this.resetForm.newPassword !== this.resetForm.confirmPassword) {
        this.$message.error('两次输入的密码不一致')
        return
      }
      if (this.resetForm.newPassword.length < 6) {
        this.$message.error('密码长度不能少于6位')
        return
      }

      try {
        await resetUserPassword(this.resetForm.userId, { newPassword: this.resetForm.newPassword })
        this.$message.success('密码重置成功')
        this.resetDialogVisible = false
      } catch (error) {
        this.$message.error('重置失败，请稍后重试')
      }
    },
    async toggleStatus(user) {
      const newStatus = user.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE'
      const actionText = newStatus === 'ACTIVE' ? '启用' : '禁用'

      this.$confirm(`确定要${actionText}用户 ${user.username} 吗?`, '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          if (newStatus === 'ACTIVE') {
            await enableUser(user.id)
          } else {
            await disableUser(user.id)
          }
          this.$message.success(`${actionText}成功`)
          this.loadUsers()
        } catch (error) {
          this.$message.error(`${actionText}失败`)
        }
      })
    },

    async deleteUser(user) {
      this.$confirm('确定要删除用户 ' + user.username + ' 吗?', '警告', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(async () => {
        try {
          await deleteUser(user.id)
          this.$message.success('删除成功')
          this.loadUsers()
        } catch (error) {
          this.$message.error('删除失败')
        }
      })
    },
    formatDate(date) {
      if (!date) return ''
      return new Date(date).toLocaleString()
    }
  }
}
</script>

<style scoped>
.admin-users-container {
  padding: 20px;
}
</style>
