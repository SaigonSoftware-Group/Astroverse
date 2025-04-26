<script>
import Quill from "quill";
import "quill/dist/quill.snow.css";
// Mock API - replace with actual API calls
// import storyApi from '@/api/story'; // Assuming you have an API service

// Mock Genres - replace or fetch from API
const availableGenres = ['Hành động', 'Viễn tưởng', 'Tình cảm', 'Kinh dị', 'Hài hước', 'Trinh thám', 'Phiêu lưu'];

export default {
    name: 'StoryEditor',
    props: {
        id: { type: String, default: null }, // Received from router
        isNew: { type: Boolean, default: false } // Received from router
    },
    data() {
        return {
            story: { // Will be populated by API call or default for new
                title: '',
                description: '', // Added description field
                genres: [], // Added genres array
                Create_at: null, // Added for daysAgo calculation
                Author_name: '', // Added for display
                // ... other story properties like Author_id etc.
            },
            chapters: [ // Example chapter structure, fetch from API
                // { ID: 1, Title: "Chapter 1", Content: "..." }
            ],
            availableGenres: availableGenres, // Genres for the dropdown/selector
            status: { // Example status, adapt as needed
                "Đã lưu": false,
                "Đã xét duyệt": false,
                "Xuất bản": false,
            },
            publishConfig: { // Example config, adapt as needed
                status: "Nháp",
                displayStatus: "Công khai",
                schedulePublish: "Tắt",
                marketing: "Tắt",
            },
            editor: {
                title: null, // Story title (can be bound directly to story.title)
                chapter: null, // Current chapter title being edited
                content: null, // Current chapter content being edited
                quill: null,
            },
            currentChapterId: null, // Track which chapter is being edited
            chapterSummary: "", // Summary for the current chapter
        };
    },
    async created() {
        if (!this.isNew && this.id) {
            await this.fetchStoryData();
        } else {
            // Initialize for a new story
            this.story.title = 'Tiêu đề truyện mới';
            this.story.description = 'Mô tả cho truyện mới...';
            // Add a default empty chapter for new stories
            this.chapters = [{ ID: Date.now(), Title: 'Chương 1', Content: 'Nội dung chương mới...' }];
            this.selectChapter(this.chapters[0].ID);
        }
        // Initialize editor content based on the selected chapter or default
        this.initializeEditorContent();
    },
    mounted() {
        this.initializeQuill();
        this.autoGrowTextarea(); // Initial call for description textarea
        this.autoGrowChapterSummary(); // Initial call for chapter summary textarea
    },
    computed: {
        daysAgo() {
            if (!this.story.Create_at) return 0;
            const date = new Date(this.story.Create_at);
            const now = new Date();
            const diffTime = Math.abs(now - date);
            const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
            return diffDays;
        },
        wordCount_Time() {
            const content = this.editor.quill ? this.editor.quill.getText() : '';
            const words = content.trim().split(/\s+/).filter(Boolean).length;
            const minutes = Math.ceil(words / 250);
            return { words, minutes };
        },
    },
    methods: {
        async fetchStoryData() {
            console.log("Fetching data for story ID:", this.id);
            try {
                // Replace with your actual API call
                // const response = await storyApi.fetchOne(this.id);
                // Mock response:
                const response = {
                    meta: { id: this.id, title: `Truyện ${this.id}`, description: `Mô tả đã tải cho truyện ${this.id}. Consectetur adipiscing elit.`, genres: ['Viễn tưởng', 'Hành động'], Create_at: '2024-01-15', Author_name: 'Tác giả A' },
                    chapters: [{ ID: 1, Title: "Chương 1: Bắt đầu", Content: `Nội dung chương 1 cho truyện ${this.id}... Lorem ipsum dolor sit amet.` }, { ID: 2, Title: "Chương 2: Tiếp diễn", Content: `Nội dung chương 2 cho truyện ${this.id}... Sed do eiusmod tempor incididunt ut labore et dolore magna aliqua.` }]
                };
                this.story = { ...this.story, ...response.meta };
                this.chapters = response.chapters;
                // Select the first chapter by default if chapters exist
                if (this.chapters.length > 0) {
                    this.selectChapter(this.chapters[0].ID);
                } else {
                     // Handle case with no chapters if needed
                    this.currentChapterId = null;
                }
                this.initializeEditorContent(); // Re-initialize editor after data fetch
            } catch (error) {
                console.error("Error fetching story data:", error);
                // Handle error (e.g., show a message to the user)
            }
        },
        initializeEditorContent() {
            // Set initial editor content based on the selected chapter or default
            const chapter = this.chapters.find(c => c.ID === this.currentChapterId);
            // this.editor.title = this.story.title; // Bind title directly in template
            this.editor.chapter = chapter ? chapter.Title : '';
            this.editor.content = chapter ? chapter.Content : '';

            // Update Quill content if it's already mounted
            if (this.editor.quill) {
                this.updateQuillContent();
            }
        },
        updateQuillContent() {
            // Clear existing content
            this.editor.quill.setContents([]);
            // Insert new chapter title and content
            if (this.editor.chapter) {
                this.editor.quill.insertText(0, this.editor.chapter + "\n\n");
                this.editor.quill.formatText(0, this.editor.chapter.length, {
                    bold: true,
                    size: "large",
                    align: "center",
                });
                if (this.editor.content) {
                     this.editor.quill.insertText(this.editor.chapter.length + 2, this.editor.content);
                     this.editor.quill.formatText(this.editor.chapter.length + 2, this.editor.content.length, {
                        align: "justify", // Or keep default alignment
                    });
                }
            } else if (this.editor.content) {
                 this.editor.quill.insertText(0, this.editor.content);
                 this.editor.quill.formatText(0, this.editor.content.length, {
                    align: "justify", // Or keep default alignment
                });
            }
             // Set cursor to the start or end as preferred
            this.editor.quill.setSelection(0, 0);
        },
        initializeQuill() {
            if (this.editor.quill) return; // Prevent re-initialization

            const toolbarOptions = [ // Copied from WritingPage
                ["bold", "italic", "underline", "strike"],
                [{ header: 1 }, { header: 2 }],
                [{ list: "ordered" }, { list: "bullet" }],
                [{ script: "sub" }, { script: "super" }],
                [{ indent: "-1" }, { indent: "+1" }],
                [{ size: ["small", false, "large", "huge"] }],
                [{ header: [1, 2, 3, 4, 5, 6, false] }],
                [{ color: [] }, { background: [] }],
                [{ font: [] }],
                [{ align: [] }],
                ["clean"],
            ];

            this.editor.quill = new Quill("#editor", {
                modules: {
                    toolbar: toolbarOptions,
                },
                theme: "snow",
            });

            // Set initial content after Quill is initialized
            this.updateQuillContent();

            // Optional: Listen for text changes to update underlying data
            this.editor.quill.on('text-change', () => {
                const currentChapter = this.chapters.find(c => c.ID === this.currentChapterId);
                if (currentChapter) {
                    // Basic extraction, might need refinement based on how title/content are structured
                    const delta = this.editor.quill.getContents();
                    // This is a simplified way; robust parsing might be needed
                    // Assuming title is the first line, bold, centered, large
                    let contentStartIndex = 0;
                    if (delta.ops[0]?.insert.includes('\n') && delta.ops[0]?.attributes?.bold && delta.ops[0]?.attributes?.align === 'center') {
                         currentChapter.Title = delta.ops[0].insert.split('\n')[0].trim();
                         contentStartIndex = delta.ops[0].insert.length; // Adjust index based on actual structure
                    }
                    currentChapter.Content = this.editor.quill.getText(contentStartIndex).trim(); // Get text after title part
                    // Mark as potentially unsaved
                    this.status['Đã lưu'] = false;
                }
            });
        },
        selectChapter(chapterId) {
            this.currentChapterId = chapterId;
            this.initializeEditorContent(); // Load content for the selected chapter
        },
        addChapter() {
            const newChapter = {
                ID: Date.now(), // Simple unique ID generation
                Title: `Chương ${this.chapters.length + 1}`,
                Content: 'Nội dung chương mới...'
            };
            this.chapters.push(newChapter);
            this.selectChapter(newChapter.ID); // Select the newly added chapter
        },
        deleteChapter(chapterId) {
            this.chapters = this.chapters.filter(c => c.ID !== chapterId);
            // Select the previous chapter or first chapter if the deleted one was selected
            if (this.currentChapterId === chapterId) {
                const newSelectedId = this.chapters.length > 0 ? this.chapters[this.chapters.length - 1].ID : null;
                this.selectChapter(newSelectedId);
            }
        },
        // Methods from WritingPage for status buttons and textareas
        handleButtonClick(type) {
             console.log(`Button clicked: ${type}`);
             if (type === 'Đã lưu') this.handleSave();
             // Add logic for other buttons if needed
        },
        handleSave() {
            console.log('Saving story and chapters...');
            // Add actual save logic here (API call)
            // Update status after successful save
            this.status['Đã lưu'] = true;
            console.log('Story data:', this.story);
            console.log('Chapters data:', this.chapters);
        },
        autoGrowTextarea() {
            const textarea = this.$refs.descriptionTextarea;
            if (textarea) {
                textarea.style.height = "auto";
                textarea.style.height = textarea.scrollHeight + "px";
            }
        },
         autoGrowChapterSummary() {
            const textarea = this.$refs.chapterSummaryTextarea;
             if (textarea) {
                textarea.style.height = "auto";
                textarea.style.height = textarea.scrollHeight + "px";
             }
        },
        // Add other methods from WritingPage if needed (handleReview, handlePublish)
    },
    watch: {
        // Watch for route changes if the component is reused for different stories without full reload
        '$route.params.id'(newId, oldId) {
            if (newId && newId !== oldId) {
                this.fetchStoryData();
            }
        },
        // Watch for changes in story description to auto-grow textarea
        'story.description'() {
            this.$nextTick(() => {
                this.autoGrowTextarea();
            });
        },
         // Watch for changes in chapter summary to auto-grow textarea
        chapterSummary() {
             this.$nextTick(() => {
                this.autoGrowChapterSummary();
             });
        }
    }
}
</script>

<template>
    <div class="background-img text-gray-800 p-8 min-h-screen">
        <!-- Header Section (similar to WritingPage) -->
        <div class="mt-0 mx-0 flex flex-col">
            <div class="flex flex-row justify-between">
                <div class="flex flex-col">
                    <!-- Story Title Input -->
                    <div class="mb-2">
                         <input type="text" v-model="story.title" placeholder="Tiêu đề truyện" class="text-xl font-bold bg-transparent border-none focus:ring-0 p-0 w-full"/>
                    </div>
                    <!-- Meta Info -->
                    <div class="flex flex-row gap-4 text-gray-600 text-sm">
                        <div v-if="!isNew">Xuất bản {{ daysAgo }} ngày trước</div>
                        <div v-if="story.Author_name">Bởi {{ story.Author_name }}</div>
                    </div>
                </div>
                <!-- Status Buttons -->
                <div class="flex flex-row gap-4 mt-1 font-semibold">
                     <button
                        v-for="(value, key) in status"
                        :key="key"
                        @click="handleButtonClick(key)"
                        :class="['flex items-center gap-2 px-4 py-1 border border-[#CBD5E1] rounded-3xl text-sm', value ? '' : 'bg-[#4F46E5] text-[#fff] hover:bg-indigo-700', !value ? '' : 'hover:bg-gray-100']"
                    >
                        <svg v-if="value" width="16" height="16" viewBox="0 0 18 18" fill="none" xmlns="http://www.w3.org/2000/svg">
                            <path d="M9 0.875C7.39303 0.875 5.82214 1.35152 4.486 2.24431C3.14985 3.1371 2.10844 4.40605 1.49348 5.8907C0.87852 7.37535 0.717618 9.00901 1.03112 10.5851C1.34463 12.1612 2.11846 13.6089 3.25476 14.7452C4.39106 15.8815 5.8388 16.6554 7.41489 16.9689C8.99099 17.2824 10.6247 17.1215 12.1093 16.5065C13.594 15.8916 14.8629 14.8502 15.7557 13.514C16.6485 12.1779 17.125 10.607 17.125 9C17.1227 6.84581 16.266 4.78051 14.7427 3.25727C13.2195 1.73403 11.1542 0.877275 9 0.875ZM12.5672 7.56719L8.19219 11.9422C8.13414 12.0003 8.06521 12.0464 7.98934 12.0778C7.91347 12.1093 7.83214 12.1255 7.75 12.1255C7.66787 12.1255 7.58654 12.1093 7.51067 12.0778C7.43479 12.0464 7.36586 12.0003 7.30782 11.9422L5.43282 10.0672C5.31554 9.94991 5.24966 9.79085 5.24966 9.625C5.24966 9.45915 5.31554 9.30009 5.43282 9.18281C5.55009 9.06554 5.70915 8.99965 5.875 8.99965C6.04086 8.99965 6.19992 9.06554 6.31719 9.18281L7.75 10.6164L11.6828 6.68281C11.7409 6.62474 11.8098 6.57868 11.8857 6.54725C11.9616 6.51583 12.0429 6.49965 12.125 6.49965C12.2071 6.49965 12.2884 6.51583 12.3643 6.54725C12.4402 6.57868 12.5091 6.62474 12.5672 6.68281C12.6253 6.74088 12.6713 6.80982 12.7027 6.88569C12.7342 6.96156 12.7504 7.04288 12.7504 7.125C12.7504 7.20712 12.7342 7.28844 12.7027 7.36431C12.6713 7.44018 12.6253 7.50912 12.5672 7.56719Z" fill="#22C55E"/>
                        </svg>
                        {{ key }}
                    </button>
                </div>
            </div>
        </div>

        <!-- Main Content Area -->
        <div class="w-full mx-0 mt-4 flex flex-row gap-4">
            <!-- Left Editor -->
            <div class="flex flex-col bg-white border rounded-3xl w-2/3 px-4 pb-4">
                <!-- Editor Title (handled above) -->
                <!-- Editor Quill -->
                <div id="editor" class="h-[calc(100vh-250px)]"> {/* Adjust height as needed */}
                    {/* Quill editor mounts here */}
                </div>
                <div class="flex flex-row mt-4 mx-2 mb-0 font-medium text-sm text-gray-500">
                    Số từ: {{ wordCount_Time.words }} từ - Thời gian đọc: ~ {{ wordCount_Time.minutes }} phút
                </div>
            </div>

            <!-- Right Config Panel -->
            <div class="w-1/3 flex flex-col space-y-4">
                 <!-- Novel Description -->
                <div class="px-6 py-4 border border-[#E2E8F0] rounded-3xl bg-white space-y-2">
                    <div class="font-bold text-lg">Mô tả truyện</div>
                     <div class="relative mt-2">
                        <textarea
                            v-model="story.description"
                            ref="descriptionTextarea"
                            @input="autoGrowTextarea"
                            placeholder="Nhập mô tả cho truyện..."
                            class="w-full px-4 py-2 border border-[#CBD5E1] rounded-xl resize-none focus:outline-none focus:ring-1 focus:ring-indigo-500 min-h-[100px] overflow-hidden text-sm"
                        ></textarea>
                     </div>
                </div>

                <!-- Genres Selection -->
                <div class="px-6 py-4 border border-[#E2E8F0] rounded-3xl bg-white space-y-2">
                    <div class="font-bold text-lg">Thể loại</div>
                    <div class="mt-2">
                        {/* Simple Multi-select Dropdown */}
                        <select multiple v-model="story.genres" class="w-full px-4 py-2 border border-[#CBD5E1] rounded-xl focus:outline-none focus:ring-1 focus:ring-indigo-500 text-sm">
                            <option v-for="genre in availableGenres" :key="genre" :value="genre">{{ genre }}</option>
                        </select>
                         {/* Display selected genres as tags (optional) */}
                        <div class="mt-2 flex flex-wrap gap-2">
                            <span v-for="genre in story.genres" :key="genre" class="bg-indigo-100 text-indigo-700 text-xs font-medium px-2.5 py-0.5 rounded-full">
                                {{ genre }}
                            </span>
                        </div>
                    </div>
                </div>

                <!-- Chapter Management -->
                <div class="px-6 py-4 border border-[#E2E8F0] rounded-3xl bg-white space-y-2">
                    <div class="flex flex-row justify-between items-center">
                        <div class="font-bold text-lg">Chương truyện</div>
                         <button @click="addChapter" class="text-indigo-600 hover:text-indigo-800">
                            <svg xmlns="http://www.w3.org/2000/svg" class="h-6 w-6" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                                <path stroke-linecap="round" stroke-linejoin="round" d="M12 4v16m8-8H4" />
                            </svg>
                        </button>
                    </div>
                    <div class="flex flex-col max-h-60 overflow-y-auto space-y-2 pr-2"> 
                        <div v-for="chap in chapters" :key="chap.ID"
                            @click="selectChapter(chap.ID)"
                            :class="['flex flex-row items-center border rounded-xl px-4 py-2 cursor-pointer hover:bg-gray-100', currentChapterId === chap.ID ? 'border-indigo-500 bg-indigo-50' : 'border-[#CBD5E1]']">
                            <span class="flex-grow text-sm truncate">{{ chap.Title }}</span>
                             <button @click.stop="deleteChapter(chap.ID)" class="text-red-500 hover:text-red-700 ml-2 p-1">
                                 <svg xmlns="http://www.w3.org/2000/svg" class="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor" stroke-width="2">
                                    <path stroke-linecap="round" stroke-linejoin="round" d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16" />
                                </svg>
                             </button>
                        </div>
                        <div v-if="chapters.length === 0" class="text-sm text-gray-500 text-center py-2">Chưa có chương nào.</div>
                    </div>
                </div>

                <!-- Chapter Summary (if needed, similar to WritingPage) -->
                 <div class="px-6 py-4 border border-[#E2E8F0] rounded-3xl bg-white space-y-2">
                    <div class="font-bold text-lg">Tóm tắt chương</div>
                    <div class="relative mt-2">
                        <textarea
                            v-model="chapterSummary"
                            maxlength="300"
                            rows="4"
                            ref="chapterSummaryTextarea"
                            @input="autoGrowChapterSummary"
                            placeholder="Nhập tóm tắt cho chương hiện tại..."
                            class="w-full px-4 py-2 border border-[#CBD5E1] rounded-xl resize-none focus:outline-none focus:ring-1 focus:ring-indigo-500 min-h-[100px] overflow-hidden text-sm"
                        ></textarea>
                        <div class="absolute bottom-2 right-4 text-xs text-gray-500">{{ chapterSummary.length }}/300</div>
                    </div>
                </div>

                <!-- Publish Config (similar to WritingPage) -->
                <div class="px-6 py-4 border border-[#E2E8F0] rounded-3xl bg-white space-y-2">
                     <div class="flex flex-row justify-between items-center">
                        <div class="font-bold text-lg">Xuất bản</div>
                        {/* Optional icon */}
                    </div>
                    <div class="border-b border-[#E2E8F0] my-2"></div>
                    {/* Config items */}
                    <div class="text-sm space-y-3">
                         <div class="flex flex-row justify-between items-center">
                            <span>Trạng thái: <span class="font-semibold ml-1">{{ publishConfig.status }}</span></span>
                            <button class="font-semibold text-indigo-600 hover:text-indigo-800 text-xs">Sửa</button>
                        </div>
                         <div class="flex flex-row justify-between items-center">
                            <span>Hiển thị: <span class="font-semibold ml-1">{{ publishConfig.displayStatus }}</span></span>
                            <button class="font-semibold text-indigo-600 hover:text-indigo-800 text-xs">Sửa</button>
                        </div>
                         <div class="flex flex-row justify-between items-center">
                            <span>Lên lịch: <span class="font-semibold ml-1">{{ publishConfig.schedulePublish }}</span></span>
                            <button class="font-semibold text-indigo-600 hover:text-indigo-800 text-xs">Sửa</button>
                        </div>
                         <div class="flex flex-row justify-between items-center">
                            <span>Tiếp thị: <span class="font-semibold ml-1">{{ publishConfig.marketing }}</span></span>
                            <button class="font-semibold text-indigo-600 hover:text-indigo-800 text-xs">Sửa</button>
                        </div>
                    </div>
                     <div class="border-b border-[#E2E8F0] my-2"></div>
                     {/* Action Buttons */}
                    <div class="flex flex-row justify-between text-sm pt-2">
                        <button @click="handleSave" class="px-4 py-2 text-gray-700 font-semibold border border-[#E2E8F0] rounded-3xl hover:bg-gray-100">Lưu bản nháp</button>
                        <button class="px-4 py-2 text-white font-semibold bg-[#4F46E5] rounded-3xl hover:bg-indigo-700">Xuất bản</button>
                    </div>
                </div>
            </div>
        </div>
    </div>
</template>

<style> /* Copied and adapted from WritingPage */
.ql-toolbar.ql-snow {
    border: none !important;
    border-bottom: 1px solid #e5e7eb !important; /* Add border below toolbar */
    margin-bottom: 10px !important;
    padding: 8px !important;
}

.ql-container.ql-snow {
    border: none !important;
    /* height: calc(100% - 52px) !important; */ /* Let container grow naturally */
    font-size: 1rem; /* Adjust base font size if needed */
}

#editor {
    /* border-top: 1px solid #e5e7eb; */ /* Moved border to toolbar bottom */
    padding-top: 10px;
    display: flex;
    flex-direction: column;
    overflow: hidden; /* Prevent editor from causing main scroll */
}

.ql-editor {
    /* min-height: 200px; */ /* Remove fixed min-height */
    height: 100%; /* Fill the container */
    padding: 12px !important;
    overflow-y: auto; /* Enable scrolling within the editor */
    text-align: left !important;
    line-height: 1.6;
}

/* Custom Scrollbar for Quill Editor */
.ql-editor::-webkit-scrollbar {
    width: 6px;
}
.ql-editor::-webkit-scrollbar-track {
    background: #f1f1f1;
    border-radius: 3px;
}
.ql-editor::-webkit-scrollbar-thumb {
    background: #bdbdbd;
    border-radius: 3px;
}
.ql-editor::-webkit-scrollbar-thumb:hover {
    background: #888;
}

/* Background Style */
.background-img {
    background-image: url("../../assets/images/bg-1.png");
    background-size: cover;
    background-position: center;
    background-attachment: fixed; /* Keep background fixed */
}

 /* Ensure textareas resize correctly */
textarea {
    overflow: hidden;
}
</style>