<template>
  <div class="quill-editor-container">
    <!-- Loading overlay -->
    <div v-if="isLoading" class="absolute inset-0 bg-white bg-opacity-75 flex items-center justify-center z-10">
      <div class="text-center">
        <div class="animate-spin rounded-full h-8 w-8 border-b-2 border-blue-500 mx-auto mb-2"></div>
        <p class="text-sm text-gray-600">Đang tải nội dung...</p>
      </div>
    </div>

    <!-- Quill Editor Container -->
    <div 
      ref="quillContainer" 
      class="quill-editor"
      :class="{ 'opacity-50': isLoading }"
    ></div>

    <!-- Word Count Display -->
    <div class="mt-2 text-sm text-gray-500 flex justify-between">
      <span>Số từ: {{ wordCount }}</span>
      <span v-if="lastSaved">Lưu lần cuối: {{ lastSaved }}</span>
    </div>
  </div>
</template>

<script>
import { markRaw } from 'vue';
import Quill from "quill";
import "quill/dist/quill.snow.css";
import { debounce } from 'lodash-es';

export default {
  name: 'QuillEditor',
  props: {
    content: {
      type: String,
      default: ''
    },
    isLoading: {
      type: Boolean,
      default: false
    },
    placeholder: {
      type: String,
      default: 'Bắt đầu viết câu chuyện của bạn...'
    },
    readonly: {
      type: Boolean,
      default: false
    }
  },
  emits: ['content-change', 'ready'],
  data() {
    return {
      editor: { quill: null },
      wordCount: 0,
      lastSaved: null,
      debouncedContentChange: null,
      isInitialized: false
    };
  },
  watch: {
    content(newContent) {
      if (this.editor.quill && !this.isLoading) {
        this.updateEditorContent(newContent);
      }
    },
    isLoading(newValue) {
      if (this.editor.quill) {
        if (newValue) {
          this.editor.quill.disable();
        } else {
          this.editor.quill.enable();
        }
      }
    },
    readonly(newValue) {
      if (this.editor.quill) {
        if (newValue) {
          this.editor.quill.disable();
        } else {
          this.editor.quill.enable();
        }
      }
    }
  },
  mounted() {
    this.initializeQuill();
  },
  beforeUnmount() {
    this.cleanup();
  },
  methods: {
    initializeQuill() {
      if (!this.$refs.quillContainer) {
        console.error('Quill container ref not found');
        return;
      }

      // Initialize debounced function
      this.debouncedContentChange = debounce(this.emitContentChange, 500);

      // Quill configuration
      const quillConfig = {
        theme: 'snow',
        placeholder: this.placeholder,
        modules: {
          toolbar: [
            [{ 'header': [1, 2, 3, false] }],
            ['bold', 'italic', 'underline', 'strike'],
            [{ 'color': [] }, { 'background': [] }],
            [{ 'align': [] }],
            [{ 'list': 'ordered'}, { 'list': 'bullet' }],
            ['blockquote', 'code-block'],
            ['link'],
            ['clean']
          ]
        },
        readOnly: this.readonly
      };

      // Create Quill instance
      const quillInstance = new Quill(this.$refs.quillContainer, quillConfig);

      // Store as non-reactive
      this.editor.quill = markRaw(quillInstance);

      // Set initial content
      if (this.content) {
        this.updateEditorContent(this.content);
      }

      // Add event listeners
      this.setupEventListeners();

      // Mark as initialized
      this.isInitialized = true;
      this.$emit('ready', this.editor.quill);

      console.log('QuillEditor initialized successfully');
    },

    setupEventListeners() {
      if (!this.editor.quill) return;

      // Text change listener
      this.editor.quill.on('text-change', (delta, oldDelta, source) => {
        // Update word count immediately
        this.updateWordCount();

        // Emit content change with debouncing
        if (source === 'user') {
          const content = this.editor.quill.root.innerHTML;
          this.debouncedContentChange(content);
        }
      });

      // Selection change listener (optional)
      this.editor.quill.on('selection-change', (range, oldRange, source) => {
        // Handle selection changes if needed
      });
    },

    updateEditorContent(newContent) {
      if (!this.editor.quill || !this.isInitialized) return;

      const currentContent = this.editor.quill.root.innerHTML;
      if (currentContent === newContent) return;

      try {
        // Disable editor during update
        this.editor.quill.disable();

        // Clear and set new content
        this.editor.quill.deleteText(0, this.editor.quill.getLength(), 'silent');
        
        this.$nextTick(() => {
          if (newContent && newContent !== '<p><br></p>') {
            // Use clipboard API for HTML content
            const clipboard = this.editor.quill.clipboard;
            const delta = clipboard.convert(newContent);
            this.editor.quill.setContents(delta, 'silent');
          }
          
          // Update word count
          this.updateWordCount();
          
          // Re-enable editor
          if (!this.readonly && !this.isLoading) {
            this.editor.quill.enable();
          }
        });
      } catch (error) {
        console.error('Error updating editor content:', error);
        // Re-enable editor on error
        if (!this.readonly && !this.isLoading) {
          this.editor.quill.enable();
        }
      }
    },

    updateWordCount() {
      if (this.editor.quill) {
        const text = this.editor.quill.getText().trim();
        this.wordCount = text ? text.split(/\s+/).length : 0;
      }
    },

    emitContentChange(content) {
      this.$emit('content-change', content);
      this.lastSaved = new Date().toLocaleTimeString();
    },

    // Public methods
    getContent() {
      return this.editor.quill ? this.editor.quill.root.innerHTML : '';
    },

    getText() {
      return this.editor.quill ? this.editor.quill.getText() : '';
    },

    getWordCount() {
      return this.wordCount;
    },

    focus() {
      if (this.editor.quill) {
        this.editor.quill.focus();
      }
    },

    blur() {
      if (this.editor.quill) {
        this.editor.quill.blur();
      }
    },

    cleanup() {
      // Cancel debounced functions
      if (this.debouncedContentChange) {
        this.debouncedContentChange.cancel();
        this.debouncedContentChange = null;
      }

      // Clean up Quill
      if (this.editor.quill) {
        try {
          this.editor.quill.off('text-change');
          this.editor.quill.off('selection-change');
          
          if (typeof this.editor.quill.disable === 'function') {
            this.editor.quill.disable();
          }
          
          this.editor.quill = null;
          console.log('QuillEditor cleaned up');
        } catch (error) {
          console.error('Error cleaning up QuillEditor:', error);
        }
      }
    }
  }
};
</script>

<style scoped>
.quill-editor-container {
  position: relative;
  min-height: 400px;
}

.quill-editor {
  min-height: 350px;
}

/* Quill editor styling */
:deep(.ql-editor) {
  min-height: 300px;
  font-size: 16px;
  line-height: 1.6;
}

:deep(.ql-toolbar) {
  border-top: 1px solid #ccc;
  border-left: 1px solid #ccc;
  border-right: 1px solid #ccc;
}

:deep(.ql-container) {
  border-bottom: 1px solid #ccc;
  border-left: 1px solid #ccc;
  border-right: 1px solid #ccc;
}

/* Loading state */
.opacity-50 {
  opacity: 0.5;
  pointer-events: none;
}
</style>
