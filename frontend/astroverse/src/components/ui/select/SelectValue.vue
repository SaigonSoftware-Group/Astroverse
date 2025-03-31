<script setup lang="ts">
import { inject, ref, computed, watch } from 'vue';

const props = defineProps({
  placeholder: {
    type: String,
    default: 'Select option'
  }
});

// Inject values and functions from parent
const selectedValue = inject('selectValue', ref(''));
const getDisplayText = inject('selectDisplayText', (val: string) => val);
const itemsRegistered = inject('selectItemsRegistered', ref(false));

// Add special handling for display text
const displayText = computed(() => {
  if (!selectedValue.value) return props.placeholder;
  
  const text = getDisplayText(selectedValue.value);
  return text || selectedValue.value; // Fallback to value if no display text
});

// Force an update when items are registered
watch(itemsRegistered, () => {
  // This empty watcher just ensures reactivity updates
});
</script>

<template>
  <span class="inline-block truncate">
    {{ displayText }}
  </span>
</template>