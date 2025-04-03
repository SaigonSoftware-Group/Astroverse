<script setup lang="ts">
import { inject, computed, ref } from 'vue';
import { cn } from '../../../lib/utils';

const props = defineProps<{
  class?: string;
}>();

const isOpen = inject('dialogOpen', ref(false));
const updateDialog = inject('updateDialog', (val: boolean) => {});

const closeDialog = () => {
  updateDialog(false);
};

const handleOverlayClick = (event: MouseEvent) => {
  if (event.target === event.currentTarget) {
    closeDialog();
  }
};

const contentClass = computed(() => cn(
  'fixed left-[50%] top-[50%] z-50 grid w-full max-w-lg translate-x-[-50%] translate-y-[-50%] gap-4 border bg-background p-6 shadow-lg duration-200 sm:rounded-lg',
  props.class
));
</script>

<template>
  <Teleport to="body">
    <Transition name="fade">
      <div v-if="isOpen" class="fixed inset-0 z-50">
        <!-- Overlay -->
        <div 
          class="fixed inset-0 bg-black/80" 
          @click="handleOverlayClick"
        ></div>
        
        <!-- Actual content -->
        <div :class="contentClass">
          <slot></slot>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>