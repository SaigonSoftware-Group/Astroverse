<script setup lang="ts">
import { CollapsibleRoot as CollapsiblePrimitive } from 'radix-vue';

defineProps<{
  defaultOpen?: boolean;
  open?: boolean;
  disabled?: boolean;
}>();

const emit = defineEmits(['update:open']);
</script>

<template>
  <CollapsiblePrimitive
    :default-open="defaultOpen"
    :open="open"
    :disabled="disabled"
    @update:open="(value) => emit('update:open', value)"
  >
    <slot></slot>
  </CollapsiblePrimitive>
</template>