import { Link } from "react-router-dom";

function PendingProducts({ items = [] }) {
  return (
    <article className="dashboard-panel">
      <div className="dashboard-panel__header">
        <h2>Sản phẩm chờ duyệt</h2>
        <span>{items.length}</span>
      </div>
      <div className="quick-list">
        {items.length === 0 && <p className="dashboard-empty">Không có sản phẩm chờ duyệt</p>}
        {items.map((item) => (
          <div className="quick-list__item" key={item.id}>
            <div>
              <strong>{item.tieuDe}</strong>
              <p>{item.moTa}</p>
            </div>
            <Link className="quick-list__action" to={item.lienKetXuLy || "/quantri/sanpham-daugia"}>
              Đi tới
            </Link>
          </div>
        ))}
      </div>
    </article>
  );
}

export default PendingProducts;
