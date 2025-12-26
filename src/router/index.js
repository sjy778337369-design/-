import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'login',
      component: () => import('../views/home/login.vue'),
    },
    {
      path: '/home',
      name: 'home',
      component: () => import('../views/home/home.vue'),
      children: [
        {
          path: '/home/user',
          name: 'user',
          component: () => import('../views/user/userMain.vue'),
        },
        {
          path: '/home/role',
          name: 'role',
          component: () => import('../views/role/roleMain.vue'),
        },
        {
          path: '/home/ticket',
          name: 'ticket',
          component: () => import('../views/ticket/ticket.vue'),
        },
        {
          path: '/home/ticketmanager',
          name: 'ticketmanager',
          component: () => import('../views/ticket/ticketmanager.vue'),
        },
        {
          path: '/home/orgMain',
          name: 'orgMain',
          component: () => import('../views/org/orgMain.vue'),
        },


        {
          path: '/home/holidayApply',
          name: 'holidayApply',
          component: () => import('../views/holiday/holidayApply.vue'),
        },
        {
          path: '/home/holidayApproval',
          name: 'holidayApproval',
          component: () => import('../views/holiday/holidayApproval.vue'),
        },
        {
          path: '/home/smartLeave',
          name: 'smartLeave',
          component: () => import('../views/holiday/smartLeave.vue'),
        }
        
      ],
    },
  ],
})

export default router