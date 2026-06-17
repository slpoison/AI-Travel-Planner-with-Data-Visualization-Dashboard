<template>
  <div class="trip-card" :class="{ 'is-demo': isDemo }">
    <div class="trip-header">
      <h4>{{ trip.title || '智能行程规划' }}</h4>
      <div class="trip-tags">
        <el-tag size="mini" type="success" v-if="trip.isDemo">演示</el-tag>
        <el-tag size="mini" :type="getStatusType(trip.status)">
          {{ getStatusText(trip.status) }}
        </el-tag>
      </div>
    </div>

    <div class="trip-info">
      <div class="info-item">
        <i class="el-icon-location"></i>
        <span>{{ trip.destination }}</span>
      </div>
      <div class="info-item">
        <i class="el-icon-calendar"></i>
        <span>{{ trip.days }}天{{ trip.nights }}夜</span>
      </div>
      <div class="info-item">
        <i class="el-icon-money"></i>
        <span>预算: ¥{{ trip.totalBudget }}</span>
      </div>
    </div>

    <div class="trip-itinerary" v-if="trip.itinerary && trip.itinerary.length">
      <div
        v-for="(day, index) in trip.itinerary"
        :key="index"
        class="day-section"
      >
        <div class="day-header">
          <span class="day-title">Day {{ day.day }}</span>
          <span class="day-theme">{{ day.theme }}</span>
          <span class="day-budget">¥{{ day.totalBudget }}</span>
        </div>
        <div class="day-plan">
          <div
            v-for="(spot, sIndex) in day.plan"
            :key="sIndex"
            class="spot-item"
            :class="getSpotClass(spot.crowdLevel)"
          >
            <div class="spot-time">{{ spot.time }}</div>
            <div class="spot-info">
              <span class="spot-name">{{ spot.name }}</span>
              <el-tag size="mini" :type="getSpotType(spot.type)">
                {{ spot.type }}
              </el-tag>
              <span class="spot-budget" v-if="spot.budget > 0">¥{{ spot.budget }}</span>
            </div>
            <div class="crowd-indicator" v-if="spot.crowdLevel">
              <span :class="['crowd-dot', spot.crowdLevel]"></span>
            </div>
          </div>
        </div>
      </div>
    </div>

    <div class="trip-notice" v-if="trip.notice">
      <i class="el-icon-info"></i>
      <span>{{ trip.notice }}</span>
    </div>

    <div class="trip-actions" v-if="showActions && !isDemo">
      <el-button size="mini" type="primary">查看详情</el-button>
      <el-button size="mini">导出</el-button>
      <el-button size="mini" type="danger">删除</el-button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'TripCard',
  props: {
    trip: {
      type: Object,
      required: true
    },
    isDemo: {
      type: Boolean,
      default: false
    },
    showActions: {
      type: Boolean,
      default: false
    }
  },
  methods: {
    getStatusType(status) {
      const typeMap = {
        'draft': 'info',
        'published': 'success',
        'archived': 'warning'
      }
      return typeMap[status] || 'info'
    },
    getStatusText(status) {
      const textMap = {
        'draft': '草稿',
        'published': '已发布',
        'archived': '已归档',
        'demo': '演示'
      }
      return textMap[status] || status
    },
    getSpotType(type) {
      const typeMap = {
        '景点': 'primary',
        '美食': 'warning',
        '住宿': 'success',
        '购物': 'danger',
        '体验': 'info',
        '自然': 'success'
      }
      return typeMap[type] || 'info'
    },
    getSpotClass(crowdLevel) {
      return crowdLevel ? `crowd-${crowdLevel}` : ''
    }
  }
}
</script>

<style scoped>
.trip-card {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  margin: 8px 0;
}

.trip-card.is-demo {
  background: linear-gradient(135deg, #667eea20 0%, #764ba220 100%);
  border: 1px solid #667eea40;
}

.trip-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.trip-header h4 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.trip-tags {
  display: flex;
  gap: 8px;
}

.trip-info {
  display: flex;
  gap: 16px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #606266;
}

.info-item i {
  color: #409eff;
}

.trip-itinerary {
  margin-top: 12px;
}

.day-section {
  margin-bottom: 12px;
  padding-bottom: 12px;
  border-bottom: 1px dashed #e4e7ed;
}

.day-section:last-child {
  border-bottom: none;
  margin-bottom: 0;
  padding-bottom: 0;
}

.day-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
  font-size: 13px;
}

.day-title {
  font-weight: 600;
  color: #409eff;
}

.day-theme {
  color: #909399;
}

.day-budget {
  margin-left: auto;
  color: #67c23a;
  font-weight: 500;
}

.day-plan {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding-left: 12px;
}

.spot-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 8px;
  background: white;
  border-radius: 4px;
  font-size: 12px;
}

.spot-item.crowd-high {
  border-left: 3px solid #f56c6c;
}

.spot-item.crowd-medium {
  border-left: 3px solid #e6a23c;
}

.spot-item.crowd-low {
  border-left: 3px solid #67c23a;
}

.spot-time {
  color: #909399;
  min-width: 80px;
}

.spot-info {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
}

.spot-name {
  color: #303133;
  font-weight: 500;
}

.spot-budget {
  color: #67c23a;
}

.crowd-indicator {
  display: flex;
  align-items: center;
}

.crowd-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.crowd-dot.high {
  background: #f56c6c;
}

.crowd-dot.medium {
  background: #e6a23c;
}

.crowd-dot.low {
  background: #67c23a;
}

.trip-notice {
  margin-top: 12px;
  padding: 8px 12px;
  background: #fdf6ec;
  border-radius: 4px;
  font-size: 12px;
  color: #e6a23c;
  display: flex;
  align-items: center;
  gap: 6px;
}

.trip-actions {
  margin-top: 12px;
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}
</style>
