<template>
  <router-view />
</template>

<style>
* { margin: 0; padding: 0; box-sizing: border-box; }
html, body, #app { height: 100%; font-family: 'Microsoft YaHei', 'PingFang SC', sans-serif; }
body { background: #f0f2f7; }

/* 全局卡片圆角与阴影 */
.el-card { border-radius: 10px !important; border: none !important; box-shadow: 0 1px 6px rgba(30, 50, 80, .06) !important; }

/* 表格优化 */
.el-table { border-radius: 8px; }
.el-table th.el-table__cell { background: #f7f9fc !important; color: #40607e; font-weight: 600; }

/* 对话框圆角 */
.el-dialog { border-radius: 12px !important; }

/* 滚动条 */
::-webkit-scrollbar { width: 8px; height: 8px; }
::-webkit-scrollbar-thumb { background: #c8d2e0; border-radius: 4px; }
::-webkit-scrollbar-thumb:hover { background: #9fb3c8; }
::-webkit-scrollbar-track { background: transparent; }
</style>
