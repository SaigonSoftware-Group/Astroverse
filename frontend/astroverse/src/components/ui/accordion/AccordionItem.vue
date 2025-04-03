<script setup lang="ts">
import { computed } from 'vue';
import { cn } from '@/lib/utils';
import { AccordionItem } from 'radix-vue';

const props = defineProps<{
  value: string
  disabled?: boolean
  class?: string
}>();

const itemClass = computed(() => cn('border-b', props.class));
</script>

<template>
  <AccordionItem
    :value="value"
    :disabled="disabled"
    :class="itemClass"
  >
    <slot></slot>
  </AccordionItem>
</template>