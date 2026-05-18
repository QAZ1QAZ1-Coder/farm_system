<template>
  <div class="page-container-wrapper" :class="pageClass">
    <div class="page-container">
      <slot />
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  pageClass: {
    type: String,
    default: ''
  }
})
</script>

<style scoped>
.page-container-wrapper {
  min-height: 100vh;
  background: var(--bg-page);
  padding: var(--spacing-xl);
  margin-left: var(--sidebar-width);
}

.page-container {
  max-width: var(--content-max-width);
  margin: 0 auto;
}

@media (max-width: 1200px) {
  .page-container-wrapper {
    padding: var(--spacing-lg);
    margin-left: 0;
  }
}

@media (max-width: 768px) {
  .page-container-wrapper {
    padding: var(--spacing-md);
  }
}
</style>
