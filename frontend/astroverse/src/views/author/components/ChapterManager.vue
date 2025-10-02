<template>
  <div class="chapter-manager">
    <!-- Chapter List Header -->
    <div class="flex items-center justify-between mb-4">
      <h3 class="text-lg font-semibold text-gray-800">
        Danh sách chương ({{ chapters.length }})
      </h3>
      <Button
        @click="handleAddChapter"
        :disabled="isLoading"
        size="sm"
        class="flex items-center gap-2"
      >
        <Plus class="h-4 w-4" />
        Thêm chương
      </Button>
    </div>

    <!-- Chapter List with Virtual Scrolling -->
    <div 
      ref="chapterListContainer"
      class="max-h-96 overflow-y-auto"
      @scroll="handleScroll"
      :style="{ height: containerHeight + 'px' }"
    >
      <!-- Virtual scrolling spacer top -->
      <div v-if="virtualScrolling.isEnabled" :style="{ height: virtualScrolling.offsetY + 'px' }"></div>
      
      <!-- Visible chapters -->
      <div class="space-y-2">
        <div
          v-for="(chapter, index) in visibleChapters"
          :key="chapter.chapterId || chapter._id"
          class="chapter-item"
          :class="{
            'chapter-active': isActiveChapter(chapter),
            'chapter-premium': chapter.isPremium
          }"
          :style="virtualScrolling.isEnabled ? { height: itemHeight + 'px' } : {}"
          @click="selectChapter(chapter)"
        >
        <!-- Chapter Header -->
        <div class="flex items-center justify-between p-3">
          <div class="flex-1 min-w-0">
            <!-- Chapter Number & Title -->
            <div class="flex items-center gap-2 mb-1">
              <span class="text-sm font-medium text-gray-500">
                Chương {{ index + 1 }}
              </span>
              <span
                v-if="chapter.isPremium"
                class="inline-flex items-center px-1.5 py-0.5 rounded text-xs font-medium bg-yellow-100 text-yellow-800"
              >
                Premium
              </span>
            </div>
            
            <!-- Chapter Title (Editable) -->
            <div v-if="editingChapter === chapter.chapterId || editingChapter === chapter._id">
              <Input
                v-model="editingTitle"
                @blur="saveChapterTitle(chapter)"
                @keyup.enter="saveChapterTitle(chapter)"
                @keyup.escape="cancelEditTitle"
                class="text-sm"
                placeholder="Nhập tiêu đề chương..."
                ref="titleInput"
              />
            </div>
            <div v-else>
              <h4
                class="text-sm font-medium text-gray-900 truncate cursor-pointer hover:text-blue-600"
                @click.stop="startEditTitle(chapter)"
                :title="chapter.title || 'Chưa có tiêu đề'"
              >
                {{ chapter.title || 'Chưa có tiêu đề' }}
              </h4>
            </div>

            <!-- Chapter Stats -->
            <div class="flex items-center gap-4 mt-1 text-xs text-gray-500">
              <span>{{ getWordCount(chapter) }} từ</span>
              <span v-if="chapter.updated">
                {{ formatDate(chapter.updated) }}
              </span>
            </div>
          </div>

          <!-- Chapter Actions -->
          <div class="flex items-center gap-1 ml-2">
            <!-- Premium Toggle -->
            <Button
              variant="ghost"
              size="sm"
              @click.stop="togglePremium(chapter)"
              :title="chapter.isPremium ? 'Chuyển thành miễn phí' : 'Chuyển thành premium'"
              class="p-1 h-8 w-8"
            >
              <Crown
                class="h-4 w-4"
                :class="chapter.isPremium ? 'text-yellow-500' : 'text-gray-400'"
              />
            </Button>

            <!-- More Actions -->
            <Popover>
              <PopoverTrigger as-child>
                <Button
                  variant="ghost"
                  size="sm"
                  class="p-1 h-8 w-8"
                  @click.stop
                >
                  <MoreVertical class="h-4 w-4" />
                </Button>
              </PopoverTrigger>
              <PopoverContent class="w-48 p-1">
                <div class="space-y-1">
                  <Button
                    variant="ghost"
                    size="sm"
                    class="w-full justify-start text-left"
                    @click="startEditTitle(chapter)"
                  >
                    <Edit class="h-4 w-4 mr-2" />
                    Đổi tên
                  </Button>
                  <Button
                    variant="ghost"
                    size="sm"
                    class="w-full justify-start text-left"
                    @click="duplicateChapter(chapter)"
                  >
                    <Copy class="h-4 w-4 mr-2" />
                    Sao chép
                  </Button>
                  <Button
                    variant="ghost"
                    size="sm"
                    class="w-full justify-start text-left text-red-600 hover:text-red-700"
                    @click="confirmDeleteChapter(chapter)"
                  >
                    <Trash2 class="h-4 w-4 mr-2" />
                    Xóa
                  </Button>
                </div>
              </PopoverContent>
            </Popover>
          </div>
        </div>

        <!-- Chapter Summary (if expanded) -->
        <div
          v-if="isActiveChapter(chapter) && chapter.summary"
          class="px-3 pb-3 text-sm text-gray-600"
        >
          {{ chapter.summary }}
        </div>
      </div>
      
      <!-- Virtual scrolling spacer bottom -->
      <div v-if="virtualScrolling.isEnabled" :style="{ height: (virtualScrolling.totalHeight - virtualScrolling.offsetY - (visibleChapters.length * itemHeight)) + 'px' }"></div>

      <!-- Empty State -->
      <div
        v-if="chapters.length === 0"
        class="text-center py-8 text-gray-500"
      >
        <BookOpen class="h-12 w-12 mx-auto mb-3 text-gray-300" />
        <p class="text-sm">Chưa có chương nào</p>
        <p class="text-xs mt-1">Nhấn "Thêm chương" để bắt đầu</p>
      </div>
    </div>

    <!-- Delete Confirmation Dialog -->
    <AlertDialog :open="isDeleteDialogOpen" @update:open="isDeleteDialogOpen = $event">
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>Xác nhận xóa chương</AlertDialogTitle>
          <AlertDialogDescription>
            Bạn có chắc chắn muốn xóa chương "{{ chapterToDelete?.title || 'Chưa có tiêu đề' }}"?
            <br>
            <strong class="text-red-600">Hành động này không thể hoàn tác.</strong>
          </AlertDialogDescription>
        </AlertDialogHeader>
        <AlertDialogFooter>
          <AlertDialogCancel @click="cancelDelete">Hủy</AlertDialogCancel>
          <AlertDialogAction
            @click="handleDeleteChapter"
            class="bg-red-600 hover:bg-red-700"
          >
            Xóa chương
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>
    </div>
  </div>
</template>

<script>
import { Button } from '../../../components/ui/button';
import { Input } from '../../../components/ui/input';
import { Popover, PopoverContent, PopoverTrigger } from '../../../components/ui/popover';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '../../../components/ui/alert';
import {
  Plus,
  Crown,
  MoreVertical,
  Edit,
  Copy,
  Trash2,
  BookOpen
} from 'lucide-vue-next';
import { useVirtualScrolling, virtualScrollPresets } from '../../../composables/useVirtualScrolling';

export default {
  name: 'ChapterManager',
  components: {
    Button,
    Input,
    Popover,
    PopoverContent,
    PopoverTrigger,
    AlertDialog,
    AlertDialogAction,
    AlertDialogCancel,
    AlertDialogContent,
    AlertDialogDescription,
    AlertDialogFooter,
    AlertDialogHeader,
    AlertDialogTitle,
    Plus,
    Crown,
    MoreVertical,
    Edit,
    Copy,
    Trash2,
    BookOpen
  },
  props: {
    chapters: {
      type: Array,
      default: () => []
    },
    currentChapterId: {
      type: [String, Number],
      default: null
    },
    isLoading: {
      type: Boolean,
      default: false
    }
  },
  emits: [
    'chapter-select',
    'chapter-add',
    'chapter-delete',
    'chapter-update',
    'chapter-duplicate',
    'premium-toggle'
  ],
  data() {
    return {
      editingChapter: null,
      editingTitle: '',
      isDeleteDialogOpen: false,
      chapterToDelete: null,
      
      // Virtual scrolling configuration
      itemHeight: virtualScrollPresets.chapters.itemHeight,
      containerHeight: virtualScrollPresets.chapters.containerHeight
    };
  },
  
  setup() {
    // Initialize virtual scrolling
    const virtualScrolling = useVirtualScrolling(virtualScrollPresets.chapters);
    
    return {
      virtualScrolling
    };
  },
  
  computed: {
    visibleChapters() {
      // Use virtual scrolling if enabled, otherwise show all chapters
      return this.virtualScrolling.isEnabled 
        ? this.virtualScrolling.visibleItems 
        : this.chapters;
    }
  },
  
  watch: {
    chapters: {
      handler(newChapters) {
        // Update virtual scrolling items when chapters change
        this.virtualScrolling.setItems(newChapters || []);
      },
      immediate: true
    }
  },
  methods: {
    // Chapter selection
    isActiveChapter(chapter) {
      const chapterId = chapter.chapterId || chapter._id;
      return chapterId === this.currentChapterId;
    },

    selectChapter(chapter) {
      const chapterId = chapter.chapterId || chapter._id;
      if (chapterId !== this.currentChapterId) {
        this.$emit('chapter-select', chapterId);
      }
    },

    // Chapter CRUD operations
    handleAddChapter() {
      this.$emit('chapter-add');
    },

    confirmDeleteChapter(chapter) {
      this.chapterToDelete = chapter;
      this.isDeleteDialogOpen = true;
    },

    handleDeleteChapter() {
      if (this.chapterToDelete) {
        const chapterId = this.chapterToDelete.chapterId || this.chapterToDelete._id;
        this.$emit('chapter-delete', chapterId);
        this.cancelDelete();
      }
    },

    cancelDelete() {
      this.isDeleteDialogOpen = false;
      this.chapterToDelete = null;
    },

    duplicateChapter(chapter) {
      this.$emit('chapter-duplicate', chapter);
    },

    // Title editing
    startEditTitle(chapter) {
      const chapterId = chapter.chapterId || chapter._id;
      this.editingChapter = chapterId;
      this.editingTitle = chapter.title || '';
      
      // Focus input in next tick
      this.$nextTick(() => {
        const input = this.$refs.titleInput;
        if (input && input.$el) {
          input.$el.focus();
          input.$el.select();
        }
      });
    },

    saveChapterTitle(chapter) {
      if (this.editingTitle.trim() !== chapter.title) {
        const chapterId = chapter.chapterId || chapter._id;
        this.$emit('chapter-update', {
          chapterId,
          field: 'title',
          value: this.editingTitle.trim()
        });
      }
      this.cancelEditTitle();
    },

    cancelEditTitle() {
      this.editingChapter = null;
      this.editingTitle = '';
    },

    // Premium toggle
    togglePremium(chapter) {
      const chapterId = chapter.chapterId || chapter._id;
      this.$emit('premium-toggle', {
        chapterId,
        isPremium: !chapter.isPremium
      });
    },

    // Utility methods
    getWordCount(chapter) {
      if (!chapter.content) return 0;
      
      // Remove HTML tags and count words
      const text = chapter.content.replace(/<[^>]*>/g, '').trim();
      return text ? text.split(/\s+/).length : 0;
    },

    formatDate(dateString) {
      if (!dateString) return '';
      
      try {
        const date = new Date(dateString);
        const now = new Date();
        const diffMs = now - date;
        const diffMins = Math.floor(diffMs / (1000 * 60));
        const diffHours = Math.floor(diffMs / (1000 * 60 * 60));
        const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24));

        if (diffMins < 1) return 'Vừa xong';
        if (diffMins < 60) return `${diffMins} phút trước`;
        if (diffHours < 24) return `${diffHours} giờ trước`;
        if (diffDays < 7) return `${diffDays} ngày trước`;
        
        return date.toLocaleDateString('vi-VN');
      } catch (error) {
        return '';
      }
    },

    // Virtual scrolling event handler
    handleScroll(event) {
      this.virtualScrolling.handleScroll(event);
    },

    // Scroll to active chapter
    scrollToActiveChapter() {
      if (!this.currentChapterId) return;
      
      const activeIndex = this.chapters.findIndex(chapter => {
        const chapterId = chapter.chapterId || chapter._id;
        return chapterId === this.currentChapterId;
      });
      
      if (activeIndex !== -1) {
        this.virtualScrolling.smoothScrollToItem(activeIndex);
      }
    }
  },

  mounted() {
    // Set container reference for virtual scrolling
    this.virtualScrolling.containerRef = this.$refs.chapterListContainer;
    
    // Scroll to active chapter after mount
    this.$nextTick(() => {
      this.scrollToActiveChapter();
    });
  }

};
</script>

<style scoped>
.chapter-manager {
  background-color: white;
  border-radius: 0.5rem;
  border: 1px solid #e5e7eb;
}

.chapter-item {
  border-bottom: 1px solid #f3f4f6;
  cursor: pointer;
  transition: background-color 0.15s ease-in-out;
}

.chapter-item:hover {
  background-color: #f9fafb;
}

.chapter-item:last-child {
  border-bottom: none;
}

.chapter-active {
  background-color: #eff6ff;
  border-left: 4px solid #3b82f6;
}

.chapter-premium {
  background: linear-gradient(to right, #fefce8, transparent);
}

.chapter-active.chapter-premium {
  background: linear-gradient(to right, #eff6ff, #fefce8, #eff6ff);
}

/* Scrollbar styling */
.chapter-manager ::-webkit-scrollbar {
  width: 6px;
}

.chapter-manager ::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.chapter-manager ::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.chapter-manager ::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>
