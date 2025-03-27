<script setup lang="ts">
import { computed } from 'vue';
import { cn } from '@/lib/utils';
import { AccordionContent as RadixAccordionContent } from 'radix-vue';

const props = defineProps<{
  class?: string
  forceMount?: boolean
}>();

const contentClass = computed(() => cn('pb-4 pt-0', props.class));
</script>

<template>
  <RadixAccordionContent
    :force-mount="forceMount"
    class="overflow-hidden text-sm transition-all data-[state=closed]:animate-accordion-up data-[state=open]:animate-accordion-down"
  >
    <div :class="contentClass">
      <slot></slot>
    </div>
  </RadixAccordionContent>
</template>