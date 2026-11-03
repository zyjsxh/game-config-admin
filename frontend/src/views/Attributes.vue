<template>
  <el-card>
    <div style="margin-bottom:12px">
      <el-button type="primary" @click="openEdit()">+ 新增属性</el-button>
    </div>
    <el-table :data="list" border stripe>
      <el-table-column prop="sort" label="排序" width="70" />
      <el-table-column prop="code" label="编码" width="140" />
      <el-table-column prop="name" label="名称" width="120" />
      <el-table-column prop="dataType" label="类型" width="100">
        <template #default="{ row }">
          <el-tag :type="row.dataType === 'PERCENT' ? 'warning' : 'info'">{{ row.dataType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="minValue" label="最小值" width="100" />
      <el-table-column prop="maxValue" label="最大值" width="100" />
      <el-table-column prop="description" label="说明" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-popconfirm title="确定删除该属性？" @confirm="del(row)">
            <template #reference><el-button size="small" type="danger">删除</el-button></template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑属性' : '新增属性'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="编码" required><el-input v-model="form.code" placeholder="如 hp / atk / crit_rate" /></el-form-item>
        <el-form-item label="名称" required><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.dataType" style="width:100%">
            <el-option label="数值 NUMBER" value="NUMBER" />
            <el-option label="百分比 PERCENT" value="PERCENT" />
          </el-select>
        </el-form-item>
        <el-form-item label="最小值"><el-input-number v-model="form.minValue" :controls="false" style="width:100%" /></el-form-item>
        <el-form-item label="最大值"><el-input-number v-model="form.maxValue" :controls="false" style="width:100%" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort" :min="0" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="form.description" type="textarea" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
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
const form = reactive({})

async function load() { list.value = await api.attrList() }

function openEdit(row) {
  Object.keys(form).forEach(k => delete form[k])
  Object.assign(form, row || { dataType: 'NUMBER', sort: list.value.length + 1 })
  dialog.value = true
}

async function save() {
  if (!form.code || !form.name) { ElMessage.warning('编码和名称必填'); return }
  if (form.id) await api.attrUpdate(form.id, form)
  else await api.attrSave(form)
  ElMessage.success('已保存')
  dialog.value = false
  load()
}

async function del(row) {
  await api.attrDelete(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>
