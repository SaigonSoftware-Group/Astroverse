<script setup lang="ts">
import { inject } from 'vue';

defineProps<{
  asChild?: boolean;
}>();

const updateDialog = inject('updateDialog', (val: boolean) => {});

const handleClick = () => {
  updateDialog(true);
};
</script>

<template>
  <div @click="handleClick">
    <slot></slot>
  </div>
</template>