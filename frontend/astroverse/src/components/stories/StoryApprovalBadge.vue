<script setup lang="ts">
defineProps<{
  status: 'pending' | 'approved' | 'rejected';
  label?: string;
}>();

const getStyles = (status: string) => {
  switch (status) {
    case 'approved':
      return 'bg-green-100 text-green-800 border border-green-200';
    case 'pending':
      return 'bg-yellow-100 text-yellow-800 border border-yellow-200';
    case 'rejected':
      return 'bg-red-100 text-red-800 border border-red-200';
    default:
      return 'bg-gray-100 text-gray-800 border border-gray-200';
  }
};
</script>

<template>
  <span 
    class="inline-flex items-center rounded-full px-3 py-1 text-xs font-medium"
    :class="getStyles(status)"
  >
    {{ label || status }}
  </span>
</template>