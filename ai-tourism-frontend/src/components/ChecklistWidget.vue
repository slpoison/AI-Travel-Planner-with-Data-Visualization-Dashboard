<template>
  <div class="checklist-widget">
    <el-card>
      <div slot="header">
        <span><i class="el-icon-document-checked"></i> 出行必备清单</span>
        <el-button type="text" size="small" @click="$router.push('/checklist')" style="float: right;">
          查看全部 <i class="el-icon-arrow-right"></i>
        </el-button>
      </div>

      <div class="checklist-categories">
        <div v-for="(category, catIndex) in categories.slice(0, 3)" :key="category.name" class="category-section">
          <div class="category-header" @click="toggleCategory(catIndex)">
            <div class="category-info">
              <i :class="category.icon" :style="{ color: category.color }"></i>
              <span class="category-name">{{ category.name }}</span>
              <span class="category-count">
                {{ getCheckedCount(catIndex) }}/{{ category.items.length }}
              </span>
            </div>
            <i :class="expandedIndex === catIndex ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"></i>
          </div>

          <div v-if="expandedIndex === catIndex" class="category-items">
            <div v-for="item in category.items.slice(0, 4)" :key="item" class="checklist-item"
              @click.stop="toggleItem(catIndex, item)">
              <span class="item-checkbox" :class="{ checked: isChecked(catIndex, item) }">
                <i v-if="isChecked(catIndex, item)" class="el-icon-check"></i>
              </span>
              <span class="item-text">{{ item }}</span>
            </div>
            <div v-if="category.items.length > 4" class="more-items">
              还有 {{ category.items.length - 4 }} 项...
            </div>
          </div>
        </div>
      </div>

      <div class="checklist-progress">
        <div class="progress-info">
          <span><i class="el-icon-s-data"></i> 总体进度</span>
          <span class="progress-percent">{{ totalChecked }}/{{ totalItems }} ({{ totalProgress }}%)</span>
        </div>
        <el-progress :percentage="totalProgress" :show-text="false" color="#67c23a" :stroke-width="10"></el-progress>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'ChecklistWidget',
  data() {
    return {
      categories: [
        {
          name: '证件类',
          icon: 'el-icon-postcard',
          color: '#409eff',
          items: ['身份证', '护照', '签证', '驾照', '学生证/老年证', '机票/车票']
        },
        {
          name: '电子设备',
          icon: 'el-icon-mobile',
          color: '#e6a23c',
          items: ['手机', '充电器', '充电宝', '耳机', '自拍杆', '转换插头']
        },
        {
          name: '衣物类',
          icon: 'el-icon-coffee-cup',
          color: '#f56c6c',
          items: ['换洗衣物', '睡衣', '内衣裤', '袜子', '帽子/墨镜', '运动鞋/拖鞋']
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
      const saved = localStorage.getItem('checklistWidget')
      if (saved) {
        this.checkedItems = JSON.parse(saved)
      }
    },
    saveCheckedItems() {
      localStorage.setItem('checklistWidget', JSON.stringify(this.checkedItems))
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
    getCheckedCount(catIndex) {
      const prefix = catIndex + '_'
      return this.checkedItems.filter(key => key.startsWith(prefix)).length
    }
  }
}
</script>

<style scoped>
.checklist-widget {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  margin-top: 12px;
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
  padding: 12px;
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
  gap: 8px;
}

.category-info i {
  font-size: 18px;
}

.category-name {
  font-weight: 600;
  font-size: 14px;
  color: #303133;
}

.category-count {
  font-size: 12px;
  color: #909399;
  background: #f0f0f0;
  padding: 2px 8px;
  border-radius: 10px;
}

.category-items {
  padding: 8px 12px;
  background: white;
}

.checklist-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
  cursor: pointer;
  border-bottom: 1px solid #f5f5f5;
}

.checklist-item:last-child {
  border-bottom: none;
}

.checklist-item:hover {
  background: #f9f9f9;
}

.item-checkbox {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 18px;
  height: 18px;
  border: 2px solid #dcdfe6;
  border-radius: 3px;
  margin-right: 10px;
  font-size: 12px;
  color: white;
  transition: all 0.2s;
}

.item-checkbox.checked {
  background: #409eff;
  border-color: #409eff;
}

.item-text {
  font-size: 14px;
  color: #606266;
}

.more-items {
  padding: 8px 0;
  font-size: 12px;
  color: #909399;
  text-align: center;
}

.checklist-progress {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: #606266;
  margin-bottom: 8px;
}

.progress-percent {
  font-weight: 600;
  color: #67c23a;
}
</style>
