<script setup lang="ts">
import { provide, ref, watch, onMounted } from 'vue';

const props = defineProps({
  modelValue: {
    type: String,
    default: undefined
  },
  defaultValue: {
    type: String,
    default: ''
  },
  disabled: {
    type: Boolean,
    default: false
  }
});

const emit = defineEmits(['update:modelValue']);

// Internal state
const selectedValue = ref(props.modelValue !== undefined ? props.modelValue : props.defaultValue);
const isOpen = ref(false);
const displayTextMap = ref(new Map());
const triggerRef = ref(null);
const itemsRegistered = ref(false);

// Watch for external changes to modelValue
watch(() => props.modelValue, (newVal) => {
  if (newVal !== undefined) {
    selectedValue.value = newVal;
  }
});

// Toggle dropdown
const toggle = () => {
  if (!props.disabled) {
    isOpen.value = !isOpen.value;
  }
};

// Close dropdown
const close = () => {
  isOpen.value = false;
};

// Update value
const updateValue = (value: string, displayText: string) => {
  selectedValue.value = value;
  displayTextMap.value.set(value, displayText);
  emit('update:modelValue', value);
  close();
};

// Register an item's display text
const registerItem = (value: string, displayText: string) => {
  displayTextMap.value.set(value, displayText);
  
  // If this is the currently selected value, emit an update to ensure it refreshes
  if (value === selectedValue.value) {
    // We need this setTimeout to ensure Vue's reactivity has a chance to update
    setTimeout(() => {
      emit('update:modelValue', value);
    }, 0);
  }
};

// Get display text for a value
const getDisplayText = (value: string) => {
  return displayTextMap.value.get(value) || value;
};

// Signal that all items are registered
const completeRegistration = () => {
  itemsRegistered.value = true;
};

// Provide values to child components
provide('selectValue', selectedValue);
provide('selectIsOpen', isOpen);
provide('selectToggle', toggle);
provide('selectClose', close);
provide('selectUpdateValue', updateValue);
provide('selectRegisterItem', registerItem);
provide('selectCompleteRegistration', completeRegistration);
provide('selectDisplayText', getDisplayText);
provide('selectItemsRegistered', itemsRegistered);
provide('selectDisabled', props.disabled);
provide('selectTriggerRef', triggerRef);
</script>

<template>
  <div class="relative w-full">
    <slot></slot>
  </div>
</template>