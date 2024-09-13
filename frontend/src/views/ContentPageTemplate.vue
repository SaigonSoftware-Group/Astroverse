<template>
    <div class="homepage min-h-screen flex flex-col relative">
        <Navbar />
        Nani
        <main>
            <RouterView />
        </main>
        <Footer />
        
    </div>
</template>
<script>
import Navbar from '../components/Navbar.vue';
import Footer from '../components/Footer.vue';
export default {
    components: {
        Navbar,
        Footer
    },
}
</script>
<style scope>
.homepage {
    background-color: #e7ebed;
}
</style>
