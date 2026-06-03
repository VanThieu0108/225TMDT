import React, { useState, useEffect } from 'react';
import AuctionCard from '../components/AuctionCard';
import AuctionService from '../services/AuctionService';

const ExplorePage = () => {
  // 1. Quản lý State cho các bộ lọc
  const [auctions, setAuctions] = useState([]);
  const [keyword, setKeyword] = useState('');
  const [selectedCats, setSelectedCats] = useState([]);
  const [loading, setLoading] = useState(true);

  // 2. Hàm gọi API
  const fetchAuctions = async () => {
    setLoading(true);
    try {
      // Gửi danh mục dưới dạng chuỗi (nếu Backend cần một danh mục) hoặc truyền mảng tùy cấu trúc API
      const catParam = selectedCats.length > 0 ? selectedCats[0] : null;
      const res = await AuctionService.searchAuctions(keyword, catParam);
      setAuctions(res.data.duLieu || []);
    } catch (err) {
      console.error("Lỗi khi tải dữ liệu:", err);
    } finally {
      setLoading(false);
    }
  };

  // Tự động tải lại khi filter thay đổi
  useEffect(() => {
    const delayDebounce = setTimeout(() => {
      fetchAuctions();
    }, 500);
    return () => clearTimeout(delayDebounce);
  }, [keyword, selectedCats]);

  // Hàm xử lý thay đổi checkbox
  const handleCategoryChange = (catId) => {
    if (selectedCats.includes(catId)) {
      setSelectedCats(selectedCats.filter(id => id !== catId));
    } else {
      setSelectedCats([catId]); // Giả sử API chỉ nhận 1 danh mục tại 1 thời điểm
    }
  };

  return (
    <div style={{ animation: 'fadeIn var(--transition-normal)' }}>
      <h2 className="section-title">Khám Phá Phòng Đấu Giá</h2>

      <div className="explore-layout">
        {/* SIDEBAR BỘ LỌC */}
        <aside className="glass-card filter-sidebar" style={{ padding: '1.25rem' }}>
          <div className="filter-section">
            <div className="filter-title">Từ khóa</div>
            <input
              type="text"
              placeholder="Tên sản phẩm..."
              className="form-control"
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
            />
          </div>

          <div className="filter-section">
            <div className="filter-title">Danh mục</div>
            {[
              { id: 'Đồng hồ xa xỉ', label: 'Đồng hồ xa xỉ' },
              { id: 'Giày Sneaker', label: 'Giày Sneaker' },
              { id: 'Mỹ thuật số', label: 'Mỹ thuật số' },
              { id: 'Đồ sưu tầm', label: 'Đồ sưu tầm' },
              { id: 'Siêu xe thể thao', label: 'Siêu xe thể thao' }
            ].map(cat => (
              <label className="checkbox-item" key={cat.id}>
                <input
                  type="checkbox"
                  checked={selectedCats.includes(cat.id)}
                  onChange={() => handleCategoryChange(cat.id)}
                />
                {cat.label}
              </label>
            ))}
          </div>
        </aside>

        {/* KẾT QUẢ */}
        <div className="explore-results-column">
          <div className="auction-grid">
            {loading ? (
              <p>Đang tải...</p>
            ) : auctions.length > 0 ? (
              auctions.map(item => <AuctionCard key={item.id} item={item} />)
            ) : (
              <div className="glass-card" style={{ gridColumn: '1 / -1', textAlign: 'center', padding: '4rem' }}>
                <h3>Không tìm thấy kết quả</h3>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default ExplorePage;