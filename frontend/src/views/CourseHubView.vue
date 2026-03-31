<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminApi, userApi } from '@/api/modules'
import { useAuthStore } from '@/stores/auth'
import { getCourseChargeTypeLabel } from '@/utils/display'

const authStore = useAuthStore()
const isAdmin = computed(() => authStore.userInfo?.role === 'ADMIN')
const loading = ref(false)
const records = ref<any[]>([])

async function loadData() {
  loading.value = true
  try {
    records.value = isAdmin.value ? (await adminApi.courses()).data : (await userApi.courses()).data
  } finally { loading.value = false }
}

async function bookCourse(row: any) {
  await userApi.bookCourse(row.id)
  ElMessage.success('预约成功')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <div class="space-y-6">
    <section v-if="isAdmin" class="content-card p-6">
      <h3 class="page-title !text-xl">课程总览</h3>
      <el-table v-loading="loading" :data="records" class="mt-6" stripe>
        <el-table-column prop="name" label="课程名称" min-width="160" />
        <el-table-column prop="coachName" label="教练" min-width="120" />
        <el-table-column prop="startTime" label="开始时间" min-width="180" />
        <el-table-column prop="location" label="场地" min-width="120" />
        <el-table-column label="收费方式" min-width="120"><template #default="{ row }">{{ getCourseChargeTypeLabel(row.chargeType) }}</template></el-table-column>
        <el-table-column prop="price" label="价格" min-width="100" />
      </el-table>
    </section>

    <section v-else class="space-y-6">
      <div class="content-card p-6">
        <h3 class="page-title !text-xl">会员课程中心</h3>
        <p class="page-subtitle mt-2">浏览可预约课程，查看免费课与付费课信息，选择适合自己的训练时间。</p>
      </div>
      <div class="grid grid-cols-1 gap-4 xl:grid-cols-2">
        <div v-for="item in records" :key="item.id" class="course-card">
          <div class="flex items-start justify-between gap-4">
            <div>
              <div class="logo-badge">{{ item.coachName }}</div>
              <h3 class="mt-4 text-xl font-semibold text-slate-900">{{ item.name }}</h3>
            </div>
            <el-tag :type="item.status === 'AVAILABLE' ? 'success' : item.status === 'FULL' ? 'warning' : 'info'">{{ item.status === 'AVAILABLE' ? '可预约' : item.status === 'FULL' ? '已满员' : '已结束' }}</el-tag>
          </div>
          <div class="grid grid-cols-2 gap-3 text-sm text-slate-600">
            <div><p class="text-slate-400">上课时间</p><p class="mt-1">{{ item.startTime }}</p></div>
            <div><p class="text-slate-400">上课地点</p><p class="mt-1">{{ item.location }}</p></div>
            <div><p class="text-slate-400">收费方式</p><p class="mt-1">{{ getCourseChargeTypeLabel(item.chargeType) }}</p></div>
            <div><p class="text-slate-400">课程价格</p><p class="mt-1 font-semibold text-slate-900">{{ item.chargeType === 'FREE' ? '免费' : '¥' + item.price }}</p></div>
          </div>
          <p class="text-sm leading-7 text-slate-600">{{ item.description }}</p>
          <div class="flex items-center justify-between">
            <span class="text-sm text-slate-500">已预约 {{ item.bookedCount }} / {{ item.capacity }}</span>
            <el-button type="primary" :disabled="item.status !== 'AVAILABLE'" @click="bookCourse(item)">立即预约</el-button>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>
