<template>
  <div class="checklist-page">
    <el-card>
      <div slot="header">
        <h2><i class="el-icon-document-checked"></i> 出行必备清单</h2>
        <div class="header-actions">
          <el-button size="small" @click="$router.push('/')">
            <i class="el-icon-s-home"></i> 返回首页
          </el-button>
          <el-button size="small" @click="clearAll">
            <i class="el-icon-refresh"></i> 清空所有勾选
          </el-button>
          <el-button size="small" type="primary" @click="printChecklist">
            <i class="el-icon-printer"></i> 打印清单
          </el-button>
        </div>
      </div>

      <div class="checklist-progress">
        <div class="progress-info">
          <span><i class="el-icon-s-data"></i> 总体进度</span>
          <span class="progress-text">{{ totalChecked }}/{{ totalItems }} 已准备 ({{ totalProgress }}%)</span>
        </div>
        <el-progress :percentage="totalProgress" :stroke-width="12" color="#67c23a"></el-progress>
      </div>

      <div class="checklist-categories">
        <div v-for="(category, catIndex) in categories" :key="category.name" class="category-section">
          <div class="category-header" @click="toggleCategory(catIndex)">
            <div class="category-info">
              <i :class="category.icon" :style="{ color: category.color }"></i>
              <span class="category-name">{{ category.name }}</span>
              <el-tag size="small" type="info">
                {{ getCategoryChecked(catIndex) }}/{{ category.items.length }}
              </el-tag>
            </div>
            <i :class="expandedIndex === catIndex ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"></i>
          </div>

          <div v-if="expandedIndex === catIndex" class="category-content">
            <div v-for="item in category.items" :key="item" class="checklist-item" @click="toggleItem(catIndex, item)">
              <span class="item-checkbox" :class="{ checked: isChecked(catIndex, item) }">
                <i v-if="isChecked(catIndex, item)" class="el-icon-check"></i>
              </span>
              <span class="item-text">{{ item }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="checklist-tips">
        <h4><i class="el-icon-warning"></i> 出行小贴士</h4>
        <ul>
          <li>出发前2天检查所有物品，确保没有遗漏</li>
          <li>证件类物品建议放在随身携带的小包中</li>
          <li>液体物品注意容量限制，避免托运</li>
          <li>提前了解目的地天气，准备合适的衣物</li>
        </ul>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'Checklist',
  data() {
    return {
      categories: [
        {
          name: '证件类',
          icon: 'el-icon-postcard',
          color: '#409eff',
          items: ['身份证', '护照', '签证', '驾照', '学生证/老年证', '机票/车票', '酒店预订单', '旅行保险']
        },
        {
          name: '电子设备',
          icon: 'el-icon-mobile',
          color: '#e6a23c',
          items: ['手机', '充电器', '充电宝', '耳机', '自拍杆', '转换插头', '数据线', '相机']
        },
        {
          name: '衣物类',
          icon: 'el-icon-coffee-cup',
          color: '#f56c6c',
          items: ['换洗衣物', '睡衣', '内衣裤', '袜子', '帽子/墨镜', '运动鞋', '拖鞋', '外套/毛衣']
        },
        {
          name: '药品类',
          icon: 'el-icon-medicine-box',
          color: '#67c23a',
          items: ['感冒药', '退烧药', '创可贴', '肠胃药', '晕车药', '个人用药', '藿香正气水', '驱蚊液']
        },
        {
          name: '日用品',
          icon: 'el-icon-shopping-bag-2',
          color: '#9c27b0',
          items: ['洗漱用品', '护肤品', '防晒霜', '雨伞', '湿巾', '纸巾', '洗漱包', '化妆品']
        },
        {
          name: '财务类',
          icon: 'el-icon-wallet',
          color: '#00bcd4',
          items: ['现金', '信用卡', '银行卡', '零钱包']
        },
        {
          name: '其他',
          icon: 'el-icon-more',
          color: '#795548',
          items: ['行李箱', '双肩包', '旅行枕', '眼罩', '耳塞', '水杯', '零食']
        }
      ],
      checkedItems: [],
      expandedIndex: 0
    }
  },
  computed: {
    totalItems() {
      return this.categories.reduce((sum, cat) => sum + cat.items.length, 0)
    },
    totalChecked() {
      return this.checkedItems.length
    },
    totalProgress() {
      return this.totalItems > 0 ? Math.round((this.totalChecked / this.totalItems) * 100) : 0
    }
  },
  created() {
    this.loadCheckedItems()
  },
  methods: {
    loadCheckedItems() {
      const saved = localStorage.getItem('checklistFull')
      if (saved) {
        this.checkedItems = JSON.parse(saved)
      }
    },
    saveCheckedItems() {
      localStorage.setItem('checklistFull', JSON.stringify(this.checkedItems))
    },
    toggleCategory(index) {
      if (this.expandedIndex === index) {
        this.expandedIndex = -1
      } else {
        this.expandedIndex = index
      }
    },
    toggleItem(catIndex, item) {
      const key = catIndex + '_' + item
      const idx = this.checkedItems.indexOf(key)
      if (idx > -1) {
        this.checkedItems.splice(idx, 1)
      } else {
        this.checkedItems.push(key)
      }
      this.saveCheckedItems()
    },
    isChecked(catIndex, item) {
      const key = catIndex + '_' + item
      return this.checkedItems.includes(key)
    },
    getCategoryChecked(catIndex) {
      const prefix = catIndex + '_'
      return this.checkedItems.filter(key => key.startsWith(prefix)).length
    },
    clearAll() {
      this.$confirm('确定要清空所有勾选吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.checkedItems = []
        this.saveCheckedItems()
        this.$message.success('已清空所有勾选')
      }).catch(() => { })
    },
    printChecklist() {
      window.print()
    }
  }
}
</script>

<style scoped>
.checklist-page {
  max-width: 900px;
  margin: 20px auto;
  padding: 0 20px;
}

.checklist-page h2 {
  margin: 0;
  font-size: 20px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.checklist-page h2 i {
  color: #409eff;
}

.header-actions {
  float: right;
}

.checklist-progress {
  margin-bottom: 24px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 14px;
  color: #606266;
}

.progress-text {
  font-weight: 600;
  color: #67c23a;
}

.checklist-categories {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.category-section {
  border: 1px solid #ebeef5;
  border-radius: 8px;
  overflow: hidden;
}

.category-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 14px 16px;
  background: #fafafa;
  cursor: pointer;
  transition: background 0.3s;
}

.category-header:hover {
  background: #f0f0f0;
}

.category-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.category-info i {
  font-size: 20px;
}

.category-name {
  font-weight: 600;
  font-size: 15px;
  color: #303133;
}

.category-content {
  padding: 8px 16px;
  background: white;
}

.checklist-item {
  display: flex;
  align-items: center;
  padding: 12px 0;
  cursor: pointer;
  border-bottom: 1px dashed #f0f0f0;
  transition: background 0.2s;
}

.checklist-item:last-child {
  border-bottom: none;
}

.checklist-item:hover {
  background: #f9f9f9;
  padding-left: 8px;
}

.item-checkbox {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  border: 2px solid #dcdfe6;
  border-radius: 4px;
  margin-right: 12px;
  font-size: 14px;
  color: white;
  transition: all 0.2s;
}

.item-checkbox.checked {
  background: #409eff;
  border-color: #409eff;
}

.item-text {
  font-size: 15px;
  color: #606266;
}

.checklist-tips {
  margin-top: 24px;
  padding: 16px;
  background: #fdf6ec;
  border-radius: 8px;
  border-left: 4px solid #e6a23c;
}

.checklist-tips h4 {
  margin: 0 0 12px 0;
  font-size: 16px;
  color: #e6a23c;
  display: flex;
  align-items: center;
  gap: 8px;
}

.checklist-tips ul {
  margin: 0;
  padding-left: 20px;
  color: #606266;
  font-size: 14px;
  line-height: 1.8;
}

.checklist-tips li {
  margin: 6px 0;
}

@media print {

  .header-actions,
  .el-button,
  .el-progress {
    display: none !important;
  }

  .checklist-page {
    margin: 0;
    padding: 0;
  }
}
</style>
