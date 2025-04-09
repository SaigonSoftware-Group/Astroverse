<script setup>
import { TooltipProvider as TooltipPrimitiveProvider } from 'radix-vue';

defineProps({
  delayDuration: {
    type: Number,
    default: 300
  },
  skipDelayDuration: {
    type: Number,
    default: 300
  },
  disableHoverableContent: {
    type: Boolean,
    default: false
  }
});
</script>

<template>
  <TooltipPrimitiveProvider
    :delay-duration="delayDuration"
    :skip-delay-duration="skipDelayDuration"
    :disable-hoverable-content="disableHoverableContent"
  >
    <slot></slot>
  </TooltipPrimitiveProvider>
</template>