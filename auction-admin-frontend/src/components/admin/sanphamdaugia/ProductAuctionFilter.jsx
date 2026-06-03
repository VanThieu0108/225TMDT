import { nhanTrangThai } from "./formatters";

function ProductAuctionFilter({ filters, options, onChange, onSubmit, onReset }) {
  const capNhat = (field, value) => onChange({ ...filters, [field]: value, trang: 0 });

  return (
    <form className="pa-filters" onSubmit={onSubmit}>
      <div className="pa-filters__search">
        <label>Từ khóa</label>
        <input
          value={filters.tuKhoa}
          onChange={(event) => capNhat("tuKhoa", event.target.value)}
          placeholder="Tên sản phẩm, người bán hoặc danh mục"
        />
      </div>

      <div>
        <label>Trạng thái</label>
        <select value={filters.trangThai} onChange={(event) => capNhat("trangThai", event.target.value)}>
          <option value="">Tất cả</option>
          {(options.trangThai || []).map((item) => (
            <option key={item} value={item}>
              {nhanTrangThai(item)}
            </option>
          ))}
        </select>
      </div>

      <div>
        <label>Danh mục</label>
        <select value={filters.maDanhMuc} onChange={(event) => capNhat("maDanhMuc", event.target.value)}>
          <option value="">Tất cả</option>
          {(options.danhMuc || []).map((item) => (
            <option key={item.maDanhMuc} value={item.maDanhMuc}>
              {item.tenDanhMuc}
            </option>
          ))}
        </select>
      </div>

      <div>
        <label>Người bán</label>
        <select value={filters.maNguoiBan} onChange={(event) => capNhat("maNguoiBan", event.target.value)}>
          <option value="">Tất cả</option>
          {(options.nguoiBan || []).map((item) => (
            <option key={item.maNguoiBan} value={item.maNguoiBan}>
              {item.hoTen}
            </option>
          ))}
        </select>
      </div>

      <div>
        <label>Đăng ký từ</label>
        <input type="date" value={filters.dangKyTu} onChange={(event) => capNhat("dangKyTu", event.target.value)} />
      </div>

      <div>
        <label>Đăng ký đến</label>
        <input type="date" value={filters.dangKyDen} onChange={(event) => capNhat("dangKyDen", event.target.value)} />
      </div>

      <div className="pa-filters__actions">
        <button type="submit">Lọc</button>
        <button type="button" onClick={onReset}>Đặt lại</button>
      </div>
    </form>
  );
}

export default ProductAuctionFilter;
