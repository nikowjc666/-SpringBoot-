<template>
  <el-container style="height: 100%; border: 1px solid #eee">
    <el-aside :width="aside_width" style="background-color: rgb(238, 241, 246);height: 100%">
      <AsidePage :isCollapse="isCollapse"></AsidePage>
    </el-aside>

    <el-container style="height: 100%">
      <el-header style="text-align: right; font-size: 12px;border-bottom: rgba(168,168,168,0.3) 1px solid">
        <HeaderPage @doCollapse="doCollapse" :icon="icon">
        </HeaderPage>
      </el-header>
      <el-main style="height: 100%">
        <router-view v-if="$route.path !== '/Index'"></router-view>
        <component v-else :is="homeComponent"></component>
      </el-main>
    </el-container>
  </el-container>
</template>

<script>
import AsidePage from "@/components/Aside.vue";
import HeaderPage from "@/components/Header.vue";
import MainPage from "@/components/Main.vue";
import AdminHome from "@/components/admin/AdminHome.vue";

export default {
  name: "IndexPage",
  components: {MainPage, HeaderPage, AsidePage, AdminHome},
  data(){
    return{
      isCollapse:false,
      aside_width:'200px',
      icon:'el-icon-s-fold',
      homeComponent: 'MainPage'
    }
  },
  mounted() {
    this.setHomeComponent()
  },
  methods:{
    setHomeComponent() {
      const curUser = sessionStorage.getItem("CurUser")
      if (curUser) {
        const user = JSON.parse(curUser)
        // 超级管理员显示AdminHome，教师显示MainPage
        if (user.roleId === 0) {
          this.homeComponent = 'AdminHome'
        } else {
          this.homeComponent = 'MainPage'
        }
      }
    },
    doCollapse(){
      console.log(123)
      this.isCollapse = !this.isCollapse
      if (!this.isCollapse){//展开
        this.aside_width='200px'
        this.icon='el-icon-s-fold'
      }else {//收起
        this.aside_width='80px'
        this.icon='el-icon-s-unfold'
      }
    }
  }
}
</script>

<style>

</style>

