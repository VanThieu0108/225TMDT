import React from 'react';
import { useNavigate } from 'react-router-dom';
import { INITIAL_AUCTIONS } from '../data/mockData';

const MyBidsPage = () => {
  const navigate = useNavigate();

  // Định danh của người dùng hiện tại (Giả lập là Khánh An hoặc Bạn)
  const currentUserNames = ["Khánh An", "Bạn (Me)"];

  // 1. Lọc ra các sản phẩm mà người dùng đã từng đặt thầu
  const biddedAuctions = INITIAL_AUCTIONS.filter(item =>
    item.bidsHistory.some(bh => currentUserNames.includes(bh.bidder))
  );

  // 2. Khởi tạo các biến thống kê
  let totalCommitted = 0;
  let leadingCount = 0;
  let outbidCount = 0;
  let wonCount = 0;

  // 3. Hàm format thời gian đếm ngược
  const formatTime = (seconds) => {
    const d = Math.floor(seconds / 86400);
    const h = Math.floor((seconds % 86400) / 3600);
    if (d === 0 && h === 0) return "Sắp kết thúc";
    return `${d}d : ${h}h`;
  };

  return (
    <div style={{ animation: 'fadeIn var(--transition-normal)' }}>
      <h2 className="section-title" style={{ marginBottom: '0.5rem' }}>Bảng Hoạt Động Người Mua (Bidders)</h2>
      <p className="section-subtitle">Xem chi tiết các phiên đấu giá bạn đã tham gia đặt thầu, trạng thái giá thầu, thông báo thắng cuộc.</p>

      {/* TÍNH TOÁN DỮ LIỆU ĐỂ HIỂN THỊ THỐNG KÊ */}
      <div style={{ display: 'none' }}>
        {biddedAuctions.forEach(item => {
          const userBids = item.bidsHistory.filter(bh => currentUserNames.includes(bh.bidder));
          const userMaxBid = Math.max(...userBids.map(b => b.amount));
          const isLeading = currentUserNames.includes(item.bidsHistory[0].bidder);

          totalCommitted += userMaxBid;

          if (item.status === "completed" || item.status === "shipped") {
            wonCount++;
          } else if (item.status === "pending_shipment") {
            wonCount++;
          } else if (isLeading) {
            leadingCount++;
          } else {
            outbidCount++;
          }
        })}
      </div>

      {/* ================= 1. BẢNG THỐNG KÊ (STATS STRIP) ================= */}
      <div className="dashboard-stats-strip" style={{ marginBottom: '2rem' }}>
        <div className="glass-card dashboard-stat-card">
          <div className="stat-header">
            <span className="stat-title">Tổng Giá Thầu Cam Kết</span>
            <div className="stat-icon">
              <svg viewBox="0 0 24 24" style={{ width: '16px', height: '16px', fill: 'none', stroke: 'currentColor', strokeWidth: '2px' }}><rect x="2" y="4" width="20" height="16" rx="2" ry="2"></rect><line x1="12" y1="4" x2="12" y2="20"></line></svg>
            </div>
          </div>
          <div className="stat-value">${totalCommitted.toLocaleString()}</div>
          <span className="stat-trend text-muted" style={{ fontSize: '0.7rem' }}>Số tiền tạm khoá bảo đảm thầu</span>
        </div>

        <div className="glass-card dashboard-stat-card">
          <div className="stat-header">
            <span className="stat-title">Phòng Đang Dẫn Đầu</span>
            <div className="stat-icon">
              <svg viewBox="0 0 24 24" style={{ width: '16px', height: '16px', fill: 'none', stroke: 'currentColor', strokeWidth: '2px' }}><circle cx="12" cy="12" r="10"></circle><polyline points="12 6 12 12 16 14"></polyline></svg>
            </div>
          </div>
          <div className="stat-value" style={{ color: 'var(--color-success)' }}>{leadingCount}</div>
          <span className="stat-trend trend-up">Trạng thái an toàn</span>
        </div>

        <div className="glass-card dashboard-stat-card">
          <div className="stat-header">
            <span className="stat-title">Phòng Bị Vượt Mặt (Outbid)</span>
            <div className="stat-icon accent">
              <svg viewBox="0 0 24 24" style={{ width: '16px', height: '16px', fill: 'none', stroke: 'currentColor', strokeWidth: '2px' }}><path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path><line x1="12" y1="9" x2="12" y2="13"></line><line x1="12" y1="17" x2="12.01" y2="17"></line></svg>
            </div>
          </div>
          <div className="stat-value" style={{ color: 'var(--color-danger)' }}>{outbidCount}</div>
          <span className="stat-trend trend-down">Cần nâng mức thầu</span>
        </div>

        <div className="glass-card dashboard-stat-card">
          <div className="stat-header">
            <span className="stat-title">Đã thắng / Sở hữu</span>
            <div className="stat-icon">
              <svg viewBox="0 0 24 24" style={{ width: '16px', height: '16px', fill: 'none', stroke: 'currentColor', strokeWidth: '2px' }}><polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"></polygon></svg>
            </div>
          </div>
          <div className="stat-value">{wonCount}</div>
          <span className="stat-trend trend-up">Giao dịch thành công</span>
        </div>
      </div>

      {/* ================= 2. BẢNG DANH SÁCH CHI TIẾT ================= */}
      <h3 className="section-title">Danh sách thầu bạn tham gia</h3>
      <div className="table-wrapper">
        <table className="modern-table">
          <thead>
            <tr>
              <th>Vật phẩm đấu giá</th>
              <th>Giá thầu của bạn</th>
              <th>Giá hiện tại lớn nhất</th>
              <th>Người dẫn đầu</th>
              <th>Thời gian còn lại</th>
              <th>Trạng thái</th>
              <th>Hành động</th>
            </tr>
          </thead>
          <tbody>
            {biddedAuctions.length === 0 ? (
              <tr>
                <td colSpan="7" style={{ textAlign: 'center', padding: '3rem', color: 'var(--text-muted)' }}>
                  Bạn chưa tham gia phiên đấu giá nào. Khám phá ngay!
                </td>
              </tr>
            ) : (
              biddedAuctions.map(item => {
                const userBids = item.bidsHistory.filter(bh => currentUserNames.includes(bh.bidder));
                const userMaxBid = Math.max(...userBids.map(b => b.amount));

                const isLeading = currentUserNames.includes(item.bidsHistory[0].bidder);
                const leadingBidder = item.bidsHistory[0].bidder;

                let statusString = "";
                let statusClass = "";
                let btnText = "Theo dõi";
                let btnClass = "btn-outline";

                if (item.status === "completed" || item.status === "shipped") {
                  statusString = "Đã sở hữu"; statusClass = "badge-success"; btnText = "Xem đơn";
                } else if (item.status === "pending_shipment") {
                  statusString = "Chờ ship hàng"; statusClass = "badge-warning"; btnText = "Chi tiết";
                } else if (isLeading) {
                  statusString = "Đang dẫn đầu"; statusClass = "badge-success";
                } else {
                  statusString = "Bị vượt mặt"; statusClass = "badge-danger";
                  btnText = "Tăng giá thầu"; btnClass = "btn-primary";
                }

                return (
                  <tr key={item.id}>
                    <td>
                      <div className="table-product-cell">
                        <img src={item.images[0]} className="table-product-img" alt="product" />
                        <div>
                          <div className="table-product-title" style={{ fontWeight: 600, color: 'var(--text-main)' }}>{item.title}</div>
                          <div className="table-product-cat" style={{ fontSize: '0.75rem', color: 'var(--text-light)' }}>{item.artist} | {item.condition}</div>
                        </div>
                      </div>
                    </td>
                    <td style={{ fontWeight: 600 }}>${userMaxBid.toLocaleString()}</td>
                    <td style={{ fontWeight: 700, color: 'var(--color-primary)' }}>${item.currentBid.toLocaleString()}</td>
                    <td style={{ fontWeight: 500 }}>{isLeading ? "Bạn" : leadingBidder}</td>
                    <td style={{ fontFamily: 'var(--font-display)' }}>{formatTime(item.timerSeconds)}</td>
                    <td><span className={`badge ${statusClass}`}>{statusString}</span></td>
                    <td>
                      <button
                        className={`btn ${btnClass} btn-sm`}
                        onClick={() => navigate(`/details/${item.id}`)}
                      >
                        {btnText}
                      </button>
                    </td>
                  </tr>
                );
              })
            )}
          </tbody>
        </table>
      </div>

    </div>
  );
};

export default MyBidsPage;