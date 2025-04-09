<script setup lang="ts">
import { ref, watch, computed } from 'vue';
import { cn } from '../../../lib/utils';

const props = defineProps({
  checked: {
    type: Boolean,
    default: undefined
  },
  defaultChecked: {
    type: Boolean,
    default: false
  },
  disabled: {
    type: Boolean,
    default: false
  },
  required: {
    type: Boolean,
    default: false
  },
  name: {
    type: String,
    default: ''
  },
  class: {
    type: String,
    default: ''
  }
});

const emit = defineEmits(['update:checked']);

// Local state that tracks the checked status
const isChecked = ref(props.checked !== undefined ? props.checked : props.defaultChecked);

// Watch for external changes to the checked prop
watch(() => props.checked, (newVal) => {
  if (newVal !== undefined) {
    isChecked.value = newVal;
  }
});

// Compute classes to avoid long inline expressions
const rootClasses = computed(() => {
  return cn(
    'peer inline-flex h-6 w-11 shrink-0 cursor-pointer items-center rounded-full border-2 border-transparent transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 focus-visible:ring-offset-background disabled:cursor-not-allowed disabled:opacity-50',
    isChecked.value ? 'bg-primary' : 'bg-input',
    props.class
  );
});

const thumbClasses = computed(() => {
  return cn(
    'pointer-events-none block h-5 w-5 rounded-full bg-background shadow-lg ring-0 transition-transform',
    isChecked.value ? 'translate-x-5' : 'translate-x-0'
  );
});

const toggle = () => {
  if (!props.disabled) {
    const newState = !isChecked.value;
    isChecked.value = newState;
    emit('update:checked', newState);
  }
};

// Computed property to ensure aria-checked is always a string value
const ariaChecked = computed(() => isChecked.value ? 'true' : 'false');
</script>

<template>
  <button
    type="button"
    role="switch"
    :aria-checked="ariaChecked"
    :data-state="isChecked ? 'checked' : 'unchecked'"
    :disabled="disabled"
    :class="rootClasses"
    @click="toggle"
  >
    <span
      :data-state="isChecked ? 'checked' : 'unchecked'"
      :class="thumbClasses"
    ></span>
    
    <input
      type="checkbox"
      :name="name"
      :checked="isChecked"
      :required="required"
      :disabled="disabled"
      class="sr-only"
      @change="toggle"
    />
  </button>
</template>