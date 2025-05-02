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
    created: null,
    updated: null, // Changed from updatedAt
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
    created: null, // Assuming chapters have this too
    updated: null, // Changed from updatedAt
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
    // Ensure SET_NOVEL and SET_CHAPTERS *don't* automatically update the timestamp,
    // as they are used during initial load/recovery. The timestamp should come from the fetched data.
    SET_NOVEL(state, novelData) {
        state.novel = { ...getDefaultNovelState(), ...novelData };
    },
    SET_CHAPTERS(state, chaptersData) {
        console.log("[Vuex SET_CHAPTERS] Received chaptersData:", chaptersData); // Log data received by mutation
        state.chapters = chaptersData.map(chap => {
            const mergedChapter = { ...getDefaultChapterState(), ...chap };
            console.log(`[Vuex SET_CHAPTERS] Merged chapter ${mergedChapter._id}:`, mergedChapter); // Log merged chapter state
            return mergedChapter;
        })
        .sort((a, b) => (a.chapterNumber || 0) - (b.chapterNumber || 0)); // Ensure sorting handles potential null/undefined chapterNumber
    },
    UPDATE_NOVEL_FIELD(state, { field, value }) {
        if (state.novel.hasOwnProperty(field)) {
            state.novel[field] = value;
            // Always update the novel's timestamp when any of its fields change
            state.novel.updated = new Date().toISOString();
        } else {
            console.warn(`[Vuex writing] Attempted to update non-existent novel field: ${field}`);
        }
    },
    UPDATE_CHAPTER_FIELD(state, { chapterId, field, value }) {
        const chapter = state.chapters.find(c => (c.chapterId || c._id) === chapterId);
        if (chapter && chapter.hasOwnProperty(field)) {
            // Ensure the value is updated correctly, especially for booleans like isPremium
            chapter[field] = value;
            // Also update the *novel's* timestamp when a chapter field changes
            state.novel.updated = new Date().toISOString();
            // console.log(`[Vuex] Updated chapter ${chapterId} field '${field}' to:`, value); // Add log
        } else if (chapter) {
            console.warn(`[Vuex writing] Attempted to update non-existent chapter field: ${field}`);
        } else {
            console.warn(`[Vuex writing] Chapter not found for update: ${chapterId}`);
        }
    },
    ADD_CHAPTER(state, chapterData) {
        state.chapters.push({ ...getDefaultChapterState(), ...chapterData });
        state.chapters.sort((a, b) => a.chapterNumber - b.chapterNumber); // Keep sorted
        state.novel.chapterCount = state.chapters.length; // Update count
        // Update the novel's timestamp when a chapter is added
        state.novel.updated = new Date().toISOString();
    },
    DELETE_CHAPTER(state, chapterId) {
        state.chapters = state.chapters.filter(c => (c.chapterId || c._id) !== chapterId);
        state.novel.chapterCount = state.chapters.length; // Update count
        // Update the novel's timestamp when a chapter is deleted
        state.novel.updated = new Date().toISOString();
    },
    UPDATE_CHAPTER_ID(state, { tempId, newId, novelId }) {
        const chapter = state.chapters.find(c => c._id === tempId);
        if (chapter) {
            chapter.chapterId = newId;
            chapter._id = newId; // Align IDs
            chapter.novelId = novelId; // Ensure novelId is set
            // Update the novel's timestamp when a chapter ID is finalized (part of save)
            // This might be redundant if saveToBackend updates it, but safe to include
            state.novel.updated = new Date().toISOString();
        }
    },
    SET_NOVEL_ID_FOR_CHAPTERS(state, novelId) {
        let changed = false;
        state.chapters.forEach(chap => {
            if (!chap.novelId) {
                chap.novelId = novelId;
                changed = true;
            }
        });
        // Update timestamp if any chapter's novelId was set
        if (changed) {
            state.novel.updated = new Date().toISOString();
        }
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
            created: new Date().toISOString(),
            updated: new Date().toISOString(),
        };
        commit('SET_NOVEL', novelData);
        const firstChapter = {
            _id: Date.now(), // Temp ID
            title: "Chương 1: ",
            content: "",
            chapterNumber: 1,
            created: new Date().toISOString(),
            updated: new Date().toISOString(),
        };
        commit('ADD_CHAPTER', firstChapter);
    },

    async fetchNovelData({ commit }, novelId) {
        commit('SET_LOADING', true);
        commit('SET_ERROR', null);
        console.log(`[Vuex fetchNovelData] Start fetching data for novelId: ${novelId}`);
        try {
            // 1. Fetch Novel Details
            const novelResponse = await getNovelById(novelId);
            if (!novelResponse?.payload) throw new Error("Novel data not found.");
            const novelData = novelResponse.payload;
            commit('SET_NOVEL', novelData);
            console.log("[Vuex fetchNovelData] Fetched Novel:", JSON.parse(JSON.stringify(novelData))); // Log fetched novel

            // 2. Fetch Full Chapter Details
            const chapterIdList = novelData.chapterList || [];
            let chaptersData = [];
            console.log("[Vuex fetchNovelData] Fetching chapters for IDs:", chapterIdList);

            if (chapterIdList.length > 0) {
                // Fetch chapters sequentially or in batches if Promise.allSettled causes issues (e.g., rate limiting)
                // Using Promise.allSettled for now
                const chapterPromises = chapterIdList.map(id => getChapterById(id).catch(err => ({ status: 'rejected', reason: err, chapterId: id }))); // Add catch to individual promises
                const chapterResponses = await Promise.allSettled(chapterPromises);
                console.log("[Vuex fetchNovelData] Raw Chapter Responses:", JSON.parse(JSON.stringify(chapterResponses))); // Log raw responses

                chaptersData = chapterResponses
                    .filter(result => result.status === 'fulfilled' && result.value?.payload)
                    .map(result => {
                        const payload = result.value.payload;
                        console.log(`[Vuex fetchNovelData] Raw chapter payload for ID ${payload?.chapterId}:`, JSON.parse(JSON.stringify(payload))); // Log individual raw payload

                        // Robust check for premium status field name
                        let isPremiumValue = false; // Default to false
                        if (payload.hasOwnProperty('isPremium')) {
                            isPremiumValue = payload.isPremium;
                            console.log(`[Vuex fetchNovelData] Found 'isPremium': ${isPremiumValue} for chapter ${payload?.chapterId}`);
                        } else if (payload.hasOwnProperty('premium')) {
                            isPremiumValue = payload.premium;
                            console.log(`[Vuex fetchNovelData] Found 'premium': ${isPremiumValue} for chapter ${payload?.chapterId}`);
                        } else {
                            console.warn(`[Vuex fetchNovelData] Neither 'isPremium' nor 'premium' found for chapter ${payload?.chapterId}. Defaulting to false.`);
                        }

                        const mappedChapter = {
                            ...payload,
                            _id: payload.chapterId, // Ensure _id is set for consistency
                            isPremium: !!isPremiumValue // Use the determined value and cast to boolean
                        };
                        console.log(`[Vuex fetchNovelData] Mapped chapter data for ID ${payload?.chapterId}:`, JSON.parse(JSON.stringify(mappedChapter))); // Log after mapping
                        return mappedChapter;
                    });

                // Log details about failed chapter fetches
                const failedChapters = chapterResponses.filter(result => result.status === 'rejected');
                if (failedChapters.length > 0) {
                    console.warn(`[Vuex fetchNovelData] Failed to fetch details for ${failedChapters.length} chapters. Errors:`, failedChapters.map(f => ({ id: f.reason?.chapterId || 'unknown', reason: f.reason?.message || f.reason })));
                }
            } else {
                console.log("[Vuex fetchNovelData] Novel has no chapters listed.");
            }

            // 3. Commit the array of full chapter objects
            console.log("[Vuex fetchNovelData] Committing chaptersData to SET_CHAPTERS:", JSON.parse(JSON.stringify(chaptersData))); // Log data before commit
            commit('SET_CHAPTERS', chaptersData);
            // Set initialNovelTimestamp *after* successful fetch
            commit('SET_LAST_SAVED', novelData.updated || new Date().toISOString()); // Use novel's updated timestamp if available

        } catch (error) {
            console.error("[Vuex fetchNovelData] Error fetching novel data:", error);
            commit('SET_ERROR', `Lỗi tải dữ liệu truyện: ${error.message || 'Unknown error'}`);
        } finally {
            commit('SET_LOADING', false);
            console.log("[Vuex fetchNovelData] Finished fetching data.");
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

    async saveToBackend({ commit, state, rootGetters }) {
        if (state.isSaving) return;
        commit('SET_SAVING', true);
        commit('SET_ERROR', null);
        let success = true;
        let novelResponse; // To capture backend response

        try {
            let currentNovelId = state.novel.novelId;

            // 1. Save Novel (Create or Update)
            if (!currentNovelId) {
                // Create Novel logic...
                const novelDataToCreate = { ...state.novel };
                // ... (delete IDs, set author, remove timestamps) ...
                delete novelDataToCreate.novelId;
                if (!novelDataToCreate.authorId) { /* ... set author ... */ }
                delete novelDataToCreate.created;
                delete novelDataToCreate.updated;

                novelResponse = await createNovel(novelDataToCreate); // Capture response
                if (!novelResponse?.payload?.novelId) throw new Error("Failed to create novel.");
                currentNovelId = novelResponse.payload.novelId;

                // Commit the full novel data returned from backend
                commit('SET_NOVEL', novelResponse.payload); // This includes the backend's 'updated' timestamp
                commit('SET_NOVEL_ID_FOR_CHAPTERS', currentNovelId);
                console.log("Vuex: Novel created:", novelResponse.payload);

            } else {
                // Update Novel logic...
                const novelDataToUpdate = { /* Fields for NovelUpdateDTO */
                    title: state.novel.title,
                    altTitle: state.novel.altTitle,
                    description: state.novel.description,
                    coverArt: state.novel.coverArt,
                    genreList: state.novel.genreList,
                    tagList: state.novel.tagList,
                    status: state.novel.status,
                    // Include other updatable fields
                };
                novelResponse = await updateNovelById(currentNovelId, novelDataToUpdate); // Capture response
                if (!novelResponse?.payload) throw new Error("Failed to update novel or no data returned.");

                // Commit the full novel data returned from backend
                commit('SET_NOVEL', novelResponse.payload); // This includes the backend's 'updated' timestamp
                console.log("Vuex: Novel updated:", novelResponse.payload);
            }

            // 2. Save Chapters (Create or Update)
            const chaptersToSave = [...state.chapters];
            const savedChaptersData = [];

            for (const chapter of chaptersToSave) {
                let chapterToProcess = chapter;
                // Ensure novelId is set, especially for newly created chapters
                if (!chapterToProcess.novelId && state.novel.novelId) {
                    chapterToProcess.novelId = state.novel.novelId;
                }

                let chapterResponse;

                if (!chapterToProcess.chapterId || String(chapterToProcess._id).startsWith('temp_')) {
                    // --- Create Chapter ---
                    const chapterDataToCreate = {
                        novelId: chapterToProcess.novelId,
                        title: chapterToProcess.title,
                        content: chapterToProcess.content,
                        chapterNumber: chapterToProcess.chapterNumber,
                        isPremium: chapterToProcess.isPremium, // Include isPremium for creation
                        status: chapterToProcess.status || 'DRAFT', // Default status if needed
                        // Add other relevant fields for creation DTO
                    };
                    chapterResponse = await createChapter(chapterDataToCreate);
                    if (!chapterResponse?.payload?.chapterId) throw new Error(`Failed to create chapter "${chapterToProcess.title}".`);
                    commit('UPDATE_CHAPTER_ID', { tempId: chapterToProcess._id, newId: chapterResponse.payload.chapterId, novelId: chapterToProcess.novelId });

                    // Update the chapter in state with full data from response
                    const updatedChapterIndex = state.chapters.findIndex(c => c.chapterId === chapterResponse.payload.chapterId);
                    if (updatedChapterIndex !== -1) {
                        Object.assign(state.chapters[updatedChapterIndex], chapterResponse.payload);
                        savedChaptersData.push(state.chapters[updatedChapterIndex]);
                    }
                    console.log("Vuex: Chapter created:", chapterResponse.payload);

                } else {
                    // --- Update Chapter ---
                    // Populate the DTO with fields to update
                    const chapterDataToUpdate = {
                        title: chapterToProcess.title,
                        content: chapterToProcess.content,
                        chapterNumber: chapterToProcess.chapterNumber,
                        isPremium: chapterToProcess.isPremium, // *** ADD isPremium HERE ***
                        status: chapterToProcess.status || 'DRAFT', // Include status if updatable
                        // Add other fields expected by the ChapterUpdateDTO
                    };
                    chapterResponse = await updateChapterById(chapterToProcess.chapterId, chapterDataToUpdate); // Pass the populated DTO
                    if (!chapterResponse?.payload) throw new Error(`Failed to update chapter "${chapterToProcess.title}" or no data returned.`);

                    // Update the chapter in state with full data from response
                    const updatedChapterIndex = state.chapters.findIndex(c => c.chapterId === chapterToProcess.chapterId);
                    if (updatedChapterIndex !== -1) {
                        Object.assign(state.chapters[updatedChapterIndex], chapterResponse.payload);
                        savedChaptersData.push(state.chapters[updatedChapterIndex]);
                    }
                    console.log("Vuex: Chapter updated:", chapterResponse.payload);
                }
            }
             // Optional: Re-commit chapters if backend responses were merged
             // if (savedChaptersData.length > 0) {
             //    commit('SET_CHAPTERS', [...state.chapters]);
             // }

            // 3. Update lastSaved timestamp locally *after* all saves succeed
            commit('SET_LAST_SAVED', new Date().toISOString());

        } catch (error) {
            console.error("Error saving to backend:", error);
            commit('SET_ERROR', `Lỗi lưu trữ: ${error.message}`);
            success = false;
            // Do not update lastSaved on error
        } finally {
            commit('SET_SAVING', false);
        }
        return success; // Indicate overall success/failure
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