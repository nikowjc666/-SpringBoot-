<script>
export default {
  name: "PageThreePage",
  data() {
    return {
      showRegistrationForm: false, // 控制报名表单显示/隐藏
      lastSubmission: null, // 最后一次提交的信息
      form: {
        name: '',
        studentId: '',
        email: '',
        phone: '',
        activity: '',
        participants: 1,
        message: ''
      },
      activities: [
        { value: 'music', label: '校园歌手大赛', fee: 0 },
        { value: 'art', label: '艺术作品展', fee: 10 },
        { value: 'sports', label: '冬季运动会', fee: 20 },
        { value: 'reading', label: '读书分享会', fee: 5 },
        { value: 'party', label: '新年晚会', fee: 15 },
        { value: 'tree', label: '植树活动', fee: 0 }
      ],
      // 表单输入记录
      inputLogs: [],
      // 表单验证错误信息
      emailError: '',
      phoneError: ''
    }
  },
  computed: {
    selectedActivity() {
      return this.activities.find(activity => activity.value === this.form.activity) || {}
    },
    totalFee() {
      return this.selectedActivity.fee ? this.selectedActivity.fee * this.form.participants : 0
    },
    isFormValid() {
      // 只检查必填项，格式验证在失焦和提交时进行
      return this.form.name.trim() &&
             this.form.studentId.trim() &&
             this.form.email.trim() &&
             this.form.phone.trim() &&
             this.form.activity &&
             this.form.participants > 0 &&
             !this.emailError &&
             !this.phoneError
    },
    participantRange() {
      const min = 1
      const max = this.form.activity === 'party' ? 2 : 5
      return { min, max }
    },
    // 活动报名提交后的信息
    registrationSummary() {
      // 如果还没有提交过，返回默认状态
      if (!this.lastSubmission) {
        return {
          submissionStatus: '未提交',
          submissionTime: null,
          participantInfo: null,
          activityInfo: null,
          paymentInfo: null
        }
      }

      // 返回提交后的完整信息
      return {
        submissionStatus: '已提交',
        submissionTime: this.lastSubmission.submitTime,
        participantInfo: {
          name: this.lastSubmission.name,
          studentId: this.lastSubmission.studentId,
          email: this.lastSubmission.email,
          phone: this.lastSubmission.phone
        },
        activityInfo: {
          name: this.lastSubmission.activityName,
          participants: this.lastSubmission.participants,
          totalFee: this.lastSubmission.totalFee
        },
        paymentInfo: {
          amount: this.lastSubmission.totalFee,
          status: this.lastSubmission.totalFee > 0 ? '待支付' : '免费活动',
          method: this.lastSubmission.totalFee > 0 ? '线上支付' : '无需支付'
        }
      }
    }
  },
  watch: {
    'form.name': {
      handler(newVal) {
        if (newVal) this.addInputLog('姓名', newVal)
      }
    },
    'form.studentId': {
      handler(newVal) {
        if (newVal) this.addInputLog('学号', newVal)
      }
    },
    'form.email': {
      handler(newVal) {
        if (newVal) {
          this.addInputLog('邮箱', newVal)
        }
        // 移除实时验证，只在失焦时验证
      }
    },
    'form.phone': {
      handler(newVal) {
        if (newVal) {
          this.addInputLog('手机号', newVal)
        }
        // 移除实时验证，只在失焦时验证
      }
    },
    'form.activity': {
      handler(newVal) {
        if (newVal) {
          this.addInputLog('活动', this.selectedActivity.label)
        }
        // 当活动改变时，重置参与人数
        if (newVal === 'party' && this.form.participants > 2) {
          this.form.participants = 2
        } else if (newVal !== 'party' && this.form.participants > 5) {
          this.form.participants = 5
        }
      }
    },
    'form.participants': {
      handler(newVal) {
        if (newVal) this.addInputLog('参与人数', newVal + '人')
      }
    },
    'form.message': {
      handler(newVal) {
        if (newVal) this.addInputLog('留言', newVal.length > 10 ? newVal.substring(0, 10) + '...' : newVal)
      }
    }
  },
  methods: {
    // 切换报名表单显示状态
    toggleRegistrationForm() {
      this.showRegistrationForm = !this.showRegistrationForm
    },
    isValidEmail(email) {
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
      return emailRegex.test(email)
    },
    isValidPhone(phone) {
      const phoneRegex = /^1[3-9]\d{9}$/
      return phoneRegex.test(phone)
    },
    addInputLog(field, value) {
      // 检查是否已存在相同字段的记录，如果是则更新，否则添加
      const existingIndex = this.inputLogs.findIndex(log => log.field === field)
      if (existingIndex >= 0) {
        this.inputLogs[existingIndex].value = value
      } else {
        this.inputLogs.unshift({
          field: field,
          value: value
        })
        // 只保留最新的6条记录
        if (this.inputLogs.length > 6) {
          this.inputLogs = this.inputLogs.slice(0, 6)
        }
      }
    },
    submitForm() {
      // 验证邮箱格式
      if (!this.isValidEmail(this.form.email)) {
        this.$message.error('请输入正确的邮箱地址')
        this.emailError = '邮箱格式不正确'
        return
      }
      
      // 验证手机号格式
      if (!this.isValidPhone(this.form.phone)) {
        this.$message.error('请输入正确的手机号')
        this.phoneError = '手机号格式不正确'
        return
      }
      
      if (!this.isFormValid) {
        this.$message.error('请填写完整的报名信息')
        return
      }

      const formData = {
        ...this.form,
        activityName: this.selectedActivity.label,
        totalFee: this.totalFee,
        submitTime: new Date().toLocaleString()
      }

      // 保存最后一次提交信息
      this.lastSubmission = formData

      console.log('报名信息：', formData)
      this.$message.success('报名成功！')

      // 重置表单但不清除lastSubmission
      this.resetForm()
    },
    resetForm() {
      this.form = {
        name: '',
        studentId: '',
        email: '',
        phone: '',
        activity: '',
        participants: 1,
        message: ''
      }
      // 清空错误状态
      this.emailError = ''
      this.phoneError = ''
      // 清空输入日志
      this.inputLogs = []
    },
    // 验证邮箱（用于失焦验证）
    validateEmail() {
      // 输入完成后再检查
      if (this.form.email.trim()) {
        if (!this.isValidEmail(this.form.email)) {
          this.emailError = '邮箱格式不正确，请输入有效的邮箱地址'
        } else {
          this.emailError = ''
        }
      } else {
        this.emailError = ''
      }
    },
    // 验证手机号（用于失焦验证）
    validatePhone() {
      // 输入完成后再检查
      if (this.form.phone.trim()) {
        if (!this.isValidPhone(this.form.phone)) {
          this.phoneError = '手机号格式不正确，请输入11位有效手机号'
        } else {
          this.phoneError = ''
        }
      } else {
        this.phoneError = ''
      }
    }
  }
}
</script>

<template>
  <div class="activity-content">
    <div class="page-header">
      <h1>🎉 校园活动</h1>
      <p>丰富多彩的校园生活，期待你的参与！</p>
    </div>

    <!-- 活动列表 -->
    <div class="activity-grid">
      <div class="activity-card">
        <div class="activity-header">
          <div class="activity-icon">🎵</div>
          <div class="activity-date">2025.11.25</div>
        </div>
        <div class="activity-info">
          <h3>校园歌手大赛</h3>
          <p>展示才艺，点亮舞台！各学院选拔优秀歌手参赛</p>
          <p class="activity-location">📍 体育馆</p>
        </div>
      </div>

      <div class="activity-card">
        <div class="activity-header">
          <div class="activity-icon">🎨</div>
          <div class="activity-date">2025.11.28</div>
        </div>
        <div class="activity-info">
          <h3>艺术作品展</h3>
          <p>美术、书法、手工艺品展览，欣赏创意之美</p>
          <p class="activity-location">📍 艺术楼展厅</p>
        </div>
      </div>

      <div class="activity-card">
        <div class="activity-header">
          <div class="activity-icon">⚽</div>
          <div class="activity-date">2025.11.30</div>
        </div>
        <div class="activity-info">
          <h3>冬季运动会</h3>
          <p>篮球、足球、羽毛球等项目，展现运动精神</p>
          <p class="activity-location">📍 体育场</p>
        </div>
      </div>

      <div class="activity-card">
        <div class="activity-header">
          <div class="activity-icon">📖</div>
          <div class="activity-date">2025.01.05</div>
        </div>
        <div class="activity-info">
          <h3>读书分享会</h3>
          <p>名师导读，经典分享，培养阅读习惯</p>
          <p class="activity-location">📍 图书馆报告厅</p>
        </div>
      </div>

      <div class="activity-card">
        <div class="activity-header">
          <div class="activity-icon">🎭</div>
          <div class="activity-date">2025.01.10</div>
        </div>
        <div class="activity-info">
          <h3>新年晚会</h3>
          <p>歌舞表演、魔术秀，喜迎新春佳节</p>
          <p class="activity-location">📍 大礼堂</p>
        </div>
      </div>

      <div class="activity-card">
        <div class="activity-header">
          <div class="activity-icon">🌱</div>
          <div class="activity-date">2025.01.15</div>
        </div>
        <div class="activity-info">
          <h3>植树活动</h3>
          <p>绿化校园，美化环境，从我做起</p>
          <p class="activity-location">📍 校园后山</p>
        </div>
      </div>
    </div>

    <div class="activity-notice">
      <h2>📢 活动报名须知</h2>
      <ul>
        <li>请在活动开始前一周通过校园App报名</li>
        <li>参加活动需遵守校园纪律，服从工作人员安排</li>
        <li>活动期间注意安全，保管好个人物品</li>
        <li>如有特殊情况请提前联系活动负责人</li>
      </ul>
    </div>

    <!-- 报名表单切换按钮 -->
    <div class="registration-toggle">
      <el-button
        type="primary"
        size="large"
        @click="toggleRegistrationForm"
        :icon="showRegistrationForm ? 'el-icon-arrow-up' : 'el-icon-edit'"
        class="toggle-btn"
      >
        {{ showRegistrationForm ? '收起报名表单' : '🎫 立即报名参加活动' }}
      </el-button>
    </div>

    <!-- 报名表单 -->
    <div class="registration-form" v-show="showRegistrationForm">
      <h2 style="text-align: center; margin: 30px 0; color: #409eff;">🎫 活动报名</h2>
      <el-form :model="form" label-width="120px" size="medium">

        <!-- 基本信息 -->
        <el-card class="form-section" shadow="never">
          <div slot="header">
            <i class="el-icon-user"></i>
            <span>基本信息</span>
          </div>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="姓名" required>
                <el-input
                  v-model="form.name"
                  placeholder="请输入真实姓名"
                  clearable
                />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="学号" required>
                <el-input
                  v-model="form.studentId"
                  placeholder="请输入学号"
                  clearable
                />
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="邮箱" required :error="emailError">
                <el-input
                  v-model="form.email"
                  placeholder="请输入邮箱地址"
                  clearable
                  @blur="validateEmail"
                  :class="{ 'is-error': emailError }"
                />
                <div v-if="emailError" class="error-tip">{{ emailError }}</div>
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="手机号" required :error="phoneError">
                <el-input
                  v-model="form.phone"
                  placeholder="请输入手机号"
                  clearable
                  @blur="validatePhone"
                  :class="{ 'is-error': phoneError }"
                />
                <div v-if="phoneError" class="error-tip">{{ phoneError }}</div>
              </el-form-item>
            </el-col>
          </el-row>
        </el-card>

        <!-- 活动选择 -->
        <el-card class="form-section" shadow="never">
          <div slot="header">
            <i class="el-icon-tickets"></i>
            <span>活动选择</span>
          </div>

          <el-form-item label="选择活动" required>
            <el-select
              v-model="form.activity"
              placeholder="请选择要参与的活动"
              style="width: 100%"
            >
              <el-option
                v-for="activity in activities"
                :key="activity.value"
                :label="activity.label"
                :value="activity.value"
              />
            </el-select>
          </el-form-item>

          <el-form-item label="参与人数" required>
            <el-input-number
              v-model="form.participants"
              :min="participantRange.min"
              :max="participantRange.max"
              :step="1"
              controls-position="right"
            />
            <span class="form-tip">
              最多可带 {{ participantRange.max - 1 }} 位同行者
            </span>
          </el-form-item>

          <!-- 计算属性显示 -->
          <div class="fee-summary" v-if="form.activity">
            <div class="fee-item">
              <span>活动名称：</span>
              <strong>{{ selectedActivity.label }}</strong>
            </div>
            <div class="fee-item">
              <span>单人费用：</span>
              <strong>¥{{ selectedActivity.fee }}</strong>
            </div>
            <div class="fee-item">
              <span>参与人数：</span>
              <strong>{{ form.participants }}</strong>
            </div>
            <div class="fee-item total">
              <span>总费用：</span>
              <strong class="total-amount">¥{{ totalFee }}</strong>
            </div>
          </div>
        </el-card>

        <!-- 其他信息 -->
        <el-card class="form-section" shadow="never">
          <div slot="header">
            <i class="el-icon-edit"></i>
            <span>其他信息</span>
          </div>

          <el-form-item label="留言">
            <el-input
              v-model="form.message"
              type="textarea"
              :rows="4"
              placeholder="有什么特殊要求或留言吗？"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
        </el-card>

        <!-- 操作按钮 -->
        <div class="form-actions">
          <el-button
            type="primary"
            :disabled="!isFormValid"
            @click="submitForm"
            size="large"
          >
            提交报名
          </el-button>
          <el-button @click="resetForm" size="large">
            重置表单
          </el-button>
        </div>
      </el-form>
    </div>


    <!-- Vue特性展示区域 -->
    <div class="vue-features-section">
      <h2>🔧活动报名信息</h2>

      <el-row :gutter="20">
        <el-col :span="24">
          <el-card class="feature-card registration-summary-card" shadow="hover">
            <div slot="header" class="summary-header">
              <div class="header-icon">
                <i class="el-icon-document-checked"></i>
              </div>
              <div class="header-content">
                <h3>🎫 活动报名提交信息</h3>
                <p>实时显示您的报名状态和详细信息</p>
              </div>
            </div>

            <div class="feature-demo summary-content">
              <!-- 提交状态卡片 -->
              <div class="summary-card status-card">
                <div class="card-icon">
                  <i class="el-icon-success"></i>
                </div>
                <div class="card-content">
                  <h4 class="card-title">提交状态</h4>
                  <div class="status-display">
                    <el-tag :type="registrationSummary.submissionStatus === '已提交' ? 'success' : 'info'" size="medium" class="status-badge">
                      {{ registrationSummary.submissionStatus }}
                    </el-tag>
                    <p v-if="registrationSummary.submissionTime" class="status-time">
                      📅 {{ registrationSummary.submissionTime }}
                    </p>
                  </div>
                </div>
              </div>

              <!-- 报名人信息卡片 -->
              <div class="summary-card info-card" v-if="registrationSummary.participantInfo">
                <div class="card-icon">
                  <i class="el-icon-user"></i>
                </div>
                <div class="card-content">
                  <h4 class="card-title">报名人信息</h4>
                  <div class="info-grid">
                    <div class="info-row">
                      <span class="info-label">👤 姓名</span>
                      <span class="info-value">{{ registrationSummary.participantInfo.name }}</span>
                    </div>
                    <div class="info-row">
                      <span class="info-label">🎓 学号</span>
                      <span class="info-value">{{ registrationSummary.participantInfo.studentId }}</span>
                    </div>
                    <div class="info-row">
                      <span class="info-label">📧 邮箱</span>
                      <span class="info-value">{{ registrationSummary.participantInfo.email }}</span>
                    </div>
                    <div class="info-row">
                      <span class="info-label">📱 电话</span>
                      <span class="info-value">{{ registrationSummary.participantInfo.phone }}</span>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 活动信息卡片 -->
              <div class="summary-card activity-card" v-if="registrationSummary.activityInfo">
                <div class="card-icon">
                  <i class="el-icon-tickets"></i>
                </div>
                <div class="card-content">
                  <h4 class="card-title">活动信息</h4>
                  <div class="info-grid">
                    <div class="info-row">
                      <span class="info-label">🎯 活动名称</span>
                      <span class="info-value">{{ registrationSummary.activityInfo.name }}</span>
                    </div>
                    <div class="info-row">
                      <span class="info-label">👥 参与人数</span>
                      <span class="info-value">{{ registrationSummary.activityInfo.participants }}人</span>
                    </div>
                    <div class="info-row">
                      <span class="info-label">💰 总费用</span>
                      <span class="info-value cost">¥{{ registrationSummary.activityInfo.totalFee }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

    </div>
  </div>
</template>

<style scoped>
.activity-content {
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

.activity-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(380px, 1fr));
  gap: 24px;
  margin-bottom: 40px;
}

.activity-card {
  background: white;
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid #ebeef5;
}

.activity-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.12);
  border-color: #c0c4cc;
}

.activity-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.activity-icon {
  font-size: 40px;
}

.activity-date {
  background: #f0f9ff;
  color: #409eff;
  padding: 6px 14px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
}

.activity-info h3 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 20px;
  font-weight: 600;
}

.activity-info p {
  margin: 0 0 8px 0;
  color: #606266;
  line-height: 1.6;
  font-size: 14px;
}

.activity-location {
  color: #7f8c8d !important;
  font-size: 14px !important;
  font-weight: bold;
}

.activity-notice {
  background: white;
  border-radius: 16px;
  padding: 30px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid #ebeef5;
  margin-bottom: 30px;
}

.activity-notice h2 {
  color: #303133;
  margin: 0 0 20px 0;
  font-size: 22px;
  font-weight: 600;
}

.activity-notice ul {
  text-align: left;
  max-width: 600px;
  margin: 0 auto;
  padding-left: 20px;
}

.activity-notice li {
  margin-bottom: 12px;
  color: #606266;
  line-height: 1.8;
  font-size: 15px;
}

.registration-form {
  background: white;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid #ebeef5;
  padding: 30px;
}

.form-section {
  margin-bottom: 20px;
  border-radius: 8px;
}

.form-section .el-card__header {
  background: linear-gradient(135deg, #f8fafc 0%, #ffffff 100%);
  border-bottom: 1px solid #e2e8f0;
  padding: 20px;
  font-weight: 600;
  color: #409eff;
}

.fee-summary {
  background: #f0f9ff;
  border: 1px solid #bae6fd;
  border-radius: 8px;
  padding: 20px;
  margin-top: 20px;
}

.fee-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 14px;
}

.fee-item.total {
  border-top: 1px solid #bae6fd;
  padding-top: 12px;
  margin-top: 12px;
  font-size: 16px;
  font-weight: bold;
}

.total-amount {
  color: #f56c6c;
  font-size: 18px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-left: 10px;
}

.form-actions {
  text-align: center;
  padding: 30px 0;
  border-top: 1px solid #e2e8f0;
}

.form-actions .el-button {
  margin: 0 10px;
  min-width: 120px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .activity-content {
    padding: 15px;
    max-width: 100%;
  }

  .el-form-item {
    margin-bottom: 20px;
  }

  .fee-item {
    flex-direction: column;
    align-items: flex-start;
    gap: 4px;
  }

  .form-actions .el-button {
    display: block;
    width: 100%;
    margin: 10px 0;
  }
}

/* Vue特性展示区域样式 */
.vue-features-section {
  margin-top: 50px;
  padding: 30px;
  background: linear-gradient(135deg, #f8fafc 0%, #ffffff 100%);
  border-radius: 12px;
  border: 1px solid #e2e8f0;
}

.vue-features-section h2 {
  color: #409eff;
  text-align: center;
  margin-bottom: 30px;
  font-size: 24px;
}

.feature-card {
  height: 100%;
}

.feature-card .el-card__header {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  text-align: center;
}

.feature-demo {
  padding: 10px 0;
}

.demo-item {
  margin-bottom: 15px;
}

.demo-item h4 {
  margin: 0 0 8px 0;
  color: #409eff;
  font-size: 14px;
  font-weight: 600;
}

.input-logs {
  background: #f8f9fa;
  border-radius: 6px;
  padding: 12px;
  min-height: 100px;
}

.log-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  margin-bottom: 6px;
  background: white;
  border-radius: 4px;
  border-left: 3px solid #409eff;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}

.log-item:last-child {
  margin-bottom: 0;
}

.field-name {
  font-weight: 600;
  color: #409eff;
  font-size: 14px;
}

.field-value {
  color: #666;
  font-size: 14px;
}

.no-data {
  text-align: center;
  color: #999;
  font-style: italic;
  padding: 20px;
}

.demo-tip {
  margin-top: 15px;
}

/* 报名表单切换按钮 */
.registration-toggle {
  text-align: center;
  margin: 40px 0;
}

.toggle-btn {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  border: none;
  border-radius: 25px;
  padding: 12px 30px;
  font-size: 16px;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(64, 158, 255, 0.3);
}

.toggle-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(64, 158, 255, 0.4);
}

.toggle-btn i {
  margin-right: 8px;
  transition: transform 0.3s ease;
}

.toggle-btn:hover i {
  transform: scale(1.1);
}

/* 报名表单动画 */
.registration-form {
  transition: all 0.4s cubic-bezier(0.175, 0.885, 0.32, 1.275);
  transform-origin: top center;
}

.registration-form[v-show="false"] {
  opacity: 0;
  transform: scaleY(0.8) translateY(-20px);
}

.registration-form[v-show="true"] {
  opacity: 1;
  transform: scaleY(1) translateY(0);
}

/* 报名信息汇总卡片样式 */
.registration-summary-card {
  border: 2px solid rgba(64, 158, 255, 0.1);
  background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
}

.summary-header {
  background: linear-gradient(135deg, #409eff 0%, #722ed1 100%);
  color: white;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px;
}

.header-icon {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}

.header-content h3 {
  margin: 0 0 4px 0;
  font-size: 16px;
  font-weight: 600;
}

.header-content p {
  margin: 0;
  font-size: 12px;
  opacity: 0.9;
}

.summary-content {
  padding: 20px;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

/* 汇总卡片通用样式 */
.summary-card {
  background: white;
  border-radius: 16px;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0,0,0,0.08);
  border: 1px solid #e2e8f0;
  display: flex;
  align-items: flex-start;
  gap: 16px;
  transition: all 0.3s ease;
}

.summary-card:hover {
  box-shadow: 0 8px 25px rgba(0,0,0,0.12);
  transform: translateY(-2px);
}

.card-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.status-card .card-icon {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  color: white;
}

.info-card .card-icon {
  background: linear-gradient(135deg, #fa8c16 0%, #ffb366 100%);
  color: white;
}

.activity-card .card-icon {
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  color: white;
}

.card-content {
  flex: 1;
}

.card-title {
  margin: 0 0 12px 0;
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
}

/* 状态显示 */
.status-display {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.status-badge {
  align-self: flex-start;
}

.status-time {
  font-size: 14px;
  color: #7f8c8d;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 6px;
}


/* 信息网格 */
.info-grid {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: #f8fafc;
  border-radius: 8px;
  border-left: 3px solid #409eff;
}

.info-label {
  font-weight: 500;
  color: #7f8c8d;
  font-size: 14px;
}

.info-value {
  font-weight: 600;
  color: #2c3e50;
  font-size: 14px;
}

.info-value.cost {
  color: #ff7a45;
  font-size: 16px;
}

.status-tag {
  font-weight: 500;
}


/* 响应式设计 */
@media (max-width: 768px) {
  .summary-content {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .summary-card {
    padding: 16px;
  }

  .card-icon {
    width: 40px;
    height: 40px;
    font-size: 18px;
  }
}

/* 表单验证错误提示样式 */
.error-tip {
  color: #f56c6c;
  font-size: 12px;
  margin-top: 5px;
  line-height: 1.5;
}

.is-error {
  border-color: #f56c6c !important;
}

.is-error:focus {
  border-color: #f56c6c !important;
}
</style>