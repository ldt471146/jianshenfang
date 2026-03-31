<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { userApi } from '@/api/modules'
import { getMembershipStatusLabel, getMembershipTypeLabel } from '@/utils/display'

const loading = ref(false)
const profileRef = ref<FormInstance>()
const passwordRef = ref<FormInstance>()
const membership = ref<any>(null)

const profileForm = reactive({
  realName: '',
  phone: '',
  email: '',
  gender: '男',
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
})

const profileRules: FormRules = {
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
}

const passwordRules: FormRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [{ required: true, message: '请输入新密码', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    const res = await userApi.profile()
    Object.assign(profileForm, res.data.userInfo)
    membership.value = res.data.membership
  } finally {
    loading.value = false
  }
}

async function submitProfile() {
  await profileRef.value?.validate()
  await userApi.updateProfile(profileForm)
  ElMessage.success('个人资料已更新')
  await loadData()
}

async function submitPassword() {
  await passwordRef.value?.validate()
  await userApi.updatePassword(passwordForm)
  ElMessage.success('密码修改成功，请牢记新密码')
  Object.assign(passwordForm, { oldPassword: '', newPassword: '' })
}

onMounted(loadData)
</script>

<template>
  <div v-loading="loading" class="grid grid-cols-1 gap-6 xl:grid-cols-[1fr_0.42fr]">
    <section class="content-card p-6">
      <h3 class="page-title !text-xl">个人资料维护</h3>
      <p class="page-subtitle mt-2">支持修改姓名、手机号、邮箱等基础信息。</p>

      <el-form ref="profileRef" :model="profileForm" :rules="profileRules" label-position="top" class="mt-6 grid grid-cols-1 gap-x-4 md:grid-cols-2">
        <el-form-item label="姓名" prop="realName">
          <el-input v-model="profileForm.realName" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="profileForm.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="profileForm.email" />
        </el-form-item>
        <el-form-item label="性别">
          <el-select v-model="profileForm.gender" class="w-full">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
      </el-form>

      <el-button type="primary" @click="submitProfile">保存资料</el-button>

      <div class="mt-10 border-t border-slate-200 pt-8">
        <h3 class="page-title !text-xl">修改密码</h3>
        <el-form ref="passwordRef" :model="passwordForm" :rules="passwordRules" label-position="top" class="mt-6 grid grid-cols-1 gap-x-4 md:grid-cols-2">
          <el-form-item label="旧密码" prop="oldPassword">
            <el-input v-model="passwordForm.oldPassword" show-password />
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input v-model="passwordForm.newPassword" show-password />
          </el-form-item>
        </el-form>
        <el-button type="primary" plain @click="submitPassword">更新密码</el-button>
      </div>
    </section>

    <aside class="space-y-6">
      <section class="content-card p-6">
        <h3 class="page-title !text-xl">会员状态</h3>
        <div class="mt-5 space-y-4">
          <div class="rounded-2xl border border-slate-200 bg-slate-50 p-4">
            <p class="text-xs uppercase tracking-[0.2em] text-slate-400">会员类型</p>
            <p class="mt-3 text-lg font-semibold text-slate-900">{{ membership ? getMembershipTypeLabel(membership?.membershipType) : '暂未开卡' }}</p>
          </div>
          <div class="rounded-2xl border border-slate-200 bg-slate-50 p-4">
            <p class="text-xs uppercase tracking-[0.2em] text-slate-400">当前状态</p>
            <p class="mt-3 text-lg font-semibold text-slate-900">{{ membership ? getMembershipStatusLabel(membership?.status) : '未激活' }}</p>
          </div>
          <div class="rounded-2xl border border-slate-200 bg-slate-50 p-4">
            <p class="text-xs uppercase tracking-[0.2em] text-slate-400">到期时间</p>
            <p class="mt-3 text-lg font-semibold text-slate-900">{{ membership?.endDate || '--' }}</p>
          </div>
        </div>
      </section>
    </aside>
  </div>
</template>
