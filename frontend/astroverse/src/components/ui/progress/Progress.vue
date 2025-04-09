<script setup lang="ts">
import { computed } from 'vue';
import { cn } from '../../../lib/utils';
import { ProgressRoot, ProgressIndicator } from 'radix-vue';

const props = defineProps<{
  value?: number;
  max?: number;
  class?: string;
}>();

// Compute transform style based on value, similar to the React implementation
const progressStyle = computed(() => {
  return {
    transform: `translateX(-${100 - (props.value || 0)}%)`,
    // Move transition properties to inline styles to avoid Tailwind parsing issues
    transitionDuration: '660ms',
    transitionTimingFunction: 'cubic-bezier(0.65, 0, 0.35, 1)'
  };
});
</script>

<template>
  <ProgressRoot
    :value="value"
    :max="max"
    :class="cn('relative h-4 w-full overflow-hidden rounded-full bg-secondary', $props.class)"
  >
    <ProgressIndicator
      class="h-full w-full flex-1 bg-primary transition-all"
      :style="progressStyle"
    />
  </ProgressRoot>
</template>

<!-- <script setup lang="ts">
import { computed } from 'vue';
import { cn } from '../../../lib/utils';
import { ProgressRoot, ProgressIndicator } from 'radix-vue';

const props = defineProps<{
  value?: number;
  max?: number;
  class?: string;
}>();

// Compute transform style based on value, similar to the React implementation
const progressStyle = computed(() => {
  return {
    transform: `translateX(-${100 - (props.value || 0)}%)`
  };
});
</script>

<template>
  <ProgressRoot
    :value="value"
    :max="max"
    :class="cn('relative h-4 w-full overflow-hidden rounded-full bg-secondary', $props.class)"
  >
    <ProgressIndicator
      class="h-full w-full flex-1 bg-primary transition-all duration-[660ms] ease-[cubic-bezier(0.65,0,0.35,1)]"
      :style="progressStyle"
    />
  </ProgressRoot>
</template>
 -->
