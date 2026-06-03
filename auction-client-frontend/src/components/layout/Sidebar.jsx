import React from 'react';
import { NavLink, useNavigate } from 'react-router-dom';
import { Home, Compass, List, PlusSquare, History, Store, Heart, Wallet, MessageSquare, Bell, User, Sun, Moon, LogIn } from 'lucide-react';

// Nhận thêm prop isLoggedIn từ MainLayout truyền xuống
const Sidebar = ({ isDarkMode, toggleTheme, isLoggedIn }) => {
  const navigate = useNavigate();

  // Hàm xử lý chặn click khi khách vãng lai bấm vào menu yêu cầu đăng nhập
  const handleRestrictedClick = (e) => {
    if (!isLoggedIn) {
      e.preventDefault(); // Ngăn chuyển trang
      navigate('/auth');  // Đẩy sang trang đăng nhập
    }
  };

  return (
    <aside className="sidebar" id="app-sidebar">
      <div className="brand-section">
        <div className="brand-logo">V</div>
        <div className="brand-name">Veloce<span>Auctions</span></div>
      </div>

      <ul className="nav-menu">
        {/* === MENU CHUNG (Ai cũng xem được) === */}
        <li>
          <NavLink to="/" className={({ isActive }) => isActive ? "nav-item active" : "nav-item"}>
            <Home size={20} /> <span>Trang chủ</span>
          </NavLink>
        </li>
        <li>
          <NavLink to="/explore" className={({ isActive }) => isActive ? "nav-item active" : "nav-item"}>
            <Compass size={20} /> <span>Khám phá</span>
          </NavLink>
        </li>
        <li>
          <NavLink to="/queue" className={({ isActive }) => isActive ? "nav-item active" : "nav-item"}>
            <List size={20} /> <span>Hàng đợi đấu giá</span>
          </NavLink>
        </li>

        {/* === MENU THÀNH VIÊN (Thêm class 'member-only' và sự kiện chặn click) === */}
        <li>
          <NavLink to={isLoggedIn ? "/create" : "/auth"} onClick={handleRestrictedClick} className={({ isActive }) => `nav-item ${isActive && isLoggedIn ? 'active' : ''} ${!isLoggedIn ? 'member-only' : ''}`}>
            <PlusSquare size={20} /> <span>Đăng đấu giá</span>
          </NavLink>
        </li>

        <div className="nav-divider"></div>
        <div className="nav-header">Hoạt động cá nhân</div>

        <li>
          <NavLink to={isLoggedIn ? "/watchlist" : "/auth"} onClick={handleRestrictedClick} className={({ isActive }) => `nav-item ${isActive && isLoggedIn ? 'active' : ''} ${!isLoggedIn ? 'member-only' : ''}`}>
            <Heart size={20} /> <span>Theo dõi</span>
          </NavLink>
        </li>
        <li>
          <NavLink to={isLoggedIn ? "/my-bids" : "/auth"} onClick={handleRestrictedClick} className={({ isActive }) => `nav-item ${isActive && isLoggedIn ? 'active' : ''} ${!isLoggedIn ? 'member-only' : ''}`}>
            <History size={20} /> <span>Lịch sử đặt giá</span>
            {isLoggedIn && <span className="nav-badge">0</span>}
          </NavLink>
        </li>
        <li>
          <NavLink to={isLoggedIn ? "/seller-dashboard" : "/auth"} onClick={handleRestrictedClick} className={({ isActive }) => `nav-item ${isActive && isLoggedIn ? 'active' : ''} ${!isLoggedIn ? 'member-only' : ''}`}>
            <Store size={20} /> <span>Kênh Người Bán</span>
          </NavLink>
        </li>
        <li>
          <NavLink to={isLoggedIn ? "/wallet" : "/auth"} onClick={handleRestrictedClick} className={({ isActive }) => `nav-item ${isActive && isLoggedIn ? 'active' : ''} ${!isLoggedIn ? 'member-only' : ''}`}>
            <Wallet size={20} /> <span>Ví điện tử</span>
          </NavLink>
        </li>

        <div className="nav-divider"></div>
        <div className="nav-header">Liên hệ & Hỗ trợ</div>

        <li>
          <NavLink to={isLoggedIn ? "/messages" : "/auth"} onClick={handleRestrictedClick} className={({ isActive }) => `nav-item ${isActive && isLoggedIn ? 'active' : ''} ${!isLoggedIn ? 'member-only' : ''}`}>
            <MessageSquare size={20} /> <span>Tin nhắn</span>
          </NavLink>
        </li>
        <li>
          <NavLink to={isLoggedIn ? "/notifications" : "/auth"} onClick={handleRestrictedClick} className={({ isActive }) => `nav-item ${isActive && isLoggedIn ? 'active' : ''} ${!isLoggedIn ? 'member-only' : ''}`}>
            <Bell size={20} /> <span>Thông báo</span>
            {isLoggedIn && <span className="nav-badge">3</span>}
          </NavLink>
        </li>
        <li>
          <NavLink to={isLoggedIn ? "/profile" : "/auth"} onClick={handleRestrictedClick} className={({ isActive }) => `nav-item ${isActive && isLoggedIn ? 'active' : ''} ${!isLoggedIn ? 'member-only' : ''}`}>
            <User size={20} /> <span>Hồ sơ cá nhân</span>
          </NavLink>
        </li>
      </ul>

      {/* === SIDEBAR FOOTER === */}
      <div className="sidebar-footer">
        <div className="theme-toggle-container" style={{ marginBottom: '1rem', display: 'flex', alignItems: 'center', justifyContent: 'space-between', padding: '0.5rem 0.75rem', background: 'var(--bg-base)', borderRadius: 'var(--radius-md)', border: '1px solid var(--border-card)' }}>
          <span style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-medium)' }}>Chế độ Dark/Light</span>
          <button className="theme-toggle-btn" onClick={toggleTheme} style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', width: '34px', height: '34px', background: 'var(--bg-surface)', border: '1px solid var(--border-card)', borderRadius: '50%', color: 'var(--text-medium)' }}>
            {isDarkMode ? <Moon size={18} color="var(--color-accent)" /> : <Sun size={18} />}
          </button>
        </div>

        {/* Phân luồng giao diện: Đã đăng nhập hiện Avatar, Chưa đăng nhập hiện Nút Login */}
        <div id="sidebar-user-section">
          {isLoggedIn ? (
            <div className="user-quick-profile" style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', padding: '0.75rem', borderRadius: 'var(--radius-md)', background: 'var(--bg-base)', border: '1px solid var(--border-card)' }}>
              <img src="https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=100&q=80" alt="Avatar" className="user-quick-avatar" style={{ width: '36px', height: '36px', borderRadius: '50%', objectFit: 'cover', border: '2px solid var(--color-primary)' }} />
              <div className="user-quick-info" style={{ display: 'flex', flexDirection: 'column', minWidth: 0 }}>
                <div className="user-quick-name" style={{ fontWeight: 600, fontSize: '0.85rem', color: 'var(--text-main)', whiteSpace: 'nowrap', overflow: 'hidden', textOverflow: 'ellipsis' }}>Khánh An</div>
                <div className="user-quick-role" style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Nhà giao dịch Pro</div>
              </div>
            </div>
          ) : (
            <button className="guest-login-btn" onClick={() => navigate('/auth')} style={{ width: '100%', height: '38px' }}>
              <LogIn size={16} /> Đăng nhập / Đăng ký
            </button>
          )}
        </div>
      </div>
    </aside>
  );
};

export default Sidebar;