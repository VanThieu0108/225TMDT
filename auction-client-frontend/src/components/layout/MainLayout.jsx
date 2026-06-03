import React, { useState, useEffect, useRef } from 'react';
import { Outlet, useNavigate } from 'react-router-dom';
import { Search, Bell, Wallet, User, Settings, LogOut } from 'lucide-react';
import Sidebar from './Sidebar';

// Bổ sung props isLoggedIn, setIsLoggedIn và các props cho Watchlist
const MainLayout = ({ isLoggedIn, setIsLoggedIn, watchlistIds, setWatchlistIds }) => {
  const navigate = useNavigate();
  const [isDarkMode, setIsDarkMode] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');

  const [showProfileMenu, setShowProfileMenu] = useState(false);
  const profileMenuRef = useRef(null);

  useEffect(() => {
    const savedTheme = localStorage.getItem("veloce_theme");
    if (savedTheme === "dark") {
      setIsDarkMode(true);
      document.body.classList.add("dark-theme");
    }
  }, []);

  const toggleTheme = () => {
    const newTheme = !isDarkMode;
    setIsDarkMode(newTheme);
    if (newTheme) {
      document.body.classList.add("dark-theme");
      localStorage.setItem("veloce_theme", "dark");
    } else {
      document.body.classList.remove("dark-theme");
      localStorage.setItem("veloce_theme", "light");
    }
  };

  const handleSearch = (e) => {
    if (e.key === 'Enter' && searchQuery.trim() !== '') {
      navigate('/explore');
      setSearchQuery('');
    }
  };

  useEffect(() => {
    const handleClickOutside = (event) => {
      if (profileMenuRef.current && !profileMenuRef.current.contains(event.target)) {
        setShowProfileMenu(false);
      }
    };
    document.addEventListener("mousedown", handleClickOutside);
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, []);

  const dropdownItemStyle = {
    display: 'flex', alignItems: 'center', gap: '0.5rem', width: '100%',
    padding: '0.75rem 1rem', background: 'transparent', border: 'none',
    textAlign: 'left', cursor: 'pointer', fontSize: '0.85rem', color: 'var(--text-main)',
    transition: 'background 0.2s', borderRadius: 'var(--radius-sm)'
  };

  return (
    <div className="app-container">
      {/* Truyền isLoggedIn xuống Sidebar để ẩn/hiện các menu member-only */}
      <Sidebar isDarkMode={isDarkMode} toggleTheme={toggleTheme} isLoggedIn={isLoggedIn} />

      <main className="main-wrapper">
        <nav className="top-navbar">
          <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
            <button className="menu-toggle">&#9776;</button>
            <div className="search-bar-container">
              <Search size={18} />
              <input
                type="text"
                placeholder="Tìm sản phẩm, thương hiệu... (Nhấn Enter)"
                className="search-input"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                onKeyDown={handleSearch}
              />
            </div>
          </div>

          <div className="topbar-actions">
            {/* KIỂM TRA ĐĂNG NHẬP: GIAO DIỆN THÀNH VIÊN HOẶC KHÁCH */}
            {isLoggedIn ? (
              <>
                <div className="wallet-badge-quick" onClick={() => navigate('/wallet')} style={{ cursor: 'pointer' }}>
                  <Wallet size={18} />
                  <span>$42,500</span>
                </div>

                <button className="nav-icon-btn" onClick={() => navigate('/notifications')}>
                  <Bell size={20} />
                  <div className="dot"></div>
                </button>

                <div style={{ position: 'relative' }} ref={profileMenuRef}>
                  <button className="nav-icon-btn" onClick={() => setShowProfileMenu(!showProfileMenu)}>
                    <img src="https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=100&q=80" alt="Profile" style={{ width: '24px', height: '24px', borderRadius: '50%', objectFit: 'cover' }} />
                  </button>

                  {showProfileMenu && (
                    <div className="glass-card" style={{
                      position: 'absolute',
                      top: '120%',
                      right: '0',
                      minWidth: '220px',
                      padding: '0.5rem',
                      display: 'flex',
                      flexDirection: 'column',
                      gap: '0.25rem',
                      zIndex: 100,
                      boxShadow: 'var(--shadow-lg)'
                    }}>
                      <div style={{ padding: '0.5rem 1rem', borderBottom: '1px solid var(--border-card)', marginBottom: '0.5rem' }}>
                        <div style={{ fontWeight: 700, fontSize: '0.95rem' }}>Khánh An</div>
                        <div style={{ fontSize: '0.75rem', color: 'var(--text-light)' }}>khanhan.luxury@veloce.io</div>
                      </div>

                      <button
                        style={dropdownItemStyle}
                        onClick={() => { navigate('/profile'); setShowProfileMenu(false); }}
                        onMouseOver={(e) => e.currentTarget.style.background = 'var(--bg-base)'}
                        onMouseOut={(e) => e.currentTarget.style.background = 'transparent'}
                      >
                        <User size={16} /> Xem hồ sơ
                      </button>

                      <button
                        style={dropdownItemStyle}
                        onClick={() => { navigate('/seller-dashboard'); setShowProfileMenu(false); }}
                        onMouseOver={(e) => e.currentTarget.style.background = 'var(--bg-base)'}
                        onMouseOut={(e) => e.currentTarget.style.background = 'transparent'}
                      >
                        <Settings size={16} /> Cài đặt & Quyền riêng tư
                      </button>

                      <div style={{ height: '1px', background: 'var(--border-card)', margin: '0.25rem 0' }}></div>

                      <button
                        style={{ ...dropdownItemStyle, color: 'var(--color-danger)' }}
                        onClick={() => {
                          setShowProfileMenu(false);
                          setIsLoggedIn(false);
                          navigate('/');
                        }}
                        onMouseOver={(e) => e.currentTarget.style.background = 'var(--bg-base)'}
                        onMouseOut={(e) => e.currentTarget.style.background = 'transparent'}
                      >
                        <LogOut size={16} /> Đăng xuất
                      </button>
                    </div>
                  )}
                </div>
              </>
            ) : (
              /* GIAO DIỆN KHÁCH VÃNG LAI ÁP DỤNG CLASS CSS MỚI */
              <div style={{ display: 'flex', gap: '0.75rem' }}>
                <button className="guest-signup-btn" onClick={() => navigate('/auth')}>Đăng ký</button>
                <button className="guest-login-btn" onClick={() => navigate('/auth')}>Đăng nhập</button>
              </div>
            )}
          </div>
        </nav>

        <div className="page-container active-page">
           {/* TRUYỀN TOÀN BỘ CONTEXT XUỐNG CÁC TRANG CON */}
           <Outlet context={{ isLoggedIn, setIsLoggedIn, watchlistIds, setWatchlistIds }} />
        </div>
      </main>
    </div>
  );
};

export default MainLayout;