<script setup lang="ts">
import { cn } from '@/lib/utils';
import { Avatar as AvatarPrimitive } from 'radix-vue';

defineProps<{
  class?: string;
}>();
</script>

<template>
  <AvatarPrimitive :class="cn('relative flex h-10 w-10 shrink-0 overflow-hidden rounded-full', $props.class)">
    <slot></slot>
  </AvatarPrimitive>
</template>