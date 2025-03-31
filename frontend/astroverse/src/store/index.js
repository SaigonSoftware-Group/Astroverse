import { createStore } from "vuex";
import createPersistedState from "vuex-persistedstate";

const store = createStore({
  state: {
    isLoggedIn: false,
    accessToken: null,
    user: null,

    rankings: {
      views: [], // totalViews
      likes: [], // totalLikes
      follows: [], // ...
      recommends: [], // upVote
    },


    chapters: [],

  },
  mutations: {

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
      state.token = null;
    },
  },
  actions: {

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

      const user = { username: "duynguyen38" };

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
    currentBook: (state) => state.currentBook,

    getRanking: (state) => (type) => {
      return state.rankings[type] || [];
    },

    chapters: (state) => state.chapters,

  },

  plugins: [createPersistedState()],
});

export default store;
