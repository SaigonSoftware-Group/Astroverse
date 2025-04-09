<script setup lang="ts">
import { ref, provide, watch } from 'vue';
import { cn } from '../../../lib/utils';

const props = defineProps<{
  modelValue?: string;
  value?: string;
  defaultValue?: string;
  class?: string;
  disabled?: boolean;
  required?: boolean;
  name?: string;
}>();

const emit = defineEmits(['update:modelValue', 'update:value']);

// Create internal reactive state
const selectedValue = ref(props.modelValue || props.value || props.defaultValue || '');

// Watch for external changes
watch(() => props.modelValue || props.value, (newValue) => {
  if (newValue !== undefined) {
    selectedValue.value = newValue;
  }
}, { immediate: true });

// Method to update the selected value
const updateValue = (value: string) => {
  if (props.disabled) return;
  
  selectedValue.value = value;
  emit('update:modelValue', value);
  emit('update:value', value);
};

// Provide these values to child components
provide('radioGroupValue', selectedValue);
provide('radioGroupUpdateValue', updateValue);
provide('radioGroupDisabled', props.disabled);
provide('radioGroupName', props.name);
provide('radioGroupRequired', props.required);
</script>

<template>
  <div
    role="radiogroup"
    :aria-required="required"
    :class="cn('grid gap-2', $props.class)"
  >
    <slot></slot>
  </div>
</template>