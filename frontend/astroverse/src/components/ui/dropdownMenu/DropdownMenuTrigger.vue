<!-- <script setup lang="ts">
import { cn } from '@/lib/utils';
import { DropdownMenuTrigger as DropdownMenuPrimitiveTrigger } from 'radix-vue';

defineProps<{
  asChild?: boolean;
  disabled?: boolean;
  class?: string;
}>();
</script>

<template>
  <DropdownMenuPrimitiveTrigger
    :as-child="asChild"
    :disabled="disabled"
    :class="cn('focus:outline-none', $props.class)"
  >
    <slot />
  </DropdownMenuPrimitiveTrigger>
</template> -->

<script setup lang="ts">
import { cn } from '@/lib/utils';
import { DropdownMenuTrigger as DropdownMenuPrimitiveTrigger } from 'radix-vue';

defineProps<{
  asChild?: boolean;
  disabled?: boolean;
  class?: string;
}>();
</script>

<template>
  <DropdownMenuPrimitiveTrigger
    :as-child="asChild"
    :disabled="disabled"
    :class="cn('', $props.class)"
  >
    <slot></slot>
  </DropdownMenuPrimitiveTrigger>
</template>