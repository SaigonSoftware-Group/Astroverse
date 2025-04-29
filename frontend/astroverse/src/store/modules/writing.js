import { 
    getNovelById,
    getChaptersByNovelId, // Keep for potential summary use, but fetchNovelData will use getChapterById
    createNovel,
    updateNovelById,
    createChapter,
    updateChapterById,
    getChapterById,
    deleteChapterById
} from '../../services/contentService';

const getDefaultNovelState = () => ({
    novelId: null,
    authorId: null,
    authorName: "",
    title: "",
    altTitle: '',
    description: "",
    coverArt: '',
    genreList: [],
    tagList: [],
    status: 'DRAFT', // e.g., DRAFT, PENDING, PUBLISHED, HIDDEN
    wordCount: 0,
    chapterCount: 0,
    totalViews: 0,
    totalLikes: 0,
    createdAt: null,
    updatedAt: null,
    // Add other fields from novel.json schema
});

const getDefaultChapterState = () => ({
    chapterId: null,
    _id: null, // Frontend temporary ID for new chapters
    novelId: null,
    title: "",
    content: "", // HTML content from Quill
    chapterNumber: 1,
    status: 'DRAFT', // e.g., DRAFT, PUBLISHED
    isPremium: false,
    wordCount: 0,
    approved: false,
    // Add other fields from chapter.json schema
    summary: "", // Example: Added summary field
});


const state = {
    novel: getDefaultNovelState(),
    chapters: [],
    isLoading: false,
    isSaving: false, // Tracks backend saving state
    error: null,
    lastSaved: null, // Timestamp of last successful backend save
};

const mutations = {
    SET_LOADING(state, isLoading) {
        state.isLoading = isLoading;
    },
    SET_SAVING(state, isSaving) {
        state.isSaving = isSaving;
    },
    SET_ERROR(state, error) {
        state.error = error;
    },
    SET_NOVEL(state, novelData) {
        // Merge fetched data with defaults, ensuring all keys exist
        state.novel = { ...getDefaultNovelState(), ...novelData };
    },
    SET_CHAPTERS(state, chaptersData) {
        state.chapters = chaptersData.map(chap => ({ ...getDefaultChapterState(), ...chap }))
                                     .sort((a, b) => a.chapterNumber - b.chapterNumber);
    },
    UPDATE_NOVEL_FIELD(state, { field, value }) {
        if (state.novel.hasOwnProperty(field)) {
            state.novel[field] = value;
            state.novel.updatedAt = new Date().toISOString(); // Track update time
        } else {
            console.warn(`[Vuex writing] Attempted to update non-existent novel field: ${field}`);
        }
    },
    UPDATE_CHAPTER_FIELD(state, { chapterId, field, value }) {
        const chapter = state.chapters.find(c => (c.chapterId || c._id) === chapterId);
        if (chapter && chapter.hasOwnProperty(field)) {
            chapter[field] = value;
            chapter.updatedAt = new Date().toISOString(); // Track update time
        } else if (chapter) {
             console.warn(`[Vuex writing] Attempted to update non-existent chapter field: ${field}`);
        } else {
             console.warn(`[Vuex writing] Chapter not found for update: ${chapterId}`);
        }
    },
    ADD_CHAPTER(state, chapterData) {
        state.chapters.push({ ...getDefaultChapterState(), ...chapterData });
        state.novel.chapterCount = state.chapters.length; // Update count
    },
    DELETE_CHAPTER(state, chapterId) {
        state.chapters = state.chapters.filter(c => (c.chapterId || c._id) !== chapterId);
        state.novel.chapterCount = state.chapters.length; // Update count
    },
    UPDATE_CHAPTER_ID(state, { tempId, newId, novelId }) {
        const chapter = state.chapters.find(c => c._id === tempId);
        if (chapter) {
            chapter.chapterId = newId;
            chapter._id = newId; // Align IDs
            chapter.novelId = novelId; // Ensure novelId is set
        }
    },
    SET_NOVEL_ID_FOR_CHAPTERS(state, novelId) {
        state.chapters.forEach(chap => {
            if (!chap.novelId) {
                chap.novelId = novelId;
            }
        });
    },
    RESET_WRITING_STATE(state) {
        Object.assign(state, {
            novel: getDefaultNovelState(),
            chapters: [],
            isLoading: false,
            isSaving: false,
            error: null,
            lastSaved: null,
        });
    },
    SET_LAST_SAVED(state, timestamp) {
        state.lastSaved = timestamp;
    }
};

const actions = {
    async initializeNewNovel({ commit, rootGetters }) {
        commit('RESET_WRITING_STATE');
        const user = rootGetters['user']; // Access root getter from main store
        const novelData = {
            authorId: user?.accountId,
            authorName: user?.username, // Or appropriate field
            createdAt: new Date().toISOString(),
            updatedAt: new Date().toISOString(),
        };
        commit('SET_NOVEL', novelData);
        const firstChapter = {
            _id: Date.now(), // Temp ID
            title: "Chương 1: ",
            content: "",
            chapterNumber: 1,
            createdAt: new Date().toISOString(),
            updatedAt: new Date().toISOString(),
        };
        commit('ADD_CHAPTER', firstChapter);
    },

    async fetchNovelData({ commit }, novelId) {
        commit('SET_LOADING', true);
        commit('SET_ERROR', null);
        try {
            // 1. Fetch Novel Details
            const novelResponse = await getNovelById(novelId);
            if (!novelResponse?.payload) throw new Error("Novel data not found.");
            const novelData = novelResponse.payload;
            commit('SET_NOVEL', novelData);

            // 2. Fetch Full Chapter Details for each chapter ID in the novel's list
            const chapterIdList = novelData.chapterList || [];
            let chaptersData = [];

            if (chapterIdList.length > 0) {
                // Use Promise.all to fetch all chapters concurrently
                const chapterPromises = chapterIdList.map(id => getChapterById(id));
                const chapterResponses = await Promise.allSettled(chapterPromises);

                chaptersData = chapterResponses
                    .filter(result => result.status === 'fulfilled' && result.value?.payload)
                    .map(result => ({
                        ...result.value.payload,
                         _id: result.value.payload.chapterId // Ensure _id is set for consistency
                        }));

                // Log if any chapters failed to load
                const failedChapters = chapterResponses.filter(result => result.status === 'rejected');
                if (failedChapters.length > 0) {
                    console.warn(`Failed to fetch details for ${failedChapters.length} chapters.`);
                    // Optionally commit a partial error or notification
                }
            } else {
                console.log("Novel has no chapters listed.");
            }

            // 3. Commit the array of full chapter objects
            commit('SET_CHAPTERS', chaptersData);
            commit('SET_LAST_SAVED', new Date().toISOString()); // Mark as 'saved' from backend perspective

        } catch (error) {
            console.error("Error fetching novel data in Vuex:", error);
            commit('SET_ERROR', `Lỗi tải dữ liệu: ${error.message}`);
            commit('RESET_WRITING_STATE'); // Reset on error
        } finally {
            commit('SET_LOADING', false);
        }
    },

    updateNovelField({ commit }, payload) { // { field, value }
        commit('UPDATE_NOVEL_FIELD', payload);
    },

    updateChapterField({ commit }, payload) { // { chapterId, field, value }
        commit('UPDATE_CHAPTER_FIELD', payload);
    },

    addChapter({ commit, state }) {
        const nextChapterNumber = state.chapters.length > 0 ? Math.max(...state.chapters.map(c => c.chapterNumber || 0)) + 1 : 1;
        const newChapter = {
            _id: Date.now(), // Temp ID
            novelId: state.novel.novelId, // Link to parent if available
            title: `Chương ${nextChapterNumber}: `,
            content: "",
            chapterNumber: nextChapterNumber,
            createdAt: new Date().toISOString(),
            updatedAt: new Date().toISOString(),
        };
        commit('ADD_CHAPTER', newChapter);
        return newChapter._id; // Return the temp ID
    },

    async deleteChapter({ commit, state }, chapterIdToDelete) {
        // Find the chapter to get its backend ID if it exists
        const chapter = state.chapters.find(c => (c.chapterId || c._id) === chapterIdToDelete);
        const backendChapterId = chapter?.chapterId; // Use the actual chapterId for the API call

        // Optimistic UI update
        commit('DELETE_CHAPTER', chapterIdToDelete);

        // Call backend API only if it's a saved chapter (has a backendChapterId)
        if (backendChapterId && !String(backendChapterId).startsWith('temp_')) {
            try {
                await deleteChapterById(backendChapterId); // Use the actual backend ID
                console.log(`Backend: Deleted chapter ${backendChapterId}`);
            } catch (error) {
                console.error(`Failed to delete chapter ${backendChapterId} from backend:`, error);
                commit('SET_ERROR', `Lỗi xóa chương khỏi máy chủ: ${error.message}`);
                // Optional: Revert UI change or notify user more strongly
                // Re-adding might be complex, consider just showing error and letting user refresh/retry
            }
        } else {
            console.log(`Chapter ${chapterIdToDelete} is temporary, only removed from local state.`);
        }
    },

    async saveToBackend({ commit, state, rootGetters }) { // Use rootGetters if needed for user info
        if (state.isSaving) return;

        commit('SET_SAVING', true);
        commit('SET_ERROR', null);
        let success = true;

        try {
            let currentNovelId = state.novel.novelId;

            // 1. Save Novel (Create or Update)
            if (!currentNovelId) {
                // Create Novel logic... (ensure authorId is correctly obtained)
                console.log("Vuex: Creating novel...");
                const novelDataToCreate = { ...state.novel };
                delete novelDataToCreate.novelId;
                if (!novelDataToCreate.authorId) {
                    const user = rootGetters['user']; // Correctly access root getter
                    novelDataToCreate.authorId = user?.accountId;
                    novelDataToCreate.authorName = user?.username;
                }
                delete novelDataToCreate.createdAt;
                delete novelDataToCreate.updatedAt;

                const response = await createNovel(novelDataToCreate);
                if (!response?.payload?.novelId) throw new Error("Failed to create novel.");
                currentNovelId = response.payload.novelId;
                commit('UPDATE_NOVEL_FIELD', { field: 'novelId', value: currentNovelId });
                commit('SET_NOVEL_ID_FOR_CHAPTERS', currentNovelId);
                console.log("Vuex: Novel created with ID:", currentNovelId);
            } else {
                // Update Novel logic...
                console.log("Vuex: Updating novel:", currentNovelId);
                const novelDataToUpdate = { /* Fields for NovelUpdateDTO */
                    title: state.novel.title,
                    altTitle: state.novel.altTitle,
                    description: state.novel.description,
                    coverArt: state.novel.coverArt,
                    genreList: state.novel.genreList,
                    tagList: state.novel.tagList,
                    status: state.novel.status,
                };
                await updateNovelById(currentNovelId, novelDataToUpdate);
                console.log("Vuex: Novel updated.");
            }

            // 2. Save Chapters (Create or Update)
            const chaptersToSave = [...state.chapters];
            for (const chapter of chaptersToSave) {
                let chapterToProcess = chapter;

                // Ensure chapter is linked to the novel
                if (!chapterToProcess.novelId && currentNovelId) {
                    commit('UPDATE_CHAPTER_FIELD', { chapterId: chapterToProcess._id, field: 'novelId', value: currentNovelId });
                    chapterToProcess = state.chapters.find(c => c._id === chapter._id); // Re-fetch updated chapter from state
                    if (!chapterToProcess) continue;
                } else if (!currentNovelId) {
                    console.warn("Vuex: Cannot save chapter without novelId yet.");
                    continue;
                }

                // Check if it's a new chapter (use chapterId which is null/undefined for new ones)
                if (!chapterToProcess.chapterId || String(chapterToProcess._id).startsWith('temp_')) {
                    // Create Chapter logic...
                    console.log("Vuex: Creating chapter:", chapterToProcess.title);
                    const chapterDataToCreate = { /* Fields for ChapterCreateDTO */
                        novelId: chapterToProcess.novelId,
                        title: chapterToProcess.title,
                        // altTitle: chapterToProcess.altTitle, // Add if exists in your model
                        content: chapterToProcess.content,
                        chapterNumber: chapterToProcess.chapterNumber,
                        status: chapterToProcess.status,
                        isPremium: chapterToProcess.isPremium,
                        summary: chapterToProcess.summary, // Add if exists
                    };
                    const response = await createChapter(chapterDataToCreate);
                    if (!response?.payload?.chapterId) throw new Error(`Failed to create chapter "${chapterToProcess.title}".`);
                    commit('UPDATE_CHAPTER_ID', { tempId: chapterToProcess._id, newId: response.payload.chapterId, novelId: currentNovelId });
                    console.log("Vuex: Chapter created with ID:", response.payload.chapterId);
                } else {
                    // Update Chapter logic... (use chapterToProcess.chapterId)
                    console.log("Vuex: Updating chapter:", chapterToProcess.chapterId);
                    const chapterDataToUpdate = { /* Fields for ChapterBaseDTO */
                        title: chapterToProcess.title,
                        // altTitle: chapterToProcess.altTitle, // Add if exists
                        content: chapterToProcess.content,
                        chapterNumber: chapterToProcess.chapterNumber,
                        status: chapterToProcess.status,
                        isPremium: chapterToProcess.isPremium,
                        summary: chapterToProcess.summary, // Add if exists
                    };
                    await updateChapterById(chapterToProcess.chapterId, chapterDataToUpdate); // Use chapterId here
                    console.log("Vuex: Chapter updated.");
                }
            }
            commit('SET_LAST_SAVED', new Date().toISOString());

        } catch (error) {
            console.error("Error saving to backend:", error);
            commit('SET_ERROR', `Lỗi lưu trữ: ${error.message}`);
            success = false;
        } finally {
            commit('SET_SAVING', false);
        }
        return success;
    },


    resetWritingState({ commit }) {
        commit('RESET_WRITING_STATE');
    }
};

const getters = {
    writingNovel: state => state.novel,
    writingChapters: state => state.chapters,
    writingIsLoading: state => state.isLoading,
    writingIsSaving: state => state.isSaving,
    writingError: state => state.error,
    writingLastSaved: state => state.lastSaved,
};

export default {
    namespaced: true,
    state,
    mutations,
    actions,
    getters,
};