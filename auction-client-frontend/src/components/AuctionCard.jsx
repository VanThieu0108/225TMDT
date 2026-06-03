import React from 'react';
import { useNavigate, useOutletContext } from 'react-router-dom';
import toast from 'react-hot-toast';

const AuctionCard = ({ item }) => {
  const navigate = useNavigate();
  const context = useOutletContext();
  const isLoggedIn = context?.isLoggedIn || false;
  const watchlistIds = context?.watchlistIds || [];
  const setWatchlistIds = context?.setWatchlistIds || (() => {});

  const isFavorited = watchlistIds.includes(item.id);

  // Tính toán thời gian còn lại từ endTime (ISO String từ Java)
  const formatTime = (endTime) => {
    const end = new Date(endTime);
    const now = new Date();
    const diff = end - now;
    if (diff <= 0) return "Đã kết thúc";

    const d = Math.floor(diff / (1000 * 60 * 60 * 24));
    const h = Math.floor((diff % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60));
    return `${d}d : ${h}h`;
  };

  const isUrgent = item.endTime && (new Date(item.endTime) - new Date()) < 86400000;

  const handleToggleFavorite = (e) => {
    e.stopPropagation();
    if (!isLoggedIn) {
      toast.error('Vui lòng đăng nhập!');
      navigate('/auth');
      return;
    }
    if (isFavorited) {
      setWatchlistIds(prev => prev.filter(id => id !== item.id));
      toast('Đã bỏ theo dõi', { icon: '💔' });
    } else {
      setWatchlistIds(prev => [...prev, item.id]);
      toast.success('Đã lưu!');
    }
  };

  return (
    <div className="auction-card" onClick={() => navigate(`/details/${item.id}`)} style={{ cursor: 'pointer' }}>
      <div className="auction-image-container">
        {/* URL ảnh: Nếu backend trả đường dẫn tương đối, hãy thêm domain ở đây */}
        <img src={item.image} alt={item.title} className="auction-img" />

        <button className={`auction-favorite-btn ${isFavorited ? 'favorited' : ''}`} onClick={handleToggleFavorite}>
          <svg viewBox="0 0 24 24"><path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"></path></svg>
        </button>

        <div className={`auction-timer-pill ${isUrgent ? 'urgent' : ''}`}>
          <span>{formatTime(item.endTime)}</span>
        </div>
      </div>

      <div className="auction-info">
        <div className="auction-seller-row">
          <img src={item.sellerAvatar} className="auction-seller-avatar" alt="seller" />
          <span>Bởi <strong>{item.sellerName}</strong></span>
        </div>
        <h4 className="auction-title">{item.title}</h4>
        <div className="auction-bid-row">
          <div>
            <div className="bid-label">ĐỊNH GIÁ HIỆN TẠI</div>
            <div className="bid-amount">${item.currentBid?.toLocaleString()}</div>
          </div>
          <span className="bid-count-badge">{item.bidsCount} lượt thầu</span>
        </div>
      </div>
    </div>
  );
};

export default AuctionCard;