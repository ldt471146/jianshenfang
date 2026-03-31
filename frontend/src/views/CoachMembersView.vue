<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { coachApi } from '@/api/modules'
import { getBookingStatusLabel, getMembershipStatusLabel, getMembershipTypeLabel, getApprovalStatusLabel } from '@/utils/display'

const loading = ref(false)
const courseLoading = ref(false)
const memberLoading = ref(false)
const courses = ref<any[]>([])
const members = ref<any[]>([])
const selectedCourse = ref<any>(null)
const coursePage = ref(1)
const coursePageSize = ref(6)
const memberPage = ref(1)
const memberPageSize = ref(6)
const bookedCount = computed(() => members.value.filter((item) => item.status === 'BOOKED').length)
const pagedCourses = computed(() => { const start = (coursePage.value - 1) * coursePageSize.value; return courses.value.slice(start, start + coursePageSize.value) })
const pagedMembers = computed(() => { const start = (memberPage.value - 1) * memberPageSize.value; return members.value.slice(start, start + memberPageSize.value) })

async function loadCourses() {
  courseLoading.value = true
  try {
    const res = await coachApi.courses()
    courses.value = res.data || []
    if ((coursePage.value - 1) * coursePageSize.value >= courses.value.length) coursePage.value = 1
    if (!selectedCourse.value && courses.value.length) {
      await selectCourse(courses.value[0])
    }
  } finally { courseLoading.value = false }
}

async function selectCourse(course: any) {
  if (!course) return
  selectedCourse.value = course
  memberLoading.value = true
  try {
    const res = await coachApi.courseMembers(course.id)
    members.value = res.data || []
    memberPage.value = 1
  } finally { memberLoading.value = false }
}

function isSelected(courseId: number) { return selectedCourse.value?.id === courseId }
async function init() { loading.value = true; try { await loadCourses() } finally { loading.value = false } }
onMounted(init)
</script>

<template>
  <div v-loading="loading" class="space-y-6">
    <section class="content-card p-6">
      <div class="section-toolbar">
        <div>
          <h3 class="page-title !text-xl">课程成员</h3>
          <p class="page-subtitle">先选择课程，再查看已报名成员信息。整个页面改为上下布局，不需要左右拖动。</p>
        </div>
      </div>
      <div v-loading="courseLoading" class="mt-6 grid grid-cols-1 gap-3 lg:grid-cols-2 2xl:grid-cols-3">
        <button
          v-for="course in pagedCourses"
          :key="course.id"
          type="button"
          class="w-full rounded-2xl border p-4 text-left transition-all duration-200"
          :class="isSelected(course.id) ? 'border-blue-500 bg-blue-50 shadow-sm ring-2 ring-blue-100' : 'border-slate-200 bg-white hover:border-blue-200 hover:bg-slate-50'"
          @click="selectCourse(course)"
        >
          <div class="flex items-start justify-between gap-4">
            <div class="min-w-0 flex-1">
              <div class="flex items-center gap-2">
                <h4 class="truncate text-base font-semibold text-slate-900">{{ course.name }}</h4>
                <el-tag size="small" :type="course.approvalStatus === 'APPROVED' ? 'success' : course.approvalStatus === 'REJECTED' ? 'danger' : 'warning'">
                  {{ getApprovalStatusLabel(course.approvalStatus) }}
                </el-tag>
              </div>
              <p class="mt-3 text-sm text-slate-500">开始时间：{{ course.startTime || '--' }}</p>
              <p class="mt-1 text-sm text-slate-500">上课地点：{{ course.location || '--' }}</p>
            </div>
            <div class="rounded-2xl bg-slate-100 px-3 py-2 text-right">
              <p class="text-xs text-slate-500">预约人数</p>
              <p class="mt-1 text-lg font-semibold text-slate-900">{{ course.bookedCount ?? 0 }}</p>
            </div>
          </div>
        </button>
        <el-empty v-if="!courses.length && !courseLoading" description="暂未创建课程" />
      </div>
      <div class="mt-6 flex justify-end" v-if="courses.length > coursePageSize">
        <el-pagination v-model:current-page="coursePage" v-model:page-size="coursePageSize" layout="total, prev, pager, next" :total="courses.length" background />
      </div>
    </section>

    <section class="content-card p-6">
      <div class="section-toolbar">
        <div>
          <h3 class="page-title !text-xl">{{ selectedCourse?.name || '成员列表' }}</h3>
          <p class="page-subtitle">当前已预约 {{ bookedCount }} 人，共 {{ members.length }} 条记录。</p>
        </div>
      </div>

      <div v-loading="memberLoading" class="mt-6 grid grid-cols-1 gap-4 xl:grid-cols-2">
        <article v-for="row in pagedMembers" :key="row.bookingId" class="rounded-2xl border border-slate-200 bg-slate-50 p-5">
          <div class="flex items-start justify-between gap-3">
            <div>
              <h4 class="text-lg font-semibold text-slate-900">{{ row.realName || row.username }}</h4>
              <p class="mt-1 text-sm text-slate-500">账号：{{ row.username || '--' }}</p>
            </div>
            <el-tag :type="row.status === 'BOOKED' ? 'primary' : 'info'">{{ getBookingStatusLabel(row.status) }}</el-tag>
          </div>
          <div class="mt-4 grid grid-cols-1 gap-3 text-sm text-slate-600 md:grid-cols-2">
            <p>手机号：<span class="font-medium text-slate-900">{{ row.phone || '--' }}</span></p>
            <p>邮箱：<span class="font-medium text-slate-900">{{ row.email || '--' }}</span></p>
            <p>性别：<span class="font-medium text-slate-900">{{ row.gender || '--' }}</span></p>
            <p>会员类型：<span class="font-medium text-slate-900">{{ getMembershipTypeLabel(row.membershipType) }}</span></p>
            <p>是否有效会员：<span class="font-medium text-slate-900">{{ getMembershipStatusLabel(row.membershipStatus) }}</span></p>
            <p>会员到期：<span class="font-medium text-slate-900">{{ row.membershipEndDate || '--' }}</span></p>
          </div>
          <p class="mt-4 text-xs text-slate-500">预约时间：{{ row.createdAt || '--' }}</p>
        </article>
      </div>
      <div class="mt-6 flex justify-end" v-if="members.length > memberPageSize">
        <el-pagination v-model:current-page="memberPage" v-model:page-size="memberPageSize" layout="total, prev, pager, next" :total="members.length" background />
      </div>
      <el-empty v-if="selectedCourse && !members.length && !memberLoading" description="当前课程暂无成员记录" />
    </section>
  </div>
</template>
