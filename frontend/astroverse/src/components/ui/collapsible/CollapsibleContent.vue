<script setup lang="ts">
import { CollapsibleContent as CollapsiblePrimitiveContent } from 'radix-vue';
import { cn } from '../../../lib/utils';

defineProps<{
  class?: string;
  forceMount?: boolean;
}>();
</script>

<template>
  <CollapsiblePrimitiveContent
    :force-mount="forceMount"
    :class="cn('overflow-hidden data-[state=open]:animate-collapsible-down data-[state=closed]:animate-collapsible-up', $props.class)"
  >
    <slot></slot>
  </CollapsiblePrimitiveContent>
</template>