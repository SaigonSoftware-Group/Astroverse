<script setup lang="ts">
import { ref, provide, watch } from 'vue';

const props = defineProps<{
  defaultValue?: string;
  modelValue?: string;
}>();

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void;
}>();

// Create a reactive value for the active tab
const activeTab = ref(props.modelValue || props.defaultValue || '');

// Watch for external modelValue changes
watch(() => props.modelValue, (newValue) => {
  if (newValue !== undefined) {
    activeTab.value = newValue;
  }
}, { immediate: true });

// Update the active tab value and emit the change
const updateActiveTab = (value: string) => {
  activeTab.value = value;
  emit('update:modelValue', value);
};

// Provide these values to descendant components
provide('activeTab', activeTab);
provide('updateActiveTab', updateActiveTab);
</script>

<template>
  <div class="tabs">
    <slot />
  </div>
</template>