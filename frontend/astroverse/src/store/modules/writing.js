import { getNovelById, getChaptersByNovelId, createNovel, updateNovelById, createChapter, updateChapterById } from '../../services/contentService';

// Define default structures based on your schemas (adjust fields as needed)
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
    viewCount: 0,
    approved: false,
    createdAt: null,
    updatedAt: null,
    // Add other fields from chapter.json schema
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
            const novelResponse = await getNovelById(novelId);
            if (!novelResponse?.payload) throw new Error("Novel data not found.");
            commit('SET_NOVEL', novelResponse.payload);

            const chaptersResponse = await getChaptersByNovelId(novelId);
            // Use backend ID as _id when fetching existing chapters
            const chaptersData = (chaptersResponse?.payload || []).map(c => ({ ...c, _id: c.chapterId }));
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

    deleteChapter({ commit }, chapterId) {
        // TODO: Add backend delete API call here if chapterId is a backend ID
        // Example: if (typeof chapterId === 'string' && !chapterId.startsWith('temp_')) { await deleteChapterById(chapterId); }
        commit('DELETE_CHAPTER', chapterId);
    },

    // Action to save current state to backend
    async saveToBackend({ commit, state, dispatch }) {
        if (state.isSaving) return; // Prevent concurrent saves

        commit('SET_SAVING', true);
        commit('SET_ERROR', null);
        let success = true;

        try {
            let currentNovelId = state.novel.novelId;

            // 1. Save Novel
            if (!currentNovelId) {
                // Create Novel
                console.log("Vuex: Creating novel...");
                const novelDataToCreate = { ...state.novel };
                delete novelDataToCreate.novelId; // Remove null ID
                // Ensure authorId is set if not already
                if (!novelDataToCreate.authorId) {
                     const user = dispatch('user', null, { root: true }); // Get user from root
                     novelDataToCreate.authorId = user?.accountId;
                }
                // Remove fields backend should generate
                delete novelDataToCreate.createdAt;
                delete novelDataToCreate.updatedAt;

                const response = await createNovel(novelDataToCreate);
                if (!response?.payload?.novelId) throw new Error("Failed to create novel.");
                currentNovelId = response.payload.novelId;
                // Update store immediately with the new ID and potentially other returned data
                commit('UPDATE_NOVEL_FIELD', { field: 'novelId', value: currentNovelId });
                // If backend returns full updated novel, use SET_NOVEL
                // commit('SET_NOVEL', response.payload);
                commit('SET_NOVEL_ID_FOR_CHAPTERS', currentNovelId); // Link chapters
                console.log("Vuex: Novel created with ID:", currentNovelId);
            } else {
                // Update Novel
                console.log("Vuex: Updating novel:", currentNovelId);
                const novelDataToUpdate = { /* Select fields to update based on your DTO */
                    title: state.novel.title,
                    altTitle: state.novel.altTitle,
                    description: state.novel.description,
                    coverArt: state.novel.coverArt,
                    genreList: state.novel.genreList,
                    tagList: state.novel.tagList,
                    status: state.novel.status,
                    // ... other updatable fields
                };
                await updateNovelById(currentNovelId, novelDataToUpdate);
                console.log("Vuex: Novel updated.");
            }

            // 2. Save Chapters (Iterate through a copy in case mutations change the array during async ops)
            const chaptersToSave = [...state.chapters];
            for (const chapter of chaptersToSave) {
                let chapterToProcess = chapter; // Use a variable that might be updated
                // Ensure chapter is linked to the novel
                if (!chapterToProcess.novelId && currentNovelId) {
                    commit('UPDATE_CHAPTER_FIELD', { chapterId: chapterToProcess._id, field: 'novelId', value: currentNovelId });
                    // Get the updated chapter object from state for the API call
                    chapterToProcess = state.chapters.find(c => c._id === chapter._id);
                    if (!chapterToProcess) continue; // Should not happen
                } else if (!currentNovelId) {
                    console.warn("Vuex: Cannot save chapter without novelId yet.");
                    continue; // Skip this chapter, will be saved later
                }

                if (!chapterToProcess.chapterId) {
                    // Create Chapter
                    console.log("Vuex: Creating chapter:", chapterToProcess.title);
                    const chapterDataToCreate = { ...chapterToProcess };
                    delete chapterDataToCreate.chapterId;
                    delete chapterDataToCreate._id; // Remove frontend temp ID
                    delete chapterDataToCreate.createdAt;
                    delete chapterDataToCreate.updatedAt;

                    const response = await createChapter(chapterDataToCreate);
                    if (!response?.payload?.chapterId) throw new Error(`Failed to create chapter "${chapterToProcess.title}".`);
                    // Update the chapter in the store with its new backend ID
                    commit('UPDATE_CHAPTER_ID', { tempId: chapterToProcess._id, newId: response.payload.chapterId, novelId: currentNovelId });
                    console.log("Vuex: Chapter created with ID:", response.payload.chapterId);
                } else {
                    // Update Chapter
                    console.log("Vuex: Updating chapter:", chapterToProcess.chapterId);
                    const chapterDataToUpdate = { /* Select fields to update based on your DTO */
                        title: chapterToProcess.title,
                        content: chapterToProcess.content,
                        chapterNumber: chapterToProcess.chapterNumber,
                        status: chapterToProcess.status,
                        isPremium: chapterToProcess.isPremium,
                        // ... other updatable fields
                    };
                    await updateChapterById(chapterToProcess.chapterId, chapterDataToUpdate);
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