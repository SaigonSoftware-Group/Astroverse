import { createStore } from "vuex";

const store = createStore({
    state: {
        currentBook: null, // Lưu thông tin sách hiện tại
        user: null, // Lưu thông tin người dùng
    },
    mutations: {
        // Mutation để cập nhật trạng thái currentBook
        setCurrentBook(state, book) {
            state.currentBook = book;
        },

        // Mutation để cập nhật trạng thái user
        setUser(state, user) {
            state.user = user;
        },
    },
    actions: {
        // Action để gọi mutation setCurrentBook
        updateCurrentBook({ commit }, book) {
            commit("setCurrentBook", book);
        },

        // Action để gọi mutation setUser
        updateUser({ commit }, user) {
            commit("setUser", user);
        },
    },
    getters: {
        // Getter để lấy thông tin sách hiện tại
        currentBook: (state) => state.currentBook,
        // Getter để lấy thông tin người dùng
        user: (state) => state.user,
    },
});

export default store;
