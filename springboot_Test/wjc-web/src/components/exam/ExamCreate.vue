<script>
export default {
  name: "ExamCreatePage",
  data() {
    return {
      activeStep: 1, // 当前步骤：1-基本信息，2-选择题目
      examForm: {
        title: '',
        description: '',
        creatorId: '',
        totalScore: 0, // 将根据题目自动计算
        passScore: 60,
        timeLimit: 120,
        startTime: '',
        endTime: '',
        status: 'DRAFT'
      },
      examRules: {
        title: [
          {required: true, message: '请输入考试标题', trigger: 'blur'},
          {min: 2, max: 200, message: '长度在2到200个字符', trigger: 'blur'}
        ],
        passScore: [
          {type: 'number', min: 0, message: '及格分不能小于0', trigger: 'blur'}
        ],
        timeLimit: [
          {required: true, message: '请输入考试时长', trigger: 'blur'},
          {type: 'number', min: 1, message: '考试时长必须大于0', trigger: 'blur'}
        ]
      },
      // 题库题目
      questionBank: [],
      selectedQuestions: [], // 已选择的题目
      questionBankDialog: false,
      questionBankFilter: {
        type: '',
        content: ''
      },
      questionBankLoading: false,
      questionBankPage: {
        current: 1,
        size: 10,
        total: 0
      },
      // 现有考试题目
      existingQuestions: [],
      existingQuestionsDialog: false,
      existingQuestionsFilter: {
        examId: '',
        type: '',
        content: ''
      },
      existingQuestionsLoading: false,
      existingQuestionsPage: {
        current: 1,
        size: 10,
        total: 0
      },
      examList: [],
      // 手动添加题目
      questionForm: {
        type: 'SINGLE_CHOICE',
        content: '',
        options: '',
        answer: '',
        score: 5
      },
      questionRules: {
        type: [
          { required: true, message: '请选择题目类型', trigger: 'change' }
        ],
        content: [
          { required: true, message: '请输入题目内容', trigger: 'blur' }
        ],
        answer: [
          { required: true, message: '请输入参考答案', trigger: 'blur' }
        ],
        score: [
          { required: true, message: '请输入分值', trigger: 'change' }
        ]
      },
      questionDialog: false,
      addToBank: false, // 是否同时添加到题库
      passScoreManuallySet: false,
      questionOptions: [
        { key: 'A', value: '' },
        { key: 'B', value: '' },
        { key: 'C', value: '' },
        { key: 'D', value: '' }
      ]
    }
  },
  mounted() {
    this.resetForm()
  },
  computed: {
    isChoiceQuestion() {
      return ['SINGLE_CHOICE', 'MULTIPLE_CHOICE'].includes(this.questionForm.type)
    },
    totalScore() {
      return this.selectedQuestions.reduce((sum, q) => sum + (Number(q.score) || 0), 0)
    }
  },
  methods: {
    resetForm() {
      const curUser = JSON.parse(sessionStorage.getItem("CurUser"))
      this.examForm = {
        title: '',
        description: '',
        creatorId: curUser.id,
        totalScore: 0,
        passScore: 60,
        timeLimit: 120,
        startTime: '',
        endTime: '',
        status: 'DRAFT'
      }
      this.passScoreManuallySet = false
      this.selectedQuestions = []
      this.activeStep = 1
    },

    // 步骤导航
    nextStep() {
      if (this.activeStep === 1) {
        this.$refs.examForm.validate((valid) => {
          if (valid) {
            this.updateTotalScore()
            this.activeStep = 2
          }
        })
      }
    },
    prevStep() {
      if (this.activeStep === 2) {
        this.activeStep = 1
      }
    },

    // 题库相关方法
    openQuestionBank() {
      this.questionBankDialog = true
      this.loadQuestionBank()
    },
    loadQuestionBank() {
      this.questionBankLoading = true
      const params = {
        pageNum: this.questionBankPage.current,
        pageSize: this.questionBankPage.size,
        param: this.questionBankFilter
      }

      this.$axios.post(this.$httpUrl + '/question/listQuestionBank', params)
        .then(res => {
          if (res.data.code === 200) {
            this.questionBank = res.data.data || []
            this.questionBankPage.total = res.data.total || 0
          } else {
            this.$message.error(res.data.msg || '加载题库失败')
          }
        })
        .finally(() => {
          this.questionBankLoading = false
        })
    },
    selectQuestion(question) {
      if (this.selectedQuestions.find(q => q.id === question.id)) {
        this.$message.warning('该题目已选择')
        return
      }
      this.selectedQuestions.push({ ...question })
      this.updateTotalScore()
    },
    removeQuestion(index) {
      this.selectedQuestions.splice(index, 1)
      this.updateTotalScore()
    },
    updateTotalScore() {
      this.examForm.totalScore = this.totalScore

      if (!this.passScoreManuallySet) {
        this.examForm.passScore = this.examForm.totalScore > 0
          ? Math.floor(this.examForm.totalScore * 0.6)
          : 60
        return
      }

      if (this.examForm.passScore > this.examForm.totalScore) {
        this.examForm.passScore = Math.floor(this.examForm.totalScore * 0.6)
      }
    },
    handlePassScoreChange() {
      this.passScoreManuallySet = true
    },

    // 现有题目相关方法
    openExistingQuestions() {
      this.existingQuestionsDialog = true
      this.loadExistingQuestions()
      this.loadExamList()
    },
    loadExistingQuestions() {
      this.existingQuestionsLoading = true
      const params = {
        pageNum: this.existingQuestionsPage.current,
        pageSize: this.existingQuestionsPage.size,
        param: this.existingQuestionsFilter
      }

      this.$axios.post(this.$httpUrl + '/question/listpageC1', params)
        .then(res => {
          if (res.data.code === 200) {
            this.existingQuestions = res.data.data || []
            this.existingQuestionsPage.total = res.data.total || 0
          } else {
            this.$message.error(res.data.msg || '加载题目失败')
          }
        })
        .catch(error => {
          this.$message.error('加载题目时发生错误')
          console.error(error)
        })
        .finally(() => {
          this.existingQuestionsLoading = false
        })
    },
    handleExistingPageChange(page) {
      this.existingQuestionsPage.current = page
      this.loadExistingQuestions()
    },
    addExistingQuestion(question) {
      // 检查是否已选择（通过内容检查，避免重复添加相同内容）
      const exists = this.selectedQuestions.find(q => q.content === question.content)
      if (exists) {
        this.$message.warning('该题目内容已被选择')
        return
      }

      // 复制题目内容，去掉id和examId，当作新题目处理
      const questionCopy = {
        type: question.type,
        content: question.content,
        options: question.options,
        answer: question.answer,
        score: question.score
        // 不包含id和examId，当作手动添加的题目处理
      }
      this.selectedQuestions.push(questionCopy)
      this.updateTotalScore()
      this.$message.success('添加题目成功')
    },

    // 将考试题目添加到题库
    addToQuestionBank(question) {
      this.$confirm(`确定要将题目"${question.content.substring(0, 20)}..."添加到题库吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'info'
      }).then(() => {
        // 复制题目数据，设置exam_id为null（题库题目）
        const bankData = {
          type: question.type,
          content: question.content,
          options: question.options,
          answer: question.answer,
          score: question.score,
          examId: -1 // 题库题目标识
        }

        this.$axios.post(this.$httpUrl + '/question/saveToBank', bankData)
          .then(res => {
            if (res.data.code === 200) {
              this.$message.success('题目已添加到题库')
            } else {
              this.$message.error('添加到题库失败: ' + (res.data.msg || '未知错误'))
            }
          })
          .catch(error => {
            console.error('添加到题库失败:', error)
            this.$message.error('添加到题库失败，请稍后重试')
          })
      }).catch(() => {
        // 用户取消操作
      })
    },
    loadExamList() {
      this.$axios.get(this.$httpUrl + '/exam/list')
        .then(res => {
          if (res.data.code === 200) {
            this.examList = res.data.data || []
          }
        })
        .catch(error => {
          console.error('加载考试列表失败:', error)
        })
    },

    // 手动添加题目
    openAddQuestion() {
      this.resetQuestionForm()
      this.questionDialog = true
    },
    resetQuestionForm() {
      this.questionForm = {
        type: 'SINGLE_CHOICE',
        content: '',
        options: '',
        answer: '',
        score: 5
      }
      this.questionOptions = [
        { key: 'A', value: '' },
        { key: 'B', value: '' },
        { key: 'C', value: '' },
        { key: 'D', value: '' }
      ]
    },
    handleTypeChange() {
      this.questionOptions = [
        { key: 'A', value: '' },
        { key: 'B', value: '' },
        { key: 'C', value: '' },
        { key: 'D', value: '' }
      ]
      this.questionForm.answer = ''
    },
    addOption() {
      const nextKey = String.fromCharCode(65 + this.questionOptions.length)
      this.questionOptions.push({ key: nextKey, value: '' })
    },
    removeOption(index) {
      this.questionOptions.splice(index, 1)
      // 重新编号
      this.questionOptions.forEach((option, i) => {
        option.key = String.fromCharCode(65 + i)
      })
    },
    submitQuestion() {
      this.$refs.questionForm.validate((valid) => {
        if (valid) {
          // 处理选项
          if (this.isChoiceQuestion) {
            // 验证选择题选项不为空
            const validOptions = this.questionOptions.filter(option => option.value && option.value.trim())
            if (validOptions.length < 2) {
              this.$message.error('选择题至少需要2个有效选项')
              return
            }
            this.questionForm.options = JSON.stringify(this.questionOptions)
          }

          // 处理多选题答案（数组转字符串）
          if (this.questionForm.type === 'MULTIPLE_CHOICE' && Array.isArray(this.questionForm.answer)) {
            this.questionForm.answer = this.questionForm.answer.join(',')
          }

          // 如果选择同时添加到题库，先保存到题库
          if (this.addToBank) {
            const bankData = { ...this.questionForm }
            // 题库题目exam_id为null
            bankData.examId = -1

            this.$axios.post(this.$httpUrl + '/question/saveToBank', bankData)
              .then(res => {
                if (res.data.code === 200) {
                  console.log('题目已添加到题库')
                } else {
                  console.warn('添加到题库失败:', res.data.msg)
                  // 不影响考试创建，继续执行
                }
              })
              .catch(error => {
                console.error('添加到题库网络错误:', error)
                // 不影响考试创建，继续执行
              })
          }

          // 添加到已选题目列表
          this.selectedQuestions.push({ ...this.questionForm })
          this.updateTotalScore()
          this.questionDialog = false

          const successMsg = this.addToBank ? '题目添加成功（已同步到题库）' : '题目添加成功'
          this.$message.success(successMsg)

          // 重置表单
          this.resetQuestionForm()
          this.addToBank = false // 重置选项
        }
      })
    },

    // 创建考试
    createExam() {
      if (this.selectedQuestions.length === 0) {
        this.$message.error('请至少选择一个题目')
        return
      }

      // 验证选择的题目是否有效
      const invalidQuestions = this.selectedQuestions.filter(q => !q.id && !q.content)
      if (invalidQuestions.length > 0) {
        this.$message.error('选择的题目中包含无效题目，请重新选择')
        return
      }

      console.log('创建考试，选择的题目数量:', this.selectedQuestions.length)
      console.log('创建考试，选择的题目:', this.selectedQuestions)

      // 执行考试创建逻辑（不再重复验证第一步的表单）
      this.performExamCreation()
    },

    // 执行考试创建的实际逻辑
    performExamCreation() {
      // 更新总分
      this.updateTotalScore()

      // 验证总分和及格分
      if (this.examForm.totalScore <= 0) {
        this.$message.error('考试总分必须大于0，请添加题目')
        return
      }
      if (this.examForm.passScore >= this.examForm.totalScore) {
        this.$message.error('及格分数不能大于等于总分')
        return
      }

      console.log('考试表单数据:', this.examForm)

      // 准备发送到后端的数据，处理日期字段
      const submitData = { ...this.examForm }
      // 如果日期字段为空，设置为null
      if (!submitData.startTime || submitData.startTime === '') {
        submitData.startTime = null
      }
      if (!submitData.endTime || submitData.endTime === '') {
        submitData.endTime = null
      }

      console.log('发送考试数据到后端:', submitData)

      // 先创建考试
      this.$axios.post(this.$httpUrl + "/exam/save", submitData)
        .then(res => {
          console.log('考试创建响应:', res)
          return res.data
        })
        .then(res => {
          if (res.code === 200) {
            const examId = res.data.id
            console.log('考试创建成功，ID:', examId)
            // 添加题目到考试
            this.addQuestionsToExam(examId)
          } else {
            console.error('考试创建失败:', res)
            this.$message.error('创建考试失败: ' + (res.msg || '未知错误'))
          }
        })
        .catch(error => {
          this.$message.error('网络错误，请稍后重试')
          console.error(error)
        })
    },
    addQuestionsToExam(examId) {
      console.log('开始添加题目到考试，考试ID:', examId)
      const promises = this.selectedQuestions.map((question, index) => {
        console.log(`处理第${index + 1}个题目:`, question)

        // 如果是题库题目（examId为null），使用addToExam接口
        if (question.id && !question.examId) {
          console.log('使用addToExam接口处理题库题目')
          const questionData = {
            questionId: question.id,
            examId: examId,
            orderNum: index + 1
          }
          console.log('题库题目数据:', questionData)
          return this.$axios.post(this.$httpUrl + '/question/addToExam', questionData)
        }
        // 如果是手动添加的题目或现有考试题目，直接保存
        else {
          console.log('使用save接口处理新题目')
          const examQuestion = {
            examId: examId,
            type: question.type,
            content: question.content,
            options: question.options,
            answer: question.answer,
            score: question.score,
            orderNum: index + 1
            // 移除createTime，让后端自动设置
          }
          console.log('新题目数据:', examQuestion)
          console.log('发送到/question/save的数据类型检查:')
          console.log('examId类型:', typeof examQuestion.examId, '值:', examQuestion.examId)
          console.log('type类型:', typeof examQuestion.type, '值:', examQuestion.type)
          console.log('content类型:', typeof examQuestion.content, '值:', examQuestion.content)
          console.log('options类型:', typeof examQuestion.options, '值:', examQuestion.options)
          console.log('answer类型:', typeof examQuestion.answer, '值:', examQuestion.answer)
          console.log('score类型:', typeof examQuestion.score, '值:', examQuestion.score)

          // 确保数据类型正确
          if (examQuestion.score && typeof examQuestion.score === 'number') {
            // 转换为字符串格式，后端可以处理
            examQuestion.score = examQuestion.score.toString()
          }

          return this.$axios.post(this.$httpUrl + '/question/save', examQuestion)
        }
      })

      Promise.all(promises)
        .then(results => {
          const successCount = results.filter(res => res.data.code === 200).length
          if (successCount === this.selectedQuestions.length) {
            this.$message.success('考试创建成功！')
            this.resetForm()
            this.passScoreManuallySet = false
            console.log('准备跳转到考试记录页面')
            // 跳转到考试记录页面查看新创建的考试
            this.$router.push('/Index/Exam')
          } else {
            // 显示详细错误信息
            const failedResults = results.filter(res => res.data.code !== 200)
            const errorMessages = failedResults.map(res => res.data.msg).join('; ')
            this.$message.error(`添加题目失败: ${errorMessages}`)
            console.error('添加题目失败详情:', failedResults)

            // 显示成功和失败的统计
            const successCount = results.filter(res => res.data.code === 200).length
            const failCount = results.length - successCount
            console.log(`题目添加结果: 成功${successCount}个，失败${failCount}个`)
          }
        })
        .catch(error => {
          this.$message.error('添加题目时发生网络错误')
          console.error('添加题目网络错误:', error)
        })
    },

    // 工具方法
    getTypeText(type) {
      const texts = {
        'SINGLE_CHOICE': '单选题',
        'MULTIPLE_CHOICE': '多选题',
        'TRUE_FALSE': '判断题',
        'FILL_BLANK': '填空题',
        'SHORT_ANSWER': '简答题'
      }
      return texts[type] || type
    },
    getTypeColor(type) {
      const colors = {
        'SINGLE_CHOICE': 'primary',
        'MULTIPLE_CHOICE': 'success',
        'TRUE_FALSE': 'warning',
        'FILL_BLANK': 'info',
        'SHORT_ANSWER': 'danger'
      }
      return colors[type] || 'info'
    },
    handleBankPageChange(page) {
      this.questionBankPage.current = page
      this.loadQuestionBank()
    }
  }
}
</script>
<template>
  <div class="exam-create">
    <div class="header">
      <h1>创建考试</h1>
      <p>分步骤创建考试，选择题目后自动计算总分</p>
    </div>

    <!-- 步骤指示器 -->
    <el-steps :active="activeStep" simple style="margin-bottom: 30px">
      <el-step title="基本信息" description="设置考试基本信息"></el-step>
      <el-step title="选择题目" description="从题库选择或手动添加题目"></el-step>
    </el-steps>

    <!-- 第一步：基本信息 -->
    <div v-if="activeStep === 1">
      <el-card class="basic-info-card">
        <div slot="header" class="clearfix">
          <span>考试基本信息</span>
        </div>

        <el-form
          :model="examForm"
          :rules="examRules"
          ref="examForm"
          label-width="120px"
        >
          <el-form-item label="考试标题" prop="title">
            <el-input
              v-model="examForm.title"
              placeholder="请输入考试标题"
            ></el-input>
          </el-form-item>

          <el-form-item label="考试描述">
            <el-input
              v-model="examForm.description"
              type="textarea"
              :rows="3"
              placeholder="请输入考试描述（可选）"
            ></el-input>
          </el-form-item>

          <el-form-item label="考试时长(分钟)" prop="timeLimit">
            <el-input-number
              v-model="examForm.timeLimit"
              :min="1"
              :max="600"
              controls-position="right"
            ></el-input-number>
          </el-form-item>

          <el-form-item label="及格分" prop="passScore">
            <el-input-number
              v-model="examForm.passScore"
              :min="0"
              controls-position="right"
              @change="handlePassScoreChange"
            ></el-input-number>
            <div style="color: #909399; font-size: 12px; margin-top: 6px;">
              默认按总分的 60% 自动计算，老师手动修改后将保留手动设置。
            </div>
          </el-form-item>

          <el-form-item label="开始时间">
            <el-date-picker
              v-model="examForm.startTime"
              type="datetime"
              placeholder="选择开始时间（可选）"
              format="yyyy-MM-dd HH:mm:ss"
              value-format="yyyy-MM-dd HH:mm:ss"
            ></el-date-picker>
          </el-form-item>

          <el-form-item label="结束时间">
            <el-date-picker
              v-model="examForm.endTime"
              type="datetime"
              placeholder="选择结束时间（可选）"
              format="yyyy-MM-dd HH:mm:ss"
              value-format="yyyy-MM-dd HH:mm:ss"
            ></el-date-picker>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="nextStep">下一步</el-button>
            <el-button @click="resetForm">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <!-- 第二步：选择题目 -->
    <div v-if="activeStep === 2">
      <el-card class="questions-card">
        <div slot="header" class="clearfix">
          <span>选择考试题目</span>
          <div>
            <el-button type="primary" @click="openQuestionBank">从题库选择</el-button>
            <el-button type="info" @click="openExistingQuestions">从现有考试选择</el-button>
            <el-button type="success" @click="openAddQuestion">手动添加</el-button>
          </div>
        </div>

        <!-- 已选择的题目 -->
        <div class="selected-questions">
          <h3>已选择的题目 ({{ selectedQuestions.length }}题，总分：{{ totalScore }}分)</h3>

          <el-table
            :data="selectedQuestions"
            style="width: 100%"
            empty-text="还未选择题目"
          >
            <el-table-column prop="type" label="类型" width="100">
              <template slot-scope="scope">
                <el-tag :type="getTypeColor(scope.row.type)">
                  {{ getTypeText(scope.row.type) }}
                </el-tag>
              </template>
            </el-table-column>

            <el-table-column prop="content" label="题目内容" min-width="300">
              <template slot-scope="scope">
                <div class="question-content">
                  {{ scope.row.content }}
                </div>
              </template>
            </el-table-column>

            <el-table-column prop="score" label="分值" width="80">
              <template slot-scope="scope">
                {{ scope.row.score }}
              </template>
            </el-table-column>

            <el-table-column label="操作" width="150" fixed="right">
              <template slot-scope="scope">
                <el-button
                  type="success"
                  size="mini"
                  @click="addToQuestionBank(scope.row)"
                  :disabled="scope.row.id && !scope.row.examId"
                >
                  入题库
                </el-button>
                <el-button
                  type="danger"
                  size="mini"
                  @click="removeQuestion(scope.$index)"
                >
                  移除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="step-actions">
          <el-button @click="prevStep">上一步</el-button>
          <el-button
            type="primary"
            @click="createExam"
            :disabled="selectedQuestions.length === 0"
          >
            创建考试
          </el-button>
        </div>
      </el-card>
    </div>

    <!-- 题库选择对话框 -->
    <el-dialog
      title="选择题库题目"
      :visible.sync="questionBankDialog"
      width="90%"
      :close-on-click-modal="false"
    >
      <div class="question-bank-filter">
        <el-row :gutter="20">
          <el-col :span="4">
            <el-select
              v-model="questionBankFilter.type"
              placeholder="题目类型"
              clearable
              @change="loadQuestionBank"
            >
              <el-option label="单选题" value="SINGLE_CHOICE"></el-option>
              <el-option label="多选题" value="MULTIPLE_CHOICE"></el-option>
              <el-option label="判断题" value="TRUE_FALSE"></el-option>
              <el-option label="填空题" value="FILL_BLANK"></el-option>
              <el-option label="简答题" value="SHORT_ANSWER"></el-option>
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-input
              v-model="questionBankFilter.content"
              placeholder="搜索题目内容"
              clearable
              @input="loadQuestionBank"
            ></el-input>
          </el-col>
        </el-row>
      </div>

      <el-table
        :data="questionBank"
        style="width: 100%"
        v-loading="questionBankLoading"
        height="400"
      >
        <el-table-column prop="type" label="类型" width="100">
          <template slot-scope="scope">
            <el-tag :type="getTypeColor(scope.row.type)">
              {{ getTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="content" label="题目内容" min-width="300">
          <template slot-scope="scope">
            <div class="question-content">
              {{ scope.row.content }}
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="score" label="分值" width="80">
          <template slot-scope="scope">
            {{ scope.row.score }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="100" fixed="right">
          <template slot-scope="scope">
            <el-button
              type="primary"
              size="mini"
              @click="selectQuestion(scope.row)"
              :disabled="selectedQuestions.find(q => q.id === scope.row.id)"
            >
              {{ selectedQuestions.find(q => q.id === scope.row.id) ? '已选择' : '选择' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination" v-if="questionBankPage.total > 0">
        <el-pagination
          @current-change="handleBankPageChange"
          :current-page="questionBankPage.current"
          :page-size="questionBankPage.size"
          layout="prev, pager, next"
          :total="questionBankPage.total"
        >
        </el-pagination>
      </div>
    </el-dialog>

    <!-- 现有题目选择对话框 -->
    <el-dialog
      title="选择现有考试题目"
      :visible.sync="existingQuestionsDialog"
      width="90%"
      :close-on-click-modal="false"
    >
      <div class="existing-questions-filter">
        <el-row :gutter="20">
          <el-col :span="4">
            <el-select
              v-model="existingQuestionsFilter.examId"
              placeholder="选择考试"
              clearable
              @change="loadExistingQuestions"
            >
              <el-option
                v-for="exam in examList"
                :key="exam.id"
                :label="exam.title"
                :value="exam.id"
              ></el-option>
            </el-select>
          </el-col>
          <el-col :span="4">
            <el-select
              v-model="existingQuestionsFilter.type"
              placeholder="题目类型"
              clearable
              @change="loadExistingQuestions"
            >
              <el-option label="单选题" value="SINGLE_CHOICE"></el-option>
              <el-option label="多选题" value="MULTIPLE_CHOICE"></el-option>
              <el-option label="判断题" value="TRUE_FALSE"></el-option>
              <el-option label="填空题" value="FILL_BLANK"></el-option>
              <el-option label="简答题" value="SHORT_ANSWER"></el-option>
            </el-select>
          </el-col>
          <el-col :span="6">
            <el-input
              v-model="existingQuestionsFilter.content"
              placeholder="搜索题目内容"
              clearable
              @input="loadExistingQuestions"
            ></el-input>
          </el-col>
        </el-row>
      </div>

      <el-table
        :data="existingQuestions"
        style="width: 100%"
        v-loading="existingQuestionsLoading"
        height="400"
      >
        <el-table-column prop="type" label="类型" width="100">
          <template slot-scope="scope">
            <el-tag :type="getTypeColor(scope.row.type)">
              {{ getTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="content" label="题目内容" min-width="300">
          <template slot-scope="scope">
            <div class="question-content">
              {{ scope.row.content }}
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="score" label="分值" width="80"></el-table-column>

        <el-table-column label="操作" width="120">
          <template slot-scope="scope">
            <el-button
              type="primary"
              size="mini"
              @click="addExistingQuestion(scope.row)"
            >
              添加
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div slot="footer" class="dialog-footer">
        <el-pagination
          @current-change="handleExistingPageChange"
          :current-page="existingQuestionsPage.current"
          :page-size="existingQuestionsPage.size"
          layout="prev, pager, next"
          :total="existingQuestionsPage.total"
        >
        </el-pagination>
      </div>
    </el-dialog>

    <!-- 手动添加题目对话框 -->
    <el-dialog
      title="添加题目"
      :visible.sync="questionDialog"
      width="80%"
      :close-on-click-modal="false"
    >
      <el-form
        :model="questionForm"
        :rules="questionRules"
        ref="questionForm"
        label-width="100px"
      >
        <el-form-item label="题目类型" prop="type">
          <el-select v-model="questionForm.type" @change="handleTypeChange">
            <el-option label="单选题" value="SINGLE_CHOICE"></el-option>
            <el-option label="多选题" value="MULTIPLE_CHOICE"></el-option>
            <el-option label="判断题" value="TRUE_FALSE"></el-option>
            <el-option label="填空题" value="FILL_BLANK"></el-option>
            <el-option label="简答题" value="SHORT_ANSWER"></el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="题目内容" prop="content">
          <el-input
            v-model="questionForm.content"
            type="textarea"
            :rows="3"
            placeholder="请输入题目内容"
          ></el-input>
        </el-form-item>

        <!-- 选择题选项 -->
        <div v-if="isChoiceQuestion">
          <el-form-item label="选项设置">
            <div class="options-editor">
              <div
                v-for="(option, index) in questionOptions"
                :key="index"
                class="option-item"
              >
                <el-input
                  v-model="option.value"
                  :placeholder="`选项 ${option.key}`"
                  style="width: 80%"
                ></el-input>
                <el-button
                  v-if="questionOptions.length > 2"
                  type="danger"
                  size="small"
                  @click="removeOption(index)"
                  style="margin-left: 10px"
                >
                  删除
                </el-button>
              </div>
              <el-button
                type="primary"
                size="small"
                @click="addOption"
                style="margin-top: 10px"
              >
                添加选项
              </el-button>
            </div>
          </el-form-item>
        </div>

        <el-form-item label="参考答案" prop="answer">
          <div v-if="questionForm.type === 'SINGLE_CHOICE'">
            <el-radio-group v-model="questionForm.answer">
              <el-radio
                v-for="option in questionOptions"
                :key="option.key"
                :label="option.key"
              >
                {{ option.key }}
              </el-radio>
            </el-radio-group>
          </div>

          <div v-else-if="questionForm.type === 'MULTIPLE_CHOICE'">
            <el-checkbox-group v-model="questionForm.answer">
              <el-checkbox
                v-for="option in questionOptions"
                :key="option.key"
                :label="option.key"
              >
                {{ option.key }}
              </el-checkbox>
            </el-checkbox-group>
          </div>

          <div v-else-if="questionForm.type === 'TRUE_FALSE'">
            <el-radio-group v-model="questionForm.answer">
              <el-radio label="A">正确</el-radio>
              <el-radio label="B">错误</el-radio>
            </el-radio-group>
          </div>

          <div v-else>
            <el-input
              v-model="questionForm.answer"
              :type="questionForm.type === 'SHORT_ANSWER' ? 'textarea' : 'text'"
              :rows="questionForm.type === 'SHORT_ANSWER' ? 3 : 1"
              placeholder="请输入参考答案"
            ></el-input>
          </div>
        </el-form-item>

        <el-form-item label="分值" prop="score">
          <el-input-number
            v-model="questionForm.score"
            :min="1"
            :max="100"
            controls-position="right"
          ></el-input-number>
        </el-form-item>

        <el-form-item label="同时添加到题库">
          <el-checkbox v-model="addToBank">是，创建后也添加到题库中</el-checkbox>
          <div class="form-tip">
            <p>勾选后，该题目将同时保存到题库，其他考试也可以使用此题目</p>
          </div>
        </el-form-item>
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button @click="questionDialog = false">取消</el-button>
        <el-button type="primary" @click="submitQuestion">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.exam-create {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.header {
  text-align: center;
  margin-bottom: 30px;
}

.header h1 {
  color: #409EFF;
  margin-bottom: 10px;
}

.header p {
  color: #666;
}

.basic-info-card, .questions-card {
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.selected-questions h3 {
  margin-bottom: 15px;
  color: #303133;
}

.question-content {
  max-width: 400px;
  word-break: break-word;
}

.existing-questions-filter {
  margin-bottom: 20px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 4px;
}

.step-actions {
  text-align: center;
  margin-top: 30px;
}

.question-bank-filter {
  margin-bottom: 20px;
}

.options-editor {
  border: 1px solid #DCDFE6;
  border-radius: 4px;
  padding: 15px;
  background: #FAFAFA;
}

.option-item {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.option-item:last-child {
  margin-bottom: 0;
}

.dialog-footer {
  text-align: center;
}

.clearfix:before,
.clearfix:after {
  display: table;
  content: "";
}
.clearfix:after {
  clear: both;
}

.form-tip {
  margin-top: 5px;
  font-size: 12px;
  color: #909399;
}

.question-actions {
  display: flex;
  gap: 5px;
  align-items: center;
}
</style>









