<template>
  <div class="student-main">
    <div class="welcome-section">
      <h1>欢迎使用在线考试系统</h1>
      <p>这里是您的考试中心，请选择左侧菜单开始使用</p>
    </div>

    <div class="stats-section">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon">
              <i class="el-icon-document"></i>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ examCount }}</div>
              <div class="stat-label">我的考试</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon">
              <i class="el-icon-tickets"></i>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ completedExams }}</div>
              <div class="stat-label">已完成</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon">
              <i class="el-icon-star-on"></i>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ averageScore }}</div>
              <div class="stat-label">平均分</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon">
              <i class="el-icon-time"></i>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ pendingExams }}</div>
              <div class="stat-label">待考试</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="recent-exams-section">
      <h2>最近考试</h2>
      <el-table
        :data="recentExams"
        style="width: 100%"
        :show-header="false"
        empty-text="暂无考试记录"
      >
        <el-table-column prop="title" label="考试名称" width="200">
          <template slot-scope="scope">
            <span>{{ scope.row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="startTime" label="开始时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template slot-scope="scope">
            <el-button
              v-if="scope.row.status === 'IN_PROGRESS'"
              type="primary"
              size="mini"
              @click="startExam(scope.row)"
            >
              开始考试
            </el-button>
            <el-button
              v-else-if="scope.row.status === 'SUBMITTED'"
              type="success"
              size="mini"
              @click="viewResult(scope.row)"
            >
              查看成绩
            </el-button>
            <span v-else>等待开始</span>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script>
export default {
  name: 'StudentMain',
  data() {
    return {
      examCount: 0,
      completedExams: 0,
      averageScore: 0,
      pendingExams: 0,
      recentExams: [],
      user: {}
    }
  },
  mounted() {
    this.loadUserData()
    this.loadDashboardData()
  },
  methods: {
    loadUserData() {
      const curUser = sessionStorage.getItem("CurUser")
      if (curUser) {
        this.user = JSON.parse(curUser)
      }
    },
    loadDashboardData() {
      // 检查用户信息
      if (!this.user || !this.user.id) {
        console.warn('用户信息未加载，无法获取考试统计数据')
        return
      }

      // 调用后端API获取学生的考试统计数据
      const params = {
        pageNum: 1,
        pageSize: 100, // 获取所有考试记录用于统计
        userId: this.user.id
      }

      this.$axios.post(this.$httpUrl + '/examRecord/getStudentExamRecords', params)
        .then(res => {
          if (res && res.data && res.data.code === 200) {
            const examRecords = res.data.data || []

            // 计算统计数据
            this.examCount = examRecords.length
            this.completedExams = examRecords.filter(record => record.status === 'SUBMITTED').length
            this.pendingExams = examRecords.filter(record => record.status === 'IN_PROGRESS').length

            // 计算平均分
            const submittedRecords = examRecords.filter(record => record.status === 'SUBMITTED')
            if (submittedRecords.length > 0) {
              const totalScore = submittedRecords.reduce((sum, record) => sum + (parseFloat(record.totalScore) || 0), 0)
              this.averageScore = (totalScore / submittedRecords.length).toFixed(1)
            } else {
              this.averageScore = 0
            }

            // 获取最近的考试记录
            this.recentExams = examRecords.slice(0, 5).map(record => ({
              id: record.id,
              examId: record.examId,
              title: record.examTitle || `考试 ${record.examId}`,
              status: record.status,
              startTime: record.startTime,
              score: record.totalScore
            }))
          } else {
            console.warn('API返回异常:', res?.data?.msg || '未知错误')
            // 使用默认数据
            this.examCount = 0
            this.completedExams = 0
            this.averageScore = 0
            this.pendingExams = 0
            this.recentExams = []
          }
        })
        .catch(error => {
          console.error('加载考试统计失败:', error)
          // 如果API调用失败，使用默认数据
          this.examCount = 0
          this.completedExams = 0
          this.averageScore = 0
          this.pendingExams = 0
          this.recentExams = []
        })
    },
    getStatusType(status) {
      const types = {
        'SUBMITTED': 'success',
        'IN_PROGRESS': 'primary',
        'PENDING': 'warning',
        'TIMEOUT': 'danger'
      }
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = {
        'SUBMITTED': '已完成',
        'IN_PROGRESS': '进行中',
        'PENDING': '待开始',
        'TIMEOUT': '超时'
      }
      return texts[status] || status
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      return new Date(dateStr).toLocaleString('zh-CN')
    },
    startExam(exam) {
      // 跳转到考试页面
      this.$router.push({
        name: 'studentExams',
        params: { examId: exam.examId }
      })
    },
    viewResult(exam) {
      // 查看成绩
      this.$router.push({
        name: 'studentScores',
        params: { examId: exam.examId }
      })
    }
  }
}
</script>

<style scoped>
.student-main {
  padding: 20px;
}

.welcome-section {
  text-align: center;
  margin-bottom: 40px;
}

.welcome-section h1 {
  color: #409EFF;
  margin-bottom: 10px;
}

.welcome-section p {
  color: #666;
  font-size: 16px;
}

.stats-section {
  margin-bottom: 40px;
}

.stat-card {
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: #409EFF;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}

.stat-icon i {
  font-size: 24px;
  color: white;
}

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
  line-height: 1;
}

.stat-label {
  color: #666;
  margin-top: 5px;
}

.recent-exams-section h2 {
  color: #303133;
  margin-bottom: 20px;
  border-bottom: 2px solid #409EFF;
  padding-bottom: 10px;
}
</style>


