function UserPagination({ page, totalPages, total, pageSize, onChange }) {
  return (
    <div className="user-pagination">
      <span>
        Tổng {Number(total || 0).toLocaleString("vi-VN")} người dùng · Trang {totalPages ? page + 1 : 0}/{totalPages}
      </span>
      <div>
        <button type="button" disabled={page <= 0} onClick={() => onChange(page - 1)}>Trước</button>
        <select value={pageSize} onChange={(event) => onChange(0, Number(event.target.value))}>
          {[10, 20, 50, 100].map((size) => <option key={size} value={size}>{size}/trang</option>)}
        </select>
        <button type="button" disabled={page + 1 >= totalPages} onClick={() => onChange(page + 1)}>Sau</button>
      </div>
    </div>
  );
}

export default UserPagination;
