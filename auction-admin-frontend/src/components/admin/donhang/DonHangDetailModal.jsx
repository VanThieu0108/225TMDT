import { useEffect, useMemo, useState } from "react";

const ESCROW_CO_THE_HOAN = new Set(["DangGiu", "ChoHoanTien", "TranhChap"]);
const ESCROW_CO_THE_GIAI_NGAN = new Set(["DangGiu", "ChoGiaiNgan"]);
const DON_HANG_CO_THE_HUY = new Set(["ChoThanhToan", "DaThanhToan", "ChoGiaoHang", "DangGiaoHang", "DangGiao", "DaGiaoHang", "TranhChap"]);
const DON_HANG_DA_THANH_TOAN = new Set(["DaThanhToan", "ChoGiaoHang", "DangGiaoHang", "DangGiao", "DaGiaoHang", "DaGiao", "HoanTat", "HoanThanh", "DaHoanThanh"]);
const THANH_TOAN_THANH_CONG = new Set(["ThanhCong", "DaThanhToan"]);
const TRANG_THAI_CAN_GHI_CHU = new Set(["DaHuy", "HoanTien", "TranhChap"]);

const dinhDangTien = (value) => value == null ? "Chưa có dữ liệu" : `${Number(value).toLocaleString("vi-VN")} VND`;
const dinhDangNgayGio = (value) => value
  ? new Intl.DateTimeFormat("vi-VN", { dateStyle: "short", timeStyle: "short" }).format(new Date(value))
  : "-";
const dinhDangTyLe = (value) => value == null ? "-" : `${Number(value).toLocaleString("vi-VN", { maximumFractionDigits: 2 })}%`;

const labelMacDinh = (value) => value || "Chưa có dữ liệu";
const groupMacDinh = () => "neutral";

function StatusBadge({ value, labelStatus = labelMacDinh, groupStatus = groupMacDinh }) {
  return (
    <span className={`order-status order-status--${groupStatus(value)}`}>
      {labelStatus(value)}
    </span>
  );
}

function InfoGrid({ title, children }) {
  return (
    <section className="order-detail-card">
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

function UserSummary({ title, user, labelStatus, groupStatus }) {
  if (!user) return null;
  return (
    <InfoGrid title={title}>
      <Row label="Mã người dùng" value={`#${user.maNguoiDung}`} />
      <Row label="Họ tên" value={user.hoTen} />
      <Row label="Email" value={user.email} />
      <Row label="Số điện thoại" value={user.soDienThoai} />
      <Row label="Trạng thái" value={<StatusBadge value={user.trangThai} labelStatus={labelStatus} groupStatus={groupStatus} />} />
      <Row label="Điểm uy tín" value={user.diemUyTin == null ? "-" : Number(user.diemUyTin).toFixed(1)} />
    </InfoGrid>
  );
}

function ListSection({ title, items, emptyText, renderItem }) {
  return (
    <section className="order-detail-card order-detail-card--wide">
      <h3>{title}</h3>
      <div className="order-list">
        {items?.length ? items.map(renderItem) : <p className="order-empty order-empty--compact">{emptyText}</p>}
      </div>
    </section>
  );
}

function layTrangThaiThanhToanGanNhat(detail) {
  return detail?.thanhToan?.[0]?.trangThai;
}

function coTheHoanTien(detail) {
  return ESCROW_CO_THE_HOAN.has(detail?.kyQuy?.trangThaiEscrow) || THANH_TOAN_THANH_CONG.has(layTrangThaiThanhToanGanNhat(detail));
}

function coTheHuy(detail) {
  return DON_HANG_CO_THE_HUY.has(detail?.donHang?.trangThai);
}

function coTheGiaiNgan(detail) {
  const trangThaiDonHang = detail?.donHang?.trangThai;
  const trangThaiThanhToan = layTrangThaiThanhToanGanNhat(detail);
  return ESCROW_CO_THE_GIAI_NGAN.has(detail?.kyQuy?.trangThaiEscrow)
    && (DON_HANG_DA_THANH_TOAN.has(trangThaiDonHang) || THANH_TOAN_THANH_CONG.has(trangThaiThanhToan));
}

function DonHangDetailModal({
  detail,
  loading,
  statuses,
  processing,
  initialAction,
  onClose,
  onUpdateStatus,
  onRefund,
  onCancel,
  onUpdateShipping,
  onReleaseEscrow,
  labelStatus = labelMacDinh,
  groupStatus = groupMacDinh,
}) {
  const [activeAction, setActiveAction] = useState(initialAction || "status");
  const [statusForm, setStatusForm] = useState({ trangThaiMoi: "", lyDo: "", ghiChuNoiBo: "" });
  const [refundForm, setRefundForm] = useState({ soTienHoan: "", lyDo: "", ghiChuNoiBo: "" });
  const [cancelForm, setCancelForm] = useState({ lyDo: "", ghiChuNoiBo: "" });
  const [shippingForm, setShippingForm] = useState({
    donViVanChuyen: "",
    maVanDon: "",
    trangThai: "",
    ngayGui: "",
    ngayGiaoDuKien: "",
    ngayGiaoThanhCong: "",
    ghiChuNoiBo: "",
  });
  const [releaseForm, setReleaseForm] = useState({ lyDo: "", ghiChuNoiBo: "" });

  const maDonHang = detail?.donHang?.maDonHang;
  const kyQuy = detail?.kyQuy;
  const vanChuyenGanNhat = detail?.vanChuyen?.[0];
  const trangThaiDonHang = useMemo(() => statuses?.donHang || [], [statuses]);
  const trangThaiVanChuyen = useMemo(() => statuses?.vanChuyen || [], [statuses]);
  const duocHoanTien = coTheHoanTien(detail);
  const duocHuy = coTheHuy(detail);
  const duocGiaiNgan = coTheGiaiNgan(detail);

  useEffect(() => {
    setActiveAction(initialAction || "status");
  }, [initialAction, detail?.donHang?.maDonHang]);

  useEffect(() => {
    setStatusForm({ trangThaiMoi: "", lyDo: "", ghiChuNoiBo: "" });
    setRefundForm({
      soTienHoan: kyQuy?.tongEscrow && Number(kyQuy.tongEscrow) > 0 ? String(kyQuy.tongEscrow) : "",
      lyDo: "",
      ghiChuNoiBo: "",
    });
    setCancelForm({ lyDo: "", ghiChuNoiBo: "" });
    setShippingForm({
      donViVanChuyen: vanChuyenGanNhat?.donViVanChuyen || "",
      maVanDon: vanChuyenGanNhat?.maVanDon || "",
      trangThai: vanChuyenGanNhat?.trangThai || "",
      ngayGui: vanChuyenGanNhat?.ngayGui?.slice(0, 16) || "",
      ngayGiaoDuKien: vanChuyenGanNhat?.ngayGiaoDuKien?.slice(0, 16) || "",
      ngayGiaoThanhCong: vanChuyenGanNhat?.ngayGiaoThanhCong?.slice(0, 16) || "",
      ghiChuNoiBo: "",
    });
    setReleaseForm({ lyDo: "", ghiChuNoiBo: "" });
  }, [detail?.donHang?.maDonHang, kyQuy?.tongEscrow, vanChuyenGanNhat]);

  useEffect(() => {
    if (!detail) return;
    if (activeAction === "refund" && !duocHoanTien) setActiveAction("status");
    if (activeAction === "cancel" && !duocHuy) setActiveAction("status");
    if (activeAction === "release" && !duocGiaiNgan) setActiveAction("status");
  }, [activeAction, detail, duocHoanTien, duocHuy, duocGiaiNgan]);

  const guiCapNhatTrangThai = (event) => {
    event.preventDefault();
    if (!maDonHang || !statusForm.trangThaiMoi) return;
    if (TRANG_THAI_CAN_GHI_CHU.has(statusForm.trangThaiMoi) && !statusForm.lyDo.trim() && !statusForm.ghiChuNoiBo.trim()) return;
    if (!window.confirm(`Xác nhận cập nhật trạng thái đơn hàng #${maDonHang}?`)) return;
    onUpdateStatus(maDonHang, statusForm);
  };

  const guiHoanTien = (event) => {
    event.preventDefault();
    if (!maDonHang || !refundForm.soTienHoan || !duocHoanTien || !refundForm.lyDo.trim()) return;
    if (!window.confirm(`Xác nhận hoàn tiền cho đơn hàng #${maDonHang}?`)) return;
    onRefund(maDonHang, { ...refundForm, soTienHoan: Number(refundForm.soTienHoan) });
  };

  const guiHuyDon = (event) => {
    event.preventDefault();
    if (!maDonHang || !duocHuy || !cancelForm.lyDo.trim()) return;
    if (!window.confirm(`Xác nhận hủy đơn hàng #${maDonHang}?`)) return;
    onCancel(maDonHang, cancelForm);
  };

  const guiCapNhatVanChuyen = (event) => {
    event.preventDefault();
    if (!maDonHang || !shippingForm.trangThai) return;
    if (!window.confirm(`Xác nhận cập nhật vận chuyển cho đơn hàng #${maDonHang}?`)) return;
    onUpdateShipping(maDonHang, shippingForm);
  };

  const guiGiaiNgan = (event) => {
    event.preventDefault();
    if (!maDonHang || !duocGiaiNgan) return;
    if (!window.confirm(`Xác nhận giải ngân escrow cho đơn hàng #${maDonHang}?`)) return;
    onReleaseEscrow(maDonHang, releaseForm);
  };

  return (
    <div className="order-modal-backdrop">
      <section className="order-modal">
        <header className="order-modal__header">
          <div>
            <span>Chi tiết đơn hàng</span>
            <h2>{detail ? `Đơn hàng #${maDonHang}` : "Đang tải..."}</h2>
          </div>
          <button type="button" onClick={onClose}>Đóng</button>
        </header>

        {loading && <div className="order-table-state"><span /><span /><span /></div>}
        {!loading && !detail && <div className="order-empty">Không thể tải chi tiết đơn hàng.</div>}

        {!loading && detail && (
          <>
            <div className="order-modal__body">
              <div className="order-detail-grid">
                <InfoGrid title="Thông tin đơn hàng">
                  <Row label="Mã đơn hàng" value={`#${detail.donHang?.maDonHang}`} />
                  <Row label="Trạng thái" value={<StatusBadge value={detail.donHang?.trangThai} labelStatus={labelStatus} groupStatus={groupStatus} />} />
                  <Row label="Tổng tiền" value={dinhDangTien(detail.donHang?.tongTien)} />
                  <Row label="Người nhận" value={detail.donHang?.tenNguoiNhan} />
                  <Row label="Số điện thoại" value={detail.donHang?.soDienThoai} />
                  <Row label="Địa chỉ nhận hàng" value={detail.donHang?.diaChi} />
                  <Row label="Ngày đặt hàng" value={dinhDangNgayGio(detail.donHang?.ngayDatHang)} />
                  <Row label="Ngày cập nhật" value={dinhDangNgayGio(detail.donHang?.ngayCapNhat)} />
                </InfoGrid>

                <UserSummary title="Người mua" user={detail.nguoiMua} labelStatus={labelStatus} groupStatus={groupStatus} />
                <UserSummary title="Người bán" user={detail.nguoiBan} labelStatus={labelStatus} groupStatus={groupStatus} />
              </div>

              <ListSection
                title="Sản phẩm"
                items={detail.sanPhamPhienDauGia}
                emptyText="Chưa có sản phẩm liên quan."
                renderItem={(item) => (
                  <article key={`${item.maChiTiet}-${item.maPhienDauGia}`} className="order-product-item">
                    {item.anhSanPham && <img src={item.anhSanPham} alt={item.tenSanPham || "Sản phẩm"} />}
                    <div>
                      <strong>{item.tenSanPham || "Chưa có tên sản phẩm"}</strong>
                      <span>Mã phiên đấu giá: #{item.maPhienDauGia} | Trạng thái phiên: {labelStatus(item.trangThaiPhien)}</span>
                      <span>Giá khởi điểm: {dinhDangTien(item.giaKhoiDiem)} | Giá hiện tại: {dinhDangTien(item.giaHienTai)} | Giá kết thúc: {dinhDangTien(item.giaKetThuc)}</span>
                      <span>Số lượng: {item.soLuong ?? "-"} | Đơn giá: {dinhDangTien(item.donGia)} | Người thắng: {item.nguoiThangDauGia || "Chưa có dữ liệu"}</span>
                    </div>
                  </article>
                )}
              />

              <section className="order-detail-card order-detail-card--wide order-escrow-card">
                <h3>Escrow/ký quỹ</h3>
                <dl>
                  <Row label="Giá trị cơ sở" value={dinhDangTien(kyQuy?.giaTriCoSo ?? detail.donHang?.tongTien)} />
                  <Row label="Tỷ lệ đặt cọc" value={dinhDangTyLe(kyQuy?.tyLeDatCocHienThi ?? kyQuy?.tyLeDatCocMongMuon ?? 30)} />
                  <Row label="Tiền cọc yêu cầu" value={dinhDangTien(kyQuy?.tienCocYeuCau)} />
                  <Row label="Cọc người mua" value={<>{dinhDangTien(kyQuy?.tienCocNguoiMua)} <StatusBadge value={kyQuy?.trangThaiCocNguoiMua} labelStatus={labelStatus} groupStatus={groupStatus} /></>} />
                  <Row label="Cọc người bán" value={<>{dinhDangTien(kyQuy?.tienCocNguoiBan)} <StatusBadge value={kyQuy?.trangThaiCocNguoiBan} labelStatus={labelStatus} groupStatus={groupStatus} /></>} />
                  <Row label="Escrow đang giữ" value={<>{dinhDangTien(kyQuy?.tongEscrow)} <StatusBadge value={kyQuy?.trangThaiEscrow} labelStatus={labelStatus} groupStatus={groupStatus} /></>} />
                  <Row label="Bồi thường" value={dinhDangTien(kyQuy?.soTienCoTheBoiThuong)} />
                  <Row label="Phí quản lý" value={dinhDangTien(kyQuy?.phiQuanLyNenTang)} />
                </dl>
                {!kyQuy && <p className="order-empty order-empty--compact">Chưa có dữ liệu đặt cọc.</p>}
              </section>

              <div className="order-detail-grid order-detail-grid--three">
                <ListSection
                  title="Thanh toán"
                  items={detail.thanhToan}
                  emptyText="Chưa có thanh toán liên quan."
                  renderItem={(item) => (
                    <article key={item.maThanhToan}>
                      <strong>Thanh toán #{item.maThanhToan}</strong>
                      <span>Phương thức: {item.phuongThuc || "-"} | Số tiền: {dinhDangTien(item.soTien)}</span>
                      <span><StatusBadge value={item.trangThai} labelStatus={labelStatus} groupStatus={groupStatus} /> | Thời gian: {dinhDangNgayGio(item.thoiGianThanhToan || item.ngayTao)}</span>
                    </article>
                  )}
                />
                <ListSection
                  title="Lịch sử escrow"
                  items={detail.escrow}
                  emptyText="Chưa có escrow liên quan."
                  renderItem={(item) => (
                    <article key={item.maEscrow}>
                      <strong>Escrow #{item.maEscrow}</strong>
                      <span>{dinhDangTien(item.soTien)} | <StatusBadge value={item.trangThai} labelStatus={labelStatus} groupStatus={groupStatus} /></span>
                      <span>Giữ tiền: {dinhDangNgayGio(item.ngayGiuTien)} | Giải ngân: {dinhDangNgayGio(item.ngayGiaiNgan)} | Hoàn tiền: {dinhDangNgayGio(item.ngayHoanTien)}</span>
                      {item.ghiChu && <span>Ghi chú: {item.ghiChu}</span>}
                    </article>
                  )}
                />
                <ListSection
                  title="Theo dõi vận chuyển"
                  items={detail.vanChuyen}
                  emptyText="Chưa có thông tin vận chuyển."
                  renderItem={(item) => (
                    <article key={item.maVanChuyen}>
                      <strong>Vận chuyển #{item.maVanChuyen}</strong>
                      <span>Đơn vị: {item.donViVanChuyen || "-"} | Mã vận đơn: {item.maVanDon || "-"}</span>
                      <span><StatusBadge value={item.trangThai} labelStatus={labelStatus} groupStatus={groupStatus} /> | Ngày gửi: {dinhDangNgayGio(item.ngayGui)}</span>
                      <span>Dự kiến giao: {dinhDangNgayGio(item.ngayGiaoDuKien)} | Giao thành công: {dinhDangNgayGio(item.ngayGiaoThanhCong)}</span>
                    </article>
                  )}
                />
              </div>

              <div className="order-detail-grid">
                <ListSection
                  title="Lịch sử giao dịch thanh toán"
                  items={detail.giaoDichThanhToan}
                  emptyText="Chưa có lịch sử giao dịch."
                  renderItem={(item) => (
                    <article key={item.maGiaoDich}>
                      <strong>Giao dịch #{item.maGiaoDich}</strong>
                      <span>Mã cổng: {item.maGiaoDichCong || "-"} | Số tiền: {dinhDangTien(item.soTien)}</span>
                      <span><StatusBadge value={item.trangThai} labelStatus={labelStatus} groupStatus={groupStatus} /> | Nội dung: {item.noiDung || "-"} | Thời gian: {dinhDangNgayGio(item.thoiGian)}</span>
                    </article>
                  )}
                />
                <ListSection
                  title="Lịch sử giao dịch ví"
                  items={detail.giaoDichViNguoiDung}
                  emptyText="Chưa có lịch sử giao dịch."
                  renderItem={(item) => (
                    <article key={item.maGiaoDichVi}>
                      <strong>{item.loaiGiaoDich || "Giao dịch ví"} #{item.maGiaoDichVi}</strong>
                      <span>Số tiền: {dinhDangTien(item.soTien)} | Số dư sau giao dịch: {dinhDangTien(item.soDuSauGiaoDich)}</span>
                      <span><StatusBadge value={item.trangThai} labelStatus={labelStatus} groupStatus={groupStatus} /> | Nội dung: {item.noiDung || "-"} | Ngày tạo: {dinhDangNgayGio(item.ngayTao)}</span>
                    </article>
                  )}
                />
              </div>

              <div className="order-detail-grid">
                <ListSection
                  title="Tranh chấp"
                  items={detail.tranhChap}
                  emptyText="Chưa có tranh chấp liên quan."
                  renderItem={(item) => (
                    <article key={item.maTranhChap}>
                      <strong>Tranh chấp #{item.maTranhChap}</strong>
                      <span>Người khiếu nại: {item.nguoiKhieuNai || "-"} | Người bị khiếu nại: {item.nguoiBiKhieuNai || "-"}</span>
                      <span>Lý do: {item.lyDo || "-"}</span>
                      <span><StatusBadge value={item.trangThai} labelStatus={labelStatus} groupStatus={groupStatus} /> | Kết quả: {item.ketQuaXuLy || "Chưa có kết quả"} | Ngày tạo: {dinhDangNgayGio(item.ngayTao)}</span>
                    </article>
                  )}
                />
                <ListSection
                  title="Log hệ thống"
                  items={detail.nhatKyHeThong}
                  emptyText="Chưa có log hệ thống."
                  renderItem={(item) => (
                    <article key={item.maLog}>
                      <strong>{item.hanhDong}</strong>
                      <span>{item.noiDungChiTiet || item.doiTuong}</span>
                      <span>{dinhDangNgayGio(item.thoiGian)}</span>
                    </article>
                  )}
                />
              </div>
            </div>

            <section className="order-action-panel">
              <div className="order-action-tabs">
                <button type="button" className={activeAction === "status" ? "is-active" : ""} onClick={() => setActiveAction("status")}>Cập nhật trạng thái</button>
                <button type="button" className={activeAction === "shipping" ? "is-active" : ""} onClick={() => setActiveAction("shipping")}>Cập nhật vận chuyển</button>
                <button type="button" disabled={!duocHuy} className={activeAction === "cancel" ? "is-active" : ""} onClick={() => setActiveAction("cancel")}>Hủy đơn</button>
                <button type="button" disabled={!duocHoanTien} className={activeAction === "refund" ? "is-active" : ""} onClick={() => setActiveAction("refund")}>Hoàn tiền</button>
                <button type="button" disabled={!duocGiaiNgan} className={activeAction === "release" ? "is-active" : ""} onClick={() => setActiveAction("release")}>Giải ngân escrow</button>
              </div>

              {activeAction === "status" && (
                <form className="order-action-form" onSubmit={guiCapNhatTrangThai}>
                  <label>
                    <span>Trạng thái mới</span>
                    <select value={statusForm.trangThaiMoi} onChange={(event) => setStatusForm((current) => ({ ...current, trangThaiMoi: event.target.value }))} required>
                      <option value="">Chọn trạng thái</option>
                      {trangThaiDonHang.map((item) => <option value={item} key={item}>{labelStatus(item)}</option>)}
                    </select>
                  </label>
                  <label>
                    <span>Lý do</span>
                    <input value={statusForm.lyDo} onChange={(event) => setStatusForm((current) => ({ ...current, lyDo: event.target.value }))} required={TRANG_THAI_CAN_GHI_CHU.has(statusForm.trangThaiMoi)} />
                  </label>
                  <label className="order-action-form__note">
                    <span>Ghi chú nội bộ</span>
                    <textarea rows={3} value={statusForm.ghiChuNoiBo} onChange={(event) => setStatusForm((current) => ({ ...current, ghiChuNoiBo: event.target.value }))} />
                  </label>
                  <button type="submit" disabled={processing}>{processing ? "Đang xử lý..." : "Xác nhận cập nhật"}</button>
                </form>
              )}

              {activeAction === "shipping" && (
                <form className="order-action-form" onSubmit={guiCapNhatVanChuyen}>
                  <label><span>Đơn vị vận chuyển</span><input value={shippingForm.donViVanChuyen} onChange={(event) => setShippingForm((current) => ({ ...current, donViVanChuyen: event.target.value }))} /></label>
                  <label><span>Mã vận đơn</span><input value={shippingForm.maVanDon} onChange={(event) => setShippingForm((current) => ({ ...current, maVanDon: event.target.value }))} /></label>
                  <label>
                    <span>Trạng thái vận chuyển</span>
                    <select value={shippingForm.trangThai} onChange={(event) => setShippingForm((current) => ({ ...current, trangThai: event.target.value }))} required>
                      <option value="">Chọn trạng thái</option>
                      {Array.from(new Set([...trangThaiVanChuyen, "ChoLayHang", "DangGiaoHang", "DaGiaoHang"])).map((item) => <option value={item} key={item}>{labelStatus(item)}</option>)}
                    </select>
                  </label>
                  <label><span>Ngày gửi</span><input type="datetime-local" value={shippingForm.ngayGui} onChange={(event) => setShippingForm((current) => ({ ...current, ngayGui: event.target.value }))} /></label>
                  <label><span>Ngày giao dự kiến</span><input type="datetime-local" value={shippingForm.ngayGiaoDuKien} onChange={(event) => setShippingForm((current) => ({ ...current, ngayGiaoDuKien: event.target.value }))} /></label>
                  <label><span>Ngày giao thành công</span><input type="datetime-local" value={shippingForm.ngayGiaoThanhCong} onChange={(event) => setShippingForm((current) => ({ ...current, ngayGiaoThanhCong: event.target.value }))} /></label>
                  <label className="order-action-form__note"><span>Ghi chú nội bộ</span><textarea rows={3} value={shippingForm.ghiChuNoiBo} onChange={(event) => setShippingForm((current) => ({ ...current, ghiChuNoiBo: event.target.value }))} /></label>
                  <button type="submit" disabled={processing}>{processing ? "Đang xử lý..." : "Xác nhận cập nhật vận chuyển"}</button>
                </form>
              )}

              {activeAction === "cancel" && (
                <form className="order-action-form" onSubmit={guiHuyDon}>
                  <label>
                    <span>Lý do hủy</span>
                    <input value={cancelForm.lyDo} onChange={(event) => setCancelForm((current) => ({ ...current, lyDo: event.target.value }))} required />
                  </label>
                  <label className="order-action-form__note">
                    <span>Ghi chú nội bộ</span>
                    <textarea rows={3} value={cancelForm.ghiChuNoiBo} onChange={(event) => setCancelForm((current) => ({ ...current, ghiChuNoiBo: event.target.value }))} />
                  </label>
                  <button type="submit" disabled={processing || !duocHuy}>{processing ? "Đang xử lý..." : "Xác nhận hủy đơn"}</button>
                </form>
              )}

              {activeAction === "refund" && (
                <form className="order-action-form" onSubmit={guiHoanTien}>
                  <label>
                    <span>Số tiền hoàn</span>
                    <input type="number" min="1" max={kyQuy?.tongEscrow || undefined} value={refundForm.soTienHoan} onChange={(event) => setRefundForm((current) => ({ ...current, soTienHoan: event.target.value }))} required />
                  </label>
                  <label>
                    <span>Lý do hoàn tiền</span>
                    <input value={refundForm.lyDo} onChange={(event) => setRefundForm((current) => ({ ...current, lyDo: event.target.value }))} required />
                  </label>
                  <label className="order-action-form__note">
                    <span>Ghi chú nội bộ</span>
                    <textarea rows={3} value={refundForm.ghiChuNoiBo} onChange={(event) => setRefundForm((current) => ({ ...current, ghiChuNoiBo: event.target.value }))} />
                  </label>
                  <button type="submit" disabled={processing || !duocHoanTien}>{processing ? "Đang xử lý..." : "Xác nhận hoàn tiền"}</button>
                </form>
              )}

              {activeAction === "release" && (
                <form className="order-action-form" onSubmit={guiGiaiNgan}>
                  <label>
                    <span>Lý do</span>
                    <input value={releaseForm.lyDo} onChange={(event) => setReleaseForm((current) => ({ ...current, lyDo: event.target.value }))} />
                  </label>
                  <label className="order-action-form__note">
                    <span>Ghi chú nội bộ</span>
                    <textarea rows={3} value={releaseForm.ghiChuNoiBo} onChange={(event) => setReleaseForm((current) => ({ ...current, ghiChuNoiBo: event.target.value }))} />
                  </label>
                  <button type="submit" disabled={processing || !duocGiaiNgan}>{processing ? "Đang xử lý..." : "Xác nhận giải ngân"}</button>
                </form>
              )}
            </section>
          </>
        )}
      </section>
    </div>
  );
}

export default DonHangDetailModal;
