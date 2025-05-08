<script setup lang="ts">
import { computed } from 'vue';
import { cn } from '@/lib/utils';
import { Check } from 'lucide-vue-next';
import { Checkbox as CheckboxPrimitive } from 'radix-vue';

const props = defineProps<{
  checked?: boolean;
  defaultChecked?: boolean;
  required?: boolean;
  name?: string;
  value?: string;
  disabled?: boolean;
  class?: string;
}>();

const emit = defineEmits(['update:checked']);

const checkboxClass = computed(() => {
  return cn(
    'peer h-4 w-4 shrink-0 rounded-sm border border-primary ring-offset-background focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50 data-[state=checked]:bg-primary data-[state=checked]:text-primary-foreground',
    props.class
  );
});
</script>

<template>
  <CheckboxPrimitive
    :checked="checked"
    :default-checked="defaultChecked"
    :required="required"
    :name="name"
    :value="value"
    :disabled="disabled"
    :class="checkboxClass"
    @update:checked="emit('update:checked', $event)"
  >
    <CheckboxPrimitive.Indicator class="flex items-center justify-center text-current">
      <Check class="h-4 w-4" />
    </CheckboxPrimitive.Indicator>
  </CheckboxPrimitive>
</template>