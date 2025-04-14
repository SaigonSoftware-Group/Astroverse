<script setup lang="ts">
import { computed } from 'vue';
import { PopoverContent as PopoverPrimitiveContent, PopoverPortal } from 'radix-vue';
import { cn } from '../../../lib/utils';

const props = defineProps<{
  class?: string;
  align?: 'start' | 'center' | 'end';
  sideOffset?: number;
  alignOffset?: number;
  avoidCollisions?: boolean;
  sticky?: 'partial' | 'always';
}>();

const contentClass = computed(() => cn(
  "z-50 w-72 rounded-md border bg-popover p-4 text-popover-foreground shadow-md outline-none data-[state=open]:animate-in data-[state=closed]:animate-out data-[state=closed]:fade-out-0 data-[state=open]:fade-in-0 data-[state=closed]:zoom-out-95 data-[state=open]:zoom-in-95 data-[side=bottom]:slide-in-from-top-2 data-[side=left]:slide-in-from-right-2 data-[side=right]:slide-in-from-left-2 data-[side=top]:slide-in-from-bottom-2",
  props.class
));
</script>

<template>
  <PopoverPortal>
    <PopoverPrimitiveContent
      :align="align || 'center'"
      :side-offset="sideOffset || 4"
      :align-offset="alignOffset"
      :avoid-collisions="avoidCollisions"
      :sticky="sticky"
      :class="contentClass"
    >
      <slot></slot>
    </PopoverPrimitiveContent>
  </PopoverPortal>
</template>