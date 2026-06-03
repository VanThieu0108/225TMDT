import axios from 'axios';

const API_URL = 'http://localhost:8080/api/auctions';

// Khởi tạo một instance riêng biệt cho ứng dụng
const apiClient = axios.create({
    baseURL: API_URL,
    withCredentials: true, // QUAN TRỌNG: Gửi kèm Session Cookie để Backend nhận diện người dùng
    headers: {
        'Content-Type': 'application/json'
    }
});

// Thêm Interceptor để xử lý Response (ví dụ: tự động logout khi hết phiên session)
apiClient.interceptors.response.use(
    (response) => {
        return response;
    },
    (error) => {
        // Nếu server trả về lỗi 401 (Unauthorized) - có thể do chưa đăng nhập hoặc session hết hạn
        if (error.response && error.response.status === 401) {
            // Xoá thông tin user hiển thị
            localStorage.removeItem('userData');

            // Xử lý chuyển hướng nếu cần thiết
            if (window.location.pathname !== '/auth') {
                window.location.href = '/auth';
            }
        }
        return Promise.reject(error);
    }
);

const AuctionService = {
    getAllAuctions: () => {
        return apiClient.get('');
    },

    searchAuctions: (keyword, category) => {
        return apiClient.get('/search', {
            params: { tuKhoa: keyword, danhMuc: category }
        });
    },

    getQueueAuctions: () => {
        return apiClient.get('/queue');
    },

    createAuction: (auctionData) => {
        return apiClient.post('/create', auctionData);
    }
};

export default AuctionService;