<script setup lang="ts">
import { computed } from 'vue';
import { ChevronLeft } from 'lucide-vue-next';
import PaginationLink from './PaginationLink.vue'; // Add this import

const props = defineProps<{
  class?: string;
  href?: string;
}>();

const linkClass = computed(() => {
  const baseClasses = 'gap-1 pl-2.5';
  return props.class ? `${baseClasses} ${props.class}` : baseClasses;
});
</script>

<template>
  <PaginationLink
    :href="href"
    size="default"
    :aria-label="'Go to previous page'"
    :class="linkClass"
  >
    <ChevronLeft class="h-4 w-4" />
    <span>Previous</span>
  </PaginationLink>
</template>