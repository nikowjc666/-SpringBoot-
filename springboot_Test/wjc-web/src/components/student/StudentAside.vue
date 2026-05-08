<script>
export default {
  name:"StudentAsidePage",
  data(){
    return{
      user:{}
    }
  },
  props:{
    isCollapse: Boolean
  },
  beforeMount() {
    const curUser = sessionStorage.getItem("CurUser");
    if (curUser) {
      this.user = JSON.parse(curUser);
    }
  }
}
</script>

<template>
  <el-menu
      style="height: 100vh"
      active-text-color="#67C23A"
      text-color="#fff"
      background-color="#545c64"
      :default-active="$route.path"
      :collapse="isCollapse"
      :collapse-transition="false"
      router
  >
    <el-menu-item index="/StudentIndex">
      <i class="el-icon-s-home"></i>
      <span slot="title">首页</span>
    </el-menu-item>

    <el-menu-item index="/StudentIndex/StudentExams">
      <i class="el-icon-document"></i>
      <span slot="title">我的考试</span>
    </el-menu-item>

    <el-menu-item index="/StudentIndex/StudentScores">
      <i class="el-icon-tickets"></i>
      <span slot="title">我的成绩</span>
    </el-menu-item>

  </el-menu>
</template>

<style scoped>
</style>