import { ref, watch, onMounted } from 'vue';

export function useTheme() {
  const theme = ref('system');

  // Check for preferred theme on component mount
  onMounted(() => {
    // First check localStorage
    const savedTheme = localStorage.getItem('theme');
    if (savedTheme) {
      theme.value = savedTheme;
    } else if (window.matchMedia('(prefers-color-scheme: dark)').matches) {
      // Then check system preference
      theme.value = 'dark';
    } else {
      theme.value = 'light';
    }
  });

  // Update theme when it changes
  watch(theme, (newTheme) => {
    localStorage.setItem('theme', newTheme);
    document.documentElement.classList.remove('light', 'dark');
    document.documentElement.classList.add(newTheme === 'system' 
      ? (window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light')
      : newTheme);
  });

  // Set theme function
  const setTheme = (newTheme: string) => {
    theme.value = newTheme;
  };

  return { theme, setTheme };
}