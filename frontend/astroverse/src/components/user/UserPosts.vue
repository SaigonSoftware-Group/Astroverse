<template>
    <div class="mt-6 w-full max-w-[1200px] mx-auto p-2 bg-white border border-black rounded-lg shadow-xl">
        <div class="flex flex-col m-4">
            <div class="flex gap-4 self-start items-center justify-center">
                <img loading="lazy" src="../../assets/images/hcmut.png" alt="Author avatar" class="object-contain w-10 aspect-[1.05]" />
                <div class="flex flex-col self-start text-sm leading-none space-y-0.5">
                    <div class="font-bold text-black uppercase tracking-[2px]">Tiểu long</div>
                    <time datetime="2024-07-07" class="text-slate-900 text-opacity-40">Jul 7th</time>
                </div>
            </div>
            <div class="flex mt-2 flex-row gap-6">
                <article class="flex flex-col w-2/3 gap-4">
                    <div class="flex flex-col w-full">
                        <h2 class="self-start mt-2 text-xl font-bold leading-tight uppercase bg-blend-normal text-black tracking-[2px]">Tôi Thăng Cấp Bằng Kĩ Năng</h2>
                        <div class="flex mt-4 max-h-[450px] bg-gray-200 w-full max-md:h-[300px] rounded-lg shadow-xl hover:border">
                            <img loading="lazy" src="../../assets/bg/bg.jpeg" alt="Tôi Thăng Cấp Bằng Kĩ Năng" class="object-cover w-full h-full rounded-lg shadow-md" />
                        </div>
                        <h2 class="self-start mt-4 text-lg font-bold uppercase text-slate-900 tracking-[1.5px]">Tôi Thăng Cấp Bằng Kĩ Năng</h2>

                        <p class="mt-2 text-base leading-7 text-black max-md:mr-2.5 max-md:max-w-full">
                            Vào năm 2020, nhân loại phải đối mặt với một cuộc khủng hoảng khi Trái đất bị tấn công bởi những con quái vật không xác định...
                        </p>
                    </div>

                    <hr class="shrink-0 max-w-full h-px border border-black border-solid max-w-[800px] max-md:mr-2.5" />

                    <div class="flex flex-col items-start pr-10 pl-6 mt-1 w-full max-md:px-5 max-md:max-w-full">
                        <div class="flex flex-wrap gap-5 justify-between max-w-full w-[650px]">
                            <button class="flex gap-3 my-auto hover:scale-110 items-center group" aria-label="Like post">
                                <img loading="lazy" src="../../assets/images/icons/like.png" alt="Like icon" class="object-contain shrink-0 aspect-square w-[32px] group-hover:hidden" />
                                <img loading="lazy" src="../../assets/images/icons/liked.png" alt="Liked icon" class="object-contain shrink-0 aspect-square w-[32px] hidden group-hover:block" />
                                <span class="text-sm font-bold leading-loose mt-1 text-black uppercase tracking-[2px]">30</span>
                            </button>

                            <button class="flex gap-3 my-auto group hover:scale-110 items-center" aria-label="Save post">
                                <img loading="lazy" src="../../assets/images/icons/save-instagram.png" alt="Like icon" class="object-contain shrink-0 aspect-square w-[32px] group-hover:hidden" />
                                <img loading="lazy" src="../../assets/images/icons/bookmark.png" alt="Liked icon" class="object-contain shrink-0 aspect-square w-[32px] hidden group-hover:block" />
                                <span class="text-sm font-bold leading-loose text-black uppercase tracking-[2px]">SAVE</span>
                            </button>

                            <button class="flex gap-3 my-auto group hover:scale-110 items-center" aria-label="Share post">
                                <img loading="lazy" src="../../assets/images/icons/share.png" alt="Share icon" class="object-contain shrink-0 aspect-square w-[32px] group-hover:hidden" />
                                <img loading="lazy" src="../../assets/images/icons/share.png" alt="Liked icon" class="object-contain shrink-0 aspect-square w-[32px] hidden group-hover:block" />
                                <span class="text-sm font-bold leading-loose text-black uppercase tracking-[2px]">SHARE</span>
                            </button>

                            <button class="flex gap-3 my-auto group hover:scale-110 items-center" aria-label="Share post">
                                <img loading="lazy" src="../../assets/images/icons/send.png" alt="Like icon" class="object-contain shrink-0 aspect-square w-[32px] group-hover:hidden" />
                                <img loading="lazy" src="../../assets/images/icons/sent.png" alt="Liked icon" class="object-contain shrink-0 aspect-square w-[32px] hidden group-hover:block" />
                                <span class="text-sm font-bold leading-loose text-black uppercase tracking-[2px]">GO</span>
                            </button>
                        </div>
                    </div>
                </article>
                <!-- Aside Section -->
                <aside class="bg-white flex flex-col justify-center border-l border-black pl-6 max-md:hidden">
                    <div class="flex flex-col gap-4">
                        <div class="w-full flex border border-black rounded-lg pb-2 p-2 items-start gap-3">
                            <img loading="lazy" src="../../assets/images/logo.jpg" alt="Commenter avatar" class="object-contain w-10 h-10 rounded-full" />
                            <div class="flex flex-col gap-1">
                                <div class="font-bold text-black leading-none self-start">BAUTURO</div>
                                <div>
                                    <p class="text-gray-600 text-sm">Cái j đấy friend :)) tôi nói thật là tôi không nghĩ chúng ta nên làm vậy vì thế bạn hãy thay đổi vì một thế giới tươi đẹp hơn.</p>
                                </div>
                            </div>
                            <div class="ml-auto">
                                <button class="flex my-auto hover:scale-110 w-5 h-5 group" aria-label="Like post">
                                    <img loading="lazy" src="../../assets/images/icons/like.png" alt="Like icon" class="object-contain shrink-0 aspect-square group-hover:hidden" />
                                    <img loading="lazy" src="../../assets/images/icons/liked.png" alt="Liked icon" class="object-contain shrink-0 aspect-square hidden group-hover:block" />
                                </button>
                            </div>
                        </div>

                        <div class="w-full flex border border-black rounded-lg pb-2 p-2 items-start gap-3">
                            <img loading="lazy" src="../../assets/images/logo.jpg" alt="Commenter avatar" class="object-contain w-10 h-10 rounded-full" />
                            <div class="flex flex-col gap-1">
                                <div class="font-bold text-black leading-none self-start">HOÁ CẢNH ĐẠI NĂNG</div>
                                <div>
                                    <p class="text-gray-600 text-sm">Truyện dở lắm đừng bấm vào phí cả thời gian.</p>
                                </div>
                            </div>
                            <div class="ml-auto">
                                <button class="flex my-auto hover:scale-110 w-5 h-5 group" aria-label="Like post">
                                    <img loading="lazy" src="../../assets/images/icons/like.png" alt="Like icon" class="object-contain shrink-0 aspect-square group-hover:hidden" />
                                    <img loading="lazy" src="../../assets/images/icons/liked.png" alt="Liked icon" class="object-contain shrink-0 aspect-square hidden group-hover:block" />
                                </button>
                            </div>
                        </div>

                        <div class="w-full flex border border-black rounded-lg pb-2 p-2 items-start gap-3">
                            <img loading="lazy" src="../../assets/images/logo.jpg" alt="Commenter avatar" class="object-contain w-10 h-10 rounded-full" />
                            <div class="flex flex-col gap-1">
                                <div class="font-bold text-black leading-none self-start">NGƯỜI NGOÀI HÀNH TINH</div>
                                <div>
                                    <p class="text-gray-600 text-sm">Các đạo hữu nào muốn thử thách đạo tâm thì xin mời nhập hội.</p>
                                </div>
                            </div>
                            <div class="ml-auto">
                                <button class="flex my-auto hover:scale-110 w-5 h-5 group" aria-label="Like post">
                                    <img loading="lazy" src="../../assets/images/icons/like.png" alt="Like icon" class="object-contain shrink-0 aspect-square group-hover:hidden" />
                                    <img loading="lazy" src="../../assets/images/icons/liked.png" alt="Liked icon" class="object-contain shrink-0 aspect-square hidden group-hover:block" />
                                </button>
                            </div>
                        </div>

                        <div class="w-full flex border border-black rounded-lg pb-2 p-2 items-start gap-3">
                            <img loading="lazy" src="../../assets/images/logo.jpg" alt="Commenter avatar" class="object-contain w-10 h-10 rounded-full" />
                            <div class="flex flex-col gap-1">
                                <div class="font-bold text-black leading-none self-start">RONALDO</div>
                                <div>
                                    <p class="text-gray-600 text-sm">Có j đặc sắc lắm hả fen, kể nghe =))</p>
                                </div>
                            </div>
                            <div class="ml-auto">
                                <button class="flex my-auto hover:scale-110 w-5 h-5 group" aria-label="Like post">
                                    <img loading="lazy" src="../../assets/images/icons/like.png" alt="Like icon" class="object-contain shrink-0 aspect-square group-hover:hidden" />
                                    <img loading="lazy" src="../../assets/images/icons/liked.png" alt="Liked icon" class="object-contain shrink-0 aspect-square hidden group-hover:block" />
                                </button>
                            </div>
                        </div>
                        <div class="w-full flex border border-black rounded-lg pb-2 p-2 items-start gap-3">
                            <img loading="lazy" src="../../assets/images/logo.jpg" alt="Commenter avatar" class="object-contain w-10 h-10 rounded-full" />
                            <div class="flex flex-col gap-1">
                                <div class="font-bold text-black leading-none self-start">RONALDO</div>
                                <div>
                                    <p class="text-gray-600 text-sm">Có j đặc sắc lắm hả fen, kể nghe =))</p>
                                </div>
                            </div>
                            <div class="ml-auto">
                                <button class="flex my-auto hover:scale-110 w-5 h-5 group" aria-label="Like post">
                                    <img loading="lazy" src="../../assets/images/icons/like.png" alt="Like icon" class="object-contain shrink-0 aspect-square group-hover:hidden" />
                                    <img loading="lazy" src="../../assets/images/icons/liked.png" alt="Liked icon" class="object-contain shrink-0 aspect-square hidden group-hover:block" />
                                </button>
                            </div>
                        </div>
                    </div>
                    <button class="mt-4 text-sm font-bold text-black">MORE</button>
                </aside>
            </div>
        </div>
    </div>
</template>

<script>
export default {
    name: "UserPosts",
};
</script>
