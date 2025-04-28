const roleMap = {
    "ROL0001": "admin",
    "ROL0002": "user",
    "ROL0003": "moderator",
    "ROL0004": "author", // thêm nếu có
};

const state = () => ({
    isLoggedIn: false,
    accessToken: null,
    user: {},
});

const mutations = {
    SET_LOGIN_STATE(state, { isLoggedIn, user, accessToken }) {
        state.isLoggedIn = isLoggedIn;
        state.user = user;
        state.accessToken = accessToken;
    },
    LOGOUT(state) {
        state.isLoggedIn = false;
        state.user = {};
        state.accessToken = null;
    },
};

const actions = {
    login({ commit }, { isLoggedIn, user, accessToken, accessTokenExpiry }) {
        commit('SET_LOGIN_STATE', { isLoggedIn, user, accessToken });
        if (accessToken && accessTokenExpiry) {
            localStorage.setItem('accessToken', accessToken);
            localStorage.setItem('accessTokenExpiry', accessTokenExpiry);
        }
    },
    logout({ commit }) {
        commit('LOGOUT');
        localStorage.removeItem('accessToken');
        localStorage.removeItem('accessTokenExpiry');
    },
    initializeLoginState({ commit, dispatch }) {
        const accessToken = localStorage.getItem('accessToken');
        const expiry = localStorage.getItem('accessTokenExpiry');
        const now = new Date();
        const persistedState = JSON.parse(localStorage.getItem('vuex') || '{}');
        const user = persistedState.auth?.user || {};

        if (accessToken && expiry && new Date(expiry) > now) {
            commit('SET_LOGIN_STATE', { isLoggedIn: true, accessToken, user });
        } else {
            dispatch('logout');
        }
    },
};

const getters = {
    isLoggedIn: (state) => state.isLoggedIn,
    user: (state) => state.user,
    accessToken: (state) => state.accessToken,
    isAdmin: (state) => state.user?.roleIdList?.some(roleId => roleMap[roleId]?.toLowerCase() === 'admin') || false,
    isAuthor: (state) => state.user?.roleIdList?.some(roleId => roleMap[roleId]?.toLowerCase() === 'author') || false,
};

export default {
    namespaced: true,
    state,
    mutations,
    actions,
    getters,
};
