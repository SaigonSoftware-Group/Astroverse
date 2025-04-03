<script setup lang="ts">
import { inject, computed, ref } from 'vue';
import { X } from 'lucide-vue-next';
import { cn } from '../../../lib/utils';

const props = defineProps<{
  class?: string;
}>();

const dialogOpen = inject('dialogOpen', ref(false));
const updateDialogState = inject('updateDialogState', (value: boolean) => {});

const dialogState = computed(() => dialogOpen.value ? 'open' : 'closed');

const closeDialog = () => {
  updateDialogState(false);
};

const contentClass = computed(() => cn(
  'fixed left-[50%] top-[50%] z-50 grid w-full max-w-lg translate-x-[-50%] translate-y-[-50%] gap-4 border bg-background p-6 shadow-lg duration-200 data-[state=open]:animate-in data-[state=closed]:animate-out data-[state=closed]:fade-out-0 data-[state=open]:fade-in-0 data-[state=closed]:zoom-out-95 data-[state=open]:zoom-in-95 data-[state=closed]:slide-out-to-left-1/2 data-[state=closed]:slide-out-to-top-[48%] data-[state=open]:slide-in-from-left-1/2 data-[state=open]:slide-in-from-top-[48%] sm:rounded-lg',
  props.class
));

const overlayClass = computed(() => cn(
  'fixed inset-0 z-50 bg-black/80 data-[state=open]:animate-in data-[state=closed]:animate-out data-[state=closed]:fade-out-0 data-[state=open]:fade-in-0'
));
</script>

<template>
  <Teleport to="body">
    <template v-if="dialogOpen">
      <!-- Overlay -->
      <div 
        :class="overlayClass" 
        :data-state="dialogState"
        @click="closeDialog"
      ></div>
      
      <!-- Dialog Content -->
      <div 
        :class="contentClass"
        :data-state="dialogState" 
        role="dialog"
        aria-modal="true"
      >
        <slot />
        <button
          @click="closeDialog"
          class="absolute right-4 top-4 rounded-sm opacity-70 ring-offset-background transition-opacity hover:opacity-100 focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2 disabled:pointer-events-none data-[state=open]:bg-accent data-[state=open]:text-muted-foreground"
        >
          <X class="h-4 w-4" />
          <span class="sr-only">Close</span>
        </button>
      </div>
    </template>
  </Teleport>
</template>

<style>
@import './dialog-animations.css';
</style>