// 简单的测试脚本，用于验证Vue应用是否能正常初始化
import { createApp } from 'vue';

const app = createApp({
  template: '<div>Hello World!</div>'
});

app.mount('#app');

console.log('Vue应用已成功初始化');
