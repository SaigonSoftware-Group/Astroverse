<script setup lang="ts">
import { cn } from '../../../lib/utils';

defineProps<{
  class?: string;
  as?: string;
}>();
</script>

<template>
  <component 
    :is="as || 'h3'" 
    :class="cn('text-2xl font-semibold leading-none tracking-tight', $props.class)"
  >
    <slot></slot>
  </component>
</template>