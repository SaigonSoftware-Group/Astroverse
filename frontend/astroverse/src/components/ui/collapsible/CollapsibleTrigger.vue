<script setup lang="ts">
import { CollapsibleTrigger as CollapsiblePrimitiveTrigger } from 'radix-vue';

defineProps<{
  asChild?: boolean;
}>();
</script>

<template>
  <CollapsiblePrimitiveTrigger :as-child="asChild">
    <slot></slot>
  </CollapsiblePrimitiveTrigger>
</template>