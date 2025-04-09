<script setup lang="ts">
import { computed, inject, ref } from 'vue';

const props = defineProps({
  value: {
    type: String,
    required: true
  },
  class: {
    type: String,
    default: ''
  }
});

// Inject active tab value from parent
const activeTab = inject('activeTab', ref(''));

// Compute whether this content should be shown
const isActive = computed(() => activeTab.value === props.value);

// Create class binding without using cn function
const contentClass = computed(() => {
  let classes = 'mt-2 ring-offset-background focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2';
  
  // Add custom class if provided
  if (props.class) {
    classes += ' ' + props.class;
  }
  
  return classes;
});
</script>

<template>
  <div
    v-show="isActive"
    role="tabpanel"
    :data-state="isActive ? 'active' : 'inactive'"
    :class="contentClass"
  >
    <slot />
  </div>
</template>