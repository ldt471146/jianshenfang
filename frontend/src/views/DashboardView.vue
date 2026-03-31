<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { adminApi, coachApi, userApi } from '@/api/modules'
import { useAuthStore } from '@/stores/auth'
import { getApprovalStatusLabel, getMembershipStatusLabel, getMembershipTypeLabel } from '@/utils/display'

const authStore = useAuthStore()
const role = computed(() => authStore.userInfo?.role)
const isAdmin = computed(() => role.value === 'ADMIN')
const isCoach = computed(() => role.value === 'COACH')
const dashboard = ref<Record<string, any>>({})
const profileData = ref<Record<string, any>>({})
const loading = ref(false)

async function loadData() {
  loading.value = true
  try {
    if (isAdmin.value) {
      const res = await adminApi.dashboard()
      dashboard.value = res.data || {}
      return
    }
    if (isCoach.value) {
      const res = await coachApi.dashboard()
      dashboard.value = res.data || {}
      return
    }
    const [profileRes, announcementRes, requestRes] = await Promise.all([
      userApi.profile(),
      userApi.announcements(),
      userApi.myMembershipRequests(),
    ])
    profileData.value = {
      ...(profileRes.data || {}),
      announcements: announcementRes.data || [],
      requests: requestRes.data || [],
    }
  } finally {
    loading.value = false
  }
}

onMounted(loadData)
</script>

<template>
  <div v-loading="loading" class="space-y-6">
    <template v-if="isAdmin">
      <section class="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-4">
        <div class="metric-card"><p class="text-sm text-slate-500">用户总数</p><p class="mt-3 text-3xl font-semibold text-slate-900">{{ dashboard.totalUsers || 0 }}</p></div>
        <div class="metric-card"><p class="text-sm text-slate-500">会员数量</p><p class="mt-3 text-3xl font-semibold text-slate-900">{{ dashboard.totalMembers || 0 }}</p></div>
        <div class="metric-card"><p class="text-sm text-slate-500">课程数量</p><p class="mt-3 text-3xl font-semibold text-slate-900">{{ dashboard.totalCourses || 0 }}</p></div>
        <div class="metric-card"><p class="text-sm text-slate-500">有效预约</p><p class="mt-3 text-3xl font-semibold text-slate-900">{{ dashboard.totalBookings || 0 }}</p></div>
      </section>
      <section class="grid grid-cols-1 gap-4 xl:grid-cols-2">
        <div class="content-card p-6">
          <h3 class="page-title !text-xl">审批提醒</h3>
          <p class="page-subtitle">优先处理会员升级申请与教练课程审批，保持业务链路顺畅。</p>
        </div>
        <div class="content-card p-6">
          <h3 class="page-title !text-xl">最新公告</h3>
          <div class="mt-5 space-y-4">
            <div v-for="item in dashboard.latestAnnouncements || []" :key="item.id" class="rounded-2xl border border-slate-200 bg-slate-50 p-4">
              <div class="flex items-center justify-between gap-3">
                <p class="font-semibold text-slate-900">{{ item.title }}</p>
                <el-tag size="small" :type="item.pinned ? 'primary' : 'info'">{{ item.pinned ? '置顶' : '公告' }}</el-tag>
              </div>
              <p class="mt-3 text-sm leading-6 text-slate-600">{{ item.content }}</p>
            </div>
          </div>
        </div>
      </section>
    </template>

    <template v-else-if="isCoach">
      <section class="grid grid-cols-1 gap-4 md:grid-cols-3">
        <div class="metric-card"><p class="text-sm text-slate-500">我的课程</p><p class="mt-3 text-3xl font-semibold text-slate-900">{{ dashboard.myCourses || 0 }}</p></div>
        <div class="metric-card"><p class="text-sm text-slate-500">待审批课程</p><p class="mt-3 text-3xl font-semibold text-slate-900">{{ dashboard.pendingCourses || 0 }}</p></div>
        <div class="metric-card"><p class="text-sm text-slate-500">当前预约人数</p><p class="mt-3 text-3xl font-semibold text-slate-900">{{ dashboard.bookedMembers || 0 }}</p></div>
      </section>
      <section class="grid grid-cols-1 gap-4 xl:grid-cols-2">
        <div class="content-card p-6">
          <h3 class="page-title !text-xl">教练工作提醒</h3>
          <div class="mt-5 space-y-3 text-sm leading-7 text-slate-600">
            <p>提交的新课程需要管理员审批后才会对会员开放。</p>
            <p>可在“我的课程”里查看已预约成员与课程状态。</p>
            <p>建议优先跟进待审批课程，避免影响开课节奏。</p>
          </div>
        </div>
        <div class="content-card p-6">
          <h3 class="page-title !text-xl">最新公告</h3>
          <div class="mt-5 space-y-4">
            <div v-for="item in dashboard.latestAnnouncements || []" :key="item.id" class="rounded-2xl border border-slate-200 bg-slate-50 p-4">
              <p class="font-semibold text-slate-900">{{ item.title }}</p>
              <p class="mt-3 text-sm leading-6 text-slate-600">{{ item.content }}</p>
            </div>
          </div>
        </div>
      </section>
    </template>

    <template v-else>
      <section class="grid grid-cols-1 gap-4 xl:grid-cols-[1.2fr_0.8fr]">
        <div class="content-card p-6">
          <h3 class="page-title !text-xl">会员状态</h3>
          <div class="mt-5 grid grid-cols-1 gap-4 md:grid-cols-3">
            <div class="rounded-2xl border border-slate-200 bg-slate-50 p-4">
              <p class="text-xs uppercase tracking-[0.2em] text-slate-400">状态</p>
              <p class="mt-3 text-lg font-semibold text-slate-900">{{ getMembershipStatusLabel(profileData.membership?.status) }}</p>
            </div>
            <div class="rounded-2xl border border-slate-200 bg-slate-50 p-4">
              <p class="text-xs uppercase tracking-[0.2em] text-slate-400">类型</p>
              <p class="mt-3 text-lg font-semibold text-slate-900">{{ getMembershipTypeLabel(profileData.membership?.membershipType) }}</p>
            </div>
            <div class="rounded-2xl border border-slate-200 bg-slate-50 p-4">
              <p class="text-xs uppercase tracking-[0.2em] text-slate-400">到期时间</p>
              <p class="mt-3 text-lg font-semibold text-slate-900">{{ profileData.membership?.endDate || '--' }}</p>
            </div>
          </div>
        </div>
        <div class="content-card p-6">
          <h3 class="page-title !text-xl">最近申请</h3>
          <div class="mt-5 space-y-4">
            <div v-for="item in (profileData.requests || []).slice(0, 3)" :key="item.id" class="rounded-2xl border border-slate-200 bg-slate-50 p-4">
              <div class="flex items-center justify-between gap-3">
                <p class="font-semibold text-slate-900">{{ item.membershipType }} / {{ item.durationMonths }}个月</p>
                <el-tag :type="item.status === 'APPROVED' ? 'success' : item.status === 'REJECTED' ? 'danger' : 'warning'">{{ getApprovalStatusLabel(item.status) }}</el-tag>
              </div>
              <p class="mt-2 text-sm text-slate-600">申请金额：¥{{ item.amount }}</p>
            </div>
            <el-empty v-if="!(profileData.requests || []).length" description="暂无升级申请" />
          </div>
        </div>
      </section>
    </template>
  </div>
</template>
