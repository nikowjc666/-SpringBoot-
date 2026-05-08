<template>
  <div
    class="exam-taking"
    @contextmenu.prevent
    @copy.prevent="handleCopyAttempt"
    @cut.prevent="handleCopyAttempt"
    @paste.prevent
    @selectstart.prevent
    @dragstart.prevent
  >
    <!-- 全屏提示 -->
    <div v-if="!isFullscreen && !hasStartedExam" class="fullscreen-prompt">
      <div class="prompt-content">
        <i class="el-icon-full-screen"></i>
        <h3>开始考试前请进入全屏模式</h3>
        <p>为了保证考试的公平性，请点击下方按钮进入全屏模式开始考试</p>
        <p class="prompt-warning">考试过程中退出全屏将被记录为作弊行为</p>
        <el-button type="primary" size="large" @click="startExamWithFullscreen">
          进入全屏并开始考试
        </el-button>
      </div>
    </div>

    <!-- 防作弊警告提示 -->
    <div v-if="showCheatingWarning" class="cheating-warning">
      <div class="warning-content">
        <i class="el-icon-warning"></i>
        <h3>检测到异常行为！</h3>
        <p>{{ cheatingWarningMessage }}</p>
        <p class="warning-count">您已被警告 {{ cheatingCount }} 次，超过 {{ maxCheatingCount }} 次将自动提交试卷</p>
        <p class="warning-notice">请重新进入全屏模式才能继续答题</p>
        <el-button type="primary" @click="closeWarningAndReenterFullscreen">我知道了，重新进入全屏</el-button>
      </div>
    </div>

    <!-- 考试头部信息 -->
    <div class="exam-header" v-if="isFullscreen && hasStartedExam">
      <div class="exam-info">
        <h1>{{ exam.title }}</h1>
        <p>{{ exam.description }}</p>
        <div class="exam-meta">
          <span>总分：{{ exam.totalScore }}</span>
          <span>及格分：{{ exam.passScore }}</span>
          <span>题目数量：{{ questions.length }}</span>
        </div>
      </div>

      <div class="exam-timer">
        <div class="timer-display">
          <i class="el-icon-time"></i>
          <span>{{ formatTime(remainingTime) }}</span>
        </div>
        <div class="timer-warning" v-if="remainingTime < 300">
          <i class="el-icon-warning"></i>
          考试时间不足5分钟！
        </div>
      </div>
    </div>

    <!-- 答题主体区域 -->
    <div class="exam-main-layout" v-if="isFullscreen && hasStartedExam">
      <!-- 考试内容区域 -->
      <div class="exam-content">
        <!-- 当前题目显示 -->
        <div class="question-display" v-if="currentQuestion">
          <div class="question-header">
            <span class="question-number">第 {{ currentQuestionIndex + 1 }} 题</span>
            <span class="question-score">分值：{{ currentQuestion.score }}</span>
            <span class="question-type">{{ getQuestionTypeText(currentQuestion.type) }}</span>
          </div>

          <div class="question-content">
            <h3>{{ currentQuestion.content }}</h3>

            <!-- 单选题 -->
            <div v-if="currentQuestion.type === 'SINGLE_CHOICE'" class="options">
              <el-radio-group v-model="currentAnswer" @change="saveAnswer">
                <el-radio
                  v-for="option in parseOptions(currentQuestion.options)"
                  :key="option.key"
                  :label="option.key"
                  class="option-item"
                >
                  {{ option.key }}. {{ option.value }}
                </el-radio>
              </el-radio-group>
            </div>

            <!-- 多选题 -->
            <div v-if="currentQuestion.type === 'MULTIPLE_CHOICE'" class="options">
              <el-checkbox-group v-model="currentAnswer" @change="saveAnswer">
                <el-checkbox
                  v-for="option in parseOptions(currentQuestion.options)"
                  :key="option.key"
                  :label="option.key"
                  class="option-item"
                >
                  {{ option.key }}. {{ option.value }}
                </el-checkbox>
              </el-checkbox-group>
            </div>

            <!-- 判断题 -->
            <div v-if="currentQuestion.type === 'TRUE_FALSE'" class="options">
              <el-radio-group v-model="currentAnswer" @change="saveAnswer">
                <el-radio label="A" class="option-item">A. 正确</el-radio>
                <el-radio label="B" class="option-item">B. 错误</el-radio>
              </el-radio-group>
            </div>

            <!-- 填空题 -->
            <div v-if="currentQuestion.type === 'FILL_BLANK'" class="options">
              <el-input
                v-model="currentAnswer"
                placeholder="请输入答案"
                @input="saveAnswer"
                class="fill-blank-input"
              ></el-input>
            </div>

            <!-- 简答题 -->
            <div v-if="currentQuestion.type === 'SHORT_ANSWER'" class="options">
              <el-input
                v-model="currentAnswer"
                type="textarea"
                :rows="6"
                placeholder="请输入详细答案"
                @input="saveAnswer"
                class="short-answer-input"
              ></el-input>
            </div>
          </div>

          <!-- 题目导航按钮 -->
          <div class="question-navigation">
            <el-button
              :disabled="currentQuestionIndex === 0"
              @click="previousQuestion"
            >
              上一题
            </el-button>
            <el-button
              :disabled="currentQuestionIndex === questions.length - 1"
              @click="nextQuestion"
            >
              下一题
            </el-button>
          </div>
        </div>
      </div>

      <!-- 题目导航 -->
      <div class="question-nav">
        <div class="nav-header">
          <span>题目导航</span>
          <div class="question-status">
            <span class="answered">已答 {{ answeredCount }}</span>
            <span class="unanswered">未答 {{ unansweredCount }}</span>
          </div>
        </div>
        <div class="question-buttons">
          <div
            v-for="group in questionGroups"
            :key="group.type"
            class="question-group"
          >
            <div class="question-group-title">{{ group.title }}</div>
            <div class="question-group-buttons">
              <button
                v-for="item in group.items"
                :key="item.question.id"
                :class="getQuestionButtonClass(item.question, item.index)"
                @click="goToQuestion(item.index)"
              >
                {{ item.index + 1 }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 考试操作按钮 -->
    <div class="exam-actions" v-if="isFullscreen && hasStartedExam">
      <el-button @click="showSubmitConfirm" type="primary" size="large">
        提交考试
      </el-button>
    </div>

    <!-- 提交确认对话框 -->
    <el-dialog
      title="确认提交"
      :visible.sync="submitDialogVisible"
      width="400px"
    >
      <div class="submit-confirm">
        <p>您已回答 {{ answeredCount }} 题，还有 {{ unansweredCount }} 题未答</p>
        <p>提交后将无法修改答案，确定要提交吗？</p>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="submitDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitExam">确定提交</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'ExamTaking',
  data() {
    return {
      exam: {},
      questions: [],
      currentQuestionIndex: 0,
      answers: {}, // 存储答案 {questionId: answer}
      remainingTime: 0, // 剩余时间（秒）
      timer: null,
      submitDialogVisible: false,
      user: {},
      // 防作弊相关
      isFullscreen: false,
      cheatingCount: 0, // 作弊次数
      maxCheatingCount: 5, // 最大允许作弊次数
      showCheatingWarning: false,
      cheatingWarningMessage: '',
      cheatingRecords: [], // 作弊记录
      isPageVisible: true, // 页面是否可见
      lastBlurTime: null, // 上次失焦时间
      isHandlingFullscreen: false, // 防止重复触发全屏事件
      hasStartedExam: false, // 是否已开始考试
      autoSaveTimer: null,
      isSubmitting: false
    }
  },
  computed: {
    currentQuestion() {
      return this.questions[this.currentQuestionIndex] || null
    },
    currentAnswer: {
      get() {
        const questionId = this.currentQuestion?.id
        if (!questionId) return ''
        
        // 如果是多选题，返回数组
        if (this.currentQuestion?.type === 'MULTIPLE_CHOICE') {
          return this.answers[questionId] || []
        }
        
        // 其他题型返回字符串
        return this.answers[questionId] || ''
      },
      set(value) {
        if (this.currentQuestion) {
          this.$set(this.answers, this.currentQuestion.id, value)
        }
      }
    },
    answeredCount() {
      return Object.keys(this.answers).filter(questionId => {
        const answer = this.answers[questionId]
        // 数组类型（多选题）：检查是否有元素
        if (Array.isArray(answer)) {
          return answer.length > 0
        }
        // 字符串类型：检查是否非空
        return answer !== '' && answer !== null && answer !== undefined
      }).length
    },
    unansweredCount() {
      return this.questions.length - this.answeredCount
    },
    questionGroups() {
      const typeTitleMap = {
        SINGLE_CHOICE: '单选题',
        MULTIPLE_CHOICE: '多选题',
        FILL_BLANK: '填空题',
        TRUE_FALSE: '判断题',
        SHORT_ANSWER: '简答题'
      }

      const groups = []
      this.questions.forEach((question, index) => {
        let group = groups.find(item => item.type === question.type)
        if (!group) {
          group = {
            type: question.type,
            title: typeTitleMap[question.type] || question.type,
            items: []
          }
          groups.push(group)
        }

        group.items.push({ question, index })
      })

      return groups
    }
  },
    mounted() {
    this.loadUser()
    this.loadExamData()
    
    // 检查是否已经开始过考试（从 sessionStorage 恢复状态）
    const recordId = this.$route.query.recordId
    const examStartedKey = `exam_started_${recordId}`
    const hasStarted = sessionStorage.getItem(examStartedKey)
    
    if (hasStarted === 'true') {
      // 已经开始过考试，直接初始化防作弊
      this.hasStartedExam = true
      this.initAntiCheating()
      
      // 恢复作弊记录
      const cheatingDataKey = `exam_cheating_${recordId}`
      const cheatingData = sessionStorage.getItem(cheatingDataKey)
      if (cheatingData) {
        try {
          const data = JSON.parse(cheatingData)
          this.cheatingCount = data.count || 0
          this.cheatingRecords = data.records || []
        } catch (e) {
          console.error('恢复作弊记录失败:', e)
        }
      }
    }
  },
  beforeDestroy() {
    if (this.timer) {
      clearInterval(this.timer)
    }
    if (this.autoSaveTimer) {
      clearInterval(this.autoSaveTimer)
    }
    window.removeEventListener('beforeunload', this.handleBeforeUnload)
    this.removeAntiCheating()
  },
  beforeRouteLeave(_to, _from, next) {
    if (this.hasStartedExam && !this.isSubmitting && this.isExamInProgress()) {
      this.recordCheating('尝试离开考试页面')
      this.$confirm('考试进行中，禁止返回上一页或离开当前考试页面。', '提示', {
        confirmButtonText: '留在当前页面',
        showCancelButton: false,
        type: 'warning'
      }).then(() => next(false)).catch(() => next(false))
      return
    }
    next()
  },
  methods: {
    loadUser() {
      const curUser = sessionStorage.getItem("CurUser")
      if (curUser) {
        this.user = JSON.parse(curUser)
      }
    },
    getAnswerStorageKey() {
      return `exam_answers_${this.$route.query.recordId}`
    },
    saveAnswersToSession() {
      const answerData = {
        currentQuestionIndex: this.currentQuestionIndex,
        answers: this.answers,
        savedAt: Date.now()
      }
      sessionStorage.setItem(this.getAnswerStorageKey(), JSON.stringify(answerData))
    },
    restoreAnswersFromSession() {
      const answerData = sessionStorage.getItem(this.getAnswerStorageKey())
      if (!answerData) {
        return
      }

      try {
        const parsedData = JSON.parse(answerData)
        this.answers = parsedData.answers || {}
        if (typeof parsedData.currentQuestionIndex === 'number' && this.questions[parsedData.currentQuestionIndex]) {
          this.currentQuestionIndex = parsedData.currentQuestionIndex
        }
      } catch (error) {
        console.error('恢复答案失败:', error)
      }
    },
    startAutoSave() {
      if (this.autoSaveTimer) {
        clearInterval(this.autoSaveTimer)
      }
      this.autoSaveTimer = setInterval(() => {
        if (this.hasStartedExam && this.isExamInProgress()) {
          this.saveAnswersToSession()
        }
      }, 30000)
    },
    isExamInProgress() {
      return this.hasStartedExam && this.remainingTime > 0 && !this.isSubmitting
    },
    handleBeforeUnload(event) {
      if (!this.isExamInProgress()) {
        return undefined
      }

      this.saveAnswersToSession()
      this.recordCheating('刷新或关闭考试页面')
      const message = '考试进行中，刷新或关闭页面将被记录为异常行为。'
      event.preventDefault()
      event.returnValue = message
      return message
    },
    handleCopyAttempt() {
      if (this.isExamInProgress()) {
        this.recordCheating('尝试复制考试内容')
        this.$message.warning('考试内容禁止复制')
      }
    },
    loadExamData() {
      const examId = this.$route.query.examId
      const recordId = this.$route.query.recordId

      console.log('加载考试数据，examId:', examId, 'recordId:', recordId)

      if (!examId || !recordId) {
        this.$message.error('参数错误')
        this.$router.push({ name: 'studentExams' })
        return
      }

      // 获取考试信息
      this.$axios.get(this.$httpUrl + `/exam/list`)
        .then(res => {
          if (res.data.code === 200) {
            const exams = res.data.data || []
            this.exam = exams.find(e => e.id == examId) || {}
            console.log('考试信息:', this.exam)
            
            // 检查考试是否已结束
            if (this.exam.endTime) {
              const endTime = new Date(this.exam.endTime).getTime()
              const now = new Date().getTime()
              
              if (now > endTime) {
                this.$message.error('考试已结束，无法继续答题')
                this.$router.push({ path: '/StudentIndex/StudentExams' })
                return
              }
              
              // 计算剩余时间：从当前时间到考试结束时间
              this.remainingTime = Math.floor((endTime - now) / 1000)
              console.log('考试剩余时间（秒）:', this.remainingTime)
            } else {
              // 如果没有设置结束时间，使用考试时长作为备选
            this.remainingTime = this.exam.timeLimit * 60
              console.log('使用考试时长（秒）:', this.remainingTime)
            }
            
            this.startTimer()
          }
        })
        .catch(error => {
          this.$message.error('加载考试信息失败')
          console.error(error)
        })

      // 获取题目列表
      this.$axios.get(this.$httpUrl + `/question/listByExamId?examId=${examId}`)
        .then(res => {
          if (res.data.code === 200) {
            this.questions = this.sortQuestionsByType(res.data.data || [])
            this.restoreAnswersFromSession()
            console.log('题目列表（按题型排序）:', this.questions)
          }
        })
        .catch(error => {
          this.$message.error('加载题目失败')
          console.error(error)
        })
    },
    startTimer() {
      this.timer = setInterval(() => {
        this.remainingTime--
        if (this.remainingTime <= 0) {
          this.autoSubmitExam()
        }
      }, 1000)
      this.startAutoSave()
      window.addEventListener('beforeunload', this.handleBeforeUnload)
    },
    formatTime(seconds) {
      const hours = Math.floor(seconds / 3600)
      const minutes = Math.floor((seconds % 3600) / 60)
      const secs = seconds % 60

      if (hours > 0) {
        return `${hours}:${minutes.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
      } else {
        return `${minutes}:${secs.toString().padStart(2, '0')}`
      }
    },
    getQuestionTypeText(type) {
      const types = {
        'SINGLE_CHOICE': '单选题',
        'MULTIPLE_CHOICE': '多选题',
        'TRUE_FALSE': '判断题',
        'FILL_BLANK': '填空题',
        'SHORT_ANSWER': '简答题'
      }
      return types[type] || type
    },
    sortQuestionsByType(questions) {
      const typeOrder = {
        SINGLE_CHOICE: 1,
        MULTIPLE_CHOICE: 2,
        FILL_BLANK: 3,
        TRUE_FALSE: 4,
        SHORT_ANSWER: 5
      }

      return [...questions].sort((a, b) => {
        const typeDiff = (typeOrder[a.type] || 99) - (typeOrder[b.type] || 99)
        if (typeDiff !== 0) {
          return typeDiff
        }

        const orderA = a.orderNum ?? Number.MAX_SAFE_INTEGER
        const orderB = b.orderNum ?? Number.MAX_SAFE_INTEGER
        if (orderA !== orderB) {
          return orderA - orderB
        }

        return (a.id || 0) - (b.id || 0)
      })
    },
    parseOptions(optionsStr) {
      if (!optionsStr) return []

      try {
        // 假设选项是以JSON格式存储的
        return JSON.parse(optionsStr)
      } catch {
        // 如果不是JSON，尝试按行分割
        const lines = optionsStr.split('\n')
        return lines.map((line, index) => {
          const key = String.fromCharCode(65 + index) // A, B, C, D...
          return { key, value: line.trim() }
        })
      }
    },
    getQuestionButtonClass(question, index) {
      const isCurrent = index === this.currentQuestionIndex
      const answer = this.answers[question.id]
      
      let isAnswered = false
      if (Array.isArray(answer)) {
        // 多选题：检查数组是否有元素
        isAnswered = answer.length > 0
      } else {
        // 其他题型：检查是否非空
        isAnswered = answer !== undefined && answer !== '' && answer !== null
      }

      let className = 'question-btn'
      if (isCurrent) className += ' current'
      if (isAnswered) className += ' answered'
      else className += ' unanswered'

      return className
    },
    goToQuestion(index) {
      this.currentQuestionIndex = index
      this.saveAnswersToSession()
    },
    previousQuestion() {
      if (this.currentQuestionIndex > 0) {
        this.currentQuestionIndex--
      }
    },
    nextQuestion() {
      if (this.currentQuestionIndex < this.questions.length - 1) {
        this.currentQuestionIndex++
      }
    },
    saveAnswer() {
      this.saveAnswersToSession()
      console.log('答案已保存', this.answers)
    },
    showSubmitConfirm() {
      if (this.unansweredCount > 0) {
        this.submitDialogVisible = true
      } else {
        this.submitExam()
      }
    },
    submitExam() {
      this.submitDialogVisible = false
      this.isSubmitting = true

      const recordId = this.$route.query.recordId

      // 提交所有题目的答案（包括未回答的题目）
      const formattedAnswers = this.questions.map(question => {
        let userAnswer = this.answers[question.id]
        
        // 如果没有答案，设置为空字符串
        if (userAnswer === undefined || userAnswer === null) {
          userAnswer = ''
        }
        // 如果是数组（多选题），转换为逗号分隔的字符串
        else if (Array.isArray(userAnswer)) {
          userAnswer = userAnswer.sort().join(',')
        }
        
        return {
          questionId: question.id,
          userAnswer: userAnswer || ''
        }
      })

      const submitData = {
        recordId: parseInt(recordId),
        answers: formattedAnswers,
        cheatingCount: this.cheatingCount,
        cheatingRecords: JSON.stringify(this.cheatingRecords)
      }

      console.log('提交考试数据:', submitData)
      console.log('题目总数:', this.questions.length, '提交答案数:', formattedAnswers.length)
      console.log('作弊次数:', this.cheatingCount, '作弊记录:', this.cheatingRecords)

      this.$axios.post(this.$httpUrl + '/examRecord/submit', submitData)
        .then(res => {
          console.log('提交响应:', res.data)
          if (res.data.code === 200) {
            const score = res.data.data.totalScore
            if (this.timer) {
              clearInterval(this.timer)
            }
            if (this.autoSaveTimer) {
              clearInterval(this.autoSaveTimer)
            }
            
            // 清除 sessionStorage 中的考试状态
            sessionStorage.removeItem(`exam_started_${recordId}`)
            sessionStorage.removeItem(`exam_cheating_${recordId}`)
            sessionStorage.removeItem(this.getAnswerStorageKey())
            
            this.$message.success(`考试提交成功！您的得分：${score}`)
            // 跳转到我的考试页面
            setTimeout(() => {
              this.$router.push({ path: '/StudentIndex/StudentExams' })
            }, 2000)
          } else {
            this.isSubmitting = false
            this.$message.error(res.data.msg || '提交失败')
          }
        })
        .catch(error => {
          this.isSubmitting = false
          this.$message.error('提交考试时发生错误')
          console.error(error)
        })
    },
    autoSubmitExam() {
      // 自动提交（时间到）
      this.$message.warning('考试时间已到，自动提交答案')
      this.submitExam()
    },
    // ========== 防作弊功能 ==========
    startExamWithFullscreen() {
      // 用户点击按钮后进入全屏并开始考试
      this.enterFullscreen()
      this.hasStartedExam = true
      
      // 保存考试已开始状态到 sessionStorage
      const recordId = this.$route.query.recordId
      sessionStorage.setItem(`exam_started_${recordId}`, 'true')
      this.saveAnswersToSession()
      
      this.initAntiCheating()
    },
    initAntiCheating() {
      // 1. 监听全屏变化
      document.addEventListener('fullscreenchange', this.handleFullscreenChange)
      document.addEventListener('webkitfullscreenchange', this.handleFullscreenChange)
      document.addEventListener('mozfullscreenchange', this.handleFullscreenChange)
      document.addEventListener('MSFullscreenChange', this.handleFullscreenChange)
      
      // 2. 监听页面可见性变化（切屏检测）
      document.addEventListener('visibilitychange', this.handleVisibilityChange)
      
      // 3. 监听窗口失焦（切换窗口检测）
      window.addEventListener('blur', this.handleWindowBlur)
      
      // 4. 禁用F12开发者工具
      document.addEventListener('keydown', this.handleKeyDown)
    },
    removeAntiCheating() {
      document.removeEventListener('fullscreenchange', this.handleFullscreenChange)
      document.removeEventListener('webkitfullscreenchange', this.handleFullscreenChange)
      document.removeEventListener('mozfullscreenchange', this.handleFullscreenChange)
      document.removeEventListener('MSFullscreenChange', this.handleFullscreenChange)
      document.removeEventListener('visibilitychange', this.handleVisibilityChange)
      window.removeEventListener('blur', this.handleWindowBlur)
      document.removeEventListener('keydown', this.handleKeyDown)
      
      // 退出全屏
      this.exitFullscreen()
    },
    enterFullscreen() {
      const elem = document.documentElement
      const promise = elem.requestFullscreen ? elem.requestFullscreen() :
                     elem.webkitRequestFullscreen ? elem.webkitRequestFullscreen() :
                     elem.mozRequestFullScreen ? elem.mozRequestFullScreen() :
                     elem.msRequestFullscreen ? elem.msRequestFullscreen() : null
      
      if (promise) {
        promise.then(() => {
          this.isFullscreen = true
          console.log('成功进入全屏')
        }).catch(err => {
          console.error('进入全屏失败:', err)
          this.$message.warning('无法进入全屏模式，请手动按F11进入全屏')
        })
      } else {
        this.isFullscreen = true
      }
    },
    exitFullscreen() {
      // 检查是否处于全屏状态
      const isCurrentlyFullscreen = !!(
        document.fullscreenElement ||
        document.webkitFullscreenElement ||
        document.mozFullScreenElement ||
        document.msFullscreenElement
      )
      
      // 只有在全屏状态下才尝试退出
      if (!isCurrentlyFullscreen) {
        this.isFullscreen = false
        return
      }
      
      try {
        if (document.exitFullscreen) {
          document.exitFullscreen()
        } else if (document.webkitExitFullscreen) {
          document.webkitExitFullscreen()
        } else if (document.mozCancelFullScreen) {
          document.mozCancelFullScreen()
        } else if (document.msExitFullscreen) {
          document.msExitFullscreen()
        }
        this.isFullscreen = false
      } catch (error) {
        console.warn('退出全屏失败:', error)
        this.isFullscreen = false
      }
    },
    handleFullscreenChange() {
      // 防止重复触发
      if (this.isHandlingFullscreen) {
        return
      }
      
      const isFullscreen = !!(
        document.fullscreenElement ||
        document.webkitFullscreenElement ||
        document.mozFullScreenElement ||
        document.msFullscreenElement
      )
      
      this.isFullscreen = isFullscreen
      
      // 只有在已经开始考试后才监控全屏退出
      if (!isFullscreen && this.hasStartedExam) {
        this.isHandlingFullscreen = true
        
        // 退出全屏，记录作弊行为
        this.recordCheating('退出全屏模式')
        
        // 不自动重新进入全屏，让用户点击按钮重新进入
        setTimeout(() => {
          this.isHandlingFullscreen = false
        }, 500)
      }
    },
    handleVisibilityChange() {
      if (document.hidden) {
        // 页面被隐藏（切换标签页）
        this.lastBlurTime = new Date()
        this.isPageVisible = false
      } else {
        // 页面重新可见
        this.isPageVisible = true
        if (this.lastBlurTime) {
          const blurDuration = (new Date() - this.lastBlurTime) / 1000
          if (blurDuration > 2) { // 超过2秒才记录
            this.recordCheating(`切换标签页/窗口（离开${Math.floor(blurDuration)}秒）`)
          }
        }
      }
    },
    handleWindowBlur() {
      // 窗口失焦 - 只在页面可见且不在处理全屏时记录
      if (this.isPageVisible && !this.isHandlingFullscreen) {
        this.recordCheating('切换到其他窗口')
      }
    },
    handleKeyDown(e) {
      // 禁用F12、Ctrl+Shift+I、Ctrl+Shift+J、Ctrl+U等开发者工具快捷键
      if (
        e.keyCode === 123 || // F12
        (e.ctrlKey && e.shiftKey && e.keyCode === 73) || // Ctrl+Shift+I
        (e.ctrlKey && e.shiftKey && e.keyCode === 74) || // Ctrl+Shift+J
        (e.ctrlKey && e.keyCode === 85) // Ctrl+U
      ) {
        e.preventDefault()
        this.recordCheating('尝试打开开发者工具')
        return false
      }
    },
    recordCheating(reason) {
      this.cheatingCount++
      const record = {
        time: new Date().toLocaleString(),
        reason: reason,
        count: this.cheatingCount
      }
      this.cheatingRecords.push(record)
      
      console.warn('检测到作弊行为:', record)
      
      // 保存作弊记录到 sessionStorage
      const recordId = this.$route.query.recordId
      const cheatingData = {
        count: this.cheatingCount,
        records: this.cheatingRecords
      }
      sessionStorage.setItem(`exam_cheating_${recordId}`, JSON.stringify(cheatingData))
      
      // 如果达到最大次数，直接自动提交，不显示警告
      if (this.cheatingCount >= this.maxCheatingCount) {
        this.showCheatingWarning = false
        this.$message.error('检测到多次异常行为，系统将自动提交试卷')
        setTimeout(() => {
          this.submitExam()
        }, 1500)
      } else {
        // 未达到最大次数，显示警告
        this.cheatingWarningMessage = reason
        this.showCheatingWarning = true
      }
    },
    closeWarning() {
      this.showCheatingWarning = false
    },
    closeWarningAndReenterFullscreen() {
      this.showCheatingWarning = false
      // 用户点击按钮后重新进入全屏
      this.enterFullscreen()
    }
  }
}
</script>

<style scoped>
.exam-taking {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
  user-select: none;
  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
}

.exam-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 30px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 8px;
}

.exam-info h1 {
  margin: 0 0 10px 0;
  color: #409EFF;
}

.exam-info p {
  margin: 0 0 15px 0;
  color: #666;
}

.exam-meta {
  display: flex;
  gap: 20px;
}

.exam-meta span {
  font-weight: bold;
  color: #303133;
}

.exam-timer {
  text-align: right;
}

.timer-display {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
  margin-bottom: 10px;
}

.timer-warning {
  color: #F56C6C;
  font-weight: bold;
}

.exam-main-layout {
  display: flex;
  align-items: flex-start;
  gap: 20px;
  margin-bottom: 20px;
}

.question-nav {
  width: 300px;
  min-width: 300px;
  position: sticky;
  top: 20px;
  background: #fff;
  border-radius: 8px;
  padding: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.nav-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.question-status {
  display: flex;
  gap: 15px;
}

.question-status span {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 12px;
}

.question-status .answered {
  background: #67C23A;
  color: white;
}

.question-status .unanswered {
  background: #F56C6C;
  color: white;
}

.question-buttons {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.question-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.question-group-title {
  font-size: 14px;
  font-weight: bold;
  color: #606266;
}

.question-group-buttons {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(40px, 1fr));
  gap: 8px;
}

.question-group-buttons button {
  width: 40px;
  height: 40px;
  border: 2px solid #DCDFE6;
  background: white;
  border-radius: 4px;
  cursor: pointer;
  font-weight: bold;
  transition: all 0.3s;
}

.question-group-buttons .question-btn.current {
  border-color: #409EFF;
  background: #ECF5FF;
  color: #409EFF;
}

.question-group-buttons .question-btn.answered {
  border-color: #67C23A;
  background: #F0F9FF;
  color: #67C23A;
}

.question-group-buttons .question-btn.unanswered {
  border-color: #F56C6C;
  background: #FEF0F0;
  color: #F56C6C;
}

.exam-content {
  flex: 1;
  background: #fff;
  border-radius: 8px;
  padding: 30px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  min-height: 400px;
}

.question-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #EBEEF5;
}

.question-number {
  font-size: 18px;
  font-weight: bold;
  color: #409EFF;
}

.question-score, .question-type {
  color: #909399;
  font-size: 14px;
}

.question-content h3 {
  margin: 0 0 20px 0;
  color: #303133;
  line-height: 1.6;
}

.options {
  margin-top: 20px;
}

.option-item {
  display: block;
  margin-bottom: 15px;
  padding: 10px;
  border: 1px solid #DCDFE6;
  border-radius: 4px;
  transition: all 0.3s;
}

.option-item:hover {
  border-color: #409EFF;
}

.fill-blank-input, .short-answer-input {
  width: 100%;
}

.question-navigation {
  display: flex;
  justify-content: space-between;
  margin-top: 30px;
}

.exam-actions {
  text-align: center;
  padding: 20px;
  background: #fff;
  border-radius: 8px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.submit-confirm, .pause-confirm {
  text-align: center;
}

.submit-confirm p, .pause-confirm p {
  margin: 10px 0;
  line-height: 1.6;
}

.dialog-footer {
  text-align: center;
}

/* 防作弊警告样式 */
.fullscreen-prompt {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.95);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 10000;
}

.prompt-content {
  background: white;
  padding: 50px;
  border-radius: 15px;
  text-align: center;
  max-width: 600px;
  box-shadow: 0 10px 50px rgba(0, 0, 0, 0.5);
}

.prompt-content i {
  font-size: 80px;
  color: #409EFF;
  margin-bottom: 20px;
}

.prompt-content h3 {
  color: #303133;
  margin: 0 0 20px 0;
  font-size: 26px;
}

.prompt-content p {
  color: #606266;
  margin: 15px 0;
  font-size: 16px;
  line-height: 1.8;
}

.prompt-warning {
  color: #F56C6C !important;
  font-weight: bold;
  margin-top: 25px !important;
  margin-bottom: 30px !important;
}

@media (max-width: 992px) {
  .exam-main-layout {
    flex-direction: column;
  }

  .question-nav {
    width: 100%;
    min-width: auto;
    position: static;
  }
}

.cheating-warning {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
}

.warning-content {
  background: white;
  padding: 40px;
  border-radius: 10px;
  text-align: center;
  max-width: 500px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.3);
}

.warning-content i {
  font-size: 60px;
  color: #F56C6C;
  margin-bottom: 20px;
}

.warning-content h3 {
  color: #F56C6C;
  margin: 0 0 15px 0;
  font-size: 24px;
}

.warning-content p {
  color: #606266;
  margin: 10px 0;
  font-size: 16px;
  line-height: 1.6;
}

.warning-count {
  font-weight: bold;
  color: #E6A23C !important;
  margin-top: 20px !important;
}

.warning-notice {
  font-weight: bold;
  color: #F56C6C !important;
  margin-top: 15px !important;
  font-size: 18px !important;
}

/* 禁用选择文本 */
.exam-taking {
  user-select: none;
  -webkit-user-select: none;
  -moz-user-select: none;
  -ms-user-select: none;
}

/* 输入框允许选择 */
.exam-taking input,
.exam-taking textarea {
  user-select: text;
  -webkit-user-select: text;
  -moz-user-select: text;
  -ms-user-select: text;
}
</style>
