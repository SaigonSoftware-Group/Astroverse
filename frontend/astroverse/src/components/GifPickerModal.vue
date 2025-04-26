<template>
  <div v-if="isVisible" class="fixed inset-0 bg-gray-600 bg-opacity-75 flex items-center justify-center z-[1050]" @click.self="closeModal">
      <div class="bg-white rounded-lg shadow-xl p-4 w-full max-w-md md:max-w-lg max-h-[80vh] overflow-hidden flex flex-col">
          <h3 class="text-lg font-medium text-gray-900 mb-3">Chọn GIF</h3>
          <!-- Giphy Grid Mount Point -->
          <div ref="giphyContainer" class="flex-grow overflow-y-auto">
              <!-- Giphy component will be mounted here by the SDK -->
          </div>
          <button @click="closeModal" class="mt-3 px-4 py-2 bg-gray-300 text-gray-700 rounded-md hover:bg-gray-400 transition">
              Đóng
          </button>
      </div>
  </div>
</template>

<script>
import { GiphyFetch } from '@giphy/js-fetch-api';
import { Grid } from '@giphy/js-components'; // Import the Grid component
import { ref, onMounted, onBeforeUnmount, watch } from 'vue';

export default {
  name: 'GifPickerModal',
  props: {
      isVisible: {
          type: Boolean,
          required: true,
      },
  },
  emits: ['gif-selected', 'close'], // Declare emitted events
  setup(props, { emit }) {
      const giphyContainer = ref(null); // Template ref for the mount point
      const giphyApiKey = "uP2OJ9SxfH36otzUk1QBPsEjrubT7Fwy";
      let gridInstance = null; // To hold the Grid instance for potential cleanup

      if (!giphyApiKey) {
          console.error("GIPHY API Key is missing. Please set VITE_GIPHY_API_KEY in your .env file.");
      }

      const gf = new GiphyFetch(giphyApiKey);

      const mountGiphyGrid = () => {
          if (giphyContainer.value && !gridInstance && giphyApiKey) {
              // Ensure container exists, no instance yet, and API key is present
               console.log("Mounting Giphy Grid...");
              try {
                   gridInstance = new Grid(giphyContainer.value, {
                      width: giphyContainer.value.clientWidth, // Use container width
                      fetchGifs: (offset) => gf.trending({ offset, limit: 15 }), // Fetch trending GIFs
                      // You can also use gf.search('query', { offset, limit: 10 }) for search
                      columns: 3, // Adjust based on desired layout
                      gutter: 6,
                      noLink: true, // Don't make GIFs links by default
                      onGifClick: (gif, e) => {
                          e.preventDefault(); // Prevent default link behavior if any
                          console.log("GIF Selected:", gif);
                          emit('gif-selected', gif); // Emit the selected gif object
                          closeModal(); // Close modal after selection
                      },
                  });
                   console.log("Giphy Grid Mounted successfully.");

                   // Optional: Resize observer to adjust grid width if container resizes
                   const resizeObserver = new ResizeObserver(entries => {
                       for (let entry of entries) {
                           if (gridInstance) {
                               gridInstance.ResizeColumns(entry.contentRect.width);
                           }
                       }
                   });
                   resizeObserver.observe(giphyContainer.value);
                   // Store observer for cleanup
                   giphyContainer.value._resizeObserver = resizeObserver;

              } catch (error) {
                   console.error("Failed to mount Giphy Grid:", error);
                   // Optionally show an error message to the user
              }
          } else if (!giphyApiKey) {
              console.warn("Cannot mount Giphy Grid: API Key missing.");
          } else {
              console.log("Giphy Grid not mounted (already mounted or container not ready).");
          }
      };

      const cleanupGiphyGrid = () => {
          if (giphyContainer.value?._resizeObserver) {
              giphyContainer.value._resizeObserver.disconnect();
              delete giphyContainer.value._resizeObserver;
          }
          // The SDK doesn't provide an explicit unmount/destroy for the Grid instance easily.
          // Removing the container usually suffices, or clearing its innerHTML.
          if (giphyContainer.value) {
              giphyContainer.value.innerHTML = ''; // Clear the container
          }
           gridInstance = null; // Reset instance variable
           console.log("Giphy Grid Cleaned up.");
      };

      const closeModal = () => {
          emit('close'); // Emit close event for parent
      };

      // Watch for visibility changes to mount/unmount
      watch(() => props.isVisible, (newValue) => {
          if (newValue) {
              // Use nextTick to ensure the container element is rendered in the DOM
              // before attempting to mount the Giphy grid
              import('vue').then(({ nextTick }) => {
                 nextTick(() => {
                     mountGiphyGrid();
                 });
              });
          } else {
              cleanupGiphyGrid(); // Cleanup when modal hides
          }
      });

      // Cleanup on component unmount
      onBeforeUnmount(() => {
          cleanupGiphyGrid();
      });

      return {
          giphyContainer,
          closeModal,
      };
  },
};
</script>

<style scoped>
/* Add basic modal styling if needed, Tailwind covers most */
</style>