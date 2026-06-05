<template>
  <div class="fridge-container">
    <el-card class="fridge-card">
      <template #header>
        <div class="card-header">
          <span>🥬 食材库存</span>
          <div>
            <el-select v-model="category" placeholder="分类筛选" size="small" style="margin-right: 8px">
              <el-option label="全部" value="all" />
              <el-option label="蔬菜" value="蔬菜" />
              <el-option label="水果" value="水果" />
              <el-option label="肉类" value="肉类" />
              <el-option label="蛋奶" value="蛋奶" />
              <el-option label="粮油" value="粮油" />
              <el-option label="调味品" value="调味品" />
              <el-option label="干货" value="干货" />
              <el-option label="饮品" value="饮品" />
            </el-select>
            <el-button size="small" @click="loadFridge">刷新</el-button>
          </div>
        </div>
      </template>

      <el-table :data="items" stripe style="width: 100%" v-loading="loading">
        <el-table-column prop="ingredientName" label="食材" width="120" />
        <el-table-column label="数量" width="100">
          <template #default="{ row }">
            {{ row.quantity }}{{ row.unit }}
          </template>
        </el-table-column>
        <el-table-column prop="category" label="分类" width="80" />
        <el-table-column label="过期日期" width="120">
          <template #default="{ row }">
            <span :class="{ 'expiring': isExpiring(row.expireDate) }">
              {{ row.expireDate || '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 'active' ? 'success' : 'info'" size="small">
              {{ row.status === 'active' ? '在库' : '已消耗' }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>

      <el-empty v-if="!loading && items.length === 0" description="还没有食材，快去采购吧！" />
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { getFridgeList } from '../api'

const items = ref<any[]>([])
const loading = ref(false)
const category = ref('all')
const userId = 1

async function loadFridge() {
  loading.value = true
  try {
    const res = await getFridgeList(userId, category.value)
    items.value = res.data.data || []
  } catch (e) {
    console.error('Failed to load fridge', e)
  } finally {
    loading.value = false
  }
}

function isExpiring(dateStr: string): boolean {
  if (!dateStr) return false
  const expireDate = new Date(dateStr)
  const now = new Date()
  const diff = expireDate.getTime() - now.getTime()
  return diff < 3 * 24 * 60 * 60 * 1000
}

watch(category, loadFridge)
onMounted(loadFridge)
</script>

<style scoped>
.fridge-container {
  max-width: 900px;
  margin: 0 auto;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.expiring {
  color: #e6a23c;
  font-weight: bold;
}
</style>
