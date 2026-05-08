<template>
  <el-container style="height: 100vh; border: 1px solid #eee">
    <!-- 头部 -->
    <el-header style="background: linear-gradient(135deg, #5cadff 0%, #a855f7 50%, #722ed1 100%); color: white; display: flex; justify-content: space-between; align-items: center; padding: 0 24px; box-shadow: 0 4px 20px rgba(0,0,0,0.15); height: 64px; position: relative; overflow: hidden;">
      <!-- 头部装饰背景 -->
      <div class="header-bg-decoration">
        <div class="bg-shape shape-1"></div>
        <div class="bg-shape shape-2"></div>
        <div class="bg-shape shape-3"></div>
      </div>

      <div class="header-left">
        <div class="logo-container">
          <i class="el-icon-school"></i>
          <div class="logo-glow"></div>
        </div>
        <div class="title-section">
          <span class="project-name">校园报名系统</span>
          <span class="project-subtitle">让青春更有意义</span>
        </div>
      </div>

      <!-- 导航菜单 -->
      <div class="header-menu">
        <AsidePage :isCollapse="false"></AsidePage>
      </div>
    </el-header>

    <!-- 主内容区域 -->
    <el-main style="height: calc(100vh - 64px); padding: 0;">
      <router-view />
    </el-main>
  </el-container>
</template>

<script>
import AsidePage from "./Aside.vue"

export default {
  name: "AppLayout",
  components: { AsidePage },
  data() {
    return {
      aside_width: '200px',
      isCollapse: false
    }
  },
}
</script>

<style scoped>
/* 头部装饰背景 */
.header-bg-decoration {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
  pointer-events: none;
}

.bg-shape {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
  animation: float 8s ease-in-out infinite;
}

.shape-1 {
  width: 120px;
  height: 120px;
  top: -60px;
  right: -30px;
  animation-delay: 0s;
}

.shape-2 {
  width: 80px;
  height: 80px;
  bottom: -40px;
  right: 150px;
  animation-delay: 3s;
}

.shape-3 {
  width: 60px;
  height: 60px;
  top: 10px;
  left: 25%;
  animation-delay: 6s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px) scale(1) rotate(0deg);
  }
  50% {
    transform: translateY(-15px) scale(1.1) rotate(180deg);
  }
}

/* 头部左侧 */
.header-left {
  display: flex;
  align-items: center;
  z-index: 2;
  position: relative;
  gap: 16px;
}

.logo-container {
  position: relative;
  width: 48px;
  height: 48px;
  border-radius: 12px;
  background: rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.logo-container:hover {
  transform: scale(1.05);
  background: rgba(255, 255, 255, 0.25);
  box-shadow: 0 4px 12px rgba(0,0,0,0.15);
}

.logo-container i {
  font-size: 24px;
  color: white;
  position: relative;
  z-index: 2;
  filter: drop-shadow(0 2px 4px rgba(0,0,0,0.1));
}

.logo-glow {
  position: absolute;
  top: -4px;
  left: -4px;
  right: -4px;
  bottom: -4px;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 16px;
  filter: blur(8px);
  animation: logoPulse 3s ease-in-out infinite;
}

@keyframes logoPulse {
  0%, 100% {
    opacity: 0.3;
    transform: scale(1);
  }
  50% {
    opacity: 0.6;
    transform: scale(1.1);
  }
}

.title-section {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.project-name {
  font-size: 20px;
  font-weight: 700;
  background: linear-gradient(45deg, #ffffff, #e0f2fe);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1.2;
  text-shadow: 0 2px 4px rgba(0,0,0,0.1);
  letter-spacing: 0.5px;
}

.project-subtitle {
  font-size: 12px;
  opacity: 0.85;
  font-weight: 400;
  margin-top: 2px;
  color: rgba(255, 255, 255, 0.95);
  font-style: italic;
}

/* 标题栏菜单 */
.header-menu {
  flex: 1;
  display: flex;
  justify-content: flex-end;
  margin: 0 24px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .project-name {
    font-size: 16px;
  }

  .project-subtitle {
    font-size: 11px;
  }

  .logo-container {
    width: 40px;
    height: 40px;
  }

  .logo-container i {
    font-size: 20px;
  }

  .header-left {
    gap: 12px;
  }

  .header-menu {
    margin: 0 12px;
  }
}

@media (max-width: 480px) {
  .title-section {
    display: none;
  }

  .logo-container {
    width: 36px;
    height: 36px;
  }

  .logo-container i {
    font-size: 18px;
  }

  .header-menu {
    margin: 0 8px;
  }
}
</style>
