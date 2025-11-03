<script setup lang="ts">
import { cn } from '../../../lib/utils';
import { Label as LabelPrimitive } from 'radix-vue';

defineProps<{
  class?: string;
  htmlFor?: string;
}>();
</script>

<template>
  <LabelPrimitive
    :for="htmlFor"
    :class="cn('text-sm font-medium leading-none peer-disabled:cursor-not-allowed peer-disabled:opacity-70', $props.class)"
  >
    <slot></slot>
  </LabelPrimitive>
</template>