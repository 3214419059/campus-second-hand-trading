<template>
    <div class="header">
        <div class="header-container">
            <div class="app-name">
                <router-link to="/">
                    <span class="brand-mark">
                        <el-icon><School /></el-icon>
                    </span>
                    <span class="brand-text">校园二手集市</span>
                </router-link>
            </div>
            <div class="search-container">
                <el-input
                    placeholder="搜索教材、数码、宿舍好物..."
                    v-model="searchValue"
                    @keyup.enter="searchIdle"
                    prefix-icon="Search"
                    clearable
                    class="header-search-input">
                    <template #append>
                        <el-button @click="searchIdle">搜索</el-button>
                    </template>
                </el-input>
            </div>
            <div class="action-buttons">
                <button
                    type="button"
                    class="nav-link-btn"
                    :class="{ active: $route.path === '/index' || $route.path === '/' }"
                    @click="$router.push('/index')">
                    闲置集市
                </button>
                <button
                    type="button"
                    class="nav-link-btn wanted-link"
                    :class="{ active: $route.path === '/wanted' }"
                    @click="toWanted">
                    求购广场
                </button>
                <el-badge
                    :value="$globalData.unreadCount"
                    :hidden="!isLogin || !$globalData.unreadCount"
                    :max="99"
                    class="message-badge-wrap">
                    <button
                        type="button"
                        class="nav-link-btn"
                        :class="{ active: $route.path === '/message' }"
                        @click="toMessage">
                        <el-icon><Bell /></el-icon>
                        <span>消息</span>
                    </button>
                </el-badge>

                <el-button type="primary" icon="Plus" class="publish-btn" @click="toRelease">发布闲置</el-button>

                <router-link v-if="!isLogin" class="login-btn" to="/login">
                    登录 / 注册
                </router-link>

                <el-dropdown trigger="click" v-else class="user-dropdown">
                    <div class="user-info">
                        <el-avatar :size="30" :src="avatarValue ? avatarValue : avatar" class="user-avatar"></el-avatar>
                        <div class="user-name">{{ nicknameValue ? nicknameValue : nickname }}</div>
                    </div>
                    <template #dropdown>
                        <el-dropdown-menu class="dropdown-menu">
                            <el-dropdown-item @click="toMe">
                                <div class="dropdown-item">
                                    <el-icon><UserFilled /></el-icon> 个人中心
                                </div>
                            </el-dropdown-item>
                            <el-dropdown-item @click="toMyProfile">
                                <div class="dropdown-item">
                                    <el-icon><Medal /></el-icon> 我的主页
                                </div>
                            </el-dropdown-item>
                            <el-dropdown-item divided @click="loginOut">
                                <div class="dropdown-item logout">
                                    <el-icon><SwitchButton /></el-icon> 退出登录
                                </div>
                            </el-dropdown-item>
                        </el-dropdown-menu>
                    </template>
                </el-dropdown>
            </div>
        </div>
    </div>
</template>

<script>
    import { ElNotification } from 'element-plus';
    import { getUserToken, clearUserToken, getCurrentUserId } from '../../utils/auth';
    import wsClient from '../../utils/wsClient';
    import bus from './bus';

    export default {
        name: 'Header',
        props: ['searchInput', 'nicknameValue', 'avatarValue'],
        data() {
            return {
                searchValue: this.searchInput || '',
                nickname: '登录',
                avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png',
                isLogin: false,
                unreadTimer: null
            };
        },
        watch: {
            searchInput(val) {
                this.searchValue = val || '';
            }
        },
        created() {
            if (!this.$globalData.userInfo.nickname) {
                if (getUserToken()) {
                    this.$api.getUserInfo().then(res => {
                        if (res.status_code === 1 && res.data) {
                            this.nickname = res.data.nickname;
                            this.avatar = res.data.avatar;
                            if (res.data.signInTime) {
                                res.data.signInTime = res.data.signInTime.substring(0, 10);
                            }
                            this.$globalData.userInfo = res.data;
                            this.isLogin = true;
                            this.initRealtimePush();
                        }
                    }).catch(() => {});
                }
            } else {
                this.nickname = this.$globalData.userInfo.nickname;
                this.avatar = this.$globalData.userInfo.avatar;
                this.isLogin = true;
                this.initRealtimePush();
            }
            bus.$on('refresh-unread', this.fetchUnreadSummary);
            bus.$on('ws-notification', this.handleWsNotification);
            bus.$on('ws-chat-message', this.handleWsChatMessage);
            bus.$on('auth-cleared', this.resetLocalAuth);
        },
        beforeUnmount() {
            bus.$off('refresh-unread', this.fetchUnreadSummary);
            bus.$off('ws-notification', this.handleWsNotification);
            bus.$off('ws-chat-message', this.handleWsChatMessage);
            bus.$off('auth-cleared', this.resetLocalAuth);
            if (this.unreadTimer) {
                clearInterval(this.unreadTimer);
                this.unreadTimer = null;
            }
        },
        methods: {
            initRealtimePush() {
                wsClient.connect();
                this.fetchUnreadSummary();
                this.startUnreadPolling();
            },
            fetchUnreadSummary() {
                if (!getUserToken()) {
                    this.$globalData.unreadCount = 0;
                    return;
                }
                this.$api.getUnreadSummary().then(res => {
                    if (res.status_code === 1 && res.data) {
                        this.$globalData.unreadSummary = res.data;
                        this.$globalData.unreadCount = Number(res.data.totalUnread || 0);
                    }
                }).catch(() => {
                    // 兜底兼容旧接口
                    this.$api.getChatUnreadCount().then(r => {
                        if (r.status_code === 1) {
                            this.$globalData.unreadCount = Number(r.data || 0);
                        }
                    }).catch(() => {});
                });
            },
            handleWsNotification(n) {
                this.fetchUnreadSummary();
                const typeMap = {
                    ORDER: 'warning',
                    REVIEW: 'success',
                    CONSULT: 'info',
                    SYSTEM: 'info'
                };
                ElNotification({
                    title: n.title || '收到新消息提醒',
                    message: n.content || '',
                    type: typeMap[n.type] || 'info',
                    duration: 5000,
                    onClick: () => {
                        if (n.id) {
                            this.$api.markNotificationRead(n.id).then(() => this.fetchUnreadSummary()).catch(() => {});
                        }
                        if (n.relatedUrl) {
                            this.$router.push(n.relatedUrl);
                        } else {
                            this.$router.push('/message');
                        }
                    }
                });
            },
            handleWsChatMessage(msg) {
                const myId = getCurrentUserId();
                if (!msg || String(msg.senderId) === String(myId)) {
                    return;
                }
                this.fetchUnreadSummary();
                // 不在消息页时弹出实时新咨询私信提醒
                if (this.$route.path !== '/message') {
                    const senderName = (msg.sender && msg.sender.nickname) || '校园同学';
                    let preview = msg.content || '';
                    if (msg.msgType === 4) {
                        try {
                            const obj = JSON.parse(preview);
                            preview = `[发起议价] 期望成交价 ¥${obj.price}`;
                        } catch (e) {
                            preview = '[收到议价请求]';
                        }
                    } else if (msg.msgType === 3) {
                        preview = `[校内自提约定] ${preview}`;
                    }
                    ElNotification({
                        title: `新咨询私信 · ${senderName}`,
                        message: preview,
                        type: 'info',
                        duration: 4500,
                        onClick: () => {
                            this.$router.push({
                                path: '/message',
                                query: {
                                    peerId: msg.senderId,
                                    idleId: msg.idleId || undefined
                                }
                            });
                        }
                    });
                }
            },
            startUnreadPolling() {
                if (this.unreadTimer) clearInterval(this.unreadTimer);
                this.unreadTimer = setInterval(() => {
                    if (getUserToken()) {
                        this.fetchUnreadSummary();
                    }
                }, 25000);
            },
            searchIdle() {
                const kw = (this.searchValue || '').trim();
                if (kw !== '') {
                    this.$router.push({ path: '/search', query: { searchValue: kw, page: 1 } });
                } else {
                    this.$message.warning('请输入搜索关键词');
                }
            },
            toMe() {
                if ('/me' !== this.$route.path) {
                    this.$router.push({ path: '/me' });
                }
            },
            toMyProfile() {
                const uid = this.$globalData.userInfo.id || getCurrentUserId();
                if (uid) {
                    this.$router.push({ path: '/user-profile', query: { userId: uid } });
                }
            },
            toWanted() {
                if ('/wanted' !== this.$route.path) {
                    this.$router.push({ path: '/wanted' });
                }
            },
            toMessage() {
                if ('/message' !== this.$route.path) {
                    this.$router.push({ path: '/message' });
                }
            },
            toRelease() {
                if ('/release' !== this.$route.path) {
                    this.$router.push({ path: '/release' });
                }
            },
            loginOut() {
                this.$api.logout().then(res => {
                    this.resetLocalAuth();
                    if (res.status_code === 1) {
                        this.$message.success('退出登录成功');
                        if ('/index' === this.$route.path) {
                            this.$router.go(0);
                        } else {
                            this.$router.push({ path: '/index' });
                        }
                    } else {
                        this.$message.warning('已清除本地登录状态');
                        this.$router.push({ path: '/login' });
                    }
                }).catch(() => {
                    this.resetLocalAuth();
                    this.$router.push({ path: '/login' });
                });
            },
            resetLocalAuth() {
                wsClient.disconnect();
                clearUserToken();
                this.$globalData.userInfo = { nickname: '' };
                this.$globalData.unreadCount = 0;
                this.$globalData.unreadSummary = {
                    chatUnread: 0, consultUnread: 0, orderUnread: 0,
                    reviewUnread: 0, systemUnread: 0, notificationUnread: 0, totalUnread: 0
                };
                this.isLogin = false;
                if (this.unreadTimer) {
                    clearInterval(this.unreadTimer);
                    this.unreadTimer = null;
                }
            }
        }
    };
</script>

<style scoped>
    .header {
        position: fixed;
        top: 0;
        left: 0;
        right: 0;
        width: 100%;
        height: 64px;
        background: rgba(255, 255, 255, 0.96);
        backdrop-filter: blur(8px);
        display: flex;
        justify-content: center;
        border-bottom: 1px solid var(--campus-border, #e5e8e4);
        z-index: 1000;
    }

    .header-container {
        width: 1200px;
        max-width: calc(100% - 32px);
        height: 100%;
        display: flex;
        align-items: center;
        justify-content: space-between;
        gap: 16px;
    }

    .app-name {
        flex-shrink: 0;
    }

    .app-name a {
        color: var(--campus-text, #1c2420);
        font-size: 17px;
        font-weight: 700;
        letter-spacing: -0.2px;
        text-decoration: none;
        display: flex;
        align-items: center;
        gap: 9px;
    }

    .brand-mark {
        width: 32px;
        height: 32px;
        border-radius: 9px;
        background: var(--campus-primary, #137963);
        color: #ffffff;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        font-size: 17px;
    }

    .search-container {
        flex: 1;
        max-width: 400px;
    }

    .header-search-input :deep(.el-input__wrapper) {
        background-color: var(--campus-surface-muted, #f2f4f2);
        box-shadow: none;
        border-radius: 8px 0 0 8px;
    }

    .header-search-input :deep(.el-input__wrapper.is-focus) {
        background-color: #ffffff;
    }

    .header-search-input :deep(.el-input-group__append) {
        background-color: var(--campus-surface-muted, #f2f4f2);
        border: none;
        box-shadow: none;
        border-radius: 0 8px 8px 0;
        color: var(--campus-text-secondary, #525e58);
        padding: 0 14px;
    }

    .header-search-input :deep(.el-input-group__append:hover) {
        color: var(--campus-primary, #137963);
    }

    .action-buttons {
        display: flex;
        align-items: center;
        flex-shrink: 0;
        gap: 6px;
    }

    .nav-link-btn {
        border: none;
        background: transparent;
        color: var(--campus-text-secondary, #525e58);
        font-size: 14px;
        font-weight: 500;
        padding: 7px 11px;
        border-radius: 8px;
        cursor: pointer;
        display: inline-flex;
        align-items: center;
        gap: 4px;
        transition: background-color 0.16s ease, color 0.16s ease;
    }

    .nav-link-btn:hover {
        background-color: var(--campus-surface-muted, #f2f4f2);
        color: var(--campus-text, #1c2420);
    }

    .nav-link-btn.active {
        color: var(--campus-primary, #137963);
        background-color: var(--campus-primary-soft, #ecf5f2);
        font-weight: 600;
    }

    .publish-btn {
        border-radius: 8px;
        margin-left: 4px;
        padding: 8px 14px;
    }

    .message-badge-wrap :deep(.el-badge__content.is-fixed) {
        top: 5px;
        right: 9px;
    }

    .login-btn {
        font-size: 14px;
        font-weight: 500;
        color: var(--campus-primary, #137963);
        text-decoration: none;
        padding: 7px 12px;
        border-radius: 8px;
        border: 1px solid var(--campus-primary-border, #c5e3da);
        background-color: var(--campus-primary-soft, #ecf5f2);
        margin-left: 4px;
        transition: all 0.16s ease;
    }

    .login-btn:hover {
        background-color: #dff0ea;
    }

    .user-dropdown {
        cursor: pointer;
        margin-left: 4px;
    }

    .user-info {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 4px 10px 4px 5px;
        border-radius: 999px;
        border: 1px solid var(--campus-border, #e5e8e4);
        background-color: #ffffff;
        transition: border-color 0.16s ease, background-color 0.16s ease;
    }

    .user-info:hover {
        border-color: var(--campus-border-strong, #d5dad4);
        background-color: var(--campus-surface-muted, #f2f4f2);
    }

    .user-name {
        font-size: 13px;
        font-weight: 600;
        color: var(--campus-text, #1c2420);
        max-width: 86px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
    }

    .user-avatar {
        border: 1px solid var(--campus-border, #e5e8e4);
    }

    .dropdown-menu {
        min-width: 132px;
    }

    .dropdown-item {
        display: flex;
        align-items: center;
        gap: 6px;
        font-size: 14px;
    }

    .logout {
        color: #d14334;
    }

    @media (max-width: 992px) {
        .search-container {
            max-width: 240px;
        }
        .nav-link-btn {
            padding: 7px 8px;
            font-size: 13px;
        }
    }

    @media (max-width: 768px) {
        .brand-text, .wanted-link {
            display: none;
        }
        .search-container {
            max-width: 180px;
        }
    }
</style>
