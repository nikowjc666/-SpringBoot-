<template>
  <div id="app">
<!--    <IndexPage></IndexPage>-->
    <router-view/>
  </div>
</template>

<script>
// import IndexPage from "./components/Index.vue";


export default {
  name: 'App',
  components: {
  }
}
</script>

<style>
html, body {
  height: 100%;
  margin: 0;
  padding: 0;
}

#app {
  height: 100vh;
  width: 100vw;
}
</style>
