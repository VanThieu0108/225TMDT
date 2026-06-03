import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import AuctionService from '../services/AuctionService';

const QueuePage = () => {
  const navigate = useNavigate();
  const [queueAuctions, setQueueAuctions] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchQueue = async () => {
      try {
        const response = await AuctionService.getQueueAuctions();
        setQueueAuctions(response.data.duLieu || []);
      } catch (error) {
        console.error("Lỗi lấy dữ liệu hàng đợi:", error);
      } finally {
        setLoading(false);
      }
    };

    fetchQueue();
  }, []);

  // Hàm format thời gian (tạm sử dụng endTime từ DTO do query trả về thoiGianBatDau)
  const formatDateTime = (isoString) => {
    if (!isoString) return { date: 'Chưa có', time: '' };
    const date = new Date(isoString);
    return {
      date: date.toLocaleDateString('vi-VN'),
      time: date.toLocaleTimeString('vi-VN', { hour: '2-digit', minute: '2-digit' })
    };
  };

  return (
    <div style={{ animation: 'fadeIn var(--transition-normal)' }}>
      <h2 className="section-title" style={{ marginBottom: '0.5rem' }}>Hàng Đợi Đấu Giá Sắp Diễn Ra</h2>
      <p className="section-subtitle">Danh sách thứ tự và lịch trình các phiên đấu giá đã lên lịch cho phiên tiếp theo.</p>

      <div className="glass-card" style={{ padding: '1.25rem' }}>
        <div className="table-wrapper">
          <table className="modern-table">

            <thead>
              <tr>
                <th style={{ textAlign: 'center' }}>Vị trí</th>
                <th>Sản phẩm</th>
                <th>Người bán</th>
                <th>Thời gian bắt đầu</th>
                <th>Giá khởi điểm</th>
                <th>Trạng thái</th>
              </tr>
            </thead>

            <tbody>
              {loading ? (
                <tr>
                  <td colSpan="6" style={{ textAlign: 'center', padding: '2rem' }}>Đang tải dữ liệu...</td>
                </tr>
              ) : queueAuctions.length > 0 ? queueAuctions.map((item, index) => {
                const schedule = formatDateTime(item.endTime); // backend map thoiGianBatDau sang endTime
                return (
                  <tr key={item.id}>
                    {/* Vị trí (Xếp hạng) */}
                    <td style={{ fontFamily: 'var(--font-display)', fontWeight: 800, fontSize: '1.1rem', color: 'var(--color-accent)', textAlign: 'center' }}>
                      #{index + 1}
                    </td>

                    {/* Sản phẩm */}
                    <td>
                      <div className="table-product-cell">
                        {/* Hiển thị ảnh mặc định nếu backend không trả về image */}
                        <img src={item.image || "https://images.unsplash.com/photo-1584916201218-f4242ceb4809?w=100&q=80"} className="table-product-img" alt="product" />
                        <div>
                          <div className="table-product-title" style={{ fontWeight: 700 }}>{item.title}</div>
                          <div className="table-product-cat" style={{ fontSize: '0.75rem', color: 'var(--text-light)' }}>
                            {item.artist || 'Không rõ'} | {item.condition}
                          </div>
                        </div>
                      </div>
                    </td>

                    {/* Người bán */}
                    <td>
                      <span
                        className="queue-seller-lookup"
                        style={{ fontWeight: 600, color: 'var(--color-primary)', cursor: 'pointer', textDecoration: 'underline' }}
                        onClick={() => navigate('/seller-profile', { state: { sellerName: item.sellerName } })}
                      >
                        {item.sellerName}
                      </span>
                    </td>

                    {/* Lịch trình */}
                    <td style={{ fontFamily: 'var(--font-display)', fontWeight: 600, color: 'var(--text-medium)' }}>
                      {schedule.date}<br/>
                      <span style={{ color: 'var(--color-primary)', fontSize: '0.8rem' }}>{schedule.time}</span>
                    </td>

                    {/* Giá */}
                    <td style={{ fontWeight: 700, color: 'var(--color-primary)' }}>
                      ${item.startingPrice?.toLocaleString()}
                    </td>

                    {/* Trạng thái */}
                    <td>
                      <span className={`badge ${item.status === 'SapDienRa' ? 'badge-warning' : 'badge-secondary'}`}>
                        {item.status === 'SapDienRa' ? 'Phòng chờ (Upcoming)' : 'Chờ duyệt'}
                      </span>
                    </td>
                  </tr>
                );
              }) : (
                <tr>
                  <td colSpan="6" style={{ textAlign: 'center', color: 'var(--text-muted)', padding: '2rem' }}>
                    Không có sản phẩm nào trong hàng đợi đấu giá.
                  </td>
                </tr>
              )}
            </tbody>

          </table>
        </div>
      </div>
    </div>
  );
};

export default QueuePage;