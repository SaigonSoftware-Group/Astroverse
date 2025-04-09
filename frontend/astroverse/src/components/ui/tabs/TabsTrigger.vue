<script setup lang="ts">
import { computed, inject, ref } from 'vue'; // Added ref import

// Define the props properly
const props = defineProps({
  value: {
    type: String,
    required: true
  },
  class: {
    type: String,
    default: ''
  },
  disabled: {
    type: Boolean,
    default: false
  }
});

// Inject values from parent
const activeTab = inject('activeTab', ref(''));
const updateActiveTab = inject('updateActiveTab', () => {});

// Compute whether this tab is the active one
const isActive = computed(() => activeTab.value === props.value);

// Handle click event
const handleClick = () => {
  if (!props.disabled) {
    updateActiveTab(props.value);
  }
};

// Create class binding without using cn function
const buttonClass = computed(() => {
  let classes = 'inline-flex items-center justify-center whitespace-nowrap rounded-sm px-3 py-1.5 text-sm font-medium transition-all focus-visible:outline-none focus-visible:ring-2 disabled:pointer-events-none disabled:opacity-50';
  
  // Add active/inactive state classes
  if (isActive.value) {
    classes += ' bg-background text-foreground shadow-sm';
  } else {
    classes += ' text-muted-foreground hover:text-foreground';
  }
  
  // Add custom class if provided
  if (props.class) {
    classes += ' ' + props.class;
  }
  
  return classes;
});
</script>

<template>
  <button
    type="button"
    role="tab"
    :disabled="disabled"
    :data-state="isActive ? 'active' : 'inactive'"
    :class="buttonClass"
    @click="handleClick"
  >
    <slot />
  </button>
</template>