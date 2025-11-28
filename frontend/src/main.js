import { createApp } from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'

// Element Plus
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

// Vant (移动端)
import Vant from 'vant'
import 'vant/lib/index.css'

// Touch Emulator (桌面端模拟移动端触摸)
import '@vant/touch-emulator'

// 全局样式
import '@/styles/index.scss'

const app = createApp(App)

app.use(store)
app.use(router)
app.use(ElementPlus)
app.use(Vant)

app.mount('#app')