import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from './router'

const api = axios.create({ baseURL: '/api', timeout: 15000 })

// 请求拦截：自动带 token
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) config.headers.Authorization = `Bearer ${token}`
  return config
})

// 响应拦截：统一处理业务码
api.interceptors.response.use(
  (resp) => {
    // 文件下载（blob）直接返回
    if (resp.config.__raw || resp.data instanceof Blob) return resp.data
    const body = resp.data
    if (body.code !== 0) {
      ElMessage.error(body.message || '请求失败')
      return Promise.reject(new Error(body.message))
    }
    return body.data
  },
  (err) => {
    if (err.response?.status === 401) {
      localStorage.removeItem('token')
      router.push('/login')
      ElMessage.error('登录已过期，请重新登录')
    } else {
      ElMessage.error(err.response?.data?.message || '网络错误')
    }
    return Promise.reject(err)
  }
)

export default {
  login: (data) => api.post('/auth/login', data),
  // 属性
  attrList: () => api.get('/attributes'),
  attrSave: (d) => api.post('/attributes', d),
  attrUpdate: (id, d) => api.put(`/attributes/${id}`, d),
  attrDelete: (id) => api.delete(`/attributes/${id}`),
  // 角色
  charList: (keyword) => api.get('/characters', { params: { keyword } }),
  charSave: (d) => api.post('/characters', d),
  charUpdate: (id, d) => api.put(`/characters/${id}`, d),
  charDelete: (id) => api.delete(`/characters/${id}`),
  charConfig: (id) => api.get(`/characters/${id}/config`),
  charSaveConfig: (id, d) => api.put(`/characters/${id}/config`, d),
  // 曲线
  curveList: () => api.get('/curves'),
  curveSave: (d) => api.post('/curves', d),
  curveUpdate: (id, d) => api.put(`/curves/${id}`, d),
  curveDelete: (id) => api.delete(`/curves/${id}`),
  curveSample: (id, params) => api.get(`/curves/${id}/sample`, { params }),
  // 公式
  formulaList: () => api.get('/formulas'),
  formulaSave: (d) => api.post('/formulas', d),
  formulaUpdate: (id, d) => api.put(`/formulas/${id}`, d),
  formulaDelete: (id) => api.delete(`/formulas/${id}`),
  formulaTest: (d) => api.post('/formulas/test', d),
  // 数值计算
  calcPreview: (d) => api.post('/calc/preview', d),
  // 版本管理与导出
  charVersions: (id) => api.get(`/characters/${id}/versions`),
  charRollback: (id, versionId) => api.post(`/characters/${id}/rollback/${versionId}`),
  charExport: (id, maxLevel = 100) =>
    api.get(`/characters/${id}/export`, { params: { maxLevel }, responseType: 'blob', __raw: true }),
  // 系统用户管理
  sysUsers: () => api.get('/sys/users'),
  sysRoles: () => api.get('/sys/roles'),
  sysSaveUser: (d) => api.post('/sys/users', d),
  sysResetPwd: (id, password) => api.put(`/sys/users/${id}/password`, { password }),
  sysToggleStatus: (id, status) => api.put(`/sys/users/${id}/status/${status}`),
  // 仪表盘与批量导出
  dashboardStats: () => api.get('/dashboard/stats'),
  charExportAll: (maxLevel = 100) =>
    api.get('/characters/export-all', { params: { maxLevel }, responseType: 'blob', __raw: true })
}
