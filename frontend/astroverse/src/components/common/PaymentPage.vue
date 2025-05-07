<template>
    <div class="min-h-screen bg-gray-50 flex flex-col items-center justify-center px-4 py-10">
        <div class="w-full max-w-lg bg-white rounded-xl shadow-lg p-8">
            <h2 class="text-2xl font-bold text-center mb-6 text-blue-600">Nạp tiền vào AstroVerse</h2>

            <!-- Form đơn hàng -->
            <form @submit.prevent class="space-y-4">
                <!-- User ID -->
                <div>
                    <label class="block text-sm font-medium text-gray-700">Mã người dùng</label>
                    <input v-model="form.accountId" disabled type="text" placeholder="VD: user_001"
                        class="mt-1 w-full border px-4 py-2 rounded-lg focus:ring-blue-500 focus:border-blue-500" />
                </div>

                <div>
                    <label class="block text-sm font-medium text-gray-700">Nạp tiền vào tài khoản:</label>
                    <input v-model="username" disabled type="text" placeholder="VD: user_001"
                        class="mt-1 w-full border px-4 py-2 rounded-lg focus:ring-blue-500 focus:border-blue-500" />
                </div>

                <!-- Amount -->
                <div>
                    <label class="block text-sm font-medium text-gray-700">Số tiền (VNĐ)</label>
                    <p class="text-xs text-gray-400 mt-1 ml-1">
                        * Tối thiểu 10.000 VND
                    </p>
                    <input v-model="form.amount" required type="text" placeholder="VD: 50.000"
                        class="mt-1 w-full border px-4 py-2 rounded-lg focus:ring-blue-500 focus:border-blue-500"
                        @input="onAmountInput" @blur="onAmountBlur" />
                </div>

                <div v-if="errorMessage" class="text-red-500 text-sm mt-2">
                    {{ errorMessage }}
                </div>

                <!-- Description -->
                <div>
                    <label class="block text-sm font-medium text-gray-700">Nội dung thanh toán</label>
                    <input v-model="form.description" required type="text" placeholder="VD: Thanh toán gói Premium"
                        class="mt-1 w-full border px-4 py-2 rounded-lg focus:ring-blue-500 focus:border-blue-500" />
                </div>
            </form>

            <!-- Chọn phương thức thanh toán -->
            <div class="mt-8">
                <p class="text-center text-gray-500 mb-4 font-medium">Chọn phương thức thanh toán</p>
                <div class="space-y-4">
                    <!-- ZaloPay -->
                    <button @click="payWith('zalopay')"
                        class="w-full flex items-center gap-3 border border-gray-200 rounded-lg p-3 hover:bg-gray-50 transition">
                        <img src="https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcS9bbH091DkyUOKcAI3mEb4kvKvVwEtTEhyvw&s"
                            alt="ZaloPay" class="w-8 h-8" />
                        <span class="text-gray-800 font-medium">Thanh toán qua ZaloPay</span>
                    </button>

                    <!-- VNPay -->
                    <button @click="payWith('vnpay')"
                        class="w-full flex items-center gap-3 border border-gray-200 rounded-lg p-3 hover:bg-gray-50 transition">
                        <img src="https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTp1v7T287-ikP1m7dEUbs2n1SbbLEqkMd1ZA&s"
                            alt="VNPay" class="w-8 h-8" />
                        <span class="text-gray-800 font-medium">Thanh toán qua VNPay</span>
                    </button>
                </div>
            </div>
        </div>
    </div>
</template>

<script>
import { mapGetters } from 'vuex';
import { payment } from '../../services/transactionService'

export default {
    name: 'PaymentPage',
    data() {
        return {
            username: '',
            form: {
                accountId: '',
                accountWalletAddress: '',
                amount: '',
                description: 'Nap tien vao tai khoan',
            },
            errorMessage: '',

        }
    },
    computed: {
        ...mapGetters(['user'])
    },

    methods: {
        formatCurrency(value) {
            return new Intl.NumberFormat('vi-VN', {
                style: 'currency',
                currency: 'VND',
            }).format(value);
        },

        onAmountInput(event) {
            // Loại bỏ các ký tự không phải số
            const rawValue = event.target.value.replace(/\D/g, '');
            this.form.amount = rawValue;
        },

        onAmountBlur() {
            // Định dạng giá trị thành tiền tệ
            if (this.form.amount) {
                this.form.amount = this.formatCurrency(this.form.amount);
            }
        },

        async payWith(method) {

            const rawAmount = parseInt(this.form.amount.replace(/\D/g, ''), 10);

            if (!this.form.accountId || !this.form.amount || !this.form.description) {
                alert('Vui lòng điền đầy đủ thông tin trước khi thanh toán.')
                return
            }

            if (rawAmount < 10000) {
                this.errorMessage = 'Giá trị nạp tiền tối thiểu là 10.000 VND.'
                return
            }

            const data = {
                userId: this.form.accountId,
                accountWalletAddress: this.form.accountWalletAddress,
                amount: rawAmount,
                description: this.form.description,
                paymentMethod: method === 'zalopay' ? 'zalopay' : 'vnpay',
            };

            console.log('Data to send: ', data)
            const res = await payment(data);
            console.log("Response from transaction service: ", res);
            if (res && res.status === 201) {
                window.location.href = res.payload.url;
            } else {
                alert('Có lỗi xảy ra trong quá trình thanh toán. Vui lòng thử lại sau.')
            }
        }
    },
    watch: {
        form: {
            handler(newValue) {
                this.errorMessage = ''; // Reset error message when form changes
            },
            deep: true,
        },
    },
    mounted() {
        console.log("User ID is paymenting: ", this.user?.accountId)
        this.form.accountId = this.user?.accountId;
        this.form.accountWalletAddress = this.user?.walletAddress;
        this.username = this.user?.username;
    },
}
</script>
