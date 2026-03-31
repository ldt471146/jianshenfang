<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { authApi } from '@/api/modules'

const router = useRouter()
const formRef = ref<FormInstance>()
const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  gender: '男',
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  realName: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
}

async function submit() {
  await formRef.value?.validate()
  loading.value = true
  try {
    await authApi.register(form)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="auth-shell flex min-h-screen items-center justify-center px-4 py-8">
    <div class="auth-panel w-full max-w-3xl p-6 md:p-8">
      <div class="mx-auto max-w-xl">
        <div class="logo-badge">欢迎加入</div>
        <h1 class="mt-5 text-3xl font-semibold tracking-tight text-slate-900">创建您的系统账号</h1>
        <p class="mt-2 text-sm text-slate-500">注册后即可作为普通用户登录，后续办理会员卡后可预约课程。</p>

        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" class="mt-8 grid grid-cols-1 gap-x-4 md:grid-cols-2">
          <el-form-item label="账号" prop="username">
            <el-input v-model="form.username" placeholder="如：zhangsan" />
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" show-password placeholder="请输入密码" />
          </el-form-item>
          <el-form-item label="姓名" prop="realName">
            <el-input v-model="form.realName" placeholder="请输入真实姓名" />
          </el-form-item>
          <el-form-item label="手机号" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号" />
          </el-form-item>
          <el-form-item label="邮箱">
            <el-input v-model="form.email" placeholder="选填" />
          </el-form-item>
          <el-form-item label="性别">
            <el-select v-model="form.gender" class="w-full">
              <el-option label="男" value="男" />
              <el-option label="女" value="女" />
            </el-select>
          </el-form-item>
        </el-form>

        <div class="mt-2 flex items-center justify-between gap-3">
          <RouterLink class="text-sm font-medium text-blue-700 no-underline hover:text-blue-800" to="/login">已有账号？去登录</RouterLink>
          <el-button type="primary" size="large" :loading="loading" @click="submit">提交注册</el-button>
        </div>
      </div>
    </div>
  </div>
</template>
