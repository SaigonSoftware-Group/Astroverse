<script>
import { mapGetters, mapActions, mapState } from 'vuex';
import { useToast } from '../../components/ui/toast/use-toast';
import AccountMixin from '../../mixins/UserAccount/AccountMixin';
import { debounce } from 'lodash-es';
import { usePerformanceMonitoring, useComponentPerformance } from '../../composables/usePerformanceMonitoring';

// Lazy load extracted components for better performance
const QuillEditor = () => import('./components/QuillEditor.vue');
const NovelMetadataEditor = () => import('./components/NovelMetadataEditor.vue');
const ChapterManager = () => import('./components/ChapterManager.vue');
const PublishingControls = () => import('./components/PublishingControls.vue');

// Import services
import { 
    getNovelById, 
    getChaptersByNovelId, 
    createNovel, 
    updateNovelById, 
    createChapter, 
    updateChapterById, 
    uploadNovelImage 
} from '../../services/contentService';

export default {
    name: 'WritingPage',
    components: {
        QuillEditor,
        NovelMetadataEditor,
        ChapterManager,
        PublishingControls,
    },
    mixins: [AccountMixin],
    props: {
        novelIdFromProp: {
            type: [String, Number],
            default: null
        },
        isNew: {
            type: Boolean,
            default: false
        }
    },
    setup() {
        // Performance monitoring
        const performanceMonitoring = usePerformanceMonitoring({
            enableLogging: process.env.NODE_ENV === 'development',
            trackUserTiming: true,
            trackResourceTiming: true,
            trackMemoryUsage: true
        });
        
        const componentPerformance = useComponentPerformance('WritingPage');
        
        return {
            performanceMonitoring,
            componentPerformance
        };
    },

    data() {
        return {
            // Component state
            currentChapterId: null,
            isNewNovel: false,
            isInitialized: false,
            isChapterLoading: false,
            
            // Auto-save
            debouncedAutoSave: null,
            lastAutoSave: null,
            
            // UI state
            mainRowStyle: { height: 'calc(100vh - 150px)' },
            
            // Recovery
            initialNovelTimestamp: null,
            isRecoverDialogOpen: false,
            isRecovering: false,
            
            // Publishing
            publishingProgress: null,
            
            // Validation errors
            validationErrors: [],
        };
    },

    computed: {
        // Map Vuex state
        ...mapState('writing', {
            novel: 'novel',
            chapters: 'chapters',
            currentChapter: 'currentChapter',
            allGenres: 'allGenres',
            isLoading: 'isLoading',
            error: 'error'
        }),

        // Local computed properties
        currentAccountId() { 
            return this.$store.state.user?.accountId; 
        },
        
        currentAuthorName() { 
            return this.$store.state.user?.alias; 
        },

        // Optimized dirty checks
        isDescriptionDirty() {
            if (!this.isInitialized || !this.novel) return false;
            return this.novel.description !== (this.novel.originalDescription || '');
        },

        isGenresDirty() {
            if (!this.isInitialized || !this.novel) return false;
            const current = this.novel.genreList || [];
            const original = this.novel.originalGenreList || [];
            
            if (current.length !== original.length) return true;
            return !current.every(id => original.includes(id));
        },

        isContentDirty() {
            if (!this.isInitialized || !this.currentChapter) return false;
            return this.currentChapter.content !== (this.currentChapter.originalContent || '');
        },

        isDirty() {
            return this.isDescriptionDirty || this.isGenresDirty || this.isContentDirty;
        },

        // Recovery
        isRecoverEnabled() {
            return this.isInitialized && 
                   !this.isNewNovel && 
                   this.novel?.updated && 
                   this.initialNovelTimestamp &&
                   new Date(this.novel.updated).getTime() !== this.initialNovelTimestamp;
        },

        // Publishing
        canPublish() {
            return this.novel?.title?.trim() && 
                   this.novel?.description?.trim() && 
                   this.chapters?.length > 0 &&
                   this.validationErrors.length === 0;
        },

        hasContent() {
            return this.chapters?.length > 0 && 
                   this.chapters.some(chapter => chapter.content?.trim());
        },

        publishConfig() {
            return {
                status: this.novel?.status || 'draft',
                visibility: this.novel?.visibility || 'public',
                allowComments: this.novel?.allowComments ?? true,
                notifyFollowers: this.novel?.notifyFollowers ?? true
            };
        }
    },

    methods: {
        // Map Vuex actions
        ...mapActions('writing', [
            'fetchNovelById',
            'fetchChaptersByNovelId', 
            'saveNovel',
            'createNewNovel',
            'updateNovelField',
            'updateChapterField',
            'addChapter',
            'deleteChapter',
            'resetWritingState',
            'fetchAllGenresForWriting',
            'createNewGenreAndAddToNovel'
        ]),

        // Toast helper
        toast(options) { 
            useToast().toast(options); 
        },

        // Auto-save functionality
        async performAutoSave() {
            if (!this.isDirty || !this.isInitialized) return;
            
            try {
                console.log('🔄 Auto-saving...');
                await this.saveNovel();
                this.lastAutoSave = new Date();
                console.log('✅ Auto-save completed');
                
                this.toast({
                    title: 'Tự động lưu',
                    description: 'Nội dung đã được tự động lưu',
                    variant: 'default',
                    duration: 2000
                });
            } catch (error) {
                console.error('❌ Auto-save failed:', error);
            }
        },

        // Component initialization with performance tracking
        async createdInitialization() {
            this.componentPerformance.markStart('initialization');
            this.isInitialized = false;
            this.isNewNovel = this.isNew || this.$route.path.endsWith('/new');
            const novelIdParam = this.novelIdFromProp || this.$route.params.id;

            try {
                if (this.isNewNovel) {
                    this.componentPerformance.markStart('create-novel');
                    await this.createNewNovel();
                    this.componentPerformance.markEnd('create-novel');
                } else if (novelIdParam) {
                    console.log('📖 Loading novel ID:', novelIdParam);
                    this.componentPerformance.markStart('fetch-data');
                    await this.fetchNovelById(novelIdParam);
                    await this.fetchChaptersByNovelId(novelIdParam);
                    this.componentPerformance.markEnd('fetch-data');
                    
                    this.initialNovelTimestamp = this.novel?.updated ? 
                        new Date(this.novel.updated).getTime() : null;
                    
                    if (this.chapters?.length > 0) {
                        const firstChapterId = this.chapters[0].chapterId || this.chapters[0]._id;
                        this.currentChapterId = firstChapterId;
                    }
                }

                this.componentPerformance.markStart('fetch-genres');
                await this.fetchAllGenresForWriting();
                this.componentPerformance.markEnd('fetch-genres');
                
            } catch (error) {
                console.error('Initialization error:', error);
                this.toast({
                    title: 'Lỗi',
                    description: 'Không thể tải dữ liệu. Vui lòng thử lại.',
                    variant: 'destructive'
                });
            } finally {
                this.isInitialized = true;
                this.calculateMainRowHeight();
                this.componentPerformance.markEnd('initialization');
                this.componentPerformance.measureOperation('initialization');
                
                // Generate performance report in development
                if (process.env.NODE_ENV === 'development') {
                    setTimeout(() => {
                        const report = this.performanceMonitoring.generateReport();
                        console.log('📊 WritingPage Performance Report:', report);
                    }, 1000);
                }
            }
        },

        // Event handlers for components
        handleNovelTitleUpdate(title) {
            this.updateNovelField({ field: 'title', value: title });
            this.triggerAutoSave();
        },

        handleNovelDescriptionUpdate(description) {
            this.updateNovelField({ field: 'description', value: description });
            this.triggerAutoSave();
        },

        handleGenresUpdate(genres) {
            this.updateNovelField({ field: 'genreList', value: genres });
            this.triggerAutoSave();
        },

        async handleCoverUpload(formData) {
            try {
                const response = await uploadNovelImage(formData);
                let imageUrl = null;
                
                if (typeof response === 'string') {
                    imageUrl = response;
                } else if (response?.payload) {
                    imageUrl = response.payload;
                } else if (response?.data?.payload) {
                    imageUrl = response.data.payload;
                }

                if (imageUrl) {
                    let displayableImageUrl = imageUrl;
                    if (!imageUrl.startsWith('http')) {
                        displayableImageUrl = imageUrl.startsWith('/') 
                            ? `${window.location.origin}${imageUrl}` 
                            : `${window.location.origin}/${imageUrl}`;
                    }

                    this.updateNovelField({ field: 'coverArt', value: displayableImageUrl });
                    this.toast({
                        title: 'Thành công',
                        description: 'Ảnh bìa đã được tải lên và cập nhật',
                    });
                }
            } catch (error) {
                console.error('Cover upload error:', error);
                this.toast({
                    title: 'Lỗi',
                    description: 'Không thể tải lên ảnh bìa. Vui lòng thử lại.',
                    variant: 'destructive'
                });
            }
        },

        async handleAddGenre(genreData) {
            try {
                await this.createNewGenreAndAddToNovel(genreData);
                this.toast({
                    title: 'Thành công',
                    description: `Thể loại "${genreData.name}" đã được thêm`,
                });
            } catch (error) {
                console.error('Add genre error:', error);
                this.toast({
                    title: 'Lỗi',
                    description: 'Không thể thêm thể loại. Vui lòng thử lại.',
                    variant: 'destructive'
                });
            }
        },

        // Chapter management
        handleChapterSelect(chapterId) {
            if (chapterId !== this.currentChapterId) {
                this.currentChapterId = chapterId;
            }
        },

        async handleChapterAdd() {
            try {
                const newChapter = await this.addChapter();
                if (newChapter) {
                    const chapterId = newChapter.chapterId || newChapter._id;
                    this.currentChapterId = chapterId;
                    this.toast({
                        title: 'Thành công',
                        description: 'Đã thêm chương mới',
                    });
                }
            } catch (error) {
                console.error('Add chapter error:', error);
                this.toast({
                    title: 'Lỗi',
                    description: 'Không thể thêm chương. Vui lòng thử lại.',
                    variant: 'destructive'
                });
            }
        },

        async handleChapterDelete(chapterId) {
            try {
                await this.deleteChapter(chapterId);
                
                if (this.currentChapterId === chapterId) {
                    this.currentChapterId = this.chapters?.length > 0 ? 
                        (this.chapters[0].chapterId || this.chapters[0]._id) : null;
                }
                
                this.toast({
                    title: 'Thành công',
                    description: 'Đã xóa chương',
                });
            } catch (error) {
                console.error('Delete chapter error:', error);
                this.toast({
                    title: 'Lỗi',
                    description: 'Không thể xóa chương. Vui lòng thử lại.',
                    variant: 'destructive'
                });
            }
        },

        handleChapterUpdate(updateData) {
            this.updateChapterField(updateData);
            this.triggerAutoSave();
        },

        handlePremiumToggle(toggleData) {
            this.updateChapterField({
                chapterId: toggleData.chapterId,
                field: 'isPremium',
                value: toggleData.isPremium
            });
            this.triggerAutoSave();
        },

        // Editor events
        handleContentChange(content) {
            if (this.currentChapterId) {
                this.updateChapterField({
                    chapterId: this.currentChapterId,
                    field: 'content',
                    value: content
                });
                this.triggerAutoSave();
            }
        },

        // Publishing controls
        async handleSave() {
            try {
                await this.saveNovel();
                this.toast({
                    title: 'Thành công',
                    description: 'Đã lưu tác phẩm',
                });
            } catch (error) {
                console.error('Save error:', error);
                this.toast({
                    title: 'Lỗi',
                    description: 'Không thể lưu. Vui lòng thử lại.',
                    variant: 'destructive'
                });
            }
        },

        async handlePublish(publishConfig) {
            if (!this.canPublish) {
                this.validateForPublishing();
                return;
            }

            try {
                this.publishingProgress = {
                    message: 'Đang chuẩn bị xuất bản...',
                    percent: 20
                };

                Object.keys(publishConfig).forEach(key => {
                    this.updateNovelField({ field: key, value: publishConfig[key] });
                });

                this.publishingProgress = {
                    message: 'Đang lưu thay đổi...',
                    percent: 60
                };

                await this.saveNovel();

                this.publishingProgress = {
                    message: 'Hoàn thành xuất bản!',
                    percent: 100
                };

                setTimeout(() => {
                    this.publishingProgress = null;
                }, 2000);

                this.toast({
                    title: 'Thành công',
                    description: 'Tác phẩm đã được xuất bản',
                });
            } catch (error) {
                console.error('Publish error:', error);
                this.publishingProgress = null;
                this.toast({
                    title: 'Lỗi',
                    description: 'Không thể xuất bản. Vui lòng thử lại.',
                    variant: 'destructive'
                });
            }
        },

        handlePreview() {
            if (this.novel?.id) {
                const previewUrl = `/novel/${this.novel.id}/preview`;
                window.open(previewUrl, '_blank');
            }
        },

        async handleRecover() {
            try {
                this.isRecovering = true;
                await this.fetchNovelById(this.novel.id);
                await this.fetchChaptersByNovelId(this.novel.id);
                
                this.toast({
                    title: 'Thành công',
                    description: 'Đã khôi phục từ phiên bản đã lưu',
                });
            } catch (error) {
                console.error('Recovery error:', error);
                this.toast({
                    title: 'Lỗi',
                    description: 'Không thể khôi phục. Vui lòng thử lại.',
                    variant: 'destructive'
                });
            } finally {
                this.isRecovering = false;
            }
        },

        handlePublishConfigUpdate(config) {
            Object.keys(config).forEach(key => {
                this.updateNovelField({ field: key, value: config[key] });
            });
        },

        // Utility methods
        triggerAutoSave() {
            if (this.debouncedAutoSave) {
                this.debouncedAutoSave();
            }
        },

        validateForPublishing() {
            this.validationErrors = [];
            
            if (!this.novel?.title?.trim()) {
                this.validationErrors.push('Tiêu đề tác phẩm không được để trống');
            }
            
            if (!this.novel?.description?.trim()) {
                this.validationErrors.push('Mô tả tác phẩm không được để trống');
            }
            
            if (!this.novel?.genreList?.length) {
                this.validationErrors.push('Vui lòng chọn ít nhất một thể loại');
            }
            
            if (!this.chapters?.length) {
                this.validationErrors.push('Tác phẩm phải có ít nhất một chương');
            }
            
            const hasContent = this.chapters?.some(chapter => chapter.content?.trim());
            if (!hasContent) {
                this.validationErrors.push('Ít nhất một chương phải có nội dung');
            }
        },

        calculateMainRowHeight() {
            this.$nextTick(() => {
                const windowHeight = window.innerHeight;
                const headerHeight = 80;
                const footerHeight = 100;
                const padding = 40;
                
                this.mainRowStyle.height = `${windowHeight - headerHeight - footerHeight - padding}px`;
            });
        }
    },

    // Lifecycle hooks
    async created() {
        this.debouncedAutoSave = debounce(this.performAutoSave, 2000);
        this.resetWritingState();
        await this.createdInitialization();
    },

    mounted() {
        this.calculateMainRowHeight();
        window.addEventListener('resize', this.calculateMainRowHeight);
    },

    beforeUnmount() {
        if (this.debouncedAutoSave) {
            this.debouncedAutoSave.cancel();
            this.debouncedAutoSave = null;
        }
        
        window.removeEventListener('resize', this.calculateMainRowHeight);
    },

    watch: {
        error(newError) {
            if (newError) {
                this.toast({
                    title: 'Lỗi',
                    description: newError,
                    variant: 'destructive'
                });
            }
        }
    }
};
</script>

<template>
    <div class="writing-page bg-gray-50 min-h-screen">
        <!-- Main Content -->
        <div class="container mx-auto px-4 py-6" :style="mainRowStyle">
            <div class="grid grid-cols-1 lg:grid-cols-4 gap-6 h-full">
                
                <!-- Left Sidebar - Novel Metadata -->
                <div class="lg:col-span-1 space-y-6">
                    <div class="bg-white rounded-lg shadow-sm border p-6">
                        <h2 class="text-lg font-semibold mb-4">Thông tin tác phẩm</h2>
                        <NovelMetadataEditor
                            :title="novel?.title || ''"
                            :description="novel?.description || ''"
                            :genres="novel?.genreList || []"
                            :available-genres="allGenres || []"
                            :cover-image-url="novel?.coverArt || ''"
                            @update:title="handleNovelTitleUpdate"
                            @update:description="handleNovelDescriptionUpdate"
                            @update:genres="handleGenresUpdate"
                            @cover-upload="handleCoverUpload"
                            @add-genre="handleAddGenre"
                        />
                    </div>

                    <!-- Chapter Manager -->
                    <ChapterManager
                        :chapters="chapters || []"
                        :current-chapter-id="currentChapterId"
                        :is-loading="isLoading"
                        @chapter-select="handleChapterSelect"
                        @chapter-add="handleChapterAdd"
                        @chapter-delete="handleChapterDelete"
                        @chapter-update="handleChapterUpdate"
                        @premium-toggle="handlePremiumToggle"
                    />
                </div>

                <!-- Main Editor Area -->
                <div class="lg:col-span-3 flex flex-col">
                    <!-- Editor Header -->
                    <div class="bg-white rounded-lg shadow-sm border mb-4 p-4">
                        <div class="flex items-center justify-between">
                            <div>
                                <h1 class="text-xl font-semibold text-gray-900">
                                    {{ novel?.title || 'Tác phẩm mới' }}
                                </h1>
                                <p class="text-sm text-gray-500 mt-1">
                                    {{ currentChapter?.title || 'Chọn chương để chỉnh sửa' }}
                                </p>
                            </div>
                            <div class="text-sm text-gray-500">
                                Bởi {{ currentAuthorName }}
                            </div>
                        </div>
                    </div>

                    <!-- Quill Editor -->
                    <div class="flex-1 bg-white rounded-lg shadow-sm border">
                        <QuillEditor
                            :content="currentChapter?.content || ''"
                            :is-loading="isChapterLoading"
                            :readonly="!currentChapterId"
                            placeholder="Chọn một chương để bắt đầu viết..."
                            @content-change="handleContentChange"
                            @ready="(editor) => { /* Editor ready */ }"
                        />
                    </div>
                </div>
            </div>
        </div>

        <!-- Publishing Controls Footer -->
        <PublishingControls
            :is-dirty="isDirty"
            :is-saving="isLoading"
            :is-publishing="!!publishingProgress"
            :has-content="hasContent"
            :can-recover="isRecoverEnabled"
            :can-publish="canPublish"
            :last-saved="lastAutoSave"
            :auto-save-enabled="true"
            :publish-config="publishConfig"
            :validation-errors="validationErrors"
            :publishing-progress="publishingProgress"
            @save="handleSave"
            @publish="handlePublish"
            @preview="handlePreview"
            @recover="handleRecover"
            @update-publish-config="handlePublishConfigUpdate"
        />
    </div>
</template>

<style scoped>
.writing-page {
    min-height: 100vh;
}

.container {
    max-width: 1400px;
}

/* Responsive adjustments */
@media (max-width: 1024px) {
    .grid {
        grid-template-columns: 1fr;
    }
    
    .lg\:col-span-1,
    .lg\:col-span-3 {
        grid-column: span 1;
    }
}

/* Custom scrollbar */
:deep(.overflow-y-auto)::-webkit-scrollbar {
    width: 6px;
}

:deep(.overflow-y-auto)::-webkit-scrollbar-track {
    background: #f1f1f1;
    border-radius: 3px;
}

:deep(.overflow-y-auto)::-webkit-scrollbar-thumb {
    background: #c1c1c1;
    border-radius: 3px;
}

:deep(.overflow-y-auto)::-webkit-scrollbar-thumb:hover {
    background: #a8a8a8;
}
</style>
