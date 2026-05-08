<script>
  export default {
    name: "ProfilePage",
    data() {
      return {
        user: {}
      }
    },
    methods: {
      loadUser() {
        let curUser = sessionStorage.getItem("CurUser");
        if (curUser) {
          this.user = JSON.parse(curUser);
        }
      }
    },
    beforeMount() {
      this.loadUser();
    }
  }
</script>

<template>
  <div>
    <el-card shadow="hover" style="margin: 20px">
      <div slot="header" class="clearfix">
        <span style="font-size: 20px; font-weight: bold">个人中心</span>
      </div>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="账号">{{ user.no }}</el-descriptions-item>
        <el-descriptions-item label="姓名">{{ user.name }}</el-descriptions-item>
        <el-descriptions-item label="性别">
          <el-tag :type="user.sex === 1 ? 'primary' : 'success'" disable-transitions>
            {{ user.sex === 1 ? '男' : '女' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="年龄">{{ user.age }}</el-descriptions-item>
        <el-descriptions-item label="电话">{{ user.phone }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag :type="user.roleId === 0 ? 'danger' : (user.roleId === 1 ? 'primary' : 'success')" disable-transitions>
            {{ user.roleId === 0 ? '超级管理员' : (user.roleId === 1 ? '管理员' : '用户') }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<style scoped>
  .clearfix:before,
  .clearfix:after {
    display: table;
    content: "";
  }
  .clearfix:after {
    clear: both;
  }
</style>