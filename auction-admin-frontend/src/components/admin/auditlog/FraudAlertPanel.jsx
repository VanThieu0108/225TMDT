const dinhDangNgayGio = (value) => value
  ? new Intl.DateTimeFormat("vi-VN", { dateStyle: "short", timeStyle: "short" }).format(new Date(value))
  : "Không có dữ liệu";

const trangThaiOptions = [
  ["", "Tất cả"],
  ["ChoXuLy", "Chờ xử lý"],
  ["DangXuLy", "Đang xử lý"],
  ["DaXuLy", "Đã xử lý"],
  ["BoQua", "Bỏ qua"],
];

const mucDoOptions = [
  ["", "Tất cả"],
  ["Thap", "Thấp"],
  ["TrungBinh", "Trung bình"],
  ["Cao", "Cao"],
];

function hienThiTrangThai(value) {
  return {
    ChoXuLy: "Chờ xử lý",
    ChuaXuLy: "Chờ xử lý",
    Moi: "Chờ xử lý",
    DangXuLy: "Đang xử lý",
    DaXuLy: "Đã xử lý",
    BoQua: "Bỏ qua",
  }[value] || value || "Không có dữ liệu";
}

function hienThiMucDo(value) {
  return {
    Thap: "Thấp",
    TrungBinh: "Trung bình",
    Cao: "Cao",
  }[value] || value || "Không có dữ liệu";
}

function classMucDo(value) {
  const normalized = String(value || "").toLowerCase();
  if (normalized.includes("cao")) return "cao";
  if (normalized.includes("trung")) return "trungbinh";
  if (normalized.includes("thap")) return "thap";
  return "";
}

function FraudAlertPanel({
  data,
  loading,
  error,
  filters,
  onFilterChange,
  onPageChange,
  onRefresh,
  onMarkReviewed,
  processingId,
}) {
  return (
    <section className="audit-card">
      <div className="audit-section-title">
        <div>
          <h2>Hoạt động đáng ngờ / Cảnh báo hệ thống</h2>
          <p>
            Tổng {Number(data.tongSo || 0).toLocaleString("vi-VN")} cảnh báo,
            {" "}{Number(data.choXuLy || 0).toLocaleString("vi-VN")} chờ xử lý,
            {" "}{Number(data.mucCao || 0).toLocaleString("vi-VN")} mức cao.
          </p>
        </div>
        <button type="button" onClick={onRefresh}>Làm mới</button>
      </div>

      <form className="audit-fraud-filters" onSubmit={(event) => event.preventDefault()}>
        <label>
          Từ khóa
          <input
            value={filters.keyword}
            onChange={(event) => onFilterChange("keyword", event.target.value)}
            placeholder="Loại cảnh báo, nội dung, người dùng, email"
          />
        </label>
        <label>
          Trạng thái
          <select value={filters.status} onChange={(event) => onFilterChange("status", event.target.value)}>
            {trangThaiOptions.map(([value, label]) => <option key={value} value={value}>{label}</option>)}
          </select>
        </label>
        <label>
          Mức độ
          <select value={filters.level} onChange={(event) => onFilterChange("level", event.target.value)}>
            {mucDoOptions.map(([value, label]) => <option key={value} value={value}>{label}</option>)}
          </select>
        </label>
      </form>

      {error && <div className="audit-error">{error}</div>}

      {loading && (
        <div className="audit-table-state">
          {Array.from({ length: 5 }).map((_, index) => <span key={index} />)}
        </div>
      )}

      {!loading && !data.noiDung?.length && <div className="audit-empty">Chưa có cảnh báo hệ thống.</div>}

      {!loading && !!data.noiDung?.length && (
        <>
          <div className="audit-alert-list">
            {data.noiDung.map((item) => (
              <article key={item.maCanhBao}>
                <div>
                  <strong>#{item.maCanhBao} · {item.loaiCanhBao || "Cảnh báo"}</strong>
                  <span>{item.noiDung || "Không có nội dung"}</span>
                  <small>
                    {item.nguoiDung?.hoTen || "Không rõ người dùng"} · Phiên #{item.maPhienDauGia || "Không có"} · {item.tenSanPham || "Không có sản phẩm"}
                  </small>
                </div>
                <div>
                  <span className={`audit-badge audit-badge--${classMucDo(item.mucDo)}`}>{hienThiMucDo(item.mucDo)}</span>
                  <span>{hienThiTrangThai(item.trangThai)}</span>
                  <small>{dinhDangNgayGio(item.ngayTao)}</small>
                  <button
                    type="button"
                    disabled={processingId === item.maCanhBao}
                    onClick={() => onMarkReviewed(item.maCanhBao)}
                  >
                    {processingId === item.maCanhBao ? "Đang xử lý..." : "Đánh dấu đã xem"}
                  </button>
                </div>
              </article>
            ))}
          </div>

          <div className="audit-pagination">
            <span>Trang {(data.trang || 0) + 1} / {data.tongTrang || 0}</span>
            <div>
              <button type="button" disabled={(data.trang || 0) <= 0} onClick={() => onPageChange((data.trang || 0) - 1)}>Trước</button>
              <button type="button" disabled={(data.trang || 0) + 1 >= (data.tongTrang || 0)} onClick={() => onPageChange((data.trang || 0) + 1)}>Sau</button>
            </div>
          </div>
        </>
      )}
    </section>
  );
}

export default FraudAlertPanel;
