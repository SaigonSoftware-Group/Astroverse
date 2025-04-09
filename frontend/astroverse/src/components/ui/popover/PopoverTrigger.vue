<script setup lang="ts">
import { PopoverTrigger as PopoverPrimitiveTrigger } from 'radix-vue';

defineProps<{
  asChild?: boolean;
}>();
</script>

<template>
  <PopoverPrimitiveTrigger :as-child="asChild">
    <slot></slot>
  </PopoverPrimitiveTrigger>
</template>