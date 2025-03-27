<script setup lang="ts">
import { inject, computed, ref } from 'vue';
import { cn } from '../../../lib/utils';
import { ChevronDown } from 'lucide-vue-next';

const props = defineProps({
  class: {
    type: String,
    default: ''
  },
  disabled: {
    type: Boolean,
    default: false
  }
});

// Inject individual values
const isOpen = inject('selectIsOpen', ref(false));
const toggle = inject('selectToggle', () => {});
const selectDisabled = inject('selectDisabled', false);
const triggerRef = inject('selectTriggerRef', ref(null));

const buttonClass = computed(() => {
  return cn(
    "flex h-10 w-full items-center justify-between rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background placeholder:text-muted-foreground focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50 [&>span]:line-clamp-1",
    props.class
  );
});

// Combine disabled states
const isDisabled = computed(() => props.disabled || selectDisabled);

// Explicitly defined click handler for debugging
const handleClick = () => {
  console.log('Trigger clicked');
  toggle();
};
</script>

<template>
  <button 
    type="button"
    ref="triggerRef"
    :class="buttonClass"
    :disabled="isDisabled"
    @click.prevent="handleClick"
    aria-haspopup="listbox"
    :aria-expanded="isOpen"
  >
    <slot></slot>
    <ChevronDown class="h-4 w-4 opacity-50" />
  </button>
</template>