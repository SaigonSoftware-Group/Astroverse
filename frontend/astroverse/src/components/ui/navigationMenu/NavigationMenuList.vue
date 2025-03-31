<script setup lang="ts">
import { cn } from '@/lib/utils';
import { NavigationMenuList as NavigationMenuPrimitiveList } from 'radix-vue';

defineProps<{
  class?: string;
}>();
</script>

<template>
  <NavigationMenuPrimitiveList
    :class="cn('group flex flex-1 list-none items-center justify-center space-x-1', $props.class)"
  >
    <slot></slot>
  </NavigationMenuPrimitiveList>
</template>