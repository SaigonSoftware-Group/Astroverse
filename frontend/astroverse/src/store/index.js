import { createStore } from "vuex";

const store = createStore({
  state: {
    isLoggedIn: false,
    accessToken: null,
    currentBook: null,
    user: null,
  },
  mutations: {
    SET_LOGIN_STATE(state, payload) {
      state.isLoggedIn = payload.isLoggedIn;
      state.user = payload.user;
    },

    LOGOUT(state) {
      state.isLoggedIn = false;
      state.user = null;
      state.token = null;
    },

    setCurrentBook(state, book) {
      state.currentBook = book;
    },
  },
  actions: {
    login({ commit }, payload) {
      commit("SET_LOGIN_STATE", {
        isLoggedIn: true,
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

        if(accessToken && expiry && new Date(expiry) > now) {
            commit("SET_LOGIN_STATE", {
                isLoggedIn: true,
                accessToken: accessToken,
                user: null,
            });
        }
        else {
          dispatch("logout");
        }
    },
    updateCurrentBook({ commit }, book) {
      commit("setCurrentBook", book);
    },
    updateUser({ commit }, user) {
      commit("setUser", user);
    },
  },
  getters: {
    // This getter returns the current book object from the state
    isLoggedIn: state => state.isLoggedIn,
    currentBook: (state) => state.currentBook,
  },
});

export default store;
