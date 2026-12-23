import axios from 'axios';
import bus from '../components/common/bus';
import {
  getUserToken,
  getAdminToken,
  clearUserToken,
  clearAdminToken
} from './auth';

/* axios功能封装（无状态 JWT Authorization Bearer 鉴权） */

const service = axios.create({
  timeout: 10000,
  baseURL: 'http://localhost:8080',
  withCredentials: true
});

function isAdminContext(url = '') {
  const hash = window.location.hash || '';
  return (
    url.startsWith('/admin') ||
    url.startsWith('/statistics') ||
    hash.startsWith('#/platform-admin')
  );
}

// request interceptor（请求拦截器：自动携带 Bearer Token）
service.interceptors.request.use(
  config => {
    const token = isAdminContext(config.url) ? getAdminToken() : getUserToken();
    if (token) {
      config.headers = config.headers || {};
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  error => {
    console.log(error);
    return Promise.reject(error);
  }
);

// response interceptor（响应拦截器：统一处理 401 Token 失效/黑名单）
service.interceptors.response.use(
  response => {
    if (response.status === 200) {
      return response.data;
    } else {
      return Promise.reject(new Error(`HTTP status ${response.status}`));
    }
  },
  error => {
    if (error.response && error.response.status === 401) {
      const reqUrl = (error.config && error.config.url) || '';
      const msg = (error.response.data && error.response.data.msg) || '登录已失效，请重新登录';
      if (isAdminContext(reqUrl)) {
        clearAdminToken();
      } else {
        const hadToken = !!getUserToken();
        clearUserToken();
        if (hadToken) {
          bus.$emit('force-logout', msg);
        }
      }
      if (error.response.data) {
        return Promise.resolve(error.response.data);
      }
      return Promise.resolve({ status_code: 0, msg });
    }
    if (error.response && error.response.status === 403 && error.response.data) {
      return Promise.resolve(error.response.data);
    }
    console.log(error);
    return Promise.reject(error);
  }
);

export default service;
