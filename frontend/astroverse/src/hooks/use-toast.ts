// src/hooks/use-toast.ts
import { ref, reactive, readonly, onUnmounted } from 'vue';

// Toast state with reactive
const toasts = reactive<any[]>([]);

// Toast function with shorter duration for testing
export function toast(props: any) {
  const id = String(Date.now());
  
  // Console log to verify toast is being called
  console.log("Toast called with:", props);
  
  const newToast = {
    id,
    ...props,
    open: true,
  };
  
  // Add to toast list
  toasts.unshift(newToast);
  
  // Auto dismiss after 3 seconds
  setTimeout(() => {
    dismiss(id);
  }, props.duration || 3000);
  
  return {
    id,
    dismiss: () => dismiss(id)
  };
}

// Dismiss function
export function dismiss(id?: string) {
  if (id) {
    const index = toasts.findIndex(t => t.id === id);
    if (index !== -1) {
      toasts.splice(index, 1);
    }
  } else {
    toasts.splice(0, toasts.length);
  }
}

// Composable
export function useToast() {
  return {
    toast,
    dismiss,
    toasts: readonly(toasts)
  };
}