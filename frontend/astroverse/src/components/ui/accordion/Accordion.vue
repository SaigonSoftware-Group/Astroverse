<script setup lang="ts">
import { ref, computed, useSlots } from 'vue';
import { ChevronDown } from 'lucide-vue-next';
import { cn } from '@/lib/utils';
import {
  Accordion as AccordionRoot,
  AccordionItem,
  AccordionHeader,
  AccordionTrigger,
  AccordionContent
} from 'radix-vue';

// Props for AccordionRoot
const rootProps = defineProps<{
  type?: 'single' | 'multiple'
  collapsible?: boolean
  defaultValue?: string | string[]
  value?: string | string[]
  class?: string
}>();

const emit = defineEmits(['valueChange']);

// Provide collapsible if type is single but not explicitly set
const accordionType = computed(() => rootProps.type || 'single');
const accordionCollapsible = computed(() => 
  rootProps.collapsible !== undefined ? 
  rootProps.collapsible : 
  accordionType.value === 'single'
);

// For forwarding classes
const slots = useSlots();
</script>

<template>
  <AccordionRoot
    :type="accordionType"
    :collapsible="accordionCollapsible"
    :defaultValue="defaultValue"
    :value="value"
    :class="rootProps.class"
    @valueChange="(val) => emit('valueChange', val)"
  >
    <slot></slot>
  </AccordionRoot>
</template>