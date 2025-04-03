<script setup lang="ts">
import { cn } from '@/lib/utils';
import { AvatarFallback as AvatarPrimitiveFallback } from 'radix-vue';

defineProps<{
  class?: string;
  delayMs?: number;
}>();
</script>

<template>
  <AvatarPrimitiveFallback 
    :delay-ms="delayMs"
    :class="cn('flex h-full w-full items-center justify-center rounded-full bg-muted', $props.class)"
  >
    <slot></slot>
  </AvatarPrimitiveFallback>
</template>