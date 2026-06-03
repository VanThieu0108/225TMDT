import React, { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { INITIAL_AUCTIONS, INITIAL_SELLER_REVIEWS } from '../data/mockData';
import AuctionCard from '../components/AuctionCard';

const SellerProfilePage = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('products');

  // Lấy tên người bán từ state truyền qua (Ví dụ click từ trang QueuePage)
  // Nếu không có, mặc định hiển thị "Sotheby's Premium"
  const sellerName = location.state?.sellerName || "Sotheby's Premium";

  // Lọc các sản phẩm của người bán này
  const sellerProducts = INITIAL_AUCTIONS.filter(item => item.sellerName === sellerName);

  // Lấy danh sách đánh giá
  const sellerReviews = INITIAL_SELLER_REVIEWS;

  // Tự động lấy Avatar từ sản phẩm đầu tiên của họ, nếu không có thì dùng ảnh mặc định
  const sellerAvatar = sellerProducts.length > 0
    ? sellerProducts[0].sellerAvatar
    : "https://images.unsplash.com/photo-1472099645785-5658abf4ff4e?auto=format&fit=crop&w=150&q=80";

  return (
    <div style={{ animation: 'fadeIn var(--transition-normal)' }}>

      <button className="btn btn-outline btn-sm" onClick={() => navigate(-1)} style={{ marginBottom: '1.5rem' }}>
        &larr; Quay lại
      </button>

      {/* ================= 1. BANNER THÔNG TIN NGƯỜI BÁN ================= */}
      <div className="glass-card" style={{ padding: '2rem', marginBottom: '2rem', display: 'flex', gap: '2rem', alignItems: 'center', flexWrap: 'wrap' }}>
        <img
          src={sellerAvatar}
          alt={sellerName}
          style={{ width: '120px', height: '120px', borderRadius: '50%', objectFit: 'cover', border: '4px solid var(--color-primary-light)' }}
        />

        <div style={{ flexGrow: 1 }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', marginBottom: '0.5rem' }}>
            <h2 style={{ fontFamily: 'var(--font-display)', fontSize: '1.8rem', margin: 0 }}>{sellerName}</h2>
            <span className="badge badge-success">Cửa hàng Xác minh KYC</span>
          </div>

          <div style={{ display: 'flex', gap: '1.5rem', color: 'var(--text-medium)', fontSize: '0.9rem', marginBottom: '1rem', flexWrap: 'wrap' }}>
            <span style={{ display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
              <span style={{ color: 'var(--color-warning)' }}>★ 4.9</span> (182 đánh giá)
            </span>
            <span>Tham gia: Năm 2022</span>
            <span>Giao dịch thành công: 340+</span>
          </div>

          <p style={{ color: 'var(--text-muted)', lineHeight: 1.5, maxWidth: '800px', fontSize: '0.9rem' }}>
            Nhà phân phối ủy quyền chuyên cung cấp các bộ sưu tập đồng hồ xa xỉ, mỹ thuật số và tài sản giới hạn. Cam kết mọi sản phẩm đều qua kiểm định khắt khe chuẩn quốc tế Veloce Escrow.
          </p>
        </div>

        <div>
          <button className="btn btn-primary" style={{ padding: '0 2rem' }}>Theo Dõi</button>
        </div>
      </div>

      {/* ================= 2. TABS CHUYỂN ĐỔI NỘI DUNG ================= */}
      <div className="details-tabs" style={{ marginBottom: '1.5rem' }}>
        <span className={`details-tab-item ${activeTab === 'products' ? 'active' : ''}`} onClick={() => setActiveTab('products')}>
          Phòng Đang Live ({sellerProducts.length})
        </span>
        <span className={`details-tab-item ${activeTab === 'reviews' ? 'active' : ''}`} onClick={() => setActiveTab('reviews')}>
          Đánh giá từ khách hàng ({sellerReviews.length})
        </span>
      </div>

      {/* ================= 3. NỘI DUNG TAB ================= */}

      {/* TAB SẢN PHẨM */}
      {activeTab === 'products' && (
        <div className="auction-grid">
          {sellerProducts.length > 0 ? (
            sellerProducts.map(item => (
              <AuctionCard key={item.id} item={item} />
            ))
          ) : (
            <div className="glass-card" style={{ gridColumn: '1 / -1', padding: '3rem', textAlign: 'center', color: 'var(--text-muted)' }}>
              Cửa hàng này hiện chưa có sản phẩm nào đang đấu giá.
            </div>
          )}
        </div>
      )}

      {/* TAB ĐÁNH GIÁ */}
      {activeTab === 'reviews' && (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
          {sellerReviews.map(rev => (
            <div key={rev.id} className="glass-card" style={{ padding: '1.5rem' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
                <strong style={{ color: 'var(--text-main)', fontSize: '1.1rem' }}>{rev.customer}</strong>
                <span style={{ color: 'var(--color-warning)', letterSpacing: '2px' }}>
                  {'★'.repeat(rev.rating)}{'☆'.repeat(5 - rev.rating)}
                </span>
              </div>
              <p style={{ color: 'var(--text-medium)', lineHeight: 1.6 }}>"{rev.text}"</p>

              {rev.response && (
                <div style={{ marginTop: '1rem', background: 'var(--color-primary-light)', padding: '0.75rem 1rem', borderRadius: 'var(--radius-sm)', borderLeft: '3px solid var(--color-primary)', fontSize: '0.85rem' }}>
                  <strong style={{ color: 'var(--color-primary)' }}>Phản hồi từ {sellerName}:</strong> <br/> {rev.response}
                </div>
              )}
            </div>
          ))}
        </div>
      )}

    </div>
  );
};

export default SellerProfilePage;