<script lang="ts">
import { defineComponent, watch } from 'vue';
import { useToast } from '../../../hooks/use-toast';

export default defineComponent({
  name: 'Toaster',
  setup() {
    const { toasts, dismiss } = useToast();
    
    // Add a watcher to log toast changes for debugging
    watch(toasts, (newToasts) => {
      console.log("Toasts updated:", newToasts);
    }, { deep: true });
    
    return {
      toasts,
      dismiss
    };
  }
});
</script>

<template>
  <div class="fixed bottom-0 right-0 z-50 p-4 space-y-4 max-w-md">
    <div 
      v-for="toast in toasts" 
      :key="toast.id"
      class="bg-white dark:bg-gray-800 rounded-lg border shadow-lg p-6"
      :class="{ 
        'border-red-500': toast.variant === 'destructive',
        'border-gray-200 dark:border-gray-700': toast.variant !== 'destructive'
      }"
    >
      <div class="flex justify-between items-center">
        <!-- Updated header font size with text-lg -->
        <h3 class="text-sm font-semibold">{{ toast.title }}</h3>
        <button 
          @click="dismiss(toast.id)" 
          class="text-gray-500 hover:text-gray-700"
        >
          &times;
        </button>
      </div>
      <!-- Updated content font size with text-base -->
      <p v-if="toast.description" class="text-sm opacity-90">{{ toast.description }}</p>
    </div>
  </div>
</template>
