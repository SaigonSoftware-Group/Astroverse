<template>
  <footer class="bg-gray-250 text-gray-200 py-6 mt-2">
    <div class="container mx-auto px-4 text-center">
      <div class="flex flex-wrap justify-center mb-4">
        <a href="#home" class="text-gray-400 hover:text-gray-100 mx-4">Home</a>
        <a href="#about" class="text-gray-400 hover:text-gray-100 mx-4">About</a>
        <a href="#services" class="text-gray-400 hover:text-gray-100 mx-4">Services</a>
        <a href="#contact" class="text-gray-400 hover:text-gray-100 mx-4">Contact</a>
        <button @click="handle" class="text-gray-400 hover:text-gray-100 mx-4">Show Login</button>
      </div>
      <p class="text-gray-500">© {{ new Date().getFullYear() }} Saigon Software. All rights reserved.</p>
    </div>
  </footer>
</template>

<script>
export default {
  methods: {
    handle() {
      this.$emit('open');
    }
  }
}
</script>

<style scoped>
.footer {
  background-color: e7ebed;
}
</style>
