const ACTION_TEXT = {
  lock: {
    title: "Khóa tài khoản",
    description: "Nhập lý do khóa để lưu vào nhật ký hệ thống.",
    confirm: "Xác nhận khóa",
  },
  delete: {
    title: "Xóa mềm tài khoản",
    description: "Tài khoản sẽ được đánh dấu xóa mềm, không xóa cứng dữ liệu.",
    confirm: "Xác nhận xóa",
  },
};

function UserReasonModal({ action, user, value, error, loading, onChange, onClose, onSubmit }) {
  const text = ACTION_TEXT[action] || ACTION_TEXT.lock;

  return (
    <div className="user-modal-backdrop user-modal-backdrop--reason" role="presentation" onMouseDown={onClose}>
      <section className="user-reason-modal" role="dialog" aria-modal="true" onMouseDown={(event) => event.stopPropagation()}>
        <header className="user-modal__header">
          <div>
            <span>Yêu cầu lý do</span>
            <h2>{text.title}</h2>
          </div>
          <button type="button" onClick={onClose} disabled={loading}>Hủy</button>
        </header>

        <div className="user-reason-target">
          <strong>{user?.hoTen || "-"}</strong>
          <span>{user?.email || "-"}</span>
        </div>

        <label className="user-reason-field">
          <span>Lý do</span>
          <textarea
            value={value}
            onChange={(event) => onChange(event.target.value)}
            placeholder="Nhập lý do thao tác..."
            rows={5}
            autoFocus
          />
        </label>
        <p>{text.description}</p>
        {error && <div className="user-form-error">{error}</div>}

        <div className="user-reason-actions">
          <button type="button" onClick={onClose} disabled={loading}>Hủy</button>
          <button type="button" className={action === "delete" ? "danger" : ""} onClick={onSubmit} disabled={loading}>
            {loading ? "Đang xử lý..." : text.confirm}
          </button>
        </div>
      </section>
    </div>
  );
}

export default UserReasonModal;
