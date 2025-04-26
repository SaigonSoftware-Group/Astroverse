<template>
  <div v-if="isVisible" class="fixed inset-0 bg-gray-600 bg-opacity-75 flex items-center justify-center z-[1050]" @click.self="closeModal">
      <div class="bg-white rounded-lg shadow-xl p-4 w-full max-w-md md:max-w-lg max-h-[80vh] overflow-hidden flex flex-col">
          <h3 class="text-lg font-medium text-gray-900 mb-3">Chọn GIF</h3>

          <!-- Search Input -->
          <div class="mb-3">
              <input
                  type="text"
                  v-model="searchTerm"
                  placeholder="Tìm kiếm GIFs..."
                  @keyup.enter="searchGifs"
                  class="w-full p-2 border border-gray-300 rounded-md focus:outline-none focus:ring-2 focus:ring-blue-500"
              />
              <!-- Basic loading/error display -->
               <p v-if="isLoading" class="text-sm text-gray-500 mt-1">Đang tải...</p>
               <p v-if="fetchError" class="text-sm text-red-500 mt-1">{{ fetchError }}</p>
          </div>

          <!-- Custom GIF Display Area -->
          <div class="flex-grow overflow-y-auto border border-gray-200 rounded bg-gray-50 p-1">
               <div v-if="gifs.length > 0" class="grid grid-cols-3 gap-1">
                    <div
                      v-for="gif in gifs"
                      :key="gif.id"
                      class="cursor-pointer aspect-square overflow-hidden bg-gray-200 flex items-center justify-center"
                      @click="selectGif(gif)"
                      >
                       <!-- Use a low-res preview for the grid -->
                       <img
                          :src="gif.images?.fixed_width_downsampled?.url || gif.images?.preview_gif?.url"
                          :alt="gif.title || 'GIF'"
                          class="w-full h-full object-cover hover:opacity-80 transition-opacity"
                          loading="lazy"
                        />
                   </div>
               </div>
               <div v-else-if="!isLoading && !fetchError && hasSearched" class="text-center text-gray-500 py-4">
                   Không tìm thấy kết quả nào.
               </div>
                <div v-else-if="!isLoading && !fetchError && !hasSearched" class="text-center text-gray-500 py-4">
                   Nhập từ khoá để tìm kiếm hoặc xem GIFs thịnh hành.
               </div>
          </div>

          <!-- Optional: Load More Button -->
           <button
              v-if="showLoadMore"
              @click="loadMoreGifs"
              :disabled="isLoading"
              class="mt-3 w-full px-4 py-2 bg-blue-500 text-white rounded-md hover:bg-blue-600 disabled:opacity-50"
           >
              Tải thêm
           </button>


          <button @click="closeModal" class="mt-3 px-4 py-2 bg-gray-300 text-gray-700 rounded-md hover:bg-gray-400 transition">
              Đóng
          </button>
      </div>
  </div>
</template>

<script>
import { GiphyFetch } from '@giphy/js-fetch-api';
import { ref, watch, computed } from 'vue'; // Remove onMounted, onBeforeUnmount if not needed

export default {
  name: 'GifPickerModal',
  props: {
      isVisible: {
          type: Boolean,
          required: true,
      },
  },
  emits: ['gif-selected', 'close'],
  setup(props, { emit }) {
      const giphyApiKey = "uP2OJ9SxfH36otzUk1QBPsEjrubT7Fwy";
      const gf = ref(null); // Hold the GiphyFetch instance

      const searchTerm = ref('');
      const gifs = ref([]); // Array to hold fetched GIF objects
      const isLoading = ref(false);
      const fetchError = ref(null); // To store fetch errors
      const hasSearched = ref(false); // Track if a search has been performed

      // Pagination state
      const currentOffset = ref(0);
      const totalCount = ref(0); // Total results for current search/trending
      const limit = 15; // How many GIFs to fetch per request

      if (!giphyApiKey) {
          console.error("GIPHY API Key is missing.");
          fetchError.value = "Lỗi cấu hình: Thiếu Giphy API Key.";
      } else {
          gf.value = new GiphyFetch(giphyApiKey);
      }

      const fetchAndSetGifs = async (isLoadMore = false) => {
          if (!gf.value || isLoading.value) return; // Don't fetch if already loading or no gf

          isLoading.value = true;
          fetchError.value = null; // Clear previous error
          if (!isLoadMore) {
               currentOffset.value = 0; // Reset offset for new search/trending
               gifs.value = []; // Clear previous results for new search/trending
          }

          try {
              let result;
              const options = { offset: currentOffset.value, limit: limit };

              if (searchTerm.value.trim()) {
                  // Perform search
                  console.log(`Searching Giphy for: "${searchTerm.value}"`, options);
                  result = await gf.value.search(searchTerm.value, options);
              } else {
                  // Fetch trending
                  console.log("Fetching trending Giphy GIFs", options);
                  result = await gf.value.trending(options);
              }

              console.log('Giphy API Response:', result);

              if (result && result.data && Array.isArray(result.data)) {
                  if (isLoadMore) {
                      gifs.value.push(...result.data); // Append results
                  } else {
                      gifs.value = result.data; // Replace results
                  }
                  totalCount.value = result.pagination?.total_count || 0;
                  currentOffset.value += result.data.length; // Update offset

                  if (!isLoadMore) {
                       hasSearched.value = !!searchTerm.value.trim(); // Set based on search term
                  }

              } else {
                   console.warn('Giphy API response structure is unexpected:', result);
                   fetchError.value = "Không nhận được dữ liệu hợp lệ từ Giphy.";
                   if (!isLoadMore) gifs.value = []; // Clear on error for new search
                   totalCount.value = 0; // Reset total count on error
              }

          } catch (error) {
              console.error('Error fetching Giphy GIFs:', error);
              fetchError.value = "Không thể tải GIFs. Vui lòng thử lại.";
               if (error.message && error.message.includes('401')) {
                   fetchError.value = "Lỗi xác thực Giphy API Key.";
               }
               if (!isLoadMore) gifs.value = []; // Clear on error
               totalCount.value = 0; // Reset total count on error
          } finally {
              isLoading.value = false;
          }
      };

      const searchGifs = () => {
          fetchAndSetGifs(false); // New search, not load more
      };

      const loadMoreGifs = () => {
           fetchAndSetGifs(true); // Load more results
      }

       // Computed property to determine if "Load More" button should show
       const showLoadMore = computed(() => {
           // Show if not loading AND there are more results available than currently shown
           return !isLoading.value && gifs.value.length > 0 && currentOffset.value < totalCount.value;
       });

      const selectGif = (gif) => {
          console.log("GIF Selected:", gif);
          emit('gif-selected', gif);
          closeModal();
      };

      const closeModal = () => {
          emit('close');
      };

      // Watch for visibility changes to fetch initial trending GIFs
      watch(() => props.isVisible, (newValue) => {
          if (newValue && gf.value && gifs.value.length === 0 && !hasSearched.value) { // Only fetch if visible, gf exists, no gifs yet, and no search performed
              console.log("Modal visible, fetching initial trending GIFs...");
              searchTerm.value = ''; // Ensure search term is clear for trending
              fetchAndSetGifs(false);
          } else if (!newValue) {
              // Optional: Reset state when modal closes?
              // searchTerm.value = '';
              // gifs.value = [];
              // currentOffset.value = 0;
              // totalCount.value = 0;
              // isLoading.value = false;
              // fetchError.value = null;
               hasSearched.value = false;
          }
      });

      return {
          searchTerm,
          gifs,
          isLoading,
          fetchError,
          searchGifs,
          selectGif,
          closeModal,
          loadMoreGifs,
          showLoadMore,
          hasSearched,
      };
  },
};
</script>

<style scoped>
/* Style the grid and images */
.grid {
  /* Base grid styles */
}
.aspect-square {
  aspect-ratio: 1 / 1;
}
</style>