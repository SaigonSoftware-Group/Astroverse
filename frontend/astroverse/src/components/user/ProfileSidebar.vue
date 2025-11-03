<template>
    <aside class="flex ml-3 mt-5 flex-col w-[30%] max-md:ml-0 max-md:w-full max-w-sm">
        <div class="flex grow gap-5 max-md:mt-10">
            <div class="flex flex-col grow shrink-0 pt-4 pb-12 my-auto bg-white rounded-3xl shadow-2xl border-2 border-blue-200 basis-0 w-fit max-md:max-w-full">
                <h2 class="self-center text-2xl font-bold text-center text-blue-600">Giới Thiệu</h2>
                <div class="flex flex-col items-start px-5 mt-2 w-full max-md:px-5 max-md:max-w-full">
                    <hr class="shrink-0 self-stretch h-0 border border-solid border-neutral-400 shadow-[0px_4px_4px_rgba(0,0,0,0.25)]" />
                    <dl class="flex flex-col gap-5 mt-4 w-full">
                        <!-- Join Date -->
                        <div class="flex items-center w-full gap-3">
                            <img loading="lazy" src="../../assets/images/icons/verified.png" alt="" class="object-contain aspect-square w-[30px]" />
                            <div class="flex flex-col w-full">
                                <dd class="text-sm">Đã tham gia từ 22/01/2024</dd>
                                <hr class="h-px border border-neutral-200 w-full" />
                            </div>
                        </div>

                        <!-- Achievement -->
                        <div class="flex items-center gap-3">
                            <img loading="lazy" src="../../assets/images/icons/30-days.png" alt="" class="object-contain aspect-square w-[30px]" />
                            <div class="flex flex-col w-full">
                                <dd class="text-sm">Tác giả xuất sắc nhất Tháng 3/2024</dd>
                                <hr class="h-px border border-neutral-200 w-full" />
                            </div>
                        </div>

                        <!-- Birth Date -->
                        <div class="flex items-center gap-3">
                            <img loading="lazy" src="../../assets/images/icons/birthday-cake.png" alt="" class="object-contain aspect-square w-[30px]" />
                            <div class="flex flex-col w-full">
                                <dd class="text-sm">02/03/2003</dd>
                                <hr class="h-px border border-neutral-200 w-full" />
                            </div>
                        </div>

                        <!-- Email -->
                        <div class="flex items-center gap-3">
                            <img loading="lazy" src="../../assets/images/icons/email.png" alt="" class="object-contain aspect-square w-[30px]" />
                            <div class="flex flex-col w-full">
                                <dd class="text-sm">locle1907@gmail.com</dd>
                                <hr class="h-px border border-neutral-200 w-full" />
                            </div>
                        </div>

                        <!-- Location -->
                        <div class="flex items-center gap-3">
                            <img loading="lazy" src="../../assets/images/icons/location.png" alt="" class="object-contain aspect-square w-[30px]" />
                            <div class="flex flex-col w-full">
                                <dd class="text-sm">sống ở Thành Phố Hồ Chí Minh</dd>
                                <hr class="h-px border border-neutral-200 w-full" />
                            </div>
                        </div>

                        <!-- Chapters Read -->
                        <div class="flex items-center gap-3">
                            <img loading="lazy" src="../../assets/images/icons/chapter.png" alt="" class="object-contain aspect-square w-[30px]" />
                            <div class="flex flex-col w-full">
                                <dd class="text-sm">đã đọc 3000 chương</dd>
                                <hr class="h-px border border-neutral-200 w-full" />
                            </div>
                        </div>
                    </dl>
                </div>
            </div>
        </div>
    </aside>
</template>

<script>
export default {
    name: "ProfileSidebar",
};
</script>
