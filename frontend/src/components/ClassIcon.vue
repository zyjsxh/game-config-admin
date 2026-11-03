<template>
  <svg :width="size" :height="size" viewBox="0 0 48 48" style="flex-shrink:0;border-radius:10px;box-shadow:0 1px 4px rgba(0,0,0,.12)">
    <!-- 战士 -->
    <template v-if="kind === 'warrior'">
      <rect width="48" height="48" rx="10" fill="#FDEBEA" />
      <path d="M24 3 c1 -2 5 -3 7 -1 c-2 1 -3 3 -3 6 z" fill="#E74C3C" transform="translate(0,4)" />
      <circle cx="24" cy="28" r="12" fill="#FFDBAC" />
      <path d="M12 27 a12 12 0 0 1 24 0 v3 h-24 z" fill="#95A5B8" />
      <rect x="13" y="28" width="22" height="3" rx="1.5" fill="#64748B" />
      <path d="M24 8 c1 -4 4 -6 7 -6 c-1 3 -2 5 -2 8 z" fill="#E74C3C" />
      <circle cx="20" cy="34" r="1.7" fill="#3B2F2F" />
      <circle cx="28" cy="34" r="1.7" fill="#3B2F2F" />
      <path d="M21 38 q3 2.4 6 0" stroke="#C0764C" stroke-width="1.6" fill="none" stroke-linecap="round" />
    </template>
    <!-- 法师 -->
    <template v-else-if="kind === 'mage'">
      <rect width="48" height="48" rx="10" fill="#F3ECFB" />
      <circle cx="24" cy="30" r="11" fill="#FFDBAC" />
      <path d="M24 3 L35 24 H13 Z" fill="#8E44AD" />
      <ellipse cx="24" cy="24" rx="14" ry="3.6" fill="#7D3C98" />
      <path d="M24 11 l1.4 2.8 3 .4 -2.2 2.1 .5 3 -2.7 -1.4 -2.7 1.4 .5 -3 -2.2 -2.1 3 -.4 z" fill="#F9E79F" />
      <circle cx="20" cy="32" r="1.7" fill="#3B2F2F" />
      <circle cx="28" cy="32" r="1.7" fill="#3B2F2F" />
      <path d="M21 36 q3 2.4 6 0" stroke="#C0764C" stroke-width="1.6" fill="none" stroke-linecap="round" />
    </template>
    <!-- 射手 -->
    <template v-else-if="kind === 'archer'">
      <rect width="48" height="48" rx="10" fill="#EAF7EE" />
      <circle cx="24" cy="29" r="11" fill="#FFDBAC" />
      <path d="M12 28 a12 12 0 0 1 24 0 q0 3 -2.5 4 h-19 q-2.5 -1 -2.5 -4 z" fill="#27AE60" />
      <path d="M31 15 q7 -5 10 -3 q-2 5 -8 7 z" fill="#E67E22" />
      <circle cx="20" cy="33" r="1.7" fill="#3B2F2F" />
      <circle cx="28" cy="33" r="1.7" fill="#3B2F2F" />
      <path d="M21 37 q3 2.4 6 0" stroke="#C0764C" stroke-width="1.6" fill="none" stroke-linecap="round" />
    </template>
    <!-- 辅助 -->
    <template v-else-if="kind === 'support'">
      <rect width="48" height="48" rx="10" fill="#EAF3FC" />
      <ellipse cx="24" cy="10" rx="8" ry="2.6" fill="none" stroke="#F1C40F" stroke-width="2.6" />
      <circle cx="24" cy="30" r="11" fill="#FFDBAC" />
      <path d="M13 29 a11 11 0 0 1 22 0 v2 h-22 z" fill="#5DADE2" />
      <rect x="22.6" y="18.5" width="2.8" height="8" rx="1" fill="#F9E79F" />
      <rect x="20" y="21.1" width="8" height="2.8" rx="1" fill="#F9E79F" />
      <circle cx="20" cy="33" r="1.7" fill="#3B2F2F" />
      <circle cx="28" cy="33" r="1.7" fill="#3B2F2F" />
      <path d="M21 37 q3 2.4 6 0" stroke="#C0764C" stroke-width="1.6" fill="none" stroke-linecap="round" />
    </template>
    <!-- 默认/其他职业 -->
    <template v-else>
      <rect width="48" height="48" rx="10" fill="#EEF1F5" />
      <circle cx="24" cy="19" r="8" fill="#B8C2CF" />
      <path d="M9 42 a15 12 0 0 1 30 0 z" fill="#B8C2CF" />
    </template>
    <!-- 性别角标 -->
    <template v-if="gender === '女'">
      <circle cx="39" cy="39" r="7.5" fill="#FF8FAB" />
      <text x="39" y="42.5" text-anchor="middle" font-size="10" fill="#fff" font-weight="bold">♀</text>
    </template>
    <template v-else-if="gender === '男'">
      <circle cx="39" cy="39" r="7.5" fill="#5B9BD5" />
      <text x="39" y="42.5" text-anchor="middle" font-size="10" fill="#fff" font-weight="bold">♂</text>
    </template>
  </svg>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  profession: { type: String, default: '' },
  gender: { type: String, default: '' },
  size: { type: Number, default: 38 }
})

const kind = computed(() => {
  const p = (props.profession || '').toLowerCase()
  if (p.includes('战') || p.includes('warrior') || p.includes('骑士') || p.includes('tank')) return 'warrior'
  if (p.includes('法') || p.includes('mage') || p.includes('术士') || p.includes('牧')) return 'mage'
  if (p.includes('射') || p.includes('archer') || p.includes('弓') || p.includes('猎')) return 'archer'
  if (p.includes('辅') || p.includes('support') || p.includes('治疗') || p.includes('奶')) return 'support'
  return 'default'
})
</script>
