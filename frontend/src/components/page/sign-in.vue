<template>
  <div class="auth-page">
    <div class="auth-shell">
      <div class="auth-aside">
        <div class="aside-brand">
          <span class="aside-logo"><el-icon><School /></el-icon></span>
          <span>校园二手集市</span>
        </div>
        <h2 class="aside-headline">加入本校<br />闲置流转社区</h2>
        <p class="aside-desc">
          填写校园邮箱前缀即可直连校内邮箱后缀完成验证注册，开启安全透明的校内二手交易。
        </p>
        <div class="aside-steps">
          <div class="step-item">
            <span class="step-num">1</span>
            <div>
              <div class="step-title">校园邮箱验证</div>
              <div class="step-sub">直连 @campus.edu.cn 后缀获取 6 位验证码</div>
            </div>
          </div>
          <div class="step-item">
            <span class="step-num">2</span>
            <div>
              <div class="step-title">实名认证准入</div>
              <div class="step-sub">登录后提交校园卡审核，解锁发布与下单</div>
            </div>
          </div>
          <div class="step-item">
            <span class="step-num">3</span>
            <div>
              <div class="step-title">校内当面自提</div>
              <div class="step-sub">初始享 100 信用分，良好履约持续加分</div>
            </div>
          </div>
        </div>
      </div>

      <div class="auth-main">
        <div class="form-head">
          <h1>校园用户注册</h1>
          <p>仅限本校师生凭校园邮箱验证注册</p>
        </div>

        <el-form :model="userInfo" label-position="top">
          <el-row :gutter="14">
            <el-col :xs="24" :sm="12">
              <el-form-item label="昵称" required>
                <el-input placeholder="请输入昵称" maxlength="32" v-model="userInfo.nickname" clearable>
                  <template #prefix><el-icon><UserFilled /></el-icon></template>
                </el-input>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="手机号（登录账号）" required>
                <el-input
                  placeholder="11 位手机号"
                  maxlength="11"
                  v-model="userInfo.accountNumber"
                  @input="userInfo.accountNumber = userInfo.accountNumber.replace(/[^\d]/g, '')"
                  clearable>
                  <template #prefix><el-icon><Phone /></el-icon></template>
                </el-input>
              </el-form-item>
            </el-col>
          </el-row>

          <el-row :gutter="14">
            <el-col :xs="24" :sm="12">
              <el-form-item label="学号 / 工号" required>
                <el-input placeholder="如 2022010088" maxlength="32" v-model="userInfo.studentNo" clearable>
                  <template #prefix><el-icon><Postcard /></el-icon></template>
                </el-input>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="所属院系">
                <el-input placeholder="如 计算机学院" maxlength="64" v-model="userInfo.college" clearable>
                  <template #prefix><el-icon><OfficeBuilding /></el-icon></template>
                </el-input>
              </el-form-item>
            </el-col>
          </el-row>

          <el-form-item label="校园邮箱" required>
            <el-input
              placeholder="输入邮箱前缀（自动拼接后缀），如 xiaoxin"
              maxlength="48"
              v-model="emailPrefix"
              clearable
              class="campus-email-input">
              <template #prefix><el-icon><Message /></el-icon></template>
              <template #append>
                <el-select v-model="emailSuffix" class="email-suffix-select">
                  <el-option v-for="s in emailSuffixes" :key="s" :label="s" :value="s" />
                </el-select>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item label="邮箱验证码" required>
            <div class="code-row">
              <el-input
                placeholder="请输入 6 位验证码"
                maxlength="6"
                v-model="userInfo.verifyCode"
                clearable>
                <template #prefix><el-icon><Key /></el-icon></template>
              </el-input>
              <el-button
                type="primary"
                plain
                :disabled="countdown > 0 || sendingCode"
                :loading="sendingCode"
                @click="handleSendCode"
                class="send-btn">
                {{ countdown > 0 ? `${countdown}s 后重发` : '发送验证码' }}
              </el-button>
            </div>
          </el-form-item>

          <el-alert
            v-if="devCodeTip"
            :title="`开发模式验证码：${devCodeTip}（已自动填入，5 分钟内有效）`"
            type="success"
            :closable="false"
            show-icon
            style="margin-bottom: 14px;" />

          <el-row :gutter="14">
            <el-col :xs="24" :sm="12">
              <el-form-item label="登录密码" required>
                <el-input
                  placeholder="6-32 位密码"
                  show-password
                  maxlength="32"
                  v-model="userInfo.userPassword"
                  clearable>
                  <template #prefix><el-icon><Lock /></el-icon></template>
                </el-input>
              </el-form-item>
            </el-col>
            <el-col :xs="24" :sm="12">
              <el-form-item label="确认密码" required>
                <el-input
                  placeholder="再次输入密码"
                  show-password
                  maxlength="32"
                  v-model="userPassword2"
                  @keyup.enter="signIn"
                  clearable>
                  <template #prefix><el-icon><Lock /></el-icon></template>
                </el-input>
              </el-form-item>
            </el-col>
          </el-row>

          <el-button
            type="primary"
            size="large"
            :loading="submitting"
            @click="signIn"
            class="submit-btn">
            完成注册
          </el-button>

          <div class="login-container">
            <span>已有校园账号？</span>
            <span @click="toLogin" class="login-text">立即去登录</span>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'sign-in',
  data() {
    return {
      userPassword2: '',
      submitting: false,
      sendingCode: false,
      countdown: 0,
      timer: null,
      devCodeTip: '',
      emailPrefix: '',
      emailSuffix: '@campus.edu.cn',
      emailSuffixes: ['@campus.edu.cn', '@stu.edu.cn', '@edu.cn'],
      userInfo: {
        accountNumber: '',
        userPassword: '',
        nickname: '',
        studentNo: '',
        college: '',
        verifyCode: ''
      }
    };
  },
  beforeUnmount() {
    if (this.timer) {
      clearInterval(this.timer);
      this.timer = null;
    }
  },
  methods: {
    toLogin() {
      this.$router.replace({ path: '/login' });
    },
    buildFullCampusEmail() {
      const raw = (this.emailPrefix || '').trim();
      if (!raw) return '';
      if (raw.includes('@')) {
        return raw.toLowerCase();
      }
      return `${raw}${this.emailSuffix}`.toLowerCase();
    },
    handleSendCode() {
      const email = this.buildFullCampusEmail();
      if (!email) {
        this.$message.warning('请先填写校园邮箱前缀');
        return;
      }
      this.sendingCode = true;
      this.$api.sendVerifyCode({
        campusEmail: email,
        scene: 'register'
      }).then(res => {
        this.sendingCode = false;
        if (res.status_code === 1 && res.data) {
          this.$message.success(res.data.message || '验证码已发送');
          if (res.data.devCode) {
            this.devCodeTip = res.data.devCode;
            this.userInfo.verifyCode = res.data.devCode;
          }
          this.countdown = 60;
          if (this.timer) clearInterval(this.timer);
          this.timer = setInterval(() => {
            this.countdown--;
            if (this.countdown <= 0) {
              clearInterval(this.timer);
              this.timer = null;
            }
          }, 1000);
        } else {
          this.$message.error(res.msg || '发送验证码失败');
        }
      }).catch(() => {
        this.sendingCode = false;
        this.$message.error('网络异常，请稍后重试');
      });
    },
    signIn() {
      const f = this.userInfo;
      const fullEmail = this.buildFullCampusEmail();
      if (!f.nickname || !f.accountNumber || !f.studentNo || !fullEmail || !f.verifyCode || !f.userPassword) {
        this.$message.error('请完整填写所有必填注册信息');
        return;
      }
      if (f.accountNumber.length !== 11) {
        this.$message.error('手机号长度必须为 11 位');
        return;
      }
      if (f.studentNo.trim().length < 4) {
        this.$message.error('学号/工号长度需至少 4 位');
        return;
      }
      if (f.userPassword.length < 6) {
        this.$message.error('密码长度需在 6 到 32 位之间');
        return;
      }
      if (f.userPassword !== this.userPassword2) {
        this.$message.error('两次输入的密码不一致');
        return;
      }

      this.submitting = true;
      this.$api.signIn({
        accountNumber: f.accountNumber.trim(),
        userPassword: f.userPassword,
        nickname: f.nickname.trim(),
        studentNo: f.studentNo.trim(),
        campusEmail: fullEmail,
        college: f.college ? f.college.trim() : '',
        verifyCode: f.verifyCode.trim()
      }).then(res => {
        this.submitting = false;
        if (res.status_code === 1) {
          this.$message.success('注册成功！请登录并完成校园实名认证即可发布或下单');
          this.$router.replace({ path: '/login' });
        } else {
          this.$message.error(res.msg || '注册失败，请检查账号或验证码');
        }
      }).catch(() => {
        this.submitting = false;
        this.$message.error('注册失败，网络异常');
      });
    }
  }
};
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  background-color: var(--campus-bg, #f6f7f5);
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 24px 16px;
}

.auth-shell {
  width: 920px;
  max-width: 100%;
  background: #ffffff;
  border: 1px solid var(--campus-border, #e5e8e4);
  border-radius: 16px;
  box-shadow: var(--campus-shadow-md);
  display: grid;
  grid-template-columns: 310px 1fr;
  overflow: hidden;
}

.auth-aside {
  background-color: #12483c;
  color: #edf5f2;
  padding: 36px 28px;
  display: flex;
  flex-direction: column;
}

.aside-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
  color: #ffffff;
}

.aside-logo {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.14);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 17px;
}

.aside-headline {
  margin: 30px 0 12px;
  font-size: 24px;
  line-height: 1.38;
  font-weight: 700;
  color: #ffffff;
}

.aside-desc {
  margin: 0 0 28px;
  font-size: 13.5px;
  line-height: 1.65;
  color: rgba(237, 245, 242, 0.8);
}

.aside-steps {
  margin-top: auto;
  padding-top: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.14);
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.step-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
}

.step-num {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.16);
  color: #ffffff;
  font-size: 12px;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  margin-top: 1px;
}

.step-title {
  font-size: 13.5px;
  font-weight: 600;
  color: #ffffff;
}

.step-sub {
  font-size: 12px;
  color: rgba(237, 245, 242, 0.72);
  margin-top: 2px;
}

.auth-main {
  padding: 32px 36px 28px;
}

.form-head h1 {
  margin: 0 0 4px;
  font-size: 21px;
  font-weight: 700;
  color: var(--campus-text, #1c2420);
}

.form-head p {
  margin: 0 0 18px;
  font-size: 13px;
  color: var(--campus-text-muted, #86918b);
}

.code-row {
  display: flex;
  gap: 10px;
  width: 100%;
}

.send-btn {
  flex-shrink: 0;
  min-width: 112px;
}

.submit-btn {
  width: 100%;
  margin-top: 6px;
  height: 42px;
  border-radius: 8px;
  font-size: 15px;
}

.login-container {
  margin-top: 14px;
  text-align: center;
  font-size: 13.5px;
  color: var(--campus-text-secondary, #525e58);
}

.login-text {
  color: var(--campus-primary, #137963);
  cursor: pointer;
  margin-left: 4px;
  font-weight: 600;
}

.login-text:hover {
  text-decoration: underline;
}

@media (max-width: 820px) {
  .auth-shell {
    grid-template-columns: 1fr;
    max-width: 520px;
  }

  .auth-aside {
    display: none;
  }

  .auth-main {
    padding: 26px 22px;
  }
}
</style>
