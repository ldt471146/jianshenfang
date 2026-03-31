<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { adminApi } from '@/api/modules'
import { getMembershipStatusLabel, getMembershipTypeLabel } from '@/utils/display'

const loading = ref(false)
const users = ref<any[]>([])
const memberships = ref<any[]>([])
const plans = ref<any[]>([])
const openVisible = ref(false)
const renewVisible = ref(false)
const planVisible = ref(false)
const openFormRef = ref<FormInstance>()
const renewFormRef = ref<FormInstance>()
const planFormRef = ref<FormInstance>()
const planPage = ref(1)
const planPageSize = ref(6)
const membershipPage = ref(1)
const membershipPageSize = ref(8)

const openForm = reactive({ userId: undefined as number | undefined, planId: undefined as number | undefined, remark: '' })
const renewForm = reactive({ userId: undefined as number | undefined, planId: undefined as number | undefined })
const planForm = reactive({ id: undefined as number | undefined, name: '', membershipType: 'MONTH', durationDays: 30, price: 199, enabled: true, description: '' })

const pagedPlans = computed(() => {
  const start = (planPage.value - 1) * planPageSize.value
  return plans.value.slice(start, start + planPageSize.value)
})

const pagedMemberships = computed(() => {
  const start = (membershipPage.value - 1) * membershipPageSize.value
  return memberships.value.slice(start, start + membershipPageSize.value)
})

const rules: FormRules = { userId: [{ required: true, message: '请选择用户', trigger: 'change' }], planId: [{ required: true, message: '请选择会员套餐', trigger: 'change' }] }
const planRules: FormRules = { name: [{ required: true, message: '请输入套餐名称', trigger: 'blur' }] }

async function loadData() {
  loading.value = true
  try {
    const [userRes, memberRes, planRes] = await Promise.all([adminApi.users({ pageNum: 1, pageSize: 100 }), adminApi.memberships(), adminApi.membershipPlans()])
    users.value = userRes.data.records.filter((item: any) => item.role === 'USER')
    memberships.value = memberRes.data || []
    plans.value = planRes.data || []
    if ((planPage.value - 1) * planPageSize.value >= plans.value.length) planPage.value = 1
    if ((membershipPage.value - 1) * membershipPageSize.value >= memberships.value.length) membershipPage.value = 1
  } finally {
    loading.value = false
  }
}

function openCreatePlan() {
  Object.assign(planForm, { id: undefined, name: '', membershipType: 'MONTH', durationDays: 30, price: 199, enabled: true, description: '' })
  planVisible.value = true
}
function editPlan(row: any) { Object.assign(planForm, row); planVisible.value = true }
async function submitPlan() {
  await planFormRef.value?.validate()
  await adminApi.saveMembershipPlan(planForm)
  ElMessage.success('会员套餐已保存')
  planVisible.value = false
  await loadData()
}
async function submitOpen() {
  await openFormRef.value?.validate()
  await adminApi.openMembership(openForm)
  ElMessage.success('会员卡办理成功')
  openVisible.value = false
  await loadData()
}
function openRenew(row: any) {
  renewForm.userId = row.userId
  renewForm.planId = plans.value[0]?.id
  renewVisible.value = true
}
async function submitRenew() {
  await renewFormRef.value?.validate()
  await adminApi.renewMembership(renewForm)
  ElMessage.success('续费成功')
  renewVisible.value = false
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="space-y-6">
    <section class="content-card p-6">
      <div class="section-toolbar">
        <div>
          <h3 class="page-title !text-xl">会员套餐配置</h3>
          <p class="page-subtitle">管理员统一维护周卡、月卡、年卡的价格、有效天数和启用状态。</p>
        </div>
        <el-button type="primary" @click="openCreatePlan">新增套餐</el-button>
      </div>
      <el-table v-loading="loading" :data="pagedPlans" class="mt-6" stripe>
        <el-table-column prop="name" label="套餐名称" min-width="120" />
        <el-table-column prop="membershipType" label="会员类型" min-width="100"><template #default="{ row }">{{ getMembershipTypeLabel(row.membershipType) }}</template></el-table-column>
        <el-table-column prop="durationDays" label="有效天数" min-width="100" />
        <el-table-column prop="price" label="价格" min-width="100" />
        <el-table-column label="状态" min-width="100"><template #default="{ row }"><el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用中' : '已停用' }}</el-tag></template></el-table-column>
        <el-table-column prop="description" label="说明" min-width="180" />
        <el-table-column label="操作" min-width="100"><template #default="{ row }"><el-button link type="primary" @click="editPlan(row)">编辑</el-button></template></el-table-column>
      </el-table>
      <div class="mt-6 flex justify-end" v-if="plans.length > planPageSize">
        <el-pagination
          v-model:current-page="planPage"
          v-model:page-size="planPageSize"
          layout="total, prev, pager, next"
          :total="plans.length"
          background
        />
      </div>
    </section>

    <section class="content-card p-6">
      <div class="section-toolbar">
        <div>
          <h3 class="page-title !text-xl">会员档案与办卡续费</h3>
          <p class="page-subtitle">办卡与续费均基于管理员配置好的标准套餐，不允许手工输入金额。</p>
        </div>
        <el-button type="primary" @click="openVisible = true">办理会员卡</el-button>
      </div>
      <el-table v-loading="loading" :data="pagedMemberships" class="mt-6" stripe>
        <el-table-column prop="username" label="账号" min-width="120" />
        <el-table-column prop="realName" label="姓名" min-width="120" />
        <el-table-column prop="membershipType" label="会员类型" min-width="120"><template #default="{ row }">{{ getMembershipTypeLabel(row.membershipType) }}</template></el-table-column>
        <el-table-column prop="startDate" label="开卡日期" min-width="140" />
        <el-table-column prop="endDate" label="到期日期" min-width="140" />
        <el-table-column prop="status" label="状态" min-width="120"><template #default="{ row }"><el-tag :type="row.status === 'ACTIVE' ? 'success' : 'warning'">{{ getMembershipStatusLabel(row.status) }}</el-tag></template></el-table-column>
        <el-table-column prop="amount" label="金额" min-width="100" />
        <el-table-column label="操作" min-width="120"><template #default="{ row }"><el-button link type="primary" @click="openRenew(row)">续费</el-button></template></el-table-column>
      </el-table>
      <div class="mt-6 flex justify-end" v-if="memberships.length > membershipPageSize">
        <el-pagination
          v-model:current-page="membershipPage"
          v-model:page-size="membershipPageSize"
          layout="total, prev, pager, next"
          :total="memberships.length"
          background
        />
      </div>
    </section>

    <el-dialog v-model="planVisible" :title="planForm.id ? '编辑会员套餐' : '新增会员套餐'" width="560px">
      <el-form ref="planFormRef" :model="planForm" :rules="planRules" label-position="top">
        <el-form-item label="套餐名称" prop="name"><el-input v-model="planForm.name" /></el-form-item>
        <div class="grid grid-cols-1 gap-x-4 md:grid-cols-2">
          <el-form-item label="会员类型"><el-select v-model="planForm.membershipType" class="w-full"><el-option label="周卡" value="WEEK" /><el-option label="月卡" value="MONTH" /><el-option label="年卡" value="YEAR" /></el-select></el-form-item>
          <el-form-item label="有效天数"><el-input-number v-model="planForm.durationDays" :min="1" class="w-full" /></el-form-item>
          <el-form-item label="价格"><el-input-number v-model="planForm.price" :min="0" :precision="2" class="w-full" /></el-form-item>
          <el-form-item label="是否启用"><el-switch v-model="planForm.enabled" /></el-form-item>
        </div>
        <el-form-item label="说明"><el-input v-model="planForm.description" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="planVisible = false">取消</el-button><el-button type="primary" @click="submitPlan">保存</el-button></template>
    </el-dialog>

    <el-dialog v-model="openVisible" title="办理会员卡" width="560px">
      <el-form ref="openFormRef" :model="openForm" :rules="rules" label-position="top">
        <el-form-item label="选择用户" prop="userId"><el-select v-model="openForm.userId" class="w-full" filterable><el-option v-for="item in users" :key="item.id" :label="`${item.realName}（${item.username}）`" :value="item.id" /></el-select></el-form-item>
        <el-form-item label="会员套餐" prop="planId"><el-select v-model="openForm.planId" class="w-full"><el-option v-for="item in plans.filter((plan:any)=>plan.enabled)" :key="item.id" :label="`${item.name} / ¥${item.price}`" :value="item.id" /></el-select></el-form-item>
        <el-form-item label="备注"><el-input v-model="openForm.remark" type="textarea" :rows="3" /></el-form-item>
      </el-form>
      <template #footer><el-button @click="openVisible = false">取消</el-button><el-button type="primary" @click="submitOpen">确认办卡</el-button></template>
    </el-dialog>

    <el-dialog v-model="renewVisible" title="会员续费" width="520px">
      <el-form ref="renewFormRef" :model="renewForm" :rules="rules" label-position="top">
        <el-form-item label="续费套餐" prop="planId"><el-select v-model="renewForm.planId" class="w-full"><el-option v-for="item in plans.filter((plan:any)=>plan.enabled)" :key="item.id" :label="`${item.name} / ¥${item.price}`" :value="item.id" /></el-select></el-form-item>
      </el-form>
      <template #footer><el-button @click="renewVisible = false">取消</el-button><el-button type="primary" @click="submitRenew">确认续费</el-button></template>
    </el-dialog>
  </div>
</template>
