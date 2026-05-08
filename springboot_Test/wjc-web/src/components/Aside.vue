<script>
  export default {
    name: "AsidePage",
    data(){
      return{
        user:{},
        permissions: []
      }
    },
    props:{
      isCollapse:Boolean
    },
    beforeMount() {
      const curUser = sessionStorage.getItem("CurUser");
      if (curUser){
        this.user = JSON.parse(curUser);
        this.permissions = JSON.parse(sessionStorage.getItem("permissions")|| "[]");
      }
    },
    methods:{
      toHome(){
        this.$router.push("/Index")
      },
      hasPermission(permission){
        return this.permissions.includes(permission);
      }
    }
  }
</script>

<template>
  <el-menu style="height: 100vh"
           active-text-color="#ffd04b"
           text-color="#fff"
           background-color="#545c64"
           default-active="/Home"
           :collapse="isCollapse"
           :collapse-transition="false"
           router
  >
   <el-menu-item index="/Home" @click="toHome">
     <i class="el-icon-s-home"></i>
     <span slot="title">首页</span>
   </el-menu-item>

<!--超级管理可见-->
    <template v-if="user.roleId === 0 || user.roleId === 1">
<!--人员管理-->
    <el-submenu index="personnel">
      <template slot="title">
        <i class="el-icon-user-solid"></i>
        <span>人员管理</span>
      </template>
      <template v-if="user.roleId === 0">
        <el-menu-item index="/Index/Admin" >
          <i class="el-icon-s-flag"></i>
          <span slot="title">教师管理</span>
        </el-menu-item>
      </template>
      <el-menu-item index="/Index/User">
        <i class="el-icon-s-opportunity"></i>
        <span slot="title">学生管理</span>
      </el-menu-item>
    </el-submenu>
<!--      题目管理-->
      <el-submenu index="question">
        <template slot="title">
          <i class="el-icon-document"></i>
          <span>题目管理</span>
        </template>
        <el-menu-item index="/Index/QuestionBank">
          <i class="el-icon-files"></i>
          <span slot="title">题库管理</span>
        </el-menu-item>
        <el-menu-item index="/Index/Question">
          <i class="el-icon-edit-outline"></i>
          <span slot="title">题目管理</span>
        </el-menu-item>
      </el-submenu>
<!--        考试管理-->
    <el-submenu index="exam">
      <template slot="title">
        <i class="el-icon-document"></i>
        <span>考试管理</span>
      </template>
      <el-menu-item index="/Index/Exam">
        <i class="el-icon-s-management"></i>
        <span slot="title">考试管理</span>
      </el-menu-item>
      <el-menu-item index="/Index/ExamCreate">
        <i class="el-icon-edit"></i>
        <span slot="title">考试创建</span>
      </el-menu-item>
      <el-menu-item index="/Index/ExamRecord">
        <i class="el-icon-tickets"></i>
        <span slot="title">考试记录</span>
      </el-menu-item>
    </el-submenu>

    </template>
    <template v-if="user.roleId === 2">
      <el-menu-item index="/StudentExams">
        <i class = "el-icon-document"></i>
        <span slot="title">我的考试</span>
      </el-menu-item>
      <el-menu-item index="/StudentScores">
        <i class = "el-icon-tickets"></i>
        <span slot="title">我的成绩</span>
      </el-menu-item>
    </template>
  </el-menu>
</template>

<style scoped>
</style>