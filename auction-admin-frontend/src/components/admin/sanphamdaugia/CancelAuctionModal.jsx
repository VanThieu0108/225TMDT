import { useEffect, useState } from "react";

function CancelAuctionModal({ item, loading, onClose, onSubmit }) {
  const [lyDo, setLyDo] = useState("");

  useEffect(() => {
    setLyDo("");
  }, [item?.maPhienDauGia]);

  const xuLySubmit = (event) => {
    event.preventDefault();
    if (!lyDo.trim()) return;
    onSubmit(item, lyDo.trim());
  };

  if (!item) return null;

  return (
    <div className="pa-modal-backdrop">
      <form className="pa-dialog" onSubmit={xuLySubmit}>
        <header>
          <div>
            <span>Hủy phiên đấu giá</span>
            <h2>Hủy phiên #{item.maPhienDauGia}</h2>
          </div>
          <button type="button" onClick={onClose}>Đóng</button>
        </header>
        <p>{item.tenSanPham}</p>
        <label>Lý do hủy phiên</label>
        <textarea value={lyDo} onChange={(event) => setLyDo(event.target.value)} rows={5} required />
        <div className="pa-dialog__actions">
          <button type="button" onClick={onClose}>Đóng</button>
          <button type="submit" className="warning" disabled={loading || !lyDo.trim()}>{loading ? "Đang gửi..." : "Hủy phiên"}</button>
        </div>
      </form>
    </div>
  );
}

export default CancelAuctionModal;
