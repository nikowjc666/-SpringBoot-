<script>
export default {
  name: "AsidePage",
  props: {
    isCollapse: {
      type: Boolean,
      default: false
    }
  },
  methods: {
    toHome() {
      console.log('Navigate to Home')
    }
  }
}
</script>

<template>
  <div class="header-menu-container">
    <!-- 菜单内容 -->
    <el-menu
      class="header-menu"
      :default-active="$route.path"
      mode="horizontal"
      router
      background-color="transparent"
      text-color="rgba(255,255,255,0.8)"
      active-text-color="#ffffff"
      unique-opened
    >
      <el-menu-item index="/dashboard/page1" class="menu-item">
        <i class="el-icon-school menu-icon"></i>
        <span slot="title" class="menu-title">校园概况</span>
      </el-menu-item>

      <el-menu-item index="/dashboard/page2" class="menu-item">
        <i class="el-icon-office-building menu-icon"></i>
        <span slot="title" class="menu-title">校园设施</span>
      </el-menu-item>

      <el-menu-item index="/dashboard/page3" class="menu-item">
        <i class="el-icon-s-custom menu-icon"></i>
        <span slot="title" class="menu-title">校园活动</span>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<style scoped>
/* 标题栏菜单容器 */
.header-menu-container {
  display: flex;
  align-items: center;
}

/* 标题栏菜单样式 */
.header-menu {
  border-bottom: none !important;
  background: transparent !important;
  height: 64px;
}

.header-menu /deep/ .el-menu-item {
  height: 64px;
  line-height: 64px;
  border-bottom: none !important;
  background: transparent !important;
  margin: 0 8px;
  border-radius: 8px;
  position: relative;
  transition: all 0.3s ease;
  border: 1px solid transparent;
  padding: 0 16px;
}

.header-menu /deep/ .el-menu-item:hover {
  background: rgba(255,255,255,0.1) !important;
  border-color: rgba(255,255,255,0.2);
  transform: translateY(-1px);
}

.header-menu /deep/ .el-menu-item.is-active {
  background: linear-gradient(135deg, rgba(255,255,255,0.15) 0%, rgba(255,255,255,0.25) 100%) !important;
  border-color: rgba(255,255,255,0.3);
  box-shadow: 0 2px 8px rgba(255,255,255,0.1);
}

.header-menu /deep/ .el-menu-item.is-active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60%;
  height: 3px;
  background: linear-gradient(90deg, #ffffff 0%, rgba(255,255,255,0.8) 100%);
  border-radius: 2px 2px 0 0;
}

/* 菜单图标 */
.menu-icon {
  color: rgba(255,255,255,0.8);
  font-size: 16px;
  margin-right: 8px;
  transition: all 0.3s ease;
}

.header-menu /deep/ .el-menu-item:hover .menu-icon,
.header-menu /deep/ .el-menu-item.is-active .menu-icon {
  color: #ffffff;
  transform: scale(1.05);
}

/* 菜单标题 */
.menu-title {
  color: rgba(255,255,255,0.8);
  font-weight: 500;
  transition: all 0.3s ease;
  font-size: 14px;
}

.header-menu /deep/ .el-menu-item:hover .menu-title,
.header-menu /deep/ .el-menu-item.is-active .menu-title {
  color: #ffffff;
  font-weight: 600;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .header-menu /deep/ .el-menu-item {
    margin: 0 4px;
    padding: 0 8px;
    font-size: 12px;
  }

  .menu-icon {
    font-size: 14px;
    margin-right: 6px;
  }

  .menu-title {
    font-size: 12px;
  }
}

@media (max-width: 480px) {
  .header-menu /deep/ .el-menu-item {
    margin: 0 2px;
    padding: 0 6px;
  }

  .menu-icon {
    font-size: 12px;
    margin-right: 4px;
  }

  .menu-title {
    display: none;
  }
}
</style>