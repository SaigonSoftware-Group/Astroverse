<template>
    <section class="flex flex-col mt-9 w-full max-md:mt-10 max-md:max-w-full" aria-label="User Information">
        <div class="ml-6 max-md:max-w-full">
            <div class="flex gap-2 max-md:flex-col">
                <div class="flex flex-col w-[20%] max-md:ml-0 max-md:w-full">
                    <img
                        loading="lazy"
                        src="https://cdn.builder.io/api/v1/image/assets/TEMP/4b07bcb802b31d267733d3443cdfa13da50b540c25cde6f802539d7a36c5740f?placeholderIfAbsent=true&apiKey=eb33e6e1ec7c4641a8e2165cce9212d3"
                        alt="Profile picture"
                        class="object-contain grow shrink-0 max-w-full aspect-[1.06] w-[155px] max-md:mt-10"
                    />
                </div>
                <div class="flex flex-col ml-5 w-[80%] max-md:ml-0 max-md:w-full">
                    <div class="flex flex-col self-stretch my-auto w-full max-md:mt-10 max-md:max-w-full">
                        <div class="flex flex-wrap gap-5 max-md:mr-2.5">
                            <!-- Header Section -->
                            <div class="flex items-center justify-between w-full">
                                <!-- Title Section -->
                                <h1 class="text-xl font-bold leading-tight uppercase tracking-[2px] text-blue-600">Tiểu Long</h1>

                                <!-- Buttons Section -->
                                <div class="flex gap-3 mr-5">
                                    <button class="px-6 py-1.5 bg-blue-600 text-white rounded-lg max-md:px-5">Following</button>
                                    <button class="px-6 py-1.5 bg-blue-600 text-white rounded-lg max-md:px-5">Message</button>
                                </div>
                            </div>

                            <!-- Stats Section -->
                            <div class="flex gap-10 text-base text-blue-600">
                                <div>50 Truyện</div>
                                <div>50 followers</div>
                                <div>50 following</div>
                            </div>
                        </div>
                        <!-- Divider -->
                        <hr class="mt-2 border border-solid border-zinc-200" />
                        <!-- Additional Text -->
                        <div class="mt-2 text-base text-blue-600">My name is Loc</div>

                    </div>
                </div>
            </div>
        </div>

        <div class="flex gap-5 justify-between items-start p-8 mt-8 ml-4 border-2 border-blue-200 border-solid bg-slate-100 rounded-[40px] max-md:px-5 max-md:mr-2">
            <div class="flex flex-col">
                <div class="px-2 py-2 text-base font-bold text-center text-black border-2 border-black border-solid bg-zinc-300 rounded-[40px] max-md:pl-5">Tác Giả của Tháng</div>
                <div class="mt-5 text-sm leading-7 text-slate-900 text-opacity-80 max-md:mr-2.5">
                    Phần thưởng dành cho tác giả có đóng góp nổi bật trong lĩnh vực sáng tác hoặc xuất bản trong tháng.
                </div>
            </div>
            <div class="shrink-0 w-px border border-black border-solid h-[190px] max-sm:hidden"></div>
            <div class="flex flex-col">
                <div class="px-2 py-2 text-base font-bold text-center text-black border-2 border-black border-solid bg-zinc-300 rounded-[40px] max-md:px-5 max-md:mr-1">Địa Chủ</div>
                <div class="mt-5 text-sm leading-7 text-lime-600">
                    <span class="text-slate-900">Đại nhân đã tiêu hơn 10000 sao vào các dịch vụ mua chương, ủng hộ tác giả.</span>
                    <span class="text-lime-600">Quả là Địa Chủ!!!!</span>
                </div>
            </div>
            <div class="shrink-0 w-px border border-black border-solid h-[190px] max-sm:hidden"></div>
            <div class="flex flex-col">
                <div class="px-2 py-2 pt-1.5 text-base font-bold text-center text-black border-2 border-black border-solid bg-zinc-300 rounded-[40px] max-md:px-5 max-md:mr-1">Thi Hào</div>
                <div class="mt-5 text-sm leading-7 text-slate-900 text-opacity-80">Danh hiệu cao quý dành cho tác giả có tổng số lượt thích từ độc giả vượt qua một mốc 3000 trong tháng.</div>
            </div>
        </div>
    </section>
    <div class="flex justify-center gap-5 self-start ml-3 mt-4">
            <!-- Twitter Icon -->
            <a href="#" aria-label="Twitter">
                <img src="../../assets/images/icons/twitter.png" alt="Twitter" class="w-4 h-4 object-contain" />
            </a>
            <!-- Facebook Icon -->
            <a href="#" aria-label="Facebook">
                <img src="../../assets/images/icons/facebook.png" alt="Facebook" class="w-4 h-4 object-contain" />
            </a>
            <!-- Dribbble Icon -->
            <a href="#" aria-label="Youtube">
                <img src="../../assets/images/icons/youtube.png" alt="Youtube" class="w-4 h-4 object-contain" />
            </a>
            <!-- Instagram Icon -->
            <a href="#" aria-label="Instagram">
                <img src="../../assets/images/icons/instagram.png" alt="Instagram" class="w-4 h-4 object-contain" />
            </a>
        </div>
</template>

<script>
export default {
    name: "UserInfo",
};
</script>
