<script>
export default {
  name : "PageOnePage",
  data() {
    return {
      stats: [
        {
          icon: "👥",
          number: 12500,
          title: "在校师生",
          color: "#409eff"
        },
        {
          icon: "🏢",
          number: 25,
          title: "教学楼宇",
          unit: "栋",
          color: "#67c23a"
        },
        {
          icon: "📚",
          number: 85,
          title: "图书藏量",
          unit: "万册",
          color: "#e6a23c"
        },
        {
          icon: "🌳",
          number: 98,
          title: "绿化覆盖率",
          unit: "%",
          color: "#f56c6c"
        }
      ]
    }
  },
  computed: {
    formattedStats() {
      return this.stats.map(stat => ({
        ...stat,
        formattedNumber: this.formatNumber(stat.number, stat.unit)
      }))
    }
  },
  methods: {
    formatNumber(number, unit) {
      if (unit === '万册' || unit === '栋') {
        return number.toLocaleString()
      } else if (unit === '%') {
        return number + '%'
      }
      return number.toLocaleString()
    }
  }
}
</script>

<template>
  <div class="home-content">
    <div class="page-header">
      <h1 v-animate-on-scroll>🏫 校园概况</h1>
      <p v-animate-on-scroll>欢迎来到我们的美丽校园，这里是学习和成长的乐园。</p>
    </div>

    <div class="stats-grid">
      <div
        v-for="(stat, index) in formattedStats"
        :key="index"
        class="stat-card"
        :style="{ borderLeftColor: stat.color }"
        v-animate-on-scroll
        v-glow="stat.color"
      >
        <div class="stat-icon" :style="{ backgroundColor: stat.color }">
          {{ stat.icon }}
        </div>
        <div class="stat-info">
          <h3 v-count-up:1500="stat.number">{{ stat.formattedNumber }}</h3>
          <p>{{ stat.title }}</p>
        </div>
      </div>
    </div>

    <div class="school-info">
      <div class="info-section" v-animate-on-scroll>
        <h2>📖 学校简介</h2>
        <p>我们学校秉承"以学生为本，全面发展"的办学理念，致力于培养具有创新精神和实践能力的优秀人才。校园环境优美，设施完善，师资力量雄厚，是莘莘学子求学深造的理想场所。</p>
        <img src="https://p1.ssl.qhmsg.com/t0148cb44ba1fb18516.jpg" style="width: 100%" >
      </div>

      <div class="info-section" v-animate-on-scroll>
        <h2>🎯 办学特色</h2>
        <ul>
          <li v-animate-on-scroll>🌟 注重素质教育，培养全面发展的人才</li>
          <li v-animate-on-scroll>🔬 加强实践教学，提高学生的创新能力</li>
          <li v-animate-on-scroll>🤝 开展国际交流，开阔学生的全球视野</li>
          <li v-animate-on-scroll>💼 注重就业指导，确保学生高质量就业</li>
        </ul>
        <div class="features-grid">
          <div class="feature-item">
            <div class="feature-icon">🌟</div>
            <div class="feature-content">
              <h4>素质教育</h4>
              <p>全面发展</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">🔬</div>
            <div class="feature-content">
              <h4>实践教学</h4>
              <p>创新培养</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">🤝</div>
            <div class="feature-content">
              <h4>国际交流</h4>
              <p>全球视野</p>
            </div>
          </div>
          <div class="feature-item">
            <div class="feature-icon">💼</div>
            <div class="feature-content">
              <h4>就业指导</h4>
              <p>高质量就业</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.home-content {
  padding: 30px 20px;
  max-width: 1400px;
  margin: 0 auto;
  background: #f8f9fa;
  min-height: 100vh;
}

.page-header {
  text-align: center;
  margin-bottom: 50px;
  padding-bottom: 30px;
  border-bottom: 2px solid #e4e7ed;
}

.page-header h1 {
  color: #303133;
  margin: 0 0 12px 0;
  font-size: 36px;
  font-weight: 600;
  letter-spacing: 1px;
}

.page-header p {
  color: #606266;
  margin: 0;
  font-size: 16px;
  font-weight: 300;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 24px;
  margin-bottom: 40px;
}

.stat-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid #ebeef5;
  border-left: 4px solid;
}

.stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.12);
  border-color: #c0c4cc;
}

.stat-icon {
  font-size: 48px;
  margin-right: 18px;
  min-width: 60px;
  text-align: center;
  line-height: 1;
}

.stat-info {
  flex: 1;
}

.stat-info h3 {
  margin: 0 0 8px 0;
  font-size: 28px;
  font-weight: 600;
  color: #303133;
}

.stat-info p {
  margin: 0;
  color: #606266;
  font-size: 14px;
  font-weight: 500;
}

.school-info {
  margin-top: 50px;
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

.info-section {
  background: white;
  border-radius: 16px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid #ebeef5;
  transition: all 0.3s ease;
}

.info-section:hover {
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
}

.info-section h2 {
  color: #303133;
  margin: 0 0 20px 0;
  font-size: 22px;
  font-weight: 600;
}

.info-section p {
  color: #606266;
  line-height: 1.8;
  margin: 0;
  text-align: left;
  font-size: 15px;
}

.info-section ul {
  color: #606266;
  line-height: 2;
  padding-left: 20px;
  margin: 0;
}

.info-section li {
  margin-bottom: 12px;
  font-size: 15px;
}

@media (max-width: 768px) {
  .school-info {
    grid-template-columns: 1fr;
  }
}

/* 自定义指令动画效果 */
.animate-in {
  animation: fadeInUp 0.8s ease-out forwards;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 为统计卡片添加延迟动画 */
.stat-card {
  opacity: 0;
}

.stat-card.animate-in {
  animation: slideInScale 0.6s ease-out forwards;
}

@keyframes slideInScale {
  from {
    opacity: 0;
    transform: translateY(20px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* 列表项动画 */
.info-section li {
  opacity: 0;
  animation: fadeInLeft 0.6s ease-out forwards;
}

.info-section li:nth-child(1) { animation-delay: 0.1s; }
.info-section li:nth-child(2) { animation-delay: 0.2s; }
.info-section li:nth-child(3) { animation-delay: 0.3s; }
.info-section li:nth-child(4) { animation-delay: 0.4s; }

@keyframes fadeInLeft {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

/* 数字计数器样式优化 */
.stat-info h3 {
  font-weight: bold;
  transition: color 0.3s ease;
}

.stat-card:hover .stat-info h3 {
  color: #66b1ff !important;
}

/* 图片悬停效果 */
.info-section img {
  transition: all 0.3s ease;
  border-radius: 8px;
  margin-top: 20px;
}

.info-section img:hover {
  transform: scale(1.02);
}

/* 办学特色展示网格 */
.features-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-top: 24px;
}

.feature-item {
  display: flex;
  align-items: center;
  padding: 16px;
  background: linear-gradient(135deg, #f8f9fa 0%, #ffffff 100%);
  border-radius: 12px;
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
}

.feature-item:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-color: #409eff;
  background: linear-gradient(135deg, #f0f9ff 0%, #ffffff 100%);
}

.feature-icon {
  font-size: 36px;
  margin-right: 12px;
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  border-radius: 12px;
  flex-shrink: 0;
}

.feature-content {
  flex: 1;
}

.feature-content h4 {
  margin: 0 0 4px 0;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}

.feature-content p {
  margin: 0;
  color: #606266;
  font-size: 13px;
}

@media (max-width: 768px) {
  .features-grid {
    grid-template-columns: 1fr;
  }
}
</style>