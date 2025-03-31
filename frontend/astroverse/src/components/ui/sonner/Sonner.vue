<script setup lang="ts">
import { computed } from 'vue';
import { Toaster as SonnerToaster } from 'sonner-vue';
import { useTheme } from '@/hooks/use-theme'; // You'll need to create or import this hook

// Define props type
interface ToasterProps {
  position?: 'top-left' | 'top-right' | 'bottom-left' | 'bottom-right' | 'top-center' | 'bottom-center';
  hotkey?: string[];
  richColors?: boolean;
  expand?: boolean;
  duration?: number;
  gap?: number;
  visibleToasts?: number;
  closeButton?: boolean;
  toastOptions?: Record<string, any>;
  class?: string;
}

const props = withDefaults(defineProps<ToasterProps>(), {
  position: 'bottom-right',
  hotkey: () => ['F8'],
  richColors: false,
  expand: false,
  duration: 4000,
  gap: 8,
  visibleToasts: 3,
  closeButton: false
});

// Get the current theme - you'll need to implement this hook for your Vue project
const { theme } = useTheme();

// Computed property for toaster options
const toasterOptions = computed(() => ({
  theme: theme.value || 'system',
  className: 'toaster group',
  toastOptions: {
    classNames: {
      toast: 'group toast group-[.toaster]:bg-background group-[.toaster]:text-foreground group-[.toaster]:border-border group-[.toaster]:shadow-lg',
      description: 'group-[.toast]:text-muted-foreground',
      actionButton: 'group-[.toast]:bg-primary group-[.toast]:text-primary-foreground',
      cancelButton: 'group-[.toast]:bg-muted group-[.toast]:text-muted-foreground',
    },
    ...props.toastOptions
  },
  ...props
}));
</script>

<template>
  <SonnerToaster v-bind="toasterOptions" />
</template>