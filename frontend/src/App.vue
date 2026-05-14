<template>
  <div id="app">
    <el-container>
      <el-header>
        <h1>校园选课冲突系统</h1>
        <el-menu mode="horizontal" :router="true" default-active="/">
          <el-menu-item index="/">课程列表</el-menu-item>
          <el-menu-item index="/my-courses">我的选课</el-menu-item>
          <el-menu-item index="/statistics">统计信息</el-menu-item>
        </el-menu>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script>
export default {
  name: 'App'
}
</script>

<style>
#app {
  font-family: 'Microsoft YaHei', sans-serif;
}
.el-header {
  background-color: #409EFF;
  color: white;
  padding: 0;
}
.el-header h1 {
  display: inline-block;
  margin: 0 20px;
  line-height: 60px;
  font-size: 24px;
}
.el-menu {
  background-color: #409EFF;
  border-bottom: none;
  float: right;
}
.el-menu-item {
  color: white !important;
}
.el-menu-item:hover, .el-menu-item.is-active {
  background-color: #66b1ff !important;
}
.el-main {
  padding: 20px;
}
</style>
