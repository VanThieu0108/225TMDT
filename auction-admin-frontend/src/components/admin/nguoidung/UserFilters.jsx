function UserFilters({ filters, onChange, onSubmit, onReset, roles = [], statuses = [] }) {
  const capNhat = (field, value) => onChange({ ...filters, [field]: value, trang: 0 });

  return (
    <form className="user-filters" onSubmit={onSubmit}>
      <div className="user-filters__search">
        <label>Tìm kiếm</label>
        <input
          value={filters.tuKhoa}
          onChange={(event) => capNhat("tuKhoa", event.target.value)}
          placeholder="Tên, email hoặc số điện thoại"
        />
      </div>
      <div>
        <label>Vai trò</label>
        <select value={filters.vaiTro} onChange={(event) => capNhat("vaiTro", event.target.value)}>
          <option value="">Tất cả</option>
          {roles.map((role) => <option key={role} value={role}>{role}</option>)}
        </select>
      </div>
      <div>
        <label>Trạng thái</label>
        <select value={filters.trangThai} onChange={(event) => capNhat("trangThai", event.target.value)}>
          <option value="">Tất cả</option>
          {statuses.map((status) => <option key={status} value={status}>{status}</option>)}
        </select>
      </div>
      <div>
        <label>Điểm uy tín từ</label>
        <input
          type="number"
          min="0"
          max="5"
          step="0.1"
          value={filters.diemUyTinTu}
          onChange={(event) => capNhat("diemUyTinTu", event.target.value)}
          placeholder="0"
        />
      </div>
      <div>
        <label>Số dư từ</label>
        <input
          type="number"
          min="0"
          value={filters.soDuTu}
          onChange={(event) => capNhat("soDuTu", event.target.value)}
          placeholder="0"
        />
      </div>
      <div className="user-filters__actions">
        <button type="submit">Lọc</button>
        <button type="button" onClick={onReset}>Đặt lại</button>
      </div>
    </form>
  );
}

export default UserFilters;
