import React from 'react';
import { useNavigate } from 'react-router-dom';

const LandingPage = () => {
  const navigate = useNavigate();

  return (
    <div style={{ padding: '2rem 0', animation: 'fadeIn var(--transition-normal)' }}>

      {/* HERO SECTION */}
      <div className="hero-section">
        <div className="hero-content">
          <span className="hero-tagline">Sàn Đấu Giá Thế Hệ Mới</span>
          <h1 className="hero-title">
            Đấu giá & Sở hữu <br/>
            <span style={{ background: 'linear-gradient(135deg, var(--color-primary), var(--color-accent))', WebkitBackgroundClip: 'text', WebkitTextFillColor: 'transparent' }}>
              Sản phẩm Cao cấp
            </span> Dễ dàng
          </h1>
          <p className="hero-description">
            Nền tảng đấu giá trực tuyến minh bạch kết hợp thẩm mỹ StockX và Sotheby's. Nơi bạn vừa có thể đặt giá mua sản phẩm, vừa đăng bán tài sản cực kỳ bảo mật.
          </p>
          <div className="hero-buttons">
            <button className="btn btn-primary btn-lg" onClick={() => navigate('/explore')}>Khám Phá Ngay</button>
            <button className="btn btn-outline btn-lg" onClick={() => navigate('/auth')}>Bắt Đầu Bán</button>
          </div>
        </div>

        <div className="hero-art-display">
          <img src="https://images.unsplash.com/photo-1605721911519-3dfeb3be25e7?auto=format&fit=crop&w=800&q=80" alt="Fine Art Hero" className="hero-image" />
          <div className="hero-art-card">
            <div>
              <h4 style={{ fontSize: '0.95rem', marginBottom: '0.15rem' }}>"Ethereal Sunset" #401</h4>
              <p style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
                Đang đấu giá bởi <span style={{ fontWeight: 600, color: 'var(--color-primary)' }}>Sotheby's Digital</span>
              </p>
            </div>
            <div style={{ textAlign: 'right' }}>
              <p style={{ fontSize: '0.7rem', color: 'var(--text-muted)', textTransform: 'uppercase' }}>Giá hiện tại</p>
              <p style={{ fontFamily: 'var(--font-display)', fontWeight: 800, color: 'var(--color-accent)' }}>$12,400</p>
            </div>
          </div>
        </div>
      </div>

      {/* STATS BANNER */}
      <div className="stats-banner">
        <div className="stats-card-landing">
          <h3>1,842</h3>
          <p>Đấu giá đang mở</p>
        </div>
        <div className="stats-card-landing">
          <h3>45,190</h3>
          <p>Thành viên uy tín</p>
        </div>
        <div class="stats-card-landing">
          <h3>$24.8M</h3>
          <p>Giao dịch thành công</p>
        </div>
        <div className="stats-card-landing">
          <h3>99.8%</h3>
          <p>Mức độ tin cậy</p>
        </div>
      </div>

      {/* TESTIMONIALS */}
      <h3 className="section-title">Đánh giá từ cộng đồng</h3>
      <div className="testimonials-grid">
        <div className="testimonial-card">
          <div className="testimonial-quote">"Tôi đã săn lùng chiếc Audemars Piguet Royal Oak hàng tháng trời. Nhờ quy trình đặt cọc nghiêm ngặt của Veloce, tôi đã đấu giá thắng cực kỳ an tâm."</div>
          <div className="testimonial-author">
            <img src="https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=100&q=80" alt="User" className="testimonial-avatar" />
            <div>
              <div className="testimonial-author-name">Hoàng Bách</div>
              <div className="testimonial-author-title">Nhà sưu tầm đồng hồ cổ</div>
            </div>
          </div>
        </div>
        <div className="testimonial-card">
          <div className="testimonial-quote">"Là một nhà sáng tạo mỹ thuật số độc lập, cơ chế đăng bán và kiểm duyệt đấu giá thông minh ở đây giúp tác phẩm của tôi tiếp cận trực tiếp giới mộ điệu."</div>
          <div className="testimonial-author">
            <img src="https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=100&q=80" alt="User" className="testimonial-avatar" />
            <div>
              <div className="testimonial-author-name">Thảo My</div>
              <div className="testimonial-author-title">Nghệ sĩ Concept Art</div>
            </div>
          </div>
        </div>
        <div className="testimonial-card">
          <div className="testimonial-quote">"Sự linh hoạt hoạt động dưới cả vai trò người đặt giá lẫn người bán khiến ví dòng tiền của tôi luân chuyển cực nhanh. Nạp rút ví diễn ra gần như tức thì."</div>
          <div className="testimonial-author">
            <img src="https://images.unsplash.com/photo-1500648767791-00dcc994a43e?auto=format&fit=crop&w=100&q=80" alt="User" className="testimonial-avatar" />
            <div>
              <div className="testimonial-author-name">Minh Hoàng</div>
              <div className="testimonial-author-title">Nhà đấu giá Hypebeast</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default LandingPage;