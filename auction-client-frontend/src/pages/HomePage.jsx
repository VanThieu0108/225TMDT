import React, { useState, useEffect } from 'react';
import { useNavigate, useOutletContext } from 'react-router-dom';
import AuctionCard from '../components/AuctionCard';
import AuctionService from '../services/AuctionService';

const HomePage = () => {
  const navigate = useNavigate();
  const { isLoggedIn } = useOutletContext() || {};

  const [auctions, setAuctions] = useState([]);

  useEffect(() => {
    AuctionService.getAllAuctions()
      .then(res => {
        // Giả sử API trả về cấu trúc có trường duLieu
        setAuctions(res.data.duLieu || []);
      })
      .catch(err => console.error("Lỗi lấy dữ liệu:", err));
  }, []);

  // Lọc dữ liệu từ API thay vì mockData
  const liveAuctions = auctions.filter(item => item.status === 'DangDienRa');
  const endingSoon = auctions.filter(item => item.status === 'SapDienRa');

  return (
    <div style={{ animation: 'fadeIn var(--transition-normal)' }}>

      {/* 1. HERO SECTION */}
      <div className="hero-section">
        <div className="hero-content">
          <span className="hero-tagline">Sàn Đấu Giá Thế Hệ Mới</span>
          <h1 className="hero-title">Đấu giá & Sở hữu <br/><span>Sản phẩm Cao cấp</span> Dễ dàng</h1>
          <p className="hero-description">
            Nền tảng đấu giá trực tuyến minh bạch kết hợp thẩm mỹ StockX và Sotheby's.
          </p>
          <div className="hero-buttons">
            <button className="btn btn-primary btn-lg" onClick={() => navigate('/explore')}>Khám Phá Ngay</button>
            <button className="btn btn-outline btn-lg" onClick={() => { isLoggedIn ? navigate('/create') : navigate('/auth') }}>Bắt Đầu Bán</button>
          </div>
        </div>
        <div className="hero-art-display">
          <img src="https://images.unsplash.com/photo-1605721911519-3dfeb3be25e7?auto=format&fit=crop&w=800&q=80" alt="Hero" className="hero-image" />
        </div>
      </div>

      {/* 2. PHIÊN ĐẤU GIÁ LIVE */}
      <div className="section-title">
        <span>Phiên đấu giá Live đang diễn ra</span>
        <button className="btn btn-outline btn-sm" onClick={() => navigate('/explore')}>Xem tất cả</button>
      </div>
      <div className="auction-grid" style={{ marginBottom: '3rem' }}>
        {liveAuctions.slice(0, 3).map(item => (
          <AuctionCard key={item.id} item={item} />
        ))}
      </div>

      {/* 3. ĐẤU GIÁ SẮP KẾT THÚC */}
      <h3 className="section-title">Đấu giá Sắp Kết Thúc</h3>
      <div className="auction-grid" style={{ marginBottom: '4rem' }}>
        {endingSoon.slice(0, 3).map(item => (
          <AuctionCard key={item.id} item={item} />
        ))}
      </div>

      {/* 4. CÁC PHẦN KHÁC (Stats, Testimonials giữ nguyên như code cũ của bạn) */}
      <div className="stats-banner">
        <div className="stats-card-landing"><h3>1,842</h3><p>Đấu giá đang mở</p></div>
        <div className="stats-card-landing"><h3>45,190</h3><p>Thành viên uy tín</p></div>
        <div className="stats-card-landing"><h3>$24.8M</h3><p>Giao dịch thành công</p></div>
      </div>
    </div>
  );
};

export default HomePage;