<script setup lang="ts">
import { cn } from '@/lib/utils';
import { DropdownMenuSubTrigger as DropdownMenuPrimitiveSubTrigger } from 'radix-vue';
import { ChevronRight } from 'lucide-vue-next';

defineProps<{
  inset?: boolean;
  disabled?: boolean;
  class?: string;
}>();
</script>

<template>
  <DropdownMenuPrimitiveSubTrigger
    :disabled="disabled"
    :class="cn('flex cursor-default select-none items-center rounded-sm px-2 py-1.5 text-sm outline-none focus:bg-accent data-[state=open]:bg-accent', inset && 'pl-8', $props.class)"
  >
    <slot></slot>
    <ChevronRight class="ml-auto h-4 w-4" />
  </DropdownMenuPrimitiveSubTrigger>
</template>