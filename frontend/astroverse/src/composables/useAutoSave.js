import { ref, computed, onUnmounted } from 'vue';
import { debounce } from 'lodash-es';
import { useToast } from '../components/ui/toast/use-toast';

/**
 * Auto-save composable for managing automatic saving functionality
 * @param {Function} saveFunction - Function to call for saving
 * @param {Object} options - Configuration options
 * @returns {Object} Auto-save utilities
 */
export function useAutoSave(saveFunction, options = {}) {
  const {
    delay = 2000,
    enabled = true,
    showNotifications = true
  } = options;

  const { toast } = useToast();
  
  // Reactive state
  const isAutoSaving = ref(false);
  const lastAutoSave = ref(null);
  const autoSaveError = ref(null);
  
  // Debounced auto-save function
  const debouncedAutoSave = debounce(async () => {
    if (!enabled || isAutoSaving.value) return;
    
    try {
      isAutoSaving.value = true;
      autoSaveError.value = null;
      
      console.log('🔄 Auto-saving...');
      await saveFunction();
      
      lastAutoSave.value = new Date();
      console.log('✅ Auto-save completed');
      
      if (showNotifications) {
        toast({
          title: 'Tự động lưu',
          description: 'Nội dung đã được tự động lưu',
          variant: 'default',
          duration: 2000
        });
      }
    } catch (error) {
      console.error('❌ Auto-save failed:', error);
      autoSaveError.value = error;
      
      // Don't show error notifications for auto-save to avoid spam
    } finally {
      isAutoSaving.value = false;
    }
  }, delay);

  // Computed properties
  const autoSaveStatus = computed(() => {
    if (isAutoSaving.value) return 'saving';
    if (autoSaveError.value) return 'error';
    if (lastAutoSave.value) return 'saved';
    return 'idle';
  });

  const lastAutoSaveFormatted = computed(() => {
    if (!lastAutoSave.value) return null;
    
    const now = new Date();
    const diff = now - lastAutoSave.value;
    const minutes = Math.floor(diff / (1000 * 60));
    
    if (minutes < 1) return 'vừa xong';
    if (minutes < 60) return `${minutes} phút trước`;
    
    const hours = Math.floor(diff / (1000 * 60 * 60));
    if (hours < 24) return `${hours} giờ trước`;
    
    return lastAutoSave.value.toLocaleString('vi-VN');
  });

  // Methods
  const triggerAutoSave = () => {
    if (enabled) {
      debouncedAutoSave();
    }
  };

  const cancelAutoSave = () => {
    debouncedAutoSave.cancel();
  };

  const forceAutoSave = async () => {
    cancelAutoSave();
    await debouncedAutoSave();
  };

  // Cleanup on unmount
  onUnmounted(() => {
    cancelAutoSave();
  });

  return {
    // State
    isAutoSaving: readonly(isAutoSaving),
    lastAutoSave: readonly(lastAutoSave),
    autoSaveError: readonly(autoSaveError),
    
    // Computed
    autoSaveStatus,
    lastAutoSaveFormatted,
    
    // Methods
    triggerAutoSave,
    cancelAutoSave,
    forceAutoSave
  };
}

// Helper function for readonly refs
function readonly(ref) {
  return computed(() => ref.value);
}