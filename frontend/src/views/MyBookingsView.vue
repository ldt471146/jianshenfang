<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { userApi } from '@/api/modules'

const loading = ref(false)
const records = ref<any[]>([])

async function loadData() {
  loading.value = true
  try {
    const res = await userApi.myBookings()
    records.value = res.data
  } finally {
    loading.value = false
  }
}

async function cancel(row: any) {
  await ElMessageBox.confirm(`确定取消「${row.courseName}」的预约吗？`, '取消预约', { type: 'warning' })
  await userApi.cancelCourse(row.courseId)
  ElMessage.success('预约已取消')
  await loadData()
}

onMounted(loadData)
</script>

<template>
  <section class="content-card p-6">
    <div class="section-toolbar">
      <div>
        <h3 class="page-title !text-xl">我的预约记录</h3>
        <p class="page-subtitle">查看课程预约状态，支持取消未开课的预约记录。</p>
      </div>
    </div>

    <el-table v-loading="loading" :data="records" class="mt-6" stripe>
      <el-table-column prop="courseName" label="课程名称" min-width="160" />
      <el-table-column prop="coachName" label="教练" min-width="120" />
      <el-table-column prop="startTime" label="开始时间" min-width="180" />
      <el-table-column prop="location" label="地点" min-width="120" />
      <el-table-column prop="status" label="状态" min-width="120">
        <template #default="{ row }">
          <el-tag :type="row.status === 'BOOKED' ? 'success' : 'info'">{{ row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="120">
        <template #default="{ row }">
          <el-button link type="danger" :disabled="row.status !== 'BOOKED'" @click="cancel(row)">取消预约</el-button>
        </template>
      </el-table-column>
    </el-table>
  </section>
</template>
