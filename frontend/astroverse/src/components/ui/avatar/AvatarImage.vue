<script setup lang="ts">
import { cn } from '../../../lib/utils';
import { AvatarImage as AvatarPrimitiveImage } from 'radix-vue';

defineProps<{
  src?: string;
  alt?: string;
  class?: string;
}>();
</script>

<template>
  <AvatarPrimitiveImage
    :src="src"
    :alt="alt"
    :class="cn('aspect-square h-full w-full', $props.class)"
  />
</template>