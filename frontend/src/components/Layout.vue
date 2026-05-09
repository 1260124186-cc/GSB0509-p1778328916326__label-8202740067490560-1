<template>
  <div class="layout">
    <el-container>
      <el-header class="header">
        <!-- 1. 标题区域 -->
        <div class="header-logo">
          <h1>学生管理系统</h1>
        </div>

        <!-- 2. 菜单区域 (桌面端显示, 移动端在第二行) -->
        <div class="header-menu-container">
          <el-menu
            mode="horizontal"
            :default-active="activeMenu"
            :ellipsis="false"
            class="header-menu"
          >
            <el-menu-item index="/students" @click="$router.push('/students')">
              学生管理
            </el-menu-item>
            <el-menu-item index="/classes" @click="$router.push('/classes')">
              班级管理
            </el-menu-item>
          </el-menu>
        </div>
        
        <!-- 3. 用户头像区域 -->
        <div class="header-user">
          <el-dropdown @command="handleCommand" trigger="click">
            <div class="avatar-container">
              <el-avatar :size="36" class="user-avatar">
                {{ username.charAt(0).toUpperCase() }}
              </el-avatar>
              <el-icon class="dropdown-icon"><CaretBottom /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>{{ username }}</el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useAuthStore } from '../store/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const username = computed(() => authStore.username)
const activeMenu = computed(() => route.path)

const handleCommand = (command) => {
  if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      authStore.clearAuth()
      router.push('/login')
    }).catch(() => {})
  }
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.el-container {
  min-height: 100vh;
}

/* Header Grid Layout */
.header {
  background: white;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  padding: 0 24px;
  position: sticky;
  top: 0;
  z-index: 100;
  height: 60px;
  
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.header-logo h1 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  white-space: nowrap;
}

.header-menu-container {
  flex: 1;
  display: flex;
  justify-content: flex-end; /* PC端靠右 */
  margin: 0 20px;
}

.header-menu {
  border: none;
  background: transparent;
}

.header-user {
  flex-shrink: 0;
}

:deep(.el-menu--horizontal) {
  border-bottom: none;
}

:deep(.el-menu-item) {
  font-weight: 500;
  background: transparent !important;
}

:deep(.el-menu-item.is-active) {
  color: #667eea !important;
  border-bottom-color: #667eea !important;
}

.avatar-container {
  display: flex;
  align-items: center;
  cursor: pointer;
  gap: 4px;
  padding: 4px;
  border-radius: 20px;
  transition: background 0.3s;
}

.avatar-container:hover {
  background: rgba(0, 0, 0, 0.05);
}

.user-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-weight: 600;
  font-size: 16px;
  border: 2px solid rgba(255, 255, 255, 0.8);
}

.dropdown-icon {
  color: #909399;
  font-size: 12px;
}

.main {
  padding: 24px;
}

/* 移动端适配 */
@media (max-width: 768px) {
  .header {
    height: auto;
    padding: 12px 16px;
    
    display: grid;
    grid-template-areas: 
      "logo user"
      "menu menu";
    grid-template-columns: 1fr auto;
    gap: 12px 0;
  }

  .header-logo {
    grid-area: logo;
  }

  .header-user {
    grid-area: user;
    justify-self: end;
  }

  .header-menu-container {
    grid-area: menu;
    margin: 0;
    justify-content: center; /* 移动端菜单居中 */
    border-top: 1px solid #f0f2f5;
    padding-top: 4px;
  }
  
  .header-menu {
    width: 100%;
    display: flex;
    justify-content: center;
  }
  
  :deep(.el-menu-item) {
    padding: 0 20px;
    height: 40px;
    line-height: 40px;
  }
  
  .main {
    padding: 16px;
  }
}
</style>
