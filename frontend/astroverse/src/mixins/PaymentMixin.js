import { createTransferBill } from '../services/transactionService';

export default {
    data() {
        return {
            toast: {
                type: '', // success | error
                message: ''
            },
        }
    },

    computed: {
        toastClass() {
            return {
                'bg-green-500 text-white': this.toast.type === 'success',
                'bg-red-500 text-white': this.toast.type === 'error'
            }
        }
    },

    methods: {

        showToast(message, type = 'success') {
            this.toast.message = message
            this.toast.type = type

            setTimeout(() => {
                this.toast.message = ''
                this.toast.type = ''
            }, 3000)
        },

        async handlePay(objectToHandlePay) {

            if (objectToHandlePay.isPaying) return

            if (objectToHandlePay.userBalance < objectToHandlePay.chapterPrice) {
                this.showToast('Không đủ số dư để thanh toán.', 'error')
                return
            }

            objectToHandlePay.isPaying = true

            const paymentBillData = {
                fromAccountId: objectToHandlePay.fromAccountId,
                toAccountId: objectToHandlePay.toAccountId,
                amount: objectToHandlePay.chapterPrice,
                productId: objectToHandlePay.selectedChapter.chapterId, // Sử dụng chapterId từ selectedChapter
                productType: 1, // Transfer
                description: `Thanh toán chương ${objectToHandlePay.selectedChapter.chapterNumber} của truyện ${objectToHandlePay.novelTitle}`,
            };

            try {
                console.log("Payment bill data: ", paymentBillData)
                // call API transfer money
                const res = await createTransferBill(paymentBillData);
                if (!this.$store.getters.user?.boughtList.includes(objectToHandlePay.selectedChapter.chapterId)) {
                    await this.$store.getters.user?.boughtList.push(objectToHandlePay.selectedChapter.chapterId)
                }
                console.log("Bought list: ", this.$store.getters.user?.boughtList)

                if (res) {
                    this.showToast('Thanh toán thành công! Chương đã được mở khóa.', 'success');
                    setTimeout(() => {
                        this.$router.push({
                            name: "ReadingPage",
                            params: {
                                novelTitle: objectToHandlePay.novelTitle,
                                chapterNumber: objectToHandlePay.selectedChapter.chapterNumber,
                                chapterId: objectToHandlePay.selectedChapter.chapterId,
                            },
                        });
                    }, 1000);
                }
            } catch (error) {
                console.error("Error during payment: ", error)
                this.showToast('Đã xảy ra lỗi trong quá trình thanh toán.', 'error')
            } finally {
                objectToHandlePay.isPaying = false
            }
        },
    },
}