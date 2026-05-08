<script>
export default {
  name: "QuestionCreatePage",
  data() {
    return {
      examId: '',
      examList: [],
      type: 'SINGLE_CHOICE',
      typeOptions: [
        {value: 'SINGLE_CHOICE', label: '单选题'},
        {value: 'MULTIPLE_CHOICE', label: '多选题'},
        {value: 'TRUE_FALSE', label: '判断题'},
        {value: 'FILL_BLANK', label: '填空题'},
        {value: 'SHORT_ANSWER', label: '简答题'}
      ],
      form: {
        examId: '',
        type: 'SINGLE_CHOICE',
        content: '',
        options: '',
        answer: '',
        score: 5.00,
        orderNum: 0
      },
      rules: {
        examId: [
          {required: true, message: '请选择考试', trigger: 'change'}
        ],
        type: [
          {required: true, message: '请选择题目类型', trigger: 'change'}
        ],
        content: [
          {required: true, message: '请输入题目内容', trigger: 'blur'}
        ],
        answer: [
          {required: true, message: '请输入参考答案', trigger: 'blur'}
        ],
        score: [
          {required: true, message: '请输入分值', trigger: 'blur'},
          {type: 'number', min: 0.01, message: '分值必须大于0', trigger: 'blur'}
        ]
      },
      optionsList: []
    }
  },
  methods: {
    resetForm(){
      this.$refs.form.resetFields();
      this.optionsList = [];
      this.form.options = '';
      this.form.score = 5.00;
      this.form.orderNum = 0;
      this.initOptionsList();
    },
    initOptionsList(){
      if(this.type === 'SINGLE_CHOICE' || this.type === 'MULTIPLE_CHOICE'){
        this.optionsList = [
          {label: 'A', value: ''},
          {label: 'B', value: ''},
          {label: 'C', value: ''},
          {label: 'D', value: ''}
        ];
      }
    },
    addOption(){
      const labels = ['A', 'B', 'C', 'D', 'E', 'F', 'G', 'H'];
      const nextLabel = labels[this.optionsList.length];
      this.optionsList.push({label: nextLabel, value: ''});
    },
    removeOption(index){
      this.optionsList.splice(index, 1);
    },
    processOptions(){
      if(this.type === 'SINGLE_CHOICE' || this.type === 'MULTIPLE_CHOICE'){
        if(this.optionsList.length > 0){
          this.form.options = JSON.stringify(this.optionsList);
        } else {
          this.form.options = '';
        }
      } else {
        this.form.options = '';
      }
    },
    save(){
      this.$refs.form.validate((valid) => {
        if(valid){
          // 验证选择题选项
          if(this.type === 'SINGLE_CHOICE' || this.type === 'MULTIPLE_CHOICE'){
            if(this.optionsList.length < 2){
              this.$message({
                message:'选择题至少需要2个选项',
                type:'warning'
              });
              return false;
            }
            let hasEmpty = this.optionsList.some(item => !item.value || item.value.trim() === '');
            if(hasEmpty){
              this.$message({
                message:'请填写完整的选项内容',
                type:'warning'
              });
              return false;
            }
          }

          this.form.type = this.type;
          this.processOptions();

          this.$axios.post(this.$httpUrl+"/question/save",this.form).then(res=>res.data).then(res=>{
            if (res.code==200){
              this.$message({
                message:'创建成功!!!',
                type:'success'
              })
              this.resetForm();
            }else {
              this.$message({
                message:'创建失败',
                type:'error'
              })
            }
          })
        }else {
          console.log('错误');
          return false;
        }
      })
    },
    loadExamList(){
      this.$axios.get(this.$httpUrl+"/exam/list").then(res=>res.data).then(res=>{
        if (res.code==200){
          this.examList = res.data || [];
        }
      }).catch(error => {
        console.error('加载考试列表失败:', error);
        this.examList = [];
      })
    }
  },
  watch: {
    type(newVal){
      if(newVal === 'SINGLE_CHOICE' || newVal === 'MULTIPLE_CHOICE'){
        this.initOptionsList();
      } else {
        this.optionsList = [];
        this.form.options = '';
      }
    }
  },
  beforeMount() {
    this.loadExamList();
    this.initOptionsList();
  }
}
</script>
<template>
  <div style="padding: 20px">
    <el-card shadow="hover">
      <div slot="header" class="clearfix">
        <span style="font-size: 20px; font-weight: bold">创建题目</span>
      </div>
      <el-form ref="form" :rules="rules" :model="form" label-width="120px" style="max-width: 900px">
        <el-form-item label="所属考试" prop="examId">
          <el-select v-model="form.examId" placeholder="请选择考试" style="width: 100%">
            <el-option
                v-for="item in examList"
                :key="item.id"
                :label="item.title"
                :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="题目类型" prop="type">
          <el-select v-model="type" placeholder="请选择题目类型" style="width: 100%">
            <el-option
                v-for="item in typeOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="题目内容" prop="content">
          <el-input type="textarea" v-model="form.content" :rows="4" placeholder="请输入题目内容"></el-input>
        </el-form-item>

        <!-- 选择题选项 -->
        <el-form-item v-if="type === 'SINGLE_CHOICE' || type === 'MULTIPLE_CHOICE'" label="选项设置">
          <div v-for="(option, index) in optionsList" :key="index" style="margin-bottom: 10px; display: flex; align-items: center;">
            <span style="width: 30px; font-weight: bold;">{{ option.label }}:</span>
            <el-input v-model="option.value" placeholder="请输入选项内容" style="flex: 1; margin-right: 10px;"></el-input>
            <el-button v-if="optionsList.length > 2" type="danger" size="small" icon="el-icon-delete" @click="removeOption(index)">删除</el-button>
          </div>
          <el-button type="primary" size="small" icon="el-icon-plus" @click="addOption" v-if="optionsList.length < 8">添加选项</el-button>
        </el-form-item>

        <el-form-item label="参考答案" prop="answer">
          <el-input
              v-if="type === 'TRUE_FALSE'"
              type="textarea"
              v-model="form.answer"
              :rows="2"
              placeholder="请输入答案（正确/错误）">
          </el-input>
          <el-input
              v-else-if="type === 'SINGLE_CHOICE' || type === 'MULTIPLE_CHOICE'"
              type="textarea"
              v-model="form.answer"
              :rows="2"
              :placeholder="type === 'SINGLE_CHOICE' ? '请输入正确答案（如：A）' : '请输入正确答案（如：A,B,C，多个答案用逗号分隔）'">
          </el-input>
          <el-input
              v-else
              type="textarea"
              v-model="form.answer"
              :rows="4"
              placeholder="请输入参考答案">
          </el-input>
        </el-form-item>
        <el-form-item label="分值" prop="score">
          <el-input-number v-model="form.score" :min="0.01" :max="100" :precision="2" style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item label="题目顺序" prop="orderNum">
          <el-input-number v-model="form.orderNum" :min="0" style="width: 100%"></el-input-number>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="save">创建题目</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.clearfix:before,
.clearfix:after {
  display: table;
  content: "";
}
.clearfix:after {
  clear: both;
}
</style>

