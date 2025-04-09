<script setup>
import { ref, onMounted, onUnmounted } from 'vue';
import { Toaster as Sonner } from 'sonner';

const theme = ref('system');

// Attempt to mimic next-themes' useTheme behavior
// This is a simplified implementation and might not cover all edge cases.
const handleThemeChange = (newTheme) => {
  theme.value = newTheme;
};

// Check for theme changes from localStorage or system preference on mount
onMounted(() => {
  const storedTheme = localStorage.getItem('theme');
  if (storedTheme) {
    handleThemeChange(storedTheme);
  } else if (window.matchMedia('(prefers-color-scheme: dark)').matches) {
    handleThemeChange('dark');
  } else {
    handleThemeChange('light');
  }

  // Listen for changes in system preference
  const mediaQuery = window.matchMedia('(prefers-color-scheme: dark)');
  const handleSystemThemeChange = (event) => {
    if (theme.value === 'system') {
      handleThemeChange(event.matches ? 'dark' : 'light');
    }
  };
  mediaQuery.addEventListener('change', handleSystemThemeChange);

  // Cleanup listener on unmount
  onUnmounted(() => {
    mediaQuery.removeEventListener('change', handleSystemThemeChange);
  });
});

const props = defineProps({
  // You can add any props that the original React component might have accepted
});
</script>

<template>
  <Sonner
    :theme="theme"
    class="toaster group"
    :toastOptions="{
      classNames: {
        toast:
          'group toast group-[.toaster]:bg-background group-[.toaster]:text-foreground group-[.toaster]:border-border group-[.toaster]:shadow-lg',
        description: 'group-[.toast]:text-muted-foreground',
        actionButton:
          'group-[.toast]:bg-primary group-[.toast]:text-primary-foreground',
        cancelButton:
          'group-[.toast]:bg-muted group-[.toast]:text-muted-foreground',
      },
    }"
    v-bind="$attrs"
  />
</template>

<style scoped>
/* You might need global styles or a theme provider to define the actual theme colors */
</style>

<!-- <script setup lang="ts">
import { computed } from 'vue';
import { Toaster as SonnerToaster } from 'sonner-vue';
import { useTheme } from '../../../hooks/use-theme'; // You'll need to create or import this hook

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
</template> -->