<script setup lang="ts">
defineProps<{
  status: 'completed' | 'in progress' | 'hidden';
  label: string;
}>();

const getStyles = (status: string) => {
  switch (status) {
    case 'completed':
      return 'bg-green-100 text-green-800';
    case 'in progress':
      return 'bg-yellow-100 text-yellow-800';
    case 'hidden':
      return 'bg-gray-100 text-gray-800';
    default:
      return 'bg-gray-100 text-gray-800';
  }
};
</script>

<template>
  <span 
    class="inline-flex items-center rounded-full px-3 py-1 text-xs font-medium"
    :class="getStyles(status)"
  >
    {{ label }}
  </span>
</template>