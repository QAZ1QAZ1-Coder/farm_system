import App from './App'

// #ifndef VUE3
import Vue from 'vue'
import './uni.promisify.adaptor'
import request from './utils/request'  // 引入请求配置
import navigator from './utils/navigator'  // 引入导航工具
import BASE_URL from './utils/config'  // 引入基础URL配置

Vue.config.productionTip = false

// 挂载 BASE_URL 到 Vue 原型，所有组件可通过 this.$baseUrl 访问
Vue.prototype.$baseUrl = BASE_URL

// 安装请求插件
Vue.use(request)

// 安装导航插件
Vue.use(navigator)

App.mpType = 'app'
const app = new Vue({
  ...App
})
app.$mount()
// #endif

// #ifdef VUE3
import { createSSRApp } from 'vue'
import request from './utils/request'
import navigator from './utils/navigator'
import BASE_URL from './utils/config'

export function createApp() {
  const app = createSSRApp(App)
  
  // VUE3 挂载 BASE_URL 到全局属性
  app.config.globalProperties.$baseUrl = BASE_URL
  
  // VUE3 安装请求插件
  app.use(request)
  
  // VUE3 安装导航插件
  app.use(navigator)
  
  return {
    app
  }
}
// #endif