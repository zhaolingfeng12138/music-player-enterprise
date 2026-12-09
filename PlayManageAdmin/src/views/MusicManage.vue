<template>
  <div class="page-wrap">
    <el-card>
      <template #header>
        <div class="toolbar">
          <span style="font-size: 16px; font-weight: 600;">曲库管理（企业版）</span>
          <div class="actions">
            <el-input
              v-model="query.keyword"
              placeholder="搜索歌曲 / 歌手 / 专辑"
              clearable
              style="width: 240px;"
              @keyup.enter="fetchList"
            />
            <el-button type="primary" @click="fetchList">查询</el-button>
            <el-button type="success" @click="openDialog()">新增歌曲</el-button>
            <el-button type="info" plain @click="logout">退出登录</el-button>
          </div>
        </div>
      </template>

      <el-table :data="tableData" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="封面" width="90">
          <template #default="{ row }">
            <el-image v-if="row.coverUrl" :src="row.coverUrl" style="width: 48px; height: 48px; border-radius: 6px;" fit="cover" />
          </template>
        </el-table-column>
        <el-table-column prop="name" label="歌曲名称" min-width="140" />
        <el-table-column prop="singerName" label="歌手" width="120" />
        <el-table-column prop="albumName" label="专辑" width="140" />
        <el-table-column prop="playCount" label="播放量" width="100" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-popconfirm title="确认删除该歌曲吗？" @confirm="handleDelete(row.id)">
              <template #reference>
                <el-button link type="danger">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          background
          layout="total, prev, pager, next"
          :total="total"
          v-model:current-page="query.pageNum"
          :page-size="query.pageSize"
          @current-change="fetchList"
        />
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑歌曲' : '新增歌曲'" width="520px">
      <el-form :model="form" label-width="88px">
        <el-form-item label="歌曲名称">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="歌手ID">
          <el-input-number v-model="form.singerId" :min="1" />
        </el-form-item>
        <el-form-item label="专辑ID">
          <el-input-number v-model="form.albumId" :min="1" />
        </el-form-item>
        <el-form-item label="封面URL">
          <el-input v-model="form.coverUrl" placeholder="可通过 /api/admin/upload/image 上传" />
        </el-form-item>
        <el-form-item label="音频URL">
          <el-input v-model="form.audioUrl" placeholder="可通过 /api/admin/upload/audio 上传" />
        </el-form-item>
        <el-form-item label="LRC歌词">
          <el-input v-model="form.lyricText" type="textarea" :rows="4" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const editingId = ref(null)

const query = reactive({ pageNum: 1, pageSize: 10, keyword: '' })
const form = reactive({ name: '', singerId: 1, albumId: 1, coverUrl: '', audioUrl: '', lyricText: '' })

const fetchList = async () => {
  loading.value = true
  try {
    const res = await request.get('/admin/musics', { params: query })
    tableData.value = res.list
    total.value = res.total
  } finally {
    loading.value = false
  }
}

const openDialog = (row = null) => {
  if (row) {
    editingId.value = row.id
    Object.assign(form, row)
  } else {
    editingId.value = null
    Object.assign(form, { name: '', singerId: 1, albumId: 1, coverUrl: '', audioUrl: '', lyricText: '' })
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (editingId.value) {
    await request.put(`/admin/musics/${editingId.value}`, form)
  } else {
    await request.post('/admin/musics', form)
  }
  ElMessage.success('保存成功')
  dialogVisible.value = false
  fetchList()
}

const handleDelete = async (id) => {
  await request.delete(`/admin/musics/${id}`)
  ElMessage.success('删除成功')
  fetchList()
}

const logout = () => {
  localStorage.removeItem('ADMIN_TOKEN')
  router.push('/login')
}

onMounted(fetchList)
</script>

<style scoped>
.page-wrap { padding: 20px; }
.toolbar { display: flex; justify-content: space-between; align-items: center; }
.actions { display: flex; gap: 10px; align-items: center; }
.pager { margin-top: 16px; display: flex; justify-content: flex-end; }
</style>
