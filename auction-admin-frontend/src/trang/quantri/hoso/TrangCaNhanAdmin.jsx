import { useEffect, useState } from "react";
import {
  capNhatHoSoAdmin,
  doiMatKhauAdmin,
  layHoSoAdmin,
} from "../../../dichvu/dichVuTrangCaNhanQuanTri";
import "../../../kieudang/trangCaNhanAdmin.css";

const hoSoRong = {
  maNguoiDung: null,
  hoTen: "",
  email: "",
  soDienThoai: "",
  vaiTro: [],
  trangThai: "",
  ngayTao: null,
};

const matKhauRong = {
  matKhauCu: "",
  matKhauMoi: "",
  xacNhanMatKhauMoi: "",
};

const dinhDangNgayGio = (value) => value
  ? new Intl.DateTimeFormat("vi-VN", { dateStyle: "short", timeStyle: "short" }).format(new Date(value))
  : "-";

function TrangCaNhanAdmin() {
  const [hoSo, setHoSo] = useState(hoSoRong);
  const [form, setForm] = useState(hoSoRong);
  const [passwordForm, setPasswordForm] = useState(matKhauRong);
  const [loading, setLoading] = useState(true);
  const [processing, setProcessing] = useState(false);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [reloadKey, setReloadKey] = useState(0);

  useEffect(() => {
    let huy = false;
    setLoading(true);
    setError("");
    layHoSoAdmin()
      .then((result) => {
        if (huy) return;
        const data = result || hoSoRong;
        setHoSo(data);
        setForm(data);
      })
      .catch((err) => {
        if (!huy) setError(err.response?.data?.thongBao || "Không thể tải hồ sơ admin.");
      })
      .finally(() => {
        if (!huy) setLoading(false);
      });
    return () => {
      huy = true;
    };
  }, [reloadKey]);

  const capNhatForm = (field, value) => {
    setForm((current) => ({ ...current, [field]: value }));
  };

  const capNhatMatKhau = (field, value) => {
    setPasswordForm((current) => ({ ...current, [field]: value }));
  };

  const luuHoSo = async (event) => {
    event.preventDefault();
    setProcessing(true);
    setMessage("");
    try {
      const result = await capNhatHoSoAdmin({
        hoTen: form.hoTen,
        email: form.email,
        soDienThoai: form.soDienThoai,
      });
      setMessage(result?.thongBao || "Đã cập nhật thông tin cá nhân.");
      localStorage.setItem("thongTinQuanTri", JSON.stringify({
        maNguoiDung: hoSo.maNguoiDung,
        hoTen: form.hoTen,
        email: form.email,
        vaiTro: hoSo.vaiTro?.[0] || "QuanTriVien",
        trangThai: hoSo.trangThai,
      }));
      setReloadKey((value) => value + 1);
    } catch (err) {
      setMessage(err.response?.data?.thongBao || "Cập nhật hồ sơ thất bại.");
    } finally {
      setProcessing(false);
    }
  };

  const doiMatKhau = async (event) => {
    event.preventDefault();
    if (!window.confirm("Xác nhận đổi mật khẩu?")) return;
    setProcessing(true);
    setMessage("");
    try {
      const result = await doiMatKhauAdmin(passwordForm);
      setMessage(result?.thongBao || "Đã đổi mật khẩu.");
      setPasswordForm(matKhauRong);
    } catch (err) {
      setMessage(err.response?.data?.thongBao || "Đổi mật khẩu thất bại.");
    } finally {
      setProcessing(false);
    }
  };

  return (
    <main className="profile-page">
      <header className="profile-header">
        <div>
          <span>Admin Profile</span>
          <h1>Trang cá nhân</h1>
          <p>Quản lý thông tin tài khoản quản trị và đổi mật khẩu đăng nhập.</p>
        </div>
        <button type="button" onClick={() => setReloadKey((value) => value + 1)}>Làm mới</button>
      </header>

      {message && (
        <div className="profile-message">
          <span>{message}</span>
          <button type="button" onClick={() => setMessage("")}>Đóng</button>
        </div>
      )}

      {error && <div className="profile-error">{error}</div>}

      {loading && <div className="profile-card profile-loading"><span /><span /><span /></div>}

      {!loading && (
        <section className="profile-grid">
          <article className="profile-card">
            <div className="profile-summary">
              <div className="profile-avatar">{(hoSo.hoTen || "A").slice(0, 1).toUpperCase()}</div>
              <div>
                <h2>{hoSo.hoTen || "Quản trị viên"}</h2>
                <p>{hoSo.email || "-"}</p>
              </div>
            </div>
            <dl className="profile-info">
              <dt>Mã người dùng</dt>
              <dd>{hoSo.maNguoiDung ? `#${hoSo.maNguoiDung}` : "-"}</dd>
              <dt>Số điện thoại</dt>
              <dd>{hoSo.soDienThoai || "-"}</dd>
              <dt>Vai trò</dt>
              <dd>{hoSo.vaiTro?.join(", ") || "-"}</dd>
              <dt>Trạng thái</dt>
              <dd>{hoSo.trangThai || "-"}</dd>
              <dt>Ngày tạo</dt>
              <dd>{dinhDangNgayGio(hoSo.ngayTao)}</dd>
            </dl>
          </article>

          <article className="profile-card">
            <h2>Cập nhật thông tin</h2>
            <form className="profile-form" onSubmit={luuHoSo}>
              <label>
                Họ tên
                <input value={form.hoTen || ""} onChange={(event) => capNhatForm("hoTen", event.target.value)} required />
              </label>
              <label>
                Email
                <input type="email" value={form.email || ""} onChange={(event) => capNhatForm("email", event.target.value)} required />
              </label>
              <label>
                Số điện thoại
                <input value={form.soDienThoai || ""} onChange={(event) => capNhatForm("soDienThoai", event.target.value)} />
              </label>
              <button type="submit" disabled={processing}>{processing ? "Đang lưu..." : "Lưu thay đổi"}</button>
            </form>
          </article>

          <article className="profile-card profile-card--wide">
            <h2>Đổi mật khẩu</h2>
            <form className="profile-form profile-form--password" onSubmit={doiMatKhau}>
              <label>
                Mật khẩu hiện tại
                <input type="password" value={passwordForm.matKhauCu} onChange={(event) => capNhatMatKhau("matKhauCu", event.target.value)} required />
              </label>
              <label>
                Mật khẩu mới
                <input type="password" value={passwordForm.matKhauMoi} onChange={(event) => capNhatMatKhau("matKhauMoi", event.target.value)} required />
              </label>
              <label>
                Xác nhận mật khẩu mới
                <input type="password" value={passwordForm.xacNhanMatKhauMoi} onChange={(event) => capNhatMatKhau("xacNhanMatKhauMoi", event.target.value)} required />
              </label>
              <button type="submit" disabled={processing}>{processing ? "Đang xử lý..." : "Đổi mật khẩu"}</button>
            </form>
          </article>
        </section>
      )}
    </main>
  );
}

export default TrangCaNhanAdmin;
