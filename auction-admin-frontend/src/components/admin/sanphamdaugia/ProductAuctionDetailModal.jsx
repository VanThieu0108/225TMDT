import { useEffect, useMemo, useState } from "react";
import BidHistoryTable from "./BidHistoryTable";
import {
  dinhDangNgayGio,
  dinhDangTien,
  dinhDangTyLe,
  lopTrangThaiDatCoc,
  nhanTrangThai,
  nhanTrangThaiDatCoc,
  resolveImageUrl,
  sangInputDatetime,
  taoLopTrangThai,
  tuInputDatetime,
} from "./formatters";

const productFormRong = { tenSanPham: "", moTa: "", tinhTrang: "", maDanhMuc: "" };
const auctionFormRong = { giaKhoiDiem: "", buocGia: "", giaMuaNgay: "", thoiGianBatDau: "", thoiGianKetThuc: "" };

const coTheSuaPhien = (detail) => detail?.maPhienDauGia && detail.trangThaiPhien !== "DaKetThuc" && detail.trangThaiPhien !== "DaHuy";
const coTheDuyet = (detail) => detail?.maPhienDauGia && detail.trangThaiDuyet === "ChoDuyet";
const coTheTuChoi = (detail) => detail?.maPhienDauGia && detail.trangThaiDuyet === "ChoDuyet";
const coTheHuy = (detail) => detail?.maPhienDauGia && ["SapDienRa", "DangDienRa"].includes(detail.trangThaiPhien);

function ProductAuctionDetailModal({
  detail,
  bids,
  loading,
  bidsLoading,
  categories,
  onClose,
  onSaveProduct,
  onSaveAuction,
  onApprove,
  onReject,
  onCancel,
}) {
  const [productForm, setProductForm] = useState(productFormRong);
  const [auctionForm, setAuctionForm] = useState(auctionFormRong);
  const [productError, setProductError] = useState("");
  const [auctionError, setAuctionError] = useState("");

  useEffect(() => {
    if (!detail) return;
    setProductForm({
      tenSanPham: detail.tenSanPham || "",
      moTa: detail.moTa || "",
      tinhTrang: detail.tinhTrang || "",
      maDanhMuc: detail.maDanhMuc || "",
    });
    setAuctionForm({
      giaKhoiDiem: detail.giaKhoiDiem ?? "",
      buocGia: detail.buocGia ?? "",
      giaMuaNgay: detail.giaMuaNgay ?? "",
      thoiGianBatDau: sangInputDatetime(detail.thoiGianBatDau),
      thoiGianKetThuc: sangInputDatetime(detail.thoiGianKetThuc),
    });
    setProductError("");
    setAuctionError("");
  }, [detail]);

  const suaPhien = useMemo(() => coTheSuaPhien(detail), [detail]);
  const hinhAnh = useMemo(
    () => (detail?.hinhAnh || []).map(resolveImageUrl).filter(Boolean),
    [detail?.hinhAnh],
  );

  const capNhatSanPham = (field, value) => setProductForm((current) => ({ ...current, [field]: value }));
  const capNhatPhien = (field, value) => setAuctionForm((current) => ({ ...current, [field]: value }));

  const xuLyLuuSanPham = (event) => {
    event.preventDefault();
    if (!detail) return;
    if (!productForm.tenSanPham.trim()) {
      setProductError("Tên sản phẩm không được để trống.");
      return;
    }
    setProductError("");
    onSaveProduct(detail.maSanPham, {
      tenSanPham: productForm.tenSanPham.trim(),
      moTa: productForm.moTa.trim(),
      tinhTrang: productForm.tinhTrang.trim(),
      maDanhMuc: productForm.maDanhMuc === "" ? null : Number(productForm.maDanhMuc),
    });
  };

  const xuLyLuuPhien = (event) => {
    event.preventDefault();
    if (!detail?.maPhienDauGia) return;
    const giaKhoiDiem = auctionForm.giaKhoiDiem === "" ? null : Number(auctionForm.giaKhoiDiem);
    const buocGia = auctionForm.buocGia === "" ? null : Number(auctionForm.buocGia);
    const giaMuaNgay = auctionForm.giaMuaNgay === "" ? null : Number(auctionForm.giaMuaNgay);
    if (giaKhoiDiem !== null && giaKhoiDiem <= 0) {
      setAuctionError("Giá khởi điểm phải lớn hơn 0.");
      return;
    }
    if (buocGia !== null && buocGia <= 0) {
      setAuctionError("Bước giá phải lớn hơn 0.");
      return;
    }
    if (giaMuaNgay !== null && giaMuaNgay <= 0) {
      setAuctionError("Giá mua ngay phải lớn hơn 0.");
      return;
    }
    const batDau = tuInputDatetime(auctionForm.thoiGianBatDau);
    const ketThuc = tuInputDatetime(auctionForm.thoiGianKetThuc);
    if (batDau && ketThuc && new Date(batDau) >= new Date(ketThuc)) {
      setAuctionError("Thời gian kết thúc phải sau thời gian bắt đầu.");
      return;
    }
    setAuctionError("");
    onSaveAuction(detail.maPhienDauGia, {
      giaKhoiDiem,
      buocGia,
      giaMuaNgay,
      thoiGianBatDau: batDau,
      thoiGianKetThuc: ketThuc,
    });
  };

  return (
    <div className="pa-modal-backdrop">
      <section className="pa-modal">
        <header className="pa-modal__header">
          <div>
            <span>Chi tiết sản phẩm</span>
            <h2>{detail?.tenSanPham || "Đang tải..."}</h2>
          </div>
          <button type="button" onClick={onClose}>Đóng</button>
        </header>

        {loading || !detail ? (
          <div className="pa-table-state"><span /><span /><span /></div>
        ) : (
          <div className="pa-detail-grid">
            <section className="pa-detail-card">
              <h3>Thông tin sản phẩm</h3>
              <div className="pa-image-strip">
                {hinhAnh.length
                  ? hinhAnh.map((src) => <img src={src} alt={detail.tenSanPham} key={src} />)
                  : <div>Chưa có ảnh</div>}
              </div>
              <dl>
                <dt>Mã sản phẩm</dt>
                <dd>#{detail.maSanPham}</dd>
                <dt>Danh mục</dt>
                <dd>{detail.tenDanhMuc || "-"}</dd>
                <dt>Người bán</dt>
                <dd>{detail.tenNguoiBan || "-"} - {detail.emailNguoiBan || "-"}</dd>
                <dt>Số điện thoại</dt>
                <dd>{detail.soDienThoaiNguoiBan || "-"}</dd>
                <dt>Ngày tạo</dt>
                <dd>{dinhDangNgayGio(detail.ngayTao)}</dd>
                <dt>Tình trạng</dt>
                <dd>{detail.tinhTrang || "Chưa thiết lập"}</dd>
                <dt>Trạng thái</dt>
                <dd><span className={taoLopTrangThai(detail.trangThaiSanPham)}>{nhanTrangThai(detail.trangThaiSanPham)}</span></dd>
                <dt>Mô tả</dt>
                <dd>{detail.moTa || "-"}</dd>
              </dl>
            </section>

            <section className="pa-detail-card">
              <h3>Thông tin phiên đấu giá</h3>
              <dl>
                <dt>Mã phiên</dt>
                <dd>{detail.maPhienDauGia ? `#${detail.maPhienDauGia}` : "Chưa tạo phiên"}</dd>
                <dt>Giá khởi điểm</dt>
                <dd>{detail.maPhienDauGia ? dinhDangTien(detail.giaKhoiDiem) : "Chưa tạo phiên"}</dd>
                <dt>Giá hiện tại</dt>
                <dd>{detail.maPhienDauGia ? dinhDangTien(detail.giaHienTai) : "Chưa tạo phiên"}</dd>
                <dt>Giá mua ngay</dt>
                <dd>{detail.maPhienDauGia ? dinhDangTien(detail.giaMuaNgay) : "Chưa tạo phiên"}</dd>
                <dt>Bước giá</dt>
                <dd>{detail.maPhienDauGia ? dinhDangTien(detail.buocGia) : "Chưa tạo phiên"}</dd>
                <dt>Bắt đầu</dt>
                <dd>{detail.maPhienDauGia ? dinhDangNgayGio(detail.thoiGianBatDau) : "Chưa tạo phiên"}</dd>
                <dt>Kết thúc</dt>
                <dd>{detail.maPhienDauGia ? dinhDangNgayGio(detail.thoiGianKetThuc) : "Chưa tạo phiên"}</dd>
                <dt>Trạng thái phiên</dt>
                <dd><span className={taoLopTrangThai(detail.trangThaiPhien || "ChoDuyet")}>{nhanTrangThai(detail.trangThaiPhien || "ChoDuyet")}</span></dd>
                <dt>Trạng thái duyệt</dt>
                <dd><span className={taoLopTrangThai(detail.trangThaiDuyet || detail.trangThaiSanPham)}>{nhanTrangThai(detail.trangThaiDuyet || detail.trangThaiSanPham)}</span></dd>
                <dt>Bid / người tham gia</dt>
                <dd>{detail.soLuotTraGia || 0} / {detail.soNguoiThamGia || 0}</dd>
                <dt>Lý do từ chối</dt>
                <dd>{detail.lyDoTuChoi || "-"}</dd>
              </dl>
              <div className="pa-actions">
                {coTheDuyet(detail) && (
                  <button type="button" disabled={!detail.duDieuKienDatCoc} onClick={() => onApprove(detail)}>Duyệt</button>
                )}
                {coTheTuChoi(detail) && (
                  <button type="button" className="danger" onClick={() => onReject(detail)}>Từ chối</button>
                )}
                {coTheHuy(detail) && (
                  <button type="button" className="warning" onClick={() => onCancel(detail)}>Hủy phiên</button>
                )}
              </div>
            </section>

            <section className="pa-detail-card">
              <h3>Điều kiện đặt cọc người bán</h3>
              <dl>
                <dt>Số tiền đang giữ</dt>
                <dd>{dinhDangTien(detail.soDuNguoiBan, "0")}</dd>
                <dt>Tiền đặt cọc yêu cầu</dt>
                <dd>{dinhDangTien(detail.tienDatCocYeuCau)}</dd>
                <dt>Tỷ lệ đặt cọc</dt>
                <dd>{dinhDangTyLe(detail.tyLeDatCoc)}</dd>
                <dt>Trạng thái</dt>
                <dd>
                  <span className={lopTrangThaiDatCoc(detail.duDieuKienDatCoc)}>
                    {nhanTrangThaiDatCoc(detail.duDieuKienDatCoc)}
                  </span>
                </dd>
              </dl>
            </section>

            <form className="pa-detail-card pa-edit-form" onSubmit={xuLyLuuSanPham}>
              <h3>Chỉnh sửa sản phẩm</h3>
              <label>Tên sản phẩm</label>
              <input value={productForm.tenSanPham} onChange={(event) => capNhatSanPham("tenSanPham", event.target.value)} />
              <label>Tình trạng</label>
              <input value={productForm.tinhTrang} onChange={(event) => capNhatSanPham("tinhTrang", event.target.value)} />
              <label>Danh mục</label>
              <select value={productForm.maDanhMuc} onChange={(event) => capNhatSanPham("maDanhMuc", event.target.value)}>
                <option value="">Giữ nguyên</option>
                {(categories || []).map((item) => <option value={item.maDanhMuc} key={item.maDanhMuc}>{item.tenDanhMuc}</option>)}
              </select>
              <label>Mô tả</label>
              <textarea rows={4} value={productForm.moTa} onChange={(event) => capNhatSanPham("moTa", event.target.value)} />
              {productError && <p className="pa-error-text">{productError}</p>}
              <button type="submit">Lưu sản phẩm</button>
            </form>

            <form className="pa-detail-card pa-edit-form" onSubmit={xuLyLuuPhien}>
              <h3>Chỉnh sửa phiên đấu giá</h3>
              {!detail.maPhienDauGia && <p className="pa-note">Sản phẩm này chưa có phiên đấu giá. Bạn vẫn có thể chỉnh sửa thông tin sản phẩm ở khung bên trái.</p>}
              <label>Giá khởi điểm</label>
              <input type="number" min="0" step="1000" value={auctionForm.giaKhoiDiem} disabled={!suaPhien} onChange={(event) => capNhatPhien("giaKhoiDiem", event.target.value)} />
              <label>Bước giá</label>
              <input type="number" min="0" step="1000" value={auctionForm.buocGia} disabled={!suaPhien} onChange={(event) => capNhatPhien("buocGia", event.target.value)} />
              <label>Giá mua ngay</label>
              <input type="number" min="0" step="1000" value={auctionForm.giaMuaNgay} disabled={!suaPhien} onChange={(event) => capNhatPhien("giaMuaNgay", event.target.value)} />
              <label>Thời gian bắt đầu</label>
              <input type="datetime-local" value={auctionForm.thoiGianBatDau} disabled={!suaPhien} onChange={(event) => capNhatPhien("thoiGianBatDau", event.target.value)} />
              <label>Thời gian kết thúc</label>
              <input type="datetime-local" value={auctionForm.thoiGianKetThuc} disabled={!suaPhien} onChange={(event) => capNhatPhien("thoiGianKetThuc", event.target.value)} />
              {auctionError && <p className="pa-error-text">{auctionError}</p>}
              <button type="submit" disabled={!suaPhien}>Lưu phiên</button>
            </form>

            <section className="pa-detail-card pa-detail-card--wide">
              <h3>Lịch sử bid</h3>
              <BidHistoryTable bids={bids} loading={bidsLoading} />
            </section>
          </div>
        )}
      </section>
    </div>
  );
}

export default ProductAuctionDetailModal;
