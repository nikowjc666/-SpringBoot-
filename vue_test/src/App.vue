<template>
  <div id="app">
    <h1>测试 MyListener 组件</h1>
    <!-- 引入 MyListener 组件 -->
    <MyListener />
  </div>
</template>

<script>
// 导入组件
import MyListener from './MyListener.vue'

export default {
  name: 'App',
  components: {
    MyListener // 注册组件
  }
}
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
  margin-top: 60px;
}
</style>