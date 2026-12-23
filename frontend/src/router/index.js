import { createRouter, createWebHashHistory } from 'vue-router';

const routes = [
  {
    path: '/',
    redirect: '/index'
  },
  {
    path: '/index',
    component: () => import('../components/page/index.vue'),
    meta: { title: '校园二手交易平台' }
  },
  {
    path: '/search',
    component: () => import('../components/page/search.vue'),
    meta: { title: '闲置检索 | 校园二手交易平台' }
  },
  {
    path: '/wanted',
    component: () => import('../components/page/wanted.vue'),
    meta: { title: '校内求购广场 | 校园二手交易平台' }
  },
  {
    path: '/me',
    component: () => import('../components/page/me.vue'),
    meta: { title: '个人中心 | 校园二手交易平台' }
  },
  {
    path: '/user-profile',
    component: () => import('../components/page/user-profile.vue'),
    meta: { title: '个人主页 | 校园二手交易平台' }
  },
  {
    path: '/message',
    component: () => import('../components/page/message.vue'),
    meta: { title: '消息中心 | 校园二手交易平台' }
  },
  {
    path: '/release',
    component: () => import('../components/page/release.vue'),
    meta: { title: '发布闲置 | 校园二手交易平台' }
  },
  {
    path: '/details',
    component: () => import('../components/page/idle-details.vue'),
    meta: { title: '闲置详情 | 校园二手交易平台' }
  },
  {
    path: '/order',
    component: () => import('../components/page/order.vue'),
    meta: { title: '订单详情 | 校园二手交易平台' }
  },
  {
    path: '/alipay/pay',
    component: () => import('../components/page/alipay-success.vue'),
    meta: { title: '支付成功 | 校园二手交易平台' }
  },
  {
    path: '/login',
    component: () => import('../components/page/login.vue'),
    meta: { title: '登录 | 校园二手交易平台' }
  },
  {
    path: '/sign-in',
    component: () => import('../components/page/sign-in.vue'),
    meta: { title: '校园注册 | 校园二手交易平台' }
  },
  {
    path: '/login-admin',
    component: () => import('../components/page/login-admin.vue'),
    meta: { title: '管理员登录 | 校园二手交易平台' }
  },
  {
    path: '/platform-admin',
    component: () => import('../components/page/platform-admin.vue'),
    meta: { title: '后台管理系统 | 校园二手交易平台' }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/'
  }
];

const router = createRouter({
  history: createWebHashHistory(),
  routes
});

export default router;
