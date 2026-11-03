<template>
  <el-card>
    <el-alert type="info" :closable="false" style="margin-bottom:12px"
      title="公式为 Aviator 表达式，内置变量：lv(等级)、base(1级初始值)，以及曲线 params 里定义的任意参数。支持 + - * / % ** 、min/max/abs/sqrt/log 等函数。" />
    <div style="margin-bottom:12px">
      <el-button type="primary" @click="openEdit()">+ 新增公式</el-button>
      <el-button @click="openTest()">公式试算</el-button>
    </div>
    <el-table :data="list" border stripe>
      <el-table-column prop="code" label="编码" width="160" />
      <el-table-column prop="name" label="名称" width="140" />
      <el-table-column prop="expression" label="表达式" show-overflow-tooltip>
        <template #default="{ row }"><code>{{ row.expression }}</code></template>
      </el-table-column>
      <el-table-column prop="variables" label="变量说明" width="180" />
      <el-table-column prop="enabled" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.enabled === 1 ? 'success' : 'danger'">{{ row.enabled === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除该公式？" @confirm="del(row)">
            <template #reference><el-button size="small" type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑公式' : '新增公式'" width="560px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="编码" required><el-input v-model="form.code" placeholder="如 linear_growth" /></el-form-item>
        <el-form-item label="名称" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="表达式" required>
          <el-input v-model="form.expression" type="textarea" :rows="3" placeholder="例：base + a * (lv - 1)" />
        </el-form-item>
        <el-form-item label="变量说明"><el-input v-model="form.variables" placeholder="lv,base,a" /></el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.enabled" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存（自动校验语法）</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="testDialog" title="公式试算" width="520px">
      <el-form label-width="110px">
        <el-form-item label="表达式">
          <el-input v-model="testForm.expression" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item v-for="(v, i) in testForm.vars" :key="i" :label="`变量 ${v.name || '?'}`">
          <div style="display:flex;gap:8px;width:100%">
            <el-input v-model="v.name" placeholder="变量名" style="width:150px" />
            <el-input-number v-model="v.value" :controls="false" style="flex:1" />
            <el-button type="danger" size="small" @click="testForm.vars.splice(i,1)">删</el-button>
          </div>
        </el-form-item>
        <el-form-item label="">
          <el-button size="small" @click="testForm.vars.push({ name: '', value: 1 })">+ 添加变量</el-button>
        </el-form-item>
        <el-result v-if="testResult !== null" :title="`结果 = ${testResult}`" style="padding:10px" />
      </el-form>
      <template #footer>
        <el-button @click="testDialog = false">关闭</el-button>
        <el-button type="primary" @click="runTest">试 算</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const list = ref([])
const dialog = ref(false)
const testDialog = ref(false)
const testResult = ref(null)
const form = reactive({})
const testForm = reactive({ expression: '', vars: [] })

async function load() { list.value = await api.formulaList() }

function openEdit(row) {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, row || { enabled: 1 })
  dialog.value = true
}

async function save() {
  if (!form.code || !form.name || !form.expression) {
    ElMessage.warning('编码、名称、表达式必填')
    return
  }
  if (form.id) await api.formulaUpdate(form.id, form)
  else await api.formulaSave(form)
  ElMessage.success('已保存')
  dialog.value = false
  load()
}

async function del(row) {
  await api.formulaDelete(row.id)
  ElMessage.success('已删除')
  load()
}

function openTest(row) {
  testForm.expression = row?.expression || ''
  testForm.vars = [{ name: 'lv', value: 10 }, { name: 'base', value: 100 }, { name: 'a', value: 12.5 }]
  testResult.value = null
  testDialog.value = true
}

async function runTest() {
  const variables = {}
  testForm.vars.forEach(v => { if (v.name) variables[v.name] = v.value })
  testResult.value = await api.formulaTest({ expression: testForm.expression, variables })
}

onMounted(load)
</script>

<style scoped>
code { background: #f5f7fa; padding: 2px 6px; border-radius: 3px; color: #c7254e; }
</style>
