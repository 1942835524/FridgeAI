<template>
  <el-container class="app-container">
    <el-header class="app-header">
      <div class="logo">
        <h1>🍽️ FridgeAI</h1>
        <span class="subtitle">家庭餐饮管家</span>
      </div>
      <el-menu mode="horizontal" :router="true" :default-active="route.path">
        <el-menu-item index="/">对话</el-menu-item>
        <el-menu-item index="/fridge">食材</el-menu-item>
        <el-menu-item index="/health">健康</el-menu-item>
      </el-menu>
    </el-header>
    <el-main class="app-main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup lang="ts">
import { useRoute } from 'vue-router'

const route = useRoute()
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  background-color: #f5f7fa;
}

.app-container {
  height: 100vh;
}

.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  padding: 0 24px;
}

.logo {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.logo h1 {
  font-size: 24px;
  color: #303133;
}

.subtitle {
  font-size: 14px;
  color: #909399;
}

.app-main {
  padding: 24px;
  overflow-y: auto;
}
</style>
