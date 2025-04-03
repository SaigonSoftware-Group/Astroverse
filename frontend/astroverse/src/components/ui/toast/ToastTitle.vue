<!-- ToastTitle.vue -->
<script setup lang="ts">
import { cn } from '../../../lib/utils';

defineProps<{
  class?: string;
}>();
</script>

<template>
  <div :class="cn('text-sm font-semibold', $props.class)">
    <slot></slot>
  </div>
</template>