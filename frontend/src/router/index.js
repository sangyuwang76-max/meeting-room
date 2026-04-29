import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/rooms' },
  { path: '/login', component: () => import('../views/Login.vue') },
  { path: '/register', component: () => import('../views/Register.vue') },
  {
    path: '/',
    component: () => import('../views/Layout.vue'),
    meta: { requiresAuth: true },
    children: [
      { path: 'rooms', component: () => import('../views/RoomList.vue') },
      { path: 'rooms/:id/booking', component: () => import('../views/RoomBooking.vue') },
      { path: 'mine', component: () => import('../views/MyBookings.vue') }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.requiresAuth && !token) return next('/login')
  next()
})

export default router
