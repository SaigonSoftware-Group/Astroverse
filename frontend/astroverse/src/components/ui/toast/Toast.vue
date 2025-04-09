<script setup lang="ts">
import { computed, ref } from 'vue';
import { cva } from 'class-variance-authority';
import { cn } from '../../../lib/utils';

export interface ToastProps {
  variant?: 'default' | 'destructive';
  class?: string;
  open?: boolean;
}

const props = defineProps<ToastProps>();
const emit = defineEmits(['update:open']);

const toastVariants = cva(
  "group pointer-events-auto relative flex w-full items-center justify-between space-x-4 overflow-hidden rounded-md border p-6 pr-8 shadow-lg transition-all data-[state=open]:animate-in data-[state=closed]:animate-out data-[state=closed]:fade-out-80 data-[state=closed]:slide-out-to-right-full data-[state=open]:slide-in-from-top-full data-[state=open]:sm:slide-in-from-bottom-full",
  {
    variants: {
      variant: {
        default: "border bg-background text-foreground",
        destructive:
          "destructive group border-destructive bg-destructive text-destructive-foreground",
      },
    },
    defaultVariants: {
      variant: "default",
    },
  }
);

// State to control animation and visibility
const isVisible = ref(props.open ?? true);
const isAnimating = ref(false);
const state = computed(() => isVisible.value ? 'open' : 'closed');

// Classes with variants
const toastClass = computed(() => {
  return cn(
    toastVariants({ variant: props.variant }),
    props.class
  );
});
</script>

<template>
  <div 
    v-if="isVisible || isAnimating"
    role="alert" 
    aria-live="polite"
    :class="toastClass"
    :data-state="state"
    @animationend="isAnimating = false"
  >
    <slot></slot>
  </div>
</template>

<style>
@keyframes slideInFromTop {
  from { transform: translateY(-100%); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

@keyframes slideInFromBottom {
  from { transform: translateY(100%); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}

@keyframes slideOutToRight {
  from { transform: translateX(0); opacity: 1; }
  to { transform: translateX(100%); opacity: 0; }
}

@keyframes fadeOut {
  from { opacity: 1; }
  to { opacity: 0.2; }
}

[data-state='open'] {
  animation: slideInFromTop 0.3s ease-out forwards;
}

@media (min-width: 640px) {
  [data-state='open'] {
    animation: slideInFromBottom 0.3s ease-out forwards;
  }
}

[data-state='closed'] {
  animation: slideOutToRight 0.3s ease-out forwards, fadeOut 0.2s ease-out forwards;
}
</style>