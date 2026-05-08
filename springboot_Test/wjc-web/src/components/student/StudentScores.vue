<template>
  <div class="student-scores">
    <div class="scores-header">
      <h1>我的成绩</h1>
      <p>查看您的考试成绩和详细分析</p>
    </div>

    <!-- 成绩统计卡片 -->
    <div class="stats-cards">
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon">
              <i class="el-icon-document"></i>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ totalExams }}</div>
              <div class="stat-label">总考试数</div>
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
              <i class="el-icon-circle-check"></i>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ passedExams }}</div>
              <div class="stat-label">及格考试</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card">
            <div class="stat-icon">
              <i class="el-icon-trophy"></i>
            </div>
            <div class="stat-content">
              <div class="stat-number">{{ highestScore }}</div>
              <div class="stat-label">最高分</div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 成绩列表 -->
    <el-card class="scores-list">
      <div slot="header" class="clearfix">
        <span>成绩详情</span>
      </div>

      <el-table
        :data="scores"
        style="width: 100%"
        v-loading="loading"
        element-loading-text="加载中..."
      >
        <el-table-column prop="examTitle" label="考试名称" min-width="200">
          <template slot-scope="scope">
            <div class="exam-info">
              <strong>{{ scope.row.examTitle }}</strong>
              <p class="exam-time">{{ formatDate(scope.row.startTime) }}</p>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="totalScore" label="得分" width="100">
          <template slot-scope="scope">
            <span :class="getScoreClass(scope.row.totalScore, scope.row.passScore)">
              {{ scope.row.totalScore }}
            </span>
          </template>
        </el-table-column>

        <el-table-column prop="passScore" label="及格分" width="100">
          <template slot-scope="scope">
            {{ scope.row.passScore }}
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getPassStatus(scope.row.totalScore, scope.row.passScore)">
              {{ getPassText(scope.row.totalScore, scope.row.passScore) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="startTime" label="考试时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.startTime) }}
          </template>
        </el-table-column>

        <el-table-column prop="endTime" label="提交时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.endTime) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="120" fixed="right">
          <template slot-scope="scope">
            <el-button
              type="primary"
              size="mini"
              @click="viewDetail(scope.row)"
            >
              查看详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination" v-if="total > 0">
        <el-pagination
          @current-change="handlePageChange"
          :current-page="currentPage"
          :page-size="pageSize"
          layout="prev, pager, next, jumper"
          :total="total"
        >
        </el-pagination>
      </div>
    </el-card>

    <!-- 成绩详情对话框 -->
    <el-dialog :title="'成绩详情 - ' + currentScore.examTitle" :visible.sync="detailDialogVisible" width="80%">
      <div v-if="currentScore">
        <div class="score-summary">
          <el-row :gutter="20">
            <el-col :span="8">
              <div class="summary-item">
                <div class="summary-label">总分</div>
                <div class="summary-value">{{ currentScore.totalScore }}</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="summary-item">
                <div class="summary-label">及格分</div>
                <div class="summary-value">{{ currentScore.passScore }}</div>
              </div>
            </el-col>
            <el-col :span="8">
              <div class="summary-item">
                <div class="summary-label">状态</div>
                <div class="summary-value" :class="getPassStatus(currentScore.totalScore, currentScore.passScore)">
                  {{ getPassText(currentScore.totalScore, currentScore.passScore) }}
                </div>
              </div>
            </el-col>
          </el-row>
        </div>

        <div class="question-details">
          <h3>题目详情</h3>
          <el-table :data="currentScore.questions" style="width: 100%">
            <el-table-column prop="orderNum" label="题号" width="80"></el-table-column>
            <el-table-column prop="content" label="题目内容" min-width="300">
              <template slot-scope="scope">
                <div class="question-content">
                  {{ scope.row.content }}
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="score" label="分值" width="80"></el-table-column>
            <el-table-column label="学生答案" min-width="150">
              <template slot-scope="scope">
                <div class="answer-content">
                  {{ scope.row.userAnswer || '未作答' }}
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="questionScore" label="得分" width="80">
              <template slot-scope="scope">
                <span :class="scope.row.questionScore === scope.row.score ? 'correct' : 'incorrect'">
                  {{ scope.row.questionScore }}
                </span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'StudentScores',
  data() {
    return {
      loading: false,
      scores: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      totalExams: 0,
      averageScore: 0,
      passedExams: 0,
      highestScore: 0,
      detailDialogVisible: false,
      currentScore: {},
      user: {}
    }
  },
  mounted() {
    this.loadUser()
    this.loadScores()
  },
  methods: {
    loadUser() {
      const curUser = sessionStorage.getItem("CurUser")
      if (curUser) {
        this.user = JSON.parse(curUser)
      }
    },
    loadScores() {
      this.loading = true

      const params = {
        pageNum: this.currentPage,
        pageSize: this.pageSize,
        userId: this.user.id
      }

      // 调用API获取学生的成绩列表
      this.$axios.post(this.$httpUrl + '/examRecord/getStudentExamRecords', params)
        .then(res => {
          if (res.data.code === 200) {
            this.scores = (res.data.data || []).filter(item => item.status === 'SUBMITTED')
            this.total = this.scores.length
            // 加载完成绩后再计算统计数据
            this.loadStatistics()
          } else {
            this.$message.error(res.data.msg || '加载成绩失败')
          }
        })
        .catch(error => {
          this.$message.error('网络错误，请稍后重试')
          console.error(error)
        })
        .finally(() => {
          this.loading = false
        })
    },
    loadStatistics() {
      // 加载成绩统计数据
      const submittedScores = this.scores.filter(item => item.status === 'SUBMITTED')

      this.totalExams = submittedScores.length
      this.averageScore = submittedScores.length > 0
        ? (submittedScores.reduce((sum, item) => sum + item.totalScore, 0) / submittedScores.length).toFixed(1)
        : 0

      this.passedExams = submittedScores.filter(item => item.totalScore >= item.passScore).length
      this.highestScore = submittedScores.length > 0
        ? Math.max(...submittedScores.map(item => item.totalScore))
        : 0
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadScores()
    },
    getScoreClass(score, passScore) {
      return score >= passScore ? 'pass-score' : 'fail-score'
    },
    getPassStatus(score, passScore) {
      return score >= passScore ? 'success' : 'danger'
    },
    getPassText(score, passScore) {
      return score >= passScore ? '及格' : '不及格'
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      return new Date(dateStr).toLocaleString('zh-CN')
    },
    viewDetail(score) {
      this.currentScore = score

      // 调用API获取考试记录详情
      this.$axios.get(this.$httpUrl + `/examRecord/detail?recordId=${score.id}`)
        .then(res => {
          if (res.data.code === 200) {
            const detailData = res.data.data
            const answers = detailData.answers || []

            // 转换答题详情为前端需要的格式
            this.currentScore.questions = answers.map(answer => ({
              orderNum: answer.orderNum || answer.id,
              content: answer.questionContent || '题目内容加载失败',
              score: answer.questionScore || 0,
              userAnswer: answer.userAnswer || '未作答',
              questionScore: answer.score || 0,
              correctAnswer: answer.correctAnswer,
              questionType: answer.questionType
            }))

            this.detailDialogVisible = true
          } else {
            this.$message.error(res.data.msg || '获取详情失败')
          }
        })
        .catch(error => {
          this.$message.error('网络错误，请稍后重试')
          console.error(error)
        })
    },

  }
}
</script>

<style scoped>
.student-scores {
  padding: 20px;
}

.scores-header {
  text-align: center;
  margin-bottom: 30px;
}

.scores-header h1 {
  color: #409EFF;
  margin-bottom: 10px;
}

.scores-header p {
  color: #666;
}

.stats-cards {
  margin-bottom: 30px;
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
  background: #67C23A;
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
  color: #67C23A;
  line-height: 1;
}

.stat-label {
  color: #666;
  margin-top: 5px;
}

.scores-list {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.exam-info strong {
  display: block;
  font-size: 16px;
  color: #303133;
}

.exam-time {
  margin: 5px 0 0 0;
  color: #909399;
  font-size: 12px;
}

.pass-score {
  color: #67C23A;
  font-weight: bold;
}

.fail-score {
  color: #F56C6C;
  font-weight: bold;
}

.pagination {
  text-align: center;
  margin-top: 20px;
}

.score-summary {
  margin-bottom: 30px;
}

.summary-item {
  text-align: center;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.summary-label {
  color: #666;
  margin-bottom: 10px;
}

.summary-value {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
}

.question-details h3 {
  margin-bottom: 15px;
  color: #303133;
}

.correct {
  color: #67C23A;
  font-weight: bold;
}

.incorrect {
  color: #F56C6C;
  font-weight: bold;
}

.question-content, .answer-content {
  max-width: 300px;
  word-break: break-word;
}
</style>


