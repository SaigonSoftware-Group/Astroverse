import { createStore } from "vuex";
import createPersistedState from "vuex-persistedstate";
import writing from './modules/writing'; // Import the new module

const roleMap = {
  "ROL0001": "admin",
  "ROL0002": "user",
  "ROL0003": "moderator",
  // Add other roles if necessary
};

const store = createStore({
  state: { // Root state
    isLoggedIn: false,
    accessToken: null,
    user: {}, // User info might include accountId, username, roleIdList etc.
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
    chapters: [], // Consider if this root-level chapters is still needed or should be solely in 'writing' module
    authors: {},
  },
  mutations: {
    // ... existing root mutations (SET_AUTHOR, SET_RECENT_LIST, SET_RECOMMEND_LIST, SET_GENRE_ID, SET_GENRE_LIST, SET_CHAPTERS, SET_RANKING, SET_LOGIN_STATE, LOGOUT) ...
    SET_AUTHOR(state, authors) {
      console.log("updateAuthor", authors);
      state.authors = authors;
    },
    SET_RECENT_LIST(state, recentList) {
      console.log("updateRecentList", recentList);
      state.recentList = recentList;
    },
    SET_RECOMMEND_LIST(state, recommendList) {
      console.log("updateRecommendList", recommendList);
      state.recommendList = recommendList;
    },
    SET_GENRE_ID(state, genreId) {
      state.genreId = genreId;
    },
    SET_GENRE_LIST(state, genreList) {
      state.genreList = genreList;
    },
    SET_CHAPTERS(state, chapters) { // Root chapters mutation
      state.chapters = chapters;
    },
    SET_RANKING(state, { type, novels }) {
      if (state.rankings[type] !== undefined) { // Check existence before assignment
        state.rankings[type] = novels;
      }
    },
    SET_LOGIN_STATE(state, payload) {
      state.isLoggedIn = payload.isLoggedIn;
      state.accessToken = payload.accessToken;
      state.user = payload.user;
    },
    LOGOUT(state) {
      state.isLoggedIn = false;
      state.accessToken = null; // Clear token on logout
      state.user = {}; // Clear user data
    },
  },
  actions: {
    // ... existing root actions (updateAuthors, updateRecentList, updateRecommendList, updateGenreId, updateGenreList, updateChapters, updateRanking, login, logout, initializeLoginState) ...
    updateAuthors({ commit }, authors) {
      commit('SET_AUTHOR', authors)
    },
    updateRecentList({ commit }, recentList) {
      commit('SET_RECENT_LIST', recentList);
    },
    updateRecommendList({ commit }, recommendList) {
      commit('SET_RECOMMEND_LIST', recommendList);
    },
    updateGenreId({ commit }, genreId) {
      commit("SET_GENRE_ID", genreId);
    },
    updateGenreList({ commit }, genreList) {
      commit("SET_GENRE_LIST", genreList);
    },
    updateChapters({ commit }, chapters) { // Root chapters action
      commit("SET_CHAPTERS", chapters);
    },
    updateRanking({ commit }, { type, novels }) {
      commit("SET_RANKING", { type, novels });
    },
    login({ commit }, payload) {
      commit("SET_LOGIN_STATE", {
        isLoggedIn: payload.isLoggedIn,
        user: payload.user,
        accessToken: payload.accessToken, // Ensure token is passed during login
      });
      // Persist token (example, adjust based on your login flow)
      if (payload.accessToken && payload.accessTokenExpiry) {
          localStorage.setItem("accessToken", payload.accessToken);
          localStorage.setItem("accessTokenExpiry", payload.accessTokenExpiry);
      }
    },
    logout({ commit }) {
      commit("LOGOUT");
      localStorage.removeItem("accessToken");
      localStorage.removeItem("accessTokenExpiry");
    },
    initializeLoginState({ commit, dispatch }) {
      const accessToken = localStorage.getItem("accessToken");
      const expiry = localStorage.getItem("accessTokenExpiry");
      const now = new Date();
      // Attempt to get user data from persisted state if available
      const persistedState = JSON.parse(localStorage.getItem('vuex') || '{}');
      const user = persistedState.user || {}; // Use persisted user data

      if (accessToken && expiry && new Date(expiry) > now) {
        commit("SET_LOGIN_STATE", {
          isLoggedIn: true,
          accessToken: accessToken,
          user: user, // Use potentially persisted user data
        });
      } else {
        dispatch("logout"); // Logout if token invalid/expired
      }
    },
  },
  getters: {
    // ... existing root getters (isLoggedIn, user, authors, getRanking, chapters, genreId, genreList, recentList, recommendList, isAdmin, isAuthor) ...
    isLoggedIn: (state) => state.isLoggedIn,
    user: (state) => state.user,
    authors: (state) => state.authors,
    getRanking: (state) => (type) => {
      return state.rankings[type] || [];
    },
    chapters: (state) => state.chapters, // Root chapters getter
    genreId: (state) => state.genreId,
    genreList: (state) => state.genreList,
    recentList: (state) => state.recentList,
    recommendList: (state) => state.recommendList,
    isAdmin: (state) => {
      if (!state.user || !state.user.roleIdList) {
        return false;
      }
      // Ensure roleMap lookup is safe
      return state.user.roleIdList.some((roleId) => roleMap[roleId]?.toLowerCase() === "admin");
    },
    isAuthor: (state) => {
      if (!state.user || !state.user.roleIdList) {
        return false;
      }
      // Ensure roleMap lookup is safe
      return state.user.roleIdList.some((roleId) => roleMap[roleId]?.toLowerCase() === "author");
    }
  },
  modules: { // Register the writing module
      writing,
  },
  plugins: [createPersistedState({
      // Optionally configure persisted state (e.g., only persist auth state)
      // paths: ['isLoggedIn', 'accessToken', 'user']
  })],
});

export default store;