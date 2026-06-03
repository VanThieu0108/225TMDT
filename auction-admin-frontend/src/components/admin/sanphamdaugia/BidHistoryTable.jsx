import { dinhDangNgayGio, dinhDangTien, nhanTrangThai, taoLopTrangThai } from "./formatters";

function BidHistoryTable({ bids, loading }) {
  if (loading) {
    return <div className="pa-table-state pa-table-state--small">{Array.from({ length: 4 }).map((_, index) => <span key={index} />)}</div>;
  }

  if (!bids.length) {
    return <div className="pa-empty pa-empty--small">Chưa có lượt trả giá.</div>;
  }

  return (
    <div className="pa-table-wrap">
      <table className="pa-table pa-table--compact">
        <thead>
          <tr>
            <th>Người trả giá</th>
            <th>Giá trả</th>
            <th>Loại trả giá</th>
            <th>Thời gian</th>
            <th>Hợp lệ</th>
          </tr>
        </thead>
        <tbody>
          {bids.map((bid) => (
            <tr key={bid.maLichSuTraGia}>
              <td>
                <strong>{bid.tenNguoiBid || "-"}</strong>
                <small>{bid.emailNguoiBid || `#${bid.maNguoiDung}`}</small>
              </td>
              <td>{dinhDangTien(bid.giaTra)}</td>
              <td>{bid.loaiTraGia || "-"}</td>
              <td>{dinhDangNgayGio(bid.thoiGianTraGia)}</td>
              <td><span className={taoLopTrangThai(bid.hopLe ? "HopLe" : "KhongHopLe")}>{nhanTrangThai(bid.hopLe ? "HopLe" : "KhongHopLe")}</span></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default BidHistoryTable;
