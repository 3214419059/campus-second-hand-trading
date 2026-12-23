// Vue 3 轻量事件总线
const listeners = new Map();

const bus = {
  $on(event, handler) {
    if (!listeners.has(event)) {
      listeners.set(event, new Set());
    }
    listeners.get(event).add(handler);
  },
  $off(event, handler) {
    if (!listeners.has(event)) return;
    if (handler) {
      listeners.get(event).delete(handler);
    } else {
      listeners.delete(event);
    }
  },
  $emit(event, ...args) {
    if (!listeners.has(event)) return;
    listeners.get(event).forEach(fn => fn(...args));
  }
};

export default bus;
