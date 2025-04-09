<script setup lang="ts">
import { ref, provide, watch } from 'vue';

const props = defineProps<{
  open?: boolean;
  defaultOpen?: boolean;
}>();

const emit = defineEmits(['update:open']);

// For v-model binding
const dialogOpen = ref(props.open !== undefined ? props.open : props.defaultOpen || false);

// Watch for external changes
watch(() => props.open, (newValue) => {
  if (newValue !== undefined) {
    dialogOpen.value = newValue;
  }
}, { immediate: true });

// Method to update dialog state
const updateDialogState = (value: boolean) => {
  dialogOpen.value = value;
  emit('update:open', value);
};

// Provide dialog state to child components
provide('dialogOpen', dialogOpen);
provide('updateDialogState', updateDialogState);
</script>

<template>
  <slot />
</template>