<script setup lang="ts">
import { cn } from '@/lib/utils';
import { DropdownMenuSeparator as DropdownMenuPrimitiveSeparator } from 'radix-vue';

defineProps<{
  class?: string;
}>();
</script>

<template>
  <DropdownMenuPrimitiveSeparator
    :class="cn('-mx-1 my-1 h-px bg-muted', $props.class)"
  />
</template>