<template>
  <div class="auth-page">
    <div class="auth-shell">
      <div class="auth-aside">
        <div class="aside-brand">
          <span class="aside-logo"><el-icon><School /></el-icon></span>
          <span>校园二手集市</span>
        </div>
        <h2 class="aside-headline">把闲置留给<br />下一位同学</h2>
        <p class="aside-desc">
          面向本校师生的校内二手流转空间。不用寄快递，下课顺路在图书馆、宿舍楼下就能当面验货交接。
        </p>
        <ul class="aside-points">
          <li>
            <span class="point-dot"></span>
            <span>校园邮箱与实名认证双重核验，买卖双方身份可信</span>
          </li>
          <li>
            <span class="point-dot"></span>
            <span>站内实时议价、接单锁货与双向信用评价体系</span>
          </li>
          <li>
            <span class="point-dot"></span>
            <span>信用分 ≥ 60 分方可上架发布，保障交易体验</span>
          </li>
        </ul>
      </div>

      <div class="auth-main">
        <div class="form-head">
          <h1>账号登录</h1>
          <p>使用手机号、学号或校园邮箱进入集市</p>
        </div>

        <el-tabs v-model="loginTab" class="auth-tabs">
          <!-- 密码登录 -->
          <el-tab-pane label="密码登录" name="PASSWORD">
            <el-form :model="pwdForm" label-position="top" @submit.prevent="handleLogin">
              <el-form-item label="账号">
                <el-input
                  v-model="pwdForm.accountNumber"
                  placeholder="手机号 / 学号 / 校园邮箱"
                  size="large"
                  clearable>
                  <template #prefix>
                    <el-icon><UserFilled /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item label="登录密码">
                <el-input
                  v-model="pwdForm.userPassword"
                  placeholder="请输入登录密码"
                  size="large"
                  show-password
                  @keyup.enter="handleLogin">
                  <template #prefix>
                    <el-icon><Lock /></el-icon>
                  </template>
                </el-input>
              </el-form-item>
            </el-form>
          </el-tab-pane>

          <!-- 校园邮箱验证码登录 -->
          <el-tab-pane label="校园邮箱验证码" name="CODE">
            <el-form :model="codeForm" label-position="top" @submit.prevent="handleLogin">
              <el-form-item label="校园邮箱">
                <el-input
                  v-model="codeForm.emailPrefix"
                  placeholder="输入邮箱前缀，如 xiaoxin"
                  size="large"
                  clearable
                  class="campus-email-input">
                  <template #prefix>
                    <el-icon><Message /></el-icon>
                  </template>
                  <template #append>
                    <el-select v-model="codeForm.emailSuffix" class="email-suffix-select" size="large">
                      <el-option v-for="s in emailSuffixes" :key="s" :label="s" :value="s" />
                    </el-select>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item label="邮箱验证码">
                <div class="verify-code-row">
                  <el-input
                    v-model="codeForm.verifyCode"
                    placeholder="6 位数字验证码"
                    maxlength="6"
                    size="large"
                    @keyup.enter="handleLogin">
                    <template #prefix>
                      <el-icon><Key /></el-icon>
                    </template>
                  </el-input>
                  <el-button
                    type="primary"
                    plain
                    size="large"
                    :disabled="countdown > 0 || sendingCode"
                    :loading="sendingCode"
                    @click="handleSendCode"
                    class="send-code-btn">
                    {{ countdown > 0 ? `${countdown}s 后重发` : '获取验证码' }}
                  </el-button>
                </div>
              </el-form-item>
              <el-alert
                v-if="devCodeTip"
                :title="`开发模式验证码：${devCodeTip}（已自动填入，5 分钟内有效）`"
                type="success"
                :closable="false"
                show-icon
                class="dev-code-alert" />
            </el-form>
          </el-tab-pane>
        </el-tabs>

        <el-button
          type="primary"
          size="large"
          :loading="submitting"
          @click="handleLogin"
          class="submit-btn">
          立即登录
        </el-button>

        <div class="auth-links">
          <router-link to="/sign-in" class="link-primary">没有账号？去注册</router-link>
          <div class="auth-links-right">
            <router-link to="/login-admin" class="link-muted">管理后台</router-link>
            <span class="sep">·</span>
            <button type="button" class="link-muted as-btn" @click="toIndex">先逛逛集市</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { setUserToken } from '../../utils/auth';

export default {
  name: 'login',
  data() {
    return {
      loginTab: 'PASSWORD',
      submitting: false,
      sendingCode: false,
      countdown: 0,
      timer: null,
      devCodeTip: '',
      emailSuffixes: ['@campus.edu.cn', '@stu.edu.cn', '@edu.cn'],
      pwdForm: {
        accountNumber: '',
        userPassword: ''
      },
      codeForm: {
        emailPrefix: '',
        emailSuffix: '@campus.edu.cn',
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
    buildFullCampusEmail() {
      const raw = (this.codeForm.emailPrefix || '').trim();
      if (!raw) return '';
      if (raw.includes('@')) {
        return raw.toLowerCase();
      }
      return `${raw}${this.codeForm.emailSuffix}`.toLowerCase();
    },
    handleSendCode() {
      const email = this.buildFullCampusEmail();
      if (!email) {
        this.$message.warning('请先输入校园邮箱前缀');
        return;
      }
      this.sendingCode = true;
      this.$api.sendVerifyCode({
        campusEmail: email,
        scene: 'login'
      }).then(res => {
        this.sendingCode = false;
        if (res.status_code === 1 && res.data) {
          this.$message.success(res.data.message || '验证码已发送');
          if (res.data.devCode) {
            this.devCodeTip = res.data.devCode;
            this.codeForm.verifyCode = res.data.devCode;
          }
          this.startCountdown();
        } else {
          this.$message.error(res.msg || '验证码发送失败');
        }
      }).catch(() => {
        this.sendingCode = false;
        this.$message.error('网络异常，请稍后重试');
      });
    },
    startCountdown() {
      this.countdown = 60;
      if (this.timer) clearInterval(this.timer);
      this.timer = setInterval(() => {
        this.countdown--;
        if (this.countdown <= 0) {
          clearInterval(this.timer);
          this.timer = null;
        }
      }, 1000);
    },
    handleLogin() {
      let payload;
      if (this.loginTab === 'CODE') {
        const email = this.buildFullCampusEmail();
        const code = (this.codeForm.verifyCode || '').trim();
        if (!email || !code) {
          this.$message.warning('请填写校园邮箱和验证码');
          return;
        }
        payload = {
          loginType: 'CODE',
          accountNumber: email,
          verifyCode: code
        };
      } else {
        const account = (this.pwdForm.accountNumber || '').trim();
        if (!account || !this.pwdForm.userPassword) {
          this.$message.warning('请填写账号和密码');
          return;
        }
        payload = {
          loginType: 'PASSWORD',
          accountNumber: account,
          userPassword: this.pwdForm.userPassword
        };
      }

      this.submitting = true;
      this.$api.userLogin(payload).then(res => {
        this.submitting = false;
        if (res.status_code === 1 && res.data) {
          const user = res.data.user || res.data;
          if (res.data.token) {
            setUserToken(res.data.token);
          }
          if (user.signInTime) {
            user.signInTime = user.signInTime.substring(0, 10);
          }
          this.$globalData.userInfo = user;
          this.$message.success(`欢迎回来，${user.nickname}`);
          this.$router.replace({ path: '/index' });
        } else {
          this.$message.error(res.msg || '登录失败，请检查凭证');
        }
      }).catch(() => {
        this.submitting = false;
        this.$message.error('登录请求失败，请检查网络连接');
      });
    },
    toIndex() {
      this.$router.replace({ path: '/index' });
    }
  }
};
</script>

<style scoped>
.auth-page {
  min-height: 100vh;
  background-color: var(--campus-bg, #f6f7f5);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px 16px;
}

.auth-shell {
  width: 860px;
  max-width: 100%;
  background: #ffffff;
  border: 1px solid var(--campus-border, #e5e8e4);
  border-radius: 16px;
  box-shadow: var(--campus-shadow-md);
  display: grid;
  grid-template-columns: 330px 1fr;
  overflow: hidden;
}

.auth-aside {
  background-color: #12483c;
  color: #edf5f2;
  padding: 40px 32px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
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
  margin: 34px 0 14px;
  font-size: 26px;
  line-height: 1.38;
  font-weight: 700;
  color: #ffffff;
  letter-spacing: -0.3px;
}

.aside-desc {
  margin: 0 0 28px;
  font-size: 13.5px;
  line-height: 1.7;
  color: rgba(237, 245, 242, 0.8);
}

.aside-points {
  list-style: none;
  padding: 20px 0 0;
  margin: auto 0 0;
  border-top: 1px solid rgba(255, 255, 255, 0.14);
  display: flex;
  flex-direction: column;
  gap: 12px;
  font-size: 13px;
  line-height: 1.5;
  color: rgba(237, 245, 242, 0.88);
}

.aside-points li {
  display: flex;
  align-items: flex-start;
  gap: 10px;
}

.point-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #6bd3ba;
  margin-top: 7px;
  flex-shrink: 0;
}

.auth-main {
  padding: 38px 40px 34px;
}

.form-head h1 {
  margin: 0 0 6px;
  font-size: 22px;
  font-weight: 700;
  color: var(--campus-text, #1c2420);
}

.form-head p {
  margin: 0 0 20px;
  font-size: 13.5px;
  color: var(--campus-text-muted, #86918b);
}

.auth-tabs :deep(.el-tabs__header) {
  margin-bottom: 18px;
}

.verify-code-row {
  display: flex;
  gap: 10px;
  width: 100%;
}

.send-code-btn {
  flex-shrink: 0;
  min-width: 118px;
}

.dev-code-alert {
  margin-bottom: 14px;
}

.submit-btn {
  width: 100%;
  margin-top: 6px;
  height: 44px;
  border-radius: 8px;
  font-size: 15px;
}

.auth-links {
  margin-top: 20px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-size: 13.5px;
}

.link-primary {
  color: var(--campus-primary, #137963);
  font-weight: 600;
  text-decoration: none;
}

.link-primary:hover {
  text-decoration: underline;
}

.auth-links-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.link-muted {
  color: var(--campus-text-secondary, #525e58);
  text-decoration: none;
  font-size: 13px;
}

.link-muted:hover {
  color: var(--campus-text, #1c2420);
}

.as-btn {
  border: none;
  background: transparent;
  padding: 0;
  cursor: pointer;
}

.sep {
  color: #c8d0cb;
}

@media (max-width: 780px) {
  .auth-shell {
    grid-template-columns: 1fr;
    max-width: 460px;
  }

  .auth-aside {
    display: none;
  }

  .auth-main {
    padding: 30px 24px;
  }
}
</style>
