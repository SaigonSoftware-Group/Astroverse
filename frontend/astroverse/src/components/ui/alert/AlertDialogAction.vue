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
    :class="cn('inline-flex items-center justify-center px-4 py-2 text-sm font-medium text-white bg-primary rounded-md hover:bg-primary-dark focus:outline-none focus-visible:ring-2 focus-visible:ring-offset-2 focus-visible:ring-primary', props.class)"
    @click="handleClick"
  >
    <slot></slot>
  </button>
</template>