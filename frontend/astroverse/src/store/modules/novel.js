const state = () => ({
    authors: {},
    rankings: {
        topViews: [],
        topLikes: [],
        topFollows: [],
        topUpVotes: [],
    },
    recentList: {},
    recommendList: {},
    genreId: null,
    genreList: [],
    chapters: [],
});

const mutations = {
    SET_AUTHOR(state, authors) {
        state.authors = authors;
    },
    SET_RANKING(state, { type, novels }) {
        if (state.rankings[type] !== undefined) {
            state.rankings[type] = novels;
        }
    },
    SET_RECENT_LIST(state, recentList) {
        state.recentList = recentList;
    },
    SET_RECOMMEND_LIST(state, recommendList) {
        state.recommendList = recommendList;
    },
    SET_GENRE_ID(state, genreId) {
        state.genreId = genreId;
    },
    SET_GENRE_LIST(state, genreList) {
        state.genreList = genreList;
    },
    SET_CHAPTERS(state, chapters) {
        state.chapters = chapters;
    },
};

const actions = {
    updateAuthors({ commit }, authors) {
        commit('SET_AUTHOR', authors);
    },
    updateRecentList({ commit }, recentList) {
        commit('SET_RECENT_LIST', recentList);
    },
    updateRecommendList({ commit }, recommendList) {
        commit('SET_RECOMMEND_LIST', recommendList);
    },
    updateGenreId({ commit }, genreId) {
        commit('SET_GENRE_ID', genreId);
    },
    updateGenreList({ commit }, genreList) {
        commit('SET_GENRE_LIST', genreList);
    },
    updateChapters({ commit }, chapters) {
        commit('SET_CHAPTERS', chapters);
    },
    updateRanking({ commit }, payload) {
        commit('SET_RANKING', payload);
    },
};

const getters = {
    authors: (state) => state.authors,
    getRanking: (state) => (type) => state.rankings[type] || [],
    recentList: (state) => state.recentList,
    recommendList: (state) => state.recommendList,
    genreId: (state) => state.genreId,
    genreList: (state) => state.genreList,
    chapters: (state) => state.chapters,
};

export default {
    namespaced: true,
    state,
    mutations,
    actions,
    getters,
};
