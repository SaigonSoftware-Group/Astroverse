<script setup lang="ts">
import { cn } from '@/lib/utils';
import { DropdownMenuCheckboxItem as DropdownMenuPrimitiveCheckboxItem } from 'radix-vue';
import { Check } from 'lucide-vue-next';

defineProps<{
  checked?: boolean;
  class?: string;
  disabled?: boolean;
}>();

const emit = defineEmits(['update:checked']);
</script>

<template>
  <DropdownMenuPrimitiveCheckboxItem
    :checked="checked"
    :disabled="disabled"
    :class="cn('relative flex cursor-default select-none items-center rounded-sm py-1.5 pl-8 pr-2 text-sm outline-none focus:bg-accent focus:text-accent-foreground data-[disabled]:pointer-events-none data-[disabled]:opacity-50', $props.class)"
    @update:checked="(val) => emit('update:checked', val)"
  >
    <span class="absolute left-2 flex h-3.5 w-3.5 items-center justify-center">
      <Check class="h-4 w-4" v-show="checked" />
    </span>
    <slot></slot>
  </DropdownMenuPrimitiveCheckboxItem>
</template>