import {
  dinhDangNgayGio,
  dinhDangTien,
  lopTrangThaiDatCoc,
  nhanTrangThai,
  nhanTrangThaiDatCoc,
  resolveImageUrl,
  taoLopTrangThai,
} from "./formatters";

function PendingApprovalPanel({ items, loading, onSelect, onApprove, onReject }) {
  if (loading) {
    return <div className="pa-card-grid">{Array.from({ length: 6 }).map((_, index) => <article className="pa-auction-card pa-auction-card--loading" key={index} />)}</div>;
  }

  if (!items.length) {
    return <div className="pa-empty">Không có sản phẩm chờ duyệt.</div>;
  }

  return (
    <div className="pa-card-grid">
      {items.map((item) => {
        const imageUrl = resolveImageUrl(item.duongDanAnh);
        return (
          <article className="pa-auction-card" key={`${item.maSanPham}-${item.maPhienDauGia || "pending"}`}>
            <div className="pa-auction-card__image-wrap">
              {imageUrl ? (
                <img className="pa-auction-card__image" src={imageUrl} alt={item.tenSanPham} loading="lazy" />
              ) : (
                <div className="pa-auction-card__placeholder">Chưa có ảnh</div>
              )}
            </div>

            <div className="pa-auction-card__body">
              <div className="pa-auction-card__head">
                <span>#{item.maSanPham}</span>
                <h3>{item.tenSanPham}</h3>
                <p>{item.tenNguoiBan || "-"} · {item.tenDanhMuc || "-"}</p>
              </div>

              <dl>
                <dt>Ngày đăng ký</dt>
                <dd>{dinhDangNgayGio(item.ngayTao)}</dd>
                <dt>Giá khởi điểm</dt>
                <dd>{item.maPhienDauGia ? dinhDangTien(item.giaKhoiDiem) : "Chưa tạo phiên"}</dd>
                <dt>Bước giá</dt>
                <dd>{item.maPhienDauGia ? dinhDangTien(item.buocGia) : "Chưa tạo phiên"}</dd>
                <dt>Thời gian</dt>
                <dd>{item.maPhienDauGia ? `${dinhDangNgayGio(item.thoiGianBatDau)} - ${dinhDangNgayGio(item.thoiGianKetThuc)}` : "Chưa tạo phiên"}</dd>
                <dt>Trạng thái</dt>
                <dd><span className={taoLopTrangThai(item.trangThaiSanPham)}>{nhanTrangThai(item.trangThaiSanPham)}</span></dd>
                <dt>Đặt cọc</dt>
                <dd><span className={lopTrangThaiDatCoc(item.duDieuKienDatCoc)}>{nhanTrangThaiDatCoc(item.duDieuKienDatCoc)}</span></dd>
              </dl>

              <div className="pa-actions pa-actions--grid">
                <button type="button" onClick={() => onSelect(item.maSanPham)}>Chi tiết</button>
                {item.maPhienDauGia && <button type="button" onClick={() => onApprove(item)} disabled={!item.duDieuKienDatCoc}>Duyệt</button>}
                {item.maPhienDauGia && <button type="button" className="danger" onClick={() => onReject(item)}>Từ chối</button>}
                <button type="button" onClick={() => onSelect(item.maSanPham)}>Sửa</button>
              </div>
            </div>
          </article>
        );
      })}
    </div>
  );
}

export default PendingApprovalPanel;
