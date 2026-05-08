<template>
  <el-dialog
    title="分配学生"
    :visible.sync="dialogVisible"
    width="60%"
    :close-on-click-modal="false"
    @close="handleClose"
  >
    <div class="assign-container">
      <div class="info-section">
        <h3>考试信息</h3>
        <p><strong>考试名称：</strong>{{ examInfo.title }}</p>
        <p><strong>考试描述：</strong>{{ examInfo.description }}</p>
        <p><strong>考试状态：</strong>
          <el-tag :type="getStatusType(examInfo.status)">
            {{ getStatusText(examInfo.status) }}
          </el-tag>
        </p>
      </div>

      <el-divider></el-divider>

      <div class="transfer-section">
        <h3>选择学生</h3>
        <el-transfer
          v-model="selectedStudents"
          :data="allStudents"
          :titles="['未分配学生', '已分配学生']"
          :button-texts="['移除', '添加']"
          :format="{
            noChecked: '${total}',
            hasChecked: '${checked}/${total}'
          }"
          filterable
          filter-placeholder="搜索学生"
          style="text-align: left; display: inline-block"
        >
          <template slot-scope="{ option }">
            <div>
              <span style="font-weight: 500; color: #303133;">{{ option.name || option.label }}</span>
              <span style="color: #909399; font-size: 13px; margin-left: 10px;">
                ({{ option.no }})
              </span>
            </div>
          </template>
        </el-transfer>
      </div>

      <div class="stats-section">
        <el-alert
          :title="`已选择 ${selectedStudents.length} 名学生`"
          type="info"
          :closable="false"
          show-icon
        >
        </el-alert>
      </div>
    </div>

    <div slot="footer" class="dialog-footer">
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleConfirm" :loading="loading">
        确定分配
      </el-button>
    </div>
  </el-dialog>
</template>

<script>
export default {
  name: 'ExamAssignStudents',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    examInfo: {
      type: Object,
      default: () => ({})
    }
  },
  data() {
    return {
      dialogVisible: false,
      allStudents: [],
      selectedStudents: [],
      loading: false
    }
  },
  watch: {
    visible(val) {
      this.dialogVisible = val
      if (val) {
        this.loadData()
      }
    }
  },
  methods: {
    async loadData() {
      await this.loadAllStudents()
      await this.loadAssignedStudents()
    },
    loadAllStudents() {
      console.log('加载所有学生列表')
      
      this.$axios.get(this.$httpUrl + '/examStudent/getAllStudents')
        .then(res => {
          console.log('获取所有学生响应:', res.data)
          if (res.data.code === 200) {
            this.allStudents = (res.data.data || []).map(student => {
              console.log('原始学生数据:', student)
              const studentData = {
                key: student.id,
                label: student.name ? `${student.name} (${student.no})` : student.label || student.no || '未知学生',
                no: student.no,
                name: student.name
              }
              console.log('转换后的学生数据:', studentData)
              return studentData
            })
            console.log('所有学生列表:', this.allStudents)
          } else {
            this.$message.error(res.data.msg || '加载学生列表失败')
          }
        })
        .catch(error => {
          console.error('加载学生列表失败:', error)
          this.$message.error('网络错误，请稍后重试')
        })
    },
    loadAssignedStudents() {
      if (!this.examInfo.id) {
        console.log('考试ID为空，跳过加载已分配学生')
        return
      }

      console.log('加载已分配学生，examId:', this.examInfo.id)

      this.$axios.get(this.$httpUrl + '/examStudent/getAssignedStudents', {
        params: { examId: this.examInfo.id }
      })
        .then(res => {
          console.log('获取已分配学生响应:', res.data)
          if (res.data.code === 200) {
            // 后端返回的是学生ID数组 [32, 33, 34]
            this.selectedStudents = res.data.data || []
            console.log('已分配的学生ID列表:', this.selectedStudents)
          } else {
            this.$message.error(res.data.msg || '加载已分配学生失败')
          }
        })
        .catch(error => {
          console.error('加载已分配学生失败:', error)
          this.$message.error('网络错误，请稍后重试')
        })
    },
    handleConfirm() {
      if (this.selectedStudents.length === 0) {
        this.$confirm('未选择任何学生，确定要清空该考试的学生分配吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.submitAssignment()
        })
        return
      }

      this.submitAssignment()
    },
    submitAssignment() {
      this.loading = true

      const curUser = JSON.parse(sessionStorage.getItem("CurUser"))
      const params = {
        examId: this.examInfo.id,
        studentIds: this.selectedStudents,
        teacherId: curUser.id
      }

      console.log('提交分配学生请求，参数:', params)

      this.$axios.post(this.$httpUrl + '/examStudent/assignStudents', params)
        .then(res => {
          console.log('分配学生响应:', res.data)
          if (res.data.code === 200) {
            this.$message.success('分配学生成功')
            this.$emit('success')
            this.handleClose()
          } else {
            this.$message.error(res.data.msg || '分配学生失败')
          }
        })
        .catch(error => {
          console.error('分配学生失败:', error)
          this.$message.error('网络错误，请稍后重试')
        })
        .finally(() => {
          this.loading = false
        })
    },
    handleClose() {
      this.selectedStudents = []
      this.$emit('update:visible', false)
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
    }
  }
}
</script>

<style scoped>
.assign-container {
  padding: 5px;
}

.info-section {
  background: #f5f7fa;
  padding: 12px;
  border-radius: 4px;
  margin-bottom: 15px;
}

.info-section h3 {
  margin: 0 0 8px 0;
  color: #409EFF;
  font-size: 15px;
}

.info-section p {
  margin: 5px 0;
  line-height: 1.5;
  font-size: 14px;
}

.transfer-section {
  margin-bottom: 15px;
}

.transfer-section h3 {
  margin: 0 0 12px 0;
  color: #303133;
  font-size: 15px;
}

.stats-section {
  margin-top: 15px;
}

.dialog-footer {
  text-align: center;
}

::v-deep .el-transfer-panel {
  width: 45%;
}

::v-deep .el-transfer-panel__list {
  height: 250px;
}
</style>

