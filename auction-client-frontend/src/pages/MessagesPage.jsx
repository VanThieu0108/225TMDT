import React, { useState, useEffect, useRef } from 'react';
import { INITIAL_CHATS } from '../data/mockData';
import { useNavigate } from 'react-router-dom';
import { Search, ExternalLink } from 'lucide-react';

const MessagesPage = () => {
  const navigate = useNavigate();
  const messagesEndRef = useRef(null); // Dùng để auto-scroll

  // 1. Quản lý trạng thái hộp thoại
  const [chats, setChats] = useState(INITIAL_CHATS);
  const [activeChatId, setActiveChatId] = useState(INITIAL_CHATS[0]?.id);
  const [inputValue, setInputValue] = useState('');

  // 2. Lấy ra đoạn chat đang được chọn
  const activeChat = chats.find(c => c.id === activeChatId);

  // 3. Hiệu ứng tự động cuộn xuống cuối đoạn chat mỗi khi có tin nhắn mới
  const scrollToBottom = () => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  };

  useEffect(() => {
    scrollToBottom();
  }, [activeChat?.messages]);

  // 4. Hàm xử lý gửi tin nhắn
  const handleSendMessage = () => {
    if (!inputValue.trim()) return;

    // Gắn tin nhắn của mình vào state
    setChats(prevChats => prevChats.map(chat => {
      if (chat.id === activeChatId) {
        return {
          ...chat,
          messages: [...chat.messages, { sender: "me", text: inputValue, time: "Vừa xong" }]
        };
      }
      return chat;
    }));

    setInputValue(''); // Xóa ô nhập liệu

    // Giả lập đối phương tự động trả lời (Bot Auto-reply) sau 3 giây
    setTimeout(() => {
      setChats(prevChats => prevChats.map(chat => {
        if (chat.id === activeChatId) {
          return {
            ...chat,
            messages: [...chat.messages, {
              sender: "them",
              text: "Cảm ơn bạn đã liên hệ trao đổi! Tôi cam đoan vật phẩm này đúng hoàn toàn với kiểm định. Chúc bạn đấu giá may mắn thắng cuộc nhé!",
              time: "Vừa xong"
            }]
          };
        }
        return chat;
      }));
    }, 3000);
  };

  // Xử lý khi nhấn Enter để gửi
  const handleKeyPress = (e) => {
    if (e.key === 'Enter') handleSendMessage();
  };

  return (
    <div>
      <h2 className="section-title" style={{ marginBottom: '0.5rem' }}>Hộp Thư Trao Đổi</h2>
      <p className="section-subtitle" style={{ marginBottom: '1.5rem' }}>Nhắn tin trực tiếp giữa người mua và người bán để xác nhận tình trạng vật lý hoặc hỗ trợ giao vận.</p>

      <div className="glass-card messages-layout" style={{ padding: '1.25rem' }}>

        {/* CỘT TRÁI: DANH SÁCH CUỘC TRÒ CHUYỆN */}
        <div className="chats-list-sidebar">
          <div className="chat-search-wrap" style={{ position: 'relative' }}>
            <Search size={16} style={{ position: 'absolute', left: '0.75rem', top: '50%', transform: 'translateY(-50%)', color: 'var(--text-muted)' }} />
            <input type="text" placeholder="Tìm đoạn hội thoại..." className="form-control" style={{ fontSize: '0.8rem', padding: '0.45rem 0.75rem 0.45rem 2.25rem' }} />
          </div>

          <div className="chats-history-list">
            {chats.map(chat => {
              const lastMsg = chat.messages[chat.messages.length - 1];
              return (
                <div
                  key={chat.id}
                  className={`chat-user-item ${activeChatId === chat.id ? 'active' : ''}`}
                  onClick={() => setActiveChatId(chat.id)}
                >
                  <div className="chat-item-avatar">
                    <img src={chat.avatar} alt="avatar" style={{ width: '100%', height: '100%', objectFit: 'cover', borderRadius: '50%' }} />
                    <span className="status-dot"></span>
                  </div>
                  <div className="chat-item-content">
                    <div className="chat-item-header">
                      <span className="chat-item-name">{chat.senderName}</span>
                      <span className="chat-item-time" style={{ fontSize: '0.7rem', color: 'var(--text-light)' }}>{lastMsg?.time}</span>
                    </div>
                    <div className="chat-item-preview">{lastMsg?.text || "Bắt đầu hội thoại..."}</div>
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        {/* CỘT PHẢI: KHUNG CHAT ACTIVE */}
        {activeChat ? (
          <div className="chat-window">

            {/* Header của đoạn Chat */}
            <div className="chat-window-header">
              <div className="chat-header-user">
                <img src={activeChat.avatar} alt="Active User" className="details-seller-avatar" />
                <div>
                  <div className="chat-item-name" style={{ fontSize: '0.95rem' }}>{activeChat.senderName}</div>
                  <div className="details-seller-rating" style={{ color: 'var(--color-success)', fontWeight: 600 }}>{activeChat.status}</div>
                </div>
              </div>

              <div>
                <button
                  className="btn btn-outline btn-sm"
                  onClick={() => navigate(`/details/${activeChat.auctionLink}`)}
                  style={{ fontSize: '0.75rem' }}
                >
                  <ExternalLink size={14} /> Xem đấu giá
                </button>
              </div>
            </div>

            {/* Nội dung tin nhắn (Bong bóng chat) */}
            <div className="chat-messages-scroller">
              {activeChat.messages.map((msg, index) => (
                <div key={index} className={`message-bubble-wrap ${msg.sender === 'me' ? 'sent' : 'received'}`}>
                  <div className="message-bubble">{msg.text}</div>
                  <span className="message-time">{msg.time}</span>
                </div>
              ))}
              {/* Điểm neo để tự động cuộn xuống đây */}
              <div ref={messagesEndRef} />
            </div>

            {/* Ô nhập tin nhắn */}
            <div className="chat-input-wrap">
              <input
                type="text"
                placeholder="Nhập tin nhắn trao đổi bảo mật..."
                className="form-control"
                value={inputValue}
                onChange={(e) => setInputValue(e.target.value)}
                onKeyDown={handleKeyPress}
                style={{ height: '42px' }}
              />
              <button className="btn btn-primary" onClick={handleSendMessage} style={{ height: '42px', padding: '0 1.5rem' }}>Gửi đi</button>
            </div>

          </div>
        ) : (
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', color: 'var(--text-muted)' }}>
            Chọn một cuộc trò chuyện để bắt đầu.
          </div>
        )}

      </div>
    </div>
  );
};

export default MessagesPage;