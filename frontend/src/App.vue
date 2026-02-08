<template>
  <div class="app-container">
    <!-- 侧边栏 -->
    <el-aside width="200px" class="sidebar">
      <div class="logo">
        <h1>配置管理后台</h1>
      </div>
      <el-menu
        :default-active="activeMenu"
        class="sidebar-menu"
        router
      >
        <el-menu-item index="/">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-sub-menu index="/config">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>配置管理</span>
          </template>
          <el-menu-item index="/config/metadata">
            <el-icon><Document /></el-icon>
            <span>配置元数据</span>
          </el-menu-item>
          <el-menu-item index="/config/instance">
            <el-icon><DataAnalysis /></el-icon>
            <span>配置实例</span>
          </el-menu-item>
        </el-sub-menu>
        
        <!-- 动态生成的配置元数据导航 -->
        <template v-if="metadataCategories.length > 0">
          <el-sub-menu index="/metadata">
            <template #title>
              <el-icon><Document /></el-icon>
              <span>配置元数据分类</span>
            </template>
            <template v-for="category in metadataCategories" :key="category">
              <el-sub-menu :index="`/metadata/${category}`">
                <template #title>
                  <span>{{ category }}</span>
                </template>
                <el-menu-item 
                  v-for="metadata in metadataList.filter(item => item.category === category)" 
                  :key="metadata.code"
                  :index="`/config/instance?metadataCode=${metadata.code}`"
                >
                  <span>{{ metadata.name }}</span>
                </el-menu-item>
              </el-sub-menu>
            </template>
          </el-sub-menu>
        </template>
        
        <el-menu-item index="/coupon">
          <el-icon><Ticket /></el-icon>
          <span>优惠券管理</span>
        </el-menu-item>
        <el-menu-item index="/about">
          <el-icon><InfoFilled /></el-icon>
          <span>关于</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <!-- 主内容区域 -->
    <el-container class="main-container">
      <!-- 顶部导航栏 -->
      <el-header height="60px" class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-for="(item, index) in breadcrumbItems" :key="index">
              {{ item }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown>
            <span class="user-info">
              <el-avatar size="small" :src="userAvatar"></el-avatar>
              <span>{{ userName }}</span>
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item>个人中心</el-dropdown-item>
                <el-dropdown-item>设置</el-dropdown-item>
                <el-dropdown-item divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 内容区域 -->
      <el-main class="content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { HomeFilled, Setting, Document, DataAnalysis, Ticket, InfoFilled, ArrowDown } from '@element-plus/icons-vue'
import { configMetadataApi } from './api/configApi'
import { ElMessage } from 'element-plus'

const route = useRoute()
const activeMenu = ref('/')
const breadcrumbItems = ref([])
const userName = ref('管理员')
const userAvatar = ref('https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png')

// 元数据相关
const metadataList = ref([])
const metadataCategories = ref([])

// 获取当前激活的菜单
const getActiveMenu = (path) => {
  if (path.startsWith('/config/metadata')) return '/config/metadata'
  if (path.startsWith('/config/instance')) return '/config/instance'
  if (path.startsWith('/config')) return '/config'
  return path
}

// 更新面包屑
const updateBreadcrumb = (path) => {
  const items = []
  if (path.startsWith('/config/metadata')) {
    items.push('配置管理', '配置元数据')
  } else if (path.startsWith('/config/instance')) {
    items.push('配置管理', '配置实例')
  } else if (path.startsWith('/coupon')) {
    items.push('优惠券管理')
  } else if (path.startsWith('/about')) {
    items.push('关于')
  }
  breadcrumbItems.value = items
}

// 监听路由变化
watch(
  () => route.path,
  (newPath) => {
    activeMenu.value = getActiveMenu(newPath)
    updateBreadcrumb(newPath)
  },
  { immediate: true }
)

// 获取配置元数据列表
const getMetadataList = async () => {
  try {
    const data = await configMetadataApi.getAll()
    metadataList.value = data
    // 按分类分组
    const categories = [...new Set(data.map(item => item.category))]
    metadataCategories.value = categories
  } catch (error) {
    console.error('获取配置元数据列表失败:', error)
    ElMessage.error('获取配置元数据列表失败: ' + (error.message || '网络错误'))
  }
}

// 组件挂载时初始化数据
onMounted(() => {
  getMetadataList()
})
</script>

<style scoped>
.app-container {
  display: flex;
  height: 100vh;
  overflow: hidden;
}

.sidebar {
  background-color: #001529;
  color: #fff;
  height: 100%;
  position: relative;
}

.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  border-bottom: 1px solid #002140;
}

.logo h1 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.sidebar-menu {
  height: calc(100% - 60px);
  overflow-y: auto;
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  height: 100%;
  overflow: hidden;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.header-left {
  flex: 1;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.user-info span {
  margin-left: 8px;
}

.content {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: #f0f2f5;
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>