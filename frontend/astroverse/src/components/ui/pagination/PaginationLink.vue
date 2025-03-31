<script setup lang="ts">
import { computed } from 'vue';
import { buttonVariants } from '@/lib/button-variants';

const props = defineProps<{
  href?: string;
  isActive?: boolean;
  size?: string;
  class?: string;
}>();

const emit = defineEmits(['click']);

const linkClass = computed(() => {
  // Get the base button variant classes
  const variant = props.isActive ? 'outline' : 'ghost';
  const size = props.size || 'icon';
  
  // Create the base class string from the button variants
  let classes = 'inline-flex items-center justify-center whitespace-nowrap rounded-md text-sm font-medium ring-offset-background transition-colors focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50';
  
  // Add variant-specific classes
  if (variant === 'outline') {
    classes += ' border border-input bg-background hover:bg-accent hover:text-accent-foreground';
  } else if (variant === 'ghost') {
    classes += ' hover:bg-accent hover:text-accent-foreground';
  }
  
  // Add size-specific classes
  if (size === 'default') {
    classes += ' h-10 px-4 py-2';
  } else if (size === 'sm') {
    classes += ' h-9 rounded-md px-3';
  } else if (size === 'lg') {
    classes += ' h-11 rounded-md px-8';
  } else if (size === 'icon') {
    classes += ' h-10 w-10';
  } else if (size === 'side') {
    classes += ' h-10 px-8 py-2' // Changed from px-30 to px-8 (standard Tailwind class)
  }
  
  // Add any custom classes
  if (props.class) {
    classes += ` ${props.class}`;
  }
  
  return classes;
});

const handleClick = (event: Event) => {
  // If href is not provided, prevent default navigation
  if (!props.href) {
    event.preventDefault();
  }
  emit('click', event);
};

</script>


<template>
  <a
    :aria-current="isActive ? 'page' : undefined"
    :href="href || '#'"
    :class="linkClass"
    @click="handleClick"
  >
    <slot></slot>
  </a>
</template>