<template>
  <div class="register-container">
    <div class="register-card">
      <!-- Left decorative panel -->
      <div class="register-side">
        <div class="side-content">
          <div class="side-icon">🎓</div>
          <h1 class="side-title">在线考试系统</h1>
          <p class="side-sub">注册账号，开启学习之旅</p>
          <ul class="side-features">
            <li>📝 在线参加考试</li>
            <li>📊 查看考试记录</li>
            <li>🏆 追踪学习成绩</li>
          </ul>
        </div>
      </div>

      <!-- Right form panel -->
      <div class="register-form-panel">
        <h2 class="form-title">学生注册</h2>
        <p class="form-sub">请填写以下信息完成注册</p>

        <el-form
          :model="registerForm"
          :rules="rules"
          ref="registerForm"
          label-position="top"
          class="reg-form"
        >
          <!-- Row 1: 账号 + 姓名 -->
          <div class="form-row">
            <el-form-item label="学号 / 账号" prop="no" class="form-col">
              <el-input
                v-model="registerForm.no"
                prefix-icon="el-icon-user"
                placeholder="请输入学号或账号"
              ></el-input>
            </el-form-item>
            <el-form-item label="姓名" prop="name" class="form-col">
              <el-input
                v-model="registerForm.name"
                prefix-icon="el-icon-postcard"
                placeholder="请输入真实姓名"
              ></el-input>
            </el-form-item>
          </div>

          <!-- Row 2: 密码 + 确认密码 -->
          <div class="form-row">
            <el-form-item label="密码" prop="password" class="form-col">
              <el-input
                type="password"
                v-model="registerForm.password"
                prefix-icon="el-icon-lock"
                placeholder="至少6位密码"
                show-password
              ></el-input>
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword" class="form-col">
              <el-input
                type="password"
                v-model="registerForm.confirmPassword"
                prefix-icon="el-icon-lock"
                placeholder="再次输入密码"
                show-password
              ></el-input>
            </el-form-item>
          </div>

          <!-- Row 3: 性别 + 年龄 -->
          <div class="form-row">
            <el-form-item label="性别" prop="sex" class="form-col">
              <el-radio-group v-model="registerForm.sex" class="sex-group">
                <el-radio :label="1">男</el-radio>
                <el-radio :label="0">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="年龄" prop="age" class="form-col">
              <el-input-number
                v-model="registerForm.age"
                :min="1"
                :max="150"
                placeholder="年龄"
                style="width: 100%"
              ></el-input-number>
            </el-form-item>
          </div>

          <!-- Row 4: 手机号（全宽） -->
          <el-form-item label="手机号" prop="phone">
            <el-input
              v-model="registerForm.phone"
              prefix-icon="el-icon-mobile-phone"
              placeholder="请输入手机号"
            ></el-input>
          </el-form-item>

          <!-- Buttons -->
          <div class="btn-group">
            <el-button
              type="primary"
              @click="register"
              :disabled="register_disabled"
              :loading="register_disabled"
              class="btn-register"
            >注册</el-button>
            <el-button class="btn-to-login" @click="goToLogin">已有账号？去登录</el-button>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "RegisterPage",
  data() {
    const validateConfirmPassword = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('请再次输入密码'));
      } else if (value !== this.registerForm.password) {
        callback(new Error('两次输入密码不一致'));
      } else {
        callback();
      }
    };

    const validateAge = (rule, value, callback) => {
      if (!value) {
        callback(new Error('请输入年龄'));
      } else if (value > 150) {
        callback(new Error('年龄输入过大'));
      } else {
        callback();
      }
    };

    return {
      register_disabled: false,
      registerForm: {
        no: '',
        name: '',
        password: '',
        confirmPassword: '',
        sex: 1,
        age: null,
        phone: '',
        roleId: 2,
        isvalid: 'Y'
      },
      rules: {
        no: [
          { required: true, message: '请输入账号', trigger: 'blur' },
          { min: 2, max: 20, message: '长度在2到20个字符', trigger: 'blur' }
        ],
        name: [
          { required: true, message: '请输入姓名', trigger: 'blur' },
          { min: 2, max: 20, message: '长度在2到20个字符', trigger: 'blur' }
        ],
        password: [
          { required: true, message: '请输入密码', trigger: 'blur' },
          { min: 6, max: 20, message: '长度在6到20个字符', trigger: 'blur' }
        ],
        confirmPassword: [
          { required: true, validator: validateConfirmPassword, trigger: 'blur' }
        ],
        sex: [
          { required: true, message: '请选择性别', trigger: 'change' }
        ],
        age: [
          { required: true, validator: validateAge, trigger: 'blur' }
        ],
        phone: [
          { required: true, message: '手机号不能为空', trigger: 'blur' },
          { pattern: /^1[3|4|5|6|7|8|9][0-9]\d{8}$/, message: '请输入正确的手机号码', trigger: 'blur' }
        ]
      }
    };
  },
  methods: {
    register() {
      this.register_disabled = true;
      this.$refs.registerForm.validate((valid) => {
        if (valid) {
          this.$axios.get(this.$httpUrl + '/user/findByNo?no=' + this.registerForm.no)
            .then(res => res.data)
            .then(res => {
              if (res.code === 200) {
                this.$message.error('该账号已被注册，请更换账号');
                this.register_disabled = false;
              } else {
                const registerData = {
                  no: this.registerForm.no,
                  name: this.registerForm.name,
                  password: this.registerForm.password,
                  sex: this.registerForm.sex,
                  age: this.registerForm.age,
                  phone: this.registerForm.phone,
                  roleId: 2,
                  isvalid: 'Y'
                };
                this.$axios.post(this.$httpUrl + '/user/register', registerData)
                  .then(res => res.data)
                  .then(res => {
                    if (res.code === 200) {
                      this.$message.success('注册成功！请登录');
                      setTimeout(() => { this.$router.push('/'); }, 1500);
                    } else {
                      this.$message.error(res.msg || '注册失败，请重试');
                      this.register_disabled = false;
                    }
                  })
                  .catch(() => {
                    this.$message.error('注册失败，请重试');
                    this.register_disabled = false;
                  });
              }
            })
            .catch(() => {
              this.$message.error('检查账号失败，请重试');
              this.register_disabled = false;
            });
        } else {
          this.register_disabled = false;
        }
      });
    },
    goToLogin() {
      this.$router.push('/');
    }
  }
};
</script>

<style scoped>
/* ===== Page background ===== */
.register-container {
  width: 100%;
  min-height: 100vh;
  background: linear-gradient(135deg, #1a237e 0%, #283593 40%, #3949ab 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 24px;
  box-sizing: border-box;
}

/* ===== Card ===== */
.register-card {
  display: flex;
  width: 860px;
  max-width: 100%;
  min-height: 540px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.35);
}

/* ===== Left decorative side ===== */
.register-side {
  width: 280px;
  flex-shrink: 0;
  background: linear-gradient(160deg, #3949ab 0%, #1565c0 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px 28px;
  box-sizing: border-box;
}

.side-content {
  color: #fff;
  text-align: center;
}

.side-icon {
  font-size: 52px;
  margin-bottom: 16px;
}

.side-title {
  font-size: 20px;
  font-weight: 700;
  margin: 0 0 8px;
  letter-spacing: 1px;
}

.side-sub {
  font-size: 13px;
  opacity: 0.8;
  margin-bottom: 32px;
  line-height: 1.6;
}

.side-features {
  list-style: none;
  padding: 0;
  margin: 0;
  text-align: left;
}

.side-features li {
  font-size: 13px;
  padding: 8px 0;
  opacity: 0.85;
  border-bottom: 1px solid rgba(255, 255, 255, 0.15);
}

.side-features li:last-child {
  border-bottom: none;
}

/* ===== Right form panel ===== */
.register-form-panel {
  flex: 1;
  background: #fff;
  padding: 40px 36px;
  box-sizing: border-box;
  overflow-y: auto;
  max-height: 90vh;
}

.form-title {
  font-size: 22px;
  font-weight: 700;
  color: #1a237e;
  margin: 0 0 4px;
}

.form-sub {
  font-size: 13px;
  color: #888;
  margin: 0 0 28px;
}

/* ===== Two-column row ===== */
.form-row {
  display: flex;
  gap: 16px;
}

.form-col {
  flex: 1;
  min-width: 0;
}

/* ===== Label style override ===== */
.reg-form .el-form-item__label {
  font-size: 13px;
  color: #555;
  font-weight: 600;
  padding-bottom: 4px;
}

/* ===== Sex radio group ===== */
.sex-group {
  height: 40px;
  display: flex;
  align-items: center;
  gap: 16px;
}

/* ===== Buttons ===== */
.btn-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 8px;
}

.btn-register {
  width: 100%;
  height: 42px;
  font-size: 15px;
  font-weight: 600;
  background: linear-gradient(90deg, #1a237e, #3949ab);
  border: none;
  border-radius: 8px;
  letter-spacing: 2px;
}

.btn-register:hover {
  opacity: 0.9;
}

.btn-to-login {
  width: 100%;
  height: 42px;
  font-size: 14px;
  border-radius: 8px;
  color: #3949ab;
  border-color: #3949ab;
}

/* ===== Responsive: stack on small screens ===== */
@media (max-width: 680px) {
  .register-card {
    flex-direction: column;
    width: 100%;
  }
  .register-side {
    width: 100%;
    padding: 28px 24px;
  }
  .side-features {
    display: none;
  }
  .register-form-panel {
    padding: 28px 20px;
    max-height: none;
  }
  .form-row {
    flex-direction: column;
    gap: 0;
  }
}
</style>
