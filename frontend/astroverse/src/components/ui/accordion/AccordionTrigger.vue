<script setup lang="ts">
import { computed } from 'vue';
import { ChevronDown } from 'lucide-vue-next';
import { cn } from '@/lib/utils';
import { AccordionHeader, AccordionTrigger as RadixAccordionTrigger } from 'radix-vue';

const props = defineProps<{
  class?: string
  disabled?: boolean
}>();

const triggerClass = computed(() => cn(
  'flex flex-1 items-center justify-between py-4 font-medium transition-all hover:underline [&[data-state=open]>svg]:rotate-180',
  props.class
));
</script>

<template>
  <AccordionHeader class="flex">
    <RadixAccordionTrigger
      :class="triggerClass"
      :disabled="disabled"
    >
      <slot></slot>
      <ChevronDown class="h-4 w-4 shrink-0 transition-transform duration-200" />
    </RadixAccordionTrigger>
  </AccordionHeader>
</template>