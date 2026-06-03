import React, { useState, useEffect } from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import MainLayout from './components/layout/MainLayout';
import HomePage from './pages/HomePage';
import AuctionDetailPage from './pages/AuctionDetailPage';
import ExplorePage from './pages/ExplorePage';
import WalletPage from './pages/WalletPage';
import QueuePage from './pages/QueuePage';
import MyBidsPage from './pages/MyBidsPage';
import MessagesPage from './pages/MessagesPage';
import ProfilePage from './pages/ProfilePage';
import NotificationsPage from './pages/NotificationsPage';
import CreateAuctionPage from './pages/CreateAuctionPage';
import SellerDashboardPage from './pages/SellerDashboardPage';
import WatchlistPage from './pages/WatchlistPage';
import SellerProfilePage from './pages/SellerProfilePage';

// 1. Import thêm AuthPage và dữ liệu khởi tạo
import AuthPage from './pages/AuthPage';
import { INITIAL_AUCTIONS } from './data/mockData';

function App() {
  // 2. State quản lý trạng thái đăng nhập
  const [isLoggedIn, setIsLoggedIn] = useState(false);

  // 3. State quản lý danh sách Watchlist toàn cục
  const initialWatchlist = INITIAL_AUCTIONS.filter(item => item.favorited).map(item => item.id);
  const [watchlistIds, setWatchlistIds] = useState(initialWatchlist);

  // 4. Thêm class 'guest-mode' vào thẻ body khi chưa đăng nhập (Dùng cho CSS làm mờ menu)
  useEffect(() => {
    if (!isLoggedIn) {
      document.body.classList.add('guest-mode');
    } else {
      document.body.classList.remove('guest-mode');
    }
  }, [isLoggedIn]);

  return (
    <BrowserRouter>
      <Routes>
        {/* Route Đăng nhập/Đăng ký nằm ngoài MainLayout để hiển thị toàn màn hình */}
        <Route path="/auth" element={<AuthPage setIsLoggedIn={setIsLoggedIn} />} />

        {/* 5. Truyền State xuống MainLayout để lan tỏa ra toàn bộ các trang con */}
        <Route path="/" element={
          <MainLayout
            isLoggedIn={isLoggedIn}
            setIsLoggedIn={setIsLoggedIn}
            watchlistIds={watchlistIds}
            setWatchlistIds={setWatchlistIds}
          />
        }>
          <Route index element={<HomePage />} />
          <Route path="details/:id" element={<AuctionDetailPage />} />
          <Route path="explore" element={<ExplorePage />} />
          <Route path="wallet" element={<WalletPage />} />
          <Route path="queue" element={<QueuePage />} />
          <Route path="my-bids" element={<MyBidsPage />} />
          <Route path="messages" element={<MessagesPage />} />
          <Route path="profile" element={<ProfilePage />} />
          <Route path="notifications" element={<NotificationsPage />} />
          <Route path="create" element={<CreateAuctionPage />} />
          <Route path="seller-dashboard" element={<SellerDashboardPage />} />
          <Route path="watchlist" element={<WatchlistPage />} />
          <Route path="seller-profile" element={<SellerProfilePage />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;