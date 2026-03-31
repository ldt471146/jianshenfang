<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { coachApi } from '@/api/modules'
import { getApprovalStatusLabel, getBookingStatusLabel, getMembershipStatusLabel, getMembershipTypeLabel, getCourseChargeTypeLabel } from '@/utils/display'

const router = useRouter()
const loading = ref(false)
const dialogVisible = ref(false)
const memberVisible = ref(false)
const formRef = ref<FormInstance>()
const records = ref<any[]>([])
const members = ref<any[]>([])
const currentCourse = ref<any>(null)
const coursePage = ref(1)
const coursePageSize = ref(6)
const memberPage = ref(1)
const memberPageSize = ref(6)
const bookedCount = computed(() => members.value.filter((item) => item.status === 'BOOKED').length)
const pagedCourses = computed(() => { const start = (coursePage.value - 1) * coursePageSize.value; return records.value.slice(start, start + coursePageSize.value) })
const pagedMembers = computed(() => { const start = (memberPage.value - 1) * memberPageSize.value; return members.value.slice(start, start + memberPageSize.value) })

const form = reactive({ id: undefined as number | undefined, name: '', startTime: '', endTime: '', location: '', capacity: 20, description: '', chargeType: 'FREE', price: 0 })
const rules: FormRules = {
  name: [{ required: true, message: '请输入课程名称', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  location: [{ required: true, message: '请输入场地', trigger: 'blur' }],
  chargeType: [{ required: true, message: '请选择收费方式', trigger: 'change' }],
}

async function loadData() {
  loading.value = true
  try {
    const res = await coachApi.courses()
    records.value = res.data || []
    if ((coursePage.value - 1) * coursePageSize.value >= records.value.length) coursePage.value = 1
  } finally {
    loading.value = false
  }
}

function resetForm() {
  Object.assign(form, { id: undefined, name: '', startTime: '', endTime: '', location: '', capacity: 20, description: '', chargeType: 'FREE', price: 0 })
}

function openCreate() {
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: any) {
  Object.assign(form, row, { price: Number(row.price || 0) })
  dialogVisible.value = true
}

function syncChargeType() {
  if (form.chargeType === 'FREE') form.price = 0
}

async function submit() {
  await formRef.value?.validate()
  await coachApi.saveCourse(form)
  ElMessage.success('课程申请已提交审批')
  dialogVisible.value = false
  await loadData()
}

async function openMembers(row: any) {
  currentCourse.value = row
  const res = await coachApi.courseMembers(row.id)
  members.value = res.data || []
  memberPage.value = 1
  memberVisible.value = true
}

onMounted(loadData)
</script>

<template>
  <div class="space-y-6">
    <section class="content-card p-6">
      <div class="section-toolbar">
        <div>
          <h3 class="page-title !text-xl">我的课程</h3>
          <p class="page-subtitle">课程列表改为卡片式展示，避免表格过宽导致页面横向拥挤。</p>
        </div>
        <el-button type="primary" @click="openCreate">提交新课程</el-button>
      </div>

      <div v-loading="loading" class="mt-6 grid grid-cols-1 gap-4 xl:grid-cols-2 2xl:grid-cols-3">
        <article v-for="row in pagedCourses" :key="row.id" class="rounded-3xl border border-slate-200 bg-white p-5 shadow-sm">
          <div class="flex items-start justify-between gap-4">
            <div class="min-w-0 flex-1">
              <div class="flex flex-wrap items-center gap-2">
                <h4 class="truncate text-lg font-semibold text-slate-900">{{ row.name }}</h4>
                <el-tag :type="row.approvalStatus === 'APPROVED' ? 'success' : row.approvalStatus === 'REJECTED' ? 'danger' : 'warning'">
                  {{ getApprovalStatusLabel(row.approvalStatus) }}
                </el-tag>
              </div>
              <p class="mt-3 text-sm text-slate-500">{{ row.description || '暂无课程说明' }}</p>
            </div>
            <div class="rounded-2xl bg-slate-100 px-3 py-2 text-right">
              <p class="text-xs text-slate-500">预约人数</p>
              <p class="mt-1 text-lg font-semibold text-slate-900">{{ row.bookedCount }}</p>
            </div>
          </div>

          <div class="mt-5 grid grid-cols-1 gap-3 text-sm text-slate-600 md:grid-cols-2">
            <p>开始时间：<span class="font-medium text-slate-900">{{ row.startTime }}</span></p>
            <p>上课地点：<span class="font-medium text-slate-900">{{ row.location }}</span></p>
            <p>收费方式：<span class="font-medium text-slate-900">{{ getCourseChargeTypeLabel(row.chargeType) }}</span></p>
            <p>课程价格：<span class="font-medium text-slate-900">{{ row.chargeType === 'FREE' ? '免费' : '¥' + row.price }}</span></p>
            <p>容量上限：<span class="font-medium text-slate-900">{{ row.capacity }}</span></p>
            <p>审批备注：<span class="font-medium text-slate-900">{{ row.reviewRemark || '暂无' }}</span></p>
          </div>

          <div class="mt-5 flex flex-wrap gap-2">
            <el-button type="primary" plain @click="openEdit(row)">编辑</el-button>
            <el-button plain @click="openMembers(row)">预约成员</el-button>
            <el-button type="success" plain @click="router.push('/coach-members')">独立成员页</el-button>
          </div>
        </article>

        <el-empty v-if="!records.length && !loading" description="当前暂无课程" />
      </div>
      <div class="mt-6 flex justify-end" v-if="records.length > coursePageSize">
        <el-pagination v-model:current-page="coursePage" v-model:page-size="coursePageSize" layout="total, prev, pager, next" :total="records.length" background />
      </div>
    </section>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑课程申请' : '提交新课程'" width="720px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <div class="grid grid-cols-1 gap-x-4 md:grid-cols-2">
          <el-form-item label="课程名称" prop="name"><el-input v-model="form.name" /></el-form-item>
          <el-form-item label="容量"><el-input-number v-model="form.capacity" :min="1" class="w-full" /></el-form-item>
          <el-form-item label="开始时间" prop="startTime"><el-date-picker v-model="form.startTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" class="w-full" /></el-form-item>
          <el-form-item label="结束时间" prop="endTime"><el-date-picker v-model="form.endTime" type="datetime" value-format="YYYY-MM-DD HH:mm:ss" class="w-full" /></el-form-item>
          <el-form-item label="上课场地" prop="location"><el-input v-model="form.location" /></el-form-item>
          <el-form-item label="收费方式" prop="chargeType"><el-select v-model="form.chargeType" class="w-full" @change="syncChargeType"><el-option label="免费课程" value="FREE" /><el-option label="付费课程" value="PAID" /></el-select></el-form-item>
          <el-form-item label="课程价格"><el-input-number v-model="form.price" :disabled="form.chargeType === 'FREE'" :min="0" :precision="2" class="w-full" /></el-form-item>
        </div>
        <el-form-item label="课程描述"><el-input v-model="form.description" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="dialogVisible = false">取消</el-button><el-button type="primary" @click="submit">提交审批</el-button></template>
    </el-dialog>

    <el-dialog v-model="memberVisible" title="预约成员" width="960px">
      <div class="mb-4 rounded-2xl border border-slate-200 bg-slate-50 p-4 text-sm text-slate-600">
        <div class="flex flex-wrap items-center gap-4">
          <span>课程：<span class="font-semibold text-slate-900">{{ currentCourse?.name || '--' }}</span></span>
          <span>当前预约：<span class="font-semibold text-slate-900">{{ bookedCount }}</span></span>
          <span>总记录：<span class="font-semibold text-slate-900">{{ members.length }}</span></span>
        </div>
      </div>
      <div class="grid grid-cols-1 gap-4 xl:grid-cols-2">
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
      <el-empty v-if="!members.length" description="当前课程暂无成员记录" />
    </el-dialog>
  </div>
</template>
