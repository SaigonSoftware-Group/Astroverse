<script setup lang="ts">
import { cn } from '../../../lib/utils';

defineProps<{
  class?: string;
}>();
</script>

<template>
  <h2 :class="cn('text-lg font-semibold text-foreground', $props.class)">
    <slot></slot>
  </h2>
</template>