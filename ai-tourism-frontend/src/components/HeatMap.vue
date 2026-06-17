<template>
  <div class="heat-map">
    <el-card>
      <div slot="header">
        <span>热门景点分布</span>
      </div>
      <el-table :data="attractions" border>
        <el-table-column prop="name" label="景点"></el-table-column>
        <el-table-column prop="city" label="城市"></el-table-column>
      </el-table>
    </el-card>
  </div>
</template>
<script>
export default {
  name: "HeatMap",
  data() {
    return { attractions: [{name:"故宫",city:"北京"}]};
  }
};
</script>
<style scoped>.heat-map { width: 100%; }</style>
