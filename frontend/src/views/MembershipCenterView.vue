<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { userApi } from '@/api/modules'
import { getMembershipStatusLabel, getMembershipTypeLabel, getApprovalStatusLabel } from '@/utils/display'

const loading = ref(false)
const membership = ref<any>(null)
const requests = ref<any[]>([])
const plans = ref<any[]>([])
const selectedPlanId = ref<number | null>(null)

const selectedPlan = computed(() => plans.value.find((item) => item.id === selectedPlanId.value) || null)

async function loadData() {
  loading.value = true
  try {
    const [profileRes, requestRes, planRes] = await Promise.all([
      userApi.profile(),
      userApi.myMembershipRequests(),
      userApi.membershipPlans(),
    ])
    membership.value = profileRes.data.membership
    requests.value = requestRes.data || []
    plans.value = planRes.data || []
    if (!selectedPlanId.value && plans.value.length) {
      selectedPlanId.value = plans.value[0].id
    }
  } finally {
    loading.value = false
  }
}

async function submit() {
  if (!selectedPlanId.value) {
    ElMessage.warning('请先选择会员卡套餐')
    return
  }
  await userApi.createMembershipRequest({ planId: selectedPlanId.value })
  ElMessage.success('会员开通申请已提交，等待管理员审核')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <div v-loading="loading" class="space-y-6">
    <section class="grid grid-cols-1 gap-4 xl:grid-cols-[0.9fr_1.1fr]">
      <div class="content-card p-6">
        <h3 class="page-title !text-xl">当前会员状态</h3>
        <div class="mt-5 space-y-4 text-sm text-slate-600">
          <p>状态：<span class="font-semibold text-slate-900">{{ getMembershipStatusLabel(membership?.status) }}</span></p>
          <p>类型：<span class="font-semibold text-slate-900">{{ getMembershipTypeLabel(membership?.membershipType) }}</span></p>
          <p>到期：<span class="font-semibold text-slate-900">{{ membership?.endDate || '--' }}</span></p>
        </div>
      </div>
      <div class="content-card p-6">
        <h3 class="page-title !text-xl">申请开通会员</h3>
        <p class="page-subtitle">会员卡价格由管理员统一配置。提交申请后，需管理员审核通过才会正式生效。</p>
        <div class="mt-5 grid grid-cols-1 gap-4 md:grid-cols-3">
          <button
            v-for="plan in plans"
            :key="plan.id"
            type="button"
            class="rounded-2xl border p-4 text-left transition-all duration-200"
            :class="selectedPlanId === plan.id ? 'border-blue-500 bg-blue-50 ring-2 ring-blue-100' : 'border-slate-200 bg-white hover:border-blue-200'"
            @click="selectedPlanId = plan.id"
          >
            <div class="flex items-center justify-between gap-3">
              <h4 class="text-lg font-semibold text-slate-900">{{ plan.name }}</h4>
              <span class="text-sm font-semibold text-blue-700">¥{{ plan.price }}</span>
            </div>
            <p class="mt-3 text-sm text-slate-500">类型：{{ getMembershipTypeLabel(plan.membershipType) }}</p>
            <p class="mt-1 text-sm text-slate-500">有效期：{{ plan.durationDays }} 天</p>
            <p class="mt-2 text-sm text-slate-600">{{ plan.description || '标准会员套餐' }}</p>
          </button>
        </div>
        <div class="mt-6 flex items-center justify-between rounded-2xl bg-slate-50 px-4 py-3 text-sm text-slate-600">
          <span>当前选择：{{ selectedPlan?.name || '未选择' }}</span>
          <el-button type="primary" @click="submit">提交开通申请</el-button>
        </div>
      </div>
    </section>

    <section class="content-card p-6">
      <h3 class="page-title !text-xl">我的会员申请记录</h3>
      <el-table :data="requests" class="mt-6" stripe>
        <el-table-column prop="planName" label="申请套餐" min-width="140" />
        <el-table-column prop="membershipType" label="会员类型" min-width="100">
          <template #default="{ row }">{{ getMembershipTypeLabel(row.membershipType) }}</template>
        </el-table-column>
        <el-table-column prop="amount" label="价格" min-width="100" />
        <el-table-column prop="status" label="审核状态" min-width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 'APPROVED' ? 'success' : row.status === 'REJECTED' ? 'danger' : 'warning'">
              {{ getApprovalStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="reviewRemark" label="审核备注" min-width="180" />
        <el-table-column prop="createdAt" label="申请时间" min-width="180" />
      </el-table>
    </section>
  </div>
</template>
