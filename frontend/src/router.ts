import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'Chat',
      component: () => import('./views/ChatView.vue')
    },
    {
      path: '/fridge',
      name: 'Fridge',
      component: () => import('./views/FridgeView.vue')
    },
    {
      path: '/health',
      name: 'Health',
      component: () => import('./views/HealthView.vue')
    }
  ]
})

export default router
