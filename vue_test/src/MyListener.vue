<template>
    <div class="my-listener">
      <h3>MyListener 组件</h3>
      <p>处理后 Message: {{ processedMessage }}</p>
      <p>处理后 Count: {{ processedCount }}</p>
      <button @click="updateMessage">修改 Message</button>
      <button @click="updateCount">修改 Count</button>
    </div>
  </template>
  
  <script>
  export default {
    name: 'MyListener',
    data() {
      return {
        message: 'hello vue',
        count: 54321
      }
    },
    computed: {
      processedMessage() {
        return this.message ? this.message.toUpperCase() : ''
      },
      processedCount() {
        return typeof this.count === 'number' ? this.count % 10000 : 0
      }
    },
    methods: {
      updateMessage() {
        this.message = 'Hello World' + Math.random().toString(36).slice(2, 5)
      },
      updateCount() {
        this.count = Math.floor(Math.random() * 1000000) // 生成 0-999999 的随机数
      }
    }
  }
  </script>
  
  <style scoped>
  .my-listener {
    border: 1px solid #eee;
    padding: 20px;
    margin: 20px 0;
    border-radius: 8px;
  }
  button {
    margin-right: 10px;
    padding: 6px 12px;
    cursor: pointer;
  }
  p {
    margin: 10px 0;
  }
  </style>