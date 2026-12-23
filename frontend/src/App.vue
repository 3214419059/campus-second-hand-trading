<template>
  <router-view></router-view>
</template>

<script>
import { ElMessageBox } from 'element-plus';
import bus from './components/common/bus';
import wsClient from './utils/wsClient';
import { clearUserToken } from './utils/auth';

export default {
  name: 'App',
  data() {
    return {
      forceLogoutHandling: false
    };
  },
  created() {
    bus.$on('force-logout', this.handleForceLogout);
  },
  beforeUnmount() {
    bus.$off('force-logout', this.handleForceLogout);
  },
  methods: {
    handleForceLogout(reason) {
      if (this.forceLogoutHandling) {
        return;
      }
      this.forceLogoutHandling = true;

      wsClient.disconnect();
      clearUserToken();
      this.$globalData.userInfo = { nickname: '' };
      this.$globalData.unreadCount = 0;
      this.$globalData.unreadSummary = {
        chatUnread: 0,
        consultUnread: 0,
        orderUnread: 0,
        reviewUnread: 0,
        systemUnread: 0,
        notificationUnread: 0,
        totalUnread: 0
      };
      bus.$emit('auth-cleared');

      const message = reason || '您的账号已被强制下线，请重新登录';
      const currentPath = this.$route && this.$route.path;
      const isAdminPage = currentPath === '/platform-admin' || currentPath === '/login-admin';

      if (isAdminPage) {
        this.forceLogoutHandling = false;
        return;
      }

      ElMessageBox.alert(message, '强制下线通知', {
        confirmButtonText: '前往登录',
        type: 'error',
        showClose: false,
        closeOnClickModal: false,
        closeOnPressEscape: false
      }).finally(() => {
        this.forceLogoutHandling = false;
        if (this.$route.path !== '/login') {
          this.$router.replace('/login');
        }
      });
    }
  }
};
</script>

<style>
  html, body, #app {
    overflow: visible;
    background-color: var(--campus-bg, #f6f7f5);
  }
</style>
