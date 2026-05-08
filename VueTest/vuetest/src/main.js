import Vue from 'vue'
import App from './App.vue'
import router from './router'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'

Vue.use(ElementUI)

// 注册全局自定义指令

// 1. 进入视窗动画指令
Vue.directive('animate-on-scroll', {
  inserted(el) {
    const observer = new IntersectionObserver((entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          el.classList.add('animate-in')
        }
      })
    }, { threshold: 0.1 })

    observer.observe(el)

    // 保存观察器引用以便后续清理
    el._scrollObserver = observer
  },
  unbind(el) {
    if (el._scrollObserver) {
      el._scrollObserver.disconnect()
    }
  }
})

// 2. 数字计数器指令
Vue.directive('count-up', {
  inserted(el, binding) {
    const targetValue = parseInt(binding.value) || 0
    const duration = binding.arg ? parseInt(binding.arg) : 2000 // 默认2秒
    const startValue = 0

    let startTime = null
    const animate = (currentTime) => {
      if (!startTime) startTime = currentTime
      const progress = Math.min((currentTime - startTime) / duration, 1)

      // 使用缓动函数
      const easeOutCubic = 1 - Math.pow(1 - progress, 3)
      const currentValue = Math.floor(startValue + (targetValue - startValue) * easeOutCubic)

      el.textContent = currentValue.toLocaleString()

      if (progress < 1) {
        requestAnimationFrame(animate)
      }
    }

    // 延迟开始动画，给页面加载一点时间
    setTimeout(() => {
      requestAnimationFrame(animate)
    }, 500)
  }
})

// 3. 发光效果指令
Vue.directive('glow', {
  inserted(el, binding) {
    const color = binding.value || '#409eff'
    const intensity = binding.arg ? parseInt(binding.arg) : 10

    el.addEventListener('mouseenter', () => {
      el.style.boxShadow = `0 0 ${intensity}px ${color}, 0 0 ${intensity * 2}px ${color}40`
      el.style.transform = 'translateY(-2px)'
    })

    el.addEventListener('mouseleave', () => {
      el.style.boxShadow = ''
      el.style.transform = ''
    })
  }
})

Vue.config.productionTip = false

new Vue({
  router,
  render: h => h(App),
}).$mount('#app')
