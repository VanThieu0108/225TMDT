const dinhDangNgayGio = (value) => value
  ? new Intl.DateTimeFormat("vi-VN", { dateStyle: "short", timeStyle: "short" }).format(new Date(value))
  : "Không có dữ liệu";

const hienThi = (value) => {
  if (value === null || value === undefined || value === "") return "Không có dữ liệu";
  return value;
};

function Row({ label, value }) {
  return (
    <>
      <dt>{label}</dt>
      <dd>{hienThi(value)}</dd>
    </>
  );
}

function AuditLogDetailModal({ detail, loading, onClose }) {
  return (
    <div className="audit-modal-backdrop">
      <section className="audit-modal" role="dialog" aria-modal="true" aria-labelledby="audit-detail-title">
        <header className="audit-modal__header">
          <div>
            <span>Chi tiết nhật ký</span>
            <h2 id="audit-detail-title">{detail ? `Log #${detail.maLog}` : "Đang tải..."}</h2>
          </div>
          <button type="button" onClick={onClose}>Đóng</button>
        </header>

        {loading && <div className="audit-table-state"><span /><span /><span /></div>}

        {!loading && detail && (
          <div className="audit-detail-grid">
            <section className="audit-detail-card">
              <h3>Thông tin log</h3>
              <dl>
                <Row label="Mã log" value={`#${detail.maLog}`} />
                <Row label="Thời gian" value={dinhDangNgayGio(detail.thoiGian)} />
                <Row label="Hành động" value={detail.hanhDong} />
                <Row label="Mức độ" value={detail.mucDo || (detail.quanTrong ? "Cảnh báo" : "Bình thường")} />
                <Row label="Đối tượng" value={detail.doiTuong} />
                <Row label="Mã đối tượng" value={detail.maDoiTuong ? `#${detail.maDoiTuong}` : null} />
                <Row label="Địa chỉ IP" value={detail.diaChiIp} />
              </dl>
            </section>

            <section className="audit-detail-card">
              <h3>Người thực hiện</h3>
              <dl>
                <Row label="ID" value={detail.nguoiThucHien?.maNguoiDung ? `#${detail.nguoiThucHien.maNguoiDung}` : "Hệ thống"} />
                <Row label="Họ tên" value={detail.nguoiThucHien?.hoTen || "Hệ thống"} />
                <Row label="Email" value={detail.nguoiThucHien?.email} />
                <Row label="SĐT" value={detail.nguoiThucHien?.soDienThoai} />
                <Row label="Trạng thái" value={detail.nguoiThucHien?.trangThai} />
              </dl>
            </section>

            <section className="audit-detail-card audit-detail-card--wide">
              <h3>Nội dung chi tiết</h3>
              <p>{hienThi(detail.noiDungChiTiet)}</p>
            </section>
          </div>
        )}
      </section>
    </div>
  );
}

export default AuditLogDetailModal;
