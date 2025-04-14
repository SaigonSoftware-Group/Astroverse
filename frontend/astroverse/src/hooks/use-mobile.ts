import { ref, onMounted, onUnmounted } from 'vue'

export function useIsMobile() {
  const isMobile = ref(false)
  
  const checkMobile = () => {
    isMobile.value = window.innerWidth < 768
  }
  
  // Only add event listeners if we're in browser environment
  if (typeof window !== 'undefined') {
    // Initial check
    checkMobile()
    
    onMounted(() => {
      window.addEventListener('resize', checkMobile)
    })
    
    onUnmounted(() => {
      window.removeEventListener('resize', checkMobile)
    })
  }
  
  return isMobile
}