<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi } from '@/api/modules'
import { getApprovalStatusLabel, getMembershipTypeLabel, getCourseChargeTypeLabel } from '@/utils/display'

const loading = ref(false)
const membershipRequests = ref<any[]>([])
const courseRequests = ref<any[]>([])
const membershipPage = ref(1)
const membershipPageSize = ref(8)
const coursePage = ref(1)
const coursePageSize = ref(8)
const pendingCourses = computed(() => courseRequests.value.filter((item) => item.approvalStatus === 'PENDING'))
const pagedMembershipRequests = computed(() => {
  const start = (membershipPage.value - 1) * membershipPageSize.value
  return membershipRequests.value.slice(start, start + membershipPageSize.value)
})
const pagedPendingCourses = computed(() => {
  const start = (coursePage.value - 1) * coursePageSize.value
  return pendingCourses.value.slice(start, start + coursePageSize.value)
})

async function loadData() {
  loading.value = true
  try {
    const [memberRes, courseRes] = await Promise.all([adminApi.membershipRequests(), adminApi.pendingCourses()])
    membershipRequests.value = memberRes.data || []
    courseRequests.value = courseRes.data || []
    if ((membershipPage.value - 1) * membershipPageSize.value >= membershipRequests.value.length) membershipPage.value = 1
    if ((coursePage.value - 1) * coursePageSize.value >= pendingCourses.value.length) coursePage.value = 1
  } finally {
    loading.value = false
  }
}

async function approveMembership(row: any) { await adminApi.approveMembershipRequest(row.id); ElMessage.success('会员申请已通过'); await loadData() }
async function rejectMembership(row: any) { await adminApi.rejectMembershipRequest(row.id, { reviewRemark: '当前申请不符合开通要求' }); ElMessage.success('会员申请已驳回'); await loadData() }
async function approveCourse(row: any) { await adminApi.approveCourse(row.id); ElMessage.success('课程审批已通过'); await loadData() }
async function rejectCourse(row: any) { await adminApi.rejectCourse(row.id, { reviewRemark: '请调整课程时间或收费信息后重新提交' }); ElMessage.success('课程已驳回'); await loadData() }

onMounted(loadData)
</script>

<template>
  <div v-loading="loading" class="space-y-6">
    <section class="content-card p-6">
      <div class="section-toolbar">
        <div>
          <h3 class="page-title !text-xl">会员申请审批</h3>
          <p class="page-subtitle">用户只能申请管理员配置好的会员卡套餐，审批通过后正式生效。</p>
        </div>
      </div>
      <el-table :data="pagedMembershipRequests" class="mt-6" stripe>
        <el-table-column prop="realName" label="用户" min-width="120" />
        <el-table-column prop="planName" label="申请套餐" min-width="120" />
        <el-table-column prop="membershipType" label="会员类型" min-width="100"><template #default="{ row }">{{ getMembershipTypeLabel(row.membershipType) }}</template></el-table-column>
        <el-table-column prop="amount" label="价格" min-width="100" />
        <el-table-column prop="status" label="状态" min-width="100"><template #default="{ row }"><el-tag :type="row.status === 'APPROVED' ? 'success' : row.status === 'REJECTED' ? 'danger' : 'warning'">{{ getApprovalStatusLabel(row.status) }}</el-tag></template></el-table-column>
        <el-table-column prop="reviewRemark" label="备注" min-width="180" />
        <el-table-column label="操作" min-width="160" fixed="right"><template #default="{ row }"><el-button v-if="row.status === 'PENDING'" link type="primary" @click="approveMembership(row)">通过</el-button><el-button v-if="row.status === 'PENDING'" link type="danger" @click="rejectMembership(row)">驳回</el-button><span v-else class="text-slate-400">已处理</span></template></el-table-column>
      </el-table>
      <div class="mt-6 flex justify-end" v-if="membershipRequests.length > membershipPageSize">
        <el-pagination
          v-model:current-page="membershipPage"
          v-model:page-size="membershipPageSize"
          layout="total, prev, pager, next"
          :total="membershipRequests.length"
          background
        />
      </div>
    </section>

    <section class="content-card p-6">
      <div class="section-toolbar">
        <div>
          <h3 class="page-title !text-xl">教练课程审批</h3>
          <p class="page-subtitle">教练可提交免费课或付费课，管理员审核后才会在前台开放。</p>
        </div>
      </div>
      <el-table :data="pagedPendingCourses" class="mt-6" stripe>
        <el-table-column prop="name" label="课程" min-width="160" />
        <el-table-column prop="coachName" label="教练" min-width="120" />
        <el-table-column prop="startTime" label="开始时间" min-width="180" />
        <el-table-column label="收费方式" min-width="120"><template #default="{ row }">{{ getCourseChargeTypeLabel(row.chargeType) }}</template></el-table-column>
        <el-table-column prop="price" label="价格" min-width="100" />
        <el-table-column prop="location" label="场地" min-width="140" />
        <el-table-column label="操作" min-width="180" fixed="right"><template #default="{ row }"><el-button link type="primary" @click="approveCourse(row)">通过</el-button><el-button link type="danger" @click="rejectCourse(row)">驳回</el-button></template></el-table-column>
      </el-table>
      <div class="mt-6 flex justify-end" v-if="pendingCourses.length > coursePageSize">
        <el-pagination
          v-model:current-page="coursePage"
          v-model:page-size="coursePageSize"
          layout="total, prev, pager, next"
          :total="pendingCourses.length"
          background
        />
      </div>
    </section>
  </div>
</template>
