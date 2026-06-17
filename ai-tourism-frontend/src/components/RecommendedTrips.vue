<template>
  <div class="recommended-trips">
    <div class="trips-grid">
      <div v-for="trip in trips" :key="trip.id" class="trip-card" @click="goToPreview(trip.id)">
        <div class="trip-image">
          <img :src="trip.image" :alt="trip.title" />
          <div class="trip-badge">{{ trip.days }}天</div>
        </div>
        <div class="trip-content">
          <div class="trip-header">
            <h4 class="trip-title">{{ trip.title }}</h4>
            <span class="trip-budget" :class="getBudgetClass(trip.budget)">
              ¥{{ trip.budget }}起
            </span>
          </div>
          <div class="trip-destinations">
            <span v-for="(dest, idx) in trip.destinations" :key="idx" class="dest-tag">
              {{ dest }}
            </span>
          </div>
          <p class="trip-desc">{{ trip.description }}</p>
          <div class="trip-meta">
            <span class="meta-item">
              <i class="el-icon-map-location"></i> {{ trip.destinations.length }}个景点
            </span>
            <span class="meta-item">
              <i class="el-icon-star"></i> {{ trip.rating }}分
            </span>
          </div>
          <div class="trip-action">
            <span>查看详情</span>
            <i class="el-icon-arrow-right"></i>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getRecommendedTrips } from '@/api/publicContent';

export default {
  name: 'RecommendedTrips',
  data() {
    return {
      trips: []
    }
  },
  mounted() {
    this.loadTrips()
  },
  methods: {
    async loadTrips() {
      try {
        const response = await getRecommendedTrips()
        if (response) {
          this.trips = response.map(trip => ({
            id: trip.id,
            title: trip.title,
            description: trip.summary || trip.description || '',
            image: trip.coverImage || 'https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=400',
            days: trip.days,
            budget: trip.budget || 1000,
            destinations: trip.route ? trip.route.split('\n').map(r => r.split(':')[1] || r).flat() : [trip.destination],
            rating: 4.5 + Math.random() * 0.5
          }))
        }
      } catch (error) {
        console.error('加载推荐行程失败:', error)
      }
    },
    goToPreview(id) {
      this.$router.push(`/trip-preview/${id}`)
    },
    getBudgetClass(budget) {
      if (budget < 800) return 'budget-low'
      if (budget < 1200) return 'budget-medium'
      return 'budget-high'
    }
  }
}
</script>

<style scoped>
.recommended-trips {
  margin-top: 8px;
}

.trips-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.trip-card {
  background: white;
  border-radius: 16px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.trip-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.1);
}

.trip-image {
  position: relative;
  height: 160px;
  overflow: hidden;
}

.trip-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.trip-card:hover .trip-image img {
  transform: scale(1.1);
}

.trip-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.trip-content {
  padding: 16px;
}

.trip-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.trip-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.trip-budget {
  font-size: 14px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 4px;
}

.budget-low {
  color: #67c23a;
  background: #f0f9eb;
}

.budget-medium {
  color: #e6a23c;
  background: #fdf6ec;
}

.budget-high {
  color: #f56c6c;
  background: #fef0f0;
}

.trip-destinations {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  margin-bottom: 8px;
}

.dest-tag {
  font-size: 12px;
  color: #606266;
  background: #f5f7fa;
  padding: 2px 8px;
  border-radius: 4px;
}

.trip-desc {
  font-size: 13px;
  color: #909399;
  margin: 0 0 12px 0;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.trip-meta {
  display: flex;
  gap: 16px;
  margin-bottom: 12px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}

.trip-action {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 4px;
  padding: 10px;
  background: linear-gradient(135deg, #f2f6fc 0%, #e8ecf3 100%);
  border-radius: 8px;
  color: #667eea;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s;
}

.trip-card:hover .trip-action {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

@media (max-width: 768px) {
  .trips-grid {
    grid-template-columns: repeat(auto-fill, minmax(240px, 1fr));
    gap: 16px;
  }
}
</style>
