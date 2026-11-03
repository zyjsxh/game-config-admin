<template>
  <div>
    <!-- 统计卡片 -->
    <el-row :gutter="16">
      <el-col :span="6" v-for="card in cards" :key="card.label">
        <el-card class="stat-card" :style="{ background: card.bg }" shadow="hover">
          <div class="stat-icon">{{ card.icon }}</div>
          <div class="stat-info">
            <div class="stat-value">{{ card.value }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top:16px">
      <!-- 成长趋势图 -->
      <el-col :span="14">
        <el-card shadow="never">
          <template #header>
            <div style="display:flex;justify-content:space-between;align-items:center">
              <b>📈 成长趋势预览</b>
              <el-select v-model="chartCharId" size="small" style="width:180px" @change="loadChart">
                <el-option v-for="c in characters" :key="c.id" :label="c.name" :value="c.id" />
              </el-select>
            </div>
          </template>
          <div ref="trendRef" style="width:100%;height:320px" />
        </el-card>
      </el-col>

      <!-- 版本动态 -->
      <el-col :span="10">
        <el-card shadow="never">
          <template #header><b>🕘 最近配置动态</b></template>
          <el-timeline v-if="recent.length" style="padding-left:4px;max-height:320px;overflow:auto">
            <el-timeline-item v-for="v in recent" :key="v.id"
                              :timestamp="v.createdAt.replace('T', ' ').slice(5, 16)" placement="top">
              <b>{{ v.characterName }}</b>
              <el-tag size="small" style="margin:0 6px">v{{ v.versionNo }}</el-tag>
              <span style="color:#909399">{{ v.remark }}</span>
              <div style="color:#c0c4cc;font-size:12px;margin-top:2px">操作人：{{ v.operator || '-' }}</div>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无配置动态，去保存一次角色配置吧" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import * as echarts from 'echarts'
import api from '../api'

const stats = ref({})
const characters = ref([])
const recent = ref([])
const chartCharId = ref(null)
const trendRef = ref(null)
let chart = null

const cards = computed(() => [
  { label: '游戏角色', value: stats.value.characterCount ?? '-', icon: '⚔️', bg: 'linear-gradient(135deg,#e8f4ff,#d4ecff)' },
  { label: '属性字典', value: stats.value.attributeCount ?? '-', icon: '📊', bg: 'linear-gradient(135deg,#f0f9eb,#dcf0d0)' },
  { label: '成长曲线', value: stats.value.curveCount ?? '-', icon: '📈', bg: 'linear-gradient(135deg,#fdf6ec,#fae8cd)' },
  { label: '公式定义', value: stats.value.formulaCount ?? '-', icon: '🧮', bg: 'linear-gradient(135deg,#fef0f0,#fbdcdc)' }
])

async function loadChart() {
  if (!chartCharId.value) return
  const rows = await api.calcPreview({ characterId: chartCharId.value, minLevel: 1, maxLevel: 100 })
  const attrCodes = Object.keys(rows[0] || {}).filter(k => k !== 'level')
  const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#9C27B0']
  chart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: attrCodes, top: 0 },
    grid: { left: 70, right: 20, top: 36, bottom: 30 },
    xAxis: { type: 'category', data: rows.map(r => r.level) },
    yAxis: { type: 'value', scale: true },
    dataZoom: [{ type: 'inside' }],
    series: attrCodes.map((code, i) => ({
      name: code, type: 'line', smooth: true, showSymbol: false,
      data: rows.map(r => r[code]), lineStyle: { width: 2.5, color: colors[i % colors.length] }
    }))
  }, true)
}

onMounted(async () => {
  const s = await api.dashboardStats()
  stats.value = s
  recent.value = s.recentVersions || []
  characters.value = await api.charList()
  if (characters.value.length) {
    chartCharId.value = characters.value[0].id
    await nextTick()
    chart = echarts.init(trendRef.value)
    loadChart()
  }
})
</script>

<style scoped>
.stat-card { border: none; border-radius: 10px; }
.stat-card :deep(.el-card__body) { display: flex; align-items: center; gap: 16px; padding: 20px; }
.stat-icon { font-size: 40px; }
.stat-value { font-size: 28px; font-weight: bold; color: #303133; line-height: 1.2; }
.stat-label { color: #909399; font-size: 13px; margin-top: 4px; }
</style>
