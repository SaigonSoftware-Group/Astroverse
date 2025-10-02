import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue';

/**
 * Performance monitoring composable
 * @param {Object} options - Configuration options
 * @returns {Object} Performance monitoring utilities
 */
export function usePerformanceMonitoring(options = {}) {
  const {
    enableLogging = process.env.NODE_ENV === 'development',
    trackUserTiming = true,
    trackResourceTiming = true,
    trackMemoryUsage = true,
    sampleRate = 1.0 // 1.0 = 100% sampling
  } = options;

  // Reactive state
  const metrics = ref({
    loadTime: 0,
    renderTime: 0,
    memoryUsage: null,
    userTimings: [],
    resourceTimings: [],
    componentMetrics: {}
  });

  const isSupported = ref(false);
  
  // Check browser support
  const checkSupport = () => {
    isSupported.value = !!(
      window.performance &&
      window.performance.mark &&
      window.performance.measure &&
      window.performance.getEntriesByType
    );
  };

  // Performance timing utilities
  const mark = (name) => {
    if (!isSupported.value || Math.random() > sampleRate) return;
    
    try {
      performance.mark(name);
      if (enableLogging) {
        console.log(`🏷️ Performance mark: ${name}`);
      }
    } catch (error) {
      console.warn('Performance mark failed:', error);
    }
  };

  const measure = (name, startMark, endMark) => {
    if (!isSupported.value || Math.random() > sampleRate) return;
    
    try {
      performance.measure(name, startMark, endMark);
      
      const measure = performance.getEntriesByName(name, 'measure')[0];
      if (measure && enableLogging) {
        console.log(`📏 Performance measure: ${name} = ${measure.duration.toFixed(2)}ms`);
      }
      
      return measure;
    } catch (error) {
      console.warn('Performance measure failed:', error);
      return null;
    }
  };

  // Component lifecycle timing
  const startComponentRender = (componentName) => {
    mark(`${componentName}-render-start`);
  };

  const endComponentRender = (componentName) => {
    mark(`${componentName}-render-end`);
    const measureResult = measure(
      `${componentName}-render`,
      `${componentName}-render-start`,
      `${componentName}-render-end`
    );
    
    if (measureResult) {
      metrics.value.componentMetrics[componentName] = {
        renderTime: measureResult.duration,
        timestamp: Date.now()
      };
    }
  };

  // Memory usage tracking
  const trackMemory = () => {
    if (!trackMemoryUsage || !window.performance.memory) return;
    
    const memory = window.performance.memory;
    metrics.value.memoryUsage = {
      used: Math.round(memory.usedJSHeapSize / 1048576), // MB
      total: Math.round(memory.totalJSHeapSize / 1048576), // MB
      limit: Math.round(memory.jsHeapSizeLimit / 1048576), // MB
      timestamp: Date.now()
    };
    
    if (enableLogging) {
      console.log(`💾 Memory usage: ${metrics.value.memoryUsage.used}MB / ${metrics.value.memoryUsage.total}MB`);
    }
  };

  // Resource timing analysis
  const analyzeResourceTiming = () => {
    if (!trackResourceTiming || !isSupported.value) return;
    
    const resources = performance.getEntriesByType('resource');
    const slowResources = resources
      .filter(resource => resource.duration > 1000) // > 1 second
      .map(resource => ({
        name: resource.name,
        duration: Math.round(resource.duration),
        size: resource.transferSize || 0,
        type: getResourceType(resource.name)
      }))
      .sort((a, b) => b.duration - a.duration);
    
    metrics.value.resourceTimings = slowResources;
    
    if (enableLogging && slowResources.length > 0) {
      console.warn('🐌 Slow resources detected:', slowResources);
    }
  };

  // User timing analysis
  const analyzeUserTiming = () => {
    if (!trackUserTiming || !isSupported.value) return;
    
    const measures = performance.getEntriesByType('measure');
    metrics.value.userTimings = measures.map(measure => ({
      name: measure.name,
      duration: Math.round(measure.duration * 100) / 100,
      startTime: Math.round(measure.startTime * 100) / 100
    }));
  };

  // Page load timing
  const analyzePageTiming = () => {
    if (!isSupported.value) return;
    
    const navigation = performance.getEntriesByType('navigation')[0];
    if (navigation) {
      metrics.value.loadTime = Math.round(navigation.loadEventEnd - navigation.fetchStart);
      
      if (enableLogging) {
        console.log(`⏱️ Page load time: ${metrics.value.loadTime}ms`);
      }
    }
  };

  // Performance observer for monitoring
  let performanceObserver = null;
  
  const startObserving = () => {
    if (!isSupported.value || !window.PerformanceObserver) return;
    
    try {
      performanceObserver = new PerformanceObserver((list) => {
        const entries = list.getEntries();
        
        entries.forEach(entry => {
          if (entry.entryType === 'measure' && enableLogging) {
            console.log(`📊 Performance entry: ${entry.name} = ${entry.duration.toFixed(2)}ms`);
          }
          
          // Track long tasks (> 50ms)
          if (entry.entryType === 'longtask') {
            console.warn(`🐌 Long task detected: ${entry.duration.toFixed(2)}ms`);
          }
        });
      });
      
      // Observe different types of performance entries
      const entryTypes = ['measure', 'navigation', 'resource'];
      
      // Add longtask if supported
      if ('longtask' in window.PerformanceObserver.supportedEntryTypes) {
        entryTypes.push('longtask');
      }
      
      performanceObserver.observe({ entryTypes });
    } catch (error) {
      console.warn('Performance observer setup failed:', error);
    }
  };

  const stopObserving = () => {
    if (performanceObserver) {
      performanceObserver.disconnect();
      performanceObserver = null;
    }
  };

  // Utility functions
  const getResourceType = (url) => {
    if (url.includes('.js')) return 'script';
    if (url.includes('.css')) return 'stylesheet';
    if (url.match(/\.(jpg|jpeg|png|gif|webp|svg)$/i)) return 'image';
    if (url.includes('.woff') || url.includes('.ttf')) return 'font';
    return 'other';
  };

  // Report generation
  const generateReport = () => {
    analyzePageTiming();
    analyzeResourceTiming();
    analyzeUserTiming();
    trackMemory();
    
    const report = {
      timestamp: new Date().toISOString(),
      url: window.location.href,
      userAgent: navigator.userAgent,
      metrics: { ...metrics.value },
      recommendations: generateRecommendations()
    };
    
    if (enableLogging) {
      console.group('📊 Performance Report');
      console.table(report.metrics.componentMetrics);
      console.log('Memory:', report.metrics.memoryUsage);
      console.log('Slow Resources:', report.metrics.resourceTimings);
      console.log('Recommendations:', report.recommendations);
      console.groupEnd();
    }
    
    return report;
  };

  const generateRecommendations = () => {
    const recommendations = [];
    
    // Memory recommendations
    if (metrics.value.memoryUsage && metrics.value.memoryUsage.used > 100) {
      recommendations.push({
        type: 'memory',
        message: `High memory usage: ${metrics.value.memoryUsage.used}MB. Consider optimizing components.`,
        priority: 'high'
      });
    }
    
    // Slow resources recommendations
    if (metrics.value.resourceTimings.length > 0) {
      recommendations.push({
        type: 'resources',
        message: `${metrics.value.resourceTimings.length} slow resources detected. Consider optimization.`,
        priority: 'medium'
      });
    }
    
    // Component render time recommendations
    Object.entries(metrics.value.componentMetrics).forEach(([name, metric]) => {
      if (metric.renderTime > 100) {
        recommendations.push({
          type: 'component',
          message: `Component ${name} has slow render time: ${metric.renderTime.toFixed(2)}ms`,
          priority: 'medium'
        });
      }
    });
    
    return recommendations;
  };

  // Lifecycle hooks
  onMounted(() => {
    checkSupport();
    if (isSupported.value) {
      startObserving();
      
      // Initial measurements
      nextTick(() => {
        setTimeout(() => {
          generateReport();
        }, 1000);
      });
    }
  });

  onUnmounted(() => {
    stopObserving();
  });

  return {
    // State
    metrics: readonly(metrics),
    isSupported: readonly(isSupported),
    
    // Methods
    mark,
    measure,
    startComponentRender,
    endComponentRender,
    trackMemory,
    generateReport,
    
    // Utilities
    analyzePageTiming,
    analyzeResourceTiming,
    analyzeUserTiming
  };
}

// Helper function for readonly refs
function readonly(ref) {
  return computed(() => ref.value);
}

// Export performance monitoring hook for components
export function useComponentPerformance(componentName) {
  const { startComponentRender, endComponentRender, mark, measure } = usePerformanceMonitoring();
  
  onMounted(() => {
    startComponentRender(componentName);
  });
  
  onUnmounted(() => {
    endComponentRender(componentName);
  });
  
  return {
    markStart: (operation) => mark(`${componentName}-${operation}-start`),
    markEnd: (operation) => mark(`${componentName}-${operation}-end`),
    measureOperation: (operation) => measure(
      `${componentName}-${operation}`,
      `${componentName}-${operation}-start`,
      `${componentName}-${operation}-end`
    )
  };
}