<template>
    <div class="bg-[#fff9e6] min-h-screen flex flex-col p-6">
        <!-- Header Section -->
        <div class="text-center mt-20 mb-12">
            <h1 class="text-4xl font-bold text-gray-800">Nâng cấp lên Premium</h1>
            <p class="text-lg text-gray-600 mt-4">
                Khám phá thế giới truyện vô tận mà không phải lo lắng về các khoản phí truy cập từng chương!
            </p>
        </div>

        <!-- Why Upgrade Section -->
        <div class="text-center max-w-3xl mx-auto mb-16">
            <h2 class="text-2xl font-bold text-gray-800 mb-6">Tại sao bạn nên nâng cấp lên Premium?</h2>
            <p class="text-gray-700 leading-relaxed mb-4">
                Với gói Premium, bạn sẽ không phải lo lắng về việc mua từng chương truyện bản quyền nữa.
                Thay vào đó, bạn sẽ nhận được quyền truy cập mở rộng để mở khóa toàn bộ kho truyện mà không phải trả
                thêm bất kỳ chi phí nào cho mỗi chương.
            </p>
            <p class="text-gray-700 leading-relaxed">
                Hãy tưởng tượng bạn có thể thoải mái đọc toàn bộ truyện yêu thích mà không bị gián đoạn hoặc phải trả
                thêm tiền cho mỗi chương truyện.
                Gói Premium mang lại trải nghiệm liền mạch, giúp bạn đắm chìm trong thế giới truyện mà không phải lo về
                tài chính.
            </p>
        </div>

        <!-- Plans Section -->
        <div class="flex justify-center gap-8 mb-16 flex-wrap">
            <!-- Plan 1 month -->
            <div class="bg-white border rounded-lg p-6 w-72 shadow">
                <h3 class="text-xl font-semibold text-gray-800 text-center">1 tháng</h3>
                <p class="text-3xl font-bold text-gray-800 text-center my-4">1000 sao</p>
                <ul class="text-gray-700 space-y-2 mb-6">
                    <li class="flex items-center gap-2">
                        <i class="fas fa-check text-green-500"></i> Truy cập không giới hạn
                    </li>
                    <li class="flex items-center gap-2">
                        <i class="fas fa-check text-green-500"></i> Đọc offline
                    </li>
                    <li class="flex items-center gap-2">
                        <i class="fas fa-check text-green-500"></i> Không quảng cáo
                    </li>
                </ul>
                <button @click="selectPlan(1)"
                    class="w-full py-2 text-white bg-yellow-500 rounded-lg hover:bg-yellow-400">
                    Nâng cấp ngay
                </button>
            </div>

            <!-- Plan 2 months (Highlighted) -->
            <div class="bg-white border-2 border-yellow-500 rounded-lg p-6 w-72 shadow relative">
                <div
                    class="absolute -top-4 left-1/2 transform -translate-x-1/2 bg-yellow-500 text-white rounded-full px-4 py-1 text-xs font-bold">
                    Phổ biến nhất
                </div>
                <h3 class="text-xl font-semibold text-gray-800 text-center">2 tháng</h3>
                <p class="text-3xl font-bold text-gray-800 text-center my-4">1900 sao</p>
                <ul class="text-gray-700 space-y-2 mb-6">
                    <li class="flex items-center gap-2">
                        <i class="fas fa-check text-green-500"></i> Truy cập không giới hạn
                    </li>
                    <li class="flex items-center gap-2">
                        <i class="fas fa-check text-green-500"></i> Đọc offline
                    </li>
                    <li class="flex items-center gap-2">
                        <i class="fas fa-check text-green-500"></i> Không quảng cáo
                    </li>
                </ul>
                <button @click="selectPlan(2)"
                    class="w-full py-2 text-white bg-yellow-500 rounded-lg hover:bg-yellow-400">
                    Nâng cấp ngay
                </button>
            </div>

            <!-- Plan 3 months -->
            <div class="bg-white border rounded-lg p-6 w-72 shadow">
                <h3 class="text-xl font-semibold text-gray-800 text-center">3 tháng</h3>
                <p class="text-3xl font-bold text-gray-800 text-center my-4">2900 sao</p>
                <ul class="text-gray-700 space-y-2 mb-6">
                    <li class="flex items-center gap-2">
                        <i class="fas fa-check text-green-500"></i> Truy cập không giới hạn
                    </li>
                    <li class="flex items-center gap-2">
                        <i class="fas fa-check text-green-500"></i> Đọc offline
                    </li>
                    <li class="flex items-center gap-2">
                        <i class="fas fa-check text-green-500"></i> Không quảng cáo
                    </li>
                </ul>
                <button @click="selectPlan(3)"
                    class="w-full py-2 text-white bg-yellow-500 rounded-lg hover:bg-yellow-400">
                    Nâng cấp ngay
                </button>
            </div>

        </div>

        <!-- Footer Section -->
        <div class="text-center mb-10">
            <p class="text-gray-600">
                Nâng cấp ngay hôm nay và tận hưởng những ưu đãi tuyệt vời cùng quyền truy cập đầy đủ vào tất cả các
                chương truyện trên nền tảng của chúng tôi!
            </p>
        </div>
    </div>
</template>

<script>
import { useNotification } from 'naive-ui'
import { mapGetters } from 'vuex'

import PaymentMixin from '../../mixins/PaymentMixin'
import AccountMixin from '../../mixins/UserAccount/AccountMixin';

export default {
    mixins: [PaymentMixin, AccountMixin],
    props: {
        isOpen: {
            type: Boolean,
            default: false
        }
    },
    computed: {
        ...mapGetters(['user', 'isLoggedIn'])
    },


    data() {
        return {
            plan: {
                1: {
                    name: '1 tháng',
                    amount: 1000,
                },
                2: {
                    name: '2 tháng',
                    amount: 1900,
                },
                3: {
                    name: '3 tháng',
                    amount: 2900,
                }
            },

            objectToHandlePay: {
                fromAccountId: null,
                toAccountId: 'ACC0000000',
                userBalance: 0,
                selectedPlan: null,

                isUpgrading: false,
                username: '',
            },

        };
    },

    setup() {
        const notification = useNotification()

        const showSuccess = () => {
            notification.success({
                title: 'Nâng cấp Premium thành công!',
                content: 'Bạn đã mở khoá toàn bộ truyện bản quyền.',
                meta: 'Chúc bạn đọc vui vẻ!',
                duration: 4000,
                style: {
                }
            });
        };

        const showError = (msg) => {
            notification.error({
                title: 'Lỗi nâng cấp',
                content: msg || 'Đã xảy ra lỗi, vui lòng thử lại.',
                meta: 'Xin lỗi vì sự bất tiện này.',
                duration: 4000,
                style: {
                }
            });
        };

        return {
            showSuccess,
            showError
        }
    },

    methods: {
        async selectPlan(planNumber) {
            if (!this.isLoggedIn) {
                this.$emit('update:isOpen', false);
                this.$router.push('/login');
                return;
            }
            this.objectToHandlePay.username = this.user?.username;
            this.objectToHandlePay.fromAccountId = this.user?.accountId;
            this.objectToHandlePay.userBalance = this.user?.balance || 0;
            this.objectToHandlePay.selectedPlan = this.plan[planNumber];
            console.log('Gói đã được chọn', this.objectToHandlePay.selectedPlan);

            this.errorMessage = await this.handlePremiumUpgrade(this.objectToHandlePay)
            if (!this.errorMessage) {
                this.showSuccess()

                const user = await this.fetchAccountById(this.user.accountId);
                this.$router.push('/home')
                this.$store.dispatch('updateUser', user);

            } else {
                this.showError(this.errorMessage)
            }
        },
    },
};
</script>

<style scoped>
/* Không cần style thêm vì Tailwind lo hết */
</style>
