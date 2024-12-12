<template>
    <div class="mt-10 w-full max-w-4xl mx-auto p-6 bg-white border border-black rounded-lg shadow-md">
        <section class="mt-12 mr-6 max-md:mt-10 max-md:mr-2.5 max-md:max-w-full" aria-label="User Posts">
            <div class="flex gap-6 w-full">
                <article class="flex flex-col grow shrink-0 basis-0 w-2/3 max-md:w-full">
                    <div class="flex flex-col pl-6 w-full max-md:pl-5 max-md:max-w-full">
                        <div class="flex gap-4 self-start">
                            <img loading="lazy" src="" alt="Author avatar" class="object-contain w-11 aspect-[1.05]" />
                            <div class="flex flex-col self-start text-sm leading-loose">
                                <div class="font-bold text-black uppercase tracking-[2px]">Tiểu long</div>
                                <time datetime="2024-07-07" class="text-slate-900 text-opacity-40">Jul 7th</time>
                            </div>
                        </div>

                        <div class="flex shrink-0 mt-3.5 h-[425px] bg-gray-200 w-full max-md:max-w-full">
                            <img loading="lazy" src="https://via.placeholder.com/814x425" alt="Her Summon Image" class="object-cover w-full h-full" />
                        </div>
                        <h2 class="self-start mt-2 text-xl font-bold leading-tight uppercase bg-blend-normal text-slate-900 tracking-[2px]">Tôi Thăng Cấp Bằng Kĩ Năng</h2>
                        <p class="mr-8 text-base leading-7 text-black max-md:mr-2.5 max-md:max-w-full">
                            Vào năm 2020, nhân loại phải đối mặt với một cuộc khủng hoảng khi Trái đất bị tấn công bởi những con quái vật không xác định...
                        </p>
                    </div>

                    <hr class="shrink-0 max-w-full h-px border border-black border-solid w-[814px] max-md:mr-2.5" />

                    <div class="flex flex-col items-start pr-14 pl-6 mt-1 w-full max-md:px-5 max-md:max-w-full">
                        <div class="flex flex-wrap gap-5 justify-between max-w-full w-[639px]">
                            <button class="flex gap-3.5 my-auto items-center" aria-label="Like post">
                                <img loading="lazy" src="" alt="" class="object-contain shrink-0 aspect-square w-[30px]" />
                                <span class="text-sm font-bold leading-loose text-black uppercase tracking-[2px]">30</span>
                            </button>

                            <button class="flex gap-3 items-center" aria-label="Save post">
                                <img loading="lazy" src="" alt="" class="object-contain shrink-0 aspect-square w-[30px]" />
                                <span class="text-sm font-bold leading-loose text-black uppercase tracking-[2px]">SAVE</span>
                            </button>

                            <button class="flex gap-3.5 items-center" aria-label="Share post">
                                <img loading="lazy" src="" alt="" class="object-contain shrink-0 aspect-square w-[30px]" />
                                <span class="text-sm font-bold leading-loose text-black uppercase tracking-[2px]">SHARE</span>
                            </button>
                        </div>
                    </div>
                </article>
                <aside class="w-1/3 bg-white border-l border-gray-200 px-4 py-6 max-md:hidden">
                    <h3 class="font-bold text-black uppercase tracking-[2px]">Comments</h3>
                    <div class="flex flex-col gap-4 mt-4">
                        <div class="flex items-start gap-3">
                            <img loading="lazy" src="" alt="Commenter avatar" class="object-contain w-10 h-10 rounded-full" />
                            <div>
                                <div class="font-bold text-black">BAUTURO</div>
                                <p class="text-gray-600 text-sm">Cái j đấy friend :))</p>
                            </div>
                        </div>
                        <div class="flex items-start gap-3">
                            <img loading="lazy" src="" alt="Commenter avatar" class="object-contain w-10 h-10 rounded-full" />
                            <div>
                                <div class="font-bold text-black">HOÁ CẢNH ĐẠI NĂNG</div>
                                <p class="text-gray-600 text-sm">Truyện dở lắm đừng bấm vào phí cả thời gian.</p>
                            </div>
                        </div>
                        <div class="flex items-start gap-3">
                            <img loading="lazy" src="" alt="Commenter avatar" class="object-contain w-10 h-10 rounded-full" />
                            <div>
                                <div class="font-bold text-black">NGƯỜI NGOÀI HÀNH TINH</div>
                                <p class="text-gray-600 text-sm">Các đạo hữu nào muốn thử thách đạo tâm thì xin mời nhập hội.</p>
                            </div>
                        </div>
                        <div class="flex items-start gap-3">
                            <img loading="lazy" src="" alt="Commenter avatar" class="object-contain w-10 h-10 rounded-full" />
                            <div>
                                <div class="font-bold text-black">RONALDO</div>
                                <p class="text-gray-600 text-sm">Có j đặc sắc lắm hả fen, kể nghe =))</p>
                            </div>
                        </div>
                    </div>
                    <button class="mt-4 text-sm font-bold text-blue-600">MORE</button>
                </aside>
            </div>
        </section>
    </div>
</template>

<script>
export default {
    name: "UserPosts",
};
</script>
