<script>
  export default {
  name: "LoginPage",
  data() {
    return {
      confirm_disabled: false,
      loginType: 'user',
      loginForm: {
        no: '',
        password: ''
          },
      rules: {
        no: [{ required: true, message: '请输入账号', trigger: 'blur' }],
        password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
          }
    };
      },
  methods: {
    confirm() {
      this.confirm_disabled = true;
      this.$refs.loginForm.validate((valid) => {
        if (valid) {
          let loginData = { ...this.loginForm, roleType: this.loginType };
          this.$axios.post(this.$httpUrl + "/user/login", loginData)
            .then(res => res.data)
            .then(res => {
              if (res.code === 200) {
                sessionStorage.setItem("CurUser", JSON.stringify(res.data.user));
                sessionStorage.setItem("permissions", JSON.stringify(res.data.permissions || []));
                sessionStorage.setItem("roleName", res.data.roleName);
                const redirectPath = res.data.redirectPath || '/Index';
                this.$router.replace(redirectPath);
              } else {
                this.confirm_disabled = false;
                  alert(res.msg || '校验失败，用户名或密码错误');
              }
            })
            .catch(() => { this.confirm_disabled = false; });
        } else {
          this.confirm_disabled = false;
            }
      });
    },
    goToRegister() {
      this.$router.push('/register');
        }
      }
};
</script>

<template>
  <div class="login-container">
    <div class="login-card">
      <!-- Left decorative side -->
      <div class="login-side">
        <div class="side-content">
          <div class="side-icon">📚</div>
          <h1 class="side-title">在线考试系统</h1>
          <p class="side-sub">公平、高效、智能的考试管理平台</p>
          <ul class="side-features">
            <li>🎯 在线组卷与考试</li>
            <li>📈 成绩统计分析</li>
            <li>🛡️ 多角色权限管理</li>
          </ul>
        </div>
      </div>

      <!-- Right login form -->
      <div class="login-form-panel">
        <h2 class="form-title">欢迎登录</h2>
        <p class="form-sub">请选择身份并输入账号密码</p>

        <!-- Role selector -->
        <div class="role-selector">
          <div
            v-for="item in [{key:'user',label:'学生',icon:'🎓'},{key:'admin',label:'教师',icon:'👨‍🏫'},{key:'superAdmin',label:'管理员',icon:'🛡️'}]"
            :key="item.key"
            :class="['role-card', loginType === item.key ? 'role-card--active' : '']"
            @click="loginType = item.key"
          >
            <span class="role-icon">{{ item.icon }}</span>
            <span class="role-label">{{ item.label }}</span>
          </div>
        </div>

        <el-form :model="loginForm" :rules="rules" ref="loginForm" label-position="top">
        <el-form-item label="账号" prop="no">
            <el-input
              v-model="loginForm.no"
              prefix-icon="el-icon-user"
              placeholder="请输入账号"
            ></el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
            <el-input
              type="password"
              v-model="loginForm.password"
              prefix-icon="el-icon-lock"
              placeholder="请输入密码"
              show-password
              @keyup.enter.native="confirm"
            ></el-input>
        </el-form-item>

          <div class="btn-group">
            <el-button
              type="primary"
              @click="confirm"
              :disabled="confirm_disabled"
              :loading="confirm_disabled"
              class="btn-login"
            >登录</el-button>
            <el-button class="btn-register" @click="goToRegister">还没有账号？立即注册</el-button>
          </div>
      </el-form>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* ===== Page background ===== */
  .login-container {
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
.login-card {
  display: flex;
  width: 780px;
  max-width: 100%;
  min-height: 480px;
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.35);
}

/* ===== Left decorative side ===== */
.login-side {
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
.login-form-panel {
  flex: 1;
    background: #fff;
  padding: 40px 36px;
  box-sizing: border-box;
  display: flex;
  flex-direction: column;
  justify-content: center;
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
  margin: 0 0 24px;
}

/* ===== Role selector ===== */
.role-selector {
  display: flex;
  gap: 10px;
  margin-bottom: 24px;
}

.role-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 10px 6px;
  border: 2px solid #e0e0e0;
    border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
  background: #fafafa;
}

.role-card:hover {
  border-color: #3949ab;
  background: #f0f3ff;
}

.role-card--active {
  border-color: #1a237e;
  background: #e8eaf6;
  }

.role-icon {
  font-size: 22px;
}

.role-label {
  font-size: 12px;
  font-weight: 600;
  color: #444;
}

.role-card--active .role-label {
  color: #1a237e;
}

/* ===== Buttons ===== */
.btn-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-top: 8px;
}

.btn-login {
  width: 100%;
  height: 42px;
  font-size: 15px;
  font-weight: 600;
  background: linear-gradient(90deg, #1a237e, #3949ab);
  border: none;
  border-radius: 8px;
  letter-spacing: 2px;
  }

.btn-login:hover {
  opacity: 0.9;
}

.btn-register {
  width: 100%;
  height: 42px;
  font-size: 14px;
  border-radius: 8px;
  color: #3949ab;
  border-color: #3949ab;
  }

/* ===== Responsive ===== */
@media (max-width: 600px) {
  .login-card {
    flex-direction: column;
    width: 100%;
  }
  .login-side {
    width: 100%;
    padding: 28px 24px;
  }
  .side-features {
    display: none;
  }
  .login-form-panel {
    padding: 28px 20px;
  }
  }
</style>
