<template>
  <div class="health-container">
    <el-row :gutter="20">
      <!-- 健康目标 -->
      <el-col :span="12">
        <el-card>
          <template #header>🎯 健康目标</template>
          <el-form label-width="100px">
            <el-form-item label="目标">
              <el-select v-model="goal" style="width: 100%">
                <el-option label="减脂" value="lose_fat" />
                <el-option label="增肌" value="gain_muscle" />
                <el-option label="维持体重" value="maintain" />
              </el-select>
            </el-form-item>
            <el-form-item label="每日热量">
              <el-input-number v-model="dailyCalTarget" :min="1000" :max="5000" :step="100" />
              <span style="margin-left: 8px">kcal</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveGoal">保存目标</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 今日饮食 -->
      <el-col :span="12">
        <el-card>
          <template #header>📝 今日饮食记录</template>
          <div v-if="todayMeals.length === 0" class="empty-tip">
            今天还没有记录饮食
          </div>
          <div v-else>
            <div v-for="meal in todayMeals" :key="meal.id" class="meal-item">
              <span class="meal-type">{{ mealTypeMap[meal.mealType] }}</span>
              <span class="meal-name">{{ meal.dishName }}</span>
              <span class="meal-cal">{{ meal.calories }}kcal</span>
            </div>
            <div class="total-cal">
              合计: {{ totalCalories }}kcal / {{ dailyCalTarget }}kcal
            </div>
            <el-progress
              :percentage="Math.min(100, Math.round(totalCalories / dailyCalTarget * 100))"
              :color="totalCalories > dailyCalTarget ? '#f56c6c' : '#409eff'"
              style="margin-top: 8px"
            />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 体重记录 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>⚖️ 体重记录</template>
          <el-form inline>
            <el-form-item label="今日体重">
              <el-input-number v-model="todayWeight" :min="30" :max="200" :step="0.1" :precision="1" />
              <span style="margin-left: 8px">kg</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="logWeight">记录</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>📈 体重趋势（近7天）</template>
          <div v-if="weightRecords.length === 0" class="empty-tip">
            还没有体重记录
          </div>
          <div v-else>
            <div v-for="r in weightRecords" :key="r.id" class="meal-item">
              <span>{{ r.recordDate }}</span>
              <span class="meal-cal">{{ r.weightKg }}kg</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { setHealthGoal, getHealthGoal, getTodayMeals } from '../api'
import axios from 'axios'

const userId = 1
const goal = ref('lose_fat')
const dailyCalTarget = ref(1800)
const todayMeals = ref<any[]>([])
const todayWeight = ref(70)
const weightRecords = ref<any[]>([])

const mealTypeMap: Record<string, string> = {
  breakfast: '早餐',
  lunch: '午餐',
  dinner: '晚餐',
  snack: '加餐'
}

const totalCalories = computed(() => {
  return todayMeals.value.reduce((sum, m) => sum + (m.calories || 0), 0)
})

async function loadGoal() {
  try {
    const res = await getHealthGoal(userId)
    if (res.data.data) {
      goal.value = res.data.data.goal || 'lose_fat'
      dailyCalTarget.value = res.data.data.dailyCalTarget || 1800
    }
  } catch (e) { console.error(e) }
}

async function loadMeals() {
  try {
    const res = await getTodayMeals(userId)
    todayMeals.value = res.data.data || []
  } catch (e) { console.error(e) }
}

async function loadWeight() {
  try {
    const res = await axios.get('/api/weight/trend', { params: { userId, days: 7 } })
    weightRecords.value = res.data.data || []
    if (weightRecords.value.length > 0) {
      todayWeight.value = weightRecords.value[0].weightKg
    }
  } catch (e) { console.error(e) }
}

async function saveGoal() {
  try {
    await setHealthGoal(userId, goal.value, dailyCalTarget.value)
    ElMessage.success('健康目标已保存')
  } catch (e) { ElMessage.error('保存失败') }
}

async function logWeight() {
  try {
    await axios.post('/api/weight/log', { userId, weightKg: todayWeight.value })
    ElMessage.success('体重已记录')
    loadWeight()
  } catch (e) { ElMessage.error('记录失败') }
}

onMounted(() => {
  loadGoal()
  loadMeals()
  loadWeight()
})
</script>

<style scoped>
.health-container {
  max-width: 1100px;
  margin: 0 auto;
}

.meal-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid #f0f0f0;
}

.meal-type {
  color: #409eff;
  font-weight: bold;
  width: 60px;
}

.meal-name { flex: 1; }
.meal-cal { color: #e6a23c; }

.total-cal {
  margin-top: 12px;
  font-weight: bold;
  color: #303133;
}

.empty-tip {
  color: #909399;
  text-align: center;
  padding: 20px;
}
</style>
