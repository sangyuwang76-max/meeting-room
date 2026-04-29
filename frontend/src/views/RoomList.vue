<template>
  <div>
    <h2>会议室列表</h2>
    <el-row :gutter="20" v-loading="loading">
      <el-col :span="8" v-for="r in rooms" :key="r.id" style="margin-bottom: 20px;">
        <el-card shadow="hover" class="room-card">
          <h3>{{ r.name }}</h3>
          <p><el-icon><Location /></el-icon> {{ r.location }}</p>
          <p><el-icon><User /></el-icon> 容纳 {{ r.capacity }} 人</p>
          <p class="desc">{{ r.description }}</p>
          <el-button type="primary" @click="$router.push(`/rooms/${r.id}/booking`)">
            查看 / 预定
          </el-button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Location, User } from '@element-plus/icons-vue'
import http from '../api/http'

const rooms = ref([])
const loading = ref(false)

onMounted(async () => {
  loading.value = true
  try {
    rooms.value = await http.get('/rooms')
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
h2 { margin-top: 0; }
.room-card h3 { margin: 0 0 12px; color: #303133; }
.room-card p { margin: 6px 0; color: #606266; display: flex; align-items: center; gap: 6px; }
.desc { color: #909399; font-size: 13px; min-height: 40px; }
</style>
