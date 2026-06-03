import { useEffect, useMemo, useState } from "react";

const API_ORIGIN = import.meta.env.VITE_API_ORIGIN || "http://localhost:8080";

const NHAN_TRANG_THAI = {
  ChoXuLy: "Chờ xử lý",
  DangXuLy: "Đang xử lý",
  DaXuLy: "Đã xử lý",
  DaHuy: "Đã hủy",
  DangGiu: "Đang giữ",
  DaHoanTra: "Đã hoàn trả",
  DaKhauTru: "Đã khấu trừ",
  DaHoanTien: "Đã hoàn tiền",
  DaGiaiNgan: "Đã giải ngân",
  HoanTien: "Hoàn tiền",
  GiaiNgan: "Giải ngân",
  TuChoi: "Từ chối",
  Khac: "Khác",
  ThanhCong: "Thành công",
  HoanTat: "Hoàn tất",
  BiKhoa: "Bị khóa",
  HoatDong: "Hoạt động",
};

const HANH_DONG = [
  ["HoanTien", "Hoàn tiền cho người mua"],
  ["GiaiNgan", "Giải ngân tiền cho người bán"],
  ["KhauTruDatCocNguoiMua", "Phạt tiền đặt cọc người mua"],
  ["KhauTruDatCocNguoiBan", "Phạt tiền đặt cọc người bán"],
  ["KhoaTaiKhoanNguoiMua", "Khóa tài khoản người mua"],
  ["KhoaTaiKhoanNguoiBan", "Khóa tài khoản người bán"],
  ["TuChoi", "Từ chối khiếu nại"],
  ["Khac", "Khác"],
];

const BEN_VI_PHAM = [
  ["NguoiMuaDung", "Người mua đúng"],
  ["NguoiBanDung", "Người bán đúng"],
  ["NguoiMua", "Người mua vi phạm"],
  ["NguoiBan", "Người bán vi phạm"],
  ["KhongXacDinh", "Không xác định / tự thỏa thuận"],
];

const dinhDangTien = (value) => `${Number(value || 0).toLocaleString("vi-VN")} VND`;
const dinhDangNgayGio = (value) => value
  ? new Intl.DateTimeFormat("vi-VN", { dateStyle: "short", timeStyle: "short" }).format(new Date(value))
  : "-";
const dinhDangTyLe = (value) => value == null ? "-" : `${Number(value).toLocaleString("vi-VN", { maximumFractionDigits: 2 })}%`;
const nhanTrangThai = (value) => NHAN_TRANG_THAI[value] || value || "-";
const chuaXuLy = (value) => !["DaXuLy", "DaHuy"].includes(value);

function InfoGrid({ title, children }) {
  return (
    <section className="dispute-detail-card">
      <h3>{title}</h3>
      <dl>{children}</dl>
    </section>
  );
}

function Row({ label, value }) {
  return (
    <>
      <dt>{label}</dt>
      <dd>{value ?? "-"}</dd>
    </>
  );
}

function UserSummary({ title, user }) {
  if (!user) return null;
  return (
    <InfoGrid title={title}>
      <Row label="Mã" value={`#${user.maNguoiDung}`} />
      <Row label="Họ tên" value={user.hoTen} />
      <Row label="Email" value={user.email} />
      <Row label="SĐT" value={user.soDienThoai} />
      <Row label="Trạng thái" value={nhanTrangThai(user.trangThai)} />
      <Row label="Điểm uy tín" value={Number(user.diemUyTin || 0).toFixed(1)} />
    </InfoGrid>
  );
}

function duongDanTep(path = "") {
  if (!path) return "";
  if (/^https?:\/\//i.test(path)) return path;
  if (path.startsWith("/")) return `${API_ORIGIN}${path}`;
  return `${API_ORIGIN}/${path}`;
}

function loaiMinhChung(path = "") {
  const value = path.toLowerCase();
  if (/\.(png|jpe?g|gif|webp|bmp)$/i.test(value)) return "image";
  if (/\.(mp4|webm|ogg|mov)$/i.test(value)) return "video";
  return "file";
}

function EvidencePreview({ item }) {
  const url = duongDanTep(item.duongDanTep);
  const type = loaiMinhChung(item.duongDanTep);
  return (
    <article>
      <strong>{item.moTa || `Minh chứng #${item.maBangChung}`}</strong>
      {url && type === "image" && <img className="dispute-evidence-media" src={url} alt={item.moTa || "Minh chứng khiếu nại"} onError={(event) => { event.currentTarget.style.display = "none"; }} />}
      {url && type === "video" && (
        <video className="dispute-evidence-media" src={url} controls preload="metadata">
          <track kind="captions" />
        </video>
      )}
      {url ? <a href={url} target="_blank" rel="noreferrer">{item.duongDanTep}</a> : <span>Không có đường dẫn tệp.</span>}
      <span>{type === "file" ? "Tệp/tài liệu" : type === "image" ? "Hình ảnh" : "Video"} - {dinhDangNgayGio(item.ngayTao)}</span>
    </article>
  );
}

function MoneyCard({ label, value, valueText, helper }) {
  return (
    <article className="dispute-money-card">
      <span>{label}</span>
      <strong>{valueText || dinhDangTien(value)}</strong>
      {helper && <small>{helper}</small>}
    </article>
  );
}

function ResolveForm({ detail, resolving, onResolve }) {
  const [form, setForm] = useState({
    hanhDongXuLy: "HoanTien",
    benViPham: "KhongXacDinh",
    ghiChuNoiBo: "",
    soTienHoan: "",
    soTienBoiThuong: "",
    soTienPhiQuanLy: "",
  });

  useEffect(() => {
    setForm((current) => ({
      ...current,
      soTienBoiThuong: detail?.kyQuy?.soTienCoTheBoiThuong ?? "",
      soTienPhiQuanLy: detail?.kyQuy?.phiQuanLyNenTang ?? "",
    }));
  }, [detail?.maTranhChap, detail?.kyQuy?.soTienCoTheBoiThuong, detail?.kyQuy?.phiQuanLyNenTang]);

  const capNhat = (field, value) => setForm((current) => ({ ...current, [field]: value }));
  const toNumberOrNull = (value) => value === "" || value == null ? null : Number(value);
  const batBuocGhiChu = ["KhauTruDatCocNguoiMua", "KhauTruDatCocNguoiBan", "KhoaTaiKhoanNguoiMua", "KhoaTaiKhoanNguoiBan", "TuChoi"].includes(form.hanhDongXuLy);

  const guiXuLy = (event) => {
    event.preventDefault();
    if (batBuocGhiChu && !form.ghiChuNoiBo.trim()) {
      window.alert("Vui lòng nhập ghi chú nội bộ cho hành động này.");
      return;
    }
    const dongY = window.confirm("Bạn có chắc muốn xử lý tranh chấp này không? Hành động này có thể ảnh hưởng đến tiền cọc và trạng thái đơn hàng.");
    if (!dongY) return;
    onResolve(detail.maTranhChap, {
      hanhDongXuLy: form.hanhDongXuLy,
      benViPham: form.benViPham,
      ghiChuNoiBo: form.ghiChuNoiBo,
      soTienHoan: toNumberOrNull(form.soTienHoan),
      soTienBoiThuong: toNumberOrNull(form.soTienBoiThuong),
      soTienPhiQuanLy: toNumberOrNull(form.soTienPhiQuanLy),
    });
  };

  return (
    <form className="dispute-resolve-form" onSubmit={guiXuLy}>
      <h3>Xử lý tranh chấp</h3>
      <div className="dispute-resolve-grid">
        <label>
          Bên đúng / bên vi phạm
          <select value={form.benViPham} onChange={(event) => capNhat("benViPham", event.target.value)}>
            {BEN_VI_PHAM.map(([value, label]) => <option value={value} key={value}>{label}</option>)}
          </select>
        </label>
        <label>
          Hành động xử lý
          <select value={form.hanhDongXuLy} onChange={(event) => capNhat("hanhDongXuLy", event.target.value)}>
            {HANH_DONG.map(([value, label]) => <option value={value} key={value}>{label}</option>)}
          </select>
        </label>
        <label>
          Số tiền hoàn
          <input type="number" min="0" value={form.soTienHoan} onChange={(event) => capNhat("soTienHoan", event.target.value)} placeholder="0" />
        </label>
        <label>
          Bồi thường 20%
          <input type="number" min="0" value={form.soTienBoiThuong} onChange={(event) => capNhat("soTienBoiThuong", event.target.value)} placeholder="0" />
        </label>
        <label>
          Phí quản lý 10%
          <input type="number" min="0" value={form.soTienPhiQuanLy} onChange={(event) => capNhat("soTienPhiQuanLy", event.target.value)} placeholder="0" />
        </label>
        <label className="dispute-resolve-grid__note">
          Ghi chú nội bộ {batBuocGhiChu ? "*" : ""}
          <textarea rows={4} value={form.ghiChuNoiBo} onChange={(event) => capNhat("ghiChuNoiBo", event.target.value)} />
        </label>
      </div>
      <button type="submit" disabled={resolving}>{resolving ? "Đang xử lý..." : "Xác nhận xử lý"}</button>
    </form>
  );
}

function TranhChapDetailModal({ detail, loading, error, resolving, openResolve, onToggleResolve, onClose, onResolve }) {
  const kyQuy = detail?.kyQuy;
  const sanPhamChinh = useMemo(() => detail?.sanPhamPhienDauGia?.[0], [detail]);
  const hienThiFormXuLy = detail && chuaXuLy(detail.trangThai) && openResolve;

  return (
    <div className="dispute-modal-backdrop">
      <section className="dispute-modal">
        <header className="dispute-modal__header">
          <div>
            <span>Chi tiết tranh chấp</span>
            <h2>{detail ? `Tranh chấp #${detail.maTranhChap}` : (loading ? "Đang tải..." : "Không thể tải chi tiết")}</h2>
            {detail && (
              <div className="dispute-modal-meta">
                <span className={`dispute-status dispute-status--${String(detail.trangThai || "").toLowerCase()}`}>{nhanTrangThai(detail.trangThai)}</span>
                <span>Ngày tạo: {dinhDangNgayGio(detail.ngayTao)}</span>
              </div>
            )}
          </div>
          <button type="button" onClick={onClose}>Đóng</button>
        </header>

        <div className="dispute-modal__body">
          {loading && <div className="dispute-table-state"><span /><span /><span /></div>}

          {!loading && error && (
            <div className="dispute-error">
              {error}
            </div>
          )}

          {!loading && detail && (
            <>
              <div className="dispute-detail-grid">
                <InfoGrid title="Thông tin chung">
                  <Row label="Mã tranh chấp" value={`#${detail.maTranhChap}`} />
                  <Row label="Mã đơn hàng" value={`#${detail.maDonHang}`} />
                  <Row label="Người khiếu nại" value={detail.nguoiKhieuNai?.hoTen} />
                  <Row label="Người bị khiếu nại" value={detail.nguoiBiKhieuNai?.hoTen} />
                  <Row label="Lý do" value={detail.lyDo} />
                  <Row label="Trạng thái" value={nhanTrangThai(detail.trangThai)} />
                  <Row label="Ngày xử lý" value={dinhDangNgayGio(detail.ngayXuLy)} />
                  <Row label="Admin xử lý" value={detail.maAdminXuLy ? `#${detail.maAdminXuLy}` : "-"} />
                  <Row label="Kết quả" value={nhanTrangThai(detail.ketQuaXuLy)} />
                  <Row label="Ghi chú nội bộ" value={detail.ghiChuXuLy} />
                </InfoGrid>

                <InfoGrid title="Sản phẩm & phiên đấu giá">
                  <Row label="Tên sản phẩm" value={sanPhamChinh?.tenSanPham} />
                  <Row label="Mã phiên" value={sanPhamChinh?.maPhienDauGia ? `#${sanPhamChinh.maPhienDauGia}` : "-"} />
                  <Row label="Trạng thái phiên" value={nhanTrangThai(sanPhamChinh?.trangThaiPhien)} />
                  <Row label="Giá khởi điểm" value={dinhDangTien(sanPhamChinh?.giaKhoiDiem)} />
                  <Row label="Giá hiện tại" value={dinhDangTien(sanPhamChinh?.giaHienTai)} />
                  <Row label="Giá kết thúc" value={dinhDangTien(sanPhamChinh?.giaKetThuc)} />
                  <Row label="Người thắng" value={sanPhamChinh?.nguoiThangDauGia} />
                  <Row label="Người bán" value={sanPhamChinh?.nguoiBan || detail.nguoiBan?.hoTen} />
                </InfoGrid>
              </div>

              {sanPhamChinh?.anhSanPham && <img className="dispute-product-image" src={duongDanTep(sanPhamChinh.anhSanPham)} alt={sanPhamChinh.tenSanPham} onError={(event) => { event.currentTarget.style.display = "none"; }} />}

              <div className="dispute-detail-grid">
                <UserSummary title="Người mua" user={detail.nguoiMua} />
                <UserSummary title="Người bán" user={detail.nguoiBan} />
              </div>

              <section className="dispute-detail-card dispute-detail-card--wide">
                <h3>Ký quỹ / đặt cọc</h3>
                <div className="dispute-money-grid">
                  <MoneyCard label="Tỷ lệ cọc" valueText={dinhDangTyLe(kyQuy?.tyLeDatCocHienThi ?? 30)} />
                  <MoneyCard label="Tiền cọc yêu cầu" value={kyQuy?.tienCocYeuCau} />
                  <MoneyCard label="Cọc người mua" value={kyQuy?.tienCocNguoiMua} helper={nhanTrangThai(kyQuy?.trangThaiCocNguoiMua)} />
                  <MoneyCard label="Cọc người bán" value={kyQuy?.tienCocNguoiBan} helper={nhanTrangThai(kyQuy?.trangThaiCocNguoiBan)} />
                  <MoneyCard label="Bồi thường 20%" value={kyQuy?.soTienCoTheBoiThuong} />
                  <MoneyCard label="Phí quản lý 10%" value={kyQuy?.phiQuanLyNenTang} />
                </div>
              </section>

              <div className="dispute-detail-grid dispute-detail-grid--three">
                <InfoGrid title="Thanh toán">
                  {(detail.thanhToan || []).map((item) => (
                    <Row key={item.maThanhToan} label={`#${item.maThanhToan}`} value={`${item.phuongThuc || "-"} - ${dinhDangTien(item.soTien)} - ${nhanTrangThai(item.trangThai)} - ${dinhDangNgayGio(item.thoiGianThanhToan)}`} />
                  ))}
                  {(detail.thanhToan || []).length === 0 && <Row label="Dữ liệu" value="Chưa có thanh toán" />}
                </InfoGrid>
                <InfoGrid title="Escrow">
                  {(detail.escrow || []).map((item) => (
                    <Row key={item.maEscrow} label={`#${item.maEscrow}`} value={`${dinhDangTien(item.soTien)} - ${nhanTrangThai(item.trangThai)} - giữ ${dinhDangNgayGio(item.ngayGiuTien)} - trả/giải ngân ${dinhDangNgayGio(item.ngayHoanTien || item.ngayGiaiNgan)}`} />
                  ))}
                  {(detail.escrow || []).length === 0 && <Row label="Dữ liệu" value="Chưa có escrow" />}
                </InfoGrid>
                <InfoGrid title="Vận chuyển">
                  {(detail.vanChuyen || []).map((item) => (
                    <Row key={item.maVanChuyen} label={item.donViVanChuyen || `#${item.maVanChuyen}`} value={`${item.maVanDon || "-"} - ${nhanTrangThai(item.trangThai)} - gửi ${dinhDangNgayGio(item.ngayGui)} - dự kiến ${dinhDangNgayGio(item.ngayGiaoDuKien)} - giao ${dinhDangNgayGio(item.ngayGiaoThanhCong)}`} />
                  ))}
                  {(detail.vanChuyen || []).length === 0 && <Row label="Dữ liệu" value="Chưa có vận chuyển" />}
                </InfoGrid>
              </div>

              <section className="dispute-detail-card dispute-detail-card--wide">
                <h3>Minh chứng tranh chấp</h3>
                <div className="dispute-list">
                  {(detail.bangChung || []).map((item) => <EvidencePreview item={item} key={item.maBangChung} />)}
                  {(detail.bangChung || []).length === 0 && <p className="dispute-empty">Chưa có minh chứng.</p>}
                </div>
              </section>

              <div className="dispute-detail-grid">
                <section className="dispute-detail-card">
                  <h3>Lịch sử giao dịch</h3>
                  <div className="dispute-list">
                    {(detail.lichSuGiaoDich || []).map((item) => (
                      <article key={`${item.nguon}-${item.maGiaoDich}`}>
                        <strong>{item.loaiGiaoDich || item.nguon}</strong>
                        <span>{dinhDangTien(item.soTien)} - {nhanTrangThai(item.trangThai)}</span>
                        <span>{item.noiDung || "-"} - {dinhDangNgayGio(item.thoiGian)}</span>
                      </article>
                    ))}
                    {(detail.lichSuGiaoDich || []).length === 0 && <p className="dispute-empty">Chưa có giao dịch liên quan.</p>}
                  </div>
                </section>

                <section className="dispute-detail-card">
                  <h3>Log hệ thống</h3>
                  <div className="dispute-list">
                    {(detail.nhatKyHeThong || []).map((item) => (
                      <article key={item.maLog}>
                        <strong>{item.hanhDong}</strong>
                        <span>{item.doiTuong} #{item.maDoiTuong || "-"} - {item.noiDungChiTiet || "-"}</span>
                        <span>{dinhDangNgayGio(item.thoiGian)}</span>
                      </article>
                    ))}
                    {(detail.nhatKyHeThong || []).length === 0 && <p className="dispute-empty">Chưa có log hệ thống.</p>}
                  </div>
                </section>
              </div>

              {hienThiFormXuLy && <ResolveForm detail={detail} resolving={resolving} onResolve={onResolve} />}
            </>
          )}
        </div>

        <footer className="dispute-modal__footer">
          <button type="button" onClick={onClose}>Đóng</button>
          {detail && chuaXuLy(detail.trangThai) && (
            <button type="button" onClick={() => onToggleResolve(!openResolve)}>
              {openResolve ? "Ẩn xử lý" : "Xử lý tranh chấp"}
            </button>
          )}
        </footer>
      </section>
    </div>
  );
}

export default TranhChapDetailModal;
