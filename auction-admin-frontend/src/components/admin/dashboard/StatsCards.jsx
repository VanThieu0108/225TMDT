const ICONS = {
  users: "US",
  store: "ST",
  "shopping-bag": "BG",
  "user-plus": "+U",
  "calendar-clock": "CL",
  "radio-tower": "ON",
  flag: "FL",
  "package-search": "PK",
  "chart-line": "GM",
  coins: "$",
  gavel: "BD",
  activity: "AC",
  "alert-triangle": "!!",
  "badge-check": "OK",
  lock: "LK",
};

const STATUS_LABELS = {
  success: "Ổn định",
  info: "Theo dõi",
  warning: "Cần duyệt",
  danger: "Cần xử lý",
  muted: "Hoàn tất",
};

function StatsCards({ kpis = [], loading }) {
  if (loading) {
    return (
      <section className="stats-grid" aria-label="Đang tải KPI">
        {Array.from({ length: 9 }).map((_, index) => (
          <article className="stat-card stat-card--skeleton" key={index}>
            <span />
            <strong />
            <p />
          </article>
        ))}
      </section>
    );
  }

  if (!kpis.length) {
    return (
      <section className="stats-grid" aria-label="KPI quản trị">
        <div className="dashboard-empty dashboard-empty--wide">Chưa có dữ liệu KPI để hiển thị</div>
      </section>
    );
  }

  return (
    <section className="stats-grid" aria-label="KPI quản trị">
      {kpis.map((kpi) => (
        <article className={`stat-card stat-card--${kpi.trangThai}`} key={kpi.ma}>
          <div className="stat-card__top">
            <span className="stat-card__icon" style={{ "--accent": kpi.mau }}>
              {ICONS[kpi.bieuTuong] || "AD"}
            </span>
            <span className="stat-card__status">{STATUS_LABELS[kpi.trangThai] || "Theo dõi"}</span>
          </div>
          <strong>{kpi.giaTri}</strong>
          <p>{kpi.tieuDe}</p>
          {kpi.donVi && <small>{kpi.donVi}</small>}
        </article>
      ))}
    </section>
  );
}

export default StatsCards;
