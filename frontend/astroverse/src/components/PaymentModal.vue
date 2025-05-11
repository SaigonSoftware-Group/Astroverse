<template>
    <VueFinalModal v-model="modal" class="flex justify-center items-center"
        content-class="bg-white rounded-xl shadow-lg p-6 w-full max-w-md" overlay-transition="vfm-fade"
        content-transition="vfm-slide-up" :clickToClose="!preventClose" :escToClose="!preventClose">
        <div v-if="isLoggedIn" class="text-center">
            <h2 class="text-xl font-bold mb-2">Yêu cầu thanh toán</h2>
            <p class="text-gray-700 mb-4">Bạn cần thanh toán để mở khóa tính năng này.</p>

            <!-- Số dư ví -->
            <div class="mb-4">
                <p class="text-gray-600 text-sm">Số dư ví hiện tại:</p>
                <p class="text-2xl font-bold text-yellow-500 flex items-center justify-center gap-2">
                    {{ balanceDisplay }}
                    <svg xmlns="http://www.w3.org/2000/svg" class="w-6 h-6 fill-current text-yellow-400"
                        viewBox="0 0 24 24">
                        <path
                            d="M12 17.27L18.18 21 16.54 13.97 22 9.24l-7.19-.62L12 2 9.19 8.62 2 9.24 7.46 13.97 5.82 21z" />
                    </svg>
                </p>
            </div>

            <!-- Nút thanh toán và nạp thêm -->
            <div class="flex justify-center gap-4">
                <button class="px-4 py-2 bg-blue-500 text-white font-semibold rounded-lg hover:bg-blue-600 transition"
                    @click="requiredInputPincode">
                    Thanh toán
                </button>
                <button
                    class="px-4 py-2 bg-gray-100 text-gray-800 font-medium border border-gray-300 rounded-lg hover:bg-gray-200 transition"
                    @click="$emit('topup')">
                    Nạp thêm
                </button>
            </div>
        </div>

        <div v-else class="">
            <h2 class="text-xl font-bold mb-2">Đăng nhập để thanh toán</h2>
            <p class="text-gray-700 mb-4">Bạn cần đăng nhập để mua chương này.</p>

            <!-- Nút đăng nhập -->
            <div class="flex justify-center gap-4">
                <button class="px-4 py-2 bg-blue-500 text-white font-semibold rounded-lg hover:bg-blue-600 transition"
                    @click="$router.push('/login')">
                    Đăng nhập
                </button>
            </div>
        </div>

        <slot name="footer"></slot>
    </VueFinalModal>

    <PinCodeModal :isOpen="openRequiredInputPincodeModal" :accountId="user?.accountId" :inReadingPage="inReadingPage"
        @close="openRequiredInputPincodeModal = false" @pinCodeEntered="handlePinCodeEntered" />


</template>

<script>
import { VueFinalModal } from 'vue-final-modal'
import { mapGetters } from 'vuex'

import PinCodeModal from './authentication/PinCodeModal.vue'

export default {
    name: 'PaymentModal',
    components: {
        VueFinalModal,
        PinCodeModal,
    },
    props: {
        modelValue: {
            type: Boolean,
            required: true
        },
        balance: {
            type: Number,
            required: false,
            default: 0
        },
        preventClose: {
            type: Boolean,
            required: false,
            default: false,
        },
        inReadingPage: {
            type: Boolean,
            required: false,
            default: false,
        },
    },

    data() {
        return {
            pincode: '',

            openRequiredInputPincodeModal: false,
        }
    },

    emits: ['update:modelValue', 'pay', 'topup'],
    computed: {
        ...mapGetters(['isLoggedIn', 'user']),

        modal: {
            get() {
                return this.modelValue
            },
            set(value) {
                this.$emit('update:modelValue', value)
            }
        },
        // balanceDisplay() {
        //     return new Intl.NumberFormat('vi-VN', {
        //         style: 'currency',
        //         currency: 'VND'
        //     }).format(this.balance)
        // },

        balanceDisplay() {
            return new Intl.NumberFormat('vi-VN').format(this.balance)
        }
    },
    methods: {
        close() {
            // if (this.preventClose) {
            //     console.log("Prevented modal from closing.");
            //     return; 
            // }
            console.log("Modal closed.");
            this.modal = false;
        },

        requiredInputPincode() {
            if(this.user?.pinCodeEnable) {
                this.openRequiredInputPincodeModal = true;
            }
            else {
                this.$emit('createPinCode', { isDeposit: false });
            }
            this.close();
        },

        handlePinCodeEntered(pinCode) {
            this.pincode = pinCode;
            this.openRequiredInputPincodeModal = false;
            this.$emit('pay', this.pincode);
        },
    }
}
</script>
