<!-- <script setup lang="ts">
import { DropdownMenu as DropdownMenuPrimitive } from 'radix-vue';

defineProps<{
  open?: boolean;
  defaultOpen?: boolean;
  dir?: 'ltr' | 'rtl';
  modal?: boolean;
}>();

const emit = defineEmits(['update:open']);
</script>

<template>
  <DropdownMenuPrimitive
    :open="open"
    :default-open="defaultOpen"
    :dir="dir"
    :modal="modal"
    @update:open="emit('update:open', $event)"
  >
    <slot />
  </DropdownMenuPrimitive>
</template> -->

<script setup lang="ts">
import { DropdownMenu as DropdownMenuPrimitive } from 'radix-vue';

defineProps<{
  modal?: boolean;
}>();
</script>

<template>
  <DropdownMenuPrimitive :modal="modal">
    <slot></slot>
  </DropdownMenuPrimitive>
</template>