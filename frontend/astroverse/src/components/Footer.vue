<template>
    <footer class="bg-slate-100 text-gray-200 py-6 h-56 flex items-end">
        <div class="container mx-auto px-4 text-center ">

            <div class="flex justify-center space-x-4 mb-4 max-sm:mb-2">
                <img class="h-8" alt="my_logo" src="../assets/images/hcmut.png" />
                <h3 class="font-bold text-gray-800 flex items-center">AstroVerse</h3>
            </div>

            <!-- Links -->
            <div class="flex flex-wrap justify-center mb-4">
                <a href="#home" class="text-gray-700 hover:text-gray-400 mx-4">Điều khoản dịch vụ</a>
                <a href="#about" class="text-gray-700 hover:text-gray-400 mx-4">Chính sách bảo mật</a>
                <a href="#services" class="text-gray-700 hover:text-gray-400 mx-4">Về bản quyền</a>
                <a href="#contact" class="text-gray-700 hover:text-gray-400 mx-4">Hướng dẫn sử dụng</a>
                <button @click="handle" class="text-gray-700 hover:text-gray-400 mx-4">Liên hệ</button>
            </div>

            <!-- Social Media Icons -->
            <div class="flex justify-center space-x-4 mb-4">
                <a href="https://www.facebook.com/duynguyen38/" target="_blank" class="text-gray-700 hover:text-gray-400">
                    <span class="sr-only">Visit our Facebook page</span>
                    <i class="fab fa-facebook-f" aria-hidden="true"></i>
                </a>
                <a href="https://twitter.com" target="_blank" class="text-gray-700 hover:text-gray-400">
                    <span class="sr-only">Visit our Twitter profile</span>
                    <i class="fab fa-twitter" aria-hidden="true"></i>
                </a>
                <a href="https://dribbble.com" target="_blank" class="text-gray-700 hover:text-gray-400">
                    <span class="sr-only">Visit our Dribbble portfolio</span>
                    <i class="fab fa-dribbble" aria-hidden="true"></i>
                </a>
                <a href="https://github.com/orgs/SaigonSoftware-01/repositories" target="_blank" class="text-gray-700 hover:text-gray-400">
                    <span class="sr-only">Visit our GitHub repositories</span>
                    <i class="fab fa-github" aria-hidden="true"></i>
                </a>
                <a href="https://youtube.com" target="_blank" class="text-gray-700 hover:text-gray-400">
                    <span class="sr-only">Visit our YouTube channel</span>
                    <i class="fab fa-youtube" aria-hidden="true"></i>
                </a>
            </div>

            <!-- Copyright -->
            <p class="text-gray-500">© {{ new Date().getFullYear() }} Saigon Software. All rights reserved.</p>
        </div>
    </footer>
</template>

<script>
export default {
    methods: {
        handle() {
            this.$emit("open");
        },
    },
};
</script>

<style scoped>
</style>
