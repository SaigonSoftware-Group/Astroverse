<script setup lang="ts">
import { computed } from 'vue';
import { cn } from '@/lib/utils';
import { Progress as ProgressPrimitive } from 'radix-vue';

const props = defineProps<{
  value?: number;
  max?: number;
  class?: string;
}>();

const progressStyle = computed(() => {
  return {
    transform: `translateX(-${100 - (props.value || 0)}%)`
  };
});
</script>

<template>
  <ProgressPrimitive
    :value="value"
    :max="max"
    :class="cn('relative h-4 w-full overflow-hidden rounded-full bg-secondary', $props.class)"
  >
    <div 
      class="h-full w-full flex-1 bg-primary transition-all" 
      :style="progressStyle"
    />
  </ProgressPrimitive>
</template>