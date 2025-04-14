<script setup lang="ts">
import { TooltipRoot as TooltipPrimitive } from 'radix-vue';

defineProps<{
  defaultOpen?: boolean;
  open?: boolean;
  delayDuration?: number;
  disableHoverableContent?: boolean;
}>();

const emit = defineEmits(['update:open']);
</script>

<template>
  <TooltipPrimitive
    :default-open="defaultOpen"
    :open="open"
    :delay-duration="delayDuration"
    :disable-hoverable-content="disableHoverableContent"
    @update:open="emit('update:open', $event)"
  >
    <slot></slot>
  </TooltipPrimitive>
</template>