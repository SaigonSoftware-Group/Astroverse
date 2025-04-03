<script setup lang="ts">
import { inject, computed, ref, watch, onMounted, nextTick } from 'vue';
import { cn } from '../../../lib/utils';
import { Check } from 'lucide-vue-next';

const props = defineProps({
  value: {
    type: String,
    required: true
  },
  disabled: {
    type: Boolean,
    default: false
  },
  class: {
    type: String,
    default: ''
  }
});

// Inject individual values
const selectedValue = inject('selectValue', ref(''));
const updateValue = inject('selectUpdateValue', (val: string, text: string) => {});
const registerItem = inject('selectRegisterItem', (val: string, text: string) => {});
const shouldRegisterItems = inject('shouldRegisterItems', ref(true));

const isSelected = computed(() => selectedValue.value === props.value);

// Reference to the slot element to get its text content
const slotRef = ref<HTMLElement | null>(null);

// Get the display text from the slot
const getDisplayText = () => {
  if (slotRef.value) {
    return slotRef.value.textContent?.trim() || props.value;
  }
  return props.value;
};

const handleSelect = () => {
  if (!props.disabled) {
    updateValue(props.value, getDisplayText());
  }
};

// Register when mounted and whenever shouldRegisterItems changes
onMounted(() => {
  // Register immediately
  nextTick(() => {
    if (slotRef.value) {
      registerItem(props.value, getDisplayText());
    }
  });
});

// Watch for registration signal
watch(shouldRegisterItems, (newVal) => {
  if (newVal && slotRef.value) {
    registerItem(props.value, getDisplayText());
  }
});
</script>

<template>
  <div
    role="option"
    :aria-selected="isSelected"
    :data-state="isSelected ? 'checked' : 'unchecked'"
    :data-disabled="disabled || undefined"
    :class="cn(
      'relative flex w-full cursor-default select-none items-center rounded-sm py-1.5 pl-8 pr-2 text-sm outline-none focus:bg-accent focus:text-accent-foreground data-[disabled]:pointer-events-none data-[disabled]:opacity-50',
      isSelected ? 'bg-accent text-accent-foreground' : '',
      props.class
    )"
    tabindex="0"
    @click="handleSelect"
    @keydown.enter.prevent="handleSelect"
    @keydown.space.prevent="handleSelect"
  >
    <span class="absolute left-2 flex h-3.5 w-3.5 items-center justify-center">
      <Check v-if="isSelected" class="h-4 w-4" />
    </span>
    <div ref="slotRef">
      <slot></slot>
    </div>
  </div>
</template>