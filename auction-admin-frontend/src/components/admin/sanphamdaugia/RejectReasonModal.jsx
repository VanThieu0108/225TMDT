import { useEffect, useState } from "react";

function RejectReasonModal({ item, loading, onClose, onSubmit }) {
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
            <span>Từ chối duyệt</span>
            <h2>Từ chối phiên #{item.maPhienDauGia}</h2>
          </div>
          <button type="button" onClick={onClose}>Đóng</button>
        </header>
        <p>{item.tenSanPham}</p>
        <label>Lý do từ chối</label>
        <textarea value={lyDo} onChange={(event) => setLyDo(event.target.value)} rows={5} required />
        <div className="pa-dialog__actions">
          <button type="button" onClick={onClose}>Hủy</button>
          <button type="submit" className="danger" disabled={loading || !lyDo.trim()}>{loading ? "Đang gửi..." : "Từ chối"}</button>
        </div>
      </form>
    </div>
  );
}

export default RejectReasonModal;
