import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import pinia from './store'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import { useUserStore } from './store/user'

const app = createApp(App)

// 配置插件
app.use(router)
app.use(pinia)
app.use(ElementPlus)

// 初始化用户状态
const userStore = useUserStore()
userStore.initUser()

app.mount('#app')