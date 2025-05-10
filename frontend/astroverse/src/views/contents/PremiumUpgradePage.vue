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

        <!-- Modal -->
        <div v-if="isModalVisible" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
            <div class="bg-white rounded-lg p-6 w-96 shadow-lg">
                <h3 class="text-xl font-semibold text-gray-800 mb-4">Xác nhận nâng cấp</h3>
                <p class="text-gray-700 mb-4">
                    Bạn có chắc chắn muốn nâng cấp lên gói <b>{{ selectedPlan?.name }}</b> với giá <b>{{
                        selectedPlan?.amount }} sao</b>?
                </p>
                <div class="flex justify-end gap-4">
                    <button @click="cancelUpgrade" class="px-4 py-2 bg-gray-300 rounded-lg hover:bg-gray-400">
                        Hủy
                    </button>
                    <button @click="confirmUpgrade"
                        class="px-4 py-2 bg-yellow-500 text-white rounded-lg hover:bg-yellow-400">
                        Xác nhận
                    </button>
                </div>
            </div>
        </div>
    </div>


    <!-- PaymentModal -->
    <PaymentModal v-model="isPaymentModalOpen" :balance="objectToHandlePay.userBalance" @pay="confirmUpgrade"
        @topup="redirectToTopup" @createPinCode="openCreatePinCodeModal = true" />

    <CreatePinCodeModal :isOpen="openCreatePinCodeModal" :accountId="user?.accountId || ''"
        @close="openCreatePinCodeModal = false" />

</template>

<script>
import { useNotification } from 'naive-ui'
import { mapGetters } from 'vuex'

import PaymentModal from '../../components/PaymentModal.vue'
import CreatePinCodeModal from '../../components/authentication/CreatePinCodeModal.vue'

import useNotificationHandler from '../../mixins/useNotification';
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
    components: {
        PaymentModal,
        CreatePinCodeModal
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
                fromAccountWalletAddress: null,
                toAccountId: 'ACC0000000',
                toAccountWalletAddress: null,
                verifyType: "PINCODE",
                verifyString: null,
                userBalance: 0,
                selectedPlan: null,

                isUpgrading: false,
                username: '',
            },

            isModalVisible: false, // State to control modal visibility
            selectedPlan: null, // Store the selected plan for confirmation

            isPaymentModalOpen: false, // State to control payment modal visibility
            openCreatePinCodeModal: false, // State to control create pin code modal visibility
        };
    },

    setup() {
        const { showSuccess, showError } = useNotificationHandler();

        return {
            showSuccess,
            showError,
        };
    },

    methods: {
        async selectPlan(planNumber) {
            if (!this.isLoggedIn) {
                this.$emit('update:isOpen', false);
                this.$router.push('/login');
                return;
            }

            // Store the selected plan and show the modal
            this.selectedPlan = this.plan[planNumber];
            // this.isModalVisible = true;
            this.objectToHandlePay.userBalance = this.user?.balance || 0;
            this.isPaymentModalOpen = true;
        },

        // cancelUpgrade() {
        //     // Close the modal without taking any action
        //     this.isModalVisible = false;
        //     this.selectedPlan = null;
        // },

        redirectToTopup() {
            // Check if the user has a pincode
            if (this.user.pinCodeEnable) {
                this.isPaymentModalOpen = false
                // this.showToast('Chuyển đến trang nạp tiền...', 'success')
                this.$router.push('/payment')
            } else {
                this.isPaymentModalOpen = false;
                this.openCreatePinCodeModal = true;
            }

        },

        async confirmUpgrade(pincode) {
            // Close the modal and proceed with the upgrade
            // this.isModalVisible = false;

            this.objectToHandlePay.username = this.user?.username;
            this.objectToHandlePay.fromAccountId = this.user?.accountId;
            this.objectToHandlePay.userBalance = this.user?.balance || 0;
            this.objectToHandlePay.verifyString = pincode;
            this.objectToHandlePay.selectedPlan = this.selectedPlan;

            console.log('Gói đã được chọn', this.objectToHandlePay.selectedPlan);

            this.errorMessage = await this.handlePremiumUpgrade(this.objectToHandlePay);
            if (!this.errorMessage) {
                this.showSuccess(
                    'Nâng cấp Premium thành công!',
                    'Bạn đã mở khoá toàn bộ truyện bản quyền.',
                );

                const user = await this.fetchAccountById(this.user.accountId);
                this.$router.push('/home');
                this.$store.dispatch('updateUser', user);
            } else {
                this.showError('Lỗi nâng cấp', this.errorMessage);
            }
        },
    },
};
</script>

<style scoped>
/* Không cần style thêm vì Tailwind lo hết */
</style>
