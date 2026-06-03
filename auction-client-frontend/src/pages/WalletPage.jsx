import React, { useState } from 'react';
import { INITIAL_LEDGER } from '../data/mockData';
import toast from 'react-hot-toast';

const WalletPage = () => {
  // Quản lý số dư và lịch sử giao dịch (Giả lập)
  const [balance, setBalance] = useState(42500);
  const [ledger, setLedger] = useState(INITIAL_LEDGER);

  // Quản lý Modal Nạp/Rút tiền
  const [showModal, setShowModal] = useState(null); // 'deposit' hoặc 'withdraw'
  const [amountInput, setAmountInput] = useState('');

  // Mở hộp thoại xác nhận
  const handleOpenModal = (type) => {
    if (!amountInput || Number(amountInput) <= 0) {
      toast.error('Vui lòng nhập số tiền hợp lệ lớn hơn 0!');
      return;
    }
    if (type === 'withdraw' && Number(amountInput) > balance) {
      toast.error('Số dư khả dụng không đủ để rút!');
      return;
    }
    setShowModal(type);
  };

  // Xử lý xác nhận giao dịch
  const handleConfirmTransaction = () => {
    const amount = Number(amountInput);
    const newTxnId = `TXN-${Math.floor(10000 + Math.random() * 90000)}`;
    const currentTime = "Vừa xong";

    if (showModal === 'deposit') {
      setBalance(prev => prev + amount);
      setLedger([{
        id: newTxnId, time: currentTime, type: "deposit", desc: "Nạp tiền liên kết ngân hàng trực tuyến", amount: amount, status: "success"
      }, ...ledger]);
      toast.success(`Đã nạp $${amount.toLocaleString()} vào ví Veloce Escrow.`);
    } else {
      setBalance(prev => prev - amount);
      setLedger([{
        id: newTxnId, time: currentTime, type: "withdraw", desc: "Rút tiền về tài khoản ngân hàng liên kết", amount: amount, status: "success"
      }, ...ledger]);
      toast.success(`Yêu cầu rút $${amount.toLocaleString()} đã chuyển tới ngân hàng.`);
    }

    setShowModal(null);
    setAmountInput('');
  };

  return (
    <div style={{ animation: 'fadeIn var(--transition-normal)' }}>
      <h2 className="section-title" style={{ marginBottom: '0.5rem' }}>Ví Điện Tử Giao Dịch</h2>
      <p className="section-subtitle">Quản lý số dư, thực hiện nạp rút nhanh, và xem lịch sử dòng tiền ký quỹ thầu.</p>

      {/* ================= 1. KHU VỰC THẺ VÀ NẠP RÚT ================= */}
      <div className="wallet-cards-grid">

        {/* Thẻ Veloce Escrow Ảo */}
        <div className="wallet-card-visual">
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <div className="wallet-chip"></div>
            <span style={{ fontWeight: 700, fontStyle: 'italic', fontSize: '1.1rem', letterSpacing: '-0.02em' }}>VELOCE ESCROW</span>
          </div>
          <div>
            <span className="wallet-balance-lbl">Số dư khả dụng</span>
            <div className="wallet-balance-val">${balance.toLocaleString()}</div>
          </div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-end' }}>
            <span className="wallet-card-number">**** **** **** 8824</span>
            <span style={{ fontSize: '0.75rem', textTransform: 'uppercase' }}>Khánh An</span>
          </div>
        </div>

        {/* Khung thao tác nhanh */}
        <div className="glass-card" style={{ display: 'flex', flexDirection: 'column', justifyContent: 'center', gap: '1rem' }}>
          <h3 style={{ marginBottom: 0 }}>Nạp / Rút tiền nhanh</h3>
          <p style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginTop: '-0.75rem' }}>Giao dịch qua liên kết ngân hàng bảo mật, xử lý trong 5 giây.</p>

          <div style={{ display: 'flex', gap: '0.75rem' }}>
            <div className="bid-number-input-wrapper">
              <span className="bid-currency-symbol">$</span>
              <input
                type="number"
                className="bid-number-input"
                placeholder="Nhập số tiền..."
                min="1"
                style={{ height: '44px', paddingLeft: '2rem' }}
                value={amountInput}
                onChange={(e) => setAmountInput(e.target.value)}
              />
            </div>
            <button className="btn btn-primary" style={{ height: '44px' }} onClick={() => handleOpenModal('deposit')}>Nạp Tiền</button>
            <button className="btn btn-outline" style={{ height: '44px' }} onClick={() => handleOpenModal('withdraw')}>Rút Tiền</button>
          </div>
          <p style={{ fontSize: '0.7rem', color: 'var(--text-light)' }}>* Khoá đảm bảo tối thiểu $100 trên tài khoản để duy trì quyền thầu VIP.</p>
        </div>
      </div>

      {/* ================= 2. BẢNG LỊCH SỬ GIAO DỊCH ================= */}
      <h3 className="section-title">Lịch sử giao dịch ví</h3>
      <div className="table-wrapper">
        <table className="modern-table">
          <thead>
            <tr>
              <th>Mã giao dịch</th>
              <th>Thời gian</th>
              <th>Hình thức</th>
              <th>Nội dung</th>
              <th>Số tiền</th>
              <th>Trạng thái ví</th>
            </tr>
          </thead>
          <tbody>
            {ledger.length === 0 ? (
              <tr><td colSpan="6" style={{ textAlign: 'center', padding: '2rem' }}>Chưa có giao dịch nào phát sinh.</td></tr>
            ) : (
              ledger.map((txn, idx) => {
                let typeBadge, amtClass, amtSign;

                if (txn.type === "deposit") {
                  typeBadge = <span className="badge badge-success">Nạp tiền</span>;
                  amtClass = { color: 'var(--color-success)', fontWeight: 700 };
                  amtSign = "+";
                } else if (txn.type === "withdraw") {
                  typeBadge = <span className="badge badge-danger">Rút tiền</span>;
                  amtClass = { color: 'var(--color-danger)', fontWeight: 700 };
                  amtSign = "-";
                } else if (txn.type === "bid-hold") {
                  typeBadge = <span className="badge badge-warning">Tạm giữ thầu</span>;
                  amtClass = { color: 'var(--text-medium)', fontWeight: 600 };
                  amtSign = "-";
                } else if (txn.type === "escrow-release") {
                  typeBadge = <span className="badge badge-success">Giải tỏa escrow</span>;
                  amtClass = { color: 'var(--color-success)', fontWeight: 700 };
                  amtSign = "+";
                }

                return (
                  <tr key={idx}>
                    <td style={{ fontFamily: 'var(--font-display)', fontWeight: 600 }}>{txn.id}</td>
                    <td>{txn.time}</td>
                    <td>{typeBadge}</td>
                    <td>{txn.desc}</td>
                    <td style={amtClass}>{amtSign}${txn.amount.toLocaleString()}</td>
                    <td><span className="badge badge-success" style={{ padding: '0.15rem 0.45rem' }}>Hoàn tất</span></td>
                  </tr>
                );
              })
            )}
          </tbody>
        </table>
      </div>

      {/* ================= 3. MODAL XÁC NHẬN ================= */}
      <div className={`modal-overlay ${showModal ? 'active' : ''}`} style={{ display: showModal ? 'flex' : 'none' }}>
        <div className="modal-content">
          <div className="modal-header">
            <h3>{showModal === 'deposit' ? 'Nạp tiền vào tài khoản' : 'Rút số dư ví về ngân hàng'}</h3>
            <button className="modal-close" onClick={() => setShowModal(null)}>&times;</button>
          </div>
          <div style={{ marginBottom: '1rem' }}>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)', lineHeight: 1.5, marginBottom: '1rem' }}>
              {showModal === 'deposit'
                ? 'Để bảo đảm khả năng ký quỹ tự động và đặt thầu tức thì, số dư được nạp qua cổng Smart Escrow Veloce.'
                : 'Tiền sẽ được giải ngân về tài khoản ngân hàng liên kết mặc định của bạn trong vòng 5-10 phút.'}
            </p>
            <div className="form-group">
              <label>Số lượng USD cần xử lý</label>
              <div className="bid-number-input-wrapper">
                <span className="bid-currency-symbol">$</span>
                <input type="number" className="bid-number-input" value={amountInput} readOnly style={{ background: 'var(--bg-base)' }} />
              </div>
            </div>
          </div>
          <div style={{ display: 'flex', gap: '0.75rem', justifyContent: 'flex-end' }}>
            <button className="btn btn-outline" onClick={() => setShowModal(null)}>Hủy bỏ</button>
            <button className="btn btn-primary" onClick={handleConfirmTransaction}>
              {showModal === 'deposit' ? 'Xác nhận nạp tiền' : 'Xác nhận rút tiền'}
            </button>
          </div>
        </div>
      </div>

    </div>
  );
};

export default WalletPage;