<template>
  <header class="relative bg-cover bg-center min-h-screen flex items-center justify-center top-0 left-0 right-0"
    :style="{ backgroundImage: headerLoaded ? `url(${headerImage})` : '' }" >
    <div class="text-center">
      <h1 class="text-white text-5xl font-bold mb-4 max-sm:mx-1 max-sm:text-3xl">Chào mừng bạn đến với AstroVerse</h1>
      <p class="text-white text-lg max-sm:text-sm  mb-8">Đây là thế giới của bạn, hãy thoả sức khám phá.</p>
      <!-- <a href="#services" class="bg-blue-500 text-white px-6 py-3 rounded-md hover:bg-blue-600">Get Started</a> -->
    </div>
  </header>
</template>

<style scoped>
</style>


<script>
export default {
  data() {
    return {
      headerImage: '',
      headerLoaded: false
    }
  },
  mounted() {
    // Load background image after component is mounted
    const img = new Image();
    img.onload = () => {
      this.headerImage = 'https://astroverse.online/image/son-goku-dragon-ball-super-wallpaper.jpg';
      this.headerLoaded = true;
    };
    img.src = 'https://astroverse.online/image/son-goku-dragon-ball-super-wallpaper.jpg';
  }
}
</script>