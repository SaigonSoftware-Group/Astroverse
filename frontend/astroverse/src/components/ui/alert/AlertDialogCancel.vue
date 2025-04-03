<script setup lang="ts">
import { inject } from 'vue';
import { cn } from '../../../lib/utils';

const props = defineProps<{
  class?: string;
}>();

const updateDialog = inject('updateDialog', (val: boolean) => {});

const handleClick = () => {
  updateDialog(false);
};
</script>

<template>
  <button 
    :class="cn('inline-flex items-center justify-center px-4 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-md hover:bg-gray-50 focus:outline-none focus-visible:ring-2 focus-visible:ring-offset-2 focus-visible:ring-gray-500 mt-2 sm:mt-0', props.class)"
    @click="handleClick"
  >
    <slot></slot>
  </button>
</template>