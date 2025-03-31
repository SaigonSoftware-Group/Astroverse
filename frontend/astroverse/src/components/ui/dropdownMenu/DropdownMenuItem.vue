<!-- <script setup lang="ts">
import { cn } from '@/lib/utils';
import { DropdownMenuItem as DropdownMenuPrimitiveItem } from 'radix-vue';

const props = defineProps<{
  class?: string;
  inset?: boolean;
  disabled?: boolean;
  textValue?: string;
  onSelect?: (event: Event) => void;
}>();
</script>

<template>
  <DropdownMenuPrimitiveItem
    :disabled="disabled"
    :text-value="textValue"
    :class="cn(
      'relative flex cursor-default select-none items-center rounded-sm px-2 py-1.5 text-sm outline-none transition-colors focus:bg-accent focus:text-accent-foreground data-[disabled]:pointer-events-none data-[disabled]:opacity-50',
      inset && 'pl-8',
      props.class
    )"
    @select="onSelect"
  >
    <slot />
  </DropdownMenuPrimitiveItem>
</template> -->


<script setup lang="ts">
import { cn } from '@/lib/utils';
import { DropdownMenuItem as DropdownMenuPrimitiveItem } from 'radix-vue';

defineProps<{
  inset?: boolean;
  disabled?: boolean;
  class?: string;
}>();

const emit = defineEmits(['select']);
</script>

<template>
  <DropdownMenuPrimitiveItem
    :disabled="disabled"
    :class="cn('relative flex cursor-default select-none items-center rounded-sm px-2 py-1.5 text-sm outline-none focus:bg-accent focus:text-accent-foreground data-[disabled]:pointer-events-none data-[disabled]:opacity-50', inset && 'pl-8', $props.class)"
    @select="(event) => emit('select', event)"
  >
    <slot></slot>
  </DropdownMenuPrimitiveItem>
</template>