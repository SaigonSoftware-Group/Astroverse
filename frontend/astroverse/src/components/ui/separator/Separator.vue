<script setup lang="ts">
import { cn } from '../../../lib/utils';
import { Separator as SeparatorPrimitive } from 'radix-vue';

defineProps<{
  orientation?: 'horizontal' | 'vertical';
  decorative?: boolean;
  class?: string;
}>();
</script>

<template>
  <SeparatorPrimitive
    :decorative="decorative !== false"
    :orientation="orientation || 'horizontal'"
    :class="cn('shrink-0 bg-border', 
      orientation === 'horizontal' ? 'h-[1px] w-full' : 'h-full w-[1px]', 
      $props.class)"
  />
</template>