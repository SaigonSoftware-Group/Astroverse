<script setup lang="ts">
import { cn } from '../../../lib/utils';

defineProps({
  class: {
    type: String,
    default: ''
  }
});
</script>

<template>
  <div :class="cn('py-1.5 pl-8 pr-2 text-sm font-semibold', $props.class)">
    <slot></slot>
  </div>
</template>