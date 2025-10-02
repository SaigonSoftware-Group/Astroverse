# Tối ưu hóa Dashboard.vue và WritingPage.vue

## Phân tích hiện tại

### Dashboard.vue ✅ (Tối ưu tốt)
- **Kích thước**: 361 lines - hợp lý
- **API**: Composition API với `<script setup>` - hiệu quả
- **Thư viện**: Chart.js, vue-chartjs, lucide-vue-next
- **Data**: Static data, ít reactive overhead
- **Performance**: Tốt, không có vấn đề lớn

### WritingPage.vue ⚠️ (Cần tối ưu nghiêm trọng)
- **Kích thước**: 1800+ lines - quá lớn
- **API**: Options API - có thể cải thiện
- **Thư viện**: Quill.js, Vuex, UI components
- **Performance**: Có nhiều vấn đề nghiêm trọng

## Vấn đề hiệu suất nghiêm trọng

### 1. WritingPage.vue - Quill Editor Performance Issues

#### 🔴 Vấn đề 1: Không có Debouncing
```javascript
// HIỆN TẠI - Cập nhật Vuex trên mỗi keystroke
this.editor.quill.on('text-change', (delta, oldDelta, source) => {
    if (source === 'user' && this.currentChapter && this.isInitialized) {
        const newContent = this.editor.quill.root.innerHTML;
        if (this.currentChapter.content !== newContent) {
            this.updateChapterField({
                chapterId: this.currentChapterId,
                field: 'content',
                value: newContent
            });
        }
    }
});
```

#### ✅ Giải pháp: Implement Debouncing
```javascript
// TỐI ưU - Debounce Vuex updates
import { debounce } from 'lodash-es';

// Trong methods
debouncedUpdateChapter: debounce(function(chapterId, content) {
    this.updateChapterField({
        chapterId,
        field: 'content',
        value: content
    });
}, 500), // 500ms delay

// Trong initializeQuill()
this.editor.quill.on('text-change', (delta, oldDelta, source) => {
    // Update word count immediately (UI feedback)
    this.editorContentText = this.editor.quill.getText();
    
    // Debounce Vuex updates
    if (source === 'user' && this.currentChapter && this.isInitialized) {
        const newContent = this.editor.quill.root.innerHTML;
        if (this.currentChapter.content !== newContent) {
            this.debouncedUpdateChapter(this.currentChapterId, newContent);
        }
    }
});
```

#### 🔴 Vấn đề 2: Expensive isDirty Computation
```javascript
// HIỆN TẠI - Deep comparison chạy liên tục
isDirty() {
    // Deep comparisons on every render
    const descriptionDirty = this.novelDescriptionLocal !== (this.novel.description || "");
    const genresDirty = JSON.stringify([...this.selectedGenresLocal].sort()) !== 
                       JSON.stringify([...(this.novel.genreList || [])].sort());
    // ... more expensive operations
}
```

#### ✅ Giải pháp: Cached Computed với Dependencies
```javascript
// Tách thành các computed properties riêng biệt
isDescriptionDirty() {
    return this.novelDescriptionLocal !== (this.novel.description || "");
},
isGenresDirty() {
    if (!this.novel.genreList) return this.selectedGenresLocal.length > 0;
    return this.selectedGenresLocal.length !== this.novel.genreList.length ||
           !this.selectedGenresLocal.every(id => this.novel.genreList.includes(id));
},
isContentDirty() {
    if (!this.editor.quill || !this.currentChapter) return false;
    return (this.editor.quill.root.innerHTML || '') !== (this.currentChapter.content || '');
},
isDirty() {
    return this.isDescriptionDirty || this.isGenresDirty || this.isContentDirty;
}
```

### 2. Component Splitting Strategy

#### 🔴 Vấn đề: Monolithic Component (1800+ lines)

#### ✅ Giải pháp: Tách thành các components nhỏ
```
WritingPage.vue (Main container - 300-400 lines)
├── NovelMetadataEditor.vue (Title, description, genres - 200-300 lines)
├── ChapterManager.vue (Chapter list, CRUD operations - 300-400 lines)
├── QuillEditor.vue (Rich text editor wrapper - 200-300 lines)
├── PublishingControls.vue (Save, publish, status - 150-200 lines)
└── FileUploadDialog.vue (Image upload functionality - 100-150 lines)
```

### 3. Memory Management

#### 🔴 Vấn đề: Potential Memory Leaks
```javascript
// HIỆN TẠI - Cleanup không đầy đủ
beforeUnmount() {
    if (this.editor.quill) {
        this.editor.quill.disable();
        this.editor.quill = null;
    }
}
```

#### ✅ Giải pháp: Comprehensive Cleanup
```javascript
beforeUnmount() {
    // Clear debounced functions
    if (this.debouncedUpdateChapter) {
        this.debouncedUpdateChapter.cancel();
    }
    
    // Remove all Quill event listeners
    if (this.editor.quill) {
        this.editor.quill.off('text-change');
        this.editor.quill.off('selection-change');
        this.editor.quill.disable();
        this.editor.quill = null;
    }
    
    // Remove DOM event listeners
    window.removeEventListener('resize', this.calculateMainRowHeight);
    document.removeEventListener('click', this.handleClickOutside);
    
    // Clear any pending timeouts/intervals
    if (this.autoSaveTimer) {
        clearTimeout(this.autoSaveTimer);
    }
}
```

## Tối ưu hóa thư viện

### 1. Lazy Loading Components
```javascript
// Thay vì import tất cả components
import { AlertDialog, AlertDialogAction, ... } from '../../components/ui/alert';

// Sử dụng dynamic imports
const AlertDialog = () => import('../../components/ui/alert/AlertDialog.vue');
const QuillEditor = () => import('./components/QuillEditor.vue');
```

### 2. Bundle Optimization
```javascript
// Trong vite.config.js
export default defineConfig({
  build: {
    rollupOptions: {
      output: {
        manualChunks: {
          'quill': ['quill'],
          'chart': ['chart.js', 'vue-chartjs'],
          'ui': ['lucide-vue-next', './src/components/ui']
        }
      }
    }
  }
});
```

### 3. Virtual Scrolling cho Chapter List
```javascript
// Nếu có nhiều chapters, sử dụng virtual scrolling
import { RecycleScroller } from 'vue-virtual-scroller';

// Trong template
<RecycleScroller
  class="scroller"
  :items="chapters"
  :item-size="60"
  key-field="id"
  v-slot="{ item }"
>
  <ChapterItem :chapter="item" />
</RecycleScroller>
```

## Migration Plan

### Phase 1: Critical Performance Fixes (1-2 days)
1. ✅ Implement debouncing for Quill editor
2. ✅ Optimize isDirty computation
3. ✅ Fix memory leaks

### Phase 2: Component Refactoring (3-5 days)
1. ✅ Extract QuillEditor component
2. ✅ Extract NovelMetadataEditor component
3. ✅ Extract ChapterManager component

### Phase 3: Advanced Optimizations (2-3 days)
1. ✅ Implement lazy loading
2. ✅ Add virtual scrolling if needed
3. ✅ Bundle optimization

## Estimated Performance Improvements

### WritingPage.vue
- **Initial Load**: 30-40% faster (component splitting + lazy loading)
- **Typing Performance**: 60-80% improvement (debouncing)
- **Memory Usage**: 40-50% reduction (proper cleanup)
- **Bundle Size**: 20-30% smaller (code splitting)

### Dashboard.vue
- **Current Performance**: Already good ✅
- **Minor Improvements**: 5-10% (lazy loading charts)

## Implementation Priority

### 🔴 High Priority (Critical)
1. Debounce Quill editor updates
2. Optimize isDirty computation
3. Fix memory leaks

### 🟡 Medium Priority (Important)
1. Component splitting
2. Lazy loading
3. Bundle optimization

### 🟢 Low Priority (Nice to have)
1. Virtual scrolling
2. Advanced caching
3. Service worker for offline editing

## Code Quality Improvements

### 1. TypeScript Migration
```typescript
// Migrate to TypeScript for better type safety
interface Chapter {
  id: string;
  title: string;
  content: string;
  isPremium: boolean;
}

interface Novel {
  id: string;
  title: string;
  description: string;
  genreList: string[];
  chapters: Chapter[];
}
```

### 2. Composition API Migration
```javascript
// Migrate WritingPage.vue to Composition API
<script setup lang="ts">
import { ref, computed, watch, onMounted, onUnmounted } from 'vue';
import { useQuillEditor } from './composables/useQuillEditor';
import { useNovelState } from './composables/useNovelState';

const { editor, initializeEditor, updateContent } = useQuillEditor();
const { novel, chapters, isDirty, saveNovel } = useNovelState();
</script>
```

### 3. Custom Composables
```javascript
// composables/useQuillEditor.js
export function useQuillEditor() {
  const editor = ref(null);
  const content = ref('');
  
  const debouncedUpdate = debounce((newContent) => {
    // Update logic
  }, 500);
  
  const initializeEditor = () => {
    // Quill initialization
  };
  
  return {
    editor,
    content,
    initializeEditor,
    debouncedUpdate
  };
}
```

## Monitoring và Metrics

### 1. Performance Monitoring
```javascript
// Add performance monitoring
const performanceObserver = new PerformanceObserver((list) => {
  for (const entry of list.getEntries()) {
    if (entry.name.includes('quill') || entry.name.includes('vuex')) {
      console.log(`${entry.name}: ${entry.duration}ms`);
    }
  }
});

performanceObserver.observe({ entryTypes: ['measure'] });
```

### 2. Bundle Analysis
```bash
# Analyze bundle size
npm run build -- --analyze
```

## Kết luận

WritingPage.vue cần được tối ưu hóa nghiêm trọng, đặc biệt là:
1. **Debouncing** cho Quill editor (ưu tiên cao nhất)
2. **Component splitting** để giảm complexity
3. **Memory management** để tránh leaks

Dashboard.vue đã được tối ưu tốt và chỉ cần những cải thiện nhỏ.

Việc implement các tối ưu hóa này sẽ cải thiện đáng kể hiệu suất và trải nghiệm người dùng.
