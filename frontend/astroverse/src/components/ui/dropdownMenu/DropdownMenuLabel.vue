<script setup lang="ts">
import { cn } from '@/lib/utils';
import { DropdownMenuLabel as DropdownMenuPrimitiveLabel } from 'radix-vue';

defineProps<{
  inset?: boolean;
  class?: string;
}>();
</script>

<template>
  <DropdownMenuPrimitiveLabel
    :class="cn('px-2 py-1.5 text-sm font-semibold', inset && 'pl-8', $props.class)"
  >
    <slot></slot>
  </DropdownMenuPrimitiveLabel>
</template>