<script setup lang="ts">
import { cn } from '@/lib/utils';
import { NavigationMenuIndicator as NavigationMenuPrimitiveIndicator } from 'radix-vue';

defineProps<{
  class?: string;
}>();
</script>

<template>
  <NavigationMenuPrimitiveIndicator
    :class="cn('top-full z-[1] flex h-1.5 items-end justify-center overflow-hidden data-[state=visible]:animate-in data-[state=hidden]:animate-out data-[state=hidden]:fade-out data-[state=visible]:fade-in', $props.class)"
  >
    <div class="relative top-[60%] h-2 w-2 rotate-45 rounded-tl-sm bg-border shadow-md" />
  </NavigationMenuPrimitiveIndicator>
</template>