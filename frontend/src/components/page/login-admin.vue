<template>
    <div class="admin-login-page">
        <div class="admin-login-card">
            <div class="card-badge">管理后台</div>
            <h1 class="login-title">校园二手集市 · 运营管理</h1>
            <p class="login-subtitle">仅限授权管理员登录，用于实名审核、纠纷裁决与内容监管</p>

            <el-form ref="form" :model="userForm" label-position="top">
                <el-form-item label="管理员账号">
                    <el-input
                        placeholder="请输入管理员账号"
                        v-model="userForm.accountNumber"
                        size="large"
                        clearable>
                        <template #prefix>
                            <el-icon><UserFilled /></el-icon>
                        </template>
                    </el-input>
                </el-form-item>
                <el-form-item label="管理员密码">
                    <el-input
                        placeholder="请输入管理员密码"
                        v-model="userForm.adminPassword"
                        size="large"
                        @keyup.enter="login"
                        show-password>
                        <template #prefix>
                            <el-icon><Lock /></el-icon>
                        </template>
                    </el-input>
                </el-form-item>
                <el-button type="primary" size="large" @click="login" class="login-btn">
                    登录管理后台
                </el-button>
                <div class="other-submit">
                    <router-link to="/login" class="back-link">← 返回普通用户登录</router-link>
                </div>
            </el-form>
        </div>
    </div>
</template>

<script>
    import { setAdminToken } from '../../utils/auth';

    export default {
        name: "login",
        data() {
            return {
                userForm: {
                    accountNumber: '',
                    adminPassword: ''
                }
            };
        },
        methods: {
            login() {
                this.$api.adminLogin({
                    accountNumber: this.userForm.accountNumber,
                    adminPassword: this.userForm.adminPassword
                }).then(res => {
                    if (res.status_code === 1 && res.data) {
                        const admin = res.data.admin || res.data;
                        if (res.data.token) {
                            setAdminToken(res.data.token);
                        }
                        this.$sta.isLogin = true;
                        this.$sta.adminName = admin.adminName;
                        this.$router.replace({path:'/platform-admin'});
                    } else {
                        this.$message.error(res.msg || '登录失败，账号或密码错误！');
                    }
                });
            }
        }
    }
</script>

<style scoped>
    .admin-login-page {
        display: flex;
        justify-content: center;
        align-items: center;
        min-height: 100vh;
        padding: 24px 16px;
        background-color: var(--campus-bg, #f6f7f5);
    }

    .admin-login-card {
        width: 420px;
        max-width: 100%;
        background: #ffffff;
        border: 1px solid var(--campus-border, #e5e8e4);
        border-radius: 14px;
        box-shadow: var(--campus-shadow-sm);
        padding: 36px 34px 30px;
    }

    .card-badge {
        display: inline-block;
        padding: 3px 10px;
        border-radius: 6px;
        font-size: 12px;
        font-weight: 600;
        color: var(--campus-primary, #137963);
        background: var(--campus-primary-soft, #ecf5f2);
        margin-bottom: 12px;
    }

    .login-title {
        margin: 0 0 6px;
        font-weight: 700;
        font-size: 20px;
        color: var(--campus-text, #1c2420);
    }

    .login-subtitle {
        margin: 0 0 24px;
        font-size: 13px;
        color: var(--campus-text-muted, #86918b);
        line-height: 1.5;
    }

    .login-btn {
        width: 100%;
        margin-top: 6px;
        height: 42px;
        border-radius: 8px;
    }

    .other-submit {
        margin-top: 18px;
        text-align: center;
    }

    .back-link {
        color: var(--campus-text-secondary, #525e58);
        font-size: 13.5px;
        text-decoration: none;
    }

    .back-link:hover {
        color: var(--campus-primary, #137963);
    }
</style>
