<script>
export default {
  name: "QuestionManagePage",
  data() {
    return {
      tableData:[],
      pageSize: 10,
      pageNum: 1,
      total: 0,
      examId: '',
      type: '',
      content: '',
      typeOptions: [
        {value: 'SINGLE_CHOICE', label: '单选题'},
        {value: 'MULTIPLE_CHOICE', label: '多选题'},
        {value: 'TRUE_FALSE', label: '判断题'},
        {value: 'FILL_BLANK', label: '填空题'},
        {value: 'SHORT_ANSWER', label: '简答题'}
      ],
      examList: [],
      centerDialogVisible: false,
      form: {
        id: '',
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
          {required: true, message: '请选择所属考试', trigger: 'change'}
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
      optionsList: [] // 用于选择题选项编辑
    }
  },
  methods: {
    resetForm(){
      this.$refs.form.resetFields();
      this.optionsList = [];
      this.form.options = '';
    },
    add(){
      this.centerDialogVisible = true;
      this.$nextTick(()=>{
        this.resetForm();
        this.form.examId = '';
        this.form.type = 'SINGLE_CHOICE';
        this.form.score = 5.00;
        this.form.orderNum = 0;
        this.initOptionsList();
      })
    },
    mod(row){
      this.centerDialogVisible = true;
      this.$nextTick(()=>{
        this.form.id = row.id;
        this.form.examId = row.examId;
        this.form.type = row.type;
        this.form.content = row.content;
        this.form.answer = row.answer;
        this.form.score = parseFloat(row.score);
        this.form.orderNum = row.orderNum;

        // 解析options JSON
        if(row.options){
          try{
            this.optionsList = JSON.parse(row.options);
            this.form.options = row.options;
          }catch(e){
            this.optionsList = [];
            this.form.options = '';
          }
        } else {
          this.optionsList = [];
          this.form.options = '';
        }

        // 如果是选择题类型，初始化选项列表
        if(this.form.type === 'SINGLE_CHOICE' || this.form.type === 'MULTIPLE_CHOICE'){
          if(this.optionsList.length === 0){
            this.initOptionsList();
          }
        }
      })
    },
    del(id){
      this.$axios.get(this.$httpUrl+"/question/del?id="+id).then(res=>res.data).then(res=>{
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
      })
    },
    doMod(){
      // 处理选项数据
      this.processOptions();

      this.$axios.post(this.$httpUrl+"/question/update",this.form).then(res=>res.data).then(res=>{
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
      })
    },
    doSave(){
      // 处理选项数据
      this.processOptions();

      this.$axios.post(this.$httpUrl+"/question/save",this.form).then(res=>res.data).then(res=>{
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
      })
    },
    processOptions(){
      // 如果是选择题，将选项列表转换为JSON
      if(this.form.type === 'SINGLE_CHOICE' || this.form.type === 'MULTIPLE_CHOICE'){
        if(this.optionsList.length > 0){
          this.form.options = JSON.stringify(this.optionsList);
        } else {
          this.form.options = '';
        }
      } else {
        this.form.options = '';
      }
    },
    initOptionsList(){
      // 初始化选项列表（默认4个选项）
      if(this.form.type === 'SINGLE_CHOICE' || this.form.type === 'MULTIPLE_CHOICE'){
        if(this.optionsList.length === 0){
          this.optionsList = [
            {label: 'A', value: ''},
            {label: 'B', value: ''},
            {label: 'C', value: ''},
            {label: 'D', value: ''}
          ];
        }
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
    save(){
      this.$refs.form.validate((valid) => {
        if(valid){
          // 验证选择题选项
          if(this.form.type === 'SINGLE_CHOICE' || this.form.type === 'MULTIPLE_CHOICE'){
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
      this.examId = '';
      this.type = '';
      this.content = '';
    },
    loadExamList(){
      // 加载考试列表
      this.$axios.get(this.$httpUrl+"/exam/list").then(res=>res.data).then(res=>{
        if (res.code==200){
          this.examList = res.data || [];
        }
      }).catch(error => {
        console.error('加载考试列表失败:', error);
        this.examList = [];
      })
    },
    loadPost(){
      const param = {};
      if(this.examId){
        param.examId = this.examId;
      }
      if(this.type){
        param.type = this.type;
      }
      if(this.content){
        param.content = this.content;
      }
      
      this.$axios.post(this.$httpUrl+"/question/listpageC1",{
        pageSize: this.pageSize,
        pageNum: this.pageNum,
        param: param
      }).then(res=>res.data).then(res=>{
        if (res.code==200){
          this.tableData = res.data;
          this.total = res.total;
        }else {
          alert('获取数据失败');
        }
      }).catch(error => {
        console.error('请求失败:', error);
        this.$message({
          message:'获取数据失败',
          type:'error'
        });
      })
    },
    getTypeLabel(type){
      const item = this.typeOptions.find(item => item.value === type);
      return item ? item.label : type;
    }
  },
  watch: {
    'form.type'(newVal){
      // 题目类型改变时，初始化选项列表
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
    this.loadPost();
  }
}
</script>
<template>
  <div>
    <div style="margin-bottom: 8px">
      <el-select v-model="examId" placeholder="请选择考试" style="width: 200px" clearable>
        <el-option
            v-for="item in examList"
            :key="item.id"
            :label="item.title"
            :value="item.id.toString()">
        </el-option>
      </el-select>
      <el-select v-model="type" placeholder="请选择题目类型" style="width: 150px; margin-left: 8px" clearable>
        <el-option
            v-for="item in typeOptions"
            :key="item.value"
            :label="item.label"
            :value="item.value">
        </el-option>
      </el-select>
      <el-input v-model="content" placeholder="请输入题目内容" suffix-icon="el-icon-search" style="width: 200px; margin-left: 8px"
                @keyup.enter.native="loadPost"></el-input>
      <el-button type="primary" style="margin-left: 8px" @click="loadPost">查询</el-button>
      <el-button type="success" @click="resetParam">重置</el-button>
      <el-button type="primary" style="margin-left: 8px" @click="add">新增</el-button>
    </div>
    <el-table :data="tableData"
              :header-cell-style="{ background: '#f2f5f7',color:'#555555'}"
              border>
      <el-table-column prop="id" label="ID" width="60">
      </el-table-column>
      <el-table-column prop="examId" label="考试ID" width="80">
      </el-table-column>
      <el-table-column prop="type" label="题目类型" width="100">
        <template slot-scope="scope">
          {{ getTypeLabel(scope.row.type) }}
        </template>
      </el-table-column>
      <el-table-column prop="content" label="题目内容" min-width="200" show-overflow-tooltip>
      </el-table-column>
      <el-table-column prop="score" label="分值" width="80">
      </el-table-column>
      <el-table-column prop="orderNum" label="顺序" width="80">
      </el-table-column>
      <el-table-column prop="answer" label="参考答案" min-width="150" show-overflow-tooltip>
      </el-table-column>
      <el-table-column prop="address" label="操作" width="150">
        <template slot-scope="scope">
          <el-button type="success" size="small" @click="mod(scope.row)">编辑</el-button>
          <el-popconfirm
              title="确定删除吗？"
              @confirm="del(scope.row.id)"
              style="margin-left: 8px">
            <el-button slot="reference" type="danger" size="small">删除</el-button>
          </el-popconfirm>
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
        title="题目信息"
        :visible.sync="centerDialogVisible"
        width="70%"
        center>
      <el-form ref="form" :rules="rules" :model="form" label-width="100px">
        <el-form-item label="所属考试">
          <el-select v-model="form.examId" placeholder="请选择考试（可选，留空则为题库题目）" style="width: 100%" clearable>
            <el-option label="题库题目（不绑定考试）" :value="-1"></el-option>
            <el-option
                v-for="item in examList"
                :key="item.id"
                :label="item.title"
                :value="item.id">
            </el-option>
          </el-select>
          <div style="color: #909399; font-size: 12px; margin-top: 5px;">
            建议创建为题库题目，然后在考试管理中选择题目组成试卷
          </div>
        </el-form-item>
        <el-form-item label="题目类型" prop="type">
          <el-select v-model="form.type" placeholder="请选择题目类型" style="width: 100%">
            <el-option
                v-for="item in typeOptions"
                :key="item.value"
                :label="item.label"
                :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="题目内容" prop="content">
          <el-input type="textarea" v-model="form.content" :rows="3" placeholder="请输入题目内容"></el-input>
        </el-form-item>

        <!-- 选择题选项 -->
        <el-form-item v-if="form.type === 'SINGLE_CHOICE' || form.type === 'MULTIPLE_CHOICE'" label="选项设置">
          <div v-for="(option, index) in optionsList" :key="index" style="margin-bottom: 10px; display: flex; align-items: center;">
            <span style="width: 30px; font-weight: bold;">{{ option.label }}:</span>
            <el-input v-model="option.value" placeholder="请输入选项内容" style="flex: 1; margin-right: 10px;"></el-input>
            <el-button v-if="optionsList.length > 2" type="danger" size="small" icon="el-icon-delete" @click="removeOption(index)">删除</el-button>
          </div>
          <el-button type="primary" size="small" icon="el-icon-plus" @click="addOption" v-if="optionsList.length < 8">添加选项</el-button>
        </el-form-item>

        <el-form-item label="参考答案" prop="answer">
          <el-input
              v-if="form.type === 'TRUE_FALSE'"
              type="textarea"
              v-model="form.answer"
              :rows="2"
              placeholder="请输入答案（正确/错误）">
          </el-input>
          <el-input
              v-else-if="form.type === 'SINGLE_CHOICE' || form.type === 'MULTIPLE_CHOICE'"
              type="textarea"
              v-model="form.answer"
              :rows="2"
              :placeholder="form.type === 'SINGLE_CHOICE' ? '请输入正确答案（如：A）' : '请输入正确答案（如：A,B,C，多个答案用逗号分隔）'">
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
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="centerDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">确 定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<style scoped>

</style>

