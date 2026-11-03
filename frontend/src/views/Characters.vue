<template>
  <el-card>
    <div style="margin-bottom:12px;display:flex;gap:10px">
      <el-input v-model="keyword" placeholder="搜索角色名/编码" style="width:240px" clearable @keyup.enter="load" />
      <el-button @click="load">搜索</el-button>
      <el-button type="primary" @click="openEdit()">+ 新增角色</el-button>
      <el-button type="warning" @click="compareDialog = true">⚖️ 角色对比</el-button>
      <el-button @click="exportAll">📦 批量导出全部</el-button>
    </div>
    <el-table :data="list" border stripe>
      <el-table-column label="角色" width="190">
        <template #default="{ row }">
          <div style="display:flex;align-items:center;gap:9px">
            <ClassIcon :profession="row.profession" :gender="row.gender" :size="38" />
            <div>
              <div style="font-weight:600;line-height:1.3">{{ row.name }}</div>
              <div style="font-size:11px;color:#909399">{{ row.code }}</div>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="职业" width="110">
        <template #default="{ row }">
          <div style="display:flex;align-items:center;gap:6px">
            <ClassIcon :profession="row.profession" :size="24" />
            <span>{{ row.profession }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="性别" width="70" align="center">
        <template #default="{ row }">
          <span :style="{ color: row.gender === '女' ? '#FF6B9D' : '#409EFF', fontWeight: 600 }">
            {{ row.gender === '女' ? '♀ 女' : '♂ 男' }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="weapon" label="武器" width="110">
        <template #default="{ row }">
          <el-tag v-if="row.weapon" type="info" effect="plain">🗡 {{ row.weapon }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="rarity" label="稀有度" width="120">
        <template #default="{ row }">
          <el-rate :model-value="row.rarity" disabled />
        </template>
      </el-table-column>
      <el-table-column prop="description" label="说明" show-overflow-tooltip />
      <el-table-column label="操作" width="320" fixed="right">
        <template #default="{ row }">
          <el-button size="small" type="success" @click="openPreview(row)">数值预览</el-button>
          <el-button size="small" @click="openConfig(row)">配置成长</el-button>
          <el-button size="small" @click="openVersions(row)">版本</el-button>
          <el-button size="small" type="warning" @click="exportJson(row)">导出JSON</el-button>
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-popconfirm title="删除角色会同时清除其配置，确定？" @confirm="del(row)">
            <template #reference><el-button size="small" type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <!-- 角色基础信息 -->
    <el-dialog v-model="dialog" :title="form.id ? '编辑角色' : '新增角色'" width="520px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="编码" required><el-input v-model="form.code" placeholder="如 knight_01" /></el-form-item>
        <el-form-item label="名称" required>
          <div style="display:flex;gap:12px;align-items:center;width:100%">
            <el-input v-model="form.name" style="flex:1" />
            <ClassIcon :profession="form.profession" :gender="form.gender" :size="44" />
          </div>
        </el-form-item>
        <el-form-item label="职业">
          <el-select v-model="form.profession" filterable allow-create default-first-option
                     placeholder="选择或输入职业" style="width:100%">
            <el-option v-for="p in professions" :key="p.name" :label="p.name" :value="p.name">
              <div style="display:flex;align-items:center;gap:8px">
                <ClassIcon :profession="p.name" :size="24" />
                <span>{{ p.name }}</span>
                <span style="color:#909399;font-size:12px">{{ p.desc }}</span>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio-button value="男">♂ 男</el-radio-button>
            <el-radio-button value="女">♀ 女</el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="武器">
          <el-select v-model="form.weapon" filterable allow-create default-first-option
                     placeholder="选择或输入武器" style="width:100%">
            <el-option v-for="w in weapons" :key="w" :label="w" :value="w" />
          </el-select>
        </el-form-item>
        <el-form-item label="稀有度"><el-rate v-model="form.rarity" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <!-- 成长配置编辑器 -->
    <el-dialog v-model="configDialog" :title="`成长配置：${configChar?.name || ''}`" width="760px">
      <h4>① 1级初始属性（白值）</h4>
      <el-table :data="configForm.baseAttributes" border size="small" style="margin-bottom:18px">
        <el-table-column label="属性" width="220">
          <template #default="{ row }">
            <el-select v-model="row.attributeCode" placeholder="选择属性" style="width:100%">
              <el-option v-for="a in attrs" :key="a.code" :label="`${a.name} (${a.code})`" :value="a.code" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="初始值">
          <template #default="{ row }">
            <el-input-number v-model="row.baseValue" :controls="false" :precision="2" style="width:100%" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{ $index }">
            <el-button size="small" type="danger" @click="configForm.baseAttributes.splice($index,1)">删</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-button size="small" @click="configForm.baseAttributes.push({ attributeCode: '', baseValue: 100 })">+ 添加属性</el-button>

      <h4 style="margin:18px 0 8px">② 成长曲线绑定</h4>
      <el-table :data="configForm.growthBindings" border size="small">
        <el-table-column label="属性" width="220">
          <template #default="{ row }">
            <el-select v-model="row.attributeCode" placeholder="选择属性" style="width:100%">
              <el-option v-for="b in configForm.baseAttributes" :key="b.attributeCode"
                         :label="attrName(b.attributeCode)" :value="b.attributeCode" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="成长曲线">
          <template #default="{ row }">
            <el-select v-model="row.curveId" placeholder="选择曲线" style="width:100%">
              <el-option v-for="c in curves" :key="c.id" :label="`${c.name} [${c.type}]`" :value="c.id" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80">
          <template #default="{ $index }">
            <el-button size="small" type="danger" @click="configForm.growthBindings.splice($index,1)">删</el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-button size="small" style="margin-top:8px" @click="configForm.growthBindings.push({ attributeCode: '', curveId: null })">+ 添加绑定</el-button>

      <template #footer>
        <el-button @click="configDialog = false">取消</el-button>
        <el-button type="primary" @click="saveConfig">保存配置</el-button>
      </template>
    </el-dialog>

    <!-- 角色对比 -->
    <el-dialog v-model="compareDialog" title="⚖️ 角色成长对比" width="860px">
      <div style="display:flex;gap:12px;align-items:center;margin-bottom:10px">
        <span>对比角色 A：</span>
        <el-select v-model="cmpA" style="width:190px" placeholder="选择角色">
          <el-option v-for="c in list" :key="c.id" :label="c.name" :value="c.id">
            <div style="display:flex;align-items:center;gap:8px">
              <ClassIcon :profession="c.profession" :size="22" /><span>{{ c.name }}</span>
            </div>
          </el-option>
        </el-select>
        <span>角色 B：</span>
        <el-select v-model="cmpB" style="width:190px" placeholder="选择角色">
          <el-option v-for="c in list" :key="c.id" :label="c.name" :value="c.id">
            <div style="display:flex;align-items:center;gap:8px">
              <ClassIcon :profession="c.profession" :size="22" /><span>{{ c.name }}</span>
            </div>
          </el-option>
        </el-select>
        <span>到</span>
        <el-input-number v-model="cmpMaxLv" :min="10" :max="500" style="width:100px" />
        <span>级</span>
        <el-button type="primary" size="small" :disabled="!cmpA || !cmpB || cmpA === cmpB" @click="loadCompare">
          开始对比
        </el-button>
      </div>
      <div ref="compareRef" style="width:100%;height:400px" />
      <el-empty v-if="!cmpLoaded" description="选择两个不同角色后点击「开始对比」" :image-size="70" />
    </el-dialog>

    <!-- 版本历史 -->
    <el-dialog v-model="versionDialog" :title="`配置版本历史：${versionChar?.name || ''}`" width="680px">
      <el-table :data="versions" border size="small" max-height="400">
        <el-table-column prop="versionNo" label="版本" width="70">
          <template #default="{ row }"><el-tag>v{{ row.versionNo }}</el-tag></template>
        </el-table-column>
        <el-table-column prop="remark" label="说明" width="140" />
        <el-table-column prop="operator" label="操作人" width="100" />
        <el-table-column prop="createdAt" label="时间" width="160">
          <template #default="{ row }">{{ row.createdAt?.replace('T', ' ')?.slice(0, 19) }}</template>
        </el-table-column>
        <el-table-column label="操作" width="110">
          <template #default="{ row }">
            <el-popconfirm :title="`回滚到 v${row.versionNo}？当前未保存的修改将丢失`" @confirm="doRollback(row)">
              <template #reference><el-button size="small" type="warning">回滚到此版</el-button></template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-if="!versions.length" description="还没有版本记录，保存一次配置即生成 v1" />
    </el-dialog>

    <!-- 数值预览 -->
    <el-dialog v-model="previewDialog" :title="`等级数值预览：${previewChar?.name || ''}`" width="860px">
      <div style="margin-bottom:10px;display:flex;gap:12px;align-items:center">
        <span>等级范围：</span>
        <el-input-number v-model="previewForm.minLevel" :min="1" style="width:90px" />
        <span>~</span>
        <el-input-number v-model="previewForm.maxLevel" :min="2" :max="1000" style="width:100px" />
        <el-button type="primary" size="small" @click="loadPreview">计算</el-button>
      </div>
      <div ref="previewChartRef" style="width:100%;height:400px" />
      <el-table v-if="previewRows.length" :data="previewRows.slice(0, 20)" border size="small" style="margin-top:10px" max-height="240">
        <el-table-column v-for="col in previewCols" :key="col" :prop="col" :label="col === 'level' ? '等级' : attrName(col)" />
      </el-table>
      <p v-if="previewRows.length > 20" style="color:#909399;font-size:12px;margin-top:4px">表格仅显示前 20 级，图表展示完整范围</p>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import api from '../api'
import ClassIcon from '../components/ClassIcon.vue'

// 职业预设（也支持自定义输入）
const professions = [
  { name: '战士', desc: '近战坦克/输出' },
  { name: '法师', desc: '远程法术输出' },
  { name: '射手', desc: '远程物理输出' },
  { name: '辅助', desc: '治疗与增益' },
  { name: '刺客', desc: '爆发突袭' },
  { name: '坦克', desc: '抗伤前排' }
]
// 武器预设（也支持自定义输入）
const weapons = ['长剑', '焰纹法杖', '苍鹰长弓', '圣光竖琴', '匕首', '战锤', '双刃斧', '魔导书', '长枪', '法杖']

const list = ref([])
const keyword = ref('')
const attrs = ref([])
const curves = ref([])
const dialog = ref(false)
const configDialog = ref(false)
const previewDialog = ref(false)
const configChar = ref(null)
const previewChar = ref(null)
const configForm = reactive({ baseAttributes: [], growthBindings: [] })
const previewForm = reactive({ minLevel: 1, maxLevel: 100 })
const previewRows = ref([])
const previewCols = ref([])
const previewChartRef = ref(null)
const versionDialog = ref(false)
const versionChar = ref(null)
const versions = ref([])
const compareDialog = ref(false)
const cmpA = ref(null)
const cmpB = ref(null)
const cmpMaxLv = ref(100)
const cmpLoaded = ref(false)
const compareRef = ref(null)
let compareChart = null
const form = reactive({})
let previewChart = null

const attrName = (code) => attrs.value.find(a => a.code === code)?.name || code

async function load() { list.value = await api.charList(keyword.value) }

function openEdit(row) {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, row || { rarity: 3, gender: '男', profession: '战士', weapon: '长剑' })
  dialog.value = true
}

async function save() {
  if (!form.code || !form.name) { ElMessage.warning('编码和名称必填'); return }
  if (form.id) await api.charUpdate(form.id, form)
  else await api.charSave(form)
  ElMessage.success('已保存')
  dialog.value = false
  load()
}

async function del(row) {
  await api.charDelete(row.id)
  ElMessage.success('已删除')
  load()
}

async function openConfig(row) {
  configChar.value = row
  const data = await api.charConfig(row.id)
  configForm.baseAttributes = data.baseAttributes.map(b => ({ ...b }))
  configForm.growthBindings = data.growthBindings.map(g => ({ ...g }))
  configDialog.value = true
}

async function saveConfig() {
  for (const b of configForm.baseAttributes) {
    if (!b.attributeCode || b.baseValue == null) { ElMessage.warning('初始属性有未填完整的行'); return }
  }
  for (const g of configForm.growthBindings) {
    if (!g.attributeCode || !g.curveId) { ElMessage.warning('成长绑定有未填完整的行'); return }
  }
  await api.charSaveConfig(configChar.value.id, configForm)
  ElMessage.success('配置已保存')
  configDialog.value = false
}

async function openPreview(row) {
  previewChar.value = row
  previewDialog.value = true
  await nextTick()
  if (!previewChart) previewChart = echarts.init(previewChartRef.value)
  previewChart.resize()
  loadPreview()
}

async function openVersions(row) {
  versionChar.value = row
  versions.value = await api.charVersions(row.id)
  versionDialog.value = true
}

async function doRollback(v) {
  await api.charRollback(versionChar.value.id, v.id)
  ElMessage.success(`已回滚到 v${v.versionNo}`)
  versionDialog.value = false
}

async function exportJson(row) {
  const blob = await api.charExport(row.id, 100)
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `${row.code}_config.json`
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('已导出 JSON 配置文件')
}

async function exportAll() {
  const blob = await api.charExportAll(100)
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = 'all_characters_config.json'
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('已导出全部角色配置')
}

async function loadCompare() {
  compareDialog.value = true
  await nextTick()
  if (!compareChart) compareChart = echarts.init(compareRef.value)
  compareChart.resize()
  const [rowsA, rowsB] = await Promise.all([
    api.calcPreview({ characterId: cmpA.value, minLevel: 1, maxLevel: cmpMaxLv.value }),
    api.calcPreview({ characterId: cmpB.value, minLevel: 1, maxLevel: cmpMaxLv.value })
  ])
  const nameA = list.value.find(c => c.id === cmpA.value)?.name || 'A'
  const nameB = list.value.find(c => c.id === cmpB.value)?.name || 'B'
  const attrCodes = Object.keys(rowsA[0] || {}).filter(k => k !== 'level')
  const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#9C27B0']
  compareChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: [...attrCodes.map(c => `${nameA}·${c}`), ...attrCodes.map(c => `${nameB}·${c}`)], top: 0 },
    grid: { left: 70, right: 20, top: 60, bottom: 30 },
    xAxis: { type: 'category', data: rowsA.map(r => r.level) },
    yAxis: { type: 'value', scale: true },
    dataZoom: [{ type: 'inside' }],
    series: [
      ...attrCodes.map((code, i) => ({
        name: `${nameA}·${code}`, type: 'line', smooth: true, showSymbol: false,
        data: rowsA.map(r => r[code]), lineStyle: { width: 2.5, color: colors[i % colors.length] }
      })),
      ...attrCodes.map((code, i) => ({
        name: `${nameB}·${code}`, type: 'line', smooth: true, showSymbol: false,
        data: rowsB.map(r => r[code]), lineStyle: { width: 2.5, color: colors[i % colors.length], type: 'dashed' }
      }))
    ]
  }, true)
  cmpLoaded.value = true
}

async function loadPreview() {
  const rows = await api.calcPreview({
    characterId: previewChar.value.id,
    minLevel: previewForm.minLevel,
    maxLevel: previewForm.maxLevel
  })
  previewRows.value = rows
  if (rows.length) {
    previewCols.value = ['level', ...Object.keys(rows[0]).filter(k => k !== 'level')]
  }
  const attrCodes = previewCols.value.filter(k => k !== 'level')
  const colors = ['#409EFF', '#67C23A', '#E6A23C', '#F56C6C', '#909399', '#9C27B0']
  previewChart.setOption({
    tooltip: { trigger: 'axis' },
    legend: { data: attrCodes.map(attrName), top: 0 },
    xAxis: { type: 'category', name: '等级', data: rows.map(r => r.level) },
    yAxis: { type: 'value', scale: true },
    dataZoom: [{ type: 'inside' }],
    series: attrCodes.map((code, i) => ({
      name: attrName(code), type: 'line', smooth: true, showSymbol: false,
      data: rows.map(r => r[code]),
      lineStyle: { width: 2, color: colors[i % colors.length] }
    })),
    grid: { left: 70, right: 30, top: 40, bottom: 40 }
  }, true)
}

onMounted(async () => {
  await load()
  attrs.value = await api.attrList()
  curves.value = await api.curveList()
})
</script>
