<script setup lang="ts">
import { computed } from 'vue';
import { cn } from '../../../lib/utils';

const props = defineProps<{
  class?: string;
  modelValue?: string;
  disabled?: boolean;
}>();

const emit = defineEmits(['update:modelValue']);

const value = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
});

const textareaClass = computed(() => {
  return cn(
    'flex min-h-[80px] w-full rounded-md border border-input bg-background px-3 py-2 text-sm ring-offset-background placeholder:text-muted-foreground focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50',
    props.class
  );
});
</script>

<template>
  <textarea
    :class="textareaClass"
    :value="value"
    :disabled="disabled"
    @input="$event => emit('update:modelValue', ($event.target as HTMLTextAreaElement).value)"
    v-bind="$attrs"
  />
</template>