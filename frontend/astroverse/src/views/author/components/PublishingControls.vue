<template>
  <div class="publishing-controls">
    <!-- Status Indicators -->
    <div class="flex items-center gap-4 mb-6">
      <!-- Save Status -->
      <div class="flex items-center gap-2">
        <div
          class="status-indicator"
          :class="saveStatus.class"
        >
          <component
            :is="saveStatus.icon"
            class="h-4 w-4"
          />
          <span class="text-sm font-medium">{{ saveStatus.text }}</span>
        </div>
      </div>

      <!-- Auto-save Indicator -->
      <div v-if="autoSaveEnabled" class="flex items-center gap-2 text-sm text-gray-500">
        <Clock class="h-4 w-4" />
        <span>Tự động lưu</span>
      </div>

      <!-- Last Saved -->
      <div v-if="lastSaved" class="text-sm text-gray-500">
        Lưu lần cuối: {{ formatTime(lastSaved) }}
      </div>
    </div>

    <!-- Action Buttons -->
    <div class="flex items-center justify-between">
      <!-- Left Actions -->
      <div class="flex items-center gap-3">
        <!-- Save Draft Button -->
        <Button
          @click="handleSave"
          :disabled="isSaving || !isDirty"
          variant="outline"
          class="flex items-center gap-2"
        >
          <Save class="h-4 w-4" />
          <span v-if="isSaving">Đang lưu...</span>
          <span v-else>Lưu nháp</span>
        </Button>

        <!-- Preview Button -->
        <Button
          @click="handlePreview"
          :disabled="!hasContent"
          variant="outline"
          class="flex items-center gap-2"
        >
          <Eye class="h-4 w-4" />
          Xem trước
        </Button>

        <!-- Recover Button -->
        <Button
          v-if="canRecover"
          @click="handleRecover"
          variant="outline"
          class="flex items-center gap-2 text-orange-600 border-orange-300 hover:bg-orange-50"
        >
          <RotateCcw class="h-4 w-4" />
          Khôi phục
        </Button>
      </div>

      <!-- Right Actions -->
      <div class="flex items-center gap-3">
        <!-- Publish Settings -->
        <Popover :open="isPublishSettingsOpen" @update:open="isPublishSettingsOpen = $event">
          <PopoverTrigger as-child>
            <Button
              variant="outline"
              class="flex items-center gap-2"
            >
              <Settings class="h-4 w-4" />
              Cài đặt xuất bản
            </Button>
          </PopoverTrigger>
          <PopoverContent class="w-80 p-4">
            <div class="space-y-4">
              <div>
                <Label class="text-sm font-medium">Trạng thái</Label>
                <select
                  v-model="localPublishConfig.status"
                  class="w-full mt-1 p-2 border border-gray-300 rounded-md text-sm"
                >
                  <option value="draft">Nháp</option>
                  <option value="published">Đã xuất bản</option>
                  <option value="scheduled">Lên lịch</option>
                </select>
              </div>

              <div>
                <Label class="text-sm font-medium">Hiển thị</Label>
                <select
                  v-model="localPublishConfig.visibility"
                  class="w-full mt-1 p-2 border border-gray-300 rounded-md text-sm"
                >
                  <option value="public">Công khai</option>
                  <option value="private">Riêng tư</option>
                  <option value="unlisted">Không liệt kê</option>
                </select>
              </div>

              <div v-if="localPublishConfig.status === 'scheduled'">
                <Label class="text-sm font-medium">Thời gian xuất bản</Label>
                <input
                  v-model="localPublishConfig.scheduledDate"
                  type="datetime-local"
                  class="w-full mt-1 p-2 border border-gray-300 rounded-md text-sm"
                />
              </div>

              <div class="flex items-center gap-2">
                <input
                  id="enable-comments"
                  v-model="localPublishConfig.allowComments"
                  type="checkbox"
                  class="h-4 w-4 text-blue-600 rounded"
                />
                <Label for="enable-comments" class="text-sm">Cho phép bình luận</Label>
              </div>

              <div class="flex items-center gap-2">
                <input
                  id="enable-notifications"
                  v-model="localPublishConfig.notifyFollowers"
                  type="checkbox"
                  class="h-4 w-4 text-blue-600 rounded"
                />
                <Label for="enable-notifications" class="text-sm">Thông báo người theo dõi</Label>
              </div>

              <div class="flex justify-end gap-2 pt-2 border-t">
                <Button
                  size="sm"
                  variant="outline"
                  @click="resetPublishSettings"
                >
                  Đặt lại
                </Button>
                <Button
                  size="sm"
                  @click="savePublishSettings"
                >
                  Lưu cài đặt
                </Button>
              </div>
            </div>
          </PopoverContent>
        </Popover>

        <!-- Publish Button -->
        <Button
          @click="handlePublish"
          :disabled="isPublishing || !canPublish"
          class="flex items-center gap-2 bg-blue-600 hover:bg-blue-700"
        >
          <Send class="h-4 w-4" />
          <span v-if="isPublishing">Đang xuất bản...</span>
          <span v-else>{{ publishButtonText }}</span>
        </Button>
      </div>
    </div>

    <!-- Publishing Progress -->
    <div v-if="publishingProgress" class="mt-4">
      <div class="bg-blue-50 border border-blue-200 rounded-lg p-4">
        <div class="flex items-center gap-3">
          <div class="animate-spin rounded-full h-5 w-5 border-b-2 border-blue-600"></div>
          <div class="flex-1">
            <p class="text-sm font-medium text-blue-900">{{ publishingProgress.message }}</p>
            <div class="w-full bg-blue-200 rounded-full h-2 mt-2">
              <div
                class="bg-blue-600 h-2 rounded-full transition-all duration-300"
                :style="{ width: `${publishingProgress.percent}%` }"
              ></div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Validation Errors -->
    <div v-if="validationErrors.length > 0" class="mt-4">
      <div class="bg-red-50 border border-red-200 rounded-lg p-4">
        <div class="flex items-start gap-3">
          <AlertTriangle class="h-5 w-5 text-red-600 mt-0.5" />
          <div>
            <h4 class="text-sm font-medium text-red-900 mb-2">
              Cần khắc phục các lỗi sau trước khi xuất bản:
            </h4>
            <ul class="text-sm text-red-700 space-y-1">
              <li v-for="error in validationErrors" :key="error">
                • {{ error }}
              </li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { Button } from '../../../components/ui/button';
import { Label } from '../../../components/ui/label';
import { Popover, PopoverContent, PopoverTrigger } from '../../../components/ui/popover';
import {
  Save,
  Eye,
  Send,
  Settings,
  Clock,
  RotateCcw,
  AlertTriangle,
  CheckCircle,
  XCircle,
  Loader
} from 'lucide-vue-next';

export default {
  name: 'PublishingControls',
  components: {
    Button,
    Label,
    Popover,
    PopoverContent,
    PopoverTrigger,
    Save,
    Eye,
    Send,
    Settings,
    Clock,
    RotateCcw,
    AlertTriangle,
    CheckCircle,
    XCircle,
    Loader
  },
  props: {
    isDirty: {
      type: Boolean,
      default: false
    },
    isSaving: {
      type: Boolean,
      default: false
    },
    isPublishing: {
      type: Boolean,
      default: false
    },
    hasContent: {
      type: Boolean,
      default: false
    },
    canRecover: {
      type: Boolean,
      default: false
    },
    canPublish: {
      type: Boolean,
      default: true
    },
    lastSaved: {
      type: [Date, String],
      default: null
    },
    autoSaveEnabled: {
      type: Boolean,
      default: true
    },
    publishConfig: {
      type: Object,
      default: () => ({
        status: 'draft',
        visibility: 'public',
        scheduledDate: null,
        allowComments: true,
        notifyFollowers: true
      })
    },
    validationErrors: {
      type: Array,
      default: () => []
    },
    publishingProgress: {
      type: Object,
      default: null
    }
  },
  emits: [
    'save',
    'publish',
    'preview',
    'recover',
    'update-publish-config'
  ],
  data() {
    return {
      isPublishSettingsOpen: false,
      localPublishConfig: { ...this.publishConfig }
    };
  },
  computed: {
    saveStatus() {
      if (this.isSaving) {
        return {
          text: 'Đang lưu...',
          class: 'bg-blue-100 text-blue-700 border-blue-300',
          icon: 'Loader'
        };
      }
      
      if (this.isDirty) {
        return {
          text: 'Chưa lưu',
          class: 'bg-orange-100 text-orange-700 border-orange-300',
          icon: 'XCircle'
        };
      }
      
      return {
        text: 'Đã lưu',
        class: 'bg-green-100 text-green-700 border-green-300',
        icon: 'CheckCircle'
      };
    },

    publishButtonText() {
      switch (this.localPublishConfig.status) {
        case 'published':
          return 'Cập nhật';
        case 'scheduled':
          return 'Lên lịch';
        default:
          return 'Xuất bản';
      }
    }
  },
  watch: {
    publishConfig: {
      handler(newConfig) {
        this.localPublishConfig = { ...newConfig };
      },
      deep: true,
      immediate: true
    }
  },
  methods: {
    handleSave() {
      this.$emit('save');
    },

    handlePublish() {
      // Validate before publishing
      if (this.validationErrors.length > 0) {
        return;
      }
      
      this.$emit('publish', { ...this.localPublishConfig });
    },

    handlePreview() {
      this.$emit('preview');
    },

    handleRecover() {
      this.$emit('recover');
    },

    savePublishSettings() {
      this.$emit('update-publish-config', { ...this.localPublishConfig });
      this.isPublishSettingsOpen = false;
    },

    resetPublishSettings() {
      this.localPublishConfig = {
        status: 'draft',
        visibility: 'public',
        scheduledDate: null,
        allowComments: true,
        notifyFollowers: true
      };
    },

    formatTime(timestamp) {
      if (!timestamp) return '';
      
      try {
        const date = new Date(timestamp);
        const now = new Date();
        const diffMs = now - date;
        const diffMins = Math.floor(diffMs / (1000 * 60));

        if (diffMins < 1) return 'vừa xong';
        if (diffMins < 60) return `${diffMins} phút trước`;
        
        const diffHours = Math.floor(diffMs / (1000 * 60 * 60));
        if (diffHours < 24) return `${diffHours} giờ trước`;
        
        return date.toLocaleString('vi-VN');
      } catch (error) {
        return '';
      }
    }
  }
};
</script>

<style scoped>
.publishing-controls {
  background-color: white;
  border-top: 1px solid #e5e7eb;
  padding: 1rem;
}

.status-indicator {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.25rem 0.75rem;
  border-radius: 9999px;
  border: 1px solid;
  font-size: 0.875rem;
}

/* Custom scrollbar for popover content */
.popover-content ::-webkit-scrollbar {
  width: 4px;
}

.popover-content ::-webkit-scrollbar-track {
  background: #f1f1f1;
}

.popover-content ::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 2px;
}
</style>
