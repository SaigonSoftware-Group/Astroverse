<template>
  <div class="homepage min-h-screen flex flex-col relative">
    <Navbar @open="handle" />
    <main>
      <RouterView />
    </main>
    <Footer />
    <!-- Login Modal -->
    <div v-if="isModalOpen" class="fixed z-50 inset-0 flex items-center justify-center bg-black bg-opacity-50">
      <div ref="container">
        <AuthMain @close="handle" @switch="handleSwitchForm" :currentForm="this.form"/>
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
      navbarClicked: false,
    };
  },
  methods: {
    handle(value) {
      this.isModalOpen = !this.isModalOpen;
      this.navbarClicked = true;
      if (value === "login") this.form = "oauth";
      else if (value === "signup") this.form = "register";
      console.log('after navbar sent: ',this.isModalOpen, this.navbarClicked)
    },
    handleSwitchForm(form) {
      this.form = form;
    },
    handleClickOutside(event) {
      console.log('before click outside: ',this.isModalOpen, !this.navbarClicked, !this.$refs.container.contains(event.target))
      if (!this.$refs.container.contains(event.target) && !this.navbarClicked) {
        this.isModalOpen = !this.isModalOpen;
        console.log('i changed',this.isModalOpen)
      }
      this.navbarClicked = false;
      console.log('after click outside: ',this.isModalOpen, this.navbarClicked)
    },
  },
  mounted() {
    document.addEventListener("click", this.handleClickOutside);
    console.log('mounted',this.isModalOpen)
  },
  beforeDestroy() {
    document.removeEventListener("click", this.handleClickOutside);
  },
};
</script>
<style scope>
.homepage {
  background-color: #e7ebed;
}
</style>
