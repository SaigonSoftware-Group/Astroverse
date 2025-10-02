import { ref, computed, reactive, onMounted, onUnmounted, nextTick } from 'vue';

/**
 * Virtual scrolling composable for handling large lists efficiently
 * @param {Object} options - Configuration options
 * @returns {Object} Virtual scrolling utilities
 */
export function useVirtualScrolling(options = {}) {
  const {
    itemHeight = 60,
    containerHeight = 400,
    overscan = 5,
    threshold = 100 // Minimum items to enable virtual scrolling
  } = options;

  // Reactive state
  const scrollTop = ref(0);
  const containerRef = ref(null);
  const items = ref([]);
  const isEnabled = ref(false);

  // Computed properties
  const visibleItemsCount = computed(() => 
    Math.ceil(containerHeight / itemHeight) + overscan * 2
  );

  const totalHeight = computed(() => 
    items.value.length * itemHeight
  );

  const startIndex = computed(() => {
    if (!isEnabled.value) return 0;
    return Math.max(0, Math.floor(scrollTop.value / itemHeight) - overscan);
  });

  const endIndex = computed(() => {
    if (!isEnabled.value) return items.value.length;
    return Math.min(
      items.value.length,
      startIndex.value + visibleItemsCount.value
    );
  });

  const visibleItems = computed(() => {
    if (!isEnabled.value) return items.value;
    
    return items.value.slice(startIndex.value, endIndex.value).map((item, index) => ({
      ...item,
      index: startIndex.value + index,
      top: (startIndex.value + index) * itemHeight
    }));
  });

  const offsetY = computed(() => 
    isEnabled.value ? startIndex.value * itemHeight : 0
  );

  // Methods
  const setItems = (newItems) => {
    items.value = newItems;
    isEnabled.value = newItems.length > threshold;
    
    // Reset scroll position when items change significantly
    if (scrollTop.value > totalHeight.value) {
      scrollTop.value = 0;
      if (containerRef.value) {
        containerRef.value.scrollTop = 0;
      }
    }
  };

  const scrollToItem = (index) => {
    if (!containerRef.value) return;
    
    const targetScrollTop = index * itemHeight;
    containerRef.value.scrollTop = targetScrollTop;
    scrollTop.value = targetScrollTop;
  };

  const scrollToTop = () => {
    scrollToItem(0);
  };

  const scrollToBottom = () => {
    scrollToItem(items.value.length - 1);
  };

  const getItemIndex = (item) => {
    return items.value.findIndex(i => i.id === item.id || i === item);
  };

  const isItemVisible = (index) => {
    return index >= startIndex.value && index < endIndex.value;
  };

  // Event handlers
  const handleScroll = (event) => {
    scrollTop.value = event.target.scrollTop;
  };

  // Smooth scrolling with animation
  const smoothScrollToItem = (index, duration = 300) => {
    if (!containerRef.value) return;
    
    const targetScrollTop = index * itemHeight;
    const startScrollTop = containerRef.value.scrollTop;
    const distance = targetScrollTop - startScrollTop;
    const startTime = performance.now();

    const animateScroll = (currentTime) => {
      const elapsed = currentTime - startTime;
      const progress = Math.min(elapsed / duration, 1);
      
      // Easing function (ease-out)
      const easeOut = 1 - Math.pow(1 - progress, 3);
      
      const currentScrollTop = startScrollTop + distance * easeOut;
      containerRef.value.scrollTop = currentScrollTop;
      scrollTop.value = currentScrollTop;
      
      if (progress < 1) {
        requestAnimationFrame(animateScroll);
      }
    };

    requestAnimationFrame(animateScroll);
  };

  // Performance optimization: throttled scroll handler
  let scrollTimer = null;
  const throttledHandleScroll = (event) => {
    if (scrollTimer) return;
    
    scrollTimer = requestAnimationFrame(() => {
      handleScroll(event);
      scrollTimer = null;
    });
  };

  // Intersection Observer for better performance
  let intersectionObserver = null;
  
  const setupIntersectionObserver = () => {
    if (!window.IntersectionObserver || !containerRef.value) return;
    
    intersectionObserver = new IntersectionObserver(
      (entries) => {
        entries.forEach(entry => {
          const itemElement = entry.target;
          const itemIndex = parseInt(itemElement.dataset.index);
          
          if (entry.isIntersecting) {
            // Item is visible
            itemElement.classList.add('virtual-item-visible');
          } else {
            // Item is not visible
            itemElement.classList.remove('virtual-item-visible');
          }
        });
      },
      {
        root: containerRef.value,
        rootMargin: `${overscan * itemHeight}px`,
        threshold: 0
      }
    );
  };

  const observeItem = (element, index) => {
    if (intersectionObserver && element) {
      element.dataset.index = index;
      intersectionObserver.observe(element);
    }
  };

  const unobserveItem = (element) => {
    if (intersectionObserver && element) {
      intersectionObserver.unobserve(element);
    }
  };

  // Cleanup
  const cleanup = () => {
    if (scrollTimer) {
      cancelAnimationFrame(scrollTimer);
      scrollTimer = null;
    }
    
    if (intersectionObserver) {
      intersectionObserver.disconnect();
      intersectionObserver = null;
    }
  };

  // Lifecycle
  onMounted(() => {
    nextTick(() => {
      setupIntersectionObserver();
    });
  });

  onUnmounted(() => {
    cleanup();
  });

  // Debug utilities (development only)
  const getDebugInfo = () => {
    if (process.env.NODE_ENV !== 'development') return null;
    
    return {
      isEnabled: isEnabled.value,
      totalItems: items.value.length,
      visibleItemsCount: visibleItemsCount.value,
      startIndex: startIndex.value,
      endIndex: endIndex.value,
      scrollTop: scrollTop.value,
      totalHeight: totalHeight.value,
      offsetY: offsetY.value
    };
  };

  return {
    // Refs
    containerRef,
    
    // State
    items: readonly(items),
    isEnabled: readonly(isEnabled),
    scrollTop: readonly(scrollTop),
    
    // Computed
    visibleItems,
    totalHeight,
    offsetY,
    startIndex: readonly(startIndex),
    endIndex: readonly(endIndex),
    
    // Methods
    setItems,
    scrollToItem,
    smoothScrollToItem,
    scrollToTop,
    scrollToBottom,
    getItemIndex,
    isItemVisible,
    observeItem,
    unobserveItem,
    
    // Event handlers
    handleScroll: throttledHandleScroll,
    
    // Debug
    getDebugInfo
  };
}

// Helper function for readonly refs
function readonly(ref) {
  return computed(() => ref.value);
}

// Utility hook for virtual list item
export function useVirtualListItem() {
  const itemRef = ref(null);
  const isVisible = ref(false);
  
  const setVisible = (visible) => {
    isVisible.value = visible;
  };
  
  return {
    itemRef,
    isVisible: readonly(isVisible),
    setVisible
  };
}

// Preset configurations for common use cases
export const virtualScrollPresets = {
  chapters: {
    itemHeight: 80,
    containerHeight: 400,
    overscan: 3,
    threshold: 50
  },
  
  comments: {
    itemHeight: 120,
    containerHeight: 500,
    overscan: 5,
    threshold: 100
  },
  
  notifications: {
    itemHeight: 60,
    containerHeight: 300,
    overscan: 3,
    threshold: 30
  },
  
  searchResults: {
    itemHeight: 100,
    containerHeight: 600,
    overscan: 5,
    threshold: 20
  }
};