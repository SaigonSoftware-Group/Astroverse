import { 
    getAllGenres, 
    getNovelById, 
    createNovel, 
    updateNovelById, 
    getChapterById, 
    createChapter, 
    updateChapterById, 
    deleteChapterById,
    createGenre,
} from '../../services/contentService';

const getDefaultNovelState = () => ({
    novelId: null,
    title: "",
    altTitle: "",
    description: "",
    authorId: null,
    authorName: "",
    coverArt: null,
    genreList: [], // Stores genre IDs
    tagList: [],
    status: 'pending', // e.g., DRAFT, PENDING, PUBLISHED, HIDDEN
    chapterCount: 0,
    viewCount: 0,
    likeCount: 0,
    rating: 0,
    created: null,
    updated: null,
});

const getDefaultChapterState = () => ({
    _id: null, // Frontend temporary ID for new chapters
    chapterId: null,
    novelId: null,
    title: "",
    content: "",
    chapterNumber: 1,
    status: 'pending',
    isPremium: false,
    wordCount: 0,
    approved: false,
    created: null,
    updated: null,
    summary: "",
});


const state = {
    novel: getDefaultNovelState(),
    chapters: [],
    allGenres: [], // To store all available genre objects { genreId, name, ... }
    isLoading: false,
    isSaving: false, // Tracks backend saving state
    error: null,
    lastSaved: null, // Timestamp of last successful backend save
};

const mutations = {
    SET_LOADING: (state, isLoading) => { state.isLoading = isLoading; },
    SET_SAVING: (state, isSaving) => { state.isSaving = isSaving; },
    SET_ERROR: (state, error) => { state.error = error; },
    SET_NOVEL: (state, novelData) => {
        // Ensure genreList is always an array when setting novel
        const dataWithEnsuredGenreList = { ...novelData, genreList: novelData.genreList || [] };
        state.novel = { ...getDefaultNovelState(), ...dataWithEnsuredGenreList };
    },
    SET_CHAPTERS: (state, chaptersData) => {
        state.chapters = (chaptersData || []).map(chap => ({ ...getDefaultChapterState(), ...chap }))
            .sort((a, b) => (a.chapterNumber || 0) - (b.chapterNumber || 0));
    },
    SET_ALL_GENRES: (state, genres) => {
        state.allGenres = (genres || []).sort((a, b) => (a.name || '').localeCompare(b.name || '')); // Keep sorted
    },
    ADD_TO_ALL_GENRES: (state, newGenre) => {
        if (newGenre && !state.allGenres.find(g => g.genreId === newGenre.genreId)) {
            state.allGenres.push(newGenre);
            state.allGenres.sort((a, b) => (a.name || '').localeCompare(b.name || '')); // Keep sorted
        }
    },
    UPDATE_NOVEL_FIELD: (state, { field, value }) => {
        if (state.novel.hasOwnProperty(field)) {
            state.novel[field] = value;
            state.novel.updated = new Date().toISOString();
        }
    },
    UPDATE_CHAPTER_FIELD: (state, { chapterId, field, value }) => {
        const chapter = state.chapters.find(c => (c.chapterId || c._id) === chapterId);
        if (chapter && chapter.hasOwnProperty(field)) {
            chapter[field] = value;
            state.novel.updated = new Date().toISOString(); // Also update novel timestamp
        }
    },
    ADD_CHAPTER: (state, chapterData) => {
        state.chapters.push({ ...getDefaultChapterState(), ...chapterData });
        state.chapters.sort((a, b) => (a.chapterNumber || 0) - (b.chapterNumber || 0));
        state.novel.chapterCount = state.chapters.length;
        state.novel.updated = new Date().toISOString();
    },
    DELETE_CHAPTER: (state, chapterId) => {
        state.chapters = state.chapters.filter(c => (c.chapterId || c._id) !== chapterId);
        state.novel.chapterCount = state.chapters.length;
        state.novel.updated = new Date().toISOString();
    },
    UPDATE_CHAPTER_ID: (state, { tempId, newId, novelId }) => {
        const chapter = state.chapters.find(c => c._id === tempId);
        if (chapter) {
            chapter.chapterId = newId;
            chapter._id = newId;
            chapter.novelId = novelId;
            state.novel.updated = new Date().toISOString();
        }
    },
    SET_NOVEL_ID_FOR_CHAPTERS: (state, novelId) => {
        let changed = false;
        state.chapters.forEach(chap => { if (!chap.novelId) { chap.novelId = novelId; changed = true; } });
        if (changed) state.novel.updated = new Date().toISOString();
    },
    RESET_WRITING_STATE: (state) => {
        Object.assign(state, {
            novel: getDefaultNovelState(),
            chapters: [],
            allGenres: state.allGenres, // Preserve allGenres if already fetched
            isLoading: false,
            isSaving: false,
            error: null,
            lastSaved: null,
        });
    },
    SET_LAST_SAVED: (state, timestamp) => { state.lastSaved = timestamp; },
};

const actions = {
    async initializeNewNovel({ commit, rootGetters }) {
        commit('RESET_WRITING_STATE');
        const user = rootGetters['user'];
        const now = new Date().toISOString();
        const novelData = {
            ...getDefaultNovelState(), // Start with defaults
            authorId: user?.accountId,
            authorName: user?.username,
            created: now,
            updated: now,
            genreList: [], // Explicitly ensure it's an empty array of IDs
        };
        commit('SET_NOVEL', novelData);
        const firstChapter = {
            ...getDefaultChapterState(),
            _id: `temp_${Date.now()}`,
            title: "Chương 1: ",
            chapterNumber: 1,
            created: now,
            updated: now,
        };
        commit('ADD_CHAPTER', firstChapter);
    },

    async fetchAllGenresForWriting({ commit }) {
        try {
            const response = await getAllGenres();
            commit('SET_ALL_GENRES', response?.payload || []);
        } catch (error) {
            console.error("[Vuex writing] Error fetching all genres:", error);
            commit('SET_ALL_GENRES', []); // Ensure it's an array on error
        }
    },

    async createNewGenreAndAddToNovel({ commit, state }, genrePayload) { // genrePayload = { name, description }
        try {
            // Call the API to create the genre
            const response = await createGenre(genrePayload); // Assumes createGenre service exists
            if (!response?.payload?.genreId) {
                throw new Error(response?.message || "Không thể tạo thể loại mới hoặc không nhận được ID.");
            }
            const newGenre = response.payload; // { genreId, name, description, ... }

            // Add the new genre to the global list of all genres
            commit('ADD_TO_ALL_GENRES', newGenre);

            // Add the new genre's ID to the current novel's genreList
            const currentGenreIds = [...(state.novel.genreList || [])];
            if (!currentGenreIds.includes(newGenre.genreId)) {
                currentGenreIds.push(newGenre.genreId);
                commit('UPDATE_NOVEL_FIELD', { field: 'genreList', value: currentGenreIds });
            }
            return newGenre; // Return the created genre object for UI feedback
        } catch (error) {
            console.error("[Vuex writing] Error creating new genre and adding to novel:", error);
            commit('SET_ERROR', error.message || 'Lỗi khi tạo thể loại mới.');
            throw error; // Re-throw to be caught by the component
        }
    },

    async fetchNovelData({ commit, dispatch }, novelId) {
        commit('SET_LOADING', true);
        commit('SET_ERROR', null);
        await dispatch('fetchAllGenresForWriting'); // Ensure allGenres is available

        try {
            const novelResponse = await getNovelById(novelId);
            if (!novelResponse?.payload) throw new Error("Novel data not found.");
            const novelData = novelResponse.payload;
            // Ensure genreList from backend is an array of IDs
            novelData.genreList = novelData.genreList || [];
            commit('SET_NOVEL', novelData);

            const chapterIdList = novelData.chapterList || [];
            let chaptersData = [];
            if (chapterIdList.length > 0) {
                const chapterPromises = chapterIdList.map(id => getChapterById(id).catch(err => ({ status: 'rejected', chapterId: id, reason: err })));
                const chapterResponses = await Promise.allSettled(chapterPromises);
                chaptersData = chapterResponses
                    .filter(result => result.status === 'fulfilled' && result.value?.payload)
                    .map(result => {
                        const payload = result.value.payload;
                        let isPremiumValue = payload.hasOwnProperty('isPremium') ? payload.isPremium : (payload.hasOwnProperty('premium') ? payload.premium : false);
                        return { ...payload, _id: payload.chapterId, isPremium: !!isPremiumValue };
                    });
            }
            commit('SET_CHAPTERS', chaptersData);
            commit('SET_LAST_SAVED', novelData.updated || new Date().toISOString());
        } catch (error) {
            console.error("[Vuex fetchNovelData] Error:", error);
            commit('SET_ERROR', `Lỗi tải dữ liệu: ${error.message}`);
        } finally {
            commit('SET_LOADING', false);
        }
    },

    updateNovelField({ commit }, payload) { commit('UPDATE_NOVEL_FIELD', payload); },
    updateChapterField({ commit }, payload) { commit('UPDATE_CHAPTER_FIELD', payload); },
    addChapter({ commit, state }) {
        const nextChapterNumber = state.chapters.length > 0 ? Math.max(0, ...state.chapters.map(c => c.chapterNumber || 0)) + 1 : 1;
        const now = new Date().toISOString();
        const newChapter = {
            ...getDefaultChapterState(),
            _id: `temp_${Date.now()}`,
            novelId: state.novel.novelId,
            title: `Chương ${nextChapterNumber}: `,
            chapterNumber: nextChapterNumber,
            created: now,
            updated: now,
        };
        commit('ADD_CHAPTER', newChapter);
        return newChapter._id;
    },
    async deleteChapter({ commit, dispatch }, chapterIdToDelete) { // Added dispatch
        try {
            // Optimistic update
            commit('DELETE_CHAPTER', chapterIdToDelete);
            // Call API to delete from backend
            // await deleteChapterById(chapterIdToDelete); // Assuming this API call exists and works
            // console.log(`Chapter ${chapterIdToDelete} deleted from backend.`);
        } catch (error) {
            console.error(`Error deleting chapter ${chapterIdToDelete} from backend:`, error);
            // Revert optimistic update or fetch fresh data if deletion failed
            // For simplicity, we can show an error. A more robust solution might re-fetch.
            commit('SET_ERROR', `Lỗi xóa chương: ${error.message}`);
            // Potentially re-fetch novel data to ensure consistency if backend delete failed
            // if (state.novel.novelId) {
            //     await dispatch('fetchNovelData', state.novel.novelId);
            // }
        }
    },

    async saveToBackend({ commit, state, rootGetters }) {
        if (state.isSaving) return;
        commit('SET_SAVING', true);
        commit('SET_ERROR', null);
        let success = true;
        let novelResponseData;

        const genreIdsToNames = (ids) => {
            if (!ids || ids.length === 0 || !state.allGenres || state.allGenres.length === 0) return [];
            const idToNameMap = new Map(state.allGenres.map(g => [g.genreId, g.name]));
            return ids.map(id => idToNameMap.get(id)).filter(Boolean);
        };

        const genreNamesToIds = (names) => {
            if (!names || names.length === 0 || !state.allGenres || state.allGenres.length === 0) return [];
            const nameToIdMap = new Map(state.allGenres.map(g => [g.name, g.genreId]));
            return names.map(name => nameToIdMap.get(name)).filter(id => id !== undefined);
        };

        // NEW: Chuẩn hoá list hiện tại về ID (phòng khi state từng bị ghi đè bằng name)
        const normalizeGenreListToIds = (list) => {
            if (!Array.isArray(list)) return [];
            const idSet = new Set(state.allGenres.map(g => g.genreId));
            const nameToId = new Map(state.allGenres.map(g => [g.name, g.genreId]));
            return list.map(item => (idSet.has(item) ? item : (nameToId.get(item) || item)))
                       .filter(Boolean);
        };

        try {
            let currentNovelId = state.novel.novelId;

            // Từ state => hai dạng tuỳ API
            const genreIds  = normalizeGenreListToIds(state.novel.genreList || []);
            const genreNames = genreIdsToNames(genreIds);

            if (!currentNovelId) { // CREATE NOVEL (giữ nguyên như đang chạy tốt)
                const base = { ...state.novel, genreList: genreNames }; // gửi NAME khi tạo mới
                const { novelId, created, updated, chapterCount, viewCount, likeCount, rating, chapters, ...createDto } = base;
                if (!createDto.authorId && rootGetters['user']?.accountId) {
                    createDto.authorId = rootGetters['user'].accountId;
                    createDto.authorName = rootGetters['user'].username;
                }
                console.log("[Vuex saveToBackend] Creating novel with NAMES:", createDto.genreList);
                const response = await createNovel(createDto);
                if (!response?.payload?.novelId) throw new Error("Failed to create novel.");
                novelResponseData = response.payload;
                currentNovelId = novelResponseData.novelId;
            } else { // UPDATE NOVEL (bắt buộc gửi ID)
                const base = { ...state.novel, genreList: genreIds }; // gửi ID khi update
                const { novelId, authorId, authorName, created, updated, chapterCount, viewCount, likeCount, rating, chapters, ...updateDto } = base;
                console.log("[Vuex saveToBackend] Updating novel with IDs:", updateDto.genreList);
                const response = await updateNovelById(currentNovelId, updateDto);
                if (!response?.payload) throw new Error("Failed to update novel.");
                novelResponseData = response.payload;
            }

            // Nếu backend trả về NAME, chuyển lại thành ID trước khi commit
            if (Array.isArray(novelResponseData?.genreList) && novelResponseData.genreList.length) {
                const nameSet = new Set(state.allGenres.map(g => g.name));
                const idSet   = new Set(state.allGenres.map(g => g.genreId));
                const looksLikeNames = novelResponseData.genreList.some(item => nameSet.has(item) && !idSet.has(item));
                if (looksLikeNames) {
                    console.log("[Vuex saveToBackend] Backend returned NAMES. Converting back to IDs.");
                    novelResponseData.genreList = genreNamesToIds(novelResponseData.genreList);
                }
            }

            novelResponseData.genreList = novelResponseData.genreList || [];
            commit('SET_NOVEL', novelResponseData);
            if (currentNovelId) commit('SET_NOVEL_ID_FOR_CHAPTERS', currentNovelId);


            // Chapter saving logic
            const chaptersToSave = [...state.chapters];
            for (const chapter of chaptersToSave) {
                let chapterToProcess = { ...chapter }; // Clone
                if (!chapterToProcess.novelId && currentNovelId) {
                    chapterToProcess.novelId = currentNovelId;
                }
                const { _id, created, updated, wordCount, approved, ...chapterDto } = chapterToProcess;

                let chapterResponse;
                if (!chapterDto.chapterId || String(chapterDto.chapterId).startsWith('temp_') || String(_id).startsWith('temp_') ) { // Check temp ID also
                    delete chapterDto.chapterId; // Remove if it's a temp one
                    chapterResponse = await createChapter(chapterDto);
                    if (chapterResponse?.payload?.chapterId) {
                        commit('UPDATE_CHAPTER_ID', { tempId: _id, newId: chapterResponse.payload.chapterId, novelId: currentNovelId });
                        // Merge backend response into the chapter in store
                        const chapterInStore = state.chapters.find(c => c._id === chapterResponse.payload.chapterId);
                        if(chapterInStore) Object.assign(chapterInStore, chapterResponse.payload);
                    } else throw new Error(`Failed to create chapter "${chapterDto.title}".`);
                } else {
                    chapterResponse = await updateChapterById(chapterDto.chapterId, chapterDto);
                     if (chapterResponse?.payload) {
                        // Merge backend response into the chapter in store
                        const chapterInStore = state.chapters.find(c => c.chapterId === chapterDto.chapterId);
                        if(chapterInStore) Object.assign(chapterInStore, chapterResponse.payload);
                    } else throw new Error(`Failed to update chapter "${chapterDto.title}".`);
                }
            }
            // Re-sort chapters after potential updates/creations
            commit('SET_CHAPTERS', [...state.chapters]);


            commit('SET_LAST_SAVED', novelResponseData.updated || new Date().toISOString());
        } catch (error) {
            console.error("Error saving to backend:", error);
            commit('SET_ERROR', `Lỗi lưu trữ: ${error.message}`);
            success = false;
        } finally {
            commit('SET_SAVING', false);
        }
        return success;
    },

    resetWritingState({ commit }) { commit('RESET_WRITING_STATE'); },
};

const getters = {
    writingNovel: state => state.novel,
    writingChapters: state => state.chapters,
    writingAllGenres: state => state.allGenres, // Getter for allGenres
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