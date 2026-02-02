<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <div style="font-weight: 700">用户管理</div>
        <el-button @click="load">刷新</el-button>
      </div>
    </template>

    <el-table :data="items" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="90" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="role" label="角色" width="120" />
      <el-table-column prop="createdAt" label="创建时间" width="200" />
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-popconfirm title="确认删除该用户？（会级联删除其课程/笔记）" @confirm="onDelete(row)">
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
import { listUsers, deleteUser } from '../api/admin'

const loading = ref(false)
const items = ref([])
const total = ref(0)
const page = ref(0)
const size = ref(20)

async function load() {
  loading.value = true
  try {
    const data = await listUsers(page.value, size.value)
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
    await deleteUser(row.id)
    ElMessage.success('已删除')
    await load()
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '删除失败')
  }
}

onMounted(load)
</script>

