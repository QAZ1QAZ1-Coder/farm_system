<template>
  <div class="saas-filter-bar">
    <div class="saas-filter-row">
      <slot />
    </div>
  </div>
</template>

<style scoped>
.saas-filter-bar {
  background: var(--bg-card);
  border-radius: var(--radius-xl);
  padding: var(--spacing-lg);
  border: 1px solid var(--border-color);
  box-shadow: var(--shadow-card);
  margin-bottom: var(--spacing-lg);
}

.saas-filter-row {
  display: flex;
  align-items: flex-end;
  gap: var(--spacing-md);
  flex-wrap: wrap;
}

@media (max-width: 768px) {
  .saas-filter-row {
    flex-direction: column;
  }
}
</style>
