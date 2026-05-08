<template>
  <div class="student-exams">
    <div class="exams-header">
      <h1>我的考试</h1>
      <p>查看和参加您的考试</p>
    </div>

    <el-card class="exams-filter">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-input
            v-model="filter.title"
            placeholder="搜索考试名称"
            clearable
          ></el-input>
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="loadExams">搜索</el-button>
          <el-button icon="el-icon-refresh" @click="refreshData">刷新</el-button>
        </el-col>
      </el-row>
    </el-card>

    <el-card class="exams-list">
      <div slot="header" class="clearfix">
        <span>考试列表</span>
      </div>

      <el-table
        :data="exams"
        style="width: 100%"
        v-loading="loading"
        element-loading-text="加载中..."
      >
        <el-table-column prop="title" label="考试名称" min-width="200">
          <template slot-scope="scope">
            <div class="exam-title">
              <strong>{{ scope.row.title }}</strong>
              <p class="exam-desc">{{ scope.row.description }}</p>
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="startTime" label="开始时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.startTime) }}
          </template>
        </el-table-column>

        <el-table-column prop="endTime" label="结束时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.endTime) }}
          </template>
        </el-table-column>

        <el-table-column prop="timeLimit" label="考试时长" width="100">
          <template slot-scope="scope">
            {{ scope.row.timeLimit }}分钟
          </template>
        </el-table-column>

        <el-table-column prop="totalScore" label="总分" width="80">
          <template slot-scope="scope">
            {{ scope.row.totalScore }}
          </template>
        </el-table-column>

        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusText(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="参加状态" width="120">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.hasSubmitted" type="success">
              已参加
            </el-tag>
            <el-tag v-else type="info">
              未参加
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="得分" width="100">
          <template slot-scope="scope">
            <span v-if="scope.row.hasSubmitted" style="font-weight: bold; color: #67C23A">
              {{ scope.row.examScore }}
            </span>
            <span v-else style="color: #909399">-</span>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="150" fixed="right">
          <template slot-scope="scope">
            <el-button
              v-if="!scope.row.hasSubmitted"
              type="primary"
              size="mini"
              @click="startExam(scope.row)"
            >
              开始考试
            </el-button>
            <el-button
              v-else
              type="info"
              size="mini"
              disabled
            >
              已完成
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

    <!-- 考试详情对话框 -->
    <el-dialog :title="currentExam ? currentExam.title : '考试详情'" :visible.sync="examDialogVisible" width="60%">
      <div v-if="currentExam">
        <div class="exam-info">
          <p><strong>考试描述：</strong>{{ currentExam.description || '无' }}</p>
          <p><strong>开始时间：</strong>{{ formatDate(currentExam.startTime) || '无限制' }}</p>
          <p><strong>结束时间：</strong>{{ formatDate(currentExam.endTime) || '无限制' }}</p>
          <p><strong>考试时长：</strong>{{ currentExam.timeLimit }}分钟</p>
          <p><strong>总分：</strong>{{ currentExam.totalScore }}分</p>
          <p><strong>及格分：</strong>{{ currentExam.passScore }}分</p>
        </div>

        <div class="exam-actions">
          <el-button
            type="primary"
            @click="confirmStartExam"
          >
            确认开始考试
          </el-button>
          <el-button @click="examDialogVisible = false">关闭</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'StudentExams',
  data() {
    return {
      loading: false,
      exams: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      filter: {
        title: ''
      },
      examDialogVisible: false,
      currentExam: null,
      user: {}
    }
  },
  mounted() {
    console.log('StudentExams组件mounted')
    this.loadUser()
    // 延迟加载，确保用户信息已加载
    this.$nextTick(() => {
      this.loadExams()
    })
  },
  methods: {
    loadUser() {
      const curUser = sessionStorage.getItem("CurUser")
      if (curUser) {
        this.user = JSON.parse(curUser)
      } else {
        console.error('用户信息未找到')
        this.$message.error('请先登录')
        this.$router.push('/')
      }
    },
    loadExams() {
      // 检查用户信息
      if (!this.user || !this.user.id) {
        console.error('用户ID不存在，无法加载考试列表')
        this.loading = false
        return
      }

      this.loading = true

      const params = {
        pageNum: this.currentPage,
        pageSize: this.pageSize,
        studentId: this.user.id
      }

      if (this.filter.title) {
        params.title = this.filter.title
      }

      // 调用API获取学生可参加的考试列表
      this.$axios.post(this.$httpUrl + '/exam/getStudentAvailableExams', params)
        .then(res => {
          console.log('API响应:', res.data)
          if (res && res.data && res.data.code === 200) {
            this.exams = res.data.data || []
            this.total = res.data.total || 0
            console.log('考试列表数据:', this.exams, '总数:', this.total)
            
            // 检查每个考试是否已经参加过（等待完成后再关闭loading）
            return this.checkExamStatus()
          } else {
            const errorMsg = res?.data?.msg || '加载考试列表失败'
            console.error('API返回错误:', errorMsg)
            this.$message.error(errorMsg)
            this.exams = []
            this.total = 0
          }
        })
        .then(() => {
          if (this.exams.length === 0) {
            this.$message.info('暂无分配的考试')
          }
        })
        .catch(error => {
          console.error('请求失败:', error)
          console.error('错误详情:', error.response)
          this.$message.error('网络错误，请稍后重试')
          this.exams = []
          this.total = 0
        })
        .finally(() => {
          this.loading = false
        })
    },
    checkExamStatus() {
      // 获取学生的所有考试记录
      return this.$axios.get(this.$httpUrl + `/examRecord/listByUserId?userId=${this.user.id}`)
        .then(res => {
          console.log('考试记录响应:', res.data)
          if (res.data.code === 200) {
            const records = res.data.data || []
            console.log('学生的考试记录:', records)
            
            // 为每个考试添加参加状态 - 使用 $set 确保响应式更新
            this.exams.forEach((exam, index) => {
              const record = records.find(r => r.examId === exam.id && r.status === 'SUBMITTED')
              
              // 使用 $set 确保 Vue 能检测到属性变化
              this.$set(this.exams[index], 'hasSubmitted', !!record)
              
              if (record) {
                this.$set(this.exams[index], 'examScore', record.totalScore)
                console.log(`考试 ${exam.id} 已参加，得分: ${record.totalScore}`)
              } else {
                this.$set(this.exams[index], 'examScore', null)
                console.log(`考试 ${exam.id} 未参加`)
              }
            })
            
            console.log('更新后的考试列表:', this.exams)
          }
        })
        .catch(error => {
          console.error('获取考试记录失败:', error)
        })
    },
    handlePageChange(page) {
      this.currentPage = page
      this.loadExams()
    },
    refreshData() {
      console.log('手动刷新数据')
      console.log('当前考试列表:', JSON.parse(JSON.stringify(this.exams)))
      this.$message.info('正在刷新数据...')
      this.loadUser()
      this.loadExams()
    },
    debugExamStatus() {
      // 调试方法：打印每个考试的状态
      console.log('=== 调试考试状态 ===')
      this.exams.forEach(exam => {
        console.log(`考试ID: ${exam.id}, 标题: ${exam.title}, hasSubmitted: ${exam.hasSubmitted}, 得分: ${exam.examScore}`)
      })
      console.log('===================')
    },
    getStatusType(status) {
      const types = {
        'DRAFT': 'warning',
        'PUBLISHED': 'success',
        'ENDED': 'info'
      }
      return types[status] || 'info'
    },
    getStatusText(status) {
      const texts = {
        'DRAFT': '草稿',
        'PUBLISHED': '已发布',
        'ENDED': '已结束'
      }
      return texts[status] || status
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      return new Date(dateStr).toLocaleString('zh-CN')
    },
    startExam(exam) {
      this.currentExam = exam
      this.examDialogVisible = true
    },
    confirmStartExam() {
      // 检查是否已经参加过
      if (this.currentExam.hasSubmitted) {
        this.$message.warning('您已经参加过该考试，不能重复参加')
        this.examDialogVisible = false
        return
      }

      // 开始考试逻辑
      const startData = {
        userId: this.user.id,
        examId: this.currentExam.id
      }

      console.log('开始考试，参数:', startData)

      this.$axios.post(this.$httpUrl + '/examRecord/start', startData)
        .then(res => {
          console.log('开始考试响应:', res.data)
          if (res.data.code === 200) {
            this.$message.success('考试开始成功')
            this.examDialogVisible = false
            // 跳转到考试答题页面
            this.$router.push({
              path: '/exam-taking',
              query: {
                examId: this.currentExam.id,
                recordId: res.data.data.id
              }
            })
          } else if (res.data.code === 400) {
            // 已经参加过考试
            this.$message.warning(res.data.msg || '您已经参加过该考试')
            this.examDialogVisible = false
            this.loadExams() // 刷新列表
          } else {
            this.$message.error(res.data.msg || '开始考试失败')
          }
        })
        .catch(error => {
          this.$message.error('网络错误，请稍后重试')
          console.error(error)
      })
    }
  }
}
</script>

<style scoped>
.student-exams {
  padding: 20px;
}

.exams-header {
  text-align: center;
  margin-bottom: 30px;
}

.exams-header h1 {
  color: #409EFF;
  margin-bottom: 10px;
}

.exams-header p {
  color: #666;
}

.exams-filter, .exams-list {
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.exam-title strong {
  display: block;
  font-size: 16px;
  color: #303133;
}

.exam-desc {
  margin: 5px 0 0 0;
  color: #909399;
  font-size: 12px;
}

.pagination {
  text-align: center;
  margin-top: 20px;
}

.exam-info p {
  margin: 10px 0;
  line-height: 1.6;
}

.exam-actions {
  text-align: center;
  margin-top: 20px;
}
</style>


