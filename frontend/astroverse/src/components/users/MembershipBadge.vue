<script setup lang="ts">
defineProps<{
  type: 'Premium' | 'Basic';
}>();

const getStyles = (type: string) => {
  switch (type) {
    case 'Premium':
      return 'bg-yellow-100 text-yellow-800 border border-yellow-200';
    case 'Basic':
      return 'bg-gray-100 text-gray-700 border border-gray-200';
    default:
      return 'bg-gray-100 text-gray-800 border border-gray-200';
  }
};
</script>

<template>
  <span 
    class="inline-flex items-center rounded-full px-3 py-1 text-xs font-medium"
    :class="getStyles(type)"
  >
    {{ type }}
  </span>
</template>