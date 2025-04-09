<script setup lang="ts">
import { inject, ref } from 'vue';

// Get dialog state from parent component
const dialogOpen = inject('dialogOpen', ref(false));
const updateDialogState = inject('updateDialogState', (value: boolean) => {});

const handleClick = () => {
  updateDialogState(true);
};
</script>

<template>
  <div @click="handleClick">
    <slot />
  </div>
</template>