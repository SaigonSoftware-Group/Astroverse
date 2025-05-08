<script setup lang="ts">
defineProps<{
  type: boolean;
}>();

const getStyles = (type: boolean) => {
  return type
    ? 'bg-yellow-100 text-yellow-800 border border-yellow-200'
    : 'bg-blue-100 text-gray-700 border border-gray-200';
};

const getLabel = (type: boolean) => {
  return type ? 'Premium' : 'Basic';
};
</script>

<template>
  <span 
    class="inline-flex items-center rounded-full px-3 py-1 text-xs font-medium"
    :class="getStyles(type)"
  >
    {{ getLabel(type) }}
  </span>
</template>