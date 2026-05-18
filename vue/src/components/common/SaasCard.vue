<template>
  <div class="saas-card" :class="{ 'saas-card-hover': hoverable }">
    <div v-if="title || $slots.header" class="saas-card-header">
      <div class="saas-card-title">
        <span v-if="icon" class="material-symbols-outlined">{{ icon }}</span>
        <span>{{ title }}</span>
      </div>
      <div v-if="$slots.actions" class="saas-card-actions">
        <slot name="actions" />
      </div>
    </div>
    <div class="saas-card-body">
      <slot />
    </div>
    <div v-if="$slots.footer" class="saas-card-footer">
      <slot name="footer" />
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: {
    type: String,
    default: ''
  },
  icon: {
    type: String,
    default: ''
  },
  hoverable: {
    type: Boolean,
    default: false
  }
})
</script>

<style scoped>
.saas-card {
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  padding: var(--spacing-lg);
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-card);
  transition: all 0.2s ease;
}

.saas-card-hover:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}

.saas-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--spacing-lg);
}

.saas-card-title {
  font-size: var(--font-size-lg);
  font-weight: 700;
  color: var(--color-text-title);
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.saas-card-title .material-symbols-outlined {
  font-size: 22px;
  color: var(--color-primary);
}

.saas-card-actions {
  display: flex;
  align-items: center;
  gap: var(--spacing-sm);
}

.saas-card-body {
  width: 100%;
}

.saas-card-footer {
  margin-top: var(--spacing-lg);
  padding-top: var(--spacing-md);
  border-top: 1px solid var(--border-color);
}
</style>
