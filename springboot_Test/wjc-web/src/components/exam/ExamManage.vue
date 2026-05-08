<script>
  import ExamAssignStudents from './ExamAssignStudents.vue';

  export default {
    name: "ExamManagePage",
    components: {
      ExamAssignStudents
    },
    data() {
      return {
        tableData:[],
        pageSize: 10,
        pageNum: 1,
        total: 0,
        title: '',
        status: '',
        statusOptions: [
          {value: 'DRAFT', label: '草稿'},
          {value: 'PUBLISHED', label: '已发布'},
          {value: 'ENDED', label: '已结束'}
        ],
        centerDialogVisible: false,
        assignDialogVisible: false,
        currentExam: {},
        form: {
          id: '',
          title: '',
          description: '',
          creatorId: '',
          totalScore: 100,
          passScore: 60,
          timeLimit: 120,
          startTime: '',
          endTime: '',
          status: 'DRAFT'
        },
        rules: {
          title: [
            {required: true, message: '请输入考试标题', trigger: 'blur'},
            {min: 2, max: 200, message: '长度在2到200个字符', trigger: 'blur'}
          ],
          totalScore: [
            {required: true, message: '请输入总分', trigger: 'blur'},
            {type: 'number', min: 1, message: '总分必须大于0', trigger: 'blur'}
          ],
          passScore: [
            {required: true, message: '请输入及格分', trigger: 'blur'},
            {type: 'number', min: 0, message: '及格分不能小于0', trigger: 'blur'}
          ],
          timeLimit: [
            {required: true, message: '请输入考试时长', trigger: 'blur'},
            {type: 'number', min: 1, message: '考试时长必须大于0', trigger: 'blur'}
          ]
        },
        // 题目管理相关
        activeTab: 'basic',
        examQuestions: [],
        questionBankDialog: false,
        questionBank: [],
        questionBankLoading: false,
        questionBankPage: {
          current: 1,
          size: 10,
          total: 0
        },
        questionBankFilter: {
          type: '',
          content: ''
        },
        // 手动添加题目
        questionDialog: false,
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
        questionOptions: [
          { key: 'A', value: '' },
          { key: 'B', value: '' },
          { key: 'C', value: '' },
          { key: 'D', value: '' }
        ]
      }
    },
    methods: {
      resetForm(){
        this.$refs.form.resetFields();
      },
      assignStudents(row){
        this.currentExam = row;
        this.assignDialogVisible = true;
      },
      handleAssignSuccess(){
        this.$message.success('学生分配成功');
        this.assignDialogVisible = false;
        this.loadPost();
      },
      confirmDelete(id){
        this.$confirm('确定要删除这个考试吗？删除后无法恢复！', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.del(id);
        }).catch(() => {
          this.$message.info('已取消删除');
        });
      },
      add(){
        this.centerDialogVisible = true;
        try {
          let curUser = JSON.parse(sessionStorage.getItem("CurUser"));
          this.$nextTick(()=>{
            this.resetForm();
            if(curUser && curUser.id){
              this.form.creatorId = curUser.id;
            }
            this.form.status = 'DRAFT';
          })
        } catch(e) {
          console.error('获取用户信息失败:', e);
          this.$nextTick(()=>{
            this.resetForm();
            this.form.status = 'DRAFT';
          })
        }
      },
      mod(row){
        this.centerDialogVisible = true;
        this.activeTab = 'basic';
        this.$nextTick(()=>{
          this.form.id = row.id;
          this.form.title = row.title;
          this.form.description = row.description;
          this.form.creatorId = row.creatorId;
          this.form.totalScore = row.totalScore;
          this.form.passScore = row.passScore;
          this.form.timeLimit = row.timeLimit;
          this.form.startTime = row.startTime ? row.startTime.replace('T', ' ') : '';
          this.form.endTime = row.endTime ? row.endTime.replace('T', ' ') : '';
          this.form.status = row.status;
          // 加载考试题目
          this.loadExamQuestions(row.id);
        })
      },
      del(id){
        this.$axios.get(this.$httpUrl+"/exam/del?id="+id).then(res=>res.data).then(res=>{
          if (res.code==200){
            this.$message({
              message:'操作成功!!!',
              type:'success'
            })
            this.centerDialogVisible = false;
            this.loadPost();
          }else {
            this.$message({
              message:'操作失败',
              type:'error'
            })
          }
        }).catch(error => {
          console.error('删除失败:', error);
          this.$message({
            message:'操作失败',
            type:'error'
          });
        })
      },
      doMod(){
        this.$axios.post(this.$httpUrl+"/exam/update",this.form).then(res=>res.data).then(res=>{
          if (res.code==200){
            this.$message({
              message:'操作成功!!!',
              type:'success'
            })
            this.centerDialogVisible = false;
            this.loadPost();
            this.resetForm();
          }else {
            this.$message({
              message:'操作失败',
              type:'error'
            })
          }
        }).catch(error => {
          console.error('更新失败:', error);
          this.$message({
            message:'操作失败',
            type:'error'
          });
        })
      },
      doSave(){
        this.$axios.post(this.$httpUrl+"/exam/save",this.form).then(res=>res.data).then(res=>{
          if (res.code==200){
            this.$message({
              message:'操作成功!!!',
              type:'success'
            })
            this.centerDialogVisible = false;
            this.loadPost();
          }else {
            this.$message({
              message:'操作失败',
              type:'error'
            })
          }
        }).catch(error => {
          console.error('保存失败:', error);
          this.$message({
            message:'操作失败',
            type:'error'
          });
        })
      },
      save(){
        this.$refs.form.validate((valid) => {
          if(valid){
            if (this.form.id){
              this.doMod();
            }else {
              this.doSave();
            }
          }else {
            console.log('错误');
            return false;
          }
        })
      },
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
        this.title = '';
        this.status = '';
      },
      loadPost(){
        const param = {};
        if(this.title){
          param.title = this.title;
        }
        if(this.status){
          param.status = this.status;
        }
        
        this.$axios.post(this.$httpUrl+"/exam/listpageC1",{
          pageSize: this.pageSize,
          pageNum: this.pageNum,
          param: param
        }).then(res=>res.data).then(res=>{
          if (res.code==200){
            this.tableData = res.data;
            this.total = res.total;
          }else {
            this.$message({
              message:'获取数据失败',
              type:'error'
            });
          }
        }).catch(error => {
          console.error('请求失败:', error);
          this.$message({
            message:'获取数据失败',
            type:'error'
          });
        })
      },
      // 题目管理相关方法
      loadExamQuestions(examId) {
        return this.$axios.post(this.$httpUrl + '/question/listpageC1', {
          pageSize: 1000,
          pageNum: 1,
          param: { examId: examId }
        }).then(res => {
          if (res.data.code === 200) {
            this.examQuestions = res.data.data || [];
            this.updateExamTotalScore();
          }
        }).catch(error => {
          console.error('加载题目失败:', error);
        });
      },
      openQuestionBank() {
        this.questionBankDialog = true;
        this.loadQuestionBank();
      },
      loadQuestionBank() {
        this.questionBankLoading = true;
        const params = {
          pageNum: this.questionBankPage.current,
          pageSize: this.questionBankPage.size,
          param: this.questionBankFilter
        };

        this.$axios.post(this.$httpUrl + '/question/listQuestionBank', params)
          .then(res => {
            if (res.data.code === 200) {
              this.questionBank = res.data.data || [];
              this.questionBankPage.total = res.data.total || 0;
            } else {
              this.$message.error(res.data.msg || '加载题库失败');
            }
          })
          .finally(() => {
            this.questionBankLoading = false;
          });
      },
      selectQuestionFromBank(question) {
        const questionData = {
          questionId: question.id,
          examId: this.form.id,
          orderNum: this.examQuestions.length + 1
        };
        
        this.$axios.post(this.$httpUrl + '/question/addToExam', questionData)
          .then(res => {
            if (res.data.code === 200) {
              this.$message.success('题目添加成功');
              this.loadExamQuestions(this.form.id);
            } else {
              this.$message.error(res.data.msg || '添加题目失败');
            }
          })
          .catch(error => {
            console.error('添加题目失败:', error);
            this.$message.error('添加题目失败');
          });
      },
      removeExamQuestion(questionId) {
        this.$confirm('确定要删除这道题目吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$axios.get(this.$httpUrl + '/question/del?id=' + questionId)
            .then(res => {
              if (res.data.code === 200) {
                this.$message.success('删除成功');
                this.loadExamQuestions(this.form.id);
              } else {
                this.$message.error(res.data.msg || '删除失败');
              }
            })
            .catch(error => {
              console.error('删除失败:', error);
              this.$message.error('删除失败');
            });
        }).catch(() => {});
      },
      updateExamTotalScore() {
        const totalScore = this.examQuestions.reduce((sum, q) => sum + (q.score || 0), 0);
        this.form.totalScore = totalScore;
      },
      openAddQuestion() {
        this.resetQuestionForm();
        this.questionDialog = true;
      },
      resetQuestionForm() {
        this.questionForm = {
          type: 'SINGLE_CHOICE',
          content: '',
          options: '',
          answer: '',
          score: 5
        };
        this.questionOptions = [
          { key: 'A', value: '' },
          { key: 'B', value: '' },
          { key: 'C', value: '' },
          { key: 'D', value: '' }
        ];
      },
      handleTypeChange() {
        this.questionOptions = [
          { key: 'A', value: '' },
          { key: 'B', value: '' },
          { key: 'C', value: '' },
          { key: 'D', value: '' }
        ];
        this.questionForm.answer = '';
      },
      addOption() {
        const nextKey = String.fromCharCode(65 + this.questionOptions.length);
        this.questionOptions.push({ key: nextKey, value: '' });
      },
      removeOption(index) {
        this.questionOptions.splice(index, 1);
        this.questionOptions.forEach((option, i) => {
          option.key = String.fromCharCode(65 + i);
        });
      },
      submitQuestion() {
        this.$refs.questionForm.validate((valid) => {
          if (valid) {
            if (this.isChoiceQuestion) {
              const validOptions = this.questionOptions.filter(option => option.value && option.value.trim());
              if (validOptions.length < 2) {
                this.$message.error('选择题至少需要2个有效选项');
                return;
              }
              this.questionForm.options = JSON.stringify(this.questionOptions);
            }

            if (this.questionForm.type === 'MULTIPLE_CHOICE' && Array.isArray(this.questionForm.answer)) {
              this.questionForm.answer = this.questionForm.answer.join(',');
            }

            // 先保存到题库（不绑定考试）
            const bankQuestion = {
              examId: -1, // 题库题目标识
              type: this.questionForm.type,
              content: this.questionForm.content,
              options: this.questionForm.options,
              answer: this.questionForm.answer,
              score: this.questionForm.score
            };

            this.$axios.post(this.$httpUrl + '/question/save', bankQuestion)
              .then(res => {
                if (res.data.code === 200) {
                  const questionId = res.data.data.id;
                  // 然后将题目添加到当前考试
                  const questionData = {
                    questionId: questionId,
                    examId: this.form.id,
                    orderNum: this.examQuestions.length + 1
                  };
                  
                  return this.$axios.post(this.$httpUrl + '/question/addToExam', questionData);
                } else {
                  throw new Error(res.data.msg || '保存题目失败');
                }
              })
              .then(res => {
                if (res.data.code === 200) {
                  this.$message.success('题目添加成功');
                  this.questionDialog = false;
                  this.loadExamQuestions(this.form.id);
                  this.resetQuestionForm();
                } else {
                  this.$message.error(res.data.msg || '添加题目到考试失败');
                }
              })
              .catch(error => {
                console.error('添加题目失败:', error);
                this.$message.error(error.message || '添加题目失败');
              });
          }
        });
      },
      getTypeText(type) {
        const texts = {
          'SINGLE_CHOICE': '单选题',
          'MULTIPLE_CHOICE': '多选题',
          'TRUE_FALSE': '判断题',
          'FILL_BLANK': '填空题',
          'SHORT_ANSWER': '简答题'
        };
        return texts[type] || type;
      },
      getTypeColor(type) {
        const colors = {
          'SINGLE_CHOICE': 'primary',
          'MULTIPLE_CHOICE': 'success',
          'TRUE_FALSE': 'warning',
          'FILL_BLANK': 'info',
          'SHORT_ANSWER': 'danger'
        };
        return colors[type] || 'info';
      },
      handleBankPageChange(page) {
        this.questionBankPage.current = page;
        this.loadQuestionBank();
      }
    },
    computed: {
      isChoiceQuestion() {
        return ['SINGLE_CHOICE', 'MULTIPLE_CHOICE'].includes(this.questionForm.type);
      }
    },
    beforeMount() {
      this.loadPost();
    }
  }
</script>
<template>
  <div>
    <div style="margin-bottom: 20px">
      <h2>考试管理</h2>
      <p>管理考试的详细信息，包括编辑和删除操作</p>
    </div>
    <div style="margin-bottom: 8px">
      <el-input v-model="title" placeholder="请输入考试标题" suffix-icon="el-icon-search" style="width: 200px"
      @keyup.enter.native="loadPost"></el-input>
      <el-select v-model="status" placeholder="请选择状态" style="margin-left: 8px">
        <el-option
            v-for="item in statusOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value">
        </el-option>
      </el-select>
      <el-button type="primary" style="margin-left: 8px" @click="loadPost">查询</el-button>
      <el-button type="success" @click="resetParam">重置</el-button>
      <el-button type="primary" style="margin-left: 8px" @click="add">新增</el-button>
    </div>
    <el-table :data="tableData"
      :header-cell-style="{ background: '#f2f5f7',color:'#555555'}"
              border>
      <el-table-column prop="id" label="ID" width="60">
      </el-table-column>
      <el-table-column prop="title" label="考试标题" width="200">
      </el-table-column>
      <el-table-column prop="description" label="描述" width="200" show-overflow-tooltip>
      </el-table-column>
      <el-table-column prop="totalScore" label="总分" width="80">
      </el-table-column>
      <el-table-column prop="passScore" label="及格分" width="80">
      </el-table-column>
      <el-table-column prop="timeLimit" label="时长(分钟)" width="100">
      </el-table-column>
      <el-table-column prop="startTime" label="开始时间" width="160">
      </el-table-column>
      <el-table-column prop="endTime" label="结束时间" width="160">
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template slot-scope="scope">
          <el-tag
              :type="scope.row.status === 'PUBLISHED' ? 'success' : (scope.row.status === 'ENDED' ? 'info' : 'warning')"
              disable-transitions>
            {{ scope.row.status === 'DRAFT' ? '草稿' : (scope.row.status === 'PUBLISHED' ? '已发布' : '已结束') }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="address" label="操作" width="280">
        <template slot-scope="scope">
          <el-button type="success" size="small" @click="mod(scope.row)">编辑</el-button>
          <el-button type="warning" size="small" @click="assignStudents(scope.row)">分配学生</el-button>
          <el-button type="danger" size="small" @click="confirmDelete(scope.row.id)" style="margin-left: 8px">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pageNum"
        :page-sizes="[5, 10, 15, 20]"
        :page-size="pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="total">
    </el-pagination>

    <el-dialog
        :title="form.id ? '编辑考试' : '考试信息'"
        :visible.sync="centerDialogVisible"
        width="80%"
        center>
      <el-tabs v-model="activeTab" v-if="form.id">
        <el-tab-pane label="基本信息" name="basic">
          <el-form ref="form" :rules="rules" :model="form" label-width="120px">
            <el-form-item label="考试标题" prop="title">
              <el-input v-model="form.title"></el-input>
            </el-form-item>
            <el-form-item label="考试描述" prop="description">
              <el-input type="textarea" v-model="form.description" :rows="3"></el-input>
            </el-form-item>
            <el-form-item label="总分" prop="totalScore">
              <el-input-number v-model="form.totalScore" :min="1" :max="1000" disabled></el-input-number>
              <span style="margin-left: 10px; color: #909399;">总分由题目自动计算</span>
            </el-form-item>
            <el-form-item label="及格分" prop="passScore">
              <el-input-number v-model="form.passScore" :min="0" :max="form.totalScore"></el-input-number>
            </el-form-item>
            <el-form-item label="考试时长(分钟)" prop="timeLimit">
              <el-input-number v-model="form.timeLimit" :min="1" :max="600"></el-input-number>
            </el-form-item>
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker
                  v-model="form.startTime"
                  type="datetime"
                  placeholder="选择开始时间"
                  format="yyyy-MM-dd HH:mm:ss"
                  value-format="yyyy-MM-dd HH:mm:ss">
              </el-date-picker>
            </el-form-item>
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker
                  v-model="form.endTime"
                  type="datetime"
                  placeholder="选择结束时间"
                  format="yyyy-MM-dd HH:mm:ss"
                  value-format="yyyy-MM-dd HH:mm:ss">
              </el-date-picker>
            </el-form-item>
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status">
                <el-option
                    v-for="item in statusOptions"
                    :key="item.value"
                    :label="item.label"
                    :value="item.value">
                </el-option>
              </el-select>
            </el-form-item>
          </el-form>
        </el-tab-pane>
        
        <el-tab-pane label="题目管理" name="questions">
          <div class="questions-management">
            <div style="margin-bottom: 15px;">
              <el-button type="primary" @click="openQuestionBank">从题库选择</el-button>
              <el-button type="success" @click="openAddQuestion">手动添加</el-button>
              <span style="margin-left: 20px; color: #606266;">
                当前题目数：{{ examQuestions.length }} 题，总分：{{ form.totalScore }} 分
              </span>
            </div>
            
            <el-table :data="examQuestions" border style="width: 100%">
              <el-table-column prop="type" label="类型" width="100">
                <template slot-scope="scope">
                  <el-tag :type="getTypeColor(scope.row.type)">
                    {{ getTypeText(scope.row.type) }}
                  </el-tag>
                </template>
              </el-table-column>
              
              <el-table-column prop="content" label="题目内容" min-width="300">
                <template slot-scope="scope">
                  <div style="word-break: break-word;">
                    {{ scope.row.content }}
                  </div>
                </template>
              </el-table-column>
              
              <el-table-column prop="score" label="分值" width="80"></el-table-column>
              
              <el-table-column label="操作" width="100">
                <template slot-scope="scope">
                  <el-button
                    type="danger"
                    size="mini"
                    @click="removeExamQuestion(scope.row.id)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
          </div>
        </el-tab-pane>
      </el-tabs>
      
      <el-form v-else ref="form" :rules="rules" :model="form" label-width="120px">
        <el-form-item label="考试标题" prop="title">
          <el-input v-model="form.title"></el-input>
        </el-form-item>
        <el-form-item label="考试描述" prop="description">
          <el-input type="textarea" v-model="form.description" :rows="3"></el-input>
        </el-form-item>
        <el-form-item label="总分" prop="totalScore">
          <el-input-number v-model="form.totalScore" :min="1" :max="1000"></el-input-number>
        </el-form-item>
        <el-form-item label="及格分" prop="passScore">
          <el-input-number v-model="form.passScore" :min="0" :max="form.totalScore"></el-input-number>
        </el-form-item>
        <el-form-item label="考试时长(分钟)" prop="timeLimit">
          <el-input-number v-model="form.timeLimit" :min="1" :max="600"></el-input-number>
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
              v-model="form.startTime"
              type="datetime"
              placeholder="选择开始时间"
              format="yyyy-MM-dd HH:mm:ss"
              value-format="yyyy-MM-dd HH:mm:ss">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
              v-model="form.endTime"
              type="datetime"
              placeholder="选择结束时间"
              format="yyyy-MM-dd HH:mm:ss"
              value-format="yyyy-MM-dd HH:mm:ss">
          </el-date-picker>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status">
            <el-option
                v-for="item in statusOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
      </el-form>
      
      <span slot="footer" class="dialog-footer">
        <el-button @click="centerDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </span>
    </el-dialog>

    <!-- 分配学生对话框 -->
    <ExamAssignStudents
      :visible.sync="assignDialogVisible"
      :examInfo="currentExam"
      @success="handleAssignSuccess"
    />

    <!-- 题库选择对话框 -->
    <el-dialog
      title="选择题库题目"
      :visible.sync="questionBankDialog"
      width="90%"
      :close-on-click-modal="false"
      append-to-body>
      <div class="question-bank-filter">
        <el-row :gutter="20">
          <el-col :span="4">
            <el-select
              v-model="questionBankFilter.type"
              placeholder="题目类型"
              clearable
              @change="loadQuestionBank">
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
              @input="loadQuestionBank">
            </el-input>
          </el-col>
        </el-row>
      </div>

      <el-table
        :data="questionBank"
        style="width: 100%"
        v-loading="questionBankLoading"
        height="400">
        <el-table-column prop="type" label="类型" width="100">
          <template slot-scope="scope">
            <el-tag :type="getTypeColor(scope.row.type)">
              {{ getTypeText(scope.row.type) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column prop="content" label="题目内容" min-width="300">
          <template slot-scope="scope">
            <div style="word-break: break-word;">
              {{ scope.row.content }}
            </div>
          </template>
        </el-table-column>

        <el-table-column prop="score" label="分值" width="80"></el-table-column>

        <el-table-column label="操作" width="100" fixed="right">
          <template slot-scope="scope">
            <el-button
              type="primary"
              size="mini"
              @click="selectQuestionFromBank(scope.row)">
              选择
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
          :total="questionBankPage.total">
        </el-pagination>
      </div>
    </el-dialog>

    <!-- 手动添加题目对话框 -->
    <el-dialog
      title="添加题目"
      :visible.sync="questionDialog"
      width="80%"
      :close-on-click-modal="false"
      append-to-body>
      <el-form
        :model="questionForm"
        :rules="questionRules"
        ref="questionForm"
        label-width="100px">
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
            placeholder="请输入题目内容">
          </el-input>
        </el-form-item>

        <!-- 选择题选项 -->
        <div v-if="isChoiceQuestion">
          <el-form-item label="选项设置">
            <div class="options-editor">
              <div
                v-for="(option, index) in questionOptions"
                :key="index"
                class="option-item">
                <el-input
                  v-model="option.value"
                  :placeholder="`选项 ${option.key}`"
                  style="width: 80%">
                </el-input>
                <el-button
                  v-if="questionOptions.length > 2"
                  type="danger"
                  size="small"
                  @click="removeOption(index)"
                  style="margin-left: 10px">
                  删除
                </el-button>
              </div>
              <el-button
                type="primary"
                size="small"
                @click="addOption"
                style="margin-top: 10px">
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
                :label="option.key">
                {{ option.key }}
              </el-radio>
            </el-radio-group>
          </div>

          <div v-else-if="questionForm.type === 'MULTIPLE_CHOICE'">
            <el-checkbox-group v-model="questionForm.answer">
              <el-checkbox
                v-for="option in questionOptions"
                :key="option.key"
                :label="option.key">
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
              placeholder="请输入参考答案">
            </el-input>
          </div>
        </el-form-item>

        <el-form-item label="分值" prop="score">
          <el-input-number
            v-model="questionForm.score"
            :min="1"
            :max="100"
            controls-position="right">
          </el-input-number>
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
.questions-management {
  padding: 10px;
}

.question-bank-filter {
  margin-bottom: 20px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 4px;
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

