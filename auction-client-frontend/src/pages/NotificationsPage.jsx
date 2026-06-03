import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { INITIAL_NOTIFICATIONS } from '../data/mockData';
import toast from 'react-hot-toast';

const NotificationsPage = () => {
  const navigate = useNavigate();
  const [notifications, setNotifications] = useState(INITIAL_NOTIFICATIONS);

  // Đếm số lượng thông báo chưa đọc
  const unreadCount = notifications.filter(n => !n.read).length;

  // Xử lý "Đánh dấu tất cả đã đọc"
  const handleMarkAllRead = () => {
    if (unreadCount === 0) return;
    setNotifications(prev => prev.map(n => ({ ...n, read: true })));
    toast.success('Đã đánh dấu tất cả là đã đọc!');
  };

  // Click vào 1 thông báo cụ thể -> Đánh dấu đọc & Chuyển hướng
  const handleNotificationClick = (notif) => {
    // Đánh dấu đã đọc
    setNotifications(prev => prev.map(n => n.id === notif.id ? { ...n, read: true } : n));

    // Điều hướng dựa vào loại thông báo
    if (notif.type === 'deposit' || notif.type === 'withdraw') {
      navigate('/wallet');
    } else if (notif.type === 'outbid' || notif.type === 'success') {
      navigate('/my-bids'); // Hoặc navigate('/details/auc-id') nếu có ID thực tế
    }
  };

  // Hàm chọn Icon tương ứng với loại thông báo
  const getNotificationIcon = (type) => {
    switch (type) {
      case 'outbid':
        return (
          <div style={{ width: '40px', height: '40px', borderRadius: '50%', background: 'var(--color-danger)', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'white', flexShrink: 0 }}>
            <svg viewBox="0 0 24 24" style={{ width: '20px', height: '20px', fill: 'none', stroke: 'currentColor', strokeWidth: '2.5px' }}><path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"></path><line x1="12" y1="9" x2="12" y2="13"></line><line x1="12" y1="17" x2="12.01" y2="17"></line></svg>
          </div>
        );
      case 'deposit':
        return (
          <div style={{ width: '40px', height: '40px', borderRadius: '50%', background: 'var(--color-primary)', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'white', flexShrink: 0 }}>
            <svg viewBox="0 0 24 24" style={{ width: '20px', height: '20px', fill: 'none', stroke: 'currentColor', strokeWidth: '2.5px' }}><line x1="12" y1="1" x2="12" y2="23"></line><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path></svg>
          </div>
        );
      case 'success':
        return (
          <div style={{ width: '40px', height: '40px', borderRadius: '50%', background: 'var(--color-success)', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'white', flexShrink: 0 }}>
            <svg viewBox="0 0 24 24" style={{ width: '20px', height: '20px', fill: 'none', stroke: 'currentColor', strokeWidth: '2.5px' }}><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"></path><polyline points="22 4 12 14.01 9 11.01"></polyline></svg>
          </div>
        );
      default:
        return (
          <div style={{ width: '40px', height: '40px', borderRadius: '50%', background: 'var(--bg-base)', border: '1px solid var(--border-card)', display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--text-medium)', flexShrink: 0 }}>
            <svg viewBox="0 0 24 24" style={{ width: '20px', height: '20px', fill: 'none', stroke: 'currentColor', strokeWidth: '2.5px' }}><path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path><path d="M13.73 21a2 2 0 0 1-3.46 0"></path></svg>
          </div>
        );
    }
  };

  return (
    <div style={{ animation: 'fadeIn var(--transition-normal)' }}>

      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h2 className="section-title" style={{ marginBottom: '0.25rem' }}>Thông Báo Của Bạn</h2>
          <p className="section-subtitle" style={{ marginBottom: 0 }}>
            Bạn có <strong style={{ color: 'var(--color-primary)' }}>{unreadCount}</strong> thông báo chưa đọc.
          </p>
        </div>

        <button
          className="btn btn-outline btn-sm"
          onClick={handleMarkAllRead}
          disabled={unreadCount === 0}
        >
          Đánh dấu tất cả đã đọc
        </button>
      </div>

      <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
        {notifications.length === 0 ? (
          <div className="glass-card" style={{ padding: '3rem', textAlign: 'center', color: 'var(--text-muted)' }}>
            Bạn không có thông báo nào.
          </div>
        ) : (
          notifications.map(notif => (
            <div
              key={notif.id}
              className={`glass-card ${!notif.read ? 'unread-notification' : ''}`}
              style={{
                display: 'flex',
                gap: '1rem',
                padding: '1.25rem',
                cursor: 'pointer',
                opacity: notif.read ? 0.7 : 1,
                borderLeft: !notif.read ? '4px solid var(--color-primary)' : '1px solid var(--border-card)',
                transition: 'all 0.2s ease'
              }}
              onClick={() => handleNotificationClick(notif)}
            >
              {getNotificationIcon(notif.type)}

              <div style={{ flexGrow: 1 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.25rem' }}>
                  <h4 style={{ fontSize: '0.95rem', fontWeight: !notif.read ? 700 : 600, color: 'var(--text-main)' }}>
                    {notif.title}
                  </h4>
                  <span style={{ fontSize: '0.75rem', color: 'var(--text-light)', whiteSpace: 'nowrap', marginLeft: '1rem' }}>
                    {notif.time}
                  </span>
                </div>
                <p style={{ fontSize: '0.85rem', color: 'var(--text-medium)', lineHeight: 1.5, margin: 0 }}>
                  {notif.msg}
                </p>
              </div>
            </div>
          ))
        )}
      </div>

    </div>
  );
};

export default NotificationsPage;