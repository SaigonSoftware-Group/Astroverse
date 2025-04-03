<script setup lang="ts">
import { ref, provide, watch } from 'vue';

const props = defineProps<{
  open?: boolean;
  defaultOpen?: boolean;
}>();

const emit = defineEmits(['update:open']);

// For v-model binding
const isOpen = ref(props.open || props.defaultOpen || false);

// Watch for external changes
watch(() => props.open, (newValue) => {
  if (newValue !== undefined) {
    isOpen.value = newValue;
  }
}, { immediate: true });

// Update method to control dialog state
const updateOpen = (value: boolean) => {
  isOpen.value = value;
  emit('update:open', value);
};

// Provide these values to child components
provide('dialogOpen', isOpen);
provide('updateDialog', updateOpen);
</script>

<template>
  <div>
    <slot></slot>
  </div>
</template>