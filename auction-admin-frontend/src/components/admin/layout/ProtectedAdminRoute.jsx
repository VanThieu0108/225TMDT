import { Navigate, useLocation } from "react-router-dom";

function docThongTinQuanTri() {
  try {
    return JSON.parse(localStorage.getItem("thongTinQuanTri"));
  } catch {
    return null;
  }
}

function ProtectedAdminRoute({ children }) {
  const location = useLocation();
  const thongTinQuanTri = docThongTinQuanTri();

  if (!thongTinQuanTri) {
    return <Navigate to="/dangnhap" replace state={{ from: location.pathname }} />;
  }

  if (thongTinQuanTri.vaiTro !== "QuanTriVien") {
    return (
      <main className="admin-access-denied">
        <section>
          <h1>Không có quyền truy cập</h1>
          <p>Tài khoản hiện tại không có vai trò QuanTriVien.</p>
          <a href="/dangnhap">Quay lại đăng nhập</a>
        </section>
      </main>
    );
  }

  return children;
}

export default ProtectedAdminRoute;
