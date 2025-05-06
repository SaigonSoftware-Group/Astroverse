import { useNotification } from 'naive-ui';

export default function useNotificationHandler() {
    const notification = useNotification();

    const showSuccess = (title, content, meta = 'Chúc bạn đọc vui vẻ!') => {
        notification.success({
            title: title || 'Thành công!',
            content: content || 'Thao tác đã được thực hiện thành công.',
            meta,
            duration: 4000,
            style: {},
        });
    };

    const showError = (title, content, meta = 'Xin lỗi vì sự bất tiện này.') => {
        notification.error({
            title: title || 'Đã xảy ra lỗi!',
            content: content || 'Vui lòng thử lại.',
            meta,
            duration: 4000,
            style: {},
        });
    };

    return {
        showSuccess,
        showError,
    };
}