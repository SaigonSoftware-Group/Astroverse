import { createStore } from "vuex";

const store = createStore({
  state: {
    isLoggedIn: false,
    accessToken: null,
    user: null,
  },
  mutations: {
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

    setCurrentBook(state, book) {
      state.currentBook = book;
    },
  },
  actions: {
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

        if(accessToken && expiry && new Date(expiry) > now) {
            commit("SET_LOGIN_STATE", {
                isLoggedIn: true,
                accessToken: accessToken,
                user: user,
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
    
    isLoggedIn: state => state.isLoggedIn,
    user: state => state.user,
    currentBook: (state) => state.currentBook,
  },
});

export default store;
