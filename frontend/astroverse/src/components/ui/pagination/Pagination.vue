<script setup lang="ts">
import { computed } from 'vue';

const props = defineProps<{
  class?: string;
}>();

const navClass = computed(() => {
  const baseClasses = 'mx-auto flex w-full justify-center';
  return props.class ? `${baseClasses} ${props.class}` : baseClasses;
});
</script>

<template>
  <nav
    role="navigation"
    aria-label="pagination"
    :class="navClass"
  >
    <slot></slot>
  </nav>
</template>