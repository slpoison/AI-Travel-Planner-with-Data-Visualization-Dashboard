import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import Vue from 'vue'
import App from './App.vue'
import router from './router'
import store from './store'

import AIDemo from './components/AIDemo.vue'
import AIParticle from './components/AIParticle.vue'
import FAQCommunity from './components/FAQCommunity.vue'

Vue.config.productionTip = false
Vue.use(ElementUI)

Vue.component('ai-demo', AIDemo)
Vue.component('faq-community', FAQCommunity)
Vue.component('ai-particle', AIParticle)

function getResolvedTheme() {
  const savedTheme = localStorage.getItem('theme') || 'auto'
  if (savedTheme === 'auto') {
    return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light'
  }
  return savedTheme
}

function applyTheme(theme) {
  const resolved = theme === 'auto' ? getResolvedTheme() : theme
  document.documentElement.setAttribute('data-theme', resolved)
}

applyTheme(store.state.theme)

const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)')
mediaQuery.addEventListener('change', () => {
  if (store.state.theme === 'auto') {
    applyTheme('auto')
  }
})

new Vue({
  router,
  store,
  render: h => h(App)
}).$mount('#app')
