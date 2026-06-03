const dinhDangThoiGian = (value) => {
  if (!value) return "Vừa xong";
  return new Intl.DateTimeFormat("vi-VN", {
    day: "2-digit",
    month: "2-digit",
    hour: "2-digit",
    minute: "2-digit",
  }).format(new Date(value));
};

function RecentActivity({ items = [] }) {
  return (
    <article className="dashboard-panel dashboard-panel--timeline">
      <div className="dashboard-panel__header">
        <h2>Hoạt động gần đây</h2>
        <span>{items.length}</span>
      </div>
      <div className="timeline">
        {items.length === 0 && <p className="dashboard-empty">Chưa có hoạt động</p>}
        {items.map((item) => (
          <div className="timeline__item" key={`${item.loai}-${item.id}-${item.thoiGian}`}>
            <div className="timeline__avatar">
              {item.anhDaiDien ? <img src={item.anhDaiDien} alt="" /> : <span>{item.nguoiThucHien?.slice(0, 2) || "AD"}</span>}
            </div>
            <div>
              <strong>{item.tieuDe}</strong>
              <p>{item.moTa}</p>
              <small>{item.nguoiThucHien} - {dinhDangThoiGian(item.thoiGian)}</small>
            </div>
          </div>
        ))}
      </div>
    </article>
  );
}

export default RecentActivity;
