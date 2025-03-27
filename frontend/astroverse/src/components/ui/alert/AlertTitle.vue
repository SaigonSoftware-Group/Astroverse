<script setup lang="ts">
import { cn } from '../../../lib/utils';

defineProps<{
  class?: string;
}>();
</script>

<template>
  <h5 :class="cn('mb-1 font-medium leading-none tracking-tight', $props.class)">
    <slot></slot>
  </h5>
</template>