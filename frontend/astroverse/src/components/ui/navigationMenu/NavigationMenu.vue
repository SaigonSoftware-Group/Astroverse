<script setup lang="ts">
import { cn } from '@/lib/utils';
import { useSlots } from 'vue';
import {
  NavigationMenu as NavigationMenuPrimitive,
  NavigationMenuViewport
} from 'radix-vue';

defineProps<{
  class?: string;
}>();
</script>

<template>
  <NavigationMenuPrimitive 
    :class="cn('relative z-10 flex max-w-max flex-1 items-center justify-center', $props.class)"
  >
    <slot></slot>
    <NavigationMenuViewport />
  </NavigationMenuPrimitive>
</template>