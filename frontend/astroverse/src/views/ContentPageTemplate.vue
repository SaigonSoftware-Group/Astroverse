<template>
    <div class="homepage min-h-screen flex flex-col relative">
        <Navbar @open="handle" />
        
        <main>
            <RouterView />
            <ScrollToTopButton />
        </main>

        <Footer />
        <!-- Login Modal -->
        <transition name="modal" appear>
            <div v-if="isModalOpen" @click="handleCloseModal"
                class="fixed z-50 inset-0 flex items-center justify-center bg-black bg-opacity-50">
                <div @click.stop class="bg-white rounded-lg shadow-lg transform">
                    <AuthMain @close="handle" @switch="handleSwitchForm" @login-success="handleLoginSuccess"
                        :currentForm="form" />
                </div>
            </div>
        </transition>
    </div>
</template>

<script>
import Navbar from "../components/Navbar.vue";
import Footer from "../components/Footer.vue";
import AuthMain from "../components/authentication/AuthMain.vue";
import ScrollToTopButton from "../components/ScrollToTopButton.vue";

export default {
    components: {
        Navbar,
        Footer,
        AuthMain,
        ScrollToTopButton,
    },
    data() {
        return {
            isModalOpen: false, // State to control modal visibility
            form: "oauth",
        };
    },
    methods: {
        handle(value) {
            this.isModalOpen = !this.isModalOpen;

            if (value === "login") this.form = "oauth";
            else if (value === "signup") this.form = "register";
        },
        handleSwitchForm(form) {
            this.form = form;
        },
        handleCloseModal() {
            this.isModalOpen = false;
        },
        handleLoginSuccess() {
            this.isModalOpen = false;
        },
    },
};
</script>

<style scoped>
/* Tailwind-based faster animation for the modal */
.modal-enter-active,
.modal-leave-active {
    @apply transition-opacity duration-150 ease-out transform;
}

.modal-enter-from,
.modal-leave-to {
    @apply opacity-0 scale-100;
}
</style>
