<script setup lang="ts">
import { TooltipTrigger as TooltipPrimitiveTrigger } from 'radix-vue';

defineProps<{
  asChild?: boolean;
  class?: string;
}>();
</script>

<template>
  <TooltipPrimitiveTrigger :as-child="asChild" :class="$props.class">
    <slot></slot>
  </TooltipPrimitiveTrigger>
</template>