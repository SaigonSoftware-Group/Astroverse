<script setup lang="ts">
import { computed } from 'vue';
import { cn } from '../../../lib/utils';
import { Separator as SeparatorPrimitive } from 'radix-vue';

interface SeparatorProps {
  orientation?: 'horizontal' | 'vertical';
  decorative?: boolean;
  class?: string;
}

const props = withDefaults(defineProps<SeparatorProps>(), {
  orientation: 'horizontal',
  decorative: true,
  class: ''
});

const separatorClass = computed(() => {
  return cn(
    "shrink-0 bg-border",
    props.orientation === "horizontal" ? "h-[1px] w-full" : "h-full w-[1px]",
    props.class
  );
});
</script>

<template>
  <SeparatorPrimitive
    :decorative="decorative"
    :orientation="orientation"
    :class="separatorClass"
  >
    <slot></slot>
  </SeparatorPrimitive>
</template>