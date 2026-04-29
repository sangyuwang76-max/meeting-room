<template>
  <div v-loading="loading">
    <h2>我的预定</h2>
    <el-table :data="list" stripe>
      <el-table-column prop="roomName" label="会议室" />
      <el-table-column prop="title" label="主题" />
      <el-table-column prop="startTime" label="开始时间" :formatter="r => fmt(r.startTime)" />
      <el-table-column prop="endTime" label="结束时间" :formatter="r => fmt(r.endTime)" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button size="small" type="danger" @click="cancel(row)">取消</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api/http'

const list = ref([])
const loading = ref(false)

const fmt = s => s ? s.replace('T', ' ').slice(0, 16) : ''

async function load() {
  loading.value = true
  try {
    list.value = await http.get('/bookings/mine')
  } finally {
    loading.value = false
  }
}

async function cancel(row) {
  try {
    await ElMessageBox.confirm(`确定取消「${row.title}」？`, '提示', { type: 'warning' })
  } catch { return }
  await http.delete(`/bookings/${row.id}`)
  ElMessage.success('已取消')
  load()
}

onMounted(load)
</script>

<style scoped>
h2 { margin-top: 0; }
</style>
