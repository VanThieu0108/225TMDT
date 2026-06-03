const FILTERS = [
  { value: "today", label: "Hôm nay" },
  { value: "7d", label: "7 ngày" },
  { value: "30d", label: "30 ngày" },
  { value: "90d", label: "90 ngày" },
  { value: "year", label: "1 năm" },
];

const dinhDangCapNhat = (value) => {
  if (!value) return "Chưa tải dữ liệu";
  return new Intl.DateTimeFormat("vi-VN", {
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit",
    day: "2-digit",
    month: "2-digit",
  }).format(value);
};

function DashboardHeader({ thongTinQuanTri, khoang, dangTai, lanCapNhatCuoi, onChangeKhoang, onRefresh, onLogout }) {
  return (
    <header className="dashboard-header">
      <div>
        <span className="dashboard-header__eyebrow">Trung tâm vận hành quản trị</span>
        <h1>Bảng điều khiển quản trị</h1>
        <p>
          {thongTinQuanTri?.hoTen || "Quản trị viên"} đang giám sát vận hành đấu giá,
          doanh thu, rủi ro và luồng xử lý trong hệ thống.
        </p>
        <small className="dashboard-header__updated">
          Cập nhật gần nhất: {dinhDangCapNhat(lanCapNhatCuoi)}
        </small>
      </div>

      <div className="dashboard-header__actions">
        <div className="dashboard-filter" role="group" aria-label="Bộ lọc thời gian">
          {FILTERS.map((filter) => (
            <button
              key={filter.value}
              className={khoang === filter.value ? "is-active" : ""}
              type="button"
              onClick={() => onChangeKhoang(filter.value)}
            >
              {filter.label}
            </button>
          ))}
        </div>
        <button className="dashboard-button dashboard-button--primary" type="button" onClick={onRefresh} disabled={dangTai}>
          {dangTai ? "Đang tải" : "Làm mới"}
        </button>
        <button className="dashboard-button dashboard-button--ghost" type="button" onClick={onLogout}>
          Đăng xuất
        </button>
      </div>
    </header>
  );
}

export default DashboardHeader;
