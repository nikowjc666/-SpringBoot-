<script >
  // import router from "@/router";

  export default {
    name: "HeaderPage",
    data(){
      return{
        user : {}
      }
    },
    beforeMount(){
      let curUser = sessionStorage.getItem("CurUser");
      if(curUser){
        this.user = JSON.parse(curUser);
      }
    },
    props:{
      icon:String
    },
    methods:{
      toUser() {
        console.log('to_user')
        if(this.$route.path !== '/ProfilePage'){
          this.$router.push("/ProfilePage")
        }
      },
      togout(){
        console.log('logout')
        this.$confirm('你确定要退出登录吗?','提示',{
          confirmButtonText:'确定',
          cancelButtonText:'取消',
          type:'warning',
          center:true,
        }).then(()=>{
          this.$message({
            type:'success',
            message:'退出登录成功'
          })
          this.$router.push("/")
          sessionStorage.clear()
        }).catch(()=>{
          // 用户点击取消，不做任何操作
        })
      },
      collapse(){
        this.$emit('doCollapse')
      }
    }
  }
</script>

<template>
  <div style="display: flex;line-height: 60px">
    <div style="margin-top: 8px">
      <i :class="icon" style="font-size: 20px" @click="collapse"></i>
    </div>
  <div style="flex: 1;text-align: center;font-size: 34px">
    <span>欢迎来到考试在线系统</span>
  </div>
    <el-dropdown>
      <span>{{ user.name }}</span><i class="el-icon-arrow-down" style="margin-left: 5px"></i>
      <el-dropdown-menu slot="dropdown">
        <el-dropdown-item @click.native="toUser">个人中心</el-dropdown-item>
        <el-dropdown-item @click.native="togout">退出登录</el-dropdown-item>
      </el-dropdown-menu>
    </el-dropdown>
  </div>
</template>

<style scoped>

</style>