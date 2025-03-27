<script setup lang="ts">
defineProps<{
  status: 'processed' | 'pending';
  label: string;
}>();
</script>

<template>
  <span 
    class="inline-flex items-center rounded-full px-3 py-1 text-xs font-medium"
    :class="{
      'bg-green-500 hover:bg-green-600': status === 'processed', 
      'bg-yellow-100 text-yellow-800': status === 'pending'
    }"
  >
    {{ label }}
  </span>
</template>

<!-- bg-green-100 text-green-800 -->