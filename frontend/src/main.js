import { createApp, reactive } from 'vue';
import ElementPlus from 'element-plus';
import zhCn from 'element-plus/es/locale/lang/zh-cn';
import 'element-plus/dist/index.css';
import './styles/theme.css';
import * as ElementPlusIconsVue from '@element-plus/icons-vue';

import App from './App.vue';
import router from './router';
import api from './api/index.js';
import { getUserToken, getAdminToken, clearUserToken } from './utils/auth.js';

const app = createApp(App);

// 注册全部 Element Plus 图标组件
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component);
}

// 全局响应式状态
export const globalData = reactive({
  userInfo: {
    nickname: ''
  },
  unreadCount: 0,
  unreadSummary: {
    chatUnread: 0,
    consultUnread: 0,
    orderUnread: 0,
    reviewUnread: 0,
    systemUnread: 0,
    notificationUnread: 0,
    totalUnread: 0
  }
});

export const sta = reactive({
  isLogin: false,
  adminName: ''
});

app.config.globalProperties.$api = api;
app.config.globalProperties.$globalData = globalData;
app.config.globalProperties.$sta = sta;

app.use(ElementPlus, {
  locale: zhCn
});

router.beforeEach(async (to) => {
  if (to.meta && to.meta.title) {
    document.title = `${to.meta.title}`;
  }
  if (to.path === '/platform-admin' && !getAdminToken()) {
    return '/login-admin';
  }
  const nickname = globalData.userInfo.nickname;
  const needAuthPaths = ['/me', '/message', '/release', '/order'];
  if (!nickname && needAuthPaths.includes(to.path)) {
    if (!getUserToken()) {
      return '/login';
    }
    try {
      const res = await api.getUserInfo();
      if (res.status_code !== 1 || !res.data) {
        clearUserToken();
        return '/login';
      }
      if (res.data.signInTime) {
        res.data.signInTime = res.data.signInTime.substring(0, 10);
      }
      globalData.userInfo = res.data;
      return true;
    } catch (e) {
      return '/login';
    }
  }
  return true;
});

app.use(router);
app.mount('#app');
