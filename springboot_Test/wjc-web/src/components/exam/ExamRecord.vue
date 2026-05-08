<script>
  export default {
    name: "ExamRecordPage",
    data() {
      return {
        tableData:[],
        pageSize: 10,
        pageNum: 1,
        total: 0,
        userId: '',
        userName: '',
        examId: '',
        examName:'',
        status: '',
        statusOptions: [
          {value: 'IN_PROGRESS', label: '进行中'},
          {value: 'SUBMITTED', label: '已提交'}
        ],
        detailDialogVisible: false,
        currentRecord: {},
        answerDetails: [],
        editDialogVisible: false,
        editingAnswers: []
      }
    },
    computed: {
      totalEditScore() {
        return this.editingAnswers.reduce((sum, answer) => {
          return sum + (parseFloat(answer.score) || 0)
        }, 0)
      }
    },
    methods: {
      handleSizeChange(val) {
        this.pageNum = 1;
        this.pageSize = val;
        this.loadPost();
      },
      handleCurrentChange(val) {
        this.pageNum = val;
        this.loadPost();
      },
      resetParam(){
        this.userId = '';
        this.examId = '';
        this.status = '';
        this.loadPost();
      },
      loadPost(){
        console.log('开始加载考试记录数据...')
        const requestData = {
          pageSize: this.pageSize,
          pageNum: this.pageNum,
          param: {
            userId: this.userId,
            examId: this.examId,
            status: this.status
          }
        }
        console.log('发送请求数据:', requestData)

        this.$axios.post(this.$httpUrl+"/examRecord/listpageC1", requestData)
          .then(res => {
            console.log('收到响应:', res)
            return res.data
          })
          .then(res => {
            console.log('解析后的响应数据:', res)
            if (res.code == 200){
              console.log('设置表格数据:', res.data, '总条数:', res.total)
              this.tableData = res.data;
              this.total = res.total;
            } else {
              console.error('获取数据失败:', res)
              this.$message.error('获取数据失败: ' + (res.msg || '未知错误'));
            }
          })
          .catch(error => {
            console.error('网络请求失败:', error)
            this.$message.error('网络请求失败，请检查网络连接')
          })
      },
      deleteRecord(row) {
        this.$confirm('确定要删除这条考试记录吗？删除后无法恢复！', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$axios.get(this.$httpUrl + `/examRecord/del?id=${row.id}`)
            .then(res => {
              if (res.data.code === 200) {
                this.$message.success('删除成功')
                this.loadPost()
              } else {
                this.$message.error(res.data.msg || '删除失败')
              }
            })
            .catch(error => {
              console.error('删除失败:', error)
              this.$message.error('删除失败')
            })
        }).catch(() => {
          // 用户取消删除
        })
      },
      batchDelete() {
        this.$confirm('确定要删除所有已提交的考试记录吗？此操作不可恢复！', '批量删除', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          const deletePromises = this.tableData
            .filter(record => record.status === 'SUBMITTED')
            .map(record => this.$axios.get(this.$httpUrl + `/examRecord/del?id=${record.id}`))
          
          Promise.all(deletePromises)
            .then(() => {
              this.$message.success('批量删除成功')
              this.loadPost()
            })
            .catch(error => {
              console.error('批量删除失败:', error)
              this.$message.error('批量删除失败')
            })
        }).catch(() => {
          // 用户取消
        })
      },
      viewDetail(row) {
        this.currentRecord = row
        
        // 获取答题详情
        this.$axios.get(this.$httpUrl + `/examRecord/detail?recordId=${row.id}`)
          .then(res => {
            if (res.data.code === 200) {
              this.answerDetails = res.data.data.answers || []
              this.detailDialogVisible = true
            } else {
              this.$message.error('获取详情失败')
            }
          })
          .catch(error => {
            console.error('获取详情失败:', error)
            this.$message.error('获取详情失败')
          })
      },
      editScore(row) {
        this.currentRecord = row
        
        // 获取答题详情用于编辑
        this.$axios.get(this.$httpUrl + `/examRecord/detail?recordId=${row.id}`)
          .then(res => {
            if (res.data.code === 200) {
              // 深拷贝答题详情，用于编辑
              this.editingAnswers = JSON.parse(JSON.stringify(res.data.data.answers || []))
              this.editDialogVisible = true
            } else {
              this.$message.error('获取详情失败')
            }
          })
          .catch(error => {
            console.error('获取详情失败:', error)
            this.$message.error('获取详情失败')
          })
      },
      saveScore() {
        // 验证分数
        for (let answer of this.editingAnswers) {
          const score = parseFloat(answer.score)
          const maxScore = parseFloat(answer.questionScore)
          
          if (isNaN(score) || score < 0) {
            this.$message.error('分数不能为负数')
            return
          }
          
          if (score > maxScore) {
            this.$message.error(`题目${answer.orderNum}的分数不能超过${maxScore}分`)
            return
          }
        }
        
        // 提交修改后的分数
        const updateData = {
          recordId: this.currentRecord.id,
          answers: this.editingAnswers.map(answer => ({
            id: answer.id,
            score: parseFloat(answer.score)
          }))
        }
        
        this.$axios.post(this.$httpUrl + '/examRecord/updateScore', updateData)
          .then(res => {
            if (res.data.code === 200) {
              this.$message.success('评分保存成功')
              this.editDialogVisible = false
              this.loadPost() // 刷新列表
            } else {
              this.$message.error(res.data.msg || '保存失败')
            }
          })
          .catch(error => {
            console.error('保存失败:', error)
            this.$message.error('保存失败')
          })
      },
      formatDate(dateStr) {
        if (!dateStr) return ''
        return new Date(dateStr).toLocaleString('zh-CN')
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
      getQuestionTypeTag(type) {
        const tags = {
          'SINGLE_CHOICE': '',
          'MULTIPLE_CHOICE': 'success',
          'TRUE_FALSE': 'warning',
          'FILL_BLANK': 'info',
          'SHORT_ANSWER': 'danger'
        }
        return tags[type] || ''
      },
      parseCheatingRecords(recordsStr) {
        if (!recordsStr) return []
        try {
          return JSON.parse(recordsStr)
        } catch (e) {
          console.error('解析作弊记录失败:', e)
          return []
        }
      }
    },
    mounted() {
      console.log('ExamRecord组件已挂载，加载数据')
      this.loadPost();
    },
    watch: {
      '$route'(to, from) {
        console.log('路由变化，从', from.path, '到', to.path, '重新加载数据')
        this.loadPost();
      }
    }
  }
</script>
<template>
  <div>
    <div style="margin-bottom: 20px">
      <h2>考试记录管理</h2>
      <p>查看和管理学生的考试记录</p>
    </div>
    
    <div style="margin-bottom: 8px">
      <el-input v-model="userId" placeholder="请输入学生ID" suffix-icon="el-icon-search" style="width: 150px"
        @keyup.enter.native="loadPost"></el-input>
      <el-input v-model="examId" placeholder="请输入考试ID" suffix-icon="el-icon-search" style="width: 150px; margin-left: 8px"
      @keyup.enter.native="loadPost"></el-input>
      <el-select v-model="status" placeholder="请选择状态" style="margin-left: 8px; width: 150px" clearable>
        <el-option
            v-for="item in statusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value">
        </el-option>
      </el-select>
      <el-button type="primary" style="margin-left: 8px" @click="loadPost">查询</el-button>
      <el-button type="success" @click="resetParam">重置</el-button>
      <el-button type="danger" style="margin-left: 8px" @click="batchDelete">批量删除已提交记录</el-button>
    </div>
    
    <el-table :data="tableData"
      :header-cell-style="{ background: '#f2f5f7',color:'#555555'}"
              border>
      <el-table-column prop="userNo" label="学号" width="120">
        <template slot-scope="scope">
          <span style="font-weight: 500; color: #606266">{{ scope.row.userNo || '未知' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="userName" label="学生姓名" width="120">
        <template slot-scope="scope">
          <span style="font-weight: 500; color: #303133">{{ scope.row.userName || '未知' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="examId" label="考试ID" width="80">
      </el-table-column>
      <el-table-column prop="examTitle" label="考试名称" width="200">
        <template slot-scope="scope">
          <span style="font-weight: 500; color: #409EFF">{{ scope.row.examTitle || '未知' }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="totalScore" label="得分" width="80">
        <template slot-scope="scope">
          <span style="font-weight: bold; color: #67C23A">{{ scope.row.totalScore || 0 }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="startTime" label="开始时间" width="180">
        <template slot-scope="scope">
          {{ formatDate(scope.row.startTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="endTime" label="提交时间" width="180">
        <template slot-scope="scope">
          {{ formatDate(scope.row.endTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag
              :type="scope.row.status === 'SUBMITTED' ? 'success' : 'warning'"
              disable-transitions>
            {{ scope.row.status === 'IN_PROGRESS' ? '进行中' : '已提交' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="cheatingCount" label="作弊次数" width="100">
        <template slot-scope="scope">
          <el-tag
              :type="scope.row.cheatingCount > 0 ? 'danger' : 'success'"
              disable-transitions>
            {{ scope.row.cheatingCount || 0 }} 次
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180">
        <template slot-scope="scope">
          {{ formatDate(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作" >
        <template slot-scope="scope">
          <el-button type="primary" size="mini" @click="viewDetail(scope.row)">查看详情</el-button>
          <el-button type="warning" size="mini" @click="editScore(scope.row)" v-if="scope.row.status === 'SUBMITTED'">评分</el-button>
          <el-button type="danger" size="mini" @click="deleteRecord(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pageNum"
        :page-sizes="[5, 10, 15, 20, 50]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
    </el-pagination>

    <!-- 详情对话框 -->
    <el-dialog :title="'考试记录详情 - ID: ' + currentRecord.id" :visible.sync="detailDialogVisible" width="80%">
      <div v-if="currentRecord">
        <div class="record-summary">
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="summary-item">
                <div class="summary-label">学号</div>
                <div class="summary-value">{{ currentRecord.userNo || '未知' }}</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-item">
                <div class="summary-label">学生姓名</div>
                <div class="summary-value">{{ currentRecord.userName || '未知' }}</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-item">
                <div class="summary-label">考试ID</div>
                <div class="summary-value">{{ currentRecord.examId }}</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-item">
                <div class="summary-label">考试名称</div>
                <div class="summary-value">{{ currentRecord.examTitle || '未知' }}</div>
              </div>
            </el-col>
          </el-row>
          <el-row :gutter="20" style="margin-top: 20px">
            <el-col :span="12">
              <div class="summary-item">
                <div class="summary-label">得分</div>
                <div class="summary-value" style="color: #67C23A">{{ currentRecord.totalScore }}</div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="summary-item">
                <div class="summary-label">作弊次数</div>
                <div class="summary-value" :style="{color: currentRecord.cheatingCount > 0 ? '#F56C6C' : '#67C23A'}">
                  {{ currentRecord.cheatingCount || 0 }} 次
                </div>
              </div>
            </el-col>
          </el-row>
          <el-row :gutter="20" style="margin-top: 20px">
            <el-col :span="12">
              <div class="summary-item">
                <div class="summary-label">开始时间</div>
                <div class="summary-value" style="font-size: 16px">{{ formatDate(currentRecord.startTime) }}</div>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="summary-item">
                <div class="summary-label">提交时间</div>
                <div class="summary-value" style="font-size: 16px">{{ formatDate(currentRecord.endTime) }}</div>
              </div>
            </el-col>
          </el-row>
        </div>

        <!-- 作弊记录详情 -->
        <div v-if="currentRecord.cheatingCount > 0" class="cheating-details" style="margin-top: 20px">
          <h3 style="color: #F56C6C">
            <i class="el-icon-warning"></i> 作弊行为记录
          </h3>
          <el-alert
            :title="'该学生在考试过程中共有 ' + currentRecord.cheatingCount + ' 次异常行为'"
            type="warning"
            :closable="false"
            show-icon
            style="margin-bottom: 15px">
          </el-alert>
          <el-table :data="parseCheatingRecords(currentRecord.cheatingRecords)" style="width: 100%" border>
            <el-table-column type="index" label="序号" width="60" align="center"></el-table-column>
            <el-table-column prop="time" label="时间" width="200"></el-table-column>
            <el-table-column prop="reason" label="异常行为" min-width="300">
              <template slot-scope="scope">
                <el-tag type="danger" size="small">{{ scope.row.reason }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="count" label="累计次数" width="100" align="center">
              <template slot-scope="scope">
                <span style="font-weight: bold; color: #F56C6C">{{ scope.row.count }}</span>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="answer-details" style="margin-top: 20px">
          <h3>答题详情</h3>
          <el-table :data="answerDetails" style="width: 100%">
            <el-table-column prop="orderNum" label="题号" width="80"></el-table-column>
            <el-table-column prop="questionContent" label="题目内容" min-width="300"></el-table-column>
            <el-table-column prop="userAnswer" label="学生答案" width="150">
              <template slot-scope="scope">
                {{ scope.row.userAnswer || '未作答' }}
              </template>
            </el-table-column>
            <el-table-column prop="correctAnswer" label="正确答案" width="150"></el-table-column>
            <el-table-column prop="score" label="得分" width="80">
              <template slot-scope="scope">
                <span :style="{color: scope.row.score > 0 ? '#67C23A' : '#F56C6C', fontWeight: 'bold'}">
                  {{ scope.row.score }}
                </span>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-dialog>

    <!-- 评分对话框 -->
    <el-dialog title="试卷评分" :visible.sync="editDialogVisible" width="90%" top="5vh">
      <div v-if="currentRecord">
        <div class="edit-summary">
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="info-item">
                <span class="info-label">学号：</span>
                <span class="info-value">{{ currentRecord.userNo || '未知' }}</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="info-item">
                <span class="info-label">学生：</span>
                <span class="info-value">{{ currentRecord.userName || '未知' }}</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="info-item">
                <span class="info-label">考试：</span>
                <span class="info-value">{{ currentRecord.examTitle || '未知' }}</span>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="info-item">
                <span class="info-label">原始得分：</span>
                <span class="info-value" style="color: #E6A23C">{{ currentRecord.totalScore }}</span>
              </div>
            </el-col>
          </el-row>
          <el-row :gutter="20" style="margin-top: 15px">
            <el-col :span="24">
              <div class="info-item" style="text-align: center">
                <span class="info-label">修改后得分：</span>
                <span class="info-value" style="color: #67C23A; font-size: 24px">{{ totalEditScore }}</span>
              </div>
            </el-col>
          </el-row>
        </div>

        <div class="edit-table">
          <el-table :data="editingAnswers" border style="width: 100%">
            <el-table-column prop="orderNum" label="题号" width="70" align="center"></el-table-column>
            <el-table-column prop="questionType" label="题型" width="100" align="center">
              <template slot-scope="scope">
                <el-tag size="small" :type="getQuestionTypeTag(scope.row.questionType)">
                  {{ getQuestionTypeText(scope.row.questionType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="questionContent" label="题目内容" min-width="250">
              <template slot-scope="scope">
                <div class="question-content">{{ scope.row.questionContent }}</div>
              </template>
            </el-table-column>
            <el-table-column prop="userAnswer" label="学生答案" width="200">
              <template slot-scope="scope">
                <div class="user-answer">{{ scope.row.userAnswer || '未作答' }}</div>
              </template>
            </el-table-column>
            <el-table-column prop="correctAnswer" label="参考答案" width="200">
              <template slot-scope="scope">
                <div class="correct-answer">{{ scope.row.correctAnswer }}</div>
              </template>
            </el-table-column>
            <el-table-column label="分数" width="150" align="center">
              <template slot-scope="scope">
                <el-input-number 
                  v-model="scope.row.score" 
                  :min="0" 
                  :max="scope.row.questionScore"
                  :precision="1"
                  :step="0.5"
                  size="small"
                  style="width: 120px">
                </el-input-number>
                <div style="font-size: 12px; color: #909399; margin-top: 5px">
                  满分: {{ scope.row.questionScore }}
                </div>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <div class="edit-footer">
          <el-alert
            title="提示：修改分数后，系统会自动重新计算总分"
            type="info"
            :closable="false"
            show-icon>
          </el-alert>
        </div>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="saveScore">保存评分</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<style scoped>
.record-summary {
  background: #f8f9fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.summary-item {
  text-align: center;
}

.summary-label {
  color: #666;
  font-size: 14px;
  margin-bottom: 8px;
}

.summary-value {
  font-size: 20px;
  font-weight: bold;
  color: #409EFF;
}

.answer-details h3 {
  margin-bottom: 15px;
  color: #303133;
}

/* 评分对话框样式 */
.edit-summary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.info-item {
  color: white;
  text-align: center;
}

.info-label {
  font-size: 14px;
  opacity: 0.9;
}

.info-value {
  font-size: 20px;
  font-weight: bold;
  margin-left: 5px;
}

.edit-table {
  margin-bottom: 20px;
}

.question-content {
  line-height: 1.6;
  word-break: break-word;
}

.user-answer {
  color: #409EFF;
  font-weight: 500;
  line-height: 1.6;
  word-break: break-word;
}

.correct-answer {
  color: #67C23A;
  font-weight: 500;
  line-height: 1.6;
  word-break: break-word;
}

.edit-footer {
  margin-top: 20px;
}

.dialog-footer {
  text-align: center;
}

/* 作弊记录样式 */
.cheating-details {
  background: #fef0f0;
  padding: 20px;
  border-radius: 8px;
  border: 2px solid #f56c6c;
}

.cheating-details h3 {
  margin-bottom: 15px;
  font-size: 18px;
}
</style>














