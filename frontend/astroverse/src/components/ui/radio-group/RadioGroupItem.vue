<script setup lang="ts">
import { inject, computed, ref } from 'vue';
import { cn } from '../../../lib/utils';
import { Circle } from 'lucide-vue-next';

const props = defineProps<{
  value: string;
  id?: string;
  disabled?: boolean;
  required?: boolean;
  class?: string;
}>();

// Get values from parent component
const groupValue = inject('radioGroupValue', ref(''));
const updateGroupValue = inject('radioGroupUpdateValue', (val: string) => {});
const groupDisabled = inject('radioGroupDisabled', false);
const groupName = inject('radioGroupName', '');
const groupRequired = inject('radioGroupRequired', false);

// Determine if this item is selected
const isChecked = computed(() => groupValue.value === props.value);
const isDisabled = computed(() => props.disabled || groupDisabled);

// Handle click events
const handleClick = () => {
  if (!isDisabled.value) {
    updateGroupValue(props.value);
  }
};

const uniqueId = props.id || `radio-${Date.now()}-${Math.floor(Math.random() * 1000)}`;
</script>

<template>
  <div class="flex items-center space-x-2">
    <button
      type="button"
      role="radio"
      :id="uniqueId"
      :aria-checked="isChecked"
      :disabled="isDisabled"
      :data-state="isChecked ? 'checked' : 'unchecked'"
      :data-disabled="isDisabled ? '' : undefined"
      :class="cn(
        'aspect-square h-4 w-4 rounded-full border border-primary text-primary ring-offset-background focus:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50',
        $props.class
      )"
      @click="handleClick"
    >
      <span v-if="isChecked" class="flex items-center justify-center">
        <Circle class="h-2.5 w-2.5 fill-current text-current" />
      </span>
    </button>
    <label 
      :for="uniqueId" 
      :class="{'cursor-pointer': !isDisabled, 'cursor-not-allowed opacity-50': isDisabled}"
    >
      <slot></slot>
    </label>
  </div>
</template>