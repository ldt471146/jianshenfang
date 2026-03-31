<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { adminApi, userApi } from '@/api/modules'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const isAdmin = computed(() => authStore.userInfo?.role === 'ADMIN')
const loading = ref(false)
const records = ref<any[]>([])
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()
const keyword = ref('')

const form = reactive({
  id: undefined as number | undefined,
  title: '',
  content: '',
  pinned: false,
})

const rules: FormRules = {
  title: [{ required: true, message: '请输入公告标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入公告内容', trigger: 'blur' }],
}

async function loadData() {
  loading.value = true
  try {
    const res = isAdmin.value
      ? await adminApi.announcements({ keyword: keyword.value })
      : await userApi.announcements()
    records.value = res.data
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { id: undefined, title: '', content: '', pinned: false })
  dialogVisible.value = true
}

function openEdit(row: any) {
  Object.assign(form, row)
  dialogVisible.value = true
}

async function submit() {
  await formRef.value?.validate()
  await adminApi.saveAnnouncement(form)
  ElMessage.success('公告保存成功')
  dialogVisible.value = false
  await loadData()
}

async function remove(row: any) {
  await ElMessageBox.confirm(`确定删除公告「${row.title}」吗？`, '删除确认', { type: 'warning' })
  await adminApi.deleteAnnouncement(row.id)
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
          <h3 class="page-title !text-xl">{{ isAdmin ? '公告发布与维护' : '馆内公告' }}</h3>
          <p class="page-subtitle">统一发布课程调整、营业时间、活动安排等重要信息。</p>
        </div>
        <div v-if="isAdmin" class="flex flex-col gap-3 md:flex-row">
          <el-input
            v-model="keyword"
            clearable
            placeholder="搜索标题或内容"
            style="width: 240px"
            @keyup.enter="loadData"
          />
          <el-button @click="loadData">搜索</el-button>
          <el-button type="primary" @click="openCreate">发布公告</el-button>
        </div>
      </div>
    </section>

    <div v-if="records.length" class="grid grid-cols-1 gap-4 xl:grid-cols-2">
      <div v-for="item in records" :key="item.id" class="content-card p-6">
        <div class="flex items-start justify-between gap-4">
          <div>
            <div class="logo-badge">{{ item.pinned ? '置顶公告' : '系统公告' }}</div>
            <h3 class="mt-4 text-xl font-semibold text-slate-900">{{ item.title }}</h3>
          </div>
          <el-tag :type="item.pinned ? 'primary' : 'info'">{{ item.pinned ? '置顶' : '普通' }}</el-tag>
        </div>
        <p class="mt-4 text-sm leading-7 text-slate-600">{{ item.content }}</p>
        <div class="mt-5 flex items-center justify-between">
          <span class="text-xs text-slate-400">{{ item.publishedAt || item.createdAt }}</span>
          <div v-if="isAdmin" class="flex gap-3">
            <el-button link type="primary" @click="openEdit(item)">编辑</el-button>
            <el-button link type="danger" @click="remove(item)">删除</el-button>
          </div>
        </div>
      </div>
    </div>

    <section v-else class="content-card p-10">
      <el-empty :description="isAdmin ? '没有匹配的公告结果' : '暂无公告'" />
    </section>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑公告' : '发布公告'" width="620px">
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="5" />
        </el-form-item>
        <el-form-item label="置顶">
          <el-switch v-model="form.pinned" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
