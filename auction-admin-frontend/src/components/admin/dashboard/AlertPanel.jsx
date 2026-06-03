import { Link } from "react-router-dom";

const PANEL_CONFIG = [
  ["disputes", "Tranh chấp chờ xử lý", "Xử lý", "/quantri/tranhchap"],
  ["endingSoon", "Phiên sắp kết thúc", "Theo dõi", "/quantri/sanpham-daugia"],
];

const dinhDangThoiGian = (value) => {
  if (!value) return "Chưa có thời gian";
  return new Intl.DateTimeFormat("vi-VN", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  }).format(new Date(value));
};

function AlertPanel({ data }) {
  return (
    <section className="alert-grid">
      {PANEL_CONFIG.map(([key, title, action, fallbackLink]) => {
        const items = data?.[key] || [];
        return (
          <article className="dashboard-panel" key={key}>
            <div className="dashboard-panel__header">
              <h2>{title}</h2>
              <span className={items.length ? "badge-hot" : ""}>{items.length}</span>
            </div>
            <div className="quick-list quick-list--compact">
              {items.length === 0 && <p className="dashboard-empty">Chưa có dữ liệu cần xử lý</p>}
              {items.slice(0, 4).map((item) => (
                <div className="quick-list__item" key={`${key}-${item.id}`}>
                  <div>
                    <strong>{item.tieuDe}</strong>
                    <p>{item.moTa}</p>
                    <div className="alert-meta">
                      <span className={`risk risk--${item.mucDo?.toLowerCase()}`}>{item.mucDo || "Theo dõi"}</span>
                      {item.trangThai && <span>{item.trangThai}</span>}
                      <time>{dinhDangThoiGian(item.thoiGian)}</time>
                    </div>
                  </div>
                  <Link className="quick-list__action" to={item.lienKetXuLy || fallbackLink}>
                    {action}
                  </Link>
                </div>
              ))}
            </div>
          </article>
        );
      })}
    </section>
  );
}

export default AlertPanel;
