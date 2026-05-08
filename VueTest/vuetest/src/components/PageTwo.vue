<script>
export default {
  name: "PageTwoPage",
  data() {
    return {
      expandedCard: null, // 当前展开的卡片
      currentView: 'LibraryDetail', // 动态组件当前视图
      facilityData: {
        library: {
          title: '图书馆',
          visitors: 1250,
          books: 850000,
          seats: 800
        },
        gym: {
          title: '体育馆',
          courts: 8,
          equipment: 150,
          events: 45
        },
        cafeteria: {
          title: '食堂',
          restaurants: 12,
          capacity: 2000,
          rating: 4.8
        }
      }
    }
  },
  methods: {
    toggleCard(cardType) {
      // 如果点击的是当前展开的卡片，则收起；否则展开新的卡片
      this.expandedCard = this.expandedCard === cardType ? null : cardType
    },
    isExpanded(cardType) {
      return this.expandedCard === cardType
    }
  },
  computed: {
    // 根据当前展开的卡片自动切换动态组件
    dynamicComponent() {
      if (this.expandedCard === 'library') return 'LibraryDetail'
      if (this.expandedCard === 'gym') return 'GymDetail'
      if (this.expandedCard === 'cafeteria') return 'CafeteriaDetail'
      return 'LibraryDetail'
    }
  },
  components: {
    LibraryDetail: {
      render(h) {
        return h('div', { class: 'detail-info' }, [
          h('p', { style: { marginBottom: '8px' } }, '📚 开放时间：24小时开放'),
          h('p', { style: { marginBottom: '8px' } }, '📖 特色服务：电子阅览室、自习室、研讨室'),
          h('p', { style: { margin: 0 } }, '💡 借阅规则：每人最多借阅10本，借期30天')
        ])
      }
    },
    GymDetail: {
      render(h) {
        return h('div', { class: 'detail-info' }, [
          h('p', { style: { marginBottom: '8px' } }, '🏃‍♂️ 开放时间：6:00 - 22:00'),
          h('p', { style: { marginBottom: '8px' } }, '🏀 场地类型：篮球场、足球场、羽毛球场'),
          h('p', { style: { margin: 0 } }, '💪 特色设施：健身房、游泳馆、攀岩墙')
        ])
      }
    },
    CafeteriaDetail: {
      render(h) {
        return h('div', { class: 'detail-info' }, [
          h('p', { style: { marginBottom: '8px' } }, '🍽️ 营业时间：早餐 6:30-9:00，午餐 11:00-14:00'),
          h('p', { style: { marginBottom: '8px' } }, '🏪 楼层分布：一层快餐、二层特色、三层精品'),
          h('p', { style: { margin: 0 } }, '💳 支付方式：校园卡、微信、支付宝')
        ])
      }
    }
  }
}
</script>

<template>
  <div class="facility-content">
    <div class="page-header">
      <h1>🏫 校园设施</h1>
      <p>探索我们美丽的校园环境和现代化设施</p>
    </div>

    <div class="facility-grid">
      <!-- 图书馆卡片 -->
      <div class="facility-card" @click="toggleCard('library')" :class="{ expanded: isExpanded('library') }">
        <div class="facility-header">
          <div class="facility-icon">📚</div>
          <div class="facility-info">
            <h3>图书馆</h3>
            <p>藏书50万册，24小时开放</p>
          </div>
          <div class="expand-icon">
            <i :class="isExpanded('library') ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"></i>
          </div>
        </div>

        <!-- 展开的详情内容 -->
        <div v-if="isExpanded('library')" class="facility-details">
          <div class="facility-stats">
            <div class="stat-card" style="border-left-color: #409eff;">
              <div class="stat-icon" style="background-color: #409eff;">👥</div>
              <div class="stat-info">
                <h3>{{ facilityData.library.visitors.toLocaleString() }}</h3>
                <p>今日访客</p>
              </div>
            </div>
            <div class="stat-card" style="border-left-color: #67c23a;">
              <div class="stat-icon" style="background-color: #67c23a;">📖</div>
              <div class="stat-info">
                <h3>{{ facilityData.library.books.toLocaleString() }}</h3>
                <p>图书总量</p>
              </div>
            </div>
            <div class="stat-card" style="border-left-color: #e6a23c;">
              <div class="stat-icon" style="background-color: #e6a23c;">💺</div>
              <div class="stat-info">
                <h3>{{ facilityData.library.seats.toLocaleString() }}</h3>
                <p>阅览座位</p>
              </div>
            </div>
          </div>
          <!-- 动态组件：显示详细信息 -->
          <div class="dynamic-detail-section">
            <component :is="dynamicComponent"></component>
          </div>
        </div>
      </div>

      <!-- 体育馆卡片 -->
      <div class="facility-card" @click="toggleCard('gym')" :class="{ expanded: isExpanded('gym') }">
        <div class="facility-header">
          <div class="facility-icon">🏃‍♂️</div>
          <div class="facility-info">
            <h3>体育场馆</h3>
            <p>标准足球场、篮球场、羽毛球馆</p>
          </div>
          <div class="expand-icon">
            <i :class="isExpanded('gym') ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"></i>
          </div>
        </div>

        <!-- 展开的详情内容 -->
        <div v-if="isExpanded('gym')" class="facility-details">
          <div class="facility-stats">
            <div class="stat-card" style="border-left-color: #f56c6c;">
              <div class="stat-icon" style="background-color: #f56c6c;">🏀</div>
              <div class="stat-info">
                <h3>{{ facilityData.gym.courts }}个</h3>
                <p>运动场地</p>
              </div>
            </div>
            <div class="stat-card" style="border-left-color: #409eff;">
              <div class="stat-icon" style="background-color: #409eff;">🏋️</div>
              <div class="stat-info">
                <h3>{{ facilityData.gym.equipment }}台</h3>
                <p>健身器材</p>
              </div>
            </div>
            <div class="stat-card" style="border-left-color: #67c23a;">
              <div class="stat-icon" style="background-color: #67c23a;">🎯</div>
              <div class="stat-info">
                <h3>{{ facilityData.gym.events }}场</h3>
                <p>本月赛事</p>
              </div>
            </div>
          </div>
          <!-- 动态组件：显示详细信息 -->
          <div class="dynamic-detail-section">
            <component :is="dynamicComponent"></component>
          </div>
        </div>
      </div>

      <!-- 食堂卡片 -->
      <div class="facility-card" @click="toggleCard('cafeteria')" :class="{ expanded: isExpanded('cafeteria') }">
        <div class="facility-header">
          <div class="facility-icon">🍽️</div>
          <div class="facility-info">
            <h3>食堂</h3>
            <p>三层美食广场，百家美食</p>
          </div>
          <div class="expand-icon">
            <i :class="isExpanded('cafeteria') ? 'el-icon-arrow-up' : 'el-icon-arrow-down'"></i>
          </div>
        </div>

        <!-- 展开的详情内容 -->
        <div v-if="isExpanded('cafeteria')" class="facility-details">
          <div class="facility-stats">
            <div class="stat-card" style="border-left-color: #e6a23c;">
              <div class="stat-icon" style="background-color: #e6a23c;">🏪</div>
              <div class="stat-info">
                <h3>{{ facilityData.cafeteria.restaurants }}家</h3>
                <p>餐厅数量</p>
              </div>
            </div>
            <div class="stat-card" style="border-left-color: #f56c6c;">
              <div class="stat-icon" style="background-color: #f56c6c;">👥</div>
              <div class="stat-info">
                <h3>{{ facilityData.cafeteria.capacity.toLocaleString() }}人</h3>
                <p>就餐容量</p>
              </div>
            </div>
            <div class="stat-card" style="border-left-color: #67c23a;">
              <div class="stat-icon" style="background-color: #67c23a;">⭐</div>
              <div class="stat-info">
                <h3>{{ facilityData.cafeteria.rating }}分</h3>
                <p>满意度评分</p>
              </div>
            </div>
          </div>
          <!-- 动态组件：显示详细信息 -->
          <div class="dynamic-detail-section">
            <component :is="dynamicComponent"></component>
          </div>
        </div>
      </div>
    </div>

    <div class="facility-grid">
      <div class="facility-card">
        <div class="facility-icon">🏢</div>
        <div class="facility-info">
          <h3>教学楼</h3>
          <p>12栋现代化教学楼</p>
          <p>智能教室、多媒体设备齐全</p>
        </div>
      </div>

      <div class="facility-card">
        <div class="facility-icon">🏠</div>
        <div class="facility-info">
          <h3>宿舍楼</h3>
          <p>8栋学生公寓，环境优美</p>
          <p>24小时保安，免费WiFi，生活便利</p>
        </div>
      </div>

      <div class="facility-card">
        <div class="facility-icon">🌿</div>
        <div class="facility-info">
          <h3>花园广场</h3>
          <p>绿树成荫，风景如画</p>
          <p>学生休闲娱乐的理想场所</p>
        </div>
      </div>
    </div>

    <!-- 更多设施 -->
    <div class="more-facilities-section">
      <h2 class="section-title">🏛️ 更多校园设施</h2>
      <div class="more-facilities-grid">
        <div class="more-facility-item">
          <div class="more-facility-icon">💻</div>
          <h4>计算机中心</h4>
          <p>500+台高性能电脑，24小时开放</p>
        </div>
        <div class="more-facility-item">
          <div class="more-facility-icon">🎭</div>
          <h4>大礼堂</h4>
          <p>可容纳2000人，举办各类活动</p>
        </div>
        <div class="more-facility-item">
          <div class="more-facility-icon">🏥</div>
          <h4>校医院</h4>
          <p>24小时医疗服务，专业医疗团队</p>
        </div>
        <div class="more-facility-item">
          <div class="more-facility-icon">🏪</div>
          <h4>超市</h4>
          <p>生活用品齐全，价格实惠</p>
        </div>
        <div class="more-facility-item">
          <div class="more-facility-icon">🚌</div>
          <h4>校车服务</h4>
          <p>免费接送，覆盖校园各区域</p>
        </div>
        <div class="more-facility-item">
          <div class="more-facility-icon">📱</div>
          <h4>服务中心</h4>
          <p>一站式服务，办理各类事务</p>
        </div>
      </div>
    </div>

    <!-- 使用指南 -->
    <div class="usage-guide-section">
      <h2 class="section-title">📋 设施使用指南</h2>
      <div class="guide-content">
        <div class="guide-card">
          <div class="guide-icon">⏰</div>
          <h3>开放时间</h3>
          <ul>
            <li>图书馆：24小时开放</li>
            <li>体育馆：6:00 - 22:00</li>
            <li>食堂：早餐 6:30-9:00，午餐 11:00-14:00，晚餐 17:00-20:00</li>
            <li>计算机中心：7:00 - 23:00</li>
          </ul>
        </div>
        <div class="guide-card">
          <div class="guide-icon">📝</div>
          <h3>预约方式</h3>
          <ul>
            <li>体育馆场地：通过校园App预约</li>
            <li>图书馆研讨室：提前3天预约</li>
            <li>大礼堂：需提前一周申请</li>
            <li>计算机中心：无需预约，先到先得</li>
          </ul>
        </div>
        <div class="guide-card">
          <div class="guide-icon">💡</div>
          <h3>温馨提示</h3>
          <ul>
            <li>使用设施时请保持安静，爱护公物</li>
            <li>离开时请带走个人物品，保持整洁</li>
            <li>如有问题可联系各设施管理员</li>
            <li>紧急情况请拨打校园热线：400-XXX-XXXX</li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.facility-content {
  padding: 30px 20px;
  max-width: 1400px;
  margin: 0 auto;
  background: #f8f9fa;
  min-height: 100vh;
  position: relative;
  /* 页面两侧装饰 - 渐变边框 */
  border-left: 4px solid transparent;
  border-right: 4px solid transparent;
  border-image: linear-gradient(180deg, 
    rgba(64, 158, 255, 0.3) 0%, 
    rgba(64, 158, 255, 0.1) 50%, 
    rgba(64, 158, 255, 0.3) 100%) 1;
  /* 页面两侧渐变阴影装饰 */
  box-shadow: 
    inset 200px 0 200px -200px rgba(64, 158, 255, 0.03),
    inset -200px 0 200px -200px rgba(64, 158, 255, 0.03);
}

/* 响应式：小屏幕隐藏装饰 */
@media (max-width: 1200px) {
  .facility-content {
    border-left: none;
    border-right: none;
    box-shadow: none;
  }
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

.facility-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(380px, 1fr));
  gap: 24px;
  margin-bottom: 30px;
  position: relative;
}

.facility-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  overflow: visible;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  position: relative;
  border: 1px solid #ebeef5;
}

.facility-card:hover {
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.12);
  transform: translateY(-2px);
  border-color: #c0c4cc;
}

.facility-card.expanded {
  box-shadow: 0 8px 30px rgba(64, 158, 255, 0.15);
  border-color: #409eff;
  z-index: 100;
  position: relative;
}

.facility-header {
  display: flex;
  align-items: center;
  padding: 24px;
  transition: all 0.3s ease;
}

.facility-card:hover .facility-header {
  background-color: rgba(64, 158, 255, 0.03);
}

.facility-info {
  flex: 1;
}

.facility-info h3 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 20px;
  font-weight: 600;
}

.facility-info p {
  margin: 0;
  color: #606266;
  line-height: 1.6;
  font-size: 14px;
}

.expand-icon {
  color: #909399;
  font-size: 18px;
  transition: all 0.3s ease;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: #f5f7fa;
}

.facility-card:hover .expand-icon {
  background: #e4e7ed;
  color: #409eff;
}

.facility-card.expanded .expand-icon {
  transform: rotate(180deg);
  background: #409eff;
  color: white;
}

.facility-details {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background: white;
  border-radius: 0 0 16px 16px;
  border-top: 2px solid #e4e7ed;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
  z-index: 1000;
  padding: 24px;
  animation: slideDown 0.3s ease-out;
  max-height: 600px;
  overflow-y: auto;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}


.facility-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
  margin-top: 20px;
}

.facility-stats .stat-card {
  background: #fafafa;
  border-radius: 12px;
  padding: 18px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  display: flex;
  align-items: center;
  transition: all 0.3s ease;
  border-left: 4px solid;
}

.facility-stats .stat-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  background: white;
}

.facility-stats .stat-icon {
  font-size: 36px;
  margin-right: 12px;
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  flex-shrink: 0;
}

.facility-stats .stat-info {
  flex: 1;
  min-width: 0;
}

.facility-stats .stat-info h3 {
  margin: 0 0 6px 0;
  font-size: 22px;
  font-weight: 600;
  color: #303133;
}

.facility-stats .stat-info p {
  margin: 0;
  color: #909399;
  font-size: 13px;
}

.facility-icon {
  font-size: 48px;
  margin-right: 18px;
  min-width: 60px;
  text-align: center;
  line-height: 1;
}

.facility-info h3 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 20px;
  font-weight: 600;
}

.facility-info p {
  margin: 0 0 6px 0;
  color: #606266;
  line-height: 1.6;
  font-size: 14px;
}

.facility-info p:last-child {
  margin-bottom: 0;
}

/* 动态组件详情区域 */
.dynamic-detail-section {
  margin-top: 24px;
  padding: 18px 20px;
  background: #f5f7fa;
  border-radius: 12px;
  border-left: 4px solid #409eff;
}

.detail-info {
  color: #606266;
  font-size: 14px;
  line-height: 1.8;
}

.detail-info p {
  margin: 0 0 10px 0;
  display: flex;
  align-items: center;
  padding: 6px 0;
}

.detail-info p:last-child {
  margin-bottom: 0;
}

/* 更多设施区域 */
.more-facilities-section {
  margin-top: 60px;
  margin-bottom: 50px;
}

.section-title {
  color: #303133;
  font-size: 28px;
  font-weight: 600;
  text-align: center;
  margin-bottom: 40px;
  position: relative;
  padding-bottom: 20px;
}

.section-title::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background: linear-gradient(90deg, #409eff, #66b1ff);
  border-radius: 2px;
}

.more-facilities-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
}

.more-facility-item {
  background: white;
  border-radius: 16px;
  padding: 24px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid #ebeef5;
  transition: all 0.3s ease;
}

.more-facility-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.12);
  border-color: #409eff;
}

.more-facility-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.more-facility-item h4 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 18px;
  font-weight: 600;
}

.more-facility-item p {
  margin: 0;
  color: #606266;
  font-size: 14px;
  line-height: 1.6;
}

/* 使用指南区域 */
.usage-guide-section {
  margin-top: 60px;
  margin-bottom: 50px;
}

.guide-content {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(320px, 1fr));
  gap: 24px;
}

.guide-card {
  background: white;
  border-radius: 16px;
  padding: 30px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid #ebeef5;
  transition: all 0.3s ease;
}

.guide-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.12);
  border-color: #409eff;
}

.guide-icon {
  font-size: 40px;
  margin-bottom: 16px;
  text-align: center;
}

.guide-card h3 {
  margin: 0 0 20px 0;
  color: #303133;
  font-size: 20px;
  font-weight: 600;
  text-align: center;
}

.guide-card ul {
  list-style: none;
  padding: 0;
  margin: 0;
}

.guide-card li {
  padding: 10px 0;
  color: #606266;
  font-size: 14px;
  line-height: 1.8;
  border-bottom: 1px solid #f0f0f0;
  position: relative;
  padding-left: 20px;
}

.guide-card li:last-child {
  border-bottom: none;
}

.guide-card li::before {
  content: '✓';
  position: absolute;
  left: 0;
  color: #409eff;
  font-weight: bold;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .more-facilities-grid {
    grid-template-columns: 1fr;
  }
  
  .guide-content {
    grid-template-columns: 1fr;
  }
}
</style>