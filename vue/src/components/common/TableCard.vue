<template>
  <div class="saas-table-card">
    <div v-if="title || $slots.header" class="saas-table-card-header">
      <div class="saas-table-card-title">
        <span v-if="icon" class="material-symbols-outlined">{{ icon }}</span>
        <span>{{ title }}</span>
        <span v-if="total !== undefined" class="saas-table-card-count">共 {{ total }} 条</span>
      </div>
      <div v-if="$slots.actions" class="saas-table-card-actions">
        <slot name="actions" />
      </div>
    </div>
    <div class="saas-table-card-body">
      <slot />
    </div>
    <div v-if="showPagination" class="saas-pagination">
      <span class="saas-pagination-info">第 {{ currentPage }} / {{ totalPages }} 页，共 {{ total }} 条</span>
      <div class="saas-pagination-btns">
        <button class="saas-pagination-btn" :disabled="currentPage <= 1" @click="$emit('page-change', currentPage - 1)">
          <span class="material-symbols-outlined">chevron_left</span>
        </button>
        <span class="saas-pagination-current">{{ currentPage }}</span>
        <button class="saas-pagination-btn" :disabled="currentPage >= totalPages" @click="$emit('page-change', currentPage + 1)">
          <span class="material-symbols-outlined">chevron_right</span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  title: { type: String, default: '' },
  icon: { type: String, default: '' },
  total: { type: Number, default: undefined },
  currentPage: { type: Number, default: 1 },
  pageSize: { type: Number, default: 10 },
  showPagination: { type: Boolean, default: false }
})

defineEmits(['page-change'])

const totalPages = computed(() => {
  if (!props.total) return 1
  return Math.ceil(props.total / props.pageSize) || 1
})
</script>

<style scoped>
.saas-table-card {
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-card);
  overflow: hidden;
}

.saas-table-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--spacing-lg);
  border-bottom: 1px solid var(--border-color);
}

.saas-table-card-title {
  font-size: var(--font-size-lg);
  font-weight: 700;
  color: var(--color-text-title);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.saas-table-card-title .material-symbols-outlined {
  font-size: 22px;
  color: var(--color-primary);
}

.saas-table-card-count {
  font-size: var(--font-size-sm);
  font-weight: 400;
  color: var(--color-text-secondary);
  margin-left: var(--spacing-xs);
}

.saas-table-card-actions {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.saas-table-card-body {
  width: 100%;
}

.saas-pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--spacing-md) var(--spacing-lg);
  border-top: 1px solid var(--border-color);
}

.saas-pagination-info {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.saas-pagination-btns {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.saas-pagination-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: var(--radius-sm);
  border: 1px solid var(--border-color-light);
  background: var(--bg-card);
  color: var(--color-text-body);
  cursor: pointer;
  transition: all 0.2s;
}

.saas-pagination-btn:hover:not(:disabled) {
  border-color: var(--color-primary);
  color: var(--color-primary);
}

.saas-pagination-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.saas-pagination-btn .material-symbols-outlined {
  font-size: 18px;
}

.saas-pagination-current {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-body);
  padding: 0 var(--spacing-sm);
}
</style>
