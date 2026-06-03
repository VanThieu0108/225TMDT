import {
  dinhDangNgayGio,
  dinhDangTien,
  khongCoPhien,
  lopTrangThaiDatCoc,
  nhanTrangThai,
  nhanTrangThaiDatCoc,
  resolveImageUrl,
  taoLopTrangThai,
} from "./formatters";

const coTheDuyet = (item) => item.maPhienDauGia && item.trangThaiDuyet === "ChoDuyet";
const coTheTuChoi = (item) => item.maPhienDauGia && item.trangThaiDuyet === "ChoDuyet";
const coTheSua = (item) => item.trangThaiPhien !== "DangDienRa" && item.trangThaiPhien !== "DaKetThuc";
const coTheHuy = (item) => item.maPhienDauGia && ["SapDienRa", "DangDienRa"].includes(item.trangThaiPhien);

function ProductAuctionTable({ items, loading, onSelect, onReject, onApprove, onCancel }) {
  if (loading) {
    return <div className="pa-card-grid">{Array.from({ length: 6 }).map((_, index) => <article className="pa-auction-card pa-auction-card--loading" key={index} />)}</div>;
  }

  if (!items.length) {
    return <div className="pa-empty">Không có sản phẩm/phiên đấu giá phù hợp.</div>;
  }

  return (
    <div className="pa-card-grid">
      {items.map((item) => {
        const imageUrl = resolveImageUrl(item.duongDanAnh);
        const khongCo = khongCoPhien(item);
        return (
          <article className="pa-auction-card" key={`${item.maSanPham}-${item.maPhienDauGia || "sp"}`}>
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
                <dd>{khongCo ? "Chưa tạo phiên" : dinhDangTien(item.giaKhoiDiem)}</dd>

                <dt>Bước giá</dt>
                <dd>{khongCo ? "Chưa tạo phiên" : dinhDangTien(item.buocGia)}</dd>

                <dt>Thời gian</dt>
                <dd>
                  {khongCo
                    ? "Chưa tạo phiên"
                    : `${dinhDangNgayGio(item.thoiGianBatDau)} - ${dinhDangNgayGio(item.thoiGianKetThuc)}`}
                </dd>

                <dt>Trạng thái</dt>
                <dd>
                  <span className={taoLopTrangThai(item.trangThaiPhien || item.trangThaiSanPham)}>
                    {nhanTrangThai(item.trangThaiPhien || item.trangThaiSanPham || "ChoDuyet")}
                  </span>
                </dd>

                <dt>Duyệt</dt>
                <dd>
                  <span className={taoLopTrangThai(item.trangThaiDuyet || item.trangThaiSanPham)}>
                    {nhanTrangThai(item.trangThaiDuyet || item.trangThaiSanPham)}
                  </span>
                </dd>

                <dt>Đặt cọc</dt>
                <dd>
                  <span className={lopTrangThaiDatCoc(item.duDieuKienDatCoc)}>
                    {nhanTrangThaiDatCoc(item.duDieuKienDatCoc)}
                  </span>
                </dd>
              </dl>

              <div className="pa-actions pa-actions--grid">
                <button type="button" onClick={() => onSelect(item.maSanPham)}>Chi tiết</button>
                {coTheDuyet(item) && <button type="button" onClick={() => onApprove(item)} disabled={!item.duDieuKienDatCoc}>Duyệt</button>}
                {coTheTuChoi(item) && <button type="button" className="danger" onClick={() => onReject(item)}>Từ chối</button>}
                {coTheSua(item) && <button type="button" onClick={() => onSelect(item.maSanPham)}>Sửa</button>}
                {coTheHuy(item) && <button type="button" className="warning" onClick={() => onCancel(item)}>Hủy phiên</button>}
              </div>
            </div>
          </article>
        );
      })}
    </div>
  );
}

export default ProductAuctionTable;
