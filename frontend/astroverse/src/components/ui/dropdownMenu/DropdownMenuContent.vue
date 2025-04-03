<!-- <script setup lang="ts">
import { cn } from '@/lib/utils';
import { 
  DropdownMenuPortal,
  DropdownMenuContent as DropdownMenuPrimitiveContent 
} from 'radix-vue';

const props = defineProps<{
  class?: string;
  sideOffset?: number;
  alignOffset?: number;
  avoidCollisions?: boolean;
  collisionBoundary?: Element | null | Array<Element>;
  collisionPadding?: number;
  sticky?: 'partial' | 'always';
  hideWhenDetached?: boolean;
  updatePositionStrategy?: 'optimized' | 'always';
  onCloseAutoFocus?: (event: Event) => void;
  onEscapeKeyDown?: (event: KeyboardEvent) => void;
  onPointerDownOutside?: (event: PointerEvent) => void;
  loop?: boolean;
}>();
</script>

<template>
  <DropdownMenuPortal>
    <DropdownMenuPrimitiveContent
      :side-offset="sideOffset || 4"
      :align-offset="alignOffset"
      :avoid-collisions="avoidCollisions"
      :collision-boundary="collisionBoundary"
      :collision-padding="collisionPadding"
      :sticky="sticky"
      :hide-when-detached="hideWhenDetached"
      :update-position-strategy="updatePositionStrategy"
      :loop="loop"
      :class="cn(
        'z-50 min-w-[8rem] overflow-hidden rounded-md border bg-popover p-1 text-popover-foreground shadow-md data-[state=open]:animate-in data-[state=closed]:animate-out data-[state=closed]:fade-out-0 data-[state=open]:fade-in-0 data-[state=closed]:zoom-out-95 data-[state=open]:zoom-in-95 data-[side=bottom]:slide-in-from-top-2 data-[side=left]:slide-in-from-right-2 data-[side=right]:slide-in-from-left-2 data-[side=top]:slide-in-from-bottom-2',
        props.class
      )"
      @closeAutoFocus="onCloseAutoFocus"
      @escapeKeyDown="onEscapeKeyDown"
      @pointerDownOutside="onPointerDownOutside"
    >
      <slot />
    </DropdownMenuPrimitiveContent>
  </DropdownMenuPortal>
</template> -->

<script setup lang="ts">
import { cn } from '@/lib/utils';
import { DropdownMenuContent as DropdownMenuPrimitiveContent, DropdownMenuPortal } from 'radix-vue';

defineProps<{
  class?: string;
  sideOffset?: number;
  align?: 'start' | 'center' | 'end';
  alignOffset?: number;
  avoidCollisions?: boolean;
}>();
</script>

<template>
  <DropdownMenuPortal>
    <DropdownMenuPrimitiveContent
      :side-offset="sideOffset || 4"
      :align="align"
      :align-offset="alignOffset"
      :avoid-collisions="avoidCollisions"
      :class="cn('z-50 min-w-[8rem] overflow-hidden rounded-md border bg-popover p-1 text-popover-foreground shadow-md data-[state=open]:animate-in data-[state=closed]:animate-out data-[state=closed]:fade-out-0 data-[state=open]:fade-in-0 data-[state=closed]:zoom-out-95 data-[state=open]:zoom-in-95 data-[side=bottom]:slide-in-from-top-2 data-[side=left]:slide-in-from-right-2 data-[side=right]:slide-in-from-left-2 data-[side=top]:slide-in-from-bottom-2', $props.class)"
    >
      <slot></slot>
    </DropdownMenuPrimitiveContent>
  </DropdownMenuPortal>
</template>