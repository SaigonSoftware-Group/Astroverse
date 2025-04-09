<script setup lang="ts">
import { inject, ref } from 'vue';

const dialogOpen = inject('dialogOpen', ref(false));
const updateDialogState = inject('updateDialogState', (value: boolean) => {});

const props = defineProps<{
  asChild?: boolean;
}>();

const handleClick = () => {
  updateDialogState(false);
};
</script>

<template>
  <div v-if="asChild" @click="handleClick">
    <slot />
  </div>
  <button v-else @click="handleClick">
    <slot />
  </button>
</template>