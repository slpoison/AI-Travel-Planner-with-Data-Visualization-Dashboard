<template>
  <div class="dashboard-container">
    <el-card class="filter-card">
      <div slot="header" class="dashboard-header">
        <span><i class="el-icon-data-analysis"></i> 数据看板</span>
        <div>
          <el-button size="small" type="success" @click="$router.push('/app/itineraries')">
            <i class="el-icon-s-order"></i> 我的行程
          </el-button>
        </div>
      </div>


    </el-card>

    <div class="charts-grid">
      <el-card class="chart-card">
        <div slot="header">
          <span><i class="el-icon-trophy"></i> 目的地热度排行榜</span>
          <el-button size="mini" type="text" @click="drillDownInfo.visible = true; drillDownInfo.type = 'destination'" style="float: right;">
            <i class="el-icon-view"></i> 详情
          </el-button>
        </div>
        <div ref="destinationChart" class="chart" @click="handleChartClick('destination')"></div>
      </el-card>

      <el-card class="chart-card">
        <div slot="header">
          <span><i class="el-icon-pie-chart"></i> 预算分布分析</span>
        </div>
        <div ref="budgetChart" class="chart" @click="handleChartClick('budget')"></div>
      </el-card>

      <el-card class="chart-card">
        <div slot="header">
          <span><i class="el-icon-date"></i> 行程天数偏好</span>
        </div>
        <div ref="daysChart" class="chart" @click="handleChartClick('days')"></div>
      </el-card>

      <el-card class="chart-card">
        <div slot="header">
          <span><i class="el-icon-star-on"></i> 热门景点Top10</span>
        </div>
        <div ref="attractionsChart" class="chart" @click="handleChartClick('attractions')"></div>
      </el-card>

      <el-card class="chart-card full-width">
        <div slot="header">
          <span><i class="el-icon-trend-charts"></i> 月度出行趋势</span>
        </div>
        <div ref="trendChart" class="chart-large" @click="handleChartClick('trend')"></div>
      </el-card>

      <el-card class="chart-card">
        <div slot="header">
          <span><i class="el-icon-s-data"></i> 出行类型占比</span>
        </div>
        <div ref="typeChart" class="chart" @click="handleChartClick('type')"></div>
      </el-card>
    </div>

    <el-dialog :title="drillDownInfo.title" :visible.sync="drillDownInfo.visible" width="70%">
      <div v-if="drillDownInfo.type === 'destination'">
        <el-table :data="drillDownData" stripe>
          <el-table-column prop="rank" label="排名" width="80"></el-table-column>
          <el-table-column prop="destination" label="目的地"></el-table-column>
          <el-table-column prop="count" label="规划次数" width="120"></el-table-column>
          <el-table-column prop="percentage" label="占比" width="100">
            <template slot-scope="scope">
              {{ scope.row.percentage }}%
            </template>
          </el-table-column>
        </el-table>
        <div class="drill-down-chart">
          <div ref="drillDownChart" class="chart"></div>
        </div>
      </div>
      <div v-else-if="drillDownInfo.type === 'attractions'">
        <el-table :data="drillDownData" stripe>
          <el-table-column prop="name" label="景点名称"></el-table-column>
          <el-table-column prop="city" label="城市" width="120"></el-table-column>
          <el-table-column prop="score" label="评分" width="100"></el-table-column>
          <el-table-column prop="category" label="分类" width="120"></el-table-column>
        </el-table>
      </div>
      <div v-else>
        <el-table :data="drillDownData" stripe>
          <el-table-column prop="label" label="项目"></el-table-column>
          <el-table-column prop="value" label="数值" width="120"></el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import * as echarts from 'echarts'
import {
  getDestinationHot,
  getBudgetDistribution,
  getDaysPreference,
  getTopAttractions,
  getMonthlyTrend,
  getTravelType
} from '@/api/statistics'

export default {
  name: 'Dashboard',
  data() {
    return {
      filters: {
        timeRange: '30',
        destination: ''
      },
      charts: {},
      drillDownInfo: {
        visible: false,
        title: '数据详情',
        type: '',
        data: []
      },
      drillDownData: [],
      rawData: {
        destination: [],
        budget: [],
        days: [],
        attractions: [],
        trend: [],
        type: []
      }
    }
  },
  mounted() {
    this.loadAllData()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
    Object.values(this.charts).forEach(chart => chart.dispose())
  },
  methods: {
    async loadAllData() {
      try {
        await Promise.all([
          this.loadDestinationHot(),
          this.loadBudgetDistribution(),
          this.loadDaysPreference(),
          this.loadTopAttractions(),
          this.loadMonthlyTrend(),
          this.loadTravelType()
        ])
      } catch (error) {
        this.$message.error('加载数据失败')
      }
    },

    async loadDestinationHot() {
      try {
        let data = await getDestinationHot()
        if (!data || data.length === 0) {
          data = [
            { destination: '成都', count: 128 },
            { destination: '北京', count: 96 },
            { destination: '上海', count: 85 },
            { destination: '广州', count: 72 },
            { destination: '杭州', count: 68 }
          ]
        }
        this.rawData.destination = data
        this.initDestinationChart(data)
      } catch (error) {
        console.error('加载目的地热度失败', error)
        // 使用模拟数据
        const mockData = [
          { destination: '成都', count: 128 },
          { destination: '北京', count: 96 },
          { destination: '上海', count: 85 },
          { destination: '广州', count: 72 },
          { destination: '杭州', count: 68 }
        ]
        this.rawData.destination = mockData
        this.initDestinationChart(mockData)
      }
    },

    async loadBudgetDistribution() {
      try {
        let data = await getBudgetDistribution()
        if (!data || data.length === 0) {
          data = [
            { range: '<1000', count: 45 },
            { range: '1000-3000', count: 120 },
            { range: '>3000', count: 65 }
          ]
        }
        this.rawData.budget = data
        this.initBudgetChart(data)
      } catch (error) {
        console.error('加载预算分布失败', error)
        const mockData = [
          { range: '<1000', count: 45 },
          { range: '1000-3000', count: 120 },
          { range: '>3000', count: 65 }
        ]
        this.rawData.budget = mockData
        this.initBudgetChart(mockData)
      }
    },

    async loadDaysPreference() {
      try {
        let data = await getDaysPreference()
        if (!data || data.length === 0) {
          data = [
            { days: 1, count: 25 },
            { days: 2, count: 45 },
            { days: 3, count: 80 },
            { days: 4, count: 60 },
            { days: 5, count: 35 },
            { days: 6, count: 20 },
            { days: 7, count: 30 }
          ]
        }
        this.rawData.days = data
        this.initDaysChart(data)
      } catch (error) {
        console.error('加载天数偏好失败', error)
        const mockData = [
          { days: 1, count: 25 },
          { days: 2, count: 45 },
          { days: 3, count: 80 },
          { days: 4, count: 60 },
          { days: 5, count: 35 },
          { days: 6, count: 20 },
          { days: 7, count: 30 }
        ]
        this.rawData.days = mockData
        this.initDaysChart(mockData)
      }
    },

    async loadTopAttractions() {
      try {
        let data = await getTopAttractions()
        if (!data || data.length === 0) {
          data = [
            { name: '九寨沟', city: '阿坝', rating: 4.9, category: '自然风光' },
            { name: '峨眉山', city: '乐山', rating: 4.8, category: '自然风光' },
            { name: '都江堰', city: '成都', rating: 4.7, category: '历史古迹' },
            { name: '大熊猫基地', city: '成都', rating: 4.6, category: '野生动物' },
            { name: '宽窄巷子', city: '成都', rating: 4.5, category: '历史街区' }
          ]
        }
        this.rawData.attractions = data
        this.initAttractionsChart(data)
      } catch (error) {
        console.error('加载热门景点失败', error)
        const mockData = [
          { name: '九寨沟', city: '阿坝', rating: 4.9, category: '自然风光' },
          { name: '峨眉山', city: '乐山', rating: 4.8, category: '自然风光' },
          { name: '都江堰', city: '成都', rating: 4.7, category: '历史古迹' },
          { name: '大熊猫基地', city: '成都', rating: 4.6, category: '野生动物' },
          { name: '宽窄巷子', city: '成都', rating: 4.5, category: '历史街区' }
        ]
        this.rawData.attractions = mockData
        this.initAttractionsChart(mockData)
      }
    },

    async loadMonthlyTrend() {
      try {
        let data = await getMonthlyTrend()
        if (!data || data.length === 0) {
          data = []
          const now = new Date()
          for (let i = 5; i >= 0; i--) {
            const date = new Date(now.getFullYear(), now.getMonth() - i, 1)
            const month = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
            data.push({
              month: month,
              count: Math.floor(Math.random() * 30) + 20
            })
          }
        }
        this.rawData.trend = data
        this.initTrendChart(data)
      } catch (error) {
        console.error('加载月度趋势失败', error)
        const mockData = []
        const now = new Date()
        for (let i = 5; i >= 0; i--) {
          const date = new Date(now.getFullYear(), now.getMonth() - i, 1)
          const month = `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}`
          mockData.push({
            month: month,
            count: Math.floor(Math.random() * 30) + 20
          })
        }
        this.rawData.trend = mockData
        this.initTrendChart(mockData)
      }
    },

    async loadTravelType() {
      try {
        let data = await getTravelType()
        if (!data || data.length === 0) {
          data = [
            { travel_type: '家庭出游', count: 65 },
            { travel_type: '情侣出行', count: 50 },
            { travel_type: '独自旅行', count: 35 },
            { travel_type: '朋友组团', count: 40 },
            { travel_type: '其他', count: 20 }
          ]
        }
        // 确保字段名一致
        const processedData = data.map(item => ({
          ...item,
          type: item.travel_type || item.type || '其他'
        }))
        this.rawData.type = processedData
        this.initTypeChart(processedData)
      } catch (error) {
        console.error('加载出行类型失败', error)
        const mockData = [
          { type: '家庭出游', count: 65 },
          { type: '情侣出行', count: 50 },
          { type: '独自旅行', count: 35 },
          { type: '朋友组团', count: 40 },
          { type: '其他', count: 20 }
        ]
        this.rawData.type = mockData
        this.initTypeChart(mockData)
      }
    },

    initDestinationChart(data) {
      const chart = echarts.init(this.$refs.destinationChart)
      const destinations = data.map(item => item.destination)
      const counts = data.map(item => item.count)

      const option = {
        tooltip: {
          trigger: 'axis',
          formatter: '{b}: {c}次'
        },
        xAxis: {
          type: 'category',
          data: destinations,
          axisLabel: { rotate: 45 }
        },
        yAxis: { type: 'value' },
        series: [{
          data: counts,
          type: 'bar',
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: '#409EFF' },
              { offset: 1, color: '#66b1ff' }
            ])
          },
          emphasis: {
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                { offset: 0, color: '#3073dd' },
                { offset: 1, color: '#409EFF' }
              ])
            }
          }
        }],
        grid: { left: '3%', right: '4%', bottom: '15%', containLabel: true }
      }

      chart.setOption(option)
      this.charts.destination = chart
    },

    initBudgetChart(data) {
      const chart = echarts.init(this.$refs.budgetChart)
      const pieData = data.map(item => ({
        name: item.range,
        value: item.count
      }))

      const option = {
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        legend: { orient: 'vertical', left: 'left' },
        series: [{
          type: 'pie',
          radius: '60%',
          data: pieData,
          emphasis: {
            itemStyle: {
              shadowBlur: 10,
              shadowOffsetX: 0,
              shadowColor: 'rgba(0, 0, 0, 0.5)'
            }
          },
          label: {
            formatter: '{b}\n{d}%'
          }
        }],
        color: ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399']
      }

      chart.setOption(option)
      this.charts.budget = chart
    },

    initDaysChart(data) {
      const chart = echarts.init(this.$refs.daysChart)
      const days = data.map(item => item.days + '天')
      const counts = data.map(item => item.count)

      const option = {
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: days },
        yAxis: { type: 'value' },
        series: [{
          data: counts,
          type: 'line',
          smooth: true,
          itemStyle: { color: '#67C23A' },
          areaStyle: { color: 'rgba(103, 194, 58, 0.2)' },
          lineStyle: { width: 3 }
        }],
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true }
      }

      chart.setOption(option)
      this.charts.days = chart
    },

    initAttractionsChart(data) {
      const chart = echarts.init(this.$refs.attractionsChart)
      const names = data.map(item => item.name)
      const scores = data.map(item => item.score)

      const option = {
        tooltip: {
          trigger: 'axis',
          formatter: '{b}: {c}分'
        },
        xAxis: { type: 'value', max: 5 },
        yAxis: { type: 'category', data: names, axisLabel: { interval: 0 } },
        series: [{
          data: scores,
          type: 'bar',
          itemStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
              { offset: 0, color: '#E6A23C' },
              { offset: 1, color: '#f0c78a' }
            ])
          },
          label: {
            show: true,
            position: 'right',
            formatter: '{c}分'
          }
        }],
        grid: { left: '3%', right: '15%', bottom: '3%', containLabel: true }
      }

      chart.setOption(option)
      this.charts.attractions = chart
    },

    initTrendChart(data) {
      const chart = echarts.init(this.$refs.trendChart)
      const months = data.map(item => item.month)
      const counts = data.map(item => item.count)

      const option = {
        tooltip: { trigger: 'axis' },
        xAxis: { type: 'category', data: months },
        yAxis: { type: 'value' },
        series: [{
          data: counts,
          type: 'line',
          smooth: true,
          itemStyle: { color: '#F56C6C', width: 3 },
          areaStyle: { color: 'rgba(245, 108, 108, 0.2)' },
          symbol: 'circle',
          symbolSize: 8
        }],
        grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true }
      }

      chart.setOption(option)
      this.charts.trend = chart
    },

    initTypeChart(data) {
      const chart = echarts.init(this.$refs.typeChart)
      const roseData = data.map(item => ({
        name: item.type,
        value: item.count
      }))

      const option = {
        tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
        series: [{
          type: 'pie',
          radius: [20, 100],
          center: ['50%', '50%'],
          roseType: 'area',
          data: roseData,
          label: {
            formatter: '{b}\n{d}%'
          }
        }],
        color: ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#00CED1']
      }

      chart.setOption(option)
      this.charts.type = chart
    },

    handleChartClick(type) {
      const clickHandlers = {
        destination: () => {
          this.drillDownInfo.title = '目的地热度详情'
          this.drillDownInfo.type = 'destination'
          const total = this.rawData.destination.reduce((sum, item) => sum + item.count, 0)
          this.drillDownData = this.rawData.destination.map((item, index) => ({
            rank: index + 1,
            destination: item.destination,
            count: item.count,
            percentage: total > 0 ? ((item.count / total) * 100).toFixed(1) : 0
          }))
          this.drillDownInfo.visible = true
        },
        attractions: () => {
          this.drillDownInfo.title = '热门景点详情'
          this.drillDownInfo.type = 'attractions'
          this.drillDownData = this.rawData.attractions.map(item => ({
            name: item.name,
            city: item.city || '未知',
            score: item.score,
            category: item.category || '其他'
          }))
          this.drillDownInfo.visible = true
        },
        budget: () => {
          this.drillDownInfo.title = '预算分布详情'
          this.drillDownInfo.type = 'budget'
          this.drillDownData = this.rawData.budget.map(item => ({
            label: item.range,
            value: item.count
          }))
          this.drillDownInfo.visible = true
        }
      }

      if (clickHandlers[type]) {
        clickHandlers[type]()
      }
    },

    resetFilters() {
      this.filters = {
        timeRange: '30',
        destination: ''
      }
      this.loadAllData()
    },

    handleResize() {
      Object.values(this.charts).forEach(chart => chart.resize())
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
}

.filter-card {
  margin-bottom: 20px;
}

.dashboard-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.chart-card {
  height: 400px;
}

.chart-card.full-width {
  grid-column: span 2;
}

.chart {
  height: 320px;
  cursor: pointer;
}

.chart-large {
  height: 400px;
  cursor: pointer;
}

.drill-down-chart {
  margin-top: 20px;
  height: 300px;
}
</style>