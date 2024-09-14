<template>
    <div class="homepage min-h-screen flex flex-col relative">
        <Navbar @open="handle" />
        <main>
            <RouterView />
        </main>
        <Footer />
        <!-- Login Modal -->
        <div v-if="isModalOpen" @click="handleCloseModal" class="fixed z-50 inset-0 flex items-center justify-center bg-black bg-opacity-50">
            <div ref="container" @click.stop>
                <AuthMain @close="handle" @switch="handleSwitchForm" :currentForm="this.form" />
            </div>
        </div>
    </div>
</template>
<script>
import Navbar from "../components/Navbar.vue";
import Footer from "../components/Footer.vue";
import AuthMain from "../components/authentication/AuthMain.vue";
export default {
    components: {
        Navbar,
        Footer,
        AuthMain,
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
    },
};
</script>
<style scope>
.homepage {
    background-color: #e7ebed;
}
</style>
