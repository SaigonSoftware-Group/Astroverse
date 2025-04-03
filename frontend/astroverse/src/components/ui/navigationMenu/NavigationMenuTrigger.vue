<script setup lang="ts">
import { cn } from '@/lib/utils';
import { computed } from 'vue';
import { ChevronDown } from 'lucide-vue-next';
import { NavigationMenuTrigger as NavigationMenuPrimitiveTrigger } from 'radix-vue';

// Using a function for the style to match React's approach
const navigationMenuTriggerStyle = () => 
  "group inline-flex h-10 w-max items-center justify-center rounded-md bg-background px-4 py-2 text-sm font-medium transition-colors hover:bg-accent hover:text-accent-foreground focus:bg-accent focus:text-accent-foreground focus:outline-none disabled:pointer-events-none disabled:opacity-50 data-[active]:bg-accent/50 data-[state=open]:bg-accent/50";

defineProps<{
  class?: string;
}>();
</script>

<template>
  <NavigationMenuPrimitiveTrigger
    :class="cn(navigationMenuTriggerStyle(), 'group', $props.class)"
  >
    <slot></slot>
    <ChevronDown
      class="relative top-[1px] ml-1 h-3 w-3 transition duration-200 group-data-[state=open]:rotate-180"
      aria-hidden="true"
    />
  </NavigationMenuPrimitiveTrigger>
</template>