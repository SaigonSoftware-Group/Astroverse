import { createTransferBill } from '../services/transactionService';
import useNotificationHandler from './useNotification';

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
                'bg-green-500 text-white z-1050': this.toast.type === 'success',
                'bg-red-500 text-white z-1050': this.toast.type === 'error'
            }
        }
    },

    methods: {

        showToast(message, type) {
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
                this.showToast({ message: 'Không đủ số dư để thanh toán', type: 'error' });
                console.log("balance is not enough!!!")
                return false;
            }

            objectToHandlePay.isPaying = true

            const paymentBillData = {
                fromAccountId: objectToHandlePay.fromAccountId,
                fromAccountWalletAddress: objectToHandlePay.fromAccountWalletAddress,
                toAccountId: objectToHandlePay.toAccountId,
                toAccountWalletAddress: objectToHandlePay.toAccountWalletAddress,
                verifyType: objectToHandlePay.verifyType,
                verifyString: objectToHandlePay.verifyString,
                amount: objectToHandlePay.chapterPrice,
                productId: objectToHandlePay.selectedChapter.chapterId, // Sử dụng chapterId từ selectedChapter
                productType: 1, // Transfer
                description: `Thanh toán chương ${objectToHandlePay.selectedChapter.chapterNumber} của truyện ${objectToHandlePay.novelTitle}`,
            };

            try {
                console.log("Payment bill data: ", paymentBillData)
                // call API transfer money
                const res = await createTransferBill(paymentBillData);
                if (res) {
                    // Update user balance and bought list
                    const newBalance = this.$store.getters.user?.balance - objectToHandlePay.chapterPrice;
                    this.$store.dispatch('updateUserBalance', newBalance);
                    if (!this.$store.getters.user?.boughtList.includes(objectToHandlePay.selectedChapter.chapterId)) {
                        await this.$store.getters.user?.boughtList.push(objectToHandlePay.selectedChapter.chapterId)
                    }
                    // console.log("Bought list: ", this.$store.getters.user?.boughtList)


                    this.showToast('Thanh toán thành công! Chương đã được mở khóa.', 'success');
                    // this.showSuccess('Thanh toán thành công! Chương đã được mở khóa.');

                    setTimeout(() => {
                        this.$router.push({
                            name: "ReadingPage",
                            params: {
                                novelTitle: objectToHandlePay.novelTitle,
                                chapterNumber: objectToHandlePay.selectedChapter.chapterNumber,
                                chapterId: objectToHandlePay.selectedChapter.chapterId,
                            },
                        });
                    }, 100);
                }
            } catch (error) {
                console.error("Error during payment: ", error)
                this.showToast('Đã xảy ra lỗi trong quá trình thanh toán.', 'error')
            } finally {
                objectToHandlePay.isPaying = false
                return true;
            }
        },

        async handlePremiumUpgrade(objectToHandlePay) {

            if (objectToHandlePay.isUpgrading) return

            console.log("Object to handle pay: ", objectToHandlePay)

            if (objectToHandlePay.userBalance < objectToHandlePay.selectedPlan.amount) {
                console.log("balance is not enough!!!")
                const errorMessage = 'Không đủ số dư để nâng cấp tài khoản.'
                return errorMessage
            }

            objectToHandlePay.isUpgrading = true

            const paymentBillData = {
                fromAccountId: objectToHandlePay.fromAccountId,
                fromAccountWalletAddress: objectToHandlePay.fromAccountWalletAddress,
                toAccountId: objectToHandlePay.toAccountId,
                toAccountWalletAddress: objectToHandlePay.toAccountWalletAddress,
                verifyType: objectToHandlePay.verifyType,
                verifyString: objectToHandlePay.verifyString,
                amount: objectToHandlePay.selectedPlan.amount,
                productId: 'PREMIUM-' + objectToHandlePay.username, // Sử dụng userName để tạo productId duy nhất
                productType: 1, // Upgrade
                description: `Nâng cấp tài khoản ${objectToHandlePay.username} lên Premium`,
            };

            try {
                console.log("Payment bill data: ", paymentBillData)
                // call API transfer money
                const res = await createTransferBill(paymentBillData);
                if (!this.$store.getters.user?.isPremium) {
                    this.$store.getters.user.isPremium = true
                }
                console.log("Premium state now is: ", this.$store.getters.user?.isPremium)

                if (res) {
                    this.showToast('Thanh toán thành công! Tài khoản đã được nâng cấp.', 'success');
                }
            } catch (error) {
                console.error("Error during payment: ", error)
                this.showToast('Đã xảy ra lỗi trong quá trình thanh toán.', 'error')
            } finally {
                objectToHandlePay.isUpgrading = false
            }
        }
    },
}