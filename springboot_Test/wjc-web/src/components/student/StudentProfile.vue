<template>
  <div class="student-profile">
    <div class="profile-header">
      <h1>个人中心</h1>
      <p>管理您的个人信息和考试设置</p>
    </div>

    <el-card class="profile-card">
      <div slot="header" class="clearfix">
        <span>基本信息</span>
        <el-button
          type="primary"
          size="mini"
          @click="editMode = !editMode"
          :disabled="editMode"
        >
          {{ editMode ? '保存中...' : '编辑信息' }}
        </el-button>
      </div>

      <el-form
        :model="userForm"
        :rules="rules"
        ref="userForm"
        label-width="100px"
        :disabled="!editMode"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="账号" prop="no">
              <el-input v-model="userForm.no" disabled></el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="userForm.name"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="年龄" prop="age">
              <el-input-number
                v-model="userForm.age"
                :min="1"
                :max="120"
                controls-position="right"
              ></el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="性别" prop="sex">
              <el-select v-model="userForm.sex" placeholder="请选择性别">
                <el-option label="男" :value="0"></el-option>
                <el-option label="女" :value="1"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="电话" prop="phone">
          <el-input v-model="userForm.phone"></el-input>
        </el-form-item>

        <el-form-item v-if="editMode">
          <el-button type="primary" @click="updateProfile">保存</el-button>
          <el-button @click="cancelEdit">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="password-card" style="margin-top: 20px">
      <div slot="header" class="clearfix">
        <span>修改密码</span>
      </div>

      <el-form
        :model="passwordForm"
        :rules="passwordRules"
        ref="passwordForm"
        label-width="120px"
      >
        <el-form-item label="当前密码" prop="oldPassword">
          <el-input
            v-model="passwordForm.oldPassword"
            type="password"
            show-password
          ></el-input>
        </el-form-item>

        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="passwordForm.newPassword"
            type="password"
            show-password
          ></el-input>
        </el-form-item>

        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input
            v-model="passwordForm.confirmPassword"
            type="password"
            show-password
          ></el-input>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="updatePassword">修改密码</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'StudentProfile',
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (value !== this.passwordForm.newPassword) {
        callback(new Error('两次输入密码不一致'))
      } else {
        callback()
      }
    }

    return {
      editMode: false,
      userForm: {
        id: null,
        no: '',
        name: '',
        age: null,
        sex: null,
        phone: ''
      },
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      rules: {
        name: [
          { required: true, message: '请输入姓名', trigger: 'blur' }
        ],
        age: [
          { required: true, message: '请输入年龄', trigger: 'blur' }
        ],
        sex: [
          { required: true, message: '请选择性别', trigger: 'blur' }
        ],
        phone: [
          { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
        ]
      },
      passwordRules: {
        oldPassword: [
          { required: true, message: '请输入当前密码', trigger: 'blur' }
        ],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, message: '请确认新密码', trigger: 'blur' },
          { validator: validateConfirmPassword, trigger: 'blur' }
        ]
      }
    }
  },
  mounted() {
    this.loadUserProfile()
  },
  methods: {
    loadUserProfile() {
      const curUser = sessionStorage.getItem("CurUser")
      if (curUser) {
        const user = JSON.parse(curUser)
        this.userForm = {
          id: user.id,
          no: user.no,
          name: user.name,
          age: user.age,
          sex: user.sex,
          phone: user.phone
        }
      }
    },
    updateProfile() {
      this.$refs.userForm.validate((valid) => {
        if (valid) {
          // 调用API更新用户信息
          this.$axios.post(this.$httpUrl + '/user/update', this.userForm)
            .then(res => {
              if (res.data.code === 200) {
                this.$message.success('个人信息更新成功')
                // 更新sessionStorage中的用户信息
                const curUser = sessionStorage.getItem("CurUser")
                if (curUser) {
                  const user = JSON.parse(curUser)
                  const updatedUser = { ...user, ...this.userForm }
                  sessionStorage.setItem("CurUser", JSON.stringify(updatedUser))
                }
                this.editMode = false
              } else {
                this.$message.error(res.data.msg || '更新失败')
              }
            })
            .catch(error => {
              this.$message.error('网络错误，请稍后重试')
              console.error(error)
            })
        }
      })
    },
    cancelEdit() {
      this.editMode = false
      this.loadUserProfile() // 重新加载数据，取消修改
    },
    updatePassword() {
      this.$refs.passwordForm.validate((valid) => {
        if (valid) {
          const passwordData = {
            id: this.userForm.id,
            oldPassword: this.passwordForm.oldPassword,
            newPassword: this.passwordForm.newPassword
          }

          // 调用API修改密码
          this.$axios.post(this.$httpUrl + '/user/changePassword', passwordData)
            .then(res => {
              if (res.data.code === 200) {
                this.$message.success('密码修改成功，请重新登录')
                // 清除登录信息，跳转到登录页
                sessionStorage.clear()
                this.$router.push('/')
              } else {
                this.$message.error(res.data.msg || '密码修改失败')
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
.student-profile {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.profile-header {
  text-align: center;
  margin-bottom: 30px;
}

.profile-header h1 {
  color: #409EFF;
  margin-bottom: 10px;
}

.profile-header p {
  color: #666;
}

.profile-card, .password-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.clearfix {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.clearfix span {
  font-weight: bold;
}
</style>


