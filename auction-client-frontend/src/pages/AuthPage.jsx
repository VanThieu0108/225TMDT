import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import AuthService from '../services/AuthService';

const AuthPage = ({ setIsLoggedIn }) => {
  const navigate = useNavigate();
  const [isLoginMode, setIsLoginMode] = useState(true);

  // State chung cho Đăng nhập và Đăng ký
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');

  // State thêm cho Đăng ký
  const [username, setUsername] = useState('');
  const [phone, setPhone] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');

  const [loading, setLoading] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      if (isLoginMode) {
        // GỌI API ĐĂNG NHẬP
        const response = await AuthService.login(email, password);

        // Lưu thông tin người dùng vào localStorage
        const userData = response.data.duLieu;
        localStorage.setItem('userData', JSON.stringify(userData));

        toast.success(response.data.thongBao || 'Đăng nhập thành công!');
        setIsLoggedIn(true);
        navigate('/'); // Quay về trang chủ
      } else {
        // KIỂM TRA BẰNG TAY TRƯỚC KHI GỌI API ĐĂNG KÝ
        if (password !== confirmPassword) {
            toast.error("Mật khẩu xác nhận không khớp!");
            setLoading(false);
            return;
        }

        if (password.length < 6) {
            toast.error("Mật khẩu phải có ít nhất 6 ký tự!");
            setLoading(false);
            return;
        }

        // GỌI API ĐĂNG KÝ
        const response = await AuthService.register(username, email, phone, password, confirmPassword);
        toast.success(response.data.thongBao || 'Đăng ký thành công! Vui lòng đăng nhập.');

        // Reset form và chuyển về tab đăng nhập
        setPassword('');
        setConfirmPassword('');
        setIsLoginMode(true);
      }
    } catch (error) {
       console.error("Lỗi xác thực:", error);

       // Hiển thị thông báo lỗi từ backend (Validation lỗi DTO, lỗi DB, v.v)
       const errorMsg = error.response?.data?.thongBao || error.response?.data?.message || 'Có lỗi xảy ra, vui lòng kiểm tra lại thông tin!';
       toast.error(errorMsg);
    } finally {
       setLoading(false);
    }
  };

  // Hàm hỗ trợ chuyển đổi tab và reset form
  const handleTabChange = (isLogin) => {
      setIsLoginMode(isLogin);
      // Reset lỗi và dữ liệu khi chuyển tab
      setPassword('');
      if (isLogin) {
          setConfirmPassword('');
          setPhone('');
          setUsername('');
      }
  };

  return (
    <div style={{ display: 'flex', minHeight: '100vh', alignItems: 'center', justifyContent: 'center', background: 'var(--bg-base)', padding: '2rem' }}>

      <div className="modal-content" style={{ maxWidth: '420px', padding: '2.5rem', width: '100%', transform: 'scale(1)', margin: '0 auto' }}>

        <div className="modal-header" style={{ marginBottom: '1.5rem', display: 'flex', justifyContent: 'center' }}>
          <h3 style={{ fontFamily: 'var(--font-display)', fontWeight: 800, fontSize: '1.75rem', letterSpacing: '-0.02em', color: 'var(--text-main)' }}>
            Veloce<span style={{ color: 'var(--color-primary)' }}>Auctions</span>
          </h3>
        </div>

        {/* CÁC TAB CHUYỂN ĐỔI */}
        <div className="details-tabs" style={{ marginBottom: '2rem', display: 'flex', justifyContent: 'center' }}>
          <span
            className={`details-tab-item ${isLoginMode ? 'active' : ''}`}
            onClick={() => handleTabChange(true)}
            style={{ padding: '0.5rem 1.5rem', textAlign: 'center', cursor: 'pointer' }}
          >
            Đăng nhập
          </span>
          <span
            className={`details-tab-item ${!isLoginMode ? 'active' : ''}`}
            onClick={() => handleTabChange(false)}
            style={{ padding: '0.5rem 1.5rem', textAlign: 'center', cursor: 'pointer' }}
          >
            Đăng ký
          </span>
        </div>

        {/* FORM ĐĂNG NHẬP / ĐĂNG KÝ */}
        <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>

          {/* HIỂN THỊ KHI ĐĂNG KÝ: Họ tên & Số điện thoại */}
          {!isLoginMode && (
            <>
              <div className="form-group" style={{ marginBottom: '0.25rem' }}>
                <label style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-medium)', display: 'block', marginBottom: '0.5rem' }}>Họ và tên</label>
                <input
                  type="text"
                  className="form-control"
                  placeholder="Nguyễn Văn A"
                  required
                  style={{ height: '42px' }}
                  value={username}
                  onChange={(e) => setUsername(e.target.value)}
                />
              </div>

              <div className="form-group" style={{ marginBottom: '0.25rem' }}>
                <label style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-medium)', display: 'block', marginBottom: '0.5rem' }}>Số điện thoại</label>
                <input
                  type="tel"
                  className="form-control"
                  placeholder="0987654321"
                  required
                  style={{ height: '42px' }}
                  value={phone}
                  onChange={(e) => setPhone(e.target.value)}
                />
              </div>
            </>
          )}

          {/* DÙNG CHUNG: Email */}
          <div className="form-group" style={{ marginBottom: '0.25rem' }}>
            <label style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-medium)', display: 'block', marginBottom: '0.5rem' }}>Địa chỉ Email</label>
            <input
                type="email"
                className="form-control"
                placeholder="user@veloce.io"
                required
                style={{ height: '42px' }}
                value={email}
                onChange={(e) => setEmail(e.target.value)}
            />
          </div>

          {/* DÙNG CHUNG: Mật khẩu */}
          <div className="form-group" style={{ marginBottom: '0.25rem' }}>
            <label style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-medium)', display: 'block', marginBottom: '0.5rem' }}>Mật khẩu</label>
            <input
                type="password"
                className="form-control"
                placeholder="••••••••"
                required
                minLength={6}
                style={{ height: '42px' }}
                value={password}
                onChange={(e) => setPassword(e.target.value)}
            />
          </div>

          {/* HIỂN THỊ KHI ĐĂNG KÝ: Xác nhận mật khẩu */}
          {!isLoginMode && (
            <div className="form-group" style={{ marginBottom: '0.25rem' }}>
              <label style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-medium)', display: 'block', marginBottom: '0.5rem' }}>Xác nhận mật khẩu</label>
              <input
                  type="password"
                  className="form-control"
                  placeholder="••••••••"
                  required
                  minLength={6}
                  style={{ height: '42px' }}
                  value={confirmPassword}
                  onChange={(e) => setConfirmPassword(e.target.value)}
              />
            </div>
          )}

          <button type="submit" disabled={loading} className={isLoginMode ? "btn btn-primary" : "btn btn-accent"} style={{ width: '100%', height: '44px', fontWeight: 700, marginTop: '1rem' }}>
            {loading ? 'Đang xử lý...' : (isLoginMode ? 'Đăng Nhập' : 'Đăng Ký Tài Khoản')}
          </button>
        </form>

        {/* NÚT MẠNG XÃ HỘI */}
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', margin: '1.5rem 0', fontSize: '0.75rem', color: 'var(--text-light)' }}>
          <div style={{ flexGrow: 1, height: '1px', background: 'var(--border-card)' }}></div>
          <span>Hoặc tiếp tục với</span>
          <div style={{ flexGrow: 1, height: '1px', background: 'var(--border-card)' }}></div>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '0.75rem' }}>
          <button type="button" className="btn btn-outline social-auth-btn" style={{ height: '42px', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.5rem', fontWeight: 600 }}>
            <svg viewBox="0 0 24 24" style={{ width: '18px', height: '18px', fill: 'currentColor' }}>
              <path d="M12.24 10.285V14.4h6.887c-.648 2.41-2.519 4.114-5.136 4.114-3.513 0-6.36-2.847-6.36-6.36s2.847-6.36 6.36-6.36c1.63 0 3.117.618 4.256 1.63L21.2 4.417C18.847 2.19 15.688 1 12.24 1 5.922 1 1 5.922 1 12s4.922 11 11.24 11c5.96 0 10.87-4.11 11.51-9.59H12.24z"/>
            </svg>
            Google
          </button>
          <button type="button" className="btn btn-outline social-auth-btn" style={{ height: '42px', display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '0.5rem', fontWeight: 600 }}>
            <svg viewBox="0 0 24 24" style={{ width: '18px', height: '18px', fill: 'currentColor' }}>
              <path d="M18.71 19.5c-.83 1.24-1.71 2.45-3.05 2.47-1.34.03-1.77-.79-3.29-.79-1.53 0-2 .77-3.27.82-1.31.05-2.3-1.32-3.14-2.53C4.25 17 2.94 12.45 4.7 9.39c.87-1.52 2.43-2.48 4.12-2.51 1.28-.02 2.5.87 3.29.87.78 0 2.26-1.07 3.81-.91.65.03 2.47.26 3.64 1.98-.09.06-2.17 1.28-2.15 3.81.03 3.02 2.65 4.03 2.68 4.04-.03.07-.42 1.44-1.38 2.83M15.97 4.17c.66-.81 1.11-1.93.99-3.06-1 .04-2.1.67-2.82 1.5-.64.73-1.2 1.87-1.05 2.98 1.1.09 2.14-.56 2.88-1.42Z"/>
            </svg>
            Apple
          </button>
        </div>

      </div>
    </div>
  );
};

export default AuthPage;