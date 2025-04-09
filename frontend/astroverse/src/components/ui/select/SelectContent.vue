<script setup lang="ts">
import { inject, computed, ref, onMounted, onBeforeUnmount, provide, nextTick } from 'vue';
import { cn } from '../../../lib/utils';
import { ChevronUp, ChevronDown } from 'lucide-vue-next';

const props = defineProps({
  class: {
    type: String,
    default: ''
  },
  position: {
    type: String,
    default: 'popper'
  }
});

// Inject values from parent
const isOpen = inject('selectIsOpen', ref(false));
const close = inject('selectClose', () => {});
const triggerRef = inject('selectTriggerRef', ref(null));
const contentRef = ref(null);
const completeRegistration = inject('selectCompleteRegistration', () => {});

// Signal for items to register themselves
const shouldRegister = ref(true);
provide('shouldRegisterItems', shouldRegister);

const contentClass = computed(() => {
  return cn(
    "relative z-50 max-h-96 min-w-[8rem] overflow-hidden rounded-md border bg-popover text-popover-foreground shadow-md",
    // other classes...
    props.class
  );
});

const viewportClass = computed(() => {
  return cn(
    "p-1",
    props.position === "popper" &&
      "h-[var(--radix-select-trigger-height)] w-full min-w-[var(--radix-select-trigger-width)]"
  );
});

// Handle clicks outside
const handleClickOutside = (event) => {
  if (
    isOpen.value && 
    contentRef.value && 
    !contentRef.value.contains(event.target) && 
    triggerRef.value && 
    !triggerRef.value.contains(event.target)
  ) {
    close();
  }
};

onMounted(() => {
  document.addEventListener('mousedown', handleClickOutside);
  
  // Force items to register when content mounts
  nextTick(() => {
    shouldRegister.value = true;
    
    // Tell parent that registration is complete
    setTimeout(() => {
      completeRegistration();
    }, 50);
  });
});

onBeforeUnmount(() => {
  document.removeEventListener('mousedown', handleClickOutside);
});
</script>

<template>
  <div 
    v-if="isOpen" 
    ref="contentRef"
    :class="contentClass"
    style="position: absolute; top: 100%; width: 100%; margin-top: 8px; z-index: 50;"
  >
    <!-- Scroll Up Button
    <div class="flex cursor-default items-center justify-center py-1">
      <ChevronUp class="h-4 w-4" />
    </div> -->

    <!-- Content -->
    <div :class="viewportClass" role="listbox">
      <slot></slot>
    </div>

    <!-- Scroll Down Button
    <div class="flex cursor-default items-center justify-center py-1">
      <ChevronDown class="h-4 w-4" />
    </div> -->
  </div>
  <!-- Hidden container to ensure items are mounted for registration -->
  <div v-else style="display: none;">
    <slot></slot>
  </div>
</template>