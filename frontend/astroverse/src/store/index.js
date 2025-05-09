import { createStore } from "vuex";
import createPersistedState from "vuex-persistedstate";
import writing from "./modules/writing";
import { c } from "naive-ui";

const roleMap = {
  "ROL0001": "admin",
  "ROL0002": "user",
  "ROL0003": "author",
};

const store = createStore({
  state: {

    isLoggedIn: false,
    accessToken: null,
    user: {},

    rankings: {
      topViews: [], // totalViews
      topLikes: [], // totalLikes
      topFollows: [], // totalFollows
      topUpVotes: [], // totalUpVotes
    },

    recentList: {},
    recommendList: {},

    genreId: null,
    genreList: [],

    chapters: [],

    authors: {},

    objectToHandlePay: {},

    recommendNovelWithAI: {},
  },
  mutations: {

    SET_USER_BALANCE(state, newBalance) {
      console.log("updateUserBalance", newBalance);
      state.user.balance = newBalance;
    },

    SET_RECOMMEND_NOVEL_WITH_AI(state, recommendNovelWithAI) {
      console.log("updateRecommendNovelWithAI", recommendNovelWithAI);
      state.recommendNovelWithAI = recommendNovelWithAI;
    },

    SET_OBJECTTOHANDLEPAY(state, objectToHandlePay) {
      state.objectToHandlePay = objectToHandlePay;
    },

    SET_USER(state, user) {
      console.log("updateUser", user);
      state.user = user;
    },

    SET_AUTHOR(state, authors) {
      console.log("updateAuthor", authors);
      state.authors = authors;
    },

    SET_RECENT_LIST(state, recentList) {
      // console.log("updateRecentList", recentList);
      state.recentList = recentList;
    },
    SET_RECOMMEND_LIST(state, recommendList) {
      // console.log("updateRecommendList", recommendList);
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

    SET_RANKING(state, { type, novels }) {
      if (state.rankings[type] != undefined) {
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
      state.user = null;
    },
  },
  actions: {

    updateUserBalance({ commit }, newBalance) {
      commit("SET_USER_BALANCE", newBalance);
    },

    updateRecommendNovelWithAI({ commit }, recommendNovelWithAI) {
      commit("SET_RECOMMEND_NOVEL_WITH_AI", recommendNovelWithAI);
    },

    updateObjectToHandlePay({ commit }, objectToHandlePay) {
      commit("SET_OBJECTTOHANDLEPAY", objectToHandlePay);
    },

    updateUser({ commit }, user) {
      commit("SET_USER", user);
    },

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

    updateChapters({ commit }, chapters) {
      commit("SET_CHAPTERS", chapters);
    },

    updateRanking({ commit }, { type, novels }) {
      commit("SET_RANKING", { type, novels });
    },

    login({ commit }, payload) {
      commit("SET_LOGIN_STATE", {
        isLoggedIn: payload.isLoggedIn,
        user: payload.user,
      });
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

      const user = this.state.user;

      if (accessToken && expiry && new Date(expiry) > now) {
        commit("SET_LOGIN_STATE", {
          isLoggedIn: true,
          accessToken: accessToken,
          user: user,
        });
      } else {
        dispatch("logout");
      }
    },
  },

  getters: {
    isLoggedIn: (state) => state.isLoggedIn,
    user: (state) => state.user,
    authors: (state) => state.authors,

    getRanking: (state) => (type) => {
      return state.rankings[type] || [];
    },

    chapters: (state) => state.chapters,
    genreId: (state) => state.genreId,
    genreList: (state) => state.genreList,

    recentList: (state) => state.recentList,
    recommendList: (state) => state.recommendList,

    isAdmin: (state) => {
      if (!state.user || !state.user.roleIdList) {
        return false;
      }
      return state.user.roleIdList.some((roleId) => roleMap[roleId] === "admin");
    },

    isAuthor: (state) => {
      if (!state.user || !state.user.roleIdList) {
        return false;
      }
      return state.user.roleIdList.some((roleId) => roleMap[roleId] === "author");
    },

    objectToHandlePay: (state) => {
      return state.objectToHandlePay;
    },

    recommendNovelWithAI: (state) => {
      return state.recommendNovelWithAI;
    },
  },
  modules: {
    writing,
  },
  plugins: [createPersistedState()],
});

export default store;