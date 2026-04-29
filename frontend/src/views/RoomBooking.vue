<template>
  <div v-loading="loading">
    <el-page-header @back="$router.back()" :content="room?.name || '会议室预定'" />

    <el-card v-if="room" style="margin-top: 16px;">
      <p><b>位置：</b>{{ room.location }} | <b>容量：</b>{{ room.capacity }} 人</p>
      <p>{{ room.description }}</p>
    </el-card>

    <el-card style="margin-top: 16px;">
      <div class="toolbar">
        <span>选择日期：</span>
        <el-date-picker v-model="date" type="date" value-format="YYYY-MM-DD"
          :clearable="false" @change="loadBookings" />
        <el-button type="primary" @click="openCreate">+ 新增预定</el-button>
      </div>

      <h3>当日时间段（每行 1 小时，绿色=空闲，红色=已预定）</h3>
      <div class="slots">
        <div v-for="slot in slots" :key="slot.hour"
             :class="['slot', slot.booked ? 'busy' : 'free']"
             @click="!slot.booked && quickBook(slot)">
          <div class="time">{{ pad(slot.hour) }}:00 - {{ pad(slot.hour + 1) }}:00</div>
          <div class="info">
            <template v-if="slot.booked">
              <el-tag type="danger" size="small">已预定</el-tag>
              <span class="title">{{ slot.booked.title }}</span>
            </template>
            <template v-else>
              <el-tag type="success" size="small">空闲</el-tag>
              <span class="title">点击快速预定</span>
            </template>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 自定义预定弹窗 -->
    <el-dialog v-model="dialogVisible" title="新增预定" width="480px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="主题">
          <el-input v-model="form.title" placeholder="例如：周会" />
        </el-form-item>
        <el-form-item label="开始">
          <el-date-picker v-model="form.startTime" type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss" placeholder="选择开始时间" />
        </el-form-item>
        <el-form-item label="结束">
          <el-date-picker v-model="form.endTime" type="datetime"
            value-format="YYYY-MM-DDTHH:mm:ss" placeholder="选择结束时间" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submit">确认预定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '../api/http'

const route = useRoute()
const roomId = route.params.id

const loading = ref(false)
const submitting = ref(false)
const room = ref(null)
const bookings = ref([])
const date = ref(new Date().toISOString().slice(0, 10))

const dialogVisible = ref(false)
const form = reactive({ title: '', startTime: '', endTime: '' })

const pad = n => String(n).padStart(2, '0')

const slots = computed(() => {
  const arr = []
  for (let h = 8; h < 21; h++) {
    const slotStart = new Date(`${date.value}T${pad(h)}:00:00`)
    const slotEnd = new Date(`${date.value}T${pad(h + 1)}:00:00`)
    const booked = bookings.value.find(b => {
      const bs = new Date(b.startTime)
      const be = new Date(b.endTime)
      return bs < slotEnd && be > slotStart
    })
    arr.push({ hour: h, booked })
  }
  return arr
})

onMounted(async () => {
  loading.value = true
  try {
    room.value = await http.get(`/rooms/${roomId}`)
    await loadBookings()
  } finally {
    loading.value = false
  }
})

async function loadBookings() {
  bookings.value = await http.get('/bookings', { params: { roomId, date: date.value } })
}

function openCreate() {
  form.title = ''
  form.startTime = `${date.value}T09:00:00`
  form.endTime = `${date.value}T10:00:00`
  dialogVisible.value = true
}

async function quickBook(slot) {
  try {
    await ElMessageBox.confirm(
      `预定 ${pad(slot.hour)}:00 - ${pad(slot.hour + 1)}:00 ？`,
      '快速预定', { type: 'info' }
    )
  } catch { return }
  const start = `${date.value}T${pad(slot.hour)}:00:00`
  const end = `${date.value}T${pad(slot.hour + 1)}:00:00`
  await doCreate({ title: '会议', startTime: start, endTime: end })
}

async function submit() {
  if (!form.startTime || !form.endTime) {
    ElMessage.warning('请选择开始和结束时间')
    return
  }
  submitting.value = true
  try {
    await doCreate({ ...form })
    dialogVisible.value = false
  } finally {
    submitting.value = false
  }
}

async function doCreate(payload) {
  await http.post('/bookings', { roomId: Number(roomId), ...payload })
  ElMessage.success('预定成功')
  await loadBookings()
}
</script>

<style scoped>
.toolbar { display: flex; align-items: center; gap: 12px; margin-bottom: 16px; }
.toolbar > :last-child { margin-left: auto; }
.slots { display: grid; grid-template-columns: repeat(auto-fill, minmax(220px, 1fr)); gap: 12px; }
.slot {
  border-radius: 8px; padding: 12px 14px; cursor: pointer;
  border: 1px solid transparent; transition: all .2s;
}
.slot.free { background: #f0f9eb; border-color: #e1f3d8; }
.slot.free:hover { border-color: #67c23a; transform: translateY(-2px); }
.slot.busy { background: #fef0f0; border-color: #fde2e2; cursor: not-allowed; }
.slot .time { font-weight: 600; color: #303133; margin-bottom: 6px; }
.slot .info { display: flex; align-items: center; gap: 8px; font-size: 12px; color: #606266; }
.slot .title { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
</style>
