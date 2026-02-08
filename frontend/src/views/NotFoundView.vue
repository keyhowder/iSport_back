<template>
  <div class="not-found-container">
    <el-card class="not-found-card">
      <div class="not-found-content">
        <el-icon class="error-icon"><CircleClose /></el-icon>
        <h1>404</h1>
        <p>页面不存在</p>
        <p class="description">抱歉，您访问的页面不存在或已被删除</p>
        <el-button type="primary" @click="goHome">
          <el-icon><HomeFilled /></el-icon>
          返回首页
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { CircleClose, HomeFilled } from '@element-plus/icons-vue'

const router = useRouter()

const goHome = () => {
  router.push('/')
}
</script>

<style scoped>
.not-found-container {
  height: 100%;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px;
}

.not-found-card {
  width: 400px;
  text-align: center;
  padding: 40px 20px;
}

.not-found-content {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.error-icon {
  font-size: 64px;
  color: #f56c6c;
  margin-bottom: 20px;
}

.not-found-content h1 {
  font-size: 48px;
  margin: 0 0 16px 0;
  color: #333;
}

.not-found-content p {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #666;
}

.description {
  font-size: 14px !important;
  color: #999 !important;
  margin-bottom: 32px !important;
}

.el-button {
  margin-top: 20px;
}
</style>