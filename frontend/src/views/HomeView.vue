<template>
  <div class="home-container">
    <el-card class="welcome-card">
      <template #header>
        <div class="card-header">
          <el-icon><Sunny /></el-icon>
          <span>欢迎使用配置管理后台</span>
        </div>
      </template>
      <div class="welcome-content">
        <div class="welcome-text">
          <h2>你好，管理员！</h2>
          <p>这是一个功能强大的配置管理系统，帮助你轻松管理各种后台配置项。</p>
          <p>通过左侧菜单，你可以访问以下功能：</p>
          <ul>
            <li><el-icon><Document /></el-icon> <strong>配置元数据管理</strong>：定义配置的结构和约束</li>
            <li><el-icon><DataAnalysis /></el-icon> <strong>配置实例管理</strong>：管理具体的配置数据</li>
            <li><el-icon><Ticket /></el-icon> <strong>优惠券管理</strong>：管理优惠券模板和实例</li>
          </ul>
        </div>
        <div class="welcome-stats">
          <el-row :gutter="20">
            <el-col :span="8">
              <el-card class="stat-card">
                <div class="stat-content">
                  <div class="stat-value">{{ stats.configCount }}</div>
                  <div class="stat-label">配置项数量</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="stat-card">
                <div class="stat-content">
                  <div class="stat-value">{{ stats.instanceCount }}</div>
                  <div class="stat-label">实例数量</div>
                </div>
              </el-card>
            </el-col>
            <el-col :span="8">
              <el-card class="stat-card">
                <div class="stat-content">
                  <div class="stat-value">{{ stats.couponCount }}</div>
                  <div class="stat-label">优惠券模板</div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
      </div>
    </el-card>
    
    <el-card class="quick-actions-card">
      <template #header>
        <div class="card-header">
          <el-icon><MagicStick /></el-icon>
          <span>快捷操作</span>
        </div>
      </template>
      <div class="quick-actions">
        <el-button type="primary" @click="navigateTo('/config/metadata')">
          <el-icon><Plus /></el-icon>
          创建配置元数据
        </el-button>
        <el-button type="success" @click="navigateTo('/config/instance')">
          <el-icon><Plus /></el-icon>
          创建配置实例
        </el-button>
        <el-button type="warning" @click="navigateTo('/coupon')">
          <el-icon><Plus /></el-icon>
          创建优惠券模板
        </el-button>
        <el-button type="info" @click="refreshStats">
          <el-icon><Refresh /></el-icon>
          刷新数据
        </el-button>
      </div>
    </el-card>
    
    <el-card class="system-info-card">
      <template #header>
        <div class="card-header">
          <el-icon><Monitor /></el-icon>
          <span>系统信息</span>
        </div>
      </template>
      <div class="system-info">
        <el-row :gutter="20">
          <el-col :span="12">
            <div class="info-item">
              <span class="info-label">系统版本：</span>
              <span class="info-value">{{ systemInfo.version }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">后端服务：</span>
              <span class="info-value">{{ systemInfo.backendStatus }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">数据库状态：</span>
              <span class="info-value">{{ systemInfo.dbStatus }}</span>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="info-item">
              <span class="info-label">当前用户：</span>
              <span class="info-value">{{ systemInfo.currentUser }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">登录时间：</span>
              <span class="info-value">{{ systemInfo.loginTime }}</span>
            </div>
            <div class="info-item">
              <span class="info-label">最后更新：</span>
              <span class="info-value">{{ systemInfo.lastUpdate }}</span>
            </div>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Sunny, Document, DataAnalysis, Ticket, MagicStick, Monitor, Plus, Refresh } from '@element-plus/icons-vue'
import { configMetadataApi, configInstanceApi } from '../api/configApi'

const router = useRouter()
const stats = ref({
  configCount: 0,
  instanceCount: 0,
  couponCount: 0
})
const systemInfo = ref({
  version: '1.0.0',
  backendStatus: '运行中',
  dbStatus: '连接正常',
  currentUser: '管理员',
  loginTime: new Date().toLocaleString(),
  lastUpdate: new Date().toLocaleString()
})

// 导航到指定路径
const navigateTo = (path) => {
  router.push(path)
}

// 刷新统计数据
const refreshStats = async () => {
  try {
    // 模拟获取统计数据
    stats.value.configCount = Math.floor(Math.random() * 50) + 10
    stats.value.instanceCount = Math.floor(Math.random() * 200) + 50
    stats.value.couponCount = Math.floor(Math.random() * 20) + 5
    
    systemInfo.value.lastUpdate = new Date().toLocaleString()
    
    // 实际项目中可以从API获取真实数据
    // const metadataList = await configMetadataApi.getAll()
    // const instanceList = await configInstanceApi.getAll()
    // stats.value.configCount = metadataList.length
    // stats.value.instanceCount = instanceList.length
  } catch (error) {
    console.error('刷新数据失败:', error)
  }
}

// 组件挂载时初始化数据
onMounted(() => {
  refreshStats()
})
</script>

<style scoped>
.home-container {
  padding: 0;
}

.welcome-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  font-weight: 600;
}

.card-header el-icon {
  margin-right: 8px;
}

.welcome-content {
  display: flex;
  gap: 40px;
}

.welcome-text {
  flex: 1;
}

.welcome-text h2 {
  margin-bottom: 16px;
  color: #1890ff;
}

.welcome-text p {
  margin-bottom: 12px;
  line-height: 1.6;
}

.welcome-text ul {
  list-style: none;
  padding: 0;
}

.welcome-text li {
  margin-bottom: 8px;
  display: flex;
  align-items: center;
}

.welcome-text li el-icon {
  margin-right: 8px;
  color: #1890ff;
}

.welcome-stats {
  flex: 1;
}

.stat-card {
  height: 120px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.stat-content {
  text-align: center;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #1890ff;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #666;
}

.quick-actions-card {
  margin-bottom: 20px;
}

.quick-actions {
  display: flex;
  gap: 12px;
}

.system-info-card {
  margin-bottom: 20px;
}

.system-info {
  padding: 10px 0;
}

.info-item {
  margin-bottom: 12px;
  display: flex;
  align-items: center;
}

.info-label {
  width: 100px;
  color: #666;
  font-weight: 500;
}

.info-value {
  color: #333;
}

@media (max-width: 768px) {
  .welcome-content {
    flex-direction: column;
    gap: 20px;
  }
  
  .quick-actions {
    flex-wrap: wrap;
  }
  
  .quick-actions el-button {
    flex: 1;
    min-width: 120px;
  }
}
</style>