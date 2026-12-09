<template>
  <div class="login-wrap">
    <el-card class="login-card">
      <template #header>
        <div style="font-size: 18px; font-weight: 600; text-align: center;">
          音乐平台运营管理后台
        </div>
      </template>
      <el-form :model="form" @submit.prevent="handleLogin" label-width="64px">
        <el-form-item label="账号">
          <el-input v-model="form.account" placeholder="请输入管理员账号" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-button type="primary" :loading="loading" style="width: 100%;" @click="handleLogin">
          登 录
        </el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const router = useRouter()
const loading = ref(false)
const form = reactive({ account: 'admin', password: '' })

const handleLogin = async () => {
  loading.value = true
  try {
    const data = await request.post('/auth/admin/login', form)
    localStorage.setItem('ADMIN_TOKEN', data.token)
    ElMessage.success(`欢迎回来，${data.nickname || data.account}`)
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrap {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f2937 0%, #111827 100%);
}
.login-card {
  width: 380px;
}
</style>
