<template>
  <div class="about-container">
    <el-card class="about-card">
      <template #header>
        <div class="card-header">
          <el-icon><InfoFilled /></el-icon>
          <span>关于系统</span>
        </div>
      </template>
      <div class="about-content">
        <el-descriptions border :column="1">
          <el-descriptions-item label="系统名称">配置管理后台</el-descriptions-item>
          <el-descriptions-item label="版本号">1.0.0</el-descriptions-item>
          <el-descriptions-item label="开发框架">Vue 3 + Element Plus</el-descriptions-item>
          <el-descriptions-item label="构建工具">Vite</el-descriptions-item>
          <el-descriptions-item label="功能模块">
            <el-tag size="small" effect="light">配置元数据管理</el-tag>
            <el-tag size="small" effect="light">配置实例管理</el-tag>
            <el-tag size="small" effect="light">优惠券管理</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="系统描述">
            <p>本系统是一个基于Vue 3和Element Plus开发的配置管理后台，用于管理系统配置和优惠券信息。</p>
            <p>系统采用现代化的前端技术栈，提供了直观、易用的用户界面，支持配置的增删改查等操作。</p>
          </el-descriptions-item>
        </el-descriptions>
        
        <div class="team-info">
          <h3>开发团队</h3>
          <el-avatar-group size="small">
            <el-avatar src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
            <el-avatar src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
            <el-avatar src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
          </el-avatar-group>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { InfoFilled } from '@element-plus/icons-vue'
</script>

<style scoped>
.about-container {
  padding: 20px;
}

.about-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
}

.card-header span {
  margin-left: 8px;
  font-size: 16px;
  font-weight: 600;
}

.about-content {
  padding: 20px 0;
}

.team-info {
  margin-top: 30px;
}

.team-info h3 {
  margin-bottom: 15px;
  font-size: 14px;
  font-weight: 600;
}
</style>