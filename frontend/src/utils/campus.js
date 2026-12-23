export const API_BASE_URL = 'http://localhost:8080';
export const WS_CHAT_URL = 'ws://localhost:8080/ws/chat';

export const CAMPUS_CATEGORIES = [
  { value: 1, label: '数码科技', icon: 'Iphone', tagType: 'primary' },
  { value: 2, label: '教材书籍', icon: 'Reading', tagType: 'success' },
  { value: 3, label: '生活用品', icon: 'Box', tagType: 'warning' },
  { value: 4, label: '运动健身', icon: 'Basketball', tagType: 'danger' },
  { value: 5, label: '毕业闲置', icon: 'Suitcase', tagType: 'info' },
  { value: 6, label: '校园公告', icon: 'Bell', tagType: 'danger' }
];

export const WANTED_CATEGORIES = CAMPUS_CATEGORIES.filter(c => c.value !== 6);

export const CAMPUS_CATEGORY_MAP = CAMPUS_CATEGORIES.reduce((acc, item) => {
  acc[item.value] = item;
  acc[String(item.value)] = item;
  return acc;
}, {});

export function getCategoryName(label) {
  return (CAMPUS_CATEGORY_MAP[label] && CAMPUS_CATEGORY_MAP[label].label) || '其他';
}

export function getCategoryTagType(label) {
  return (CAMPUS_CATEGORY_MAP[label] && CAMPUS_CATEGORY_MAP[label].tagType) || 'info';
}

export function getCategoryIcon(label) {
  return (CAMPUS_CATEGORY_MAP[label] && CAMPUS_CATEGORY_MAP[label].icon) || 'Goods';
}

export const ITEM_CONDITIONS = [
  '全新',
  '99新',
  '95新',
  '9成新',
  '8成新及以下'
];

export const IDLE_STATUS_MAP = {
  0: { text: '已删除', type: 'info' },
  1: { text: '在售中', type: 'success' },
  2: { text: '已下架', type: 'info' },
  3: { text: '草稿箱', type: 'warning' },
  4: { text: '交易锁定', type: 'warning' },
  5: { text: '已售出', type: 'danger' }
};

export function getIdleStatusMeta(status) {
  return IDLE_STATUS_MAP[status] || { text: '未知状态', type: 'info' };
}

export const ORDER_STATUS_MAP = {
  0: { text: '待卖家接单', shortText: '待接单', type: 'warning', step: 1 },
  1: { text: '已接单·待面交', shortText: '待面交', type: 'primary', step: 2 },
  2: { text: '已交接·待收货', shortText: '待收货', type: 'info', step: 3 },
  3: { text: '交易已完成', shortText: '已完成', type: 'success', step: 5 },
  4: { text: '订单已取消', shortText: '已取消', type: 'info', step: 0 },
  5: { text: '卖家已拒绝', shortText: '已拒绝', type: 'danger', step: 0 }
};

export function getOrderStatusMeta(status) {
  return ORDER_STATUS_MAP[status] || ORDER_STATUS_MAP[0];
}

export const AUTH_STATUS_MAP = {
  0: { text: '未认证', type: 'info' },
  1: { text: '审核中', type: 'warning' },
  2: { text: '校内已认证', type: 'success' },
  3: { text: '已驳回', type: 'danger' }
};

export function getAuthStatusMeta(status) {
  return AUTH_STATUS_MAP[status] || AUTH_STATUS_MAP[0];
}

export function getCreditLevel(score) {
  const s = score == null ? 100 : Number(score);
  if (s >= 110) return { label: '信用极好', type: 'success' };
  if (s >= 95) return { label: '信用优秀', type: 'primary' };
  if (s >= 80) return { label: '信用良好', type: 'warning' };
  if (s >= 60) return { label: '信用一般', type: 'info' };
  return { label: '信用较低', type: 'danger' };
}

export const REPORT_REASONS = [
  '虚假信息/货不对板',
  '违禁违规物品',
  '学术违规/代考代写',
  '站外引流/诈骗嫌疑',
  '恶意刷屏/广告',
  '其他违规行为'
];

export const DISPUTE_REASONS = [
  '未按约定自提/无故爽约',
  '实物成色与描述严重不符',
  '存在隐瞒故障或瑕疵',
  '诱导站外交易/疑似诈骗',
  '恶意拒收或拖延确认收货',
  '沟通辱骂/其他交易纠纷'
];

export const MEETUP_TIME_OPTIONS = [
  '今天中午 12:00 - 13:30',
  '今天下课后 17:30 - 19:00',
  '今天晚上 19:30 - 21:00',
  '明天午休 12:00 - 13:30',
  '本周末（站内私信具体约）'
];

export const NOTIFICATION_TYPE_MAP = {
  CONSULT: { text: '新咨询', type: 'primary' },
  ORDER: { text: '订单动态', type: 'warning' },
  REVIEW: { text: '新评价', type: 'success' },
  SYSTEM: { text: '系统提醒', type: 'info' }
};

export const CAMPUS_QUICK_PHRASES = [
  '同学你好，这件闲置还在吗？',
  '可以小刀一下吗？今天就可以校内自提',
  '约在图书馆一楼大厅面交方便吗？',
  '约在一食堂门口 / 南门驿站当面验货可以吗？',
  '我已下单，麻烦同学尽快接单锁定并约下交接时间~'
];

export function safeParsePictureList(pictureList) {
  if (!pictureList) return [];
  if (Array.isArray(pictureList)) return pictureList;
  try {
    const parsed = JSON.parse(pictureList);
    return Array.isArray(parsed) ? parsed : [];
  } catch (e) {
    return [];
  }
}

export function formatTimeStr(timeVal) {
  if (!timeVal || typeof timeVal !== 'string') return '';
  if (timeVal.length >= 19) {
    return timeVal.substring(0, 10) + ' ' + timeVal.substring(11, 19);
  }
  return timeVal;
}
