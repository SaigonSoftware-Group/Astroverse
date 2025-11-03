<script setup lang="ts">
import { computed } from 'vue';

const props = defineProps({
  class: {
    type: String,
    default: ''
  }
});

// Create class binding without using cn function
const listClass = computed(() => {
  let classes = 'inline-flex h-10 items-center justify-center rounded-md bg-muted p-1 text-muted-foreground';
  
  if (props.class) {
    classes += ' ' + props.class;
  }
  
  return classes;
});
</script>

<template>
  <div
    :class="listClass"
  >
    <slot />
  </div>
</template>