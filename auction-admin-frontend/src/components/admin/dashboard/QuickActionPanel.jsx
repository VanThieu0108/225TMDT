import { Link } from "react-router-dom";

const ACTIONS = [
  ["Người dùng", "/quantri/nguoidung"],
  ["Sản phẩm chờ duyệt", "/quantri/sanpham-daugia"],
  ["Tranh chấp", "/quantri/tranhchap"],
  ["Đơn hàng", "/quantri/donhang"],
  ["Nhật ký hệ thống", "/quantri/audit-log"],
  ["Báo cáo", "/quantri/baocao"],
];

function QuickActionPanel() {
  return (
    <article className="dashboard-panel quick-actions">
      <div className="dashboard-panel__header">
        <h2>Liên kết nhanh</h2>
        <span>Quản trị</span>
      </div>
      <div className="quick-actions__grid">
        {ACTIONS.map(([label, href]) => (
          <Link to={href} key={label}>{label}</Link>
        ))}
      </div>
    </article>
  );
}

export default QuickActionPanel;
