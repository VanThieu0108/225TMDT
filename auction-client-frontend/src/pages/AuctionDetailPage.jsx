import React, { useState } from 'react';
import { useParams, useNavigate, useOutletContext } from 'react-router-dom';
import { INITIAL_AUCTIONS } from '../data/mockData';
import AuctionCard from '../components/AuctionCard';
import toast from 'react-hot-toast';

const AuctionDetailPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { isLoggedIn, watchlistIds, setWatchlistIds } = useOutletContext() || {};

  // Lấy dữ liệu sản phẩm dựa trên ID (Nếu không thấy thì lấy mặc định sp đầu tiên)
  const itemData = INITIAL_AUCTIONS.find(item => item.id === id) || INITIAL_AUCTIONS[0];

  // Các State xử lý tương tác giao diện
  const [activeTab, setActiveTab] = useState('desc');
  const [currentImage, setCurrentImage] = useState(itemData.images[0]);

  // State giả lập lịch sử thầu trực tiếp
  const [currentBid, setCurrentBid] = useState(itemData.currentBid);
  const [bidsHistory, setBidsHistory] = useState(itemData.bidsHistory || []);
  const [bidInput, setBidInput] = useState('');
  const [showBidModal, setShowBidModal] = useState(false);

  const isFavorited = watchlistIds?.includes(itemData.id);
  const isUrgent = itemData.timerSeconds < 86400;

  // Xử lý Thả tim
  const handleToggleFavorite = () => {
    if (!isLoggedIn) {
      toast.error('Vui lòng đăng nhập để lưu sản phẩm!');
      navigate('/auth');
      return;
    }
    if (isFavorited) {
      setWatchlistIds(prev => prev.filter(favId => favId !== itemData.id));
      toast('Đã bỏ theo dõi sản phẩm', { icon: '💔' });
    } else {
      setWatchlistIds(prev => [...prev, itemData.id]);
      toast.success('Đã thêm vào danh sách Theo dõi!');
    }
  };

  // Xử lý Đặt thầu
  const handleOpenBidModal = () => {
    if (!isLoggedIn) {
      toast.error('Vui lòng đăng nhập để tham gia đấu giá!');
      navigate('/auth');
      return;
    }
    const bidAmount = Number(bidInput);
    if (!bidAmount || bidAmount <= currentBid) {
      toast.error(`Vui lòng nhập mức giá lớn hơn $${currentBid.toLocaleString()}`);
      return;
    }
    setShowBidModal(true);
  };

  const handleConfirmBid = () => {
    const bidAmount = Number(bidInput);
    setCurrentBid(bidAmount); // Cập nhật giá cao nhất
    setBidsHistory([{ bidder: "Bạn (Me)", amount: bidAmount, time: "Vừa xong" }, ...bidsHistory]); // Thêm vào lịch sử
    setShowBidModal(false);
    setBidInput('');
    toast.success('Đặt thầu thành công! Bạn đang dẫn đầu.');
  };

  // Các sản phẩm gợi ý cùng danh mục
  const similarItems = INITIAL_AUCTIONS.filter(item => item.category === itemData.category && item.id !== itemData.id).slice(0, 3);

  return (
    <div style={{ animation: 'fadeIn var(--transition-normal)' }}>

      <button className="btn btn-outline btn-sm" onClick={() => navigate(-1)} style={{ marginBottom: '1.5rem' }}>
        &larr; Quay lại
      </button>

      <div className="details-grid">
        {/* ================= 1. BỘ SƯU TẬP ẢNH (GALLERY) ================= */}
        <div className="details-gallery">
          <div className="gallery-main-view">
            <img src={currentImage} alt={itemData.title} className="gallery-main-img" />
            <div className={`auction-timer-pill ${isUrgent ? 'urgent' : ''}`} style={{ bottom: '1.5rem', left: '1.5rem', fontSize: '0.85rem' }}>
              <svg viewBox="0 0 24 24"><circle cx="12" cy="12" r="10"></circle><polyline points="12 6 12 12 16 14"></polyline></svg>
              <span>Sắp kết thúc</span>
            </div>
          </div>
          <div className="gallery-thumbs-strip">
            {itemData.images.map((img, idx) => (
              <img
                key={idx}
                src={img}
                alt="Thumbnail"
                className={`gallery-thumb-img ${currentImage === img ? 'active' : ''}`}
                onClick={() => setCurrentImage(img)}
              />
            ))}
          </div>
        </div>

        {/* ================= 2. THÔNG TIN & FORM ĐẶT GIÁ ================= */}
        <div className="glass-card details-meta-card">
          <span className="details-category-tag">{itemData.category.replace('-', ' ')}</span>
          <h2 className="details-title">{itemData.title}</h2>

          {/* Thông tin Seller */}
          <div className="details-seller-box">
            <img src={itemData.sellerAvatar} alt="Seller" className="details-seller-avatar" />
            <div>
              <div className="details-seller-name">{itemData.sellerName}</div>
              <div className="details-seller-rating">
                <svg viewBox="0 0 24 24" style={{ width: '14px', fill: 'var(--color-warning)' }}><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon></svg>
                <span>{itemData.sellerRating}</span> | <span style={{ color: 'var(--color-success)', fontWeight: 600 }}>Đã xác minh</span>
              </div>
            </div>
            <button className="btn btn-outline btn-sm" style={{ marginLeft: 'auto' }}>Nhắn tin</button>
          </div>

          {/* Hộp Đặt Giá (Bidding Card) */}
          <div className="details-bidding-card">
            <div className="bidding-timer-row">
              <span style={{ fontWeight: 600, fontSize: '0.85rem', color: 'var(--text-muted)', textTransform: 'uppercase' }}>Thời gian còn lại</span>
              <span className="countdown-timer-large">11h:20m:45s</span>
            </div>

            <div className="bidding-amounts-row">
              <div className="bidding-amt-box" style={{ borderRight: '1px solid var(--border-card)', paddingRight: '1rem' }}>
                <span className="bidding-amt-label">Giá khởi điểm</span>
                <span className="bidding-amt-val">${itemData.startingPrice.toLocaleString()}</span>
              </div>
              <div className="bidding-amt-box" style={{ paddingLeft: '0.5rem' }}>
                <span className="bidding-amt-label">GIÁ HIỆN TẠI CAO NHẤT</span>
                <span className="bidding-amt-val highlight">${currentBid.toLocaleString()}</span>
              </div>
            </div>

            {/* Form nhập giá */}
            <div style={{ marginBottom: '1rem' }}>
              <span className="bidding-amt-label" style={{ display: 'block', marginBottom: '0.5rem' }}>ĐẶT GIÁ CỦA BẠN</span>
              <div className="bid-input-container">
                <div className="bid-number-input-wrapper">
                  <span className="bid-currency-symbol">$</span>
                  <input
                    type="number"
                    className="bid-number-input"
                    value={bidInput}
                    onChange={(e) => setBidInput(e.target.value)}
                    placeholder={(currentBid + 50).toString()}
                  />
                </div>
                <button className="btn btn-accent" onClick={handleOpenBidModal} style={{ padding: '0 1.5rem' }}>ĐẶT GIÁ NGAY</button>
              </div>
              <p style={{ fontSize: '0.75rem', color: 'var(--text-light)', marginTop: '0.45rem' }}>
                * Đặt tối thiểu bằng <span style={{ fontWeight: 700, color: 'var(--text-muted)' }}>${(currentBid + 50).toLocaleString()}</span>. Tiền sẽ tạm khoá ký quỹ.
              </p>
            </div>

            <button className="btn btn-outline" style={{ width: '100%', borderColor: isFavorited ? 'var(--color-danger)' : '', color: isFavorited ? 'var(--color-danger)' : '' }} onClick={handleToggleFavorite}>
              <svg viewBox="0 0 24 24" style={{ width: '16px', height: '16px', fill: isFavorited ? 'var(--color-danger)' : 'none', stroke: 'currentColor', strokeWidth: '2.5px' }}>
                <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path>
              </svg>
              <span>{isFavorited ? 'Đã lưu vào danh sách Theo dõi' : 'Thêm vào danh sách theo dõi'}</span>
            </button>
          </div>

          {/* Lịch sử thầu (Realtime) */}
          <div className="bidding-history-box">
            <div className="bidding-history-header">Lịch sử đặt giá Live ({bidsHistory.length} lượt)</div>
            <div className="bidding-history-list">
              {bidsHistory.map((bid, idx) => (
                <div key={idx} style={{ display: 'flex', justifyContent: 'space-between', padding: '0.75rem 0', borderBottom: idx !== bidsHistory.length - 1 ? '1px solid var(--border-card)' : 'none', fontSize: '0.85rem' }}>
                  <div>
                    <span style={{ fontWeight: 600, color: bid.bidder === 'Bạn (Me)' ? 'var(--color-primary)' : 'var(--text-main)' }}>{bid.bidder}</span>
                    <span style={{ color: 'var(--text-light)', marginLeft: '0.5rem' }}>{bid.time}</span>
                  </div>
                  <span style={{ fontWeight: 700 }}>${bid.amount.toLocaleString()}</span>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>

      {/* ================= 3. THÔNG TIN CHI TIẾT (TABS) ================= */}
      <div className="glass-card" style={{ marginBottom: '3.5rem' }}>
        <div className="details-tabs">
          <span className={`details-tab-item ${activeTab === 'desc' ? 'active' : ''}`} onClick={() => setActiveTab('desc')}>Thông tin chung</span>
          <span className={`details-tab-item ${activeTab === 'specs' ? 'active' : ''}`} onClick={() => setActiveTab('specs')}>Thông số chi tiết</span>
          <span className={`details-tab-item ${activeTab === 'shipping' ? 'active' : ''}`} onClick={() => setActiveTab('shipping')}>Vận chuyển & Ký quỹ</span>
        </div>

        <div className="details-tab-content active" style={{ padding: '1.5rem' }}>
          {activeTab === 'desc' && <p>{itemData.description}</p>}

          {activeTab === 'specs' && (
            <table className="spec-table" style={{ width: '100%', textAlign: 'left', borderCollapse: 'collapse' }}>
              <tbody>
                <tr><td className="spec-label" style={{ padding: '0.75rem', borderBottom: '1px solid var(--border-card)', fontWeight: 600, color: 'var(--text-muted)' }}>Hãng sản xuất/Nghệ sĩ</td><td className="spec-val" style={{ padding: '0.75rem', borderBottom: '1px solid var(--border-card)', fontWeight: 600 }}>{itemData.artist}</td></tr>
                <tr><td className="spec-label" style={{ padding: '0.75rem', borderBottom: '1px solid var(--border-card)', fontWeight: 600, color: 'var(--text-muted)' }}>Năm phát hành</td><td className="spec-val" style={{ padding: '0.75rem', borderBottom: '1px solid var(--border-card)', fontWeight: 600 }}>{itemData.year}</td></tr>
                <tr><td className="spec-label" style={{ padding: '0.75rem', fontWeight: 600, color: 'var(--text-muted)' }}>Tình trạng vật lý</td><td className="spec-val" style={{ padding: '0.75rem', fontWeight: 600 }}>{itemData.condition}</td></tr>
              </tbody>
            </table>
          )}

          {activeTab === 'shipping' && (
            <div>
              <p style={{ marginBottom: '0.75rem' }}>Để đảm bảo tính trung thực, mọi giao dịch đấu giá tại Veloce Auctions áp dụng chính sách <strong>Ký quỹ 2 lớp (Escrow Security Guarantee)</strong>:</p>
              <ul style={{ paddingLeft: '1.25rem', display: 'flex', flexDirection: 'column', gap: '0.35rem' }}>
                <li>Khi đặt giá thành công, số dư tương ứng giá trị thầu sẽ tạm giữ đóng băng.</li>
                <li>Khi đấu giá đóng phòng, người bán có 48 giờ để đóng gói chuyển phát hàng cho đơn vị vận chuyển chuyên ngành.</li>
                <li>Người mua được kiểm tra hàng trong vòng 24 giờ sau khi giao tới, hệ thống mới giải phóng ký quỹ.</li>
              </ul>
            </div>
          )}
        </div>
      </div>

      {/* ================= 4. SẢN PHẨM TƯƠNG TỰ ================= */}
      <h3 className="section-title">Phòng đấu giá tương tự</h3>
      <div className="auction-grid">
        {similarItems.length > 0 ? similarItems.map(item => (
          <AuctionCard key={item.id} item={item} />
        )) : (
          <p style={{ color: 'var(--text-muted)' }}>Không có phòng đấu giá nào tương tự hiện tại.</p>
        )}
      </div>

      {/* ================= 5. MODAL XÁC NHẬN ĐẶT THẦU ================= */}
      <div className={`modal-overlay ${showBidModal ? 'active' : ''}`} style={{ display: showBidModal ? 'flex' : 'none' }}>
        <div className="modal-content">
          <div className="modal-header">
            <h3>Xác nhận đặt giá thầu ký quỹ</h3>
            <button className="modal-close" onClick={() => setShowBidModal(false)}>&times;</button>
          </div>
          <div style={{ marginBottom: '1.5rem' }}>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)', lineHeight: 1.5, marginBottom: '1rem' }}>
              Bạn đang thực hiện đặt thầu với mức giá <strong style={{ color: 'var(--color-primary)', fontSize: '1.2rem' }}>${Number(bidInput).toLocaleString()}</strong> cho vật phẩm <em>{itemData.title}</em>.
            </p>
            <div className="glass-card" style={{ background: 'var(--bg-base)', fontSize: '0.8rem', padding: '1rem' }}>
              <strong>Quy tắc cam kết:</strong> Khi đặt giá, số dư tương ứng sẽ bị tạm khoá đóng băng. Nếu có người khác đặt giá cao hơn, tiền sẽ được hoàn trả về số dư khả dụng ngay lập tức.
            </div>
          </div>
          <div style={{ display: 'flex', gap: '0.75rem', justifyContent: 'flex-end' }}>
            <button className="btn btn-outline" onClick={() => setShowBidModal(false)}>Hủy</button>
            <button className="btn btn-primary" onClick={handleConfirmBid}>Tôi đồng ý & Đặt giá</button>
          </div>
        </div>
      </div>

    </div>
  );
};

export default AuctionDetailPage;