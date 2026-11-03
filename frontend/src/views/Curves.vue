<template>
  <el-card>
    <el-alert type="info" :closable="false" style="margin-bottom:12px"
      title="五种曲线：LINEAR 每级固定增量 / EXP 每级倍率复利 / POLY 等级幂次 / PIECEWISE 分段线性 / FORMULA 绑定公式动态计算" />
    <div style="margin-bottom:12px">
      <el-button type="primary" @click="openEdit()">+ 新增曲线</el-button>
    </div>
    <el-table :data="list" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="name" label="曲线名称" width="160" />
      <el-table-column prop="type" label="类型" width="120">
        <template #default="{ row }"><el-tag>{{ row.type }}</el-tag></template>
      </el-table-column>
      <el-table-column prop="params" label="参数" show-overflow-tooltip />
      <el-table-column prop="formulaCode" label="绑定公式" width="140" />
      <el-table-column prop="description" label="说明" show-overflow-tooltip />
      <el-table-column label="操作" width="210" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="success" @click="preview(row)">预览</el-button>
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除该曲线？" @confirm="del(row)">
            <template #reference><el-button size="small" type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑曲线' : '新增曲线'" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="曲线名称" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="类型" required>
          <el-select v-model="form.type" style="width:100%" @change="onTypeChange">
            <el-option v-for="t in types" :key="t.value" :label="t.label" :value="t.value" />
          </el-select>
        </el-form-item>

        <!-- 简单类型：单个参数 a -->
        <el-form-item v-if="['LINEAR','EXP','POLY'].includes(form.type)" label="参数 a">
          <el-input-number v-model="simpleA" :precision="4" :step="0.1" style="width:200px" />
          <span class="hint">{{ typeHint }}</span>
        </el-form-item>

        <!-- 分段类型 -->
        <el-form-item v-if="form.type === 'PIECEWISE'" label="分段配置">
          <div style="width:100%">
            <div v-for="(seg, i) in segments" :key="i" style="display:flex;gap:8px;margin-bottom:6px">
              <span style="line-height:32px">等级 ≤</span>
              <el-input-number v-model="seg.maxLv" :min="1" style="width:110px" />
              <span style="line-height:32px">每级增量 a =</span>
              <el-input-number v-model="seg.a" :precision="4" style="width:130px" />
              <el-button type="danger" size="small" @click="segments.splice(i,1)">删</el-button>
            </div>
            <el-button size="small" @click="segments.push({ maxLv: 50, a: 10 })">+ 添加分段</el-button>
          </div>
        </el-form-item>

        <!-- 公式类型 -->
        <template v-if="form.type === 'FORMULA'">
          <el-form-item label="绑定公式" required>
            <el-select v-model="form.formulaCode" style="width:100%" placeholder="选择公式">
              <el-option v-for="f in formulas" :key="f.code" :label="`${f.name} (${f.code})`" :value="f.code" />
            </el-select>
          </el-form-item>
          <el-form-item label="公式参数">
            <div style="width:100%">
              <div v-for="(kv, i) in kvParams" :key="i" style="display:flex;gap:8px;margin-bottom:6px">
                <el-input v-model="kv.k" placeholder="变量名(如 a)" style="width:150px" />
                <el-input-number v-model="kv.v" :controls="false" :precision="4" style="flex:1" />
                <el-button type="danger" size="small" @click="kvParams.splice(i,1)">删</el-button>
              </div>
              <el-button size="small" @click="kvParams.push({ k: 'a', v: 1 })">+ 添加参数</el-button>
            </div>
          </el-form-item>
        </template>

        <el-form-item label="说明"><el-input v-model="form.description" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="chartDialog" :title="`曲线预览：${chartCurve?.name || ''}（示例白值 base=${sampleBase}）`" width="760px">
      <div style="margin-bottom:10px;display:flex;gap:12px;align-items:center">
        <span>1级白值 base：</span>
        <el-input-number v-model="sampleBase" :min="1" :controls="false" style="width:120px" />
        <span>最高等级：</span>
        <el-input-number v-model="sampleMaxLv" :min="2" :max="1000" style="width:120px" />
        <el-button type="primary" size="small" @click="loadSample">重新采样</el-button>
      </div>
      <div ref="chartRef" style="width:100%;height:380px" />
    </el-dialog>
  </el-card>
</template>

<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import api from '../api'

const types = [
  { value: 'LINEAR', label: 'LINEAR 线性：base + a*(lv-1)' },
  { value: 'EXP', label: 'EXP 指数：base * a^(lv-1)' },
  { value: 'POLY', label: 'POLY 幂次：base * lv^a' },
  { value: 'PIECEWISE', label: 'PIECEWISE 分段线性' },
  { value: 'FORMULA', label: 'FORMULA 绑定公式' }
]
const typeHint = { LINEAR: '每级固定增量', EXP: '每级倍率（如 1.06）', POLY: '等级的幂次（如 1.5）' }

const list = ref([])
const formulas = ref([])
const dialog = ref(false)
const chartDialog = ref(false)
const chartCurve = ref(null)
const sampleBase = ref(1000)
const sampleMaxLv = ref(100)
const simpleA = ref(10)
const segments = ref([])
const kvParams = ref([])
const chartRef = ref(null)
const form = reactive({})
let chart = null

async function load() {
  list.value = await api.curveList()
  formulas.value = await api.formulaList()
}

function onTypeChange() {
  if (form.type === 'PIECEWISE' && segments.value.length === 0) {
    segments.value = [{ maxLv: 50, a: 10 }, { maxLv: 100, a: 5 }]
  }
  if (form.type === 'FORMULA' && kvParams.value.length === 0) {
    kvParams.value = [{ k: 'a', v: 1 }]
  }
}

function paramsToJson() {
  if (['LINEAR', 'EXP', 'POLY'].includes(form.type)) return JSON.stringify({ a: simpleA.value })
  if (form.type === 'PIECEWISE') return JSON.stringify(segments.value)
  if (form.type === 'FORMULA') {
    const obj = {}
    kvParams.value.forEach(kv => { if (kv.k) obj[kv.k] = kv.v })
    return JSON.stringify(obj)
  }
  return null
}

function jsonToParams(type, json) {
  try {
    const obj = json ? JSON.parse(json) : null
    if (['LINEAR', 'EXP', 'POLY'].includes(type)) { simpleA.value = obj?.a ?? 10 }
    else if (type === 'PIECEWISE') { segments.value = Array.isArray(obj) && obj.length ? obj : [{ maxLv: 50, a: 10 }] }
    else if (type === 'FORMULA') {
      kvParams.value = obj && Object.keys(obj).length
        ? Object.entries(obj).map(([k, v]) => ({ k, v }))
        : [{ k: 'a', v: 1 }]
    }
  } catch { /* 参数损坏时用默认值 */ }
}

function openEdit(row) {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, row || {})
  jsonToParams(form.type || 'LINEAR', form.params)
  onTypeChange()
  dialog.value = true
}

async function save() {
  if (!form.name || !form.type) { ElMessage.warning('名称和类型必填'); return }
  const payload = { ...form, params: paramsToJson() }
  if (payload.id) await api.curveUpdate(payload.id, payload)
  else await api.curveSave(payload)
  ElMessage.success('已保存')
  dialog.value = false
  load()
}

async function del(row) {
  await api.curveDelete(row.id)
  ElMessage.success('已删除')
  load()
}

async function preview(row) {
  chartCurve.value = row
  chartDialog.value = true
  await nextTick()
  if (!chart) chart = echarts.init(chartRef.value)
  chart.resize()
  loadSample()
}

async function loadSample() {
  if (!chartCurve.value) return
  const data = await api.curveSample(chartCurve.value.id, {
    base: sampleBase.value, minLevel: 1, maxLevel: sampleMaxLv.value
  })
  chart.setOption({
    tooltip: { trigger: 'axis' },
    xAxis: { type: 'category', name: '等级', data: data.levels },
    yAxis: { type: 'value', name: '数值', scale: true },
    dataZoom: [{ type: 'inside' }],
    series: [{
      name: chartCurve.value.name, type: 'line', data: data.values,
      smooth: true, showSymbol: false, lineStyle: { width: 2.5, color: '#409EFF' },
      areaStyle: { opacity: 0.12, color: '#409EFF' }
    }],
    grid: { left: 70, right: 30, top: 40, bottom: 40 }
  })
}

onMounted(load)
</script>

<style scoped>
.hint { color: #909399; font-size: 12px; margin-left: 10px; }
</style>
