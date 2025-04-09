<script setup lang="ts">
import { computed } from 'vue';
import { MoreHorizontal } from 'lucide-vue-next';

const props = defineProps<{
  class?: string;
}>();

const ellipsisClass = computed(() => {
  const baseClasses = 'flex h-9 w-9 items-center justify-center';
  return props.class ? `${baseClasses} ${props.class}` : baseClasses;
});
</script>

<template>
  <span aria-hidden="true" :class="ellipsisClass">
    <MoreHorizontal class="h-4 w-4" />
    <span class="sr-only">More pages</span>
  </span>
</template>