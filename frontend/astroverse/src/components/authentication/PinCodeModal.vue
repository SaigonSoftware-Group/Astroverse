<template>
    <div v-if="isOpen" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
        <div :class="['bg-white rounded-lg shadow-lg w-[420px] p-6 transition-all', { 'animate-shake': shake }]">
            <!-- Header -->
            <div class="flex justify-between items-center mb-4">
                <h2 class="text-xl font-bold text-gray-800">Hãy nhập mã PIN để thanh toán</h2>
                <button @click="closeModal" class="text-gray-500 hover:text-gray-700">
                    <i class="fas fa-times"></i>
                </button>
            </div>

            <!-- PIN Input -->
            <div class="mb-4">
                <label class="block text-sm font-medium text-gray-700 mb-2">Nhập mã PIN (8 chữ số)</label>
                <div class="flex justify-between gap-2" @click="$refs.hiddenInput.focus()">
                    <div v-for="(digit, index) in 8" :key="index"
                        class="w-10 h-12 border rounded-md flex items-center justify-center text-xl font-semibold cursor-pointer select-none"
                        :class="{
                            'border-blue-500': currentIndex === index,
                            'border-gray-300': currentIndex !== index,
                        }">
                        {{ showPin ? pinDigits[index] : pinDigits[index] ? '•' : '' }}
                    </div>
                </div>
                <input ref="hiddenInput" type="tel" maxlength="8" class="sr-only" v-model="pinCode" @input="handleInput"
                    @keydown.backspace="handleBackspace" autofocus />
                <p v-if="errorPin" class="text-red-500 text-sm mt-2">{{ errorPin }}</p>
                <div class="mt-2 text-right text-sm text-blue-600 cursor-pointer" @click="toggleShowPin">
                    {{ showPin ? 'Ẩn mã PIN' : 'Hiện mã PIN' }}
                </div>
            </div>
            <!-- Footer -->
            <div class="mt-6 flex justify-end space-x-2">
                <button @click="closeModal" class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300">
                    Hủy
                </button>
                <button @click="checkPinCode" class="px-4 py-2 bg-blue-500 text-white rounded-lg hover:bg-blue-600">
                    Thanh toán
                </button>
            </div>
        </div>
    </div>
</template>

<script>
// Mixins
import useNotificationHandler from "../../mixins/useNotification";
import AccountMixin from "../../mixins/UserAccount/AccountMixin";

export default {
    mixins: [AccountMixin],
    props: {
        isOpen: {
            type: Boolean,
            required: true,
        },
        accountId: {
            type: String,
            required: true,
        },
        inReadingPage: {
            type: Boolean,
            required: true,
            default: false,
        },
    },
    data() {
        return {
            pinCode: "",
            errorPin: "",
            showPin: false,
            shake: false,
        };
    },

    setup() {
        const { showSuccess, showError } = useNotificationHandler();

        return {
            showSuccess,
            showError,
        };
    },

    computed: {
        pinDigits() {
            return this.pinCode.split('');
        },
        currentIndex() {
            return this.pinCode.length;
        },
    },
    watch: {
        isOpen(val) {
            if (val) {
                this.$nextTick(() => {
                    this.$refs.hiddenInput.focus();
                });
            }
        },
    },
    methods: {
        handleInput() {
            this.pinCode = this.pinCode.replace(/\D/g, '').slice(0, 8);
        },
        handleBackspace(e) {
            if (e.key === 'Backspace') {
                this.pinCode = this.pinCode.slice(0, -1);
                e.preventDefault();
            }
        },
        toggleShowPin() {
            this.showPin = !this.showPin;
        },
        triggerShake() {
            this.shake = true;
            setTimeout(() => (this.shake = false), 500);
        },
        closeModal() {
            this.pinCode = "";
            this.errorPin = "";
            this.shake = false;
            this.$emit("close");
            // if (this.inReadingPage) {
            //     this.$router.go(-1);
            // }
        },
        checkPinCode() {
            this.errorPin = "";

            let valid = true;

            if (this.pinCode.length !== 8) {
                this.errorPin = "Mã PIN phải đủ 8 chữ số.";
                valid = false;
            }

            if (!valid) {
                this.triggerShake();
                return;
            }

            this.$emit("pinCodeEntered", this.pinCode);

            this.showSuccess("Mã PIN hợp lệ. Đang xử lý thanh toán...");

            this.closeModal();
        },
    },
};
</script>

<style scoped>
/* Ẩn input PIN */
input.sr-only {
    position: absolute;
    opacity: 0;
    pointer-events: none;
}

/* Shake animation */
@keyframes shake {

    0%,
    100% {
        transform: translateX(0);
    }

    20%,
    60% {
        transform: translateX(-8px);
    }

    40%,
    80% {
        transform: translateX(8px);
    }
}

.animate-shake {
    animation: shake 0.5s;
}
</style>
