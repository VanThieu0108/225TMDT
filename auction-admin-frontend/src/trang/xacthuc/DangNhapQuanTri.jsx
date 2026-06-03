import { useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { dangNhapQuanTri } from "../../dichvu/dichVuXacThuc";
import "../../kieudang/dangNhapQuanTri.css";

function DangNhapQuanTri() {
  const navigate = useNavigate();
  const location = useLocation();

  const [email, setEmail] = useState("");
  const [matKhau, setMatKhau] = useState("");
  const [dangXuLy, setDangXuLy] = useState(false);
  const [thongBaoLoi, setThongBaoLoi] = useState("");

  const xuLyDangNhap = async (suKien) => {
    suKien.preventDefault();
    setThongBaoLoi("");

    if (!email.trim() || !matKhau.trim()) {
      setThongBaoLoi("Vui lòng nhập đầy đủ email và mật khẩu");
      return;
    }

    try {
      setDangXuLy(true);

      const ketQua = await dangNhapQuanTri({
        email,
        matKhau,
      });

      if (ketQua.thanhCong) {
        localStorage.setItem("thongTinQuanTri", JSON.stringify(ketQua.duLieu));
        navigate(location.state?.from || "/quantri/bangdieukhien", { replace: true });
      } else {
        setThongBaoLoi(ketQua.thongBao || "Đăng nhập thất bại");
      }
    } catch (loi) {
      const thongBao =
        loi.response?.data?.thongBao ||
        "Không thể kết nối đến máy chủ. Vui lòng thử lại.";
      setThongBaoLoi(thongBao);
    } finally {
      setDangXuLy(false);
    }
  };

  return (
    <main className="admin-login">
      <section className="admin-login__container">
        <aside className="admin-login__intro">
          <div className="admin-login__logo">ĐẤU GIÁ SỐ</div>

          <div>
            <h1 className="admin-login__title">Quản trị hệ thống đấu giá</h1>
            <p className="admin-login__description">
              Theo dõi người dùng, sản phẩm, phiên đấu giá, đơn hàng và tranh
              chấp trong một bảng điều khiển đơn giản.
            </p>
          </div>

          <div className="admin-login__feature-list">
            <div className="admin-login__feature-card">
              <strong className="admin-login__feature-title">Realtime</strong>
              <span className="admin-login__feature-text">
                Giám sát phiên đấu giá đang diễn ra
              </span>
            </div>
            <div className="admin-login__feature-card">
              <strong className="admin-login__feature-title">Bảo mật</strong>
              <span className="admin-login__feature-text">
                Quản lý quyền truy cập quản trị
              </span>
            </div>
            <div className="admin-login__feature-card">
              <strong className="admin-login__feature-title">Minh bạch</strong>
              <span className="admin-login__feature-text">
                Theo dõi log và xử lý tranh chấp
              </span>
            </div>
          </div>
        </aside>

        <div className="admin-login__form-panel">
          <form className="admin-login__form" onSubmit={xuLyDangNhap}>
            <h2 className="admin-login__form-title">Đăng nhập Admin</h2>
            <p className="admin-login__form-description">
              Nhập thông tin tài khoản quản trị để tiếp tục
            </p>

            {thongBaoLoi && (
              <div className="admin-login__error">{thongBaoLoi}</div>
            )}

            <div className="admin-login__field">
              <label className="admin-login__label" htmlFor="admin-login-email">
                Email
              </label>
              <input
                className="admin-login__input"
                id="admin-login-email"
                type="email"
                placeholder="admin@daugia.vn"
                value={email}
                onChange={(suKien) => setEmail(suKien.target.value)}
              />
            </div>

            <div className="admin-login__field">
              <label
                className="admin-login__label"
                htmlFor="admin-login-password"
              >
                Mật khẩu
              </label>
              <input
                className="admin-login__input"
                id="admin-login-password"
                type="password"
                placeholder="Nhập mật khẩu"
                value={matKhau}
                onChange={(suKien) => setMatKhau(suKien.target.value)}
              />
            </div>

            <button
              className={`admin-login__button${
                dangXuLy ? " admin-login__button--loading" : ""
              }`}
              type="submit"
              disabled={dangXuLy}
            >
              {dangXuLy ? "Đang đăng nhập..." : "Đăng nhập"}
            </button>

            <div className="admin-login__note">
              Hệ thống chỉ dành cho tài khoản có vai trò quản trị viên.
            </div>
          </form>
        </div>
      </section>
    </main>
  );
}

export default DangNhapQuanTri;
