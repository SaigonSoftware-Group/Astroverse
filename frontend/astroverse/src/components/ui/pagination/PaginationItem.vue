<script setup lang="ts">
import { computed } from 'vue';

const props = defineProps<{
  class?: string;
}>();

const itemClass = computed(() => props.class || '');
</script>

<template>
  <li :class="itemClass">
    <slot></slot>
  </li>
</template>