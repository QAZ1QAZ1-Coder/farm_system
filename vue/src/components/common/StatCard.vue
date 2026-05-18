<template>
  <div class="saas-stat-card" :class="{ 'saas-stat-card-hover': hoverable }" @click="$emit('click')">
    <div class="saas-stat-icon" :style="iconStyle">
      <span class="material-symbols-outlined">{{ icon }}</span>
    </div>
    <div class="saas-stat-content">
      <div class="saas-stat-value">{{ displayValue }}</div>
      <div class="saas-stat-label">{{ label }}</div>
    </div>
    <div v-if="trend !== undefined" class="saas-stat-trend" :class="trendClass">
      <span class="material-symbols-outlined">{{ trend >= 0 ? 'trending_up' : 'trending_down' }}</span>
      <span>{{ Math.abs(trend) }}%</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  icon: { type: String, required: true },
  value: { type: [String, Number], required: true },
  label: { type: String, required: true },
  color: { type: String, default: '#0F5C2E' },
  bgColor: { type: String, default: '' },
  trend: { type: Number, default: undefined },
  hoverable: { type: Boolean, default: true }
})

defineEmits(['click'])

const displayValue = computed(() => {
  if (typeof props.value === 'number') {
    return props.value.toLocaleString()
  }
  return props.value
})

const iconStyle = computed(() => {
  const bg = props.bgColor || `${props.color}15`
  return {
    background: bg,
    color: props.color
  }
})

const trendClass = computed(() => {
  return props.trend >= 0 ? 'positive' : 'negative'
})
</script>

<style scoped>
.saas-stat-card {
  background: var(--bg-card);
  border-radius: var(--radius-lg);
  padding: var(--spacing-lg);
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-card);
  transition: all 0.2s ease;
  display: flex;
  align-items: center;
  gap: var(--spacing-md);
}

.saas-stat-card-hover {
  cursor: pointer;
}

.saas-stat-card-hover:hover {
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary);
}

.saas-stat-icon {
  width: 44px;
  height: 44px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.saas-stat-icon .material-symbols-outlined {
  font-size: 22px;
}

.saas-stat-content {
  flex: 1;
  min-width: 0;
}

.saas-stat-value {
  font-size: var(--font-size-2xl);
  font-weight: 700;
  color: var(--color-text-title);
  line-height: 1.2;
}

.saas-stat-label {
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
  margin-top: 2px;
}

.saas-stat-trend {
  font-size: var(--font-size-xs);
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 2px;
  white-space: nowrap;
  flex-shrink: 0;
}

.saas-stat-trend .material-symbols-outlined {
  font-size: 14px;
}

.saas-stat-trend.positive {
  color: var(--color-success);
}

.saas-stat-trend.negative {
  color: var(--color-danger);
}
</style>
