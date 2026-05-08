<script>
export default {
  name: "StudentHeaderPage",
  data() {
    return {
      user: {}
    }
  },
  beforeMount() {
    let curUser = sessionStorage.getItem("CurUser");
    if (curUser) {
      this.user = JSON.parse(curUser);
    }
  },
  props: {
    icon: String
  },
  methods: {
    toProfile() {
      if (this.$route.path !== '/StudentProfile') {
        this.$router.push("/StudentIndex/StudentProfile")
      }
    },
    logout() {
      this.$confirm('你确定要退出登录吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
        center: true,
      }).then(() => {
        this.$message({
          type: 'success',
          message: '退出登录成功'
        })
        sessionStorage.clear()
        this.$router.push("/")
      }).catch(() => {
        // 用户点击取消，不做任何操作
      })
    },
    collapse() {
      this.$emit('doCollapse')
    }
  }
}
</script>

<template>
  <div style="display: flex; line-height: 60px">
    <div style="margin-top: 8px">
      <i :class="icon" style="font-size: 20px; cursor: pointer" @click="collapse"></i>
    </div>
    <div style="flex: 1; text-align: center; font-size: 24px; color: white">
      <span>在线考试系统 - 学生中心</span>
    </div>
    <el-dropdown>
      <span style="color: white; cursor: pointer">
        {{ user.name }} (学生)
        <i class="el-icon-arrow-down" style="margin-left: 5px"></i>
      </span>
      <el-dropdown-menu slot="dropdown">
        <el-dropdown-item @click.native="toProfile">
          <i class="el-icon-user"></i>
          个人中心
        </el-dropdown-item>
        <el-dropdown-item @click.native="logout">
          <i class="el-icon-switch-button"></i>
          退出登录
        </el-dropdown-item>
      </el-dropdown-menu>
    </el-dropdown>
  </div>
</template>

<style scoped>
.el-dropdown {
  color: white;
}

.el-dropdown-menu {
  margin-top: 5px;
}

.el-dropdown-menu__item {
  display: flex;
  align-items: center;
}

.el-dropdown-menu__item i {
  margin-right: 8px;
}
</style>


