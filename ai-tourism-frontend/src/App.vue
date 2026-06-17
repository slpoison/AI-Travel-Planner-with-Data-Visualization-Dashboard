<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script>
export default {
  name: 'App',
  mounted() {
    // 初始化主题
    const theme = localStorage.getItem('theme') || 'auto'
    document.documentElement.setAttribute('data-theme', theme)
    
    // 监听系统主题变化
    if (window.matchMedia) {
      window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', (e) => {
        const currentTheme = localStorage.getItem('theme') || 'auto'
        if (currentTheme === 'auto') {
          document.documentElement.setAttribute('data-theme', e.matches ? 'dark' : 'light')
        }
      })
    }
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  touch-action: manipulation;
}

body {
  font-family: 'Microsoft YaHei', Arial, sans-serif;
  background-color: #f5f7fa;
}

#app {
  width: 100%;
  min-height: 100vh;
}

/* 暗色主题样式 */
[data-theme="dark"] {
  --bg-color: #1a1a2e;
  --text-color: #e0e0e0;
  --card-bg: #16213e;
  --border-color: #2d2d44;
}

[data-theme="dark"] body {
  background-color: #1a1a2e;
  color: #e0e0e0;
}

[data-theme="dark"] .el-card {
  background-color: #16213e;
  border-color: #2d2d44;
  color: #e0e0e0;
}

[data-theme="dark"] .el-table {
  background-color: #16213e;
  color: #e0e0e0;
}

[data-theme="dark"] .el-table th {
  background-color: #1a1a2e;
  color: #e0e0e0;
}

[data-theme="dark"] .el-table tr {
  background-color: #16213e;
  color: #e0e0e0;
}

[data-theme="dark"] .el-input__inner {
  background-color: #2d2d44;
  border-color: #3d3d54;
  color: #e0e0e0;
}

[data-theme="dark"] .el-textarea__inner {
  background-color: #2d2d44;
  border-color: #3d3d54;
  color: #e0e0e0;
}

[data-theme="dark"] .el-menu {
  background-color: #16213e;
  border-color: #2d2d44;
}

[data-theme="dark"] .el-menu-item {
  color: #e0e0e0;
}

[data-theme="dark"] .el-menu-item:hover {
  background-color: #1a1a2e;
}

[data-theme="dark"] .el-aside {
  background-color: #16213e;
}

[data-theme="dark"] .el-header {
  background-color: #16213e;
  color: #e0e0e0;
}

[data-theme="dark"] .el-tabs__item {
  color: #e0e0e0;
}

[data-theme="dark"] .el-form-item__label {
  color: #e0e0e0;
}

[data-theme="dark"] .el-button {
  background-color: #2d2d44;
  border-color: #3d3d54;
  color: #e0e0e0;
}

[data-theme="dark"] .el-descriptions {
  color: #e0e0e0;
}

[data-theme="dark"] .el-dialog {
  background-color: #16213e;
}

[data-theme="dark"] .el-message-box {
  background-color: #16213e;
  color: #e0e0e0;
}
</style>
