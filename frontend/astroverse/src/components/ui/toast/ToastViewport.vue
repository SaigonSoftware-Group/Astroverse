<script lang="ts">
import { defineComponent, computed } from 'vue';
import { cn } from '../../../lib/utils';

interface ToastViewportProps {
  class?: string;
}

export default defineComponent({
  name: 'ToastViewport',
  props: {
    class: {
      type: String,
      default: ''
    }
  },
  setup(props: ToastViewportProps) {
    const className = computed(() => {
      return cn(
        'fixed top-0 z-[100] flex max-h-screen w-full flex-col-reverse p-4 sm:bottom-0 sm:right-0 sm:top-auto sm:flex-col md:max-w-[420px]',
        props.class
      );
    });

    return {
      className
    };
  }
});
</script>

<template>
  <section 
    :class="className"
    aria-label="Notifications"
  >
    <slot></slot>
  </section>
</template>


<!-- <script setup lang="ts">
import { cn } from '@/lib/utils';

defineProps<{
  class?: string;
}>();
</script>

<template>
  <section 
    :class="cn('fixed top-0 z-[100] flex max-h-screen w-full flex-col-reverse p-4 sm:bottom-0 sm:right-0 sm:top-auto sm:flex-col md:max-w-[420px]', $props.class)"
    aria-label="Notifications"
  >
    <slot></slot>
  </section>
</template> -->