import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 60000
})

// Agent 对话接口（SSE 流式）
export async function chatStream(
  sessionId: string,
  userId: number,
  message: string,
  onChunk: (text: string) => void
): Promise<void> {
  const response = await fetch('/api/chat', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ sessionId, userId, message })
  })

  if (!response.ok) {
    throw new Error(`HTTP error: ${response.status}`)
  }

  const reader = response.body?.getReader()
  if (!reader) throw new Error('No reader')

  const decoder = new TextDecoder()
  while (true) {
    const { done, value } = await reader.read()
    if (done) break
    const chunk = decoder.decode(value, { stream: true })
    // SSE 格式：event:xxx\ndata:xxx\n\n
    const lines = chunk.split('\n')
    for (const line of lines) {
      const trimmed = line.trim()
      if (trimmed.startsWith('data:')) {
        onChunk(trimmed.slice(5))
      }
    }
  }
}

// 食材库存
export function getFridgeList(userId: number, category = 'all') {
  return api.get('/fridge/list', { params: { userId, category } })
}

// 确认入库
export function confirmPurchase(userId: number, items: any[], source = 'receipt') {
  return api.post('/fridge/confirm-purchase', { userId, items, source })
}

// 设置健康目标
export function setHealthGoal(userId: number, goal: string, dailyCalTarget: number) {
  return api.post('/health/goal', { userId, goal, dailyCalTarget })
}

// 获取健康目标
export function getHealthGoal(userId: number) {
  return api.get('/health/goal', { params: { userId } })
}

// 记录饮食
export function logMeal(userId: number, mealType: string, dishName: string, calories: number) {
  return api.post('/health/meal/log', { userId, mealType, dishName, calories })
}

// 获取今日饮食
export function getTodayMeals(userId: number) {
  return api.get('/health/meal/today', { params: { userId } })
}

export default api
