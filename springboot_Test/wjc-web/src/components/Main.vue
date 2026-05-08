<template>
  <div class="dashboard-container">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="welcome-content">
        <div class="welcome-text">
          <h1>欢迎回来，{{ userName }}老师！</h1>
          <p>{{ currentDate }} {{ greeting }}</p>
        </div>
        <div class="welcome-icon">
          <i class="el-icon-sunny"></i>
        </div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon exam-icon">
              <i class="el-icon-document"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ totalExams }}</div>
              <div class="stat-label">考试总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon question-icon">
              <i class="el-icon-edit"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ totalQuestions }}</div>
              <div class="stat-label">题目总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon student-icon">
              <i class="el-icon-user"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ totalStudents }}</div>
              <div class="stat-label">学生总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="6">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon record-icon">
              <i class="el-icon-tickets"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ totalRecords }}</div>
              <div class="stat-label">考试记录</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷入口 -->
    <div class="quick-actions">
      <h2 class="section-title">
        <i class="el-icon-s-grid"></i>
        快捷入口
      </h2>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="action-card" shadow="hover" @click.native="goTo('/Index/Exam')">
            <div class="action-content">
              <div class="action-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
                <i class="el-icon-document-add"></i>
              </div>
              <div class="action-text">
                <h3>考试管理</h3>
                <p>创建和管理考试</p>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="6">
          <el-card class="action-card" shadow="hover" @click.native="goTo('/Index/Question')">
            <div class="action-content">
              <div class="action-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
                <i class="el-icon-edit-outline"></i>
              </div>
              <div class="action-text">
                <h3>题目管理</h3>
                <p>添加和编辑题目</p>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="6">
          <el-card class="action-card" shadow="hover" @click.native="goTo('/Index/User')">
            <div class="action-content">
              <div class="action-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
                <i class="el-icon-user-solid"></i>
              </div>
              <div class="action-text">
                <h3>学生管理</h3>
                <p>查看学生信息</p>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="6">
          <el-card class="action-card" shadow="hover" @click.native="goTo('/Index/ExamRecord')">
            <div class="action-content">
              <div class="action-icon" style="background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)">
                <i class="el-icon-data-line"></i>
              </div>
              <div class="action-text">
                <h3>考试记录</h3>
                <p>查看和评分试卷</p>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 系统信息 -->
    <el-row :gutter="20" class="info-row">
      <el-col :span="12">
        <el-card class="info-card" shadow="hover">
          <div slot="header" class="card-header">
            <i class="el-icon-info"></i>
            <span>系统信息</span>
          </div>
          <div class="info-content">
            <div class="info-item">
              <span class="info-label">系统名称：</span>
              <span class="info-value">在线考试系统</span>
            </div>
            <div class="info-item">
              <span class="info-label">当前版本：</span>
              <span class="info-value">v1.0.0</span>
            </div>
            <div class="info-item">
              <span class="info-label">登录时间：</span>
              <span class="info-value">{{ loginTime }}</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card class="info-card" shadow="hover">
          <div slot="header" class="card-header">
            <i class="el-icon-bell"></i>
            <span>使用提示</span>
          </div>
          <div class="tips-content">
            <div class="tip-item">
              <i class="el-icon-success"></i>
              <span>创建考试后记得添加题目</span>
            </div>
            <div class="tip-item">
              <i class="el-icon-success"></i>
              <span>发布考试前请分配给学生</span>
            </div>
            <div class="tip-item">
              <i class="el-icon-success"></i>
              <span>简答题需要手动评分</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
  export default {
    name: "MainPage",
    data() {
      return {
      userName: '',
      currentDate: '',
      greeting: '',
      loginTime: '',
      totalExams: 0,
      totalQuestions: 0,
      totalStudents: 0,
      totalRecords: 0
    }
  },
  mounted() {
    this.loadUserInfo()
    this.updateDateTime()
    this.loadStatistics()
  },
  methods: {
    loadUserInfo() {
      const curUser = sessionStorage.getItem("CurUser")
      if (curUser) {
        const user = JSON.parse(curUser)
        this.userName = user.name || '教师'
        this.loginTime = new Date().toLocaleString('zh-CN')
      }
    },
    updateDateTime() {
      const now = new Date()
      
      // 设置日期
      const options = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }
      this.currentDate = now.toLocaleDateString('zh-CN', options)
    },
    loadStatistics() {
      // 加载考试总数
      this.$axios.get(this.$httpUrl + '/exam/list')
        .then(res => {
          if (res.data.code === 200) {
            this.totalExams = res.data.data.length
          }
        })
        .catch(error => {
          console.error('加载考试统计失败:', error)
        })
      
      // 加载题目总数
      this.$axios.get(this.$httpUrl + '/question/list')
        .then(res => {
          if (res.data.code === 200) {
            this.totalQuestions = res.data.data.length
          }
        })
        .catch(error => {
          console.error('加载题目统计失败:', error)
        })
      
      // 加载学生总数
      this.$axios.post(this.$httpUrl + '/user/listpageC1', {
        pageSize: 1000,
        pageNum: 1,
        param: {}
      })
        .then(res => {
          if (res.data.code === 200) {
            // 过滤出学生（roleId = 2）
            const students = res.data.data.filter(user => user.roleId === 2)
            this.totalStudents = students.length
          }
        })
        .catch(error => {
          console.error('加载学生统计失败:', error)
        })
      
      // 加载考试记录总数
      this.$axios.get(this.$httpUrl + '/examRecord/list')
        .then(res => {
          if (res.data.code === 200) {
            this.totalRecords = res.data.data.length
          }
        })
        .catch(error => {
          console.error('加载考试记录统计失败:', error)
        })
    },
    goTo(path) {
      this.$router.push(path)
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
  background: #f0f2f5;
  min-height: 100vh;
}

/* 欢迎横幅 */
.welcome-banner {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 40px;
  margin-bottom: 30px;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.welcome-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.welcome-text h1 {
  margin: 0 0 10px 0;
  color: white;
  font-size: 32px;
  font-weight: 600;
}

.welcome-text p {
  margin: 0;
  color: rgba(255, 255, 255, 0.9);
  font-size: 16px;
}

.welcome-icon i {
  font-size: 80px;
  color: rgba(255, 255, 255, 0.3);
}

/* 统计卡片 */
.stats-row {
  margin-bottom: 30px;
}

.stat-card {
  border-radius: 12px;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.stat-content {
  display: flex;
  align-items: center;
  padding: 10px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}

.stat-icon i {
  font-size: 28px;
  color: white;
}

.exam-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.question-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.student-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.record-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  line-height: 1;
  margin-bottom: 8px;
}

.stat-label {
  color: #909399;
  font-size: 14px;
}

/* 快捷入口 */
.quick-actions {
  margin-bottom: 30px;
}

.section-title {
  margin: 0 0 20px 0;
  color: #303133;
  font-size: 20px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}

.action-card {
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.action-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
}

.action-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
}

.action-icon {
  width: 80px;
  height: 80px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 20px;
}

.action-icon i {
  font-size: 40px;
  color: white;
}

.action-text {
  text-align: center;
}

.action-text h3 {
  margin: 0 0 8px 0;
  color: #303133;
  font-size: 18px;
  font-weight: 600;
}

.action-text p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

/* 系统信息 */
.info-row {
  margin-bottom: 20px;
}

.info-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #303133;
}

.info-content {
  padding: 10px 0;
}

.info-item {
  display: flex;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.info-item:last-child {
  border-bottom: none;
}

.info-label {
  color: #909399;
  min-width: 100px;
}

.info-value {
  color: #303133;
  font-weight: 500;
}

.tips-content {
  padding: 10px 0;
}

.tip-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 0;
  color: #606266;
}

.tip-item i {
  color: #67C23A;
  font-size: 16px;
}
</style>
