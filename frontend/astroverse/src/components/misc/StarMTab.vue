<template>
    <div class="">
        <!-- Current Star Balance Section -->
        <div class="bg-blue-50 p-4 rounded-lg shadow-md mb-6">
            <h3 class="text-lg font-semibold text-blue-700">Số sao hiện có</h3>
            <p class="text-2xl font-bold text-blue-800 flex items-center">
                {{ starBalance }}
                <i class="ml-2 fa-solid fa-meteor" style="color: #74c0fc"></i>
                <!-- Font Awesome Star Icon -->
            </p>
            <button @click="addMoreStars" class="mt-2 bg-blue-500 text-white px-4 py-2 rounded-lg hover:bg-blue-600">Nạp Thêm Sao</button>
        </div>
        <!-- Add More Star Modal-->
        <transition name="fade">
            <div v-if="showAddStarModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50" @click="closeModal">
                <div @click.stop class="bg-white p-6 rounded-lg shadow-lg max-w-sm w-full">
                    <h3 class="text-lg font-semibold mb-2">Nạp Thêm Sao</h3>
                    <!-- Divider -->
                    <div class="flex items-center w-2/5 mb-10">
                        <hr class="flex-grow border-gray-300" />
                        <hr class="flex-grow border-gray-300" />
                    </div>
                    
                    <!-- Display Conversion Rate -->
                    <p class="text-gray-600 mb-2">1 Sao = 100 VND</p>

                    <!-- Input for the Amount of Stars to Add -->
                    <input
                        v-model.number="starAmountToAdd"
                        type="number"
                        min="1"
                        placeholder="Enter amount"
                        class="w-full p-2 border border-gray-300 rounded-lg mb-4 focus:outline-none focus:ring-2 focus:ring-blue-500"
                    />

                    <!-- Display the calculated total amount in VND -->
                    <p class="text-sm text-gray-700 mb-4">
                        Total: <span class="font-semibold">{{ starAmountToAdd * 100 }} VND</span>
                    </p>
                    <!-- Divider -->
                    <div class="flex items-center w-full mb-2">
                        <hr class="flex-grow border-gray-300" />
                        <hr class="flex-grow border-gray-300" />
                    </div>
                    <!-- Payment Method Section -->
                    <div>
                        <h4 class="text-sm font-semibold text-gray-800 mb-2">Choose Payment Method:</h4>
                        <div class="grid grid-cols-3 gap-2 mb-4">
                            <button
                                class="p-2 rounded-lg flex flex-col items-center hover:bg-blue-300"
                                :class="selectedPaymentMethod === 'MoMo' ? 'bg-blue-300' : 'bg-gray-100'"
                                @click="selectPaymentMethod('MoMo')"
                            >
                                <img src="../../assets/logo/momo_icon_square_pinkbg_RGB.png" alt="MoMo" class="h-10 w-10 object-contain" />
                                <span class="text-xs text-gray-700 mt-1">MoMo</span>
                            </button>
                            <button
                                class="p-2 rounded-lg flex flex-col items-center hover:bg-blue-300"
                                :class="selectedPaymentMethod === 'ZaloPay' ? 'bg-blue-300' : 'bg-gray-100'"
                                @click="selectPaymentMethod('ZaloPay')"
                            >
                                <img src="../../assets/logo/zalopay.png" alt="ZaloPay" class="h-10 w-10 object-contain" />
                                <span class="text-xs text-gray-700 mt-1">ZaloPay</span>
                            </button>
                            <button
                                class="p-2 rounded-lg flex flex-col items-center hover:bg-blue-300"
                                :class="selectedPaymentMethod === 'VNPAY' ? 'bg-blue-300' : 'bg-gray-100'"
                                @click="selectPaymentMethod('VNPAY')"
                            >
                                <img src="../../assets/logo/VNPAY.png" alt="VNPAY" class="h-10 w-10 object-contain" />
                                <span class="text-xs text-gray-700 mt-1">VNPAY</span>
                            </button>
                            <!-- Add more payment methods as needed -->
                        </div>
                    </div>

                    <!-- Divider -->
                    <div class="flex items-center w-full mb-10">
                        <hr class="flex-grow border-gray-300" />
                        <hr class="flex-grow border-gray-300" />
                    </div>

                    <!-- Action Buttons -->
                    <div class="flex justify-end space-x-2 gap-2">
                        <button @click="closeModal" class="bg-gray-200 text-gray-700 px-4 py-2 rounded-lg hover:bg-gray-300">Hủy</button>
                        <button @click="addMoreStars" class="bg-blue-500 text-white px-8 py-2 rounded-lg hover:bg-blue-600">Xác Nhận</button>
                    </div>
                </div>
            </div>
        </transition>

        <!-- Transaction History Section -->
        <div class="bg-white p-4 rounded-lg shadow-md">
            <h3 class="text-lg font-semibold mb-4 text-gray-800">Lịch Sử Giao Dịch</h3>

            <!-- Transaction Table -->
            <div v-if="transactions.length > 0" class="overflow-auto">
                <table class="min-w-full bg-white border border-gray-200 rounded-lg shadow">
                    <thead>
                        <tr class="bg-gray-100">
                            <th class="py-2 px-4 border-b text-left text-gray-700 font-medium">Ngày</th>
                            <th class="py-2 px-4 border-b text-left text-gray-700 font-medium">Loại</th>
                            <th class="py-2 px-4 border-b text-left text-gray-700 font-medium">Sô lượng</th>
                            <th class="py-2 px-4 border-b text-left text-gray-700 font-medium">Chi tiết</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr v-for="(transaction, index) in transactions" :key="index" class="hover:bg-gray-50">
                            <td class="py-2 px-4 border-b text-gray-600">{{ transaction.date }}</td>
                            <td class="py-2 px-4 border-b text-gray-600">{{ transaction.type }}</td>
                            <td class="py-2 px-4 border-b text-gray-600">{{ transaction.amount }} Stars</td>
                            <td class="py-2 px-4 border-b text-gray-600">{{ transaction.description }}</td>
                        </tr>
                    </tbody>
                </table>
            </div>

            <!-- No Transactions Message -->
            <div v-else class="text-center text-gray-500">No transaction history available.</div>
        </div>
    </div>
</template>

<script>
export default {
    data() {
        return {
            starBalance: 0, // Current balance of stars
            transactions: [], // Array to hold the transaction history
            showAddStarModal: false, // Flag to control the visibility of the Add Star modal
            starAmountToAdd: 0, // Amount of stars to add
            selectedPaymentMethod: null, // Selected payment method
        };
    },
    methods: {
        selectPaymentMethod(method) {
            this.selectedPaymentMethod = method; // Set the selected method
        },
        closeModal() {
            this.showAddStarModal = false;
        },
        loadStarBalance() {
            // Simulated fetching of star balance (replace with actual API call if needed)
            this.starBalance = 1000; // Example balance
        },
        // Method to fetch the current star balance
        addMoreStars() {
            this.showAddStarModal = true;
            if (this.starAmountToAdd > 0) {
                this.starBalance += this.starAmountToAdd;
                // Log the addition in the transaction history
                this.transactions.push({
                    date: new Date().toISOString().split("T")[0],
                    type: "Addition",
                    amount: this.starAmountToAdd,
                    description: "Added more stars",
                });
                this.closeModal();
                this.starAmountToAdd = 0; // Reset the input field
            }
        },
        // Method to fetch transaction history
        loadTransactionHistory() {
            // Simulated fetching of transaction history (replace with actual API call if needed)
            this.transactions = [
                {
                    date: "2024-09-20",
                    type: "Purchase",
                    amount: -50,
                    description: 'Bought chapter 12 of "The Epic Tale"',
                },
                {
                    date: "2024-09-18",
                    type: "Reward",
                    amount: 100,
                    description: "Received as daily login reward",
                },
                {
                    date: "2024-09-15",
                    type: "Purchase",
                    amount: -30,
                    description: 'Bought chapter 5 of "Mystery of the Lost Island"',
                },
                {
                    date: "2024-09-15",
                    type: "Purchase",
                    amount: -30,
                    description: 'Bought chapter 5 of "Mystery of the Lost Island"',
                },
                {
                    date: "2024-09-15",
                    type: "Purchase",
                    amount: -30,
                    description: 'Bought chapter 5 of "Mystery of the Lost Island"',
                },
                {
                    date: "2024-09-15",
                    type: "Purchase",
                    amount: -30,
                    description: 'Bought chapter 5 of "Mystery of the Lost Island"',
                },
                // Add more transactions as needed
            ];
        },
    },
    mounted() {
        // Load the current star balance and transaction history when the component is mounted
        this.loadStarBalance();
        this.loadTransactionHistory();
    },
};
</script>

<style scoped>
/* Additional styles can be added here */
</style>
