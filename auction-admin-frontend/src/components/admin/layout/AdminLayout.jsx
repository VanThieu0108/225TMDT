import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { dangXuatQuanTri } from "../../../dichvu/dichVuXacThuc";
import "../../../kieudang/adminLayout.css";

const MENU_ITEMS = [
  { label: "Bảng điều khiển", to: "/quantri/bangdieukhien" },
  { label: "Quản lý người dùng", to: "/quantri/nguoidung" },
  { label: "Sản phẩm & Phiên đấu giá", to: "/quantri/sanpham-daugia" },
  { label: "Tranh chấp", to: "/quantri/tranhchap" },
  { label: "Đơn hàng & Giao dịch", to: "/quantri/donhang" },
  { label: "Báo cáo & Thống kê", to: "/quantri/baocao" },
  { label: "Audit Log", to: "/quantri/audit-log" },
  { label: "Cấu hình hệ thống", to: "/quantri/cauhinh" },
  { label: "Trang cá nhân", to: "/quantri/trang-ca-nhan" },
];

function layThongTinQuanTri() {
  try {
    return JSON.parse(localStorage.getItem("thongTinQuanTri"));
  } catch {
    return null;
  }
}

function AdminLayout() {
  const navigate = useNavigate();
  const thongTinQuanTri = layThongTinQuanTri();

  const xuLyDangXuat = async () => {
    try {
      await dangXuatQuanTri();
    } catch {
      // Frontend vẫn cần xóa phiên cục bộ nếu backend không phản hồi.
    } finally {
      localStorage.removeItem("thongTinQuanTri");
      navigate("/dangnhap", { replace: true });
    }
  };

  return (
    <div className="admin-layout">
      <aside className="admin-sidebar">
        <div className="admin-sidebar__brand">
          <strong>Đấu Giá Số</strong>
          <span>Admin</span>
        </div>

        <nav className="admin-sidebar__nav" aria-label="Menu quản trị">
          {MENU_ITEMS.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) =>
                isActive ? "admin-sidebar__link is-active" : "admin-sidebar__link"
              }
            >
              {item.label}
            </NavLink>
          ))}
        </nav>

        <div className="admin-sidebar__footer">
          <div className="admin-sidebar__user">
            <strong>{thongTinQuanTri?.hoTen || "Quản trị viên"}</strong>
            <span>{thongTinQuanTri?.email || "QuanTriVien"}</span>
          </div>
          <button type="button" className="admin-sidebar__logout" onClick={xuLyDangXuat}>
            Đăng xuất
          </button>
        </div>
      </aside>

      <section className="admin-layout__content">
        <Outlet />
      </section>
    </div>
  );
}

export default AdminLayout;
