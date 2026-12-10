import { createApp } from 'vue'
import Vant from 'vant'
import 'vant/lib/index.css'
import App from './App.vue'
import router from './router'
import './styles/global.css'

/**
 * 应用入口。
 * Vant 全量引入：课程项目页面不多，全量引入最省事，打包体积可接受。
 */
const app = createApp(App)
app.use(Vant)
app.use(router)
app.mount('#app')
