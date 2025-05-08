<script setup lang="ts">
defineProps({
  class: {
    type: String,
    default: ''
  }
});
</script>

<template>
  <div role="group" :class="$props.class">
    <slot></slot>
  </div>
</template>