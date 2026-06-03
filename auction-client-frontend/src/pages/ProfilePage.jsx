import React, { useState } from 'react';
import toast from 'react-hot-toast';

const ProfilePage = () => {
  // Trạng thái lưu trữ thông tin user
  const [profile, setProfile] = useState({
    name: 'Khánh An',
    email: 'khanhan.luxury@veloce.io',
    phone: '+84 901 234 567',
    address: 'Quận 1, TP. Hồ Chí Minh, Việt Nam',
    bio: 'Nhà sưu tầm đồng hồ và các tác phẩm nghệ thuật số cao cấp. Luôn tìm kiếm những giao dịch minh bạch và nhanh chóng.'
  });

  const handleChange = (e) => {
    setProfile({ ...profile, [e.target.name]: e.target.value });
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    // Giả lập lưu API
    toast.success('Hồ sơ của bạn đã được cập nhật thành công!');
  };

  return (
    <div style={{ animation: 'fadeIn var(--transition-normal)' }}>
      <h2 className="section-title" style={{ marginBottom: '0.5rem' }}>Hồ Sơ Cá Nhân</h2>
      <p className="section-subtitle" style={{ marginBottom: '2rem' }}>Quản lý thông tin liên hệ, địa chỉ giao vận và các thiết lập bảo mật tài khoản.</p>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 2fr', gap: '2rem', alignItems: 'start' }}>

        {/* ================= CỘT TRÁI: THẺ THÔNG TIN & THỐNG KÊ ================= */}
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>

          <div className="glass-card" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', textAlign: 'center', padding: '2rem 1.5rem' }}>
            <div style={{ position: 'relative', marginBottom: '1rem' }}>
              <img
                src="https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=150&q=80"
                alt="Profile"
                style={{ width: '100px', height: '100px', borderRadius: '50%', objectFit: 'cover', border: '3px solid var(--color-primary)' }}
              />
              <button
                className="btn btn-primary btn-sm"
                style={{ position: 'absolute', bottom: 0, right: '-10px', borderRadius: '50%', width: '32px', height: '32px', padding: 0, display: 'flex', alignItems: 'center', justifyContent: 'center' }}
                onClick={() => toast('Tính năng đổi Avatar đang phát triển!')}
              >
                <svg viewBox="0 0 24 24" style={{ width: '14px', height: '14px', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }}><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path><polyline points="17 8 12 3 7 8"></polyline><line x1="12" y1="3" x2="12" y2="15"></line></svg>
              </button>
            </div>
            <h3 style={{ marginBottom: '0.25rem' }}>{profile.name}</h3>
            <span className="badge badge-success" style={{ marginBottom: '1rem' }}>Nhà giao dịch VIP</span>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>Tham gia từ Tháng 8, 2024</p>
          </div>

          <div className="glass-card">
            <h4 style={{ marginBottom: '1rem', fontSize: '0.95rem' }}>Uy tín thành viên</h4>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.75rem', paddingBottom: '0.75rem', borderBottom: '1px solid var(--border-card)' }}>
              <span style={{ fontSize: '0.85rem', color: 'var(--text-medium)' }}>Điểm đánh giá</span>
              <span style={{ fontWeight: 700, color: 'var(--color-warning)' }}>4.9/5.0 ★</span>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.75rem', paddingBottom: '0.75rem', borderBottom: '1px solid var(--border-card)' }}>
              <span style={{ fontSize: '0.85rem', color: 'var(--text-medium)' }}>Giao dịch thành công</span>
              <span style={{ fontWeight: 700 }}>142 đơn</span>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between' }}>
              <span style={{ fontSize: '0.85rem', color: 'var(--text-medium)' }}>Hủy thầu/Vi phạm</span>
              <span style={{ fontWeight: 700, color: 'var(--color-success)' }}>0 lần</span>
            </div>
          </div>

        </div>

        {/* ================= CỘT PHẢI: FORM CHỈNH SỬA ================= */}
        <div className="glass-card" style={{ padding: '2rem' }}>
          <h3 style={{ marginBottom: '1.5rem' }}>Thông tin cơ bản</h3>

          <form onSubmit={handleSubmit}>
            <div className="form-grid-2">
              <div className="form-group">
                <label>Họ và Tên</label>
                <input
                  type="text"
                  name="name"
                  className="form-control"
                  value={profile.name}
                  onChange={handleChange}
                  required
                />
              </div>
              <div className="form-group">
                <label>Số điện thoại liên hệ</label>
                <input
                  type="tel"
                  name="phone"
                  className="form-control"
                  value={profile.phone}
                  onChange={handleChange}
                  required
                />
              </div>
            </div>

            <div className="form-group">
              <label>Địa chỉ Email (Tài khoản đăng nhập)</label>
              <input
                type="email"
                name="email"
                className="form-control"
                value={profile.email}
                disabled
                style={{ background: 'var(--bg-base)', color: 'var(--text-muted)' }}
              />
              <span style={{ fontSize: '0.75rem', color: 'var(--text-light)' }}>* Email không thể thay đổi sau khi đã định danh KYC.</span>
            </div>

            <div className="form-group">
              <label>Địa chỉ giao vận mặc định</label>
              <input
                type="text"
                name="address"
                className="form-control"
                value={profile.address}
                onChange={handleChange}
                required
              />
            </div>

            <div className="form-group">
              <label>Giới thiệu ngắn (Bio)</label>
              <textarea
                name="bio"
                className="form-control"
                value={profile.bio}
                onChange={handleChange}
                style={{ minHeight: '100px' }}
              ></textarea>
            </div>

            <div style={{ display: 'flex', justifyContent: 'flex-end', marginTop: '2rem' }}>
              <button type="submit" className="btn btn-primary" style={{ padding: '0 2rem' }}>Lưu Thay Đổi</button>
            </div>
          </form>
        </div>

      </div>
    </div>
  );
};

export default ProfilePage;