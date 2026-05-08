<template>
  <div class="admin-dashboard">
    <!-- 欢迎横幅 -->
    <div class="welcome-banner">
      <div class="welcome-content">
        <div class="welcome-text">
          <h1>欢迎，{{ userName }}管理员！</h1>
          <p>{{ currentDate }}</p>
        </div>
        <div class="welcome-icon">
          <i class="el-icon-s-custom"></i>
        </div>
      </div>
    </div>

    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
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
            <div class="stat-icon teacher-icon">
              <i class="el-icon-s-custom"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ totalTeachers }}</div>
              <div class="stat-label">教师总数</div>
            </div>
          </div>
        </el-card>
      </el-col>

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
    </el-row>

    <!-- 详细统计 -->
    <el-row :gutter="20" class="detail-row">
      <el-col :span="12">
        <el-card class="detail-card" shadow="hover">
          <div slot="header" class="card-header">
            <i class="el-icon-pie-chart"></i>
            <span>用户统计</span>
          </div>
          <div class="detail-content">
            <div class="detail-item">
              <div class="detail-label">
                <i class="el-icon-user" style="color: #409EFF"></i>
                <span>学生用户</span>
              </div>
              <div class="detail-value">{{ totalStudents }} 人</div>
            </div>
            <div class="detail-item">
              <div class="detail-label">
                <i class="el-icon-s-custom" style="color: #67C23A"></i>
                <span>教师用户</span>
              </div>
              <div class="detail-value">{{ totalTeachers }} 人</div>
            </div>
            <div class="detail-item">
              <div class="detail-label">
                <i class="el-icon-s-tools" style="color: #E6A23C"></i>
                <span>管理员</span>
              </div>
              <div class="detail-value">{{ totalAdmins }} 人</div>
            </div>
            <div class="detail-item total">
              <div class="detail-label">
                <i class="el-icon-s-data" style="color: #F56C6C"></i>
                <span>用户总数</span>
              </div>
              <div class="detail-value">{{ totalUsers }} 人</div>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card class="detail-card" shadow="hover">
          <div slot="header" class="card-header">
            <i class="el-icon-data-line"></i>
            <span>考试统计</span>
          </div>
          <div class="detail-content">
            <div class="detail-item">
              <div class="detail-label">
                <i class="el-icon-document" style="color: #409EFF"></i>
                <span>考试总数</span>
              </div>
              <div class="detail-value">{{ totalExams }} 场</div>
            </div>
            <div class="detail-item">
              <div class="detail-label">
                <i class="el-icon-edit" style="color: #67C23A"></i>
                <span>题目总数</span>
              </div>
              <div class="detail-value">{{ totalQuestions }} 道</div>
            </div>
            <div class="detail-item">
              <div class="detail-label">
                <i class="el-icon-tickets" style="color: #E6A23C"></i>
                <span>考试记录</span>
              </div>
              <div class="detail-value">{{ totalRecords }} 条</div>
            </div>
            <div class="detail-item total">
              <div class="detail-label">
                <i class="el-icon-collection" style="color: #F56C6C"></i>
                <span>题库题目</span>
              </div>
              <div class="detail-value">{{ bankQuestions }} 道</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 快捷入口 -->
    <div class="quick-actions">
      <h2 class="section-title">
        <i class="el-icon-s-grid"></i>
        管理功能
      </h2>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="action-card" shadow="hover" @click.native="goTo('/Index/Admin')">
            <div class="action-content">
              <div class="action-icon" style="background: linear-gradient(135deg, #FA8BFF 0%, #2BD2FF 90%, #2BFF88 100%)">
                <i class="el-icon-s-tools"></i>
              </div>
              <div class="action-text">
                <h3>管理员管理</h3>
                <p>管理系统管理员</p>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="6">
          <el-card class="action-card" shadow="hover" @click.native="goTo('/Index/User')">
            <div class="action-content">
              <div class="action-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%)">
                <i class="el-icon-user-solid"></i>
              </div>
              <div class="action-text">
                <h3>用户管理</h3>
                <p>管理教师和学生</p>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="6">
          <el-card class="action-card" shadow="hover" @click.native="goTo('/Index/Exam')">
            <div class="action-content">
              <div class="action-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%)">
                <i class="el-icon-document-add"></i>
              </div>
              <div class="action-text">
                <h3>考试管理</h3>
                <p>查看所有考试</p>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :span="6">
          <el-card class="action-card" shadow="hover" @click.native="goTo('/Index/Question')">
            <div class="action-content">
              <div class="action-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)">
                <i class="el-icon-edit-outline"></i>
              </div>
              <div class="action-text">
                <h3>题目管理</h3>
                <p>管理所有题目</p>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 系统信息 -->
    <el-row :gutter="20" class="info-row">
      <el-col :span="24">
        <el-card class="info-card" shadow="hover">
          <div slot="header" class="card-header">
            <i class="el-icon-info"></i>
            <span>系统信息</span>
          </div>
          <div class="system-info">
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
            <div class="info-item">
              <span class="info-label">当前角色：</span>
              <span class="info-value">超级管理员</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
export default {
  name: "AdminHome",
  data() {
    return {
      userName: '',
      currentDate: '',
      loginTime: '',
      totalStudents: 0,
      totalTeachers: 0,
      totalAdmins: 0,
      totalUsers: 0,
      totalExams: 0,
      totalQuestions: 0,
      totalRecords: 0,
      bankQuestions: 0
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
        this.userName = user.name || '管理员'
        this.loginTime = new Date().toLocaleString('zh-CN')
      }
    },
    updateDateTime() {
      const now = new Date()
      const options = { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' }
      this.currentDate = now.toLocaleDateString('zh-CN', options)
    },
    loadStatistics() {
      // 加载用户统计
      this.$axios.post(this.$httpUrl + '/user/listpageC1', {
        pageSize: 10000,
        pageNum: 1,
        param: {}
      })
        .then(res => {
          if (res.data.code === 200) {
            const users = res.data.data
            this.totalUsers = users.length
            this.totalStudents = users.filter(user => user.roleId === 2).length
            this.totalTeachers = users.filter(user => user.roleId === 1).length
            this.totalAdmins = users.filter(user => user.roleId === 0).length
          }
        })
        .catch(error => {
          console.error('加载用户统计失败:', error)
        })
      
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
            const questions = res.data.data
            this.totalQuestions = questions.length
            // 统计题库题目（examId为null的题目）
            this.bankQuestions = questions.filter(q => q.examId === null).length
          }
        })
        .catch(error => {
          console.error('加载题目统计失败:', error)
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
.admin-dashboard {
  padding: 20px;
  background: #f0f2f5;
  min-height: 100vh;
}

/* 欢迎横幅 */
.welcome-banner {
  background: linear-gradient(135deg, #FA8BFF 0%, #2BD2FF 90%, #2BFF88 100%);
  border-radius: 12px;
  padding: 40px;
  margin-bottom: 30px;
  box-shadow: 0 4px 12px rgba(250, 139, 255, 0.3);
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

.student-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.teacher-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.exam-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.question-icon {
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

/* 详细统计 */
.detail-row {
  margin-bottom: 30px;
}

.detail-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #303133;
}

.detail-content {
  padding: 10px 0;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  margin-bottom: 10px;
  background: #f5f7fa;
  border-radius: 8px;
  transition: all 0.3s;
}

.detail-item:hover {
  background: #e8eaf0;
  transform: translateX(5px);
}

.detail-item.total {
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  font-weight: 600;
}

.detail-label {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #606266;
}

.detail-label i {
  font-size: 18px;
}

.detail-value {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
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

.system-info {
  display: flex;
  justify-content: space-around;
  padding: 20px 0;
}

.info-item {
  text-align: center;
}

.info-label {
  display: block;
  color: #909399;
  font-size: 14px;
  margin-bottom: 8px;
}

.info-value {
  display: block;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}
</style>

