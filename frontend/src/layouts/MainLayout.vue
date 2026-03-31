<script setup lang="ts">
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Calendar, Bell, DataAnalysis, House, Notebook, SwitchButton, User, UserFilled, Reading, Tickets, Checked, List } from '@element-plus/icons-vue'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const menuItems = computed(() => {
  const common = [
    { label: '工作台', path: '/dashboard', icon: House },
    { label: '课程中心', path: '/courses', icon: Calendar },
    { label: '公告中心', path: '/announcements', icon: Bell },
    { label: '个人中心', path: '/profile', icon: User },
  ]
  if (authStore.userInfo?.role === 'ADMIN') {
    return [
      common[0],
      { label: '用户管理', path: '/users', icon: UserFilled },
      { label: '会员管理', path: '/memberships', icon: Notebook },
      { label: '教练管理', path: '/coaches', icon: Reading },
      { label: '审批中心', path: '/approvals', icon: Checked },
      common[1],
      common[2],
      common[3],
    ]
  }
  if (authStore.userInfo?.role === 'COACH') {
    return [
      common[0],
      { label: '我的课程', path: '/coach-courses', icon: List },
      { label: '课程成员', path: '/coach-members', icon: UserFilled },
      common[2],
      common[3],
    ]
  }
  return [...common.slice(0, 2), { label: '我的预约', path: '/bookings', icon: DataAnalysis }, { label: '会员中心', path: '/membership-center', icon: Tickets }, ...common.slice(2)]
})

function logout() {
  authStore.clearAuth()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<template>
  <div class="app-shell">
    <div class="flex min-h-screen">
      <aside class="hidden w-[280px] min-w-[280px] max-w-[280px] shrink-0 border-r border-slate-200 bg-white/90 px-5 py-6 backdrop-blur lg:flex lg:flex-col">
        <div class="mb-8">
          <div class="logo-badge">PeakForm Club</div>
          <div class="mt-4">
            <h1 class="text-xl font-semibold tracking-tight text-slate-900">健身房管理系统</h1>
            <p class="mt-1 text-sm text-slate-500">会员、课程与门店运营一体化管理</p>
          </div>
        </div>

        <nav class="flex w-full flex-1 flex-col gap-2 overflow-hidden">
          <button
            v-for="item in menuItems"
            :key="item.path"
            type="button"
            class="flex h-13 min-h-[52px] w-full items-center gap-3 overflow-hidden rounded-2xl px-4 py-3 text-left text-sm font-medium transition-all duration-200 box-border"
            :class="route.path === item.path ? 'bg-blue-600 text-white shadow-lg shadow-blue-200' : 'text-slate-600 hover:bg-slate-100 hover:text-slate-900'"
            @click="router.push(item.path)"
          >
            <component :is="item.icon" class="h-5 w-5 shrink-0" />
            <span class="block flex-1 overflow-hidden text-ellipsis whitespace-nowrap">{{ item.label }}</span>
          </button>
        </nav>

        <div class="content-card mt-6 p-4">
          <p class="text-xs uppercase tracking-[0.2em] text-slate-400">当前账号</p>
          <p class="mt-3 text-base font-semibold text-slate-900">{{ authStore.userInfo?.realName }}</p>
          <p class="mt-1 text-sm text-slate-500">{{ authStore.userInfo?.role === 'ADMIN' ? '管理员' : authStore.userInfo?.role === 'COACH' ? '教练' : '会员 / 普通用户' }}</p>
        </div>
      </aside>

      <main class="flex-1 px-4 py-4 md:px-6 md:py-6 xl:px-8">
        <header class="content-card mb-6 flex flex-col gap-4 p-4 md:flex-row md:items-center md:justify-between md:p-5">
          <div>
            <div class="logo-badge lg:hidden">PeakForm Club</div>
            <h2 class="mt-3 text-xl font-semibold tracking-tight text-slate-900 md:text-2xl">{{ route.meta.title || '工作台' }}</h2>
            <p class="mt-1 text-sm text-slate-500">让会员管理、课程预约和公告通知在同一套流程里顺畅协作。</p>
          </div>

          <div class="flex items-center gap-3">
            <div class="rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3 text-right">
              <p class="text-xs text-slate-400">欢迎回来</p>
              <p class="mt-1 text-sm font-semibold text-slate-900">{{ authStore.userInfo?.realName }}</p>
            </div>
            <el-button type="danger" plain :icon="SwitchButton" @click="logout">退出</el-button>
          </div>
        </header>

        <RouterView />
      </main>
    </div>
  </div>
</template>
