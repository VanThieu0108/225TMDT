import axios from 'axios';

const API_URL = 'http://localhost:8080/api/xacthuc/quantri';

// Cấu hình axios với withCredentials để gửi kèm Session Cookie
const apiClient = axios.create({
    baseURL: API_URL,
    withCredentials: true,
    headers: {
        'Content-Type': 'application/json'
    }
});

const AuthService = {
    // Đăng ký
    register: (hoTen, email, soDienThoai, matKhau, xacNhanMatKhau) => {
        return apiClient.post('/dangky', {
            hoTen: hoTen,
            email: email,
            soDienThoai: soDienThoai,
            matKhau: matKhau,
            xacNhanMatKhau: xacNhanMatKhau
        });
    },

    // Đăng nhập
    login: (email, matKhau) => {
        return apiClient.post('/dangnhap', {
            email: email,
            matKhau: matKhau
        });
    },

    // Đăng xuất
    logout: () => {
        return apiClient.post('/dangxuat');
    }
};

export default AuthService;