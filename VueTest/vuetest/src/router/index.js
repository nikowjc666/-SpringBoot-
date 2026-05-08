import Vue from 'vue'
import Router from 'vue-router'
import AppLayout from '../components/Layout.vue'
import PageOne from '../components/PageOne.vue'
import PageTwo from '../components/PageTwo.vue'
import PageThree from '../components/PageThree.vue'

Vue.use(Router)

export default new Router({
  routes: [
    {
      path: '/',
      redirect: '/dashboard'
    },
    {
      path: '/dashboard',
      component: AppLayout,
      children: [
        {
          path: '',
          redirect: 'page1'
        },
        {
          path: 'page1',
          name: 'PageOne',
          component: PageOne
        },
        {
          path: 'page2',
          name: 'PageTwo',
          component: PageTwo
        },
        {
          path: 'page3',
          name: 'PageThree',
          component: PageThree
        }
      ]
    }
  ]
})

