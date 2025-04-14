<script setup>
import { computed } from 'vue';
import { TooltipContent as TooltipPrimitiveContent } from 'radix-vue';
import { cn } from '../../../lib/utils';

const props = defineProps({
  class: {
    type: String,
    default: ''
  },
  sideOffset: {
    type: Number,
    default: 4
  },
  alignOffset: {
    type: Number,
    default: 0
  },
  avoidCollisions: {
    type: Boolean,
    default: true
  },
  sticky: {
    type: String,
    default: 'partial'
  },
  hideWhenDetached: {
    type: Boolean,
    default: false
  },
  side: {
    type: String,
    default: 'top'
  },
  align: {
    type: String,
    default: 'center'
  }
});

const contentClass = computed(() => {
  return cn(
    "z-50 overflow-hidden rounded-md border bg-popover px-3 py-1.5 text-sm text-popover-foreground shadow-md animate-in fade-in-0 zoom-in-95 data-[state=closed]:animate-out data-[state=closed]:fade-out-0 data-[state=closed]:zoom-out-95 data-[side=bottom]:slide-in-from-top-2 data-[side=left]:slide-in-from-right-2 data-[side=right]:slide-in-from-left-2 data-[side=top]:slide-in-from-bottom-2",
    props.class
  );
});
</script>

<template>
  <TooltipPrimitiveContent
    :side-offset="sideOffset"
    :align-offset="alignOffset"
    :avoid-collisions="avoidCollisions"
    :sticky="sticky"
    :hide-when-detached="hideWhenDetached"
    :side="side"
    :align="align"
    :class="contentClass"
  >
    <slot></slot>
  </TooltipPrimitiveContent>
</template>