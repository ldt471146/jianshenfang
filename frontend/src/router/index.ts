import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import pinia from '@/stores'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/LoginView.vue'),
      meta: { guestOnly: true, title: '登录' },
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@/views/RegisterView.vue'),
      meta: { guestOnly: true, title: '注册' },
    },
    {
      path: '/',
      component: () => import('@/layouts/MainLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        { path: '', redirect: '/dashboard' },
        { path: 'dashboard', name: 'dashboard', component: () => import('@/views/DashboardView.vue'), meta: { title: '工作台' } },
        { path: 'users', name: 'users', component: () => import('@/views/UserManagementView.vue'), meta: { title: '用户管理', roles: ['ADMIN'] } },
        { path: 'memberships', name: 'memberships', component: () => import('@/views/MembershipManagementView.vue'), meta: { title: '会员管理', roles: ['ADMIN'] } },
        { path: 'coaches', name: 'coaches', component: () => import('@/views/CoachManagementView.vue'), meta: { title: '教练管理', roles: ['ADMIN'] } },
        { path: 'approvals', name: 'approvals', component: () => import('@/views/ApprovalCenterView.vue'), meta: { title: '审批中心', roles: ['ADMIN'] } },
        { path: 'courses', name: 'courses', component: () => import('@/views/CourseHubView.vue'), meta: { title: '课程中心', roles: ['ADMIN', 'USER'] } },
        { path: 'bookings', name: 'bookings', component: () => import('@/views/MyBookingsView.vue'), meta: { title: '我的预约', roles: ['USER'] } },
        { path: 'membership-center', name: 'membership-center', component: () => import('@/views/MembershipCenterView.vue'), meta: { title: '会员中心', roles: ['USER'] } },
        { path: 'coach-courses', name: 'coach-courses', component: () => import('@/views/CoachCoursesView.vue'), meta: { title: '我的课程', roles: ['COACH'] } },
        { path: 'coach-members', name: 'coach-members', component: () => import('@/views/CoachMembersView.vue'), meta: { title: '课程成员', roles: ['COACH'] } },
        { path: 'announcements', name: 'announcements', component: () => import('@/views/AnnouncementHubView.vue'), meta: { title: '公告中心' } },
        { path: 'profile', name: 'profile', component: () => import('@/views/ProfileView.vue'), meta: { title: '个人中心' } },
      ],
    },
  ],
})

router.beforeEach((to, _from, next) => {
  const authStore = useAuthStore(pinia)
  if (to.meta.requiresAuth && !authStore.isLoggedIn) {
    next('/login')
    return
  }
  if (to.meta.guestOnly && authStore.isLoggedIn) {
    next('/dashboard')
    return
  }
  const roles = to.meta.roles as string[] | undefined
  if (roles && authStore.userInfo && !roles.includes(authStore.userInfo.role)) {
    next('/dashboard')
    return
  }
  document.title = `健身房管理系统 - ${String(to.meta.title || '首页')}`
  next()
})

export default router
