<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { adminApi } from '@/api/modules'

const loading = ref(false)
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()
const records = ref<any[]>([])
const page = ref(1)
const pageSize = ref(8)
const pagedRecords = computed(() => {
  const start = (page.value - 1) * pageSize.value
  return records.value.slice(start, start + pageSize.value)
})
const form = reactive({
  id: undefined as number | undefined,
  userId: undefined as number | undefined,
  username: '',
  password: '',
  email: '',
  gender: '男',
  name: '',
  phone: '',
  specialty: '',
  level: '',
  intro: '',
  enabled: true,
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入教练姓名', trigger: 'blur' }],
  username: [{ required: true, message: '请输入教练账号', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    const res = await adminApi.coaches()
    records.value = res.data
    if ((page.value - 1) * pageSize.value >= records.value.length) page.value = 1
  } finally {
    loading.value = false
  }
}

function resetForm() {
  Object.assign(form, { id: undefined, userId: undefined, username: '', password: '', email: '', gender: '男', name: '', phone: '', specialty: '', level: '', intro: '', enabled: true })
}

function openCreate() {
  resetForm()
  dialogVisible.value = true
}

function openEdit(row: any) {
  Object.assign(form, { ...row, password: '' })
  dialogVisible.value = true
}

async function submit() {
  await formRef.value?.validate()
  await adminApi.saveCoach(form)
  ElMessage.success('教练信息已保存')
  dialogVisible.value = false
  await loadData()
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确定删除教练「${row.name}」吗？`, '删除确认', { type: 'warning' })
  await adminApi.deleteCoach(row.id)
  ElMessage.success('删除成功')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="space-y-6">
    <section class="content-card p-6">
      <div class="section-toolbar">
        <div>
          <h3 class="page-title !text-xl">教练账号与资料维护</h3>
          <p class="page-subtitle">管理员可统一创建教练登录账号，并绑定教练资料，供教练端独立登录使用。</p>
        </div>
        <el-button type="primary" @click="openCreate">新增教练</el-button>
      </div>

      <el-table v-loading="loading" :data="pagedRecords" class="mt-6" stripe>
        <el-table-column prop="name" label="姓名" min-width="120" />
        <el-table-column prop="username" label="登录账号" min-width="120" />
        <el-table-column prop="phone" label="手机号" min-width="140" />
        <el-table-column prop="specialty" label="擅长方向" min-width="160" />
        <el-table-column prop="level" label="级别" min-width="120" />
        <el-table-column prop="enabled" label="状态" min-width="100">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'info'">{{ row.enabled ? '启用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="180" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="mt-6 flex justify-end" v-if="records.length > pageSize">
        <el-pagination
          v-model:current-page="page"
          v-model:page-size="pageSize"
          layout="total, prev, pager, next"
          :total="records.length"
          background
        />
      </div>
    </section>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑教练' : '新增教练'" width="720px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="grid grid-cols-1 gap-x-4 md:grid-cols-2">
        <el-form-item label="教练姓名" prop="name"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="登录账号" prop="username"><el-input v-model="form.username" /></el-form-item>
        <el-form-item :label="form.id ? '新密码（留空则不修改）' : '登录密码'"><el-input v-model="form.password" show-password /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="性别">
          <el-select v-model="form.gender" class="w-full">
            <el-option label="男" value="男" />
            <el-option label="女" value="女" />
          </el-select>
        </el-form-item>
        <el-form-item label="擅长方向"><el-input v-model="form.specialty" /></el-form-item>
        <el-form-item label="教练级别"><el-input v-model="form.level" /></el-form-item>
        <el-form-item label="状态"><el-switch v-model="form.enabled" /></el-form-item>
      </el-form>
      <el-form label-position="top">
        <el-form-item label="简介"><el-input v-model="form.intro" type="textarea" :rows="4" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
