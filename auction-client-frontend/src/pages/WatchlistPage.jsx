import React from 'react';
import { INITIAL_AUCTIONS } from '../data/mockData';
import AuctionCard from '../components/AuctionCard';
import { Heart } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

const WatchlistPage = () => {
  const navigate = useNavigate();

  // Lọc ra các sản phẩm đã được thả tim (trong file mockData, các sản phẩm này có cờ favorited = true)
  // Trong dự án thực tế, danh sách này sẽ được lấy từ API hoặc Global State.
  const favoritedItems = INITIAL_AUCTIONS.filter(item => item.favorited);

  return (
    <div>
      <h2 className="section-title" style={{ marginBottom: '0.5rem', display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
        <Heart size={28} color="var(--color-danger)" fill="var(--color-danger)" />
        Mục Theo Dõi (Watchlist)
      </h2>
      <p className="section-subtitle" style={{ marginBottom: '2.5rem' }}>
        Quản lý các vật phẩm bạn đang quan tâm. Hệ thống sẽ gửi thông báo khi có người trả giá cao hơn.
      </p>

      {favoritedItems.length > 0 ? (
        <div className="auction-grid">
          {favoritedItems.map(item => (
            <AuctionCard key={item.id} item={item} />
          ))}
        </div>
      ) : (
        <div className="glass-card" style={{ padding: '5rem 2rem', textAlign: 'center' }}>
          <div style={{
            width: '80px', height: '80px', borderRadius: '50%', background: 'var(--bg-base)',
            display: 'flex', alignItems: 'center', justifyContent: 'center', margin: '0 auto 1.5rem auto'
          }}>
            <Heart size={36} color="var(--text-light)" />
          </div>
          <h3 style={{ fontSize: '1.25rem', marginBottom: '0.5rem' }}>Chưa có vật phẩm nào</h3>
          <p style={{ color: 'var(--text-muted)', marginBottom: '1.5rem' }}>
            Bạn chưa thả tim bất kỳ tài sản đấu giá nào. Hãy dạo quanh phòng thầu và lưu lại những món đồ yêu thích nhé!
          </p>
          <button className="btn btn-primary" onClick={() => navigate('/explore')}>
            Khám phá ngay
          </button>
        </div>
      )}
    </div>
  );
};

export default WatchlistPage;