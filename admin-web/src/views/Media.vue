<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <div style="font-weight: 700">附件管理</div>
        <el-button @click="load">刷新</el-button>
      </div>
    </template>

    <el-table :data="items" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="username" label="所属用户" width="160" />
      <el-table-column prop="courseName" label="课程" width="180" />
      <el-table-column prop="noteTitle" label="笔记" width="220" />
      <el-table-column prop="type" label="类型" width="120" />
      <el-table-column prop="sizeBytes" label="大小(bytes)" width="140" />
      <el-table-column label="链接" min-width="240">
        <template #default="{ row }">
          <el-link :href="backendUrl(row.url)" target="_blank">{{ row.originalName || row.url }}</el-link>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="200" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-popconfirm title="确认删除该附件？" @confirm="onDelete(row)">
            <template #reference>
              <el-button type="danger" size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div style="display: flex; justify-content: flex-end; padding-top: 12px">
      <el-pagination
        layout="prev, pager, next, sizes, total"
        :total="total"
        :page-size="size"
        :current-page="page + 1"
        @current-change="(p) => (page = p - 1, load())"
        @size-change="(s) => (size = s, page = 0, load())"
      />
    </div>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { listMedia, deleteMedia } from '../api/admin'

const loading = ref(false)
const items = ref([])
const total = ref(0)
const page = ref(0)
const size = ref(20)

function backendUrl(path) {
  if (!path) return ''
  if (path.startsWith('http')) return path
  return `http://localhost:8080${path}`
}

async function load() {
  loading.value = true
  try {
    const data = await listMedia(page.value, size.value)
    items.value = data.items
    total.value = data.total
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

async function onDelete(row) {
  try {
    await deleteMedia(row.id)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '删除失败')
  }
}

onMounted(load)
</script>

