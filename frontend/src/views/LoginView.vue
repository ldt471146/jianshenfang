<script setup lang="ts">
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { Lock, User } from '@element-plus/icons-vue'
import { authApi, publicApi } from '@/api/modules'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const loading = ref(false)
const announcements = ref<any[]>([])
const formRef = ref<FormInstance>()
const form = reactive({
  username: 'coach01',
  password: '123456',
})

const topAnnouncements = computed(() => announcements.value.slice(0, 3))

const demoAccounts = [
  { label: '管理员', username: 'admin', password: '123456' },
  { label: '教练', username: 'coach01', password: '123456' },
  { label: '会员用户', username: 'member', password: '123456' },
  { label: '普通用户', username: 'user01', password: '123456' },
]

const rules: FormRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

publicApi.announcements().then((res: any) => {
  announcements.value = res.data || []
}).catch(() => {})

async function handleLogin() {
  await formRef.value?.validate()
  loading.value = true
  try {
    const res = await authApi.login(form)
    authStore.setAuth(res.data.token, res.data.userInfo)
    ElMessage.success(`欢迎回来，${res.data.userInfo.realName}`)
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}

function applyDemoAccount(item: { username: string; password: string }) {
  form.username = item.username
  form.password = item.password
}
</script>

<template>
  <div class="auth-shell flex items-center justify-center px-4 py-8">
    <div class="auth-panel grid w-full max-w-6xl grid-cols-1 gap-8 p-4 md:p-6 xl:grid-cols-[1.15fr_0.85fr]">
      <section class="login-visual hidden min-h-[720px] flex-col justify-between p-8 text-white xl:flex">
        <div>
          <div class="auth-brand-badge">PeakForm Club</div>
          <h1 class="mt-6 max-w-xl text-4xl font-semibold leading-tight tracking-tight">
            让会员运营、课程排期与现场服务，在同一套系统里稳定协同。
          </h1>
          <p class="mt-4 max-w-lg text-base leading-7 text-slate-200">
            面向真实健身房门店的日常管理场景设计，信息层级清楚，流程直接，适合前台、店长与运营人员高频使用。
          </p>
        </div>

        <div class="space-y-4">
          <div class="flex items-center justify-between text-sm text-slate-200">
            <span class="text-xs uppercase tracking-[0.24em] text-slate-300">场馆公告</span>
            <span class="rounded-full border border-white/12 bg-white/8 px-3 py-1 text-xs text-slate-100">登录前可查看</span>
          </div>
          <div class="mt-4 space-y-4">
            <div v-for="item in topAnnouncements" :key="item.id" class="announce-card">
              <div class="flex items-center justify-between gap-3">
                <h3 class="text-base font-semibold text-white">{{ item.title }}</h3>
                <el-tag size="small" effect="dark" :type="item.pinned ? 'primary' : 'info'">
                  {{ item.pinned ? '置顶' : '公告' }}
                </el-tag>
              </div>
              <p class="mt-3 text-sm leading-7">{{ item.content }}</p>
            </div>
          </div>
        </div>
      </section>

      <section class="flex min-h-[720px] items-center justify-center p-4 md:p-8">
        <div class="w-full max-w-md">
          <div class="auth-form-badge">PeakForm Club</div>
          <h2 class="mt-5 text-3xl font-semibold tracking-tight text-slate-900">欢迎登录</h2>
          <p class="mt-2 text-sm leading-6 text-slate-500">
            支持管理员、教练、会员用户三类角色登录。可直接点击下方演示账号，快速体验不同业务流程。
          </p>

          <div class="auth-form-panel">
            <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" @keyup.enter="handleLogin">
              <el-form-item label="账号" prop="username">
                <el-input v-model="form.username" placeholder="请输入账号" :prefix-icon="User" />
              </el-form-item>
              <el-form-item label="密码" prop="password">
                <el-input v-model="form.password" show-password placeholder="请输入密码" :prefix-icon="Lock" />
              </el-form-item>
              <div class="mt-2 flex items-center justify-between text-sm">
                <span class="text-slate-400">支持管理员、教练与普通用户角色分流</span>
                <RouterLink class="font-medium text-blue-700 no-underline hover:text-blue-800" to="/register">立即注册</RouterLink>
              </div>
              <el-button class="mt-6 w-full" type="primary" size="large" :loading="loading" @click="handleLogin">
                登录系统
              </el-button>
            </el-form>

            <div class="auth-demo-panel">
              <p class="font-semibold text-slate-900">演示账号</p>
              <p class="mt-2 text-xs leading-6 text-slate-500">点击账号卡片可自动填入登录表单。</p>
              <div class="mt-3 flex flex-wrap gap-2">
                <button
                  v-for="item in demoAccounts"
                  :key="item.label"
                  type="button"
                  class="auth-demo-chip cursor-pointer border-0"
                  @click="applyDemoAccount(item)"
                >
                  {{ item.label }}：{{ item.username }} / {{ item.password }}
                </button>
              </div>
            </div>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>
