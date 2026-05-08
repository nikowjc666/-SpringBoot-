<template>
  <div class="question-bank">
    <div class="header">
      <h1>题库管理</h1>
      <p>管理题目库，为考试选择题目</p>
    </div>

    <!-- 筛选和搜索 -->
    <el-card class="filter-card">
      <el-row :gutter="20">
        <el-col :span="4">
          <el-select v-model="filter.type" placeholder="题目类型" clearable>
            <el-option label="单选题" value="SINGLE_CHOICE"></el-option>
            <el-option label="多选题" value="MULTIPLE_CHOICE"></el-option>
            <el-option label="判断题" value="TRUE_FALSE"></el-option>
            <el-option label="填空题" value="FILL_BLANK"></el-option>
            <el-option label="简答题" value="SHORT_ANSWER"></el-option>
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-input
            v-model="filter.content"
            placeholder="搜索题目内容"
            clearable
          ></el-input>
        </el-col>
        <el-col :span="4">
          <el-button type="primary" @click="loadQuestions">搜索</el-button>
        </el-col>
        <el-col :span="4">
          <el-button type="success" @click="showAddDialog">添加题目</el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 题目列表 -->
    <el-card class="question-list">
      <div slot="header" class="clearfix">
        <span>题目列表</span>
      </div>

      <el-table
        :data="questions"
        style="width: 100%"
        v-loading="loading"
        element-loading-text="加载中..."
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

        <el-table-column prop="createTime" label="创建时间" width="180">
          <template slot-scope="scope">
            {{ formatDate(scope.row.createTime) }}
          </template>
        </el-table-column>

        <el-table-column label="操作" width="200" fixed="right">
          <template slot-scope="scope">
            <el-button
              type="primary"
              size="mini"
              @click="editQuestion(scope.row)"
            >
              编辑
            </el-button>
            <el-button
              type="danger"
              size="mini"
              @click="deleteQuestion(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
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

    <!-- 添加/编辑题目对话框 -->
    <el-dialog
      :title="dialogTitle"
      :visible.sync="dialogVisible"
      width="80%"
      :close-on-click-modal="false"
    >
      <el-form
        :model="questionForm"
        :rules="rules"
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
      </el-form>

      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitQuestion">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'QuestionBank',
  data() {
    return {
      loading: false,
      questions: [],
      currentPage: 1,
      pageSize: 10,
      total: 0,
      filter: {
        type: '',
        content: ''
      },
      dialogVisible: false,
      dialogTitle: '添加题目',
      isEdit: false,
      questionForm: {
        id: null,
        type: 'SINGLE_CHOICE',
        content: '',
        options: '',
        answer: '',
        score: 5
      },
      questionOptions: [
        { key: 'A', value: '' },
        { key: 'B', value: '' },
        { key: 'C', value: '' },
        { key: 'D', value: '' }
      ],
      rules: {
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
      }
    }
  },
  computed: {
    isChoiceQuestion() {
      return ['SINGLE_CHOICE', 'MULTIPLE_CHOICE'].includes(this.questionForm.type)
    }
  },
  mounted() {
    this.loadQuestions()
  },
  methods: {
    loadQuestions() {
      this.loading = true

      const params = {
        pageNum: this.currentPage,
        pageSize: this.pageSize,
        param: this.filter
      }

      this.$axios.post(this.$httpUrl + '/question/listQuestionBank', params)
        .then(res => {
          if (res.data.code === 200) {
            this.questions = res.data.data || []
            this.total = res.data.total || 0
          } else {
            this.$message.error(res.data.msg || '加载题库失败')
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
    handlePageChange(page) {
      this.currentPage = page
      this.loadQuestions()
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
    getTypeText(type) {
      const texts = {
        'SINGLE_CHOICE': '单选',
        'MULTIPLE_CHOICE': '多选',
        'TRUE_FALSE': '判断',
        'FILL_BLANK': '填空',
        'SHORT_ANSWER': '简答'
      }
      return texts[type] || type
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      return new Date(dateStr).toLocaleString('zh-CN')
    },
    showAddDialog() {
      this.dialogTitle = '添加题目'
      this.isEdit = false
      this.resetForm()
      this.dialogVisible = true
    },
    editQuestion(question) {
      this.dialogTitle = '编辑题目'
      this.isEdit = true
      this.questionForm = { ...question }

      // 解析选项
      if (question.options) {
        try {
          this.questionOptions = JSON.parse(question.options)
        } catch {
          this.questionOptions = [
            { key: 'A', value: '' },
            { key: 'B', value: '' },
            { key: 'C', value: '' },
            { key: 'D', value: '' }
          ]
        }
      }

      // 处理答案格式（多选题答案转换为数组）
      if (question.type === 'MULTIPLE_CHOICE' && typeof question.answer === 'string') {
        this.questionForm.answer = question.answer.split(',').filter(item => item.trim())
      }

      this.dialogVisible = true
    },
    deleteQuestion(question) {
      this.$confirm(`确定要删除题目"${question.content.substring(0, 20)}..."吗？`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$axios.get(this.$httpUrl + `/question/del?id=${question.id}`)
          .then(res => {
            if (res.data.code === 200) {
              this.$message.success('删除成功')
              this.loadQuestions()
            } else {
              this.$message.error(res.data.msg || '删除失败')
            }
          })
          .catch(error => {
            this.$message.error('网络错误，请稍后重试')
            console.error(error)
          })
      })
    },
    handleTypeChange() {
      // 重置选项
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
    resetForm() {
      this.questionForm = {
        id: null,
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

          const apiUrl = this.isEdit ? '/question/update' : '/question/saveToBank'
          const method = this.isEdit ? 'post' : 'post'

          // 创建提交数据副本，避免修改原数据
          const submitData = { ...this.questionForm }

          // 确保exam_id字段有值（题库题目使用特殊值-1）
          if (!submitData.examId) {
            submitData.examId = -1
          }

          this.$axios[method](this.$httpUrl + apiUrl, submitData)
            .then(res => {
              if (res.data.code === 200) {
                this.$message.success(this.isEdit ? '修改成功' : '添加成功')
                this.dialogVisible = false
                this.loadQuestions()
              } else {
                this.$message.error(res.data.msg || (this.isEdit ? '修改失败' : '添加失败'))
              }
            })
            .catch(error => {
              this.$message.error('网络错误，请稍后重试')
              console.error(error)
            })
        }
      })
    }
  }
}
</script>

<style scoped>
.question-bank {
  padding: 20px;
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

.filter-card, .question-list {
  margin-bottom: 20px;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.question-content {
  max-width: 400px;
  word-break: break-word;
}

.pagination {
  text-align: center;
  margin-top: 20px;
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
</style>
