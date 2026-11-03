<template>
  <el-card>
    <div style="margin-bottom:12px">
      <el-button type="primary" @click="openEdit()">+ 新增用户</el-button>
    </div>
    <el-table :data="users" border stripe>
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="用户名" width="130" />
      <el-table-column prop="nickname" label="昵称" width="130" />
      <el-table-column label="角色" width="220">
        <template #default="{ row }">
          <el-tag v-for="r in row.roleNames" :key="r" size="small" style="margin-right:4px">{{ r }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createdAt" label="创建时间" width="170">
        <template #default="{ row }">{{ row.createdAt?.replace('T', ' ')?.slice(0, 19) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button size="small" @click="openEdit(row)">编辑</el-button>
          <el-button size="small" type="warning" @click="openResetPwd(row)">重置密码</el-button>
          <el-popconfirm :title="row.status === 1 ? '禁用该用户？' : '启用该用户？'" @confirm="toggle(row)">
            <template #reference>
              <el-button size="small" :type="row.status === 1 ? 'danger' : 'success'">
                {{ row.status === 1 ? '禁用' : '启用' }}
              </el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialog" :title="form.id ? '编辑用户' : '新增用户'" width="460px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="用户名" required>
          <el-input v-model="form.username" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="初始密码" required>
          <el-input v-model="form.password" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="昵称"><el-input v-model="form.nickname" /></el-form-item>
        <el-form-item label="角色">
          <el-checkbox-group v-model="form.roleIds">
            <el-checkbox v-for="r in roles" :key="r.id" :value="r.id">{{ r.name }}</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialog = false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="pwdDialog" :title="`重置密码：${pwdUser?.username || ''}`" width="380px">
      <el-input v-model="newPwd" type="password" show-password placeholder="新密码，至少 6 位" />
      <template #footer>
        <el-button @click="pwdDialog = false">取消</el-button>
        <el-button type="primary" @click="doResetPwd">确认重置</el-button>
      </template>
    </el-dialog>
  </el-card>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../api'

const users = ref([])
const roles = ref([])
const dialog = ref(false)
const pwdDialog = ref(false)
const pwdUser = ref(null)
const newPwd = ref('')
const form = reactive({ roleIds: [] })

async function load() {
  users.value = await api.sysUsers()
  roles.value = await api.sysRoles()
}

function openEdit(row) {
  Object.keys(form).forEach(k => delete form[k])
  if (row) {
    Object.assign(form, { id: row.id, username: row.username, nickname: row.nickname, roleIds: [...row.roleIds] })
  } else {
    Object.assign(form, { roleIds: [] })
  }
  dialog.value = true
}

async function save() {
  if (!form.id && (!form.username || !form.password)) {
    ElMessage.warning('用户名和初始密码必填')
    return
  }
  await api.sysSaveUser(form)
  ElMessage.success('已保存')
  dialog.value = false
  load()
}

function openResetPwd(row) {
  pwdUser.value = row
  newPwd.value = ''
  pwdDialog.value = true
}

async function doResetPwd() {
  await api.sysResetPwd(pwdUser.value.id, newPwd.value)
  ElMessage.success('密码已重置')
  pwdDialog.value = false
}

async function toggle(row) {
  await api.sysToggleStatus(row.id, row.status === 1 ? 0 : 1)
  ElMessage.success('已更新状态')
  load()
}

onMounted(load)
</script>
