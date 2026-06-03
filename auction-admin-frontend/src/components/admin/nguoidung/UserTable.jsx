const dinhDangTien = (value) => Number(value || 0).toLocaleString("vi-VN");
const dinhDangNgay = (value) => value ? new Intl.DateTimeFormat("vi-VN").format(new Date(value)) : "-";

function UserTable({ users, loading, onSelect, onAction }) {
  if (loading) {
    return (
      <div className="user-table-state">
        {Array.from({ length: 8 }).map((_, index) => <span key={index} />)}
      </div>
    );
  }

  if (!users.length) {
    return <div className="user-empty">Không có người dùng phù hợp bộ lọc.</div>;
  }

  return (
    <div className="user-table-wrap">
      <table className="user-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>Họ tên</th>
            <th>Email</th>
            <th>Số điện thoại</th>
            <th>Vai trò</th>
            <th>Điểm uy tín</th>
            <th>Số dư tài khoản</th>
            <th>Số dư đặt cọc</th>
            <th>Ngày tạo</th>
            <th>Trạng thái</th>
            <th>Thao tác</th>
          </tr>
        </thead>
        <tbody>
          {users.map((user) => (
            <tr key={user.maNguoiDung}>
              <td>#{user.maNguoiDung}</td>
              <td>
                <button className="user-link" type="button" onClick={() => onSelect(user.maNguoiDung)}>
                  {user.hoTen}
                </button>
                {user.canhBaoThieuDatCoc && <small className="deposit-warning">Thiếu đặt cọc 30%</small>}
              </td>
              <td>{user.email}</td>
              <td>{user.soDienThoai || "-"}</td>
              <td>
                <div className="role-list">
                  {(user.vaiTro || []).map((role) => <span key={role}>{role}</span>)}
                </div>
              </td>
              <td>{Number(user.diemUyTin || 0).toFixed(1)}</td>
              <td>{dinhDangTien(user.soDuTaiKhoan)}</td>
              <td>{dinhDangTien(user.soDuDatCoc)}</td>
              <td>{dinhDangNgay(user.ngayTao)}</td>
              <td><span className={`status-pill status-pill--${user.trangThai?.toLowerCase()}`}>{user.trangThai}</span></td>
              <td>
                <div className="table-actions">
                  <button type="button" onClick={() => onSelect(user.maNguoiDung)}>Xem</button>
                  {user.trangThai === "BiKhoa" ? (
                    <button type="button" onClick={() => onAction("unlock", user)}>Mở</button>
                  ) : (
                    <button type="button" onClick={() => onAction("lock", user)}>Khóa</button>
                  )}
                  <button type="button" onClick={() => onAction("reset", user)}>Reset</button>
                  <button type="button" className="danger" onClick={() => onAction("delete", user)}>Xóa</button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default UserTable;
