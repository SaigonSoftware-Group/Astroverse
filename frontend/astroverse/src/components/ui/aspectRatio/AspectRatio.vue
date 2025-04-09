<script setup lang="ts">
import { cn } from '@/lib/utils';
import { AspectRatio as AspectRatioPrimitive } from 'radix-vue';

defineProps<{
  ratio?: number;
  class?: string;
}>();
</script>

<template>
  <AspectRatioPrimitive 
    :ratio="ratio" 
    :class="$props.class"
  >
    <slot></slot>
  </AspectRatioPrimitive>
</template>