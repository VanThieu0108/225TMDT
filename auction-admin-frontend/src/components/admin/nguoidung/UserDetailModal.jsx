const dinhDangTien = (value) => `${Number(value || 0).toLocaleString("vi-VN")} VND`;
const dinhDangNgayGio = (value) => value
  ? new Intl.DateTimeFormat("vi-VN", { dateStyle: "short", timeStyle: "short" }).format(new Date(value))
  : "-";

function HistoryList({ title, items = [], empty = "Chưa có dữ liệu" }) {
  return (
    <section className="user-history-card">
      <h3>{title}</h3>
      <div className="user-history-list">
        {items.length === 0 && <p className="user-empty user-empty--small">{empty}</p>}
        {items.map((item) => (
          <article key={`${title}-${item.id}-${item.thoiGian}`}>
            <div>
              <strong>{item.tieuDe}</strong>
              <p>{item.moTa || item.loai}</p>
              <small>{dinhDangNgayGio(item.thoiGian)}</small>
            </div>
            <span className={`status-pill status-pill--${item.trangThai?.toLowerCase()}`}>{item.trangThai}</span>
            {item.soTien != null && <b>{dinhDangTien(item.soTien)}</b>}
          </article>
        ))}
      </div>
    </section>
  );
}

function ReputationCard({ data }) {
  if (!data) return null;

  const diemTinhToan = data.diemUyTinTinhToan == null ? null : Number(data.diemUyTinTinhToan).toFixed(1);
  const chiSo = [
    ["Điểm hiện tại", Number(data.diemUyTinHienTai || 0).toFixed(1)],
    ["Điểm tính toán", diemTinhToan || "-"],
    ["Thắng đấu giá", data.soLanThangDauGia || 0],
    ["Thanh toán thành công", data.soLanThanhToanThanhCong || 0],
    ["Bị tranh chấp", data.soLanBiTranhChap || 0],
    ["Vi phạm/hủy", data.soLanViPhamHuy || 0],
    ["Số đánh giá", data.soDanhGia || 0],
    ["Điểm đánh giá TB", Number(data.diemDanhGiaTrungBinh || 0).toFixed(1)],
  ];

  return (
    <section className="user-reputation-card">
      <h3>Theo dõi uy tín</h3>
      <div className="user-reputation-grid">
        {chiSo.map(([label, value]) => (
          <div key={label}>
            <span>{label}</span>
            <strong>{value}</strong>
          </div>
        ))}
      </div>
      <HistoryList title="Hành vi liên quan uy tín" items={data.hanhViLienQuan || []} />
    </section>
  );
}

function UserDetailModal({ detail, loading, onClose, onAction }) {
  return (
    <div className="user-modal-backdrop" role="presentation" onMouseDown={onClose}>
      <section className="user-modal" role="dialog" aria-modal="true" onMouseDown={(event) => event.stopPropagation()}>
        <header className="user-modal__header">
          <div>
            <span>Chi tiết người dùng</span>
            <h2>{detail?.thongTin?.hoTen || "Đang tải..."}</h2>
          </div>
          <button type="button" onClick={onClose}>Đóng</button>
        </header>

        {loading && <div className="user-empty">Đang tải chi tiết người dùng...</div>}

        {!loading && detail && (
          <>
            <div className="user-detail-grid">
              <article className="user-profile-card">
                <h3>Thông tin cá nhân</h3>
                <dl>
                  <dt>ID</dt><dd>#{detail.thongTin.maNguoiDung}</dd>
                  <dt>Họ tên</dt><dd>{detail.thongTin.hoTen}</dd>
                  <dt>Email</dt><dd>{detail.thongTin.email}</dd>
                  <dt>Số điện thoại</dt><dd>{detail.thongTin.soDienThoai || "-"}</dd>
                  <dt>Vai trò</dt><dd>{detail.thongTin.vaiTro?.join(", ") || "-"}</dd>
                  <dt>Trạng thái</dt><dd>{detail.thongTin.trangThai}</dd>
                  <dt>Điểm uy tín</dt><dd>{Number(detail.thongTin.diemUyTin || 0).toFixed(1)}</dd>
                  <dt>Ngày tạo</dt><dd>{dinhDangNgayGio(detail.thongTin.ngayTao)}</dd>
                </dl>
              </article>

              <article className="user-balance-card">
                <h3>Số dư & đặt cọc</h3>
                <div className="balance-row">
                  <span>Số dư hiện tại</span>
                  <strong>{dinhDangTien(detail.soDu.soDuTaiKhoan)}</strong>
                </div>
                <div className="balance-row">
                  <span>Số dư đặt cọc</span>
                  <strong>{dinhDangTien(detail.soDu.soDuDatCoc)}</strong>
                </div>
                <div className="balance-row">
                  <span>Escrow đang giữ</span>
                  <strong>{dinhDangTien(detail.soDu.tongDatCocDangGiu)}</strong>
                </div>
                <div className="balance-row">
                  <span>Đặt cọc yêu cầu gần nhất</span>
                  <strong>{dinhDangTien(detail.soDu.datCocYeuCauGanNhat)}</strong>
                </div>
                <p className={detail.soDu.canhBaoThieuDatCoc ? "deposit-alert" : "deposit-ok"}>
                  {detail.soDu.canhBaoThieuDatCoc
                    ? "Cảnh báo: số dư không đủ mức đặt cọc 30% cho hoạt động gần nhất."
                    : "Số dư hiện đáp ứng yêu cầu đặt cọc 30% gần nhất."}
                </p>
              </article>
            </div>

            <div className="user-modal-actions">
              {detail.thongTin.trangThai === "BiKhoa" ? (
                <button type="button" onClick={() => onAction("unlock", detail.thongTin)}>Mở khóa</button>
              ) : (
                <button type="button" onClick={() => onAction("lock", detail.thongTin)}>Khóa tài khoản</button>
              )}
              <button type="button" onClick={() => onAction("reset", detail.thongTin)}>Reset mật khẩu</button>
              <button type="button" className="danger" onClick={() => onAction("delete", detail.thongTin)}>Xóa mềm</button>
            </div>

            <div className="user-history-grid">
              <HistoryList title="Lịch sử đặt cọc" items={detail.lichSuDatCoc} />
              <HistoryList title="Lịch sử đơn hàng" items={detail.lichSuDonHang} />
              <HistoryList title="Lịch sử nạp/rút tiền" items={detail.lichSuNapRut} />
              <HistoryList title="Lịch sử bid" items={detail.lichSuBid} />
              <HistoryList title="Lịch sử giao dịch" items={detail.lichSuGiaoDich} />
              <HistoryList title="Lịch sử tranh chấp" items={detail.lichSuTranhChap} />
              <HistoryList title="Nhật ký hoạt động" items={detail.nhatKyHoatDong} />
            </div>

            <ReputationCard data={detail.uyTin} />
          </>
        )}
      </section>
    </div>
  );
}

export default UserDetailModal;
