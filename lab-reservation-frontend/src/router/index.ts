import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/login',
    component: () => import('../views/Login.vue')
  },
  {
    path: '/register',
    component: () => import('../views/Register.vue')
  },
  {
    path: '/dashboard',
    component: () => import('../layout/Layout.vue'),
    children: [
      {
        path: '',
        component: () => import('../views/Dashboard.vue')
      },
      {
        path: 'labs',
        component: () => import('../views/LabList.vue'),
        meta: { title: '实验室' }
      },
      {
        path: 'devices',
        component: () => import('../views/DeviceList.vue'),
        meta: { title: '设备管理' }
      },
      {
        path: 'courses',
        component: () => import('../views/CourseList.vue'),
        meta: { title: '课程管理' }
      },
      {
        path: 'reservations',
        component: () => import('../views/ReservationList.vue'),
        meta: { title: '预约记录' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
