<script setup lang="ts">
import { computed } from 'vue';
import { ChevronRight } from 'lucide-vue-next';
import PaginationLink from './PaginationLink.vue'; // Add this import

const props = defineProps<{
  class?: string;
  href?: string;
}>();

const linkClass = computed(() => {
  const baseClasses = 'gap-1 pr-2.5';
  return props.class ? `${baseClasses} ${props.class}` : baseClasses;
});
</script>

<template>
  <PaginationLink
    :href="href"
    size="default"
    :aria-label="'Go to next page'"
    :class="linkClass"
  >
    <span>Next</span>
    <ChevronRight class="h-4 w-4" />
  </PaginationLink>
</template>