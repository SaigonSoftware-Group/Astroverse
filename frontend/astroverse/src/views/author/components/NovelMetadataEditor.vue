<template>
  <div class="novel-metadata-editor">
    <!-- Novel Title -->
    <div class="mb-6">
      <Label for="novel-title" class="text-sm font-medium text-gray-700 mb-2 block">
        Tiêu đề tác phẩm *
      </Label>
      <Input
        id="novel-title"
        v-model="localTitle"
        placeholder="Nhập tiêu đề tác phẩm..."
        class="w-full"
        :class="{ 'border-red-500': titleError }"
        @blur="validateTitle"
      />
      <p v-if="titleError" class="text-red-500 text-xs mt-1">{{ titleError }}</p>
    </div>

    <!-- Novel Description -->
    <div class="mb-6">
      <Label for="novel-description" class="text-sm font-medium text-gray-700 mb-2 block">
        Mô tả tác phẩm *
      </Label>
      <Textarea
        id="novel-description"
        v-model="localDescription"
        placeholder="Mô tả ngắn gọn về tác phẩm của bạn..."
        class="w-full min-h-[120px] resize-none"
        :maxlength="maxDescriptionLength"
        @input="autoGrowTextarea"
        @blur="validateDescription"
      />
      <div class="flex justify-between items-center mt-1">
        <p v-if="descriptionError" class="text-red-500 text-xs">{{ descriptionError }}</p>
        <p class="text-xs text-gray-500 ml-auto">
          {{ localDescription.length }}/{{ maxDescriptionLength }}
        </p>
      </div>
    </div>

    <!-- Genre Selection -->
    <div class="mb-6">
      <Label class="text-sm font-medium text-gray-700 mb-2 block">
        Thể loại *
      </Label>
      <div class="relative">
        <Popover :open="isGenreDropdownOpen" @update:open="isGenreDropdownOpen = $event">
          <PopoverTrigger as-child>
            <Button
              variant="outline"
              role="combobox"
              :aria-expanded="isGenreDropdownOpen"
              class="w-full justify-between"
            >
              <span v-if="selectedGenres.length === 0" class="text-gray-500">
                Chọn thể loại...
              </span>
              <span v-else class="truncate">
                {{ selectedGenresText }}
              </span>
              <ChevronsUpDown class="ml-2 h-4 w-4 shrink-0 opacity-50" />
            </Button>
          </PopoverTrigger>
          <PopoverContent class="w-full p-0">
            <div class="max-h-60 overflow-auto">
              <div class="p-2">
                <div class="space-y-1">
                  <div
                    v-for="genre in sortedGenres"
                    :key="genre.id"
                    class="flex items-center space-x-2 p-2 hover:bg-gray-100 rounded cursor-pointer"
                    @click="toggleGenre(genre.id)"
                  >
                    <input
                      type="checkbox"
                      :checked="selectedGenres.includes(genre.id)"
                      class="h-4 w-4 text-blue-600 rounded"
                      @click.stop
                    />
                    <span class="text-sm">{{ genre.name }}</span>
                  </div>
                </div>
              </div>
              <div class="border-t p-2">
                <Button
                  variant="ghost"
                  size="sm"
                  class="w-full text-blue-600"
                  @click="openAddGenreDialog"
                >
                  + Thêm thể loại mới
                </Button>
              </div>
            </div>
          </PopoverContent>
        </Popover>
      </div>
      <p v-if="genreError" class="text-red-500 text-xs mt-1">{{ genreError }}</p>
      
      <!-- Selected Genres Display -->
      <div v-if="selectedGenres.length > 0" class="mt-2 flex flex-wrap gap-2">
        <span
          v-for="genreId in selectedGenres"
          :key="genreId"
          class="inline-flex items-center px-2 py-1 rounded-full text-xs font-medium bg-blue-100 text-blue-800"
        >
          {{ getGenreName(genreId) }}
          <button
            @click="removeGenre(genreId)"
            class="ml-1 text-blue-600 hover:text-blue-800"
          >
            ×
          </button>
        </span>
      </div>
    </div>

    <!-- Cover Image Upload -->
    <div class="mb-6">
      <Label class="text-sm font-medium text-gray-700 mb-2 block">
        Ảnh bìa
      </Label>
      <div class="flex items-start space-x-4">
        <!-- Current Cover Preview -->
        <div v-if="coverImageUrl" class="flex-shrink-0">
          <img
            :src="coverImageUrl"
            alt="Cover preview"
            class="w-24 h-32 object-cover rounded border"
          />
        </div>
        
        <!-- Upload Controls -->
        <div class="flex-1">
          <input
            ref="fileInput"
            type="file"
            accept="image/*"
            class="hidden"
            @change="handleFileUpload"
          />
          <Button
            variant="outline"
            @click="$refs.fileInput.click()"
            :disabled="isUploading"
            class="mb-2"
          >
            <span v-if="isUploading">Đang tải lên...</span>
            <span v-else>{{ coverImageUrl ? 'Thay đổi ảnh bìa' : 'Tải lên ảnh bìa' }}</span>
          </Button>
          <p class="text-xs text-gray-500">
            Định dạng: JPG, PNG. Kích thước tối đa: 5MB
          </p>
          <p v-if="uploadError" class="text-red-500 text-xs mt-1">{{ uploadError }}</p>
        </div>
      </div>
    </div>

    <!-- Add Genre Dialog -->
    <AlertDialog :open="isAddGenreDialogOpen" @update:open="isAddGenreDialogOpen = $event">
      <AlertDialogContent>
        <AlertDialogHeader>
          <AlertDialogTitle>Thêm thể loại mới</AlertDialogTitle>
          <AlertDialogDescription>
            Tạo thể loại mới cho tác phẩm của bạn
          </AlertDialogDescription>
        </AlertDialogHeader>
        
        <div class="space-y-4">
          <div>
            <Label for="genre-name">Tên thể loại *</Label>
            <Input
              id="genre-name"
              v-model="newGenre.name"
              placeholder="Nhập tên thể loại..."
              class="mt-1"
            />
          </div>
          <div>
            <Label for="genre-description">Mô tả</Label>
            <Textarea
              id="genre-description"
              v-model="newGenre.description"
              placeholder="Mô tả ngắn về thể loại..."
              class="mt-1"
            />
          </div>
        </div>

        <AlertDialogFooter>
          <AlertDialogCancel @click="closeAddGenreDialog">Hủy</AlertDialogCancel>
          <AlertDialogAction
            @click="handleAddGenre"
            :disabled="!newGenre.name.trim()"
          >
            Thêm thể loại
          </AlertDialogAction>
        </AlertDialogFooter>
      </AlertDialogContent>
    </AlertDialog>
  </div>
</template>

<script>
import { Input } from '../../../components/ui/input';
import { Textarea } from '../../../components/ui/textarea';
import { Label } from '../../../components/ui/label';
import { Button } from '../../../components/ui/button';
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
import { ChevronsUpDown } from 'lucide-vue-next';

export default {
  name: 'NovelMetadataEditor',
  components: {
    Input,
    Textarea,
    Label,
    Button,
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
    ChevronsUpDown,
  },
  props: {
    title: {
      type: String,
      default: ''
    },
    description: {
      type: String,
      default: ''
    },
    genres: {
      type: Array,
      default: () => []
    },
    availableGenres: {
      type: Array,
      default: () => []
    },
    coverImageUrl: {
      type: String,
      default: ''
    },
    maxDescriptionLength: {
      type: Number,
      default: 1500
    }
  },
  emits: [
    'update:title',
    'update:description', 
    'update:genres',
    'cover-upload',
    'add-genre'
  ],
  data() {
    return {
      localTitle: '',
      localDescription: '',
      selectedGenres: [],
      isGenreDropdownOpen: false,
      isAddGenreDialogOpen: false,
      isUploading: false,
      
      // Validation errors
      titleError: '',
      descriptionError: '',
      genreError: '',
      uploadError: '',
      
      // New genre form
      newGenre: {
        name: '',
        description: ''
      }
    };
  },
  computed: {
    sortedGenres() {
      return [...this.availableGenres].sort((a, b) => a.name.localeCompare(b.name));
    },
    
    selectedGenresText() {
      if (this.selectedGenres.length === 0) return '';
      if (this.selectedGenres.length === 1) {
        return this.getGenreName(this.selectedGenres[0]);
      }
      return `${this.selectedGenres.length} thể loại đã chọn`;
    }
  },
  watch: {
    title: {
      handler(newVal) {
        this.localTitle = newVal || '';
      },
      immediate: true
    },
    description: {
      handler(newVal) {
        this.localDescription = newVal || '';
      },
      immediate: true
    },
    genres: {
      handler(newVal) {
        this.selectedGenres = [...(newVal || [])];
      },
      immediate: true
    },
    localTitle(newVal) {
      this.titleError = '';
      this.$emit('update:title', newVal);
    },
    localDescription(newVal) {
      this.descriptionError = '';
      this.$emit('update:description', newVal);
    },
    selectedGenres(newVal) {
      this.genreError = '';
      this.$emit('update:genres', [...newVal]);
    }
  },
  methods: {
    // Validation methods
    validateTitle() {
      if (!this.localTitle.trim()) {
        this.titleError = 'Tiêu đề không được để trống';
        return false;
      }
      if (this.localTitle.length < 3) {
        this.titleError = 'Tiêu đề phải có ít nhất 3 ký tự';
        return false;
      }
      this.titleError = '';
      return true;
    },

    validateDescription() {
      if (!this.localDescription.trim()) {
        this.descriptionError = 'Mô tả không được để trống';
        return false;
      }
      if (this.localDescription.length < 10) {
        this.descriptionError = 'Mô tả phải có ít nhất 10 ký tự';
        return false;
      }
      this.descriptionError = '';
      return true;
    },

    validateGenres() {
      if (this.selectedGenres.length === 0) {
        this.genreError = 'Vui lòng chọn ít nhất một thể loại';
        return false;
      }
      this.genreError = '';
      return true;
    },

    // Public validation method
    validate() {
      const titleValid = this.validateTitle();
      const descriptionValid = this.validateDescription();
      const genresValid = this.validateGenres();
      
      return titleValid && descriptionValid && genresValid;
    },

    // Genre methods
    getGenreName(genreId) {
      const genre = this.availableGenres.find(g => g.id === genreId);
      return genre ? genre.name : 'Unknown';
    },

    toggleGenre(genreId) {
      const index = this.selectedGenres.indexOf(genreId);
      if (index > -1) {
        this.selectedGenres.splice(index, 1);
      } else {
        this.selectedGenres.push(genreId);
      }
    },

    removeGenre(genreId) {
      const index = this.selectedGenres.indexOf(genreId);
      if (index > -1) {
        this.selectedGenres.splice(index, 1);
      }
    },

    // Add genre dialog methods
    openAddGenreDialog() {
      this.isAddGenreDialogOpen = true;
      this.isGenreDropdownOpen = false;
    },

    closeAddGenreDialog() {
      this.isAddGenreDialogOpen = false;
      this.newGenre = { name: '', description: '' };
    },

    async handleAddGenre() {
      if (!this.newGenre.name.trim()) return;

      try {
        const genreData = {
          name: this.newGenre.name.trim(),
          description: this.newGenre.description.trim()
        };
        
        await this.$emit('add-genre', genreData);
        this.closeAddGenreDialog();
      } catch (error) {
        console.error('Error adding genre:', error);
      }
    },

    // File upload methods
    async handleFileUpload(event) {
      const file = event.target.files[0];
      if (!file) return;

      // Validate file
      if (!file.type.startsWith('image/')) {
        this.uploadError = 'Vui lòng chọn file ảnh';
        return;
      }

      if (file.size > 5 * 1024 * 1024) { // 5MB
        this.uploadError = 'File không được vượt quá 5MB';
        return;
      }

      this.isUploading = true;
      this.uploadError = '';

      try {
        const formData = new FormData();
        formData.append('file', file);
        
        await this.$emit('cover-upload', formData);
      } catch (error) {
        this.uploadError = 'Lỗi khi tải lên ảnh. Vui lòng thử lại.';
        console.error('Upload error:', error);
      } finally {
        this.isUploading = false;
        // Clear file input
        event.target.value = '';
      }
    },

    // Utility methods
    autoGrowTextarea(event) {
      const textarea = event.target;
      textarea.style.height = 'auto';
      textarea.style.height = textarea.scrollHeight + 'px';
    }
  }
};
</script>

<style scoped>
.novel-metadata-editor {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

/* Auto-growing textarea */
textarea {
  resize: none;
  overflow: hidden;
}
</style>
