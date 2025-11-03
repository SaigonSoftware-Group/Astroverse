<template>
    <div v-if="isOpen" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
        <div :class="['bg-white rounded-lg shadow-lg w-[420px] p-6 transition-all', { 'animate-shake': shake }]">
            <!-- Header -->
            <div class="flex justify-between items-center mb-4">
                <h2 class="text-xl font-bold text-gray-800">Bạn chưa có mã PIN? Hãy tạo ngay!</h2>
                <button @click="closeModal" class="text-gray-500 hover:text-gray-700">
                    <i class="fas fa-times"></i>
                </button>
            </div>

            <!-- PIN Input -->
            <div class="mb-4">
                <label class="block text-sm font-medium text-gray-700 mb-2">Nhập mã PIN (8 chữ số)</label>
                <label class="block text-sm font-medium text-gray-500 mb-2">* Mã này được dùng để thực hiện các giao
                    dịch của bạn</label>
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

            <!-- Password Input -->
            <div class="mb-4 relative">
                <label class="block text-sm font-medium text-gray-700">Nhập mật khẩu xác nhận</label>
                <input :type="showPassword ? 'text' : 'password'" v-model="password"
                    class="mt-1 block w-full px-3 py-2 border rounded-md shadow-sm focus:ring-blue-500 focus:border-blue-500 sm:text-sm"
                    :class="{ 'border-red-500': errorPassword }" placeholder="Nhập mật khẩu" />
                <!-- <button type="button" class="absolute right-2 top-[38px] text-gray-500" @click="toggleShowPassword">
                    <i :class="showPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
                </button> -->
                <p v-if="errorPassword" class="text-red-500 text-sm mt-1">{{ errorPassword }}</p>
            </div>

            <!-- Footer -->
            <div class="mt-6 flex justify-end space-x-2">
                <button type="button" @click="closeModal"
                    class="px-4 py-2 bg-gray-200 text-gray-700 rounded-lg hover:bg-gray-300">
                    Hủy
                </button>
                <button type="button" @click="validatePinCode"
                    class="px-4 py-2 bg-blue-500 text-white rounded-lg hover:bg-blue-600">
                    Tạo mã PIN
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
        isDeposit: {
            type: Boolean,
            required: false,
            default: true,
        },
    },
    data() {
        return {
            pinCode: "",
            password: "",
            errorPin: "",
            errorPassword: "",
            showPin: false,
            showPassword: false,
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
        toggleShowPassword() {
            this.showPassword = !this.showPassword;
        },
        triggerShake() {
            this.shake = true;
            setTimeout(() => (this.shake = false), 500);
        },
        closeModal() {
            this.pinCode = "";
            this.password = "";
            this.errorPin = "";
            this.errorPassword = "";
            this.shake = false;
            this.$emit("close");
        },
        validatePinCode() {
            this.errorPin = "";
            this.errorPassword = "";

            let valid = true;

            if (this.pinCode.length !== 8) {
                this.errorPin = "Mã PIN phải đủ 8 chữ số.";
                valid = false;
            }
            if (!this.password) {
                this.errorPassword = "Vui lòng nhập mật khẩu.";
                valid = false;
            }

            if (!valid) {
                this.triggerShake();
                return;
            } else {
                this.handleCreatePin({
                    pinCode: this.pinCode,
                    password: this.password,
                });
            }

            this.closeModal();
        },

        async handleCreatePin({ pinCode, password }) {
            console.log("Creating PIN with:", pinCode, password);

            // Call API to create PIN
            const res = await this.createPinCode(this.accountId, pinCode, password);
            console.log("Response from create pin code API:", res);

            if (res.payload) {
                this.openCreatePinCodeModal = false; // Close the modal

                this.showSuccess(
                    "Tạo mã PIN thành công!",
                    "Bạn đã tạo mã PIN thành công. Hãy sử dụng mã PIN này để thực hiện các giao dịch.",
                );

                console.log("This is deposit:", this.isDeposit);

                if (this.isDeposit) {
                    this.$router.push('/payment'); // Redirect to payment page
                } else {
                    window.location.reload(); // Reload the page
                }

            } else {
                // console.error("Error creating PIN code:", res);
                this.showError(
                    "Lỗi tạo mã PIN",
                    "Có lỗi xảy ra trong quá trình tạo mã PIN. Vui lòng kiểm tra lại MẬT KHẨU và thử lại.",
                );
                this.openCreatePinCodeModal = true;
            }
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
