<script setup lang="ts">
import { computed } from 'vue';

const props = defineProps<{
  class?: string;
}>();

const contentClass = computed(() => {
  const baseClasses = 'flex flex-row items-center gap-1';
  return props.class ? `${baseClasses} ${props.class}` : baseClasses;
});
</script>

<template>
  <ul :class="contentClass">
    <slot></slot>
  </ul>
</template>