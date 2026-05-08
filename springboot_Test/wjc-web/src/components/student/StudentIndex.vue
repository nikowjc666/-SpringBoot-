<script>
  import StudentAside from "@/components/student/StudentAside.vue";
  import StudentHeader from "@/components/student/StudentHeader.vue";
  import StudentMain from "@/components/student/StudentMain.vue";

  export default {
    name: "StudentIndexPage",
    components: {StudentMain, StudentHeader, StudentAside},
    data(){
      return {
        isCollapse: false,
        aside_width: '200px',
        icon: 'el-icon-s-fold'
      }
    },
    methods:{
      doCollapse() {
        this.isCollapse = !this.isCollapse;
        if (!this.isCollapse){
          this.aside_width = '200px';
          this.icon = 'el-icon-s-fold';
        }else {
          this.aside_width = '80px';
          this.icon = 'el-icon-s-unfold';
        }
      }
    }
  }
</script>

<template>
  <el-container style="height: 100%; border: 1px solid #eee">
    <el-aside :width="aside_width" style="background-color: rgb(238, 241, 246);height: 100%">
      <StudentAside :isCollapse="isCollapse"></StudentAside>
    </el-aside>

    <el-container style="height: 100%">
      <el-header style="text-align: right; font-size: 12px;border-bottom: rgba(168,168,168,0.3) 1px solid">
        <StudentHeader @doCollapse="doCollapse" :icon="icon"></StudentHeader>
      </el-header>
      <el-main style="height: 100%">
        <router-view v-if="$route.path !== '/StudentIndex'"></router-view>
        <StudentMain v-else></StudentMain>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
  .el-container {
    height: 100vh;
    width: 100vw;
  }
  .el-header {
    background-color: #67C23A;
    color: #333;
    line-height: 60px;
    height: 60px;
  }
  .el-main {
    padding: 5px;
    height: calc(100vh - 60px);
    overflow: auto;
  }
  .el-aside {
    color: #333;
    height: 100vh;
    overflow-y: auto;
  }
</style>