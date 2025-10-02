<script>
import { markRaw } from 'vue';
import "quill/dist/quill.snow.css";
import { mapGetters, mapActions, mapState } from 'vuex';
import { useToast } from '../../components/ui/toast/use-toast'; // Assuming useToast is globally available or provided
import AccountMixin from '../../mixins/UserAccount/AccountMixin';
import { debounce } from 'lodash-es';
import { usePerformanceMonitoring, useComponentPerformance } from '../../composables/usePerformanceMonitoring';
// Import UI components
import { Input } from '../../components/ui/input';
import { Textarea } from '../../components/ui/textarea';
import { Button } from '../../components/ui/button';
import {
    AlertDialog,
    AlertDialogAction,
    AlertDialogCancel,
    AlertDialogContent,
    AlertDialogDescription,
    AlertDialogFooter,
    AlertDialogHeader,
    AlertDialogTitle,
} from '../../components/ui/alert'; 
import { Popover, PopoverContent, PopoverTrigger } from '../../components/ui/popover';
import { Check, ChevronsUpDown } from 'lucide-vue-next';
import { uploadNovelImage } from '../../services/contentService';

export default {
    name: 'WritingPage',
    components: {
        // Register UI components used in the template
        Input,
        Textarea,
        Button,
        Popover, PopoverContent, PopoverTrigger,
        // Command, CommandEmpty, CommandGroup, CommandInput, CommandItem, CommandList,
        Check, ChevronsUpDown,
        AlertDialog, // Register AlertDialog components
        AlertDialogAction,
        AlertDialogCancel,
        AlertDialogContent,
        AlertDialogDescription,
        AlertDialogFooter,
        AlertDialogHeader,
        AlertDialogTitle,
    },
    mixins: [AccountMixin],
    props: {
        // If router is configured with props: true for the edit route
        novelIdFromProp: { // Renamed from 'id' to avoid conflict if route param is also 'id'
            type: [String, Number],
            default: null
        },
        isNew: { // Prop to indicate if it's a new novel creation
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
            // Component State
            currentChapterId: null, // Tracks the selected chapter (_id or chapterId)
            isNewNovel: false,
            editor: { quill: null },
            novelDescriptionLocal: "",
            maxDescriptionLength: 1500,
            selectedGenresLocal: [], // Local model for genre selection dropdown
            isGenreDropdownOpen: false,
            // chapterSummary: "", // Local model for chapter summary textarea
            isInitialized: false, // Flag to prevent checks before data is loaded
            // reviewStatus: 'Chưa duyệt', // Static for now, can be fetched later
            mainRowStyle: { height: 'calc(100vh - 150px)' }, // Default height, calculated in mounted
            isChapterLoading: false,
            editorContentText: '', // Add reactive property to store editor's plain text
            
            // Auto-save
            debouncedAutoSave: null,
            lastAutoSave: null,
            // availableGenres: ["Viễn tưởng", "Tình cảm", "Giật gân", "Khoa học viễn tưởng", "Trinh thám", "Kinh dị", "Phiêu lưu", "Lịch sử", "Hành động", "Hài hước", "Chính kịch"],

            novelSummary: "", // Local model for novel description textarea
            selectedGenres: [], // Local model for genre selection
            status: { // Default status indicators
                "Đã lưu": true,
                "Đã xét duyệt": true,
                "Xuất bản": false,
            },
            publishConfig: { // Default publish config
                status: "Nháp",
                displayStatus: "Công khai",
                schedulePublish: "Tắt",
                marketing: "Tắt",
            },
            initialNovelTimestamp: null, // Store the timestamp from the initial load/last save
            isRecoverDialogOpen: false, // State for the recovery confirmation dialog
            isRecovering: false, // State while recovery is in progress
            isDeleteDialogOpen: false, // Add state for delete dialog
            chapterToDelete: null, // Add state to store chapter info for deletion { id: string, title: string }
            isAddGenreDialogOpen: false, // For the new genre dialog
            newGenreData: { // Data for the new genre
                name: '',
                description: ''
            },
        };
    },

    computed: {
        // // Map Vuex state from 'writing' module
        // ...mapState('writing', {
        //     novel: state => state.novel,
        //     chapters: state => state.chapters,
        //     isLoading: state => state.isLoading,
        //     isSaving: state => state.isSaving,
        //     fetchError: state => state.error,
        //     lastSavedTimestamp: state => state.lastSaved,
        // }),
        // // Get logged-in user ID
        // ...mapGetters(['user']),
        ...mapState('writing', [
            'novel',
            'chapters',
            'isLoading',
            'isSaving',
            'error',
            'lastSaved',
            'allGenres', // Map allGenres from writing module state
        ]),
        ...mapGetters('writing', [
            'writingNovel',
            'writingChapters',
            'writingAllGenres', // Can use getter if preferred
            // ... other getters ...
        ]),
        // Local computed properties
        currentAccountId() { return this.$store.state.user?.accountId; },
        currentAuthorName() { return this.$store.state.user?.alias; },

        daysAgo() {
            if (!this.novel || !this.novel.updated) return ''; // Check if novel and created exist
            try {
                const date = new Date(this.novel.updated);
                if (isNaN(date)) return ''; // Invalid date
                const now = new Date();
                const diffTime = Math.abs(now - date);
                const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
                return `${diffDays}`; // Return only the number
            } catch (e) {
                console.error("Error calculating daysAgo:", e);
                return '';
            }
        },
        wordCount_Time() {
            const content = this.editorContentText || ''; // Use the reactive data property
            const words = content.trim().split(/\s+/).filter(Boolean).length;
            const minutes = Math.ceil(words / 250); // Assuming 250 WPM reading speed
            return { words, minutes };
        },

        currentChapter() {
            if (!this.currentChapterId || !this.chapters || this.chapters.length === 0) {
                return null;
            }
            // Find chapter by backend ID first, then by temporary frontend ID
            return this.chapters.find(c => (c.chapterId || c._id) === this.currentChapterId);
        },

        // Computed properties with Getters/Setters for v-model binding
        currentNovelTitle: {
            get() { return this.novel.title; }, // Use novel.title
            set(value) { if (this.novel.title !== value) this.updateNovelField({ field: 'title', value }); } // Dispatch updateNovelField
        },
        currentNovelDescription: {
            get() { return this.novel.description; },
            set(value) { if (this.novel.description !== value) this.updateNovelField({ field: 'description', value }); } // Dispatch updateNovelField
        },
        descriptionCharCount() {
            return (this.novelDescriptionLocal || "").length; // Use renamed local model
        },
        isDescriptionOverLimit() {
            return this.descriptionCharCount >= this.maxDescriptionLength;
        },
        currentChapterTitle: {
            get() { return this.currentChapter ? this.currentChapter.title : ''; },
            set(value) {
                if (this.currentChapter) {
                    this.updateChapterField({
                        chapterId: this.currentChapterId,
                        field: 'title',
                        value: value
                    });
                }
            }
        },
        // Computed property to sync with Vuex (expects/provides IDs)
        currentSelectedGenres: {
            get() {
                return this.selectedGenresLocal;
            },
            set(arrayOfIds) {
                console.log('🔍 DEBUG: currentSelectedGenres setter called');
                console.log('📥 Input arrayOfIds:', arrayOfIds);
                console.log('📋 Current novel.genreList:', this.novel.genreList);
                
                const currentIdsSorted = JSON.stringify([...(this.novel.genreList || [])].sort());
                const newIdsSorted = JSON.stringify([...(arrayOfIds || [])].sort());

                if (this.novel && currentIdsSorted !== newIdsSorted) {
                    console.log('💾 Updating Vuex with IDs:', arrayOfIds);
                    console.log('🏷️ Genre names for these IDs:', arrayOfIds.map(id => this.genreIdToNameMap.get(id)));
                    
                    this.updateNovelField({ field: 'genreList', value: arrayOfIds });
                    
                    // Verify what was actually stored
                    this.$nextTick(() => {
                        console.log('✅ After update - novel.genreList:', this.novel.genreList);
                    });
                }
            }
        },

        isDirty() {
            // Don't check dirty status until component is fully initialized and data loaded
            if (!this.isInitialized || !this.novel) return false;

            // --- Deep Comparisons ---

            // 1. Novel Description: Compare local model with Vuex state
            const descriptionDirty = this.novelDescriptionLocal !== (this.novel.description || "");

            // 2. Genres: Deep compare local model array with Vuex state array
            // Sort copies to ensure order doesn't matter
            const genresDirty = JSON.stringify([...this.selectedGenresLocal].sort()) !== JSON.stringify([...(this.novel.genreList || [])].sort());

            // 3. Quill Editor Content: Compare current editor HTML with Vuex state for the current chapter
            let contentDirty = false;
            if (this.editor.quill && this.currentChapter) {
                // Direct HTML comparison. Consider normalization if minor differences cause issues.
                contentDirty = (this.editor.quill.root.innerHTML || '') !== (this.currentChapter.content || '');
            } else if (this.editor.quill && !this.currentChapter) {
                // If editor exists but no chapter selected (e.g., after deleting last chapter)
                contentDirty = (this.editor.quill.root.innerHTML || '') !== '<p><br></p>';
            }


            // 4. Chapter Summary: Compare local model with Vuex state for the current chapter
            // Ensure this field exists in your Vuex chapter state if you want to track it
            // const chapterSummaryDirty = this.chapterSummary !== (this.currentChapter?.summary || "");

            // 5. Titles: Rely on computed setters updating Vuex.
            // If a title *input* differs from Vuex *before* the setter fires,
            // other fields changing (like content) will likely mark it dirty anyway.
            // Explicit title input comparison using refs is removed as it's less reliable.

            // --- Logging for Debugging ---
            // console.log("--- isDirty Check ---");
            // console.log("isInitialized:", this.isInitialized);
            // console.log("descriptionDirty:", descriptionDirty, `(Local: '${this.novelSummaryLocal}', Vuex: '${this.novel.description || ""}')`);
            // console.log("genresDirty:", genresDirty, `(Local: ${JSON.stringify([...this.selectedGenresLocal].sort())}, Vuex: ${JSON.stringify([...(this.novel.genreList || [])].sort())})`);
            // console.log("contentDirty:", contentDirty); // Content can be long, log boolean only
            // console.log("chapterSummaryDirty:", chapterSummaryDirty, `(Local: '${this.chapterSummary}', Vuex: '${this.currentChapter?.summary || ""}')`);
            // console.log("Result:", descriptionDirty || genresDirty || contentDirty || chapterSummaryDirty);
            // console.log("---------------------");

            // Return true if any comparison shows a difference
            return descriptionDirty || genresDirty || contentDirty; // remove chapterSummaryDirty
        },

        // Determines if the Recover button should be active/clickable
        isRecoverEnabled() {
            // Enabled only if initialized, it's an existing novel,
            // and the Vuex timestamp differs from the initial DB timestamp.
            // console.log("this.isInitialized: ", this.isInitialized);
            // console.log("this.isNewNovel: ", this.isNewNovel);
            // console.log("this.initialNovelTimestamp: ", this.initialNovelTimestamp);
            // console.log("this.novel.updated: ", this.novel.updated);
            // console.log("this.novel.updated !== this.initialNovelTimestamp: ", this.novel.updated !== this.initialNovelTimestamp);
            return this.isInitialized &&
                   !this.isNewNovel &&
                   this.initialNovelTimestamp &&
                   this.novel.updated &&
                   this.novel.updated !== this.initialNovelTimestamp;
        },

        // // Determines if the Recover button should be enabled
        // canRecover() {
        //     // Can only recover if:
        //     // 1. Component is initialized
        //     // 2. It's an existing novel (not new)
        //     // 3. We have an initial timestamp to compare against
        //     // 4. The current novel timestamp in Vuex differs from the initial one
        //     console.log("this.isInitialized: ", this.isInitialized);
        //     console.log("this.isNewNovel: ", this.isNewNovel);
        //     console.log("this.initialNovelTimestamp: ", this.initialNovelTimestamp);
        //     console.log("this.novel.updated: ", this.novel.updated);
        //     console.log("this.novel.updated !== this.initialNovelTimestamp: ", this.novel.updated !== this.initialNovelTimestamp);
        //     return  this.isInitialized &&
        //             !this.isNewNovel && // Cannot recover a new, unsaved novel
        //             this.initialNovelTimestamp &&
        //             this.novel.updated && // Changed from updatedAt
        //             this.novel.updated !== this.initialNovelTimestamp; // Changed from updatedAt
        // },
        /// --- Status Displays ---
        saveStatus() {
            if (this.isSaving) { // Backend save in progress?
                // Highest priority: Show saving during API call
                return { text: 'Đang lưu...', class: 'bg-yellow-100 text-yellow-700 border-yellow-300 animate-pulse', icon: 'saving' };
            } else if (this.isDirty) { // Local UI differs from Vuex state?
                // Show 'Not Saved' if there are differences detected by computed isDirty
                return { text: 'Chưa lưu', class: 'bg-blue-100 text-blue-700 border-blue-300', icon: 'dirty' };
            } else { // Synced with Vuex (initial state, after load, or after changes synced)
                // Show 'Saved' if not saving and UI matches Vuex
                return { text: 'Đã lưu', class: 'bg-green-100 text-green-700 border-green-300', icon: 'saved' };
            }
        },
        reviewStatusDisplay() {
            const chapterStatus = this.currentChapter?.status; // Get status from the current chapter
            if (this.isNewNovel) {
                return {
                    text: 'Chưa duyệt',
                    class: 'bg-gray-100 text-gray-500 border-gray-300',
                };
            }
            switch (chapterStatus) {
                case 'approved':
                    return {
                        text: 'Đã duyệt',
                        class: 'bg-green-100 text-green-700 border-green-300',
                    };
                case 'pending':
                    return {
                        text: 'Chờ duyệt',
                        class: 'bg-yellow-100 text-yellow-700 border-yellow-300',
                    };
                case 'rejected':
                    return {
                        text: 'Bị từ chối', 
                        class: 'bg-red-100 text-red-700 border-red-300',
                    };
                default: // Includes null, undefined, 'DRAFT', or any other status not explicitly handled
                    return {
                        text: 'Chưa duyệt', 
                        class: 'bg-gray-100 text-gray-500 border-gray-300',
                    };
            }
        },
        canPublish() {
            // Publish allowed only when not actively saving AND local UI matches Vuex state
            return !this.isSaving && this.novel.updated !== this.initialNovelTimestamp; // !this.isDirty
        },
        // These computed properties will now use `this.allGenres` from the Vuex store
        sortedGenres() {
            if (!this.allGenres || this.allGenres.length === 0) return [];
            return [...this.allGenres].sort((a, b) => (a.name || '').localeCompare(b.name || ''));
        },
        // Helper map for ID -> Name lookup
        genreIdToNameMap() {
            if (!this.allGenres || this.allGenres.length === 0) return new Map();
            // Ensure genreId is used as the key
            return new Map(this.allGenres.map(g => [g.genreId, g.name]));
        },
        // Helper map for Name -> ID lookup (used for removal)
        genreNameToIdMap() {
            if (!this.allGenres || this.allGenres.length === 0) return new Map();
             // Ensure name is the key and genreId is the value
            return new Map(this.allGenres.map(g => [g.name, g.genreId]));
        },
        // Computed property to get names for display based on selected IDs
        selectedGenreNames() {
            const map = this.genreIdToNameMap;
            // Map IDs in selectedGenresLocal to names
            return this.selectedGenresLocal
                       .map(id => map.get(id) || id) // id is Unknown id in selectedGenres cause of new Genres // Provide fallback for missing names
                       .filter(Boolean);
        },
    },

    methods: {
        // Map Vuex actions from 'writing' module
        ...mapActions('writing', [
            'initializeNewNovel',
            'fetchNovelData', // Action that fetches novel/chapters and updates Vuex
            'updateNovelField',
            'updateChapterField',
            'addChapter',
            'deleteChapter',
            'saveToBackend',
            'resetWritingState',
            'fetchAllGenresForWriting',
            'createNewGenreAndAddToNovel',
        ]),
        // Use toast (assuming it's provided globally or via mixin)
        toast(options) { useToast().toast(options); },
        // Helper to map IDs to Names (used in watcher)
        // mapGenreIdsToNames(ids) {
        //     if (!ids || !this.allGenres || this.allGenres.length === 0) return [];
        //     const map = this.genreIdToNameMap; // Use computed map
        //     return ids.map(id => map.get(id)).filter(Boolean);
        // },
        // Component Methods
        
        // Auto-save functionality
        async performAutoSave() {
            if (!this.isDirty || !this.isInitialized) return;
            
            try {
                console.log('🔄 Auto-saving...');
                await this.saveToBackend();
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

        triggerAutoSave() {
            if (this.debouncedAutoSave) {
                this.debouncedAutoSave();
            }
        },

        async createdInitialization() {
            this.componentPerformance.markStart('initialization');
            this.isInitialized = false;
            this.isNewNovel = this.isNew || this.$route.path.endsWith('/new'); // Determine if new based on prop or route
            const novelIdParam = this.novelIdFromProp || this.$route.params.id;

            try {
                if (this.isNewNovel) {
                    console.log("Initializing for a new novel.");
                    this.componentPerformance.markStart('create-novel');
                    await this.initializeNewNovel(); // This sets novel.genreList to []
                    this.componentPerformance.markEnd('create-novel');
                    this.initialNovelTimestamp = null; // No initial timestamp for new novel
                } else if (novelIdParam) {
                    console.log(`Fetching data for existing novel: ${novelIdParam}`);
                    this.componentPerformance.markStart('fetch-data');
                    await this.fetchNovelData(novelIdParam); // Fetches novel (genreList as IDs) and chapters
                    this.componentPerformance.markEnd('fetch-data');
                    // Store the timestamp *after* fetching
                    this.initialNovelTimestamp = this.novel.updated;
                    console.log("Initial novel timestamp set:", this.initialNovelTimestamp);
                    console.log("Chapters: ", this.chapters[0]);
                    console.log("Chapters: ", this.chapters[0].chapterId);
                    console.log("user: ", this.$store.state.user);
                } else {
                    console.error("Novel ID is missing for editing.");
                    this.toast({ title: 'Lỗi', description: 'Không thể xác định truyện để chỉnh sửa.', variant: 'destructive' });
                    this.$router.push({ name: 'AuthorDashboard' });
                    return;
                }

                // Initialize local models based on the Vuex state
                this.novelDescriptionLocal = this.novel.description || "";
                // Initialize selectedGenresLocal with IDs from Vuex novel.genreList
                this.selectedGenresLocal = [...(this.novel.genreList || [])];
                // this.chapterSummary = this.currentChapter?.summary || ""; // Chapter summary is now handled by the currentChapterId watcher

                // Select first chapter if available
                if (this.chapters.length > 0) {
                    // Set currentChapterId without triggering load yet, watcher is guarded by isInitialized
                    const firstChapterId = this.chapters[0].chapterId || this.chapters[0]._id;
                    if (this.currentChapterId !== firstChapterId) {
                        this.currentChapterId = firstChapterId;
                    }
                } else if (!this.isNewNovel) { // Corrected from isNewRoute
                    console.warn("No chapters found for this novel.");
                    this.currentChapterId = null;
                }
            } catch (error) {
                console.error("Error during component initialization:", error);
                // Ensure loading state is false even if fetch fails early
                if (this.isLoading) this.$store.commit('writing/SET_LOADING', false); // Use mutation directly if needed
            } finally {
                this.isInitialized = true;
                // Ensure Quill is initialized and content is loaded *after* data is ready and DOM is updated
                this.$nextTick(async () => {
                    await this.initializeQuill(); // Initialize Quill editor
                    // updateQuillContent will be called by the currentChapterId watcher or selectChapter method after initialization
                    // updateQuillContent is called by watcher
                    // this.updateQuillContent(); // Load content into Quill
                    this.calculateMainRowHeight(); // Calculate height after DOM is ready
                    // this.autoGrow(); // Adjust textarea height if needed
                    // this.autoGrowChapterSummary(); // Adjust chapter summary textarea height
                    if (this.currentChapterId && this.editor.quill && !this.isChapterLoading) {
                        this.updateQuillContent();
                    }
                });
                // await this.fetchAllGenres();
                // Fetch all genres first and store them in Vuex writing module
                this.componentPerformance.markStart('fetch-genres');
                await this.fetchAllGenresForWriting();
                this.componentPerformance.markEnd('fetch-genres');
                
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

        async initializeQuill() {
            // Prevent re-initialization if Quill instance already exists
            if (this.editor.quill || !document.getElementById('editor')) {
                console.warn("Quill already initialized or editor element not found.");
                return;
            }

            try {
                // Dynamic import with explicit path to resolve Vite + Quill compatibility issues
                const { default: Quill } = await import('quill/dist/quill.js');

                const toolbarOptions = [
                    ["bold", "italic", "underline", "strike"],        // toggled buttons
                    ["blockquote", "code-block"],

                    [{ 'header': 1 }, { 'header': 2 }],               // custom button values
                    [{ 'list': 'ordered'}, { 'list': 'bullet' }],
                    [{ 'script': 'sub'}, { 'script': 'super' }],      // superscript/subscript
                    [{ 'indent': '-1'}, { 'indent': '+1' }],          // outdent/indent
                    [{ 'direction': 'rtl' }],                         // text direction

                    [{ 'size': ['small', false, 'large', 'huge'] }],  // custom dropdown
                    [{ 'header': [1, 2, 3, 4, 5, 6, false] }],

                    [{ 'color': [] }, { 'background': [] }],          // dropdown with defaults from theme
                    [{ 'font': [] }],
                    [{ 'align': [] }],

                    ["clean"],                                         // remove formatting button

                    // Optional: Add image/video/link handlers if needed
                    // ['link', 'image', 'video']
                ];

                // Create the Quill instance and wrap it with markRaw
                const quillInstance = new Quill("#editor", {
                    modules: { toolbar: toolbarOptions },
                    theme: "snow",
                    placeholder: 'Nhập nội dung chương...',
                });

                // Store the non-reactive instance
                this.editor.quill = markRaw(quillInstance);
                console.log("Quill initialized and marked as raw.");
            } catch (error) {
                console.error("Error initializing Quill:", error);
                return;
            }

            // Add listener for text changes (use debounced handler if preferred)
            this.editor.quill.on('text-change', (delta, oldDelta, source) => {
                // Update reactive text property for word count on every change
                this.editorContentText = this.editor.quill.getText();

                // Update Vuex store only if change is from user interaction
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

            // Optional: Add other event listeners like 'selection-change' if needed
            // this.editor.quill.on('selection-change', (range, oldRange, source) => { ... });
        },

        async updateQuillContent() {
            const quill = this.editor.quill;
            if (!quill) {
                console.warn("Quill not initialized – cannot load chapter content.");
                this.editorContentText = '';
                this.isChapterLoading = false;
                return;
            }

            // Start loading state
            this.isChapterLoading = true;
            this.editorContentText = ''; // Clear word count at the start of loading

            try {
                // Disable editor while loading
                quill.disable();

                // Get content
                const html = this.currentChapter?.content || "<p><br></p>";
                // Update word counts
                // this.editorContentText = this.currentChapter?.content;
                // TWO-STEP APPROACH: First clear everything, then add new content
                // Step 1: Clear editor completely
                // Using deleteText is generally more robust for a full clear than setText('')
                quill.deleteText(0, quill.getLength(), 'silent');

                // Step 2: Wait a tick for the DOM to stabilize after clearing
                await this.$nextTick();

                // Step 3: Use the clipboard API to insert the HTML content
                if (html === "<p><br></p>" && quill.getLength() === 1 && quill.getText().trim() === '') {
                    // Editor is already effectively empty (just a blank line from deleteText).
                    // No need to paste <p><br></p>, which might add an extra line.
                    // editorContentText is already '', so word count will be 0.
                } else {
                    try {
                        quill.clipboard.dangerouslyPasteHTML(0, html, 'silent');
                    } catch (pasteError) {
                        console.warn("Error pasting HTML, using fallback:", pasteError);
                        // Fallback: Strip HTML tags and set as plain text
                        const plainText = html.replace(/<[^>]*>?/gm, ' ').replace(/\s+/g, ' ').trim();
                        quill.setText(plainText, 'silent');
                    }
                }

                // Wait for content to be fully processed before continuing
                await this.$nextTick();

                // Update editorContentText with plain text from Quill AFTER content is loaded
                this.editorContentText = quill.getText();

            } catch (err) {
                console.error("Failed to update Quill content:", err);
                this.editorContentText = ''; // Reset on error
            } finally {
                // Final steps after ensuring content is loaded
                this.$nextTick(() => {
                    try {
                        // Re-enable editor
                        // Check if quill instance still exists and is actually disabled
                        if (quill && quill.isEnabled && !quill.isEnabled()) {
                            quill.enable();
                        }

                        // Delay ending loading state slightly
                        setTimeout(() => {
                            // REMOVED: Explicit cursor positioning which caused console errors.
                            // try {
                            //     if (quill && document.contains(quill.root)) {
                            //         const range = { index: 0, length: 0 };
                            //         quill.selection.setRange(range, 'silent');
                            //     }
                            // } catch (e) {
                            //     console.warn("Non-critical: Could not position cursor:", e);
                            // } finally {
                            //     this.isChapterLoading = false;
                            // }

                            // Directly end loading state after the delay, without selection manipulation.
                            this.isChapterLoading = false;

                        }, 50); // Keep the small delay before ending loading state visually

                    } catch (e) {
                        console.warn("Error in final editor setup (re-enabling):", e);
                        // Ensure loading state is turned off even if re-enabling fails
                        this.isChapterLoading = false;
                    }
                });
            }
        },
        selectChapter(chapterId) {
            if (this.currentChapterId === chapterId || this.isChapterLoading) return;

            // Set the ID first
            this.currentChapterId = chapterId;
        },
        async handleAddChapter() {
            const newChapterTempId = await this.addChapter(); // Vuex action returns temp ID
            // Wait for next tick to ensure chapter is in the list before selecting
            this.$nextTick(() => {
                this.selectChapter(newChapterTempId); // Select the new chapter
            });
        },

        // Extracted logic from watcher to be callable directly
        handleChapterSelectionChange(newId) {
            if (!this.isInitialized) {
                console.warn("Chapter selection change ignored: Component not initialized.");
                return;
            }
            // Prevent starting a new load if already loading (redundant check, but safe)
            if (this.isChapterLoading) {
                console.warn("Chapter selection change ignored: Already loading.");
                return;
            }

            this.isChapterLoading = true; // Start loading indicator IMMEDIATELY
            console.log("isChapterLoading set to true in handleChapterSelectionChange");

            try {
                // Disable editor interaction while loading
                if (this.editor.quill && this.editor.quill.isEnabled()) {
                    this.editor.quill.disable();
                } else if (!this.editor.quill) {
                    console.warn("Quill not ready during chapter selection start.");
                }

                // Update the actual currentChapterId - this triggers the 'currentChapter' computed prop update
                this.currentChapterId = newId;

                // Use nextTick to allow Vue to:
                // 1. Process the currentChapterId change.
                // 2. Update the 'currentChapter' computed property.
                // 3. Render the loading overlay (due to isChapterLoading=true).
                // THEN, proceed with the Quill content update.
                this.$nextTick(() => {
                    // Update Quill content using the robust method.
                    // updateQuillContent will handle re-enabling the editor and setting isChapterLoading=false.
                    this.updateQuillContent();

                    // Update local chapter summary based on the *new* currentChapter
                    // Ensure currentChapter computed prop has updated due to currentChapterId change
                    // this.chapterSummary = this.currentChapter?.summary || "";
                    // this.$nextTick(this.autoGrowChapterSummary); // Adjust height after summary update
                });
            } catch (error) {
                 console.error("Error during chapter selection change:", error);
                 // Ensure loading stops and editor is potentially re-enabled on error
                 this.isChapterLoading = false;
                 console.log("isChapterLoading reset in handleChapterSelectionChange catch block");
                 try {
                     // Check if quill exists and is disabled before enabling
                     if (this.editor.quill && !this.editor.quill.isEnabled()) {
                         this.editor.quill.enable();
                     }
                 } catch(e) {
                     console.error("Error enabling Quill in chapter selection catch block:", e);
                 }
            }
        },

        handleDeleteChapter(chapterIdToDelete) {
            const chapter = this.chapters.find(c => (c.chapterId || c._id) === chapterIdToDelete);
            if (chapter) {
                this.chapterToDelete = {
                    id: chapterIdToDelete,
                    title: chapter.title || `Chương ${chapter.chapterNumber}` // Use fallback title if needed
                };
                this.isDeleteDialogOpen = true; // Open the dialog
            } else {
                console.warn("Chapter not found for deletion:", chapterIdToDelete);
                this.toast({ title: 'Lỗi', description: 'Không tìm thấy chương để xóa.', variant: 'destructive' });
            }
        },

        confirmDeleteChapter() {
            if (!this.chapterToDelete) return;

            const chapterIdToDelete = this.chapterToDelete.id;
            const currentIndex = this.chapters.findIndex(c => (c.chapterId || c._id) === chapterIdToDelete);
            const wasCurrentChapter = this.currentChapterId === chapterIdToDelete;

            // Call Vuex action to delete the chapter
            this.deleteChapter(chapterIdToDelete);

            // Close the dialog
            this.isDeleteDialogOpen = false;
            this.chapterToDelete = null;

            // If the deleted chapter was the currently selected one, select another
            if (wasCurrentChapter) {
                this.$nextTick(() => {
                    if (this.chapters.length > 0) {
                        const newIndex = Math.max(0, currentIndex - 1);
                        const nextChapter = this.chapters[newIndex];
                        this.selectChapter(nextChapter?.chapterId || nextChapter?._id || null);
                    } else {
                        this.currentChapterId = null;
                        if (this.editor.quill) {
                            this.editor.quill.deleteText(0, this.editor.quill.getLength(), 'silent'); // Clear content
                            this.editorContentText = ''; // Update for word count
                        }
                    }
                });
            }
            this.toast({ title: 'Thành công', description: 'Chương đã được xóa.', variant: 'success' });
        },

        // UPLOAD IMAGE FUNCTION
        async handleFileUpload(event) {
            const file = event.target.files[0];
            if (!file) return;
            // Optional: Add file type/size validation here if needed
            const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp'];
            if (!allowedTypes.includes(file.type)) {
                this.toast({
                    title: 'Lỗi định dạng',
                    description: 'Chỉ chấp nhận tệp ảnh (JPG, PNG, GIF, WEBP).',
                    variant: 'destructive',
                });
                return;
            }
            if (file.size > 5 * 1024 * 1024) { // 5MB limit example
                 this.toast({
                    title: 'Lỗi kích thước',
                    description: 'Kích thước tệp không được vượt quá 5MB.',
                    variant: 'destructive',
                });
                return;
            }
            const formData = new FormData();
            formData.append('file', file);
            this.$store.commit('writing/SET_LOADING', true); // Use mutation directly for sync loading state
            try {
                const response = await uploadNovelImage(formData);
                console.log('Upload response:', response); // Debug log
                
                // Extract the image URL from response
                let imageUrl = null;
                if (typeof response === 'string') {
                    imageUrl = response;
                } else if (response?.payload) {
                    imageUrl = response.payload;
                } else if (response?.data?.payload) {
                    imageUrl = response.data.payload;
                }
                
                console.log('Extracted imageUrl:', imageUrl); // Debug log
                
                if (imageUrl && imageUrl.trim()) {
                    // Ensure the URL is properly formatted for direct image display
                    let displayableImageUrl = imageUrl;
                    
                    // If URL doesn't start with http, make it absolute
                    if (!imageUrl.startsWith('http')) {
                        displayableImageUrl = imageUrl.startsWith('/') 
                            ? `${window.location.origin}${imageUrl}` 
                            : `${window.location.origin}/${imageUrl}`;
                    }
                    
                    console.log('Final displayable URL:', displayableImageUrl); // Debug log
                    
                    // Test if the URL is accessible (optional validation)
                    try {
                        const testImg = new Image();
                        testImg.onload = () => {
                            console.log('✅ Image URL is accessible:', displayableImageUrl);
                        };
                        testImg.onerror = () => {
                            console.warn('⚠️ Image URL may not be accessible immediately:', displayableImageUrl);
                        };
                        testImg.src = displayableImageUrl;
                    } catch (testError) {
                        console.warn('Could not test image URL:', testError);
                    }
                    
                    // Dispatch action to update the coverArt URL in the Vuex store
                    this.updateNovelField({ field: 'coverArt', value: displayableImageUrl });
                    this.toast({
                        title: 'Thành công',
                        description: 'Ảnh bìa đã được tải lên và cập nhật.',
                    });
                } else {
                    throw new Error('Invalid upload response: No image URL found.');
                }
            } catch (error) {
                console.error('Error uploading file:', error);
                this.toast({
                    title: 'Lỗi tải lên',
                    description: error.message || 'Không thể tải lên ảnh bìa. Vui lòng thử lại sau.',
                    variant: 'destructive',
                });
            } finally {
                this.$store.commit('writing/SET_LOADING', false);
                // Reset file input value
                const inputElement = this.$refs.coverArtInput;
                if (inputElement) inputElement.value = null; // Assuming native input or simple wrapper
            }
        },

        triggerFileUpload() {
            // Access the underlying native input element of the custom Input component
            const inputComponent = this.$refs.coverArtInput;
            // Shadcn-vue Input component might expose the element via $el or a specific ref internally.
            // Check common patterns. If using Radix-Vue directly, it might be different.
            // Safest is often to access $el if the component root is the input.
            const nativeInputElement = inputComponent?.$el; // Try accessing the root element

            if (nativeInputElement && typeof nativeInputElement.click === 'function') {
                nativeInputElement.click();
            } else {
                // Fallback or alternative access if $el is not the input
                // This depends on the internal structure of your Input component
                // Example: If Input wraps a native input with ref="input"
                // const internalInput = inputComponent?.$refs?.input;
                // if (internalInput && typeof internalInput.click === 'function') {
                //     internalInput.click();
                // } else {
                    console.error("Could not trigger click on the file input element. Check the ref and the Input component structure.");
                    this.toast({ title: 'Lỗi', description: 'Không thể mở hộp thoại chọn tệp.', variant: 'destructive' });
                // }
            }
        },

        // --- Recovery Logic ---
        openRecoverConfirmation() {
            // Check the new computed property
            if (this.isRecoverEnabled) {
                this.isRecoverDialogOpen = true;
            } else {
                // Optional: Notify user why it's disabled if needed
                this.toast({ title: 'Thông báo', description: 'Không có thay đổi nào để phục hồi.', variant: 'info' });
            }
        },

        async handleRecoverConfirmed() {
            if (!this.novel?.novelId || this.isNewNovel) {
                console.error("Cannot recover: Invalid novel ID or it's a new novel.");
                this.toast({ title: 'Lỗi', description: 'Không thể phục hồi truyện này.', variant: 'destructive' });
                this.isRecoverDialogOpen = false;
                return;
            }

            this.isRecovering = true;
            this.isRecoverDialogOpen = false; // Close dialog immediately

            try {
                console.log(`Recovering novel data for ID: ${this.novel.novelId}`);
                // Re-fetch the data, which will overwrite the Vuex state
                await this.fetchNovelData(this.novel.novelId);

                // Update the initial timestamp to match the recovered data's timestamp
                this.initialNovelTimestamp = this.novel.updated;
                console.log("Novel recovered. New initial timestamp:", this.initialNovelTimestamp);

                // Reset local component models to reflect the recovered Vuex state
                // Watchers should handle this, but explicit reset is safer
                this.novelSummaryLocal = this.novel.description || "";
                this.selectedGenresLocal = [...(this.novel.genreList || [])];
                this.$nextTick(() => {
                    this.autoGrow(); // Adjust textarea height
                });

                // Refresh Quill editor content for the currently selected chapter
                if (this.currentChapterId && this.editor.quill) {
                    // Ensure the chapter data is updated before refreshing Quill
                    await this.$nextTick(); // Wait for potential chapter data updates
                    this.updateQuillContent();
                } else if (this.editor.quill) {
                    // If no chapter is selected after recovery (e.g., if chapters were deleted server-side)
                    this.editor.quill.setText('', 'silent');
                    this.editorContentText = '';
                }

                this.toast({
                    title: 'Thành công',
                    description: 'Nội dung truyện đã được phục hồi về trạng thái đã lưu gần nhất.',
                    variant: 'success',
                });

            } catch (error) {
                console.error("Error during novel recovery:", error);
                this.toast({
                    title: 'Lỗi phục hồi',
                    description: 'Không thể tải lại dữ liệu gốc. Vui lòng thử lại.',
                    variant: 'destructive',
                });
            } finally {
                this.isRecovering = false;
            }
        },
        // --- End Recovery Logic ---

        async handleSaveButtonClick() {
            if (!this.canPublish && !this.isDirty) {
                this.toast({ title: 'Thông báo', description: 'Không có thay đổi để lưu.', variant: 'info' });
                return;
            }
            if (this.isSaving) return;

            console.log('💾 SAVE DEBUG: About to save novel');
            console.log('📋 Current novel.genreList (should be IDs):', this.novel.genreList);
            console.log('🏷️ Selected genre names:', this.selectedGenreNames);
            console.log('🆔 Local selected IDs:', this.selectedGenresLocal);

            console.log("Attempting to save...");
            try {
                await this.saveToBackend(); // Call Vuex action
                
                // Debug after save
                console.log('✅ After save - novel.genreList:', this.novel.genreList);
                
                this.initialNovelTimestamp = this.novel.updated;
                console.log("Save successful. Updated initial timestamp:", this.initialNovelTimestamp);
                this.toast({ title: 'Đã lưu', description: 'Thay đổi của bạn đã được lưu thành công.', variant: 'success' });
            } catch (error) {
                console.error("Error saving novel/chapters:", error);
                this.toast({ title: 'Lỗi lưu', description: `Lưu thất bại: ${error.message || 'Unknown error'}`, variant: 'destructive' });
            }
        },

        // Method to toggle the premium status of a chapter
        togglePremiumStatus(chapterId) {
            // Find the chapter directly from the mapped 'chapters' state
            const chapter = this.chapters.find(c => (c.chapterId || c._id) === chapterId);
            if (chapter) {
                const newPremiumStatus = !chapter.isPremium;
                console.log(`Toggling premium for ${chapterId} from ${chapter.isPremium} to ${newPremiumStatus}`); // Add log
                // Dispatch action to update Vuex
                this.updateChapterField({
                    chapterId: chapterId,
                    field: 'isPremium',
                    value: newPremiumStatus
                });
                // Optional: Toast notification
            } else {
                console.warn(`Chapter not found for toggling premium status: ${chapterId}`);
            }
        },

        // UI Control Methods
        calculateMainRowHeight() {
            this.$nextTick(() => { // Ensure DOM is updated
                const headerEl = this.$refs.headerSection;
                if (headerEl) {
                    const headerHeight = headerEl.offsetHeight;
                    const verticalPaddingAndMargin = '5rem'; // p-8 (4rem) + mb-4 (1rem)
                    this.mainRowStyle = { height: `calc(100vh - ${headerHeight}px - ${verticalPaddingAndMargin})` };
                } else {
                    console.warn("Header section ref not found for height calculation.");
                }
            });
        },
        autoGrow() {
            // Access the custom Textarea component instance
            const textareaComponent = this.$refs.novelDescriptionTextarea;
            // Access the underlying native textarea element, likely via $el
            const nativeTextarea = textareaComponent?.$el;

            if (nativeTextarea && nativeTextarea.style) { // Check if element and style exist
                nativeTextarea.style.height = "auto"; // Reset height
                nativeTextarea.style.height = nativeTextarea.scrollHeight + "px"; // Set to scroll height
            } else {
                console.warn("Could not find native textarea element for autoGrow.");
            }
        },
        // autoGrowChapterSummary() {
        //     // Access the custom Textarea component instance for chapter summary
        //     const textareaComponent = this.$refs.chapterSummaryTextarea;
        //     // Access the underlying native textarea element
        //     const nativeTextarea = textareaComponent?.$el;

        //     if (nativeTextarea && nativeTextarea.style) { // Check if element and style exist
        //         nativeTextarea.style.height = "auto";
        //         nativeTextarea.style.height = nativeTextarea.scrollHeight + "px";
        //     } else {
        //         console.warn("Could not find native chapter summary textarea element for autoGrowChapterSummary.");
        //     }
        // },

        // --- Genre Management ---
        toggleGenreDropdown() { this.isGenreDropdownOpen = !this.isGenreDropdownOpen; },
        // Method called when clicking a genre in the dropdown (receives ID)
        toggleGenre(genreId) {
            if (!genreId) return;
            const index = this.selectedGenresLocal.indexOf(genreId);
            let updatedIds = [...this.selectedGenresLocal];
            if (index === -1) {
                updatedIds.push(genreId); // Add ID
            } else {
                updatedIds.splice(index, 1); // Remove ID
            }
            this.selectedGenresLocal = updatedIds; // Update local array of IDs

            // Trigger the computed setter to update Vuex
            this.currentSelectedGenres = updatedIds;
        },
        removeGenreByName(genreName) {
            const idToRemove = this.genreNameToIdMap.get(genreName);
            if (idToRemove) {
                this.toggleGenre(idToRemove); // Call toggleGenre with the ID
            } else {
                console.warn(`Could not find ID for genre name: ${genreName}`);
            }
        },
        // Checks if a genre ID is currently selected
        isSelected(genreId) {
            return this.selectedGenresLocal.includes(genreId);
        },
        handleClickOutside(event) {
            const dropdownElement = this.$refs.genreDropdown;
            const toggleElement = this.$refs.genreToggle;
            // Access the DOM element of the AlertDialogContent component
            const addGenreDialogComponent = this.$refs.addGenreDialog;
            const addGenreDialogElement = addGenreDialogComponent ? addGenreDialogComponent.$el : null; 

            if (this.isGenreDropdownOpen && dropdownElement && !dropdownElement.contains(event.target) && toggleElement && !toggleElement.contains(event.target)) {
                this.isGenreDropdownOpen = false;
            }
            
            // Close add genre dialog if click is outside
            if (this.isAddGenreDialogOpen && addGenreDialogElement && !addGenreDialogElement.contains(event.target)) {
                // Check if the click was on the trigger button to prevent immediate re-opening
                const addGenreButton = this.$refs.addGenreButton; 
                if (addGenreButton && !addGenreButton.contains(event.target)) {
                    // this.isAddGenreDialogOpen = false; // Decided against closing on outside click for this dialog
                }
            }
        },
        openAddGenreDialog() {
            this.newGenreData = { name: '', description: '' }; // Reset form
            this.isAddGenreDialogOpen = true;
        },
        handleAddGenreCancel() {
            this.isAddGenreDialogOpen = false;
            this.newGenreData = { name: '', description: '' };
        },
        async handleAddGenreConfirm() {
            if (!this.newGenreData.name.trim()) {
                this.toast({ title: 'Lỗi', description: 'Tên thể loại không được để trống.', variant: 'destructive' });
                return;
            }
            const existingGenre = this.allGenres.find(g => g.name.toLowerCase() === this.newGenreData.name.trim().toLowerCase());
            if (existingGenre) {
                this.toast({ title: 'Lỗi', description: `Thể loại "${this.newGenreData.name.trim()}" đã tồn tại.`, variant: 'destructive' });
                return;
            }

            try {
                const createdGenre = await this.createNewGenreAndAddToNovel({
                    name: this.newGenreData.name.trim(),
                    description: this.newGenreData.description.trim()
                });
                if (createdGenre) {
                    this.toast({ title: 'Thành công', description: `Thể loại "${createdGenre.name}" đã được thêm và chọn.`, variant: 'success' });
                    this.isAddGenreDialogOpen = false; // Close dialog on success
                }
            } catch (error) {
                this.toast({ title: 'Lỗi', description: error.message || 'Không thể thêm thể loại mới.', variant: 'destructive' });
            }
        },
        // --- End Genre Management ---

        // Optional: Method to close dropdown when clicking outside
        closeGenreDropdown(event) {
            if (this.$refs.genreDropdown && !this.$refs.genreDropdown.contains(event.target) &&
                this.$refs.genreToggle && !this.$refs.genreToggle.contains(event.target)) {
                this.isGenreDropdownOpen = false;
            }
        }
    },
    // beforeDestroy() {
    //     // Optional: Remove event listener on component destroy
    //     document.removeEventListener('click', this.closeGenreDropdown);
    // },
    watch: {
        // Watch Vuex state changes to update local models if needed (e.g., after save)
        'novel.description'(newVal) {
            // Update local model if it differs from the new Vuex value AND component is initialized
            if (this.isInitialized && this.novelDescriptionLocal !== (newVal || "")) {
                const valueToSet = (newVal || "").substring(0, this.maxDescriptionLength);
                if (this.novelDescriptionLocal !== valueToSet) {
                    this.novelDescriptionLocal = valueToSet; // Use renamed local model
                }
                // No longer calling autoGrow for this field
            }
        },
        'novel.genreList': {
            handler(newIds) {
                // When Vuex state (IDs) changes externally, update the local state (IDs)
                const currentLocalIdsSorted = JSON.stringify([...this.selectedGenresLocal].sort());
                const newIdsSorted = JSON.stringify([...(newIds || [])].sort());
                if (this.isInitialized && currentLocalIdsSorted !== newIdsSorted) {
                    console.log("Watcher: novel.genreList changed, updating selectedGenresLocal.");
                    this.selectedGenresLocal = [...(newIds || [])];
                }
            },
            deep: true,
            immediate: false // Prevent running before createdInitialization finishes mapping
        },
        // Watch local models to update Vuex via computed setters
        novelDescriptionLocal(newVal) {
            // When local description changes, update the Vuex state if it's different
            if (this.isInitialized && this.novel.description !== newVal) {
                // Use the computed setter for currentNovelDescription which updates Vuex
                this.currentNovelDescription = newVal;
            }
            // No longer calling autoGrow for this field
        },
        // chapterSummary(newValue) {
        //     if (this.isInitialized && this.currentChapter && this.currentChapter.summary !== newValue) {
        //         this.updateChapterField({ chapterId: this.currentChapterId, field: 'summary', value: newValue });
        //     }
        // },

        // Watch currentChapterId to update Quill and potentially other chapter-specific local models
        currentChapterId(newId, oldId) {
            console.log(`Watcher: currentChapterId changed from ${oldId} to ${newId}`);
            if (!this.isInitialized) {
                console.log("Watcher: currentChapterId change - component not initialized. Skipping load.");
                return;
            }
            
            if (newId === null || newId === undefined) {
                console.log("Watcher: currentChapterId is null/undefined. Clearing editor.");
                if (this.editor.quill) {
                    this.editor.quill.deleteText(0, this.editor.quill.getLength(), 'silent'); // Clear content
                    this.editorContentText = ''; // Ensure word count is zero
                }
                this.isChapterLoading = false; 
                return;
            }

            // The handleChapterSelectionChange method is called if newId !== oldId
            // which in turn calls updateQuillContent.
            // The previous logic for calling handleChapterSelectionChange here is fine.
            if (this.isInitialized && !this.isChapterLoading && newId !== oldId) {
                console.warn("Watcher detected chapter change outside selectChapter click, applying update.");
                this.handleChapterSelectionChange(newId); // This will call the updated updateQuillContent
            }
            // Update chapter-specific local models if any (e.g., chapterSummary if it were local)
            // this.chapterSummary = this.currentChapter?.summary || "";
            // this.$nextTick(this.autoGrowChapterSummary);
        },
        // Watch for errors from Vuex
        error(newError) { // Changed from fetchError to the mapped 'error' state
            if (newError) {
                this.toast({ title: 'Lỗi', description: newError, variant: 'destructive' });
                // Optionally clear the error in Vuex after showing it
                // this.$store.commit('writing/SET_ERROR', null);
            }
        },
        isChapterLoading(newValue) {
            console.log("isChapterLoading = ", this.isChapterLoading);
        }
    },
    // Lifecycle Hooks
    async created() {
        // Initialize debounced auto-save
        this.debouncedAutoSave = debounce(this.performAutoSave, 2000);
        
        this.resetWritingState(); // Clear any previous state before loading
        await this.createdInitialization();
    },
    mounted() {
        // this.autoGrow();
        // Moved Quill init to end of createdInitialization after data fetch
        // this.initializeQuill(); // Initialize Quill editor AFTER data might be loaded

        // For Genres Dropdown
        // document.addEventListener('click', this.closeGenreDropdown);

        this.calculateMainRowHeight(); // Calculate initial height
        window.addEventListener('resize', this.calculateMainRowHeight); // Recalculate on resize
        document.addEventListener('click', this.handleClickOutside); // For genre dropdown
    },
    beforeUnmount() {
        window.removeEventListener('resize', this.calculateMainRowHeight);
        document.removeEventListener('click', this.handleClickOutside);
        if (this.editor.quill && typeof this.editor.quill.disable === 'function') {
            try { this.editor.quill.disable(); }
            catch (e) { console.error("Error disabling Quill on unmount:", e); }
            this.editor.quill = null;
            console.log("Quill instance cleaned up.");
        }
        // Optional: Reset Vuex state when leaving the editor
        // this.resetWritingState();
    },
};
</script>

<template>
    <div class="background-img text-gray-800 p-8 min-h-screen flex flex-col">
        <!-- Loading and Error States -->
        <!-- Loading Overlay for entire page -->
        <div v-if="isLoading && !isInitialized" class="fixed inset-0 bg-white bg-opacity-75 flex items-center justify-center z-50">
            <svg class="animate-spin h-10 w-10 text-indigo-600" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24">
                <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle>
                <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
            </svg>
            <span class="ml-3 text-lg text-gray-700">Đang tải trình soạn thảo...</span>
        </div>
        <!-- <div v-if="isLoading && !isInitialized" class="text-center py-10 text-gray-500">Đang tải dữ liệu truyện...</div>
        <div v-else-if="fetchError && !novel.novelId" class="text-center py-10 text-red-500 bg-red-100 p-4 rounded-lg">Lỗi tải dữ liệu: {{ fetchError }}</div> -->
        <!-- Main Content -->
        <div v-else class="flex flex-col flex-grow">
            <!-- Header Section -->
            <div class="mt-0 mx-0 flex flex-col mb-4" ref="headerSection">
                <div class="flex flex-row justify-between">

                    <!-- Novel Title / Author -->
                    <div class="flex flex-col">
                        <div class="mb-2">
                            <!-- Back Button/Novel Title -->
                            <div class="flex items-center space-x-2">
                                <router-link :to="{ name: 'PublishingManagement' }" class="text-gray-500 hover:text-gray-700">
                                    <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                                        <path stroke-linecap="round" stroke-linejoin="round" d="M15 19l-7-7 7-7" />
                                    </svg>
                                </router-link>
                                <input
                                    type="text"
                                    v-model="currentNovelTitle"
                                    placeholder="Tiêu đề truyện"
                                    class="text-2xl font-bold text-gray-800 bg-transparent border-none focus:ring-0 p-0 w-full"
                                    :disabled="isLoading || isSaving || isRecovering"
                                />
                            </div>
                        </div>
                        <div class="flex flex-row gap-4 text-gray-600 text-sm">
                            <!-- Display based on whether it's new or has been saved -->
                            <div v-if="isNewNovel || !novel?.novelId">Chưa lưu vào hệ thống</div>
                            <!-- Display publication time if available -->
                            <div v-else-if="novel.created && daysAgo">Xuất bản {{ daysAgo }} ngày trước</div>
                            <!-- Display author name if available -->
                            <div>Bởi {{ currentAuthorName }}</div>
                        </div>
                    </div>

                    <!-- Action Buttons -->
                    <div class="flex flex-row gap-4 mt-1 font-semibold flex-shrink-0">
                        <!-- Recover Button -->
                        <button
                            @click="openRecoverConfirmation"
                            variant="outline"
                            size="sm"
                            :class="[
                                'transition-colors duration-150',
                                isRecoverEnabled
                                    ? 'text-orange-600 border-orange-300 hover:bg-orange-50 cursor-pointer'
                                    : 'text-gray-400 border-gray-300 bg-gray-50 cursor-not-allowed'
                            ]"
                            :disabled="!isRecoverEnabled || isSaving || isRecovering"
                            title="Phục hồi về trạng thái đã lưu gần nhất"
                        >
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 mr-1.5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M4 4v5h.582m15.356 2A8.001 8.001 0 004.582 9m0 0H9m11 11v-5h-.581m-15.357-2a8.001 8.001 0 0115.357-2m0 0H15" />
                            </svg>
                            Phục hồi
                        </button>
                        <!-- Save Status Button -->
                        <div :class="['flex items-center gap-2 px-4 py-1.5 border rounded-3xl text-sm cursor-default', saveStatus.class]" disabled>
                            <!-- Icons -->
                            <svg v-if="saveStatus.icon === 'saved'" width="16" height="16" viewBox="0 0 18 18" fill="none" xmlns="http://www.w3.org/2000/svg" class="flex-shrink-0"><path d="M9 0.875C7.39303 0.875 5.82214 1.35152 4.486 2.24431C3.14985 3.1371 2.10844 4.40605 1.49348 5.8907C0.87852 7.37535 0.717618 9.00901 1.03112 10.5851C1.34463 12.1612 2.11846 13.6089 3.25476 14.7452C4.39106 15.8815 5.8388 16.6554 7.41489 16.9689C8.99099 17.2824 10.6247 17.1215 12.1093 16.5065C13.594 15.8916 14.8629 14.8502 15.7557 13.514C16.6485 12.1779 17.125 10.607 17.125 9C17.1227 6.84581 16.266 4.78051 14.7427 3.25727C13.2195 1.73403 11.1542 0.877275 9 0.875ZM12.5672 7.56719L8.19219 11.9422C8.13414 12.0003 8.06521 12.0464 7.98934 12.0778C7.91347 12.1093 7.83214 12.1255 7.75 12.1255C7.66787 12.1255 7.58654 12.1093 7.51067 12.0778C7.43479 12.0464 7.36586 12.0003 7.30782 11.9422L5.43282 10.0672C5.31554 9.94991 5.24966 9.79085 5.24966 9.625C5.24966 9.45915 5.31554 9.30009 5.43282 9.18281C5.55009 9.06554 5.70915 8.99965 5.875 8.99965C6.04086 8.99965 6.19992 9.06554 6.31719 9.18281L7.75 10.6164L11.6828 6.68281C11.7409 6.62474 11.8098 6.57868 11.8857 6.54725C11.9616 6.51583 12.0429 6.49965 12.125 6.49965C12.2071 6.49965 12.2884 6.51583 12.3643 6.54725C12.4402 6.57868 12.5091 6.62474 12.5672 6.68281C12.6253 6.74088 12.6713 6.80982 12.7027 6.88569C12.7342 6.96156 12.7504 7.04288 12.7504 7.125C12.7504 7.20712 12.7342 7.28844 12.7027 7.36431C12.6713 7.44018 12.6253 7.50912 12.5672 7.56719Z" fill="#16A34A"/></svg>
                            <svg v-else-if="saveStatus.icon === 'saving'" class="animate-spin h-4 w-4 text-gray-600" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"><circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle><path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path></svg>
                            <svg v-else-if="saveStatus.icon === 'dirty'" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="h-4 w-4 text-blue-700"><path d="M12 20h9"></path><path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"></path></svg>
                            {{ saveStatus.text }}
                        </div>
                        <!-- Review Status Button -->
                        <button :class="['flex items-center gap-2 px-4 py-1.5 border rounded-3xl text-sm cursor-default', reviewStatusDisplay.class]" disabled>
                            {{ reviewStatusDisplay.text }}
                        </button>
                        <!-- Publish Button -->
                        <button 
                            @click="handleSaveButtonClick" 
                            :class="['flex items-center gap-2 px-4 py-1.5 border rounded-3xl text-sm transition-colors duration-150', canPublish ? 'bg-indigo-600 text-white hover:bg-indigo-700 border-indigo-600' : 'bg-gray-300 text-gray-500 border-gray-300 cursor-not-allowed']" 
                            :disabled="!canPublish">
                            Xuất bản
                        </button>
                    </div>
                </div>
            </div>

            <!-- Main Editor Layout -->
            <div class="w-full mx-0 flex flex-row gap-4 items-start flex-grow" :style="mainRowStyle">
                <!-- Left Editor Pane -->
                <div class="relative flex flex-col bg-white border rounded-3xl w-2/3 px-4 pb-4 h-full">
                    <!-- Loading Overlay for Chapter -->
                    <div v-if="isChapterLoading" class="absolute inset-0 bg-white bg-opacity-75 flex items-center justify-center z-10 rounded-3xl">
                        <svg class="animate-spin h-8 w-8 text-indigo-600" xmlns="http://www.w3.org/2000/svg" fill="none" viewBox="0 0 24 24"> <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"></circle> <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path> </svg>
                        <span class="ml-2 text-gray-600">Đang tải chương...</span>
                    </div>
                    <!-- Chapter Title Input -->
                    <div class="py-2 mt-2 mb-2 border-b border-gray-200">
                        <input
                            type="text"
                            v-model="currentChapterTitle"
                            placeholder="Tiêu đề chương"
                            class="text-xl font-semibold bg-transparent border-none focus:ring-0 p-0 w-full"
                            :disabled="!currentChapter || isChapterLoading || isSaving || isRecovering"
                        />
                    </div>
                    <!-- Quill Editor -->
                    <div id="editor" class="flex-grow min-h-[300px] overflow-auto">
                        <!-- Quill mounts here -->
                    </div>
                    <!-- Word Count Footer -->
                    <div class="flex-shrink-0 flex flex-row mt-4 mx-2 mb-0 font-medium text-gray-500 pt-2 border-t">
                        <div class="flex-grow">Số chữ: {{ wordCount_Time.words }}</div>
                        <div>Thời gian đọc: {{ wordCount_Time.minutes }} phút</div>
                    </div>
                </div>

                <!-- Right Config Pane -->
                <div class="w-1/3 flex flex-col space-y-4 h-full overflow-y-auto">
                    <!-- Novel Description -->
                    <div class="px-6 py-4 border border-[#E2E8F0] rounded-3xl bg-white space-y-2 flex-shrink-0">
                        <div class="flex justify-between items-center">
                            <div class="font-bold text-lg">Mô tả truyện</div>
                            <span 
                                :class="[
                                    'text-xs', 
                                    isDescriptionOverLimit ? 'text-red-500 font-semibold' : 'text-gray-500'
                                ]"
                            >
                                {{ descriptionCharCount }} / {{ maxDescriptionLength }}
                            </span>
                        </div>
                        
                        
                        <Textarea
                            id="novel-description" 
                            ref="novelDescriptionTextarea" 
                            v-model="novelDescriptionLocal"
                            placeholder="Viết một đoạn tóm tắt ngắn gọn cho truyện của bạn..."
                            class="w-full h-[500px] resize-none overflow-y-auto border-[#CBD5E1] rounded-xl focus:ring-indigo-500 focus:border-indigo-500 text-sm" 
                            :maxlength="maxDescriptionLength" 
                            :disabled="isSaving || isRecovering"
                            aria-label="Tóm tắt truyện"
                        />
                        <p v-if="isDescriptionOverLimit" class="text-xs text-red-500 mt-1">
                            Đã đạt đến giới hạn ký tự cho phần tóm tắt.
                        </p>
                    </div>

                    <!-- Genres -->
                    <div class="px-8 py-4 border border-[#E2E8F0] rounded-3xl bg-white space-y-2 flex-shrink-0">
                        <div class="flex flex-row justify-between">
                            <div class="font-bold text-lg">Thể loại truyện</div>
                            <button @click="openAddGenreDialog" ref="addGenreButton" class="text-indigo-600 hover:text-indigo-800 p-1 rounded-full" title="Thêm thể loại mới" :disabled="isSaving || isRecovering">
                                <svg xmlns="http://www.w3.org/2000/svg" class="h-5 w-5" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="M12 4v16m8-8H4" />
                                </svg>
                            </button>
                        </div>
                        <div class="relative">
                           <div ref="genreToggle" @click="toggleGenreDropdown" :class="['flex flex-wrap items-center border border-[#CBD5E1] rounded-3xl mt-2 px-4 py-2 min-h-[40px]', isSaving || isRecovering ? 'cursor-not-allowed bg-gray-100' : 'cursor-pointer']">
                                <span v-if="!selectedGenreNames || selectedGenreNames.length === 0" class="text-gray-400">Chọn thể loại</span>
                                <div v-else class="flex flex-wrap gap-1 max-h-16 overflow-y-auto">
                                    <span v-for="(genreName, index) in (selectedGenreNames || [])" :key="index" class="bg-[#E0E7FF] text-[#4F46E5] text-xs font-medium mr-1 mb-1 px-2 py-0.5 rounded-full flex items-center">
                                        {{ genreName }}
                                        <button @click.stop="removeGenreByName(genreName)" class="ml-1 text-[#6366F1] hover:text-[#4338CA] focus:outline-none text-xs leading-none" :disabled="isSaving || isRecovering">&times;</button>
                                    </span>
                                </div>
                                <svg class="absolute right-3 top-1/2 transform -translate-y-1/2 w-4 h-4 text-gray-400 pointer-events-none" fill="none" stroke="currentColor" viewBox="0 0 24 24" xmlns="http://www.w3.org/2000/svg"><path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M19 9l-7 7-7-7"></path></svg>
                            </div>
                            <!-- Dropdown -->
                            <div ref="genreDropdown" v-if="isGenreDropdownOpen && !isSaving && !isRecovering" class="absolute z-10 w-full mt-1 bg-white border border-[#E2E8F0] rounded-xl shadow-lg max-h-60 overflow-y-auto text-sm">
                                <ul>
                                    <li v-if="sortedGenres.length === 0" class="px-4 py-2 text-gray-500">Không có thể loại nào.</li>
                                    <li v-for="genre in sortedGenres" :key="genre.genreId" @click="toggleGenre(genre.genreId)"
                                        :class="['px-4 py-2 hover:bg-indigo-50 cursor-pointer flex items-center justify-between', isSelected(genre.genreId) ? 'font-semibold text-indigo-600' : '']">
                                        {{ genre.name }}
                                        <Check v-if="isSelected(genre.genreId)" class="h-4 w-4 text-indigo-600" />
                                    </li>
                                </ul>
                            </div>
                        </div>
                    </div>
                    <!-- Author Config -->
                    <!-- <div class="px-8 py-4 border border-[#E2E8F0] rounded-3xl bg-white space-y-2">

                        <div class="flex flex-row justify-between">
                            <div class="font-bold text-lg">Cấu hình địa chỉ và tác giả</div>
                            <svg width="20" height="20" viewBox="0 0 20 20" fill="none" xmlns="http://www.w3.org/2000/svg">
                                <path
                                    d="M12.1875 10C12.1875 10.4326 12.0592 10.8556 11.8188 11.2153C11.5785 11.575 11.2368 11.8554 10.8371 12.021C10.4374 12.1866 9.99757 12.2299 9.57324 12.1455C9.14891 12.0611 8.75913 11.8527 8.45321 11.5468C8.14728 11.2409 7.93894 10.8511 7.85453 10.4268C7.77013 10.0024 7.81345 9.56259 7.97901 9.16288C8.14458 8.76317 8.42496 8.42153 8.78469 8.18116C9.14442 7.9408 9.56735 7.8125 10 7.8125C10.5802 7.8125 11.1366 8.04297 11.5468 8.45321C11.957 8.86344 12.1875 9.41984 12.1875 10ZM10 5.9375C10.4326 5.9375 10.8556 5.80921 11.2153 5.56884C11.575 5.32848 11.8554 4.98683 12.021 4.58712C12.1866 4.18741 12.2299 3.74757 12.1455 3.32324C12.0611 2.89891 11.8527 2.50913 11.5468 2.2032C11.2409 1.89728 10.8511 1.68894 10.4268 1.60453C10.0024 1.52013 9.56259 1.56345 9.16288 1.72901C8.76317 1.89458 8.42153 2.17496 8.18116 2.53469C7.9408 2.89442 7.8125 3.31735 7.8125 3.75C7.8125 4.33016 8.04297 4.88656 8.45321 5.2968C8.86344 5.70703 9.41984 5.9375 10 5.9375ZM10 14.0625C9.56735 14.0625 9.14442 14.1908 8.78469 14.4312C8.42496 14.6715 8.14458 15.0132 7.97901 15.4129C7.81345 15.8126 7.77013 16.2524 7.85453 16.6768C7.93894 17.1011 8.14728 17.4909 8.45321 17.7968C8.75913 18.1027 9.14891 18.3111 9.57324 18.3955C9.99757 18.4799 10.4374 18.4366 10.8371 18.271C11.2368 18.1054 11.5785 17.825 11.8188 17.4653C12.0592 17.1056 12.1875 16.6826 12.1875 16.25C12.1875 15.6698 11.957 15.1134 11.5468 14.7032C11.1366 14.293 10.5802 14.0625 10 14.0625Z"
                                    fill="#CBD5E1"
                                />
                            </svg>
                        </div>
                        <div>
                            <div class="font-bold text-sm">URL truyện</div>
                            <div class="flex flex-row items-center border border-[#CBD5E1] rounded-3xl mt-2 px-4 py-2">
                                <svg width="20" height="20" viewBox="0 0 20 20" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        d="M6.83599 11.8375L11.836 6.8375C11.9232 6.75029 12.0267 6.68112 12.1407 6.63392C12.2546 6.58673 12.3767 6.56244 12.5001 6.56244C12.6234 6.56244 12.7455 6.58673 12.8594 6.63392C12.9734 6.68112 13.0769 6.75029 13.1641 6.8375C13.2513 6.92471 13.3205 7.02823 13.3677 7.14217C13.4149 7.25611 13.4392 7.37823 13.4392 7.50156C13.4392 7.62489 13.4149 7.74701 13.3677 7.86095C13.3205 7.97489 13.2513 8.07842 13.1641 8.16562L8.16412 13.1656C7.988 13.3417 7.74912 13.4407 7.50005 13.4407C7.25098 13.4407 7.01211 13.3417 6.83599 13.1656C6.65987 12.9895 6.56093 12.7506 6.56093 12.5016C6.56093 12.2525 6.65987 12.0136 6.83599 11.8375ZM17.0704 2.93125C16.1904 2.05329 14.9982 1.56023 13.7551 1.56023C12.5121 1.56023 11.3198 2.05329 10.4399 2.93125L8.08677 5.28203C7.91065 5.45815 7.81171 5.69702 7.81171 5.94609C7.81171 6.06942 7.836 6.19154 7.88319 6.30548C7.93039 6.41942 7.99957 6.52295 8.08677 6.61016C8.17398 6.69736 8.27751 6.76654 8.39145 6.81373C8.50539 6.86093 8.62751 6.88522 8.75083 6.88522C8.99991 6.88522 9.23878 6.78628 9.4149 6.61016L11.7641 4.26172C12.2916 3.73408 13.0072 3.43762 13.7533 3.43755C14.4994 3.43747 15.215 3.7338 15.7426 4.26133C16.2703 4.78886 16.5667 5.50439 16.5668 6.2505C16.5669 6.99662 16.2706 7.71221 15.743 8.23984L13.3907 10.5875C13.3035 10.6747 13.2343 10.7782 13.1871 10.8922C13.1399 11.0061 13.1156 11.1282 13.1156 11.2516C13.1156 11.3749 13.1399 11.497 13.1871 11.6109C13.2343 11.7249 13.3035 11.8284 13.3907 11.9156C13.4779 12.0028 13.5814 12.072 13.6954 12.1192C13.8093 12.1664 13.9314 12.1907 14.0547 12.1907C14.1781 12.1907 14.3002 12.1664 14.4141 12.1192C14.5281 12.072 14.6316 12.0028 14.7188 11.9156L17.0688 9.56719C17.9472 8.6867 18.4403 7.49363 18.4399 6.24991C18.4395 5.00618 17.9455 3.81346 17.0665 2.93359L17.0704 2.93125ZM10.5876 13.3906L8.23833 15.7406C7.97708 16.0018 7.66693 16.209 7.3256 16.3504C6.98426 16.4917 6.61844 16.5644 6.249 16.5644C5.87956 16.5644 5.51374 16.4916 5.17244 16.3502C4.83113 16.2087 4.52103 16.0015 4.25982 15.7402C3.73229 15.2126 3.43596 14.497 3.43604 13.7509C3.43611 13.0048 3.73257 12.2892 4.26021 11.7617L6.60865 9.4125C6.69585 9.32529 6.76503 9.22177 6.81222 9.10783C6.85942 8.99389 6.88371 8.87177 6.88371 8.74844C6.88371 8.62511 6.85942 8.50299 6.81222 8.38905C6.76503 8.27511 6.69585 8.17158 6.60865 8.08437C6.52144 7.99717 6.41791 7.92799 6.30397 7.8808C6.19003 7.8336 6.06791 7.80931 5.94458 7.80931C5.82126 7.80931 5.69914 7.8336 5.5852 7.8808C5.47126 7.92799 5.36773 7.99717 5.28052 8.08437L2.93365 10.4359C2.49828 10.8714 2.15295 11.3883 1.91735 11.9571C1.68175 12.526 1.56051 13.1357 1.56055 13.7514C1.56062 14.995 2.05468 16.1875 2.93404 17.0668C3.8134 17.9461 5.00602 18.44 6.24955 18.4399C7.49308 18.4398 8.68564 17.9458 9.5649 17.0664L11.9133 14.7172C12.0895 14.5411 12.1884 14.3022 12.1884 14.0531C12.1884 13.8041 12.0895 13.5652 11.9133 13.3891C11.7372 13.2129 11.4983 13.114 11.2493 13.114C11.0002 13.114 10.7613 13.2129 10.5852 13.3891L10.5876 13.3906Z"
                                        fill="#475569"
                                    />
                                </svg>
                                <input type="text" class="w-full ml-2 focus:outline-none focus:ring-0" value="locle/nhung-vi-sao-tinh-tu-phan-2" />
                            </div>
                        </div>
                        <div>
                            <div class="font-bold text-sm">Tình trạng xét duyệt</div>
                            <div class="flex flex-row items-center border border-[#CBD5E1] rounded-3xl mt-2 px-4 py-2">
                                <svg width="20" height="20" viewBox="0 0 20 20" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        d="M1.56226 10C1.56392 8.42578 2.19 6.91652 3.30314 5.80338C4.41628 4.69024 5.92555 4.06415 7.49976 4.0625H15.2341L14.9591 3.78828C14.8719 3.70107 14.8028 3.59754 14.7556 3.4836C14.7084 3.36966 14.6841 3.24754 14.6841 3.12422C14.6841 3.00089 14.7084 2.87877 14.7556 2.76483C14.8028 2.65089 14.8719 2.54736 14.9591 2.46015C15.0463 2.37295 15.1499 2.30377 15.2638 2.25658C15.3778 2.20938 15.4999 2.18509 15.6232 2.18509C15.7465 2.18509 15.8686 2.20938 15.9826 2.25658C16.0965 2.30377 16.2001 2.37295 16.2873 2.46015L18.1623 4.33515C18.2497 4.42225 18.319 4.52574 18.3663 4.6397C18.4136 4.75365 18.438 4.87583 18.438 4.99922C18.438 5.1226 18.4136 5.24478 18.3663 5.35873C18.319 5.47269 18.2497 5.57618 18.1623 5.66328L16.2873 7.53828C16.1111 7.7144 15.8723 7.81334 15.6232 7.81334C15.3741 7.81334 15.1353 7.7144 14.9591 7.53828C14.783 7.36216 14.6841 7.12329 14.6841 6.87421C14.6841 6.62514 14.783 6.38627 14.9591 6.21015L15.2341 5.9375H7.49976C6.4227 5.93874 5.39011 6.36715 4.62851 7.12874C3.86691 7.89034 3.4385 8.92293 3.43726 10C3.43726 10.2486 3.33849 10.4871 3.16268 10.6629C2.98686 10.8387 2.7484 10.9375 2.49976 10.9375C2.25112 10.9375 2.01267 10.8387 1.83685 10.6629C1.66103 10.4871 1.56226 10.2486 1.56226 10ZM17.4998 9.0625C17.2511 9.0625 17.0127 9.16127 16.8369 9.33708C16.661 9.5129 16.5623 9.75136 16.5623 10C16.561 11.0771 16.1326 12.1096 15.371 12.8712C14.6094 13.6328 13.5768 14.0613 12.4998 14.0625H4.76539L5.04039 13.7883C5.12759 13.7011 5.19677 13.5975 5.24396 13.4836C5.29116 13.3697 5.31545 13.2475 5.31545 13.1242C5.31545 13.0009 5.29116 12.8788 5.24396 12.7648C5.19677 12.6509 5.12759 12.5474 5.04039 12.4602C4.95318 12.3729 4.84965 12.3038 4.73571 12.2566C4.62177 12.2094 4.49965 12.1851 4.37633 12.1851C4.253 12.1851 4.13088 12.2094 4.01694 12.2566C3.903 12.3038 3.79947 12.3729 3.71226 12.4602L1.83726 14.3352C1.74986 14.4222 1.68052 14.5257 1.6332 14.6397C1.58588 14.7537 1.56152 14.8758 1.56152 14.9992C1.56152 15.1226 1.58588 15.2448 1.6332 15.3587C1.68052 15.4727 1.74986 15.5762 1.83726 15.6633L3.71226 17.5383C3.79947 17.6255 3.903 17.6947 4.01694 17.7419C4.13088 17.789 4.253 17.8133 4.37633 17.8133C4.49965 17.8133 4.62177 17.789 4.73571 17.7419C4.84965 17.6947 4.95318 17.6255 5.04039 17.5383C5.12759 17.4511 5.19677 17.3475 5.24396 17.2336C5.29116 17.1197 5.31545 16.9975 5.31545 16.8742C5.31545 16.7509 5.29116 16.6288 5.24396 16.5148C5.19677 16.4009 5.12759 16.2974 5.04039 16.2102L4.76539 15.9375H12.4998C14.074 15.9358 15.5832 15.3098 16.6964 14.1966C17.8095 13.0835 18.4356 11.5742 18.4373 10C18.4373 9.75136 18.3385 9.5129 18.1627 9.33708C17.9869 9.16127 17.7484 9.0625 17.4998 9.0625Z"
                                        fill="#475569"
                                    />
                                </svg>

                                <input type="text" class="w-full ml-2 focus:outline-none focus:ring-0" value="Đã xét duyệt" />
                            </div>
                        </div>
                        <div>
                            <div class="font-bold text-sm">Author</div>
                            <div class="flex flex-row items-center border border-[#CBD5E1] rounded-3xl mt-2 px-4 py-2">
                                <svg width="20" height="20" viewBox="0 0 20 20" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        d="M18.3111 16.4064C17.24 14.5264 15.5674 13.0616 13.5627 12.2478C14.5596 11.5001 15.296 10.4576 15.6676 9.26814C16.0392 8.07865 16.0271 6.8024 15.633 5.62017C15.2389 4.43794 14.4829 3.40967 13.4719 2.68102C12.461 1.95237 11.2464 1.56027 10.0002 1.56027C8.75401 1.56027 7.53942 1.95237 6.52847 2.68102C5.51752 3.40967 4.76146 4.43794 4.36738 5.62017C3.9733 6.8024 3.96119 8.07865 4.33276 9.26814C4.70433 10.4576 5.44075 11.5001 6.43769 12.2478C4.43294 13.0616 2.76038 14.5264 1.68925 16.4064C1.62288 16.5131 1.57864 16.6321 1.55917 16.7562C1.5397 16.8804 1.54539 17.0072 1.57591 17.1291C1.60642 17.251 1.66114 17.3656 1.7368 17.4659C1.81247 17.5662 1.90753 17.6504 2.01635 17.7132C2.12517 17.7761 2.24552 17.8164 2.37025 17.8319C2.49497 17.8473 2.62153 17.8375 2.74239 17.803C2.86325 17.7686 2.97595 17.7102 3.07379 17.6313C3.17162 17.5524 3.2526 17.4547 3.31191 17.3439C4.72753 14.897 7.22753 13.4376 10.0002 13.4376C12.7728 13.4376 15.2728 14.8978 16.6885 17.3439C16.817 17.5505 17.0209 17.6991 17.2569 17.7582C17.493 17.8173 17.7428 17.7823 17.9536 17.6605C18.1643 17.5388 18.3194 17.3398 18.3861 17.1058C18.4529 16.8718 18.426 16.6209 18.3111 16.4064ZM5.93769 7.50012C5.93769 6.69663 6.17595 5.91119 6.62234 5.24311C7.06874 4.57504 7.70321 4.05434 8.44554 3.74686C9.18786 3.43937 10.0047 3.35892 10.7927 3.51568C11.5808 3.67243 12.3047 4.05934 12.8728 4.62749C13.441 5.19565 13.8279 5.91951 13.9846 6.70756C14.1414 7.49561 14.0609 8.31244 13.7534 9.05477C13.446 9.79709 12.9253 10.4316 12.2572 10.878C11.5891 11.3244 10.8037 11.5626 10.0002 11.5626C8.92313 11.5614 7.89053 11.133 7.12894 10.3714C6.36734 9.60977 5.93893 8.57718 5.93769 7.50012Z"
                                        fill="#475569"
                                    />
                                </svg>

                                <input type="text" class="w-full ml-2 focus:outline-none focus:ring-0" value="Locle" />
                                <svg width="20" height="20" viewBox="0 0 20 20" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        d="M16.9137 8.16327L10.6637 14.4133C10.5766 14.5007 10.4731 14.57 10.3592 14.6173C10.2452 14.6646 10.1231 14.689 9.99967 14.689C9.87628 14.689 9.75411 14.6646 9.64016 14.6173C9.5262 14.57 9.42271 14.5007 9.33561 14.4133L3.08561 8.16327C2.90949 7.98715 2.81055 7.74827 2.81055 7.4992C2.81055 7.25013 2.90949 7.01126 3.08561 6.83514C3.26173 6.65902 3.5006 6.56008 3.74967 6.56008C3.99874 6.56008 4.23762 6.65902 4.41374 6.83514L10.0005 12.4219L15.5872 6.83436C15.7633 6.65824 16.0022 6.5593 16.2512 6.5593C16.5003 6.5593 16.7392 6.65824 16.9153 6.83436C17.0914 7.01048 17.1904 7.24935 17.1904 7.49842C17.1904 7.74749 17.0914 7.98636 16.9153 8.16248L16.9137 8.16327Z"
                                        fill="#475569"
                                    />
                                </svg>
                            </div> -->
                            <!-- Author Add -->
                            <!-- <div class="flex flex-row justify-between text-sm">
                                <button class="px-4 py-2 text-gray-500 rounded-md">Chỉnh sửa tác giả</button>
                                <button class="px-4 py-2 text-[#4F46E5] rounded-md flex items-center space-x-2">
                                    <span>Thêm tác giả</span>
                                    <svg width="20" height="20" viewBox="0 0 20 20" fill="none" xmlns="http://www.w3.org/2000/svg">
                                        <path
                                            d="M17.8125 10C17.8125 10.2486 17.7137 10.4871 17.5379 10.6629C17.3621 10.8387 17.1236 10.9375 16.875 10.9375H10.9375V16.875C10.9375 17.1236 10.8387 17.3621 10.6629 17.5379C10.4871 17.7137 10.2486 17.8125 10 17.8125C9.75136 17.8125 9.5129 17.7137 9.33709 17.5379C9.16127 17.3621 9.0625 17.1236 9.0625 16.875V10.9375H3.125C2.87636 10.9375 2.6379 10.8387 2.46209 10.6629C2.28627 10.4871 2.1875 10.2486 2.1875 10C2.1875 9.75136 2.28627 9.5129 2.46209 9.33709C2.6379 9.16127 2.87636 9.0625 3.125 9.0625H9.0625V3.125C9.0625 2.87636 9.16127 2.6379 9.33709 2.46209C9.5129 2.28627 9.75136 2.1875 10 2.1875C10.2486 2.1875 10.4871 2.28627 10.6629 2.46209C10.8387 2.6379 10.9375 2.87636 10.9375 3.125V9.0625H16.875C17.1236 9.0625 17.3621 9.16127 17.5379 9.33709C17.7137 9.5129 17.8125 9.75136 17.8125 10Z"
                                            fill="#4F46E5"
                                        />
                                    </svg>
                                </button>
                            </div>
                        </div>
                    </div> -->

                    <!-- Cover Art -->
                    <div class="px-6 py-4 border border-[#E2E8F0] rounded-3xl bg-white space-y-2 flex-shrink-0">
                        <div class="font-bold text-lg">Ảnh bìa truyện</div>
                        <div class="flex flex-col items-center">
                            <!-- Image Display Area -->
                            <div class="w-full bg-gray-100 rounded-xl flex items-center justify-center mb-2 overflow-hidden border border-gray-200 min-h-[10rem]">
                                <img v-if="novel?.coverArt" :src="novel.coverArt" alt="Ảnh bìa" class="block w-full h-auto object-cover" />
                                <span v-else class="text-gray-400 text-sm">Chưa có ảnh bìa</span>
                            </div>
                            <!-- Hidden File Input -->
                            <Input
                                ref="coverArtInput"
                                id="coverArt"
                                type="file"
                                @change="handleFileUpload"
                                accept="image/jpeg, image/png, image/gif, image/webp"
                                class="hidden"
                            />
                            <!-- Edit Button -->
                            <button @click="triggerFileUpload" class="w-full text-center py-2 text-sm text-indigo-600 font-semibold hover:bg-indigo-50 rounded-lg transition duration-150">
                                {{ novel?.coverArt ? 'Chỉnh sửa ảnh bìa' : 'Thêm ảnh bìa' }}
                            </button>
                        </div>
                        <!-- <div>
                            <div class="font-bold text-sm">Mô tả hình ảnh</div>
                            <div class="flex flex-row items-center border border-[#CBD5E1] rounded-3xl mt-2 px-4 py-2">
                                <svg width="20" height="20" viewBox="0 0 20 20" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        d="M16.25 2.1875H3.75C3.3356 2.1875 2.93817 2.35212 2.64515 2.64515C2.35212 2.93817 2.1875 3.3356 2.1875 3.75V16.25C2.1875 16.6644 2.35212 17.0618 2.64515 17.3549C2.93817 17.6479 3.3356 17.8125 3.75 17.8125H16.25C16.6644 17.8125 17.0618 17.6479 17.3549 17.3549C17.6479 17.0618 17.8125 16.6644 17.8125 16.25V3.75C17.8125 3.3356 17.6479 2.93817 17.3549 2.64515C17.0618 2.35212 16.6644 2.1875 16.25 2.1875ZM15.9375 4.0625V9.04063L14.5422 7.64531C14.2492 7.35239 13.8518 7.18783 13.4375 7.18783C13.0232 7.18783 12.6258 7.35239 12.3328 7.64531L4.0625 15.9156V4.0625H15.9375ZM6.69219 15.9375L13.4375 9.19219L15.9375 11.6922V15.9375H6.69219ZM5.9375 7.5C5.9375 7.19097 6.02914 6.88887 6.20083 6.63192C6.37252 6.37497 6.61655 6.1747 6.90206 6.05644C7.18757 5.93818 7.50173 5.90723 7.80483 5.96752C8.10792 6.02781 8.38633 6.17663 8.60485 6.39515C8.82337 6.61367 8.97219 6.89208 9.03248 7.19517C9.09277 7.49827 9.06182 7.81243 8.94356 8.09794C8.8253 8.38345 8.62503 8.62748 8.36808 8.79917C8.11113 8.97086 7.80903 9.0625 7.5 9.0625C7.0856 9.0625 6.68817 8.89788 6.39515 8.60485C6.10212 8.31183 5.9375 7.9144 5.9375 7.5Z"
                                        fill="#475569"
                                    />
                                </svg>
                                <input type="text" class="w-full ml-2 focus:outline-none focus:ring-0" placeholder="Văn bản mô tả hình ảnh" />
                                <svg width="20" height="20" viewBox="0 0 20 20" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        d="M11.25 14.0625C11.25 14.3097 11.1767 14.5514 11.0393 14.757C10.902 14.9625 10.7068 15.1227 10.4784 15.2173C10.2499 15.312 9.99862 15.3367 9.75614 15.2885C9.51366 15.2402 9.29094 15.1212 9.11612 14.9464C8.9413 14.7716 8.82225 14.5488 8.77402 14.3064C8.72579 14.0639 8.75054 13.8126 8.84515 13.5841C8.93976 13.3557 9.09998 13.1605 9.30554 13.0232C9.5111 12.8858 9.75278 12.8125 10 12.8125C10.3315 12.8125 10.6495 12.9442 10.8839 13.1786C11.1183 13.413 11.25 13.731 11.25 14.0625ZM18.4375 10C18.4375 11.6688 17.9427 13.3001 17.0155 14.6876C16.0884 16.0752 14.7706 17.1566 13.2289 17.7952C11.6871 18.4338 9.99064 18.6009 8.35393 18.2754C6.71721 17.9498 5.2138 17.1462 4.03379 15.9662C2.85378 14.7862 2.05019 13.2828 1.72463 11.6461C1.39907 10.0094 1.56616 8.31286 2.20477 6.77111C2.84338 5.22936 3.92484 3.9116 5.31238 2.98448C6.69992 2.05735 8.33122 1.5625 10 1.5625C12.237 1.56498 14.3817 2.45473 15.9635 4.03653C17.5453 5.61833 18.435 7.763 18.4375 10ZM16.5625 10C16.5625 8.70206 16.1776 7.43327 15.4565 6.35407C14.7354 5.27487 13.7105 4.43374 12.5114 3.93704C11.3122 3.44034 9.99272 3.31038 8.71972 3.5636C7.44672 3.81681 6.2774 4.44183 5.35962 5.35961C4.44183 6.27739 3.81682 7.44672 3.5636 8.71972C3.31038 9.99272 3.44034 11.3122 3.93704 12.5114C4.43374 13.7105 5.27488 14.7354 6.35407 15.4565C7.43327 16.1776 8.70206 16.5625 10 16.5625C11.7399 16.5606 13.408 15.8686 14.6383 14.6383C15.8686 13.408 16.5606 11.7399 16.5625 10ZM10 5C8.10469 5 6.5625 6.40156 6.5625 8.125V8.4375C6.5625 8.68614 6.66127 8.9246 6.83709 9.10041C7.01291 9.27623 7.25136 9.375 7.5 9.375C7.74864 9.375 7.9871 9.27623 8.16292 9.10041C8.33873 8.9246 8.4375 8.68614 8.4375 8.4375V8.125C8.4375 7.43594 9.14063 6.875 10 6.875C10.8594 6.875 11.5625 7.43594 11.5625 8.125C11.5625 8.81406 10.8594 9.375 10 9.375C9.75136 9.375 9.51291 9.47377 9.33709 9.64959C9.16127 9.8254 9.0625 10.0639 9.0625 10.3125V10.9375C9.06194 11.1691 9.14715 11.3927 9.30169 11.5653C9.45623 11.7378 9.66916 11.847 9.89945 11.8719C10.1297 11.8967 10.3611 11.8354 10.5488 11.6998C10.7366 11.5642 10.8676 11.3639 10.9164 11.1375C12.368 10.7719 13.4375 9.56016 13.4375 8.125C13.4375 6.40156 11.8953 5 10 5Z"
                                        fill="#CBD5E1"
                                    />
                                </svg>
                            </div>
                        </div> -->
                        <!-- <div>
                            <div class="font-bold text-sm">Tóm tắt chương</div>
                            <div class="relative mt-2">
                                <Textarea
                                    v-model="chapterSummary"
                                    maxlength="300"
                                    rows="4"
                                    ref="textarea"
                                    @input="autoGrow"
                                    placeholder="Nhập nội dung của bạn ở đây..."
                                    class="w-full px-4 py-2 border border-[#CBD5E1] rounded-3xl resize-none focus:outline-none focus:ring-0 min-h-[100px] overflow-hidden"
                                ></Textarea>
                                <div class="absolute bottom-4 left-4 text-sm text-gray-500">{{ chapterSummary.length }}/300</div>
                            </div>
                        </div> -->
                    </div>

                    <!-- Chapter Management List -->
                    <div class="px-6 py-4 border border-[#E2E8F0] rounded-3xl bg-white space-y-2 flex-shrink-0">
                        <div class="flex flex-row justify-between items-center">
                            <div class="font-bold text-lg">Chương truyện</div>
                            <button @click="handleAddChapter" class="text-indigo-600 hover:text-indigo-800">
                                <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="M12 4v16m8-8H4" />
                                </svg>
                            </button>
                        </div>
                        <!-- Chapter List Items -->
                        <div class="flex flex-col max-h-[calc(10*2.75rem)] overflow-y-auto space-y-2 pr-2">
                            <!-- Add dynamic class binding for highlighting -->
                            <div v-if="!chapters || chapters.length === 0" class="text-sm text-gray-500 text-center py-2">Chưa có chương nào.</div>
                            <div v-else v-for="chap in chapters" :key="chap.chapterId || chap._id"
                                @click="selectChapter(chap.chapterId || chap._id)"
                                :class="[
                                    'flex flex-row items-center border rounded-xl px-4 py-2 cursor-pointer hover:bg-gray-100 transition-colors duration-150',
                                    isChapterLoading ? 'cursor-not-allowed bg-gray-100 text-gray-400' : 'cursor-pointer hover:bg-gray-100',
                                    currentChapterId === (chap.chapterId || chap._id) && !isChapterLoading ? 'border-indigo-500 bg-indigo-50 font-semibold text-indigo-800' : 'border-gray-300 text-gray-700',
                                    isSaving || isRecovering ? 'cursor-not-allowed opacity-70' : 'cursor-pointer'
                                ]">
                                <!-- Chapter Number and Chapter Title -->
                                <span class="flex-grow truncate">{{ chap.chapterNumber + '. ' + chap.title || `Chương ${chap.chapterNumber}` }}</span> <!-- Fallback title -->
                                
                                <!-- Action Icons Container -->
                                <div class="flex items-center flex-shrink-0">
                                    <!-- Premium Status Toggle Button -->
                                    <button @click.stop="togglePremiumStatus(chap.chapterId || chap._id)" class="text-yellow-500 hover:text-yellow-600 mr-2 focus:outline-none" title="Chuyển trạng thái Premium" :disabled="isSaving || isRecovering">
                                        <!-- Filled Star (Premium) -->
                                        <svg v-if="chap.isPremium" xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 fill-current text-yellow-500" viewBox="0 0 24 24" stroke="currentColor"> <path stroke-linecap="round" stroke-linejoin="round" stroke-width="0" d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z" /> </svg>
                                        <!-- Hollow Star (Not Premium) -->
                                        <svg v-else xmlns="http://www.w3.org/2000/svg" class="h-4 w-4 fill-none text-yellow-500 hover:fill-current" viewBox="0 0 24 24" stroke="currentColor"> <path stroke-linecap="round" stroke-linejoin="round" stroke-width="1.5" d="M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z" /> </svg>
                                    </button>
                                    <!-- Delete Chapter Button -->
                                    <button @click.stop="handleDeleteChapter(chap.chapterId || chap._id)" class="text-gray-400 hover:text-red-500 focus:outline-none" title="Xóa chương" :disabled="isSaving || isRecovering">
                                        <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2"> <path stroke-linecap="round" stroke-linejoin="round" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" /> </svg>
                                    </button>
                                </div>
                            </div>
                            
                        </div>
                    </div>

                    <!-- Chapter Summary -->
                    <!-- <div class="px-6 py-4 border border-[#E2E8F0] rounded-3xl bg-white space-y-2 flex-shrink-0">
                        <div class="font-bold text-lg">Tóm tắt chương</div>
                        <div class="relative mt-2">
                            <Textarea
                                ref="chapterSummaryTextarea"
                                v-model="chapterSummary"
                                @input="autoGrowChapterSummary"
                                maxlength="300" rows="4"
                                placeholder="Nhập tóm tắt cho chương hiện tại..."
                                class="w-full px-4 py-2 border border-[#CBD5E1] rounded-xl resize-none focus:outline-none focus:ring-1 focus:ring-indigo-500 min-h-[100px] overflow-hidden text-sm"
                                :disabled="!currentChapter || isChapterLoading"
                            ></Textarea>
                            <div class="absolute bottom-2 right-4 text-xs text-gray-500">{{ chapterSummary.length }}/300</div>
                        </div>
                    </div> -->
                    <!-- Chapter Config -->
                    <!-- <div class="px-6 py-4 border border-[#E2E8F0] rounded-3xl bg-white space-y-2">
                        <div class="flex flex-row justify-between items-center">
                            <div class="font-bold text-lg">Chương truyện</div>
                            <div class="flex flex-row">
                                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        d="M20.1924 15.287C20.1357 15.424 20.0396 15.5412 19.9163 15.6236C19.7929 15.7061 19.648 15.7501 19.4996 15.7501H4.49961C4.35119 15.7502 4.20607 15.7063 4.08263 15.6239C3.95918 15.5415 3.86296 15.4243 3.80615 15.2872C3.74933 15.1501 3.73448 14.9992 3.76347 14.8536C3.79245 14.7081 3.86398 14.5744 3.96899 14.4695L11.469 6.96948C11.5386 6.89974 11.6214 6.84443 11.7124 6.80668C11.8035 6.76894 11.9011 6.74951 11.9996 6.74951C12.0982 6.74951 12.1958 6.76894 12.2868 6.80668C12.3779 6.84443 12.4606 6.89974 12.5302 6.96948L20.0302 14.4695C20.1351 14.5744 20.2065 14.7081 20.2353 14.8536C20.2642 14.9991 20.2493 15.1499 20.1924 15.287Z"
                                        fill="#94A3B8"
                                    />
                                </svg>
                            </div>
                        </div>
                        <div class="flex flex-col">
                            <div class="flex flex-row items-center border border-[#CBD5E1] rounded-3xl mt-2 px-4 py-2">
                                <svg width="20" height="20" viewBox="0 0 20 20" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        d="M16.25 2.1875H3.75C3.3356 2.1875 2.93817 2.35212 2.64515 2.64515C2.35212 2.93817 2.1875 3.3356 2.1875 3.75V16.25C2.1875 16.6644 2.35212 17.0618 2.64515 17.3549C2.93817 17.6479 3.3356 17.8125 3.75 17.8125H16.25C16.6644 17.8125 17.0618 17.6479 17.3549 17.3549C17.6479 17.0618 17.8125 16.6644 17.8125 16.25V3.75C17.8125 3.3356 17.6479 2.93817 17.3549 2.64515C17.0618 2.35212 16.6644 2.1875 16.25 2.1875ZM15.9375 4.0625V9.04063L14.5422 7.64531C14.2492 7.35239 13.8518 7.18783 13.4375 7.18783C13.0232 7.18783 12.6258 7.35239 12.3328 7.64531L4.0625 15.9156V4.0625H15.9375ZM6.69219 15.9375L13.4375 9.19219L15.9375 11.6922V15.9375H6.69219ZM5.9375 7.5C5.9375 7.19097 6.02914 6.88887 6.20083 6.63192C6.37252 6.37497 6.61655 6.1747 6.90206 6.05644C7.18757 5.93818 7.50173 5.90723 7.80483 5.96752C8.10792 6.02781 8.38633 6.17663 8.60485 6.39515C8.82337 6.61367 8.97219 6.89208 9.03248 7.19517C9.09277 7.49827 9.06182 7.81243 8.94356 8.09794C8.8253 8.38345 8.62503 8.62748 8.36808 8.79917C8.11113 8.97086 7.80903 9.0625 7.5 9.0625C7.0856 9.0625 6.68817 8.89788 6.39515 8.60485C6.10212 8.31183 5.9375 7.9144 5.9375 7.5Z"
                                        fill="#475569"
                                    />
                                </svg>
                                <input type="text" class="w-full ml-2 focus:outline-none focus:ring-0" value="Chương 1: Tiêu đề" />
                            </div>
                            <div class="flex flex-row items-center border border-[#CBD5E1] rounded-3xl mt-2 px-4 py-2">
                                <svg width="20" height="20" viewBox="0 0 20 20" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        d="M16.25 2.1875H3.75C3.3356 2.1875 2.93817 2.35212 2.64515 2.64515C2.35212 2.93817 2.1875 3.3356 2.1875 3.75V16.25C2.1875 16.6644 2.35212 17.0618 2.64515 17.3549C2.93817 17.6479 3.3356 17.8125 3.75 17.8125H16.25C16.6644 17.8125 17.0618 17.6479 17.3549 17.3549C17.6479 17.0618 17.8125 16.6644 17.8125 16.25V3.75C17.8125 3.3356 17.6479 2.93817 17.3549 2.64515C17.0618 2.35212 16.6644 2.1875 16.25 2.1875ZM15.9375 4.0625V9.04063L14.5422 7.64531C14.2492 7.35239 13.8518 7.18783 13.4375 7.18783C13.0232 7.18783 12.6258 7.35239 12.3328 7.64531L4.0625 15.9156V4.0625H15.9375ZM6.69219 15.9375L13.4375 9.19219L15.9375 11.6922V15.9375H6.69219ZM5.9375 7.5C5.9375 7.19097 6.02914 6.88887 6.20083 6.63192C6.37252 6.37497 6.61655 6.1747 6.90206 6.05644C7.18757 5.93818 7.50173 5.90723 7.80483 5.96752C8.10792 6.02781 8.38633 6.17663 8.60485 6.39515C8.82337 6.61367 8.97219 6.89208 9.03248 7.19517C9.09277 7.49827 9.06182 7.81243 8.94356 8.09794C8.8253 8.38345 8.62503 8.62748 8.36808 8.79917C8.11113 8.97086 7.80903 9.0625 7.5 9.0625C7.0856 9.0625 6.68817 8.89788 6.39515 8.60485C6.10212 8.31183 5.9375 7.9144 5.9375 7.5Z"
                                        fill="#475569"
                                    />
                                </svg>
                                <input type="text" class="w-full ml-2 focus:outline-none focus:ring-0" value="Chương 2: Tiêu đề" />
                            </div>
                            <div class="flex flex-row items-center border border-[#CBD5E1] rounded-3xl mt-2 px-4 py-2">
                                <svg width="20" height="20" viewBox="0 0 20 20" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        d="M16.25 2.1875H3.75C3.3356 2.1875 2.93817 2.35212 2.64515 2.64515C2.35212 2.93817 2.1875 3.3356 2.1875 3.75V16.25C2.1875 16.6644 2.35212 17.0618 2.64515 17.3549C2.93817 17.6479 3.3356 17.8125 3.75 17.8125H16.25C16.6644 17.8125 17.0618 17.6479 17.3549 17.3549C17.6479 17.0618 17.8125 16.6644 17.8125 16.25V3.75C17.8125 3.3356 17.6479 2.93817 17.3549 2.64515C17.0618 2.35212 16.6644 2.1875 16.25 2.1875ZM15.9375 4.0625V9.04063L14.5422 7.64531C14.2492 7.35239 13.8518 7.18783 13.4375 7.18783C13.0232 7.18783 12.6258 7.35239 12.3328 7.64531L4.0625 15.9156V4.0625H15.9375ZM6.69219 15.9375L13.4375 9.19219L15.9375 11.6922V15.9375H6.69219ZM5.9375 7.5C5.9375 7.19097 6.02914 6.88887 6.20083 6.63192C6.37252 6.37497 6.61655 6.1747 6.90206 6.05644C7.18757 5.93818 7.50173 5.90723 7.80483 5.96752C8.10792 6.02781 8.38633 6.17663 8.60485 6.39515C8.82337 6.61367 8.97219 6.89208 9.03248 7.19517C9.09277 7.49827 9.06182 7.81243 8.94356 8.09794C8.8253 8.38345 8.62503 8.62748 8.36808 8.79917C8.11113 8.97086 7.80903 9.0625 7.5 9.0625C7.0856 9.0625 6.68817 8.89788 6.39515 8.60485C6.10212 8.31183 5.9375 7.9144 5.9375 7.5Z"
                                        fill="#475569"
                                    />
                                </svg>
                                <input type="text" class="w-full ml-2 focus:outline-none focus:ring-0" value="Chương 3: Tiêu đề" />
                            </div>
                        </div>
                    </div> -->

                    <!-- Publish Config -->
                    <!-- <div class="px-6 py-4 border border-[#E2E8F0] rounded-3xl bg-white space-y-2">
                        <div class="flex flex-row justify-between items-center">
                            <div class="font-bold text-lg">Xuất bản</div>
                            <div class="flex flex-row">
                                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        d="M20.1924 15.287C20.1357 15.424 20.0396 15.5412 19.9163 15.6236C19.7929 15.7061 19.648 15.7501 19.4996 15.7501H4.49961C4.35119 15.7502 4.20607 15.7063 4.08263 15.6239C3.95918 15.5415 3.86296 15.4243 3.80615 15.2872C3.74933 15.1501 3.73448 14.9992 3.76347 14.8536C3.79245 14.7081 3.86398 14.5744 3.96899 14.4695L11.469 6.96948C11.5386 6.89974 11.6214 6.84443 11.7124 6.80668C11.8035 6.76894 11.9011 6.74951 11.9996 6.74951C12.0982 6.74951 12.1958 6.76894 12.2868 6.80668C12.3779 6.84443 12.4606 6.89974 12.5302 6.96948L20.0302 14.4695C20.1351 14.5744 20.2065 14.7081 20.2353 14.8536C20.2642 14.9991 20.2493 15.1499 20.1924 15.287Z"
                                        fill="#94A3B8"
                                    />
                                </svg>
                            </div>
                        </div> -->
                        <!-- Division line -->
                        <!-- <div class="border-b border-[#E2E8F0] my-4"></div> -->
                        <!-- Publish config-->
                        <!-- <div class="flex flex-row justify-between items-center">
                            <div class="flex flex-row items-center">
                                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        d="M20.2959 7.455L15.0459 2.205C14.9415 2.10039 14.8174 2.0174 14.6808 1.96078C14.5442 1.90416 14.3978 1.87501 14.25 1.875H5.25C4.75272 1.875 4.27581 2.07254 3.92417 2.42417C3.57254 2.77581 3.375 3.25272 3.375 3.75V20.25C3.375 20.7473 3.57254 21.2242 3.92417 21.5758C4.27581 21.9275 4.75272 22.125 5.25 22.125H18.75C19.2473 22.125 19.7242 21.9275 20.0758 21.5758C20.4275 21.2242 20.625 20.7473 20.625 20.25V8.25C20.625 7.95187 20.5066 7.66593 20.2959 7.455ZM15 5.34375L17.1562 7.5H15V5.34375ZM5.625 19.875V4.125H12.75V8.625C12.75 8.92337 12.8685 9.20952 13.0795 9.4205C13.2905 9.63147 13.5766 9.75 13.875 9.75H18.375V19.875H5.625Z"
                                        fill="#94A3B8"
                                    />
                                </svg>
                                <div class="flex flex-row ml-2">
                                    Trạng thái:
                                    <div class="font-bold ml-2">{{ publishConfig.status }}</div>
                                </div>
                            </div>
                            <button class="font-bold text-[#4F46E5]">Sửa</button>
                        </div>

                        <div class="flex flex-row justify-between items-center">
                            <div class="flex flex-row items-center">
                                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        d="M23.5309 11.5434C23.4962 11.4675 22.6749 9.64406 20.8609 7.83C18.4337 5.40656 15.3746 4.125 11.9996 4.125C8.62464 4.125 5.56557 5.40656 3.1412 7.83C1.32714 9.64406 0.505886 11.4675 0.468386 11.5434C0.404873 11.6874 0.37207 11.8431 0.37207 12.0005C0.37207 12.1579 0.404873 12.3135 0.468386 12.4575C0.503073 12.5344 1.32432 14.3569 3.13932 16.1709C5.56557 18.5944 8.62464 19.875 11.9996 19.875C15.3746 19.875 18.4337 18.5944 20.8571 16.1709C22.6721 14.3569 23.4934 12.5344 23.5281 12.4575C23.592 12.3137 23.6253 12.1581 23.6258 12.0008C23.6263 11.8434 23.594 11.6876 23.5309 11.5434ZM19.2128 14.6372C17.1999 16.6191 14.7737 17.625 11.9996 17.625C9.22557 17.625 6.79932 16.6191 4.78932 14.6362C3.9984 13.8537 3.31805 12.9667 2.76714 12C3.31821 11.0337 3.99854 10.1471 4.78932 9.36469C6.80026 7.38094 9.22557 6.375 11.9996 6.375C14.7737 6.375 17.199 7.38094 19.2099 9.36469C20.0008 10.147 20.6812 11.0336 21.2321 12C20.6811 12.9666 20.0008 13.8536 19.2099 14.6362L19.2128 14.6372ZM11.9996 7.875C11.1838 7.875 10.3863 8.11693 9.70791 8.57019C9.02956 9.02345 8.50084 9.66769 8.18863 10.4214C7.87642 11.1752 7.79473 12.0046 7.9539 12.8047C8.11306 13.6049 8.50593 14.3399 9.08282 14.9168C9.65971 15.4937 10.3947 15.8866 11.1949 16.0457C11.9951 16.2049 12.8245 16.1232 13.5782 15.811C14.332 15.4988 14.9762 14.9701 15.4294 14.2917C15.8827 13.6134 16.1246 12.8158 16.1246 12C16.1234 10.9064 15.6884 9.85787 14.9151 9.08455C14.1418 8.31124 13.0933 7.87624 11.9996 7.875ZM11.9996 13.875C11.6288 13.875 11.2663 13.765 10.9579 13.559C10.6496 13.353 10.4093 13.0601 10.2674 12.7175C10.1254 12.3749 10.0883 11.9979 10.1607 11.6342C10.233 11.2705 10.4116 10.9364 10.6738 10.6742C10.936 10.412 11.2701 10.2334 11.6338 10.161C11.9976 10.0887 12.3746 10.1258 12.7172 10.2677C13.0598 10.4096 13.3526 10.65 13.5586 10.9583C13.7647 11.2666 13.8746 11.6292 13.8746 12C13.8746 12.4973 13.6771 12.9742 13.3255 13.3258C12.9738 13.6775 12.4969 13.875 11.9996 13.875Z"
                                        fill="#94A3B8"
                                    />
                                </svg>

                                <div class="flex flex-row ml-2">
                                    Trạng thái hiển thị:
                                    <div class="font-bold ml-2">{{ publishConfig.displayStatus }}</div>
                                </div>
                            </div>
                            <button class="font-bold text-[#4F46E5]">Sửa</button>
                        </div>

                        <div class="flex flex-row justify-between items-center">
                            <div class="flex flex-row items-center">
                                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        d="M19.5 2.625H17.625V2.25C17.625 1.95163 17.5065 1.66548 17.2955 1.4545C17.0845 1.24353 16.7984 1.125 16.5 1.125C16.2016 1.125 15.9155 1.24353 15.7045 1.4545C15.4935 1.66548 15.375 1.95163 15.375 2.25V2.625H8.625V2.25C8.625 1.95163 8.50647 1.66548 8.2955 1.4545C8.08452 1.24353 7.79837 1.125 7.5 1.125C7.20163 1.125 6.91548 1.24353 6.7045 1.4545C6.49353 1.66548 6.375 1.95163 6.375 2.25V2.625H4.5C4.00272 2.625 3.52581 2.82254 3.17417 3.17417C2.82254 3.52581 2.625 4.00272 2.625 4.5V19.5C2.625 19.9973 2.82254 20.4742 3.17417 20.8258C3.52581 21.1775 4.00272 21.375 4.5 21.375H19.5C19.9973 21.375 20.4742 21.1775 20.8258 20.8258C21.1775 20.4742 21.375 19.9973 21.375 19.5V4.5C21.375 4.00272 21.1775 3.52581 20.8258 3.17417C20.4742 2.82254 19.9973 2.625 19.5 2.625ZM6.375 4.875C6.375 5.17337 6.49353 5.45952 6.7045 5.6705C6.91548 5.88147 7.20163 6 7.5 6C7.79837 6 8.08452 5.88147 8.2955 5.6705C8.50647 5.45952 8.625 5.17337 8.625 4.875H15.375C15.375 5.17337 15.4935 5.45952 15.7045 5.6705C15.9155 5.88147 16.2016 6 16.5 6C16.7984 6 17.0845 5.88147 17.2955 5.6705C17.5065 5.45952 17.625 5.17337 17.625 4.875H19.125V7.125H4.875V4.875H6.375ZM4.875 19.125V9.375H19.125V19.125H4.875ZM10.5 11.625V16.875C10.5 17.1734 10.3815 17.4595 10.1705 17.6705C9.95952 17.8815 9.67337 18 9.375 18C9.07663 18 8.79048 17.8815 8.5795 17.6705C8.36853 17.4595 8.25 17.1734 8.25 16.875V13.4363C7.98232 13.5241 7.69141 13.5083 7.4348 13.392C7.17819 13.2757 6.97456 13.0674 6.86416 12.8082C6.75377 12.549 6.74464 12.2578 6.8386 11.9922C6.93255 11.7266 7.12274 11.5059 7.37156 11.3737L8.87156 10.6237C9.04272 10.5381 9.23289 10.4975 9.4241 10.5059C9.6153 10.5142 9.80122 10.5712 9.96425 10.6715C10.1273 10.7717 10.2621 10.9119 10.3558 11.0787C10.4495 11.2456 10.4992 11.4336 10.5 11.625ZM16.2647 14.8013L15.3656 15.75H15.75C16.0484 15.75 16.3345 15.8685 16.5455 16.0795C16.7565 16.2905 16.875 16.5766 16.875 16.875C16.875 17.1734 16.7565 17.4595 16.5455 17.6705C16.3345 17.8815 16.0484 18 15.75 18H12.75C12.5302 17.9999 12.3151 17.9354 12.1315 17.8145C11.9479 17.6936 11.8038 17.5215 11.7169 17.3195C11.6301 17.1176 11.6043 16.8946 11.6428 16.6781C11.6812 16.4617 11.7823 16.2612 11.9334 16.1016L14.5734 13.3125C14.6068 13.2556 14.6246 13.1909 14.625 13.125C14.6252 13.0423 14.5981 12.9618 14.5478 12.8961C14.4975 12.8304 14.4269 12.7832 14.347 12.7618C14.2671 12.7404 14.1823 12.746 14.1059 12.7778C14.0296 12.8096 13.9658 12.8657 13.9247 12.9375C13.7726 13.1901 13.5275 13.3729 13.242 13.4465C12.9566 13.5202 12.6536 13.4789 12.3983 13.3315C12.143 13.184 11.9558 12.9423 11.8769 12.6582C11.798 12.3741 11.8338 12.0704 11.9766 11.8125C12.2655 11.312 12.7114 10.9208 13.2453 10.6997C13.7792 10.4785 14.3712 10.4397 14.9294 10.5892C15.4876 10.7388 15.9808 11.0684 16.3326 11.5269C16.6844 11.9854 16.875 12.5471 16.875 13.125C16.8767 13.6956 16.6909 14.2509 16.3463 14.7056C16.3211 14.7392 16.2939 14.7711 16.2647 14.8013Z"
                                        fill="#94A3B8"
                                    />
                                </svg>

                                <div class="flex flex-row ml-2">
                                    Lên lịch xuất bản:
                                    <div class="font-bold ml-2">{{ publishConfig.schedulePublish }}</div>
                                </div>
                            </div>
                            <button class="font-bold text-[#4F46E5]">Sửa</button>
                        </div>

                        <div class="flex flex-row justify-between items-center">
                            <div class="flex flex-row items-center">
                                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
                                    <path
                                        d="M21.5344 7.76621L5.04 2.70371L5.025 2.69902C4.74548 2.6175 4.45082 2.60219 4.16436 2.65431C3.8779 2.70643 3.60751 2.82455 3.37463 2.9993C3.14174 3.17406 2.95275 3.40065 2.82263 3.66113C2.69252 3.9216 2.62485 4.2088 2.625 4.49996V18C2.625 18.4963 2.82177 18.9723 3.17218 19.3238C3.5226 19.6753 3.99807 19.8735 4.49437 19.875C4.67394 19.8747 4.85257 19.8491 5.025 19.799H5.04L12.375 17.549V18.375C12.375 18.8722 12.5725 19.3492 12.9242 19.7008C13.2758 20.0524 13.7527 20.25 14.25 20.25H17.25C17.7473 20.25 18.2242 20.0524 18.5758 19.7008C18.9275 19.3492 19.125 18.8722 19.125 18.375V15.4743L21.5344 14.7346C21.9209 14.6182 22.2597 14.3807 22.5011 14.0571C22.7424 13.7336 22.8735 13.3411 22.875 12.9375V9.56246C22.8733 9.15898 22.7421 8.7667 22.5008 8.44334C22.2595 8.11999 21.9207 7.88264 21.5344 7.76621ZM4.875 17.4918V5.00902L12.375 7.31246V15.1875L4.875 17.4918ZM16.875 18H14.625V16.8543L16.875 16.1643V18ZM20.625 12.6609L14.625 14.5012V7.99965L20.625 9.84371V12.6609Z"
                                        fill="#94A3B8"
                                    />
                                </svg>

                                <div class="flex flex-row ml-2">
                                    Tiếp thị:
                                    <div class="font-bold ml-2">{{ publishConfig.marketing }}</div>
                                </div>
                            </div>
                            <button class="font-bold text-[#4F46E5]">Sửa</button>
                        </div>

                        <div class="flex flex-row justify-between text-sm">
                            <button class="px-4 py-2 text-gray-500 font-bold border border-[#E2E8F0] rounded-3xl">Lưu bản nháp</button>
                            <button class="px-4 py-2 text-[#fff] font-bold bg-[#4F46E5] rounded-3xl">Xuất bản</button>
                        </div> 
                    </div> -->
                </div>
            </div>
        </div>
        <!-- Recovery Confirmation Dialog -->
        <AlertDialog :open="isRecoverDialogOpen" @update:open="isRecoverDialogOpen = $event">
            <AlertDialogContent>
                <AlertDialogHeader>
                    <AlertDialogTitle>Xác nhận phục hồi</AlertDialogTitle>
                    <AlertDialogDescription>
                        Bạn có chắc chắn muốn hủy bỏ tất cả thay đổi chưa lưu và phục hồi nội dung từ lần lưu cuối cùng không? Hành động này không thể hoàn tác.
                    </AlertDialogDescription>
                </AlertDialogHeader>
                <AlertDialogFooter>
                    <AlertDialogCancel @click="isRecoverDialogOpen = false" :disabled="isRecovering">Hủy</AlertDialogCancel>
                    <AlertDialogAction @click="handleRecoverConfirmed" class="bg-orange-600 hover:bg-orange-700" :disabled="isRecovering">
                        <span v-if="isRecovering">Đang phục hồi...</span>
                        <span v-else>Xác nhận phục hồi</span>
                    </AlertDialogAction>
                </AlertDialogFooter>
            </AlertDialogContent>
        </AlertDialog>
        <!-- Delete Chapter Confirmation Dialog -->
        <AlertDialog :open="isDeleteDialogOpen" @update:open="isDeleteDialogOpen = $event">
            <AlertDialogContent>
                <AlertDialogHeader>
                    <AlertDialogTitle>Xác nhận xóa chương</AlertDialogTitle>
                    <AlertDialogDescription>
                        Bạn có chắc chắn muốn xóa chương
                        <span class="font-semibold">"{{ chapterToDelete?.title }}"</span>?
                        Hành động này không thể hoàn tác.
                    </AlertDialogDescription>
                </AlertDialogHeader>
                <AlertDialogFooter>
                    <AlertDialogCancel @click="isDeleteDialogOpen = false">Hủy</AlertDialogCancel>
                    <AlertDialogAction @click="confirmDeleteChapter" class="bg-red-600 hover:bg-red-700">
                        Xác nhận xóa
                    </AlertDialogAction>
                </AlertDialogFooter>
            </AlertDialogContent>
        </AlertDialog>
        <!-- Add New Genre Dialog -->
        <AlertDialog :open="isAddGenreDialogOpen" @update:open="isAddGenreDialogOpen = $event">
            <AlertDialogContent ref="addGenreDialog">
                <AlertDialogHeader>
                    <AlertDialogTitle>Thêm thể loại mới</AlertDialogTitle>
                    <AlertDialogDescription>
                        Nhập tên và mô tả cho thể loại mới.
                    </AlertDialogDescription>
                </AlertDialogHeader>
                <div class="space-y-4 py-2">
                    <div>
                        <label for="new-genre-name" class="block text-sm font-medium text-gray-700 mb-1">Tên thể loại <span class="text-red-500">*</span></label>
                        <Input id="new-genre-name" v-model="newGenreData.name" placeholder="Ví dụ: Tiên Hiệp Hiện Đại" />
                    </div>
                    <div>
                        <label for="new-genre-description" class="block text-sm font-medium text-gray-700 mb-1">Mô tả (tùy chọn)</label>
                        <Textarea id="new-genre-description" v-model="newGenreData.description" placeholder="Mô tả ngắn về thể loại..." rows="3" />
                    </div>
                </div>
                <AlertDialogFooter>
                    <AlertDialogCancel @click="handleAddGenreCancel">Hủy</AlertDialogCancel>
                    <AlertDialogAction @click="handleAddGenreConfirm" class="bg-indigo-600 hover:bg-indigo-700">
                        Lưu thể loại
                    </AlertDialogAction>
                </AlertDialogFooter>
            </AlertDialogContent>
        </AlertDialog>
    </div>
</template>

<style>
@import 'quill/dist/quill.snow.css';

.background-img {
    background-image: url("../../assets/images/bg-1.png");
    background-size: cover;
    background-position: center;
    background-attachment: fixed;
}
.ql-container {
    font-size: 1rem; /* Adjust base font size if needed */
    height: calc(100% - 42px); /* Subtract toolbar height */
    overflow-y: auto;
}
.ql-editor {
    min-height: 200px; /* Minimum editing height */
}

/* Style for selected chapter */
.chapter-item-selected {
    border-color: #6366f1; /* indigo-500 */
    background-color: #eef2ff; /* indigo-50 */
    font-weight: 600;
    color: #4338ca; /* indigo-800 */
}

/* Custom scrollbar for chapter list (optional) */
.max-h-\[calc\(10\*2\.75rem\)\]::-webkit-scrollbar {
  width: 6px;
}
.max-h-\[calc\(10\*2\.75rem\)\]::-webkit-scrollbar-track {
  background: #f1f5f9; /* gray-100 */
  border-radius: 3px;
}
.max-h-\[calc\(10\*2\.75rem\)\]::-webkit-scrollbar-thumb {
  background: #cbd5e1; /* gray-300 */
  border-radius: 3px;
}
.max-h-\[calc\(10\*2\.75rem\)\]::-webkit-scrollbar-thumb:hover {
  background: #94a3b8; /* gray-400 */
}

.ql-toolbar.ql-snow {
    border: none !important;
    margin-bottom: 10px !important;
}

.ql-container.ql-snow {
    border: none !important;
    height: calc(100% - 42px) !important;
}

#editor {
    border-top: 1px solid #e5e7eb;
    padding-top: 10px;
    display: flex;
    flex-direction: column;
    flex-grow: 1;
    height: 100%; /* Make sure parent provides height */
}

:deep(.ql-container) {
    flex-grow: 1;
    display: flex;
    flex-direction: column;
}
:deep(.ql-editor) {
    flex-grow: 1;
    overflow-y: auto;
}

.overflow-y-auto::-webkit-scrollbar { width: 6px; }
.overflow-y-auto::-webkit-scrollbar-track { background: #f1f1f1; border-radius: 3px; }
.overflow-y-auto::-webkit-scrollbar-thumb { background: #c1c1c1; border-radius: 3px; }
.overflow-y-auto::-webkit-scrollbar-thumb:hover { background: #a1a1a1; }
textarea { overflow: hidden; }

/* Custom Scrollbar */
.ql-editor::-webkit-scrollbar {
    width: 6px;
}

.ql-editor::-webkit-scrollbar-track {
    background: #f1f1f1;
    border-radius: 3px;
}

.ql-editor::-webkit-scrollbar-thumb {
    background: #888;
    border-radius: 3px;
}

.ql-editor::-webkit-scrollbar-thumb:hover {
    background: #555;
}

.color-custom {
    background-color: #f6b93b;
}

.color-custom:hover {
    background-color: rgb(238, 162, 54);
}

.red-custom {
    color: #c66264;
}
</style>
