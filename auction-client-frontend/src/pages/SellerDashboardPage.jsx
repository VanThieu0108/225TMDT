import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { INITIAL_AUCTIONS, INITIAL_SELLER_ORDERS, INITIAL_SELLER_REVIEWS, INITIAL_SELLER_DISPUTES, INITIAL_LEDGER, INITIAL_NOTIFICATIONS } from '../data/mockData';
import toast from 'react-hot-toast';

const SellerDashboardPage = () => {
  const navigate = useNavigate();
  const [activeTab, setActiveTab] = useState('overview');

  // States Dữ liệu
  const [products, setProducts] = useState(INITIAL_AUCTIONS.filter(a => a.sellerName === "Khánh An" || a.sellerName === "Sotheby's Premium"));
  const [orders, setOrders] = useState(INITIAL_SELLER_ORDERS);
  const [reviews, setReviews] = useState(INITIAL_SELLER_REVIEWS);
  const [disputes, setDisputes] = useState(INITIAL_SELLER_DISPUTES);

  // States Filter & Sub-tabs
  const [orderFilter, setOrderFilter] = useState('all');
  const [disputeSubTab, setDisputeSubTab] = useState('active'); // 'active' or 'escrow'
  const [analyticsFilter, setAnalyticsFilter] = useState('daily');

  // Modals
  const [showOrderModal, setShowOrderModal] = useState(null);
  const [showDisputeModal, setShowDisputeModal] = useState(null);
  const [showReviewModal, setShowReviewModal] = useState(null);
  const [replyText, setReplyText] = useState('');

  // 1. HÀM XỬ LÝ: Admin Simulator
  const handleAdminAction = (id, status) => {
    setProducts(prev => prev.map(p => p.id === id ? { ...p, status } : p));
    toast.success(`Đã chuyển trạng thái sản phẩm sang: ${status}`);
  };

  // 2. HÀM XỬ LÝ: Đơn hàng (Ship & Hoàn tất)
  const handleShipOrder = (orderId) => {
    setOrders(prev => prev.map(o => o.id === orderId ? { ...o, status: "Shipping" } : o));
    setShowOrderModal(null);
    toast.success("Đã xác nhận bàn giao cho hãng vận chuyển!");
  };

  // 3. HÀM XỬ LÝ: Giải quyết tranh chấp
  const handleResolveDispute = (dispId) => {
    if (window.confirm("Bạn có đồng ý hoàn trả 100% thầu ký quỹ cho người mua để đóng tranh chấp?")) {
      setDisputes(prev => prev.map(d => d.id === dispId ? { ...d, status: "Resolved Disputes" } : d));
      setShowDisputeModal(null);
      toast.success("Đã hoàn thầu và hòa giải thành công.");
    }
  };

  // 4. HÀM XỬ LÝ: Phản hồi đánh giá
  const handleReplyReview = () => {
    if (!replyText.trim()) return;
    setReviews(prev => prev.map(r => r.id === showReviewModal ? { ...r, response: replyText } : r));
    setShowReviewModal(null);
    setReplyText('');
    toast.success("Đã gửi phản hồi đánh giá khách hàng.");
  };

  // ================= RENDER TABS =================

  const renderOverview = () => (
    <div className="seller-tab-content active" style={{ animation: 'fadeIn var(--transition-normal)' }}>
      <div className="dashboard-stats-strip">
        <div className="glass-card dashboard-stat-card">
          <div className="stat-header"><span className="stat-title">Tổng Doanh Thu</span></div>
          <div className="stat-value">$26,450</div>
          <div className="stat-trend trend-up">+$4,200 tháng này</div>
        </div>
        <div className="glass-card dashboard-stat-card">
          <div className="stat-header"><span className="stat-title">Doanh Thu Tháng</span></div>
          <div className="stat-value">$4,200</div>
          <div className="stat-trend trend-up">+14.2% so với tháng trước</div>
        </div>
        <div className="glass-card dashboard-stat-card">
          <div className="stat-header"><span className="stat-title">Đấu Giá Hoạt Động</span></div>
          <div className="stat-value">{products.filter(p => p.status === 'live' || p.status === 'Active Auction').length}</div>
          <div className="stat-trend text-muted">Đang mở phòng Live</div>
        </div>
        <div className="glass-card dashboard-stat-card">
          <div className="stat-header"><span className="stat-title">Sản Phẩm Đã Bán</span></div>
          <div className="stat-value">{orders.filter(o => o.status === 'Completed').length}</div>
          <div className="stat-trend trend-up">Tỷ lệ thành công 94%</div>
        </div>
      </div>

      <div className="dashboard-stats-strip" style={{ marginBottom: '2rem' }}>
        <div className="glass-card dashboard-stat-card">
          <div className="stat-header"><span className="stat-title">Đơn chờ xử lý (Pending)</span></div>
          <div className="stat-value">{orders.filter(o => o.status === 'Awaiting Shipment').length}</div>
        </div>
        <div className="glass-card dashboard-stat-card">
          <div className="stat-header"><span className="stat-title">Đánh giá trung bình</span></div>
          <div className="stat-value">4.9 ★</div>
        </div>
        <div className="glass-card dashboard-stat-card" style={{ gridColumn: 'span 2' }}>
          <div className="stat-header"><span className="stat-title">Tranh chấp Đang mở</span></div>
          <div className="stat-value" style={{ color: 'var(--color-danger)' }}>{disputes.filter(d => d.status === 'Open Disputes').length}</div>
        </div>
      </div>

      <div className="dashboard-grid">
        <div className="glass-card">
          <h3>Hoạt động gần đây (Recent Activities)</h3>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem', marginTop: '1rem' }}>
            {INITIAL_LEDGER.slice(0, 2).map((tx, i) => (
              <div key={i} style={{ padding: '0.75rem', borderBottom: '1px solid var(--border-card)' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.8rem', color: 'var(--text-medium)', fontWeight: 600 }}>
                  <span>💰 Dòng tiền</span><span>{tx.time}</span>
                </div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>{tx.desc} - <strong style={{ color: tx.type === 'deposit' ? 'var(--color-success)' : 'var(--text-main)' }}>${tx.amount.toLocaleString()}</strong></p>
              </div>
            ))}
            {INITIAL_NOTIFICATIONS.slice(0, 1).map((n, i) => (
              <div key={i} style={{ padding: '0.75rem', borderBottom: '1px solid var(--border-card)' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.8rem', color: 'var(--text-medium)', fontWeight: 600 }}>
                  <span>🔔 Thông báo</span><span>{n.time}</span>
                </div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>{n.title}: {n.msg}</p>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );

  const renderProducts = () => {
    const pendingItems = products.filter(a => ['Pending Approval', 'draft', 'Requires Revision'].includes(a.status));

    return (
      <div className="seller-tab-content active" style={{ animation: 'fadeIn var(--transition-normal)' }}>
        {/* Admin Simulator */}
        <div className="glass-card" style={{ marginBottom: '1.5rem', border: '1px dashed var(--color-primary)', background: 'var(--color-primary-light)' }}>
          <h4 style={{ color: 'var(--color-primary)', marginBottom: '0.5rem' }}>Bộ Mô Phỏng Phê Duyệt Của Admin</h4>
          <p style={{ fontSize: '0.8rem', color: 'var(--text-medium)', marginBottom: '1rem' }}>Sử dụng bộ này để mô phỏng Admin hệ thống duyệt các sản phẩm mới thêm.</p>
          <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
            {pendingItems.length === 0 ? <span style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Không có sản phẩm nào đang chờ duyệt.</span> :
              pendingItems.map(item => (
                <div key={item.id} style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', background: 'var(--bg-base)', padding: '0.5rem', borderRadius: 'var(--radius-sm)', border: '1px solid var(--border-card)' }}>
                  <span style={{ fontSize: '0.75rem', fontWeight: 700, maxWidth: '150px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>{item.title}</span>
                  <button className="btn btn-primary btn-sm" style={{ padding: '0.2rem 0.4rem', fontSize: '0.7rem' }} onClick={() => handleAdminAction(item.id, 'Active Auction')}>Duyệt</button>
                  <button className="btn btn-danger btn-sm" style={{ padding: '0.2rem 0.4rem', fontSize: '0.7rem' }} onClick={() => handleAdminAction(item.id, 'Rejected')}>Từ Chối</button>
                </div>
              ))
            }
          </div>
        </div>

        <div className="table-wrapper">
          <table className="modern-table">
            <thead>
              <tr><th>Sản phẩm</th><th>Khởi điểm</th><th>Giá cao nhất</th><th>Lượt thầu</th><th>Trạng thái</th><th>Hành động</th></tr>
            </thead>
            <tbody>
              {products.map(item => (
                <tr key={item.id}>
                  <td>
                    <div className="table-product-cell">
                      <img src={item.images[0]} className="table-product-img" alt="product" />
                      <div><div className="table-product-title">{item.title}</div><div className="table-product-cat">{item.condition}</div></div>
                    </div>
                  </td>
                  <td>${item.startingPrice.toLocaleString()}</td>
                  <td style={{ fontWeight: 700, color: 'var(--color-primary)' }}>${item.currentBid.toLocaleString()}</td>
                  <td>{item.bidCount}</td>
                  <td>
                    <span className={`badge ${['Active Auction', 'live'].includes(item.status) ? 'badge-success' : item.status === 'Pending Approval' ? 'badge-warning' : 'badge-primary'}`}>
                      {item.status}
                    </span>
                  </td>
                  <td><button className="btn btn-outline btn-sm" onClick={() => navigate('/create')}>Sửa</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    );
  };

  const renderOrders = () => {
    const filteredOrders = orders.filter(o => orderFilter === 'all' || o.status === orderFilter || (orderFilter === 'Paid' && o.paymentStatus === 'Paid'));
    return (
      <div className="seller-tab-content active" style={{ animation: 'fadeIn var(--transition-normal)' }}>
        <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem', flexWrap: 'wrap' }}>
          {['all', 'Awaiting Payment', 'Paid', 'Awaiting Shipment', 'Shipping', 'Completed', 'Cancelled'].map(f => (
            <button key={f} className={`btn btn-outline btn-sm ${orderFilter === f ? 'active' : ''}`} onClick={() => setOrderFilter(f)}>
              {f === 'all' ? 'Tất cả' : f}
            </button>
          ))}
        </div>
        <div className="table-wrapper">
          <table className="modern-table">
            <thead><tr><th>Mã đơn</th><th>Khách hàng</th><th>Sản phẩm bàn giao</th><th>Tổng giá trị thầu</th><th>Trạng thái</th><th>Hành động</th></tr></thead>
            <tbody>
              {filteredOrders.map(order => (
                <tr key={order.id}>
                  <td style={{ fontWeight: 700, color: 'var(--color-primary)' }}>{order.id}</td>
                  <td>{order.customer}</td>
                  <td>{order.product}</td>
                  <td style={{ fontWeight: 700 }}>${order.total.toLocaleString()}</td>
                  <td><span className={`badge ${order.status === 'Completed' ? 'badge-success' : order.status === 'Shipping' ? 'badge-accent' : order.status === 'Awaiting Shipment' ? 'badge-warning' : 'badge-danger'}`}>{order.status}</span></td>
                  <td>
                    <div style={{ display: 'flex', gap: '0.5rem' }}>
                      {order.status === 'Awaiting Shipment' && <button className="btn btn-accent btn-sm" onClick={() => handleShipOrder(order.id)}>Ship hàng</button>}
                      <button className="btn btn-outline btn-sm" onClick={() => setShowOrderModal(order)}>Chi tiết</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    );
  };

  const renderReviews = () => (
    <div className="seller-tab-content active" style={{ animation: 'fadeIn var(--transition-normal)' }}>
      <div className="dashboard-grid" style={{ marginBottom: '1.5rem' }}>
        <div className="glass-card" style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
          <h3>Thống kê lượt đánh giá</h3>
          <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
            <h1 style={{ fontSize: '3rem', color: 'var(--color-warning)' }}>4.9</h1>
            <div>
              <div style={{ color: 'var(--color-warning)', fontSize: '1.1rem' }}>★★★★★</div>
              <p style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>Dựa trên 182 đánh giá</p>
            </div>
          </div>
        </div>
        <div className="glass-card" style={{ display: 'flex', flexDirection: 'column', justifyContent: 'center', gap: '1rem' }}>
          <h3>Phân tích sắc thái (Sentiment)</h3>
          <div>
            <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.8rem', fontWeight: 600 }}><span>Tích cực</span><span style={{ color: 'var(--color-success)' }}>94%</span></div>
            <div style={{ height: '8px', background: 'var(--bg-base)', borderRadius: '4px', overflow: 'hidden', marginTop: '0.25rem' }}><div style={{ width: '94%', height: '100%', background: 'var(--color-success)' }}></div></div>
          </div>
        </div>
      </div>

      <div className="activity-feed-list">
        {reviews.map(rev => (
          <div key={rev.id} className="activity-feed-item glass-card" style={{ flexDirection: 'column', gap: '0.5rem' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
              <strong style={{ color: 'var(--text-main)' }}>{rev.customer}</strong>
              <span style={{ color: 'var(--color-warning)' }}>{'★'.repeat(rev.rating)}{'☆'.repeat(5 - rev.rating)}</span>
            </div>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-medium)' }}>"{rev.text}"</p>
            {rev.response ? (
              <div style={{ background: 'var(--color-primary-light)', padding: '0.5rem', borderRadius: 'var(--radius-sm)', borderLeft: '3px solid var(--color-primary)', fontSize: '0.8rem', marginTop: '0.5rem' }}>
                <strong>Nhà bán trả lời:</strong> "{rev.response}"
              </div>
            ) : (
              <button className="btn btn-outline btn-sm" style={{ alignSelf: 'flex-end', marginTop: '0.25rem' }} onClick={() => setShowReviewModal(rev.id)}>Phản hồi</button>
            )}
          </div>
        ))}
      </div>
    </div>
  );

  const renderDisputes = () => (
    <div className="seller-tab-content active" style={{ animation: 'fadeIn var(--transition-normal)' }}>
      <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem' }}>
        <button className={`btn btn-outline btn-sm ${disputeSubTab === 'active' ? 'active' : ''}`} onClick={() => setDisputeSubTab('active')}>Tranh Chấp Ký Quỹ</button>
        <button className={`btn btn-outline btn-sm ${disputeSubTab === 'escrow' ? 'active' : ''}`} onClick={() => setDisputeSubTab('escrow')}>Dòng Tiền Đóng Băng (Escrow)</button>
      </div>

      <div className="table-wrapper">
        <table className="modern-table">
          <thead>
            {disputeSubTab === 'active' ? (
              <tr><th>Mã tranh chấp</th><th>Đơn hàng</th><th>Khách hàng</th><th>Lý do</th><th>Trạng thái</th><th>Hành động</th></tr>
            ) : (
              <tr><th>Mã Escrow</th><th>Vật phẩm đấu giá</th><th>Khách đặt thầu</th><th>Tiền ký quỹ</th><th>Trạng thái giải tỏa</th></tr>
            )}
          </thead>
          <tbody>
            {disputeSubTab === 'active' ? disputes.map(disp => (
              <tr key={disp.id}>
                <td style={{ fontWeight: 700, color: 'var(--color-primary)' }}>{disp.id}</td>
                <td>{disp.orderId}</td>
                <td>{disp.customer}</td>
                <td>{disp.reason}</td>
                <td><span className={`badge ${disp.status === 'Open Disputes' ? 'badge-warning' : 'badge-success'}`}>{disp.status}</span></td>
                <td>
                  <div style={{ display: 'flex', gap: '0.25rem' }}>
                    <button className="btn btn-outline btn-sm" onClick={() => setShowDisputeModal(disp)}>Chi tiết</button>
                    {disp.status === 'Open Disputes' && <button className="btn btn-primary btn-sm" onClick={() => handleResolveDispute(disp.id)}>Hoàn tiền</button>}
                  </div>
                </td>
              </tr>
            )) : orders.filter(o => ['Awaiting Shipment', 'Shipping', 'Awaiting Payment'].includes(o.status)).map((o, i) => (
              <tr key={i}>
                <td style={{ fontWeight: 700 }}>ESC-{9000 + i}</td>
                <td style={{ fontWeight: 600 }}>{o.product}</td>
                <td>{o.customer}</td>
                <td style={{ fontWeight: 700, color: 'var(--color-primary)' }}>${o.total.toLocaleString()}</td>
                <td><span className={`badge ${o.status === 'Awaiting Shipment' ? 'badge-warning' : 'badge-accent'}`}>{o.status} (Khóa)</span></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );

  const renderAnalytics = () => {
    // Fake data logic for SVG Chart
    const labels = analyticsFilter === 'daily' ? ["T2", "T3", "T4", "T5", "T6", "T7", "CN"] : ["T1-T2", "T3-T4", "T5-T6", "T7-T8", "T9-T10", "T11-T12"];
    const pts = analyticsFilter === 'daily' ? [10, 40, 25, 80, 60, 100, 85] : [20, 30, 25, 45, 40, 60];
    const maxPt = Math.max(...pts);
    const stepX = 500 / (pts.length - 1);
    const svgPoints = pts.map((val, i) => ({ x: i * stepX, y: 130 - (val / maxPt) * 100 }));
    let pathD = `M ${svgPoints[0].x} ${svgPoints[0].y}`;
    for(let i=1; i<svgPoints.length; i++) {
      const prev = svgPoints[i-1], curr = svgPoints[i];
      pathD += ` C ${prev.x + stepX/2} ${prev.y}, ${curr.x - stepX/2} ${curr.y}, ${curr.x} ${curr.y}`;
    }

    return (
      <div className="seller-tab-content active" style={{ animation: 'fadeIn var(--transition-normal)' }}>
        <div className="glass-card" style={{ marginBottom: '1.5rem' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem', flexWrap: 'wrap', gap: '1rem' }}>
            <h3>Phân Tích Dòng Tiền & Hiệu Suất</h3>
            <div style={{ display: 'flex', gap: '0.5rem' }}>
              <button className={`btn btn-outline btn-sm ${analyticsFilter === 'daily' ? 'active' : ''}`} onClick={() => setAnalyticsFilter('daily')}>Hàng Ngày</button>
              <button className={`btn btn-outline btn-sm ${analyticsFilter === 'monthly' ? 'active' : ''}`} onClick={() => setAnalyticsFilter('monthly')}>Hàng Tháng</button>
            </div>
          </div>

          <div className="glass-card" style={{ background: 'var(--bg-base)', padding: '1.5rem', marginBottom: '1.5rem' }}>
            <h4 style={{ fontSize: '0.9rem', color: 'var(--text-muted)', textTransform: 'uppercase', marginBottom: '1rem' }}>Biểu đồ doanh thu</h4>
            <div style={{ position: 'relative', width: '100%', height: '200px' }}>
              <svg viewBox="0 0 500 150" width="100%" height="100%" style={{ overflow: 'visible' }}>
                <line x1="0" y1="30" x2="500" y2="30" stroke="var(--border-card)" strokeDasharray="4 4" />
                <line x1="0" y1="80" x2="500" y2="80" stroke="var(--border-card)" strokeDasharray="4 4" />
                <line x1="0" y1="130" x2="500" y2="130" stroke="var(--border-card)" strokeDasharray="4 4" />
                <path d={pathD} fill="none" stroke="var(--color-primary)" strokeWidth="4" strokeLinecap="round" style={{ filter: 'drop-shadow(0px 4px 6px rgba(15, 82, 186, 0.4))' }} />
                {svgPoints.map((pt, i) => <circle key={i} cx={pt.x} cy={pt.y} r="5" fill="var(--color-primary)" />)}
              </svg>
            </div>
            <div style={{ display: 'flex', justifyContent: 'space-between', marginTop: '0.5rem', fontSize: '0.75rem', color: 'var(--text-light)' }}>
              {labels.map(lbl => <span key={lbl}>{lbl}</span>)}
            </div>
          </div>
        </div>
      </div>
    );
  };

  return (
    <div style={{ animation: 'fadeIn var(--transition-normal)' }}>
      <div className="section-title">
        <span>Seller Dashboard | Kênh Người Bán</span>
        <button className="btn btn-accent btn-sm" onClick={() => navigate('/create')}>Tạo đấu giá mới</button>
      </div>
      <p className="section-subtitle">Giám sát đơn hàng ký quỹ bảo đảm thầu, phản hồi khách hàng và phân tích dữ liệu bán hàng.</p>

      {/* TABS NAVIGATION */}
      <div className="details-tabs" style={{ marginBottom: '2rem', overflowX: 'auto', whiteSpace: 'nowrap' }}>
        {[
          { id: 'overview', label: 'Doanh Thu & Phân Tích' },
          { id: 'products', label: 'Sản Phẩm Đấu Giá' },
          { id: 'orders', label: 'Quản Lý Đơn Hàng' },
          { id: 'reviews', label: 'Đánh Giá & Phản Hồi' },
          { id: 'disputes', label: 'Tranh Chấp Ký Quỹ' },
          { id: 'analytics', label: 'Báo Cáo Phân Tích Sâu' },
        ].map(tab => (
          <span
            key={tab.id}
            className={`details-tab-item ${activeTab === tab.id ? 'active' : ''}`}
            onClick={() => setActiveTab(tab.id)}
          >
            {tab.label}
          </span>
        ))}
      </div>

      {/* TAB CONTENTS */}
      {activeTab === 'overview' && renderOverview()}
      {activeTab === 'products' && renderProducts()}
      {activeTab === 'orders' && renderOrders()}
      {activeTab === 'reviews' && renderReviews()}
      {activeTab === 'disputes' && renderDisputes()}
      {activeTab === 'analytics' && renderAnalytics()}

      {/* ================= MODALS ================= */}

      {/* 1. Modal Chi Tiết Đơn Hàng */}
      {showOrderModal && (
        <div className="modal-overlay active">
          <div className="modal-content" style={{ maxWidth: '600px' }}>
            <div className="modal-header">
              <h3>Chi tiết Đơn hàng <span style={{ fontFamily: 'var(--font-display)', fontWeight: 800, color: 'var(--color-primary)' }}>{showOrderModal.id}</span></h3>
              <button className="modal-close" onClick={() => setShowOrderModal(null)}>&times;</button>
            </div>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem', marginBottom: '1.5rem' }}>
              <div className="glass-card" style={{ padding: '1rem', background: 'var(--bg-base)', border: '1px solid var(--border-card)' }}>
                <h4 style={{ fontSize: '0.85rem', color: 'var(--text-muted)', textTransform: 'uppercase', marginBottom: '0.5rem' }}>Thông tin Người mua</h4>
                <p style={{ fontWeight: 700, marginBottom: '0.25rem' }}>{showOrderModal.customer}</p>
                <p style={{ fontSize: '0.8rem', color: 'var(--text-medium)' }}>+84 901 234 567</p>
              </div>
              <div className="glass-card" style={{ padding: '1rem', background: 'var(--bg-base)', border: '1px solid var(--border-card)' }}>
                <h4 style={{ fontSize: '0.85rem', color: 'var(--text-muted)', textTransform: 'uppercase', marginBottom: '0.5rem' }}>Thông tin Sản phẩm</h4>
                <p style={{ fontWeight: 700, marginBottom: '0.25rem' }}>{showOrderModal.product}</p>
                <p style={{ fontWeight: 800, color: 'var(--color-primary)' }}>Tổng thầu: ${showOrderModal.total.toLocaleString()}</p>
              </div>
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.5rem' }}>
              <button className="btn btn-outline" onClick={() => setShowOrderModal(null)}>Đóng</button>
              {showOrderModal.status === 'Awaiting Shipment' && <button className="btn btn-accent" onClick={() => handleShipOrder(showOrderModal.id)}>Ship Hàng Ngay</button>}
            </div>
          </div>
        </div>
      )}

      {/* 2. Modal Phản Hồi Review */}
      {showReviewModal && (
        <div className="modal-overlay active">
          <div className="modal-content">
            <div className="modal-header">
              <h3>Phản hồi đánh giá khách hàng</h3>
              <button className="modal-close" onClick={() => setShowReviewModal(null)}>&times;</button>
            </div>
            <div className="form-group">
              <textarea className="form-control" placeholder="Cảm ơn quý khách..." value={replyText} onChange={e => setReplyText(e.target.value)} style={{ minHeight: '100px' }}></textarea>
            </div>
            <div style={{ display: 'flex', gap: '0.75rem', justifyContent: 'flex-end', marginTop: '1rem' }}>
              <button className="btn btn-outline" onClick={() => setShowReviewModal(null)}>Đóng</button>
              <button className="btn btn-primary" onClick={handleReplyReview}>Gửi phản hồi</button>
            </div>
          </div>
        </div>
      )}

      {/* 3. Modal Chi Tiết Tranh Chấp */}
      {showDisputeModal && (
        <div className="modal-overlay active">
          <div className="modal-content" style={{ maxWidth: '600px' }}>
            <div className="modal-header">
              <h3>Chi tiết Tranh chấp <span style={{ fontFamily: 'var(--font-display)', fontWeight: 800, color: 'var(--color-danger)' }}>{showDisputeModal.id}</span></h3>
              <button className="modal-close" onClick={() => setShowDisputeModal(null)}>&times;</button>
            </div>
            <div className="glass-card" style={{ padding: '1rem', background: 'var(--bg-base)', border: '1px solid var(--border-card)', marginBottom: '1.5rem' }}>
              <p><strong>Khách hàng khiếu nại:</strong> {showDisputeModal.customer}</p>
              <p style={{ marginTop: '0.5rem' }}><strong>Lý do:</strong> {showDisputeModal.reason}</p>
              <p style={{ marginTop: '0.5rem' }}><strong>Trạng thái:</strong> <span className={`badge ${showDisputeModal.status === 'Open Disputes' ? 'badge-warning' : 'badge-success'}`}>{showDisputeModal.status}</span></p>
            </div>
            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.5rem' }}>
              <button className="btn btn-outline" onClick={() => setShowDisputeModal(null)}>Đóng</button>
              {showDisputeModal.status === 'Open Disputes' && <button className="btn btn-primary" onClick={() => handleResolveDispute(showDisputeModal.id)}>Chấp nhận Hoàn tiền</button>}
            </div>
          </div>
        </div>
      )}

    </div>
  );
};

export default SellerDashboardPage;