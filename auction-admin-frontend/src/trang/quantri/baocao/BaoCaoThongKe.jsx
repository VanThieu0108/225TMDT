import { useEffect, useMemo, useState } from "react";
import {
  exportBaoCaoCsv,
  layBaoCaoDauGia,
  layBaoCaoDoanhThu,
  layBaoCaoNguoiDung,
  layBaoCaoTranhChap,
  layTongQuanBaoCao,
} from "../../../dichvu/dichVuBaoCaoQuanTri";
import "../../../kieudang/baoCaoThongKe.css";

const FILTERS_MAC_DINH = {
  fromDate: "",
  toDate: "",
  groupBy: "day",
};

const tongQuanRong = {
  tongNguoiDung: 0,
  tongPhienDauGia: 0,
  tongDonHang: 0,
  gmv: 0,
  doanhThuPhiNenTang: 0,
  tongTranhChap: 0,
  tongBid: 0,
  sanPhamMoi: 0,
  tyLeChotDon: 0,
};

const doanhThuRong = {
  tongGmv: 0,
  tongDoanhThuPhiNenTang: 0,
  tongThanhToanThanhCong: 0,
  tongDonDaThanhToan: 0,
  tongEscrowDangGiu: 0,
  tongTienEscrowDangGiu: 0,
  duLieu: [],
};

const dauGiaRong = {
  tongPhien: 0,
  choDuyet: 0,
  sapDienRa: 0,
  dangDienRa: 0,
  daKetThuc: 0,
  biTuChoi: 0,
  daHuy: 0,
  thatBai: 0,
  tongBid: 0,
  tongNguoiThamGia: 0,
  tyLePhienThanhCong: 0,
  tyLePhienKhongCoNguoiThamGia: 0,
  topPhienNhieuBid: [],
};

const nguoiDungRong = {
  nguoiDungMoiTheoThoiGian: [],
  topSeller: [],
  topBidder: [],
  nguoiDungBiKhoa: 0,
};

const tranhChapRong = {
  tongTranhChap: 0,
  dangChoXuLy: 0,
  dangXuLy: 0,
  daXuLy: 0,
  moi7Ngay: 0,
  tyLeTranhChap: 0,
  soTaiKhoanBiKhoa: 0,
  soTruongHopBiPhatCoc: 0,
  tongTienBoiThuong: 0,
  tongPhiQuanLy: 0,
  tranhChapTheoThoiGian: [],
};

const TEN_FILE_EXPORT = {
  overview: "bao-cao-tong-quan.csv",
  revenue: "bao-cao-doanh-thu.csv",
  auctions: "bao-cao-dau-gia.csv",
  users: "bao-cao-nguoi-dung.csv",
  disputes: "bao-cao-tranh-chap.csv",
};

const NHAN_TRANG_THAI = {
  ChoDuyet: "Chờ duyệt",
  SapDienRa: "Sắp diễn ra",
  DangDienRa: "Đang diễn ra",
  DaKetThuc: "Đã kết thúc",
  TuChoi: "Bị từ chối",
  DaHuy: "Đã hủy",
  ThatBai: "Thất bại",
};

const dinhDangTien = (value) => `${Number(value || 0).toLocaleString("vi-VN")} VNĐ`;
const dinhDangSo = (value) => Number(value || 0).toLocaleString("vi-VN");
const dinhDangPhanTram = (value) => `${Number(value || 0).toLocaleString("vi-VN", { maximumFractionDigits: 1 })}%`;

function taoParams(filters) {
  const params = { groupBy: filters.groupBy };
  if (filters.fromDate) params.fromDate = filters.fromDate;
  if (filters.toDate) params.toDate = filters.toDate;
  return params;
}

function nhanTrangThai(value) {
  return NHAN_TRANG_THAI[value] || value || "-";
}

function EmptyState({ children }) {
  return <div className="report-empty">{children}</div>;
}

function IconExportButton({ disabled, exporting, onClick }) {
  return (
    <button
      type="button"
      className="report-icon-button"
      disabled={disabled}
      onClick={onClick}
      title="Export CSV"
      aria-label="Export CSV"
    >
      {exporting ? "..." : "⇩"}
    </button>
  );
}

function MiniBars({ items, valueKey, labelKey }) {
  const max = Math.max(...(items || []).map((item) => Number(item[valueKey] || 0)), 0);
  if (!items?.length) return <EmptyState>Chưa có dữ liệu.</EmptyState>;
  return (
    <div className="report-bars">
      {items.map((item) => {
        const value = Number(item[valueKey] || 0);
        const width = max > 0 ? Math.max((value / max) * 100, 6) : 0;
        return (
          <article key={item[labelKey]}>
            <span>{item[labelKey]}</span>
            <div><i style={{ width: `${width}%` }} /></div>
            <strong>{dinhDangSo(value)}</strong>
          </article>
        );
      })}
    </div>
  );
}

function RevenueChart({ data }) {
  const [hovered, setHovered] = useState(null);
  if (!data?.length) {
    return <EmptyState>Chưa có dữ liệu doanh thu trong khoảng thời gian này.</EmptyState>;
  }

  const width = 920;
  const height = 300;
  const padding = { top: 28, right: 32, bottom: 42, left: 64 };
  const maxValue = Math.max(...data.flatMap((item) => [Number(item.gmv || 0), Number(item.doanhThuPhiNenTang || 0)]), 1);
  const xStep = data.length > 1 ? (width - padding.left - padding.right) / (data.length - 1) : 0;
  const y = (value) => padding.top + (1 - Number(value || 0) / maxValue) * (height - padding.top - padding.bottom);
  const x = (index) => padding.left + (data.length > 1 ? index * xStep : (width - padding.left - padding.right) / 2);
  const path = (key) => data.map((item, index) => `${index === 0 ? "M" : "L"} ${x(index)} ${y(item[key])}`).join(" ");
  const gridLines = [0, 0.25, 0.5, 0.75, 1];

  return (
    <div className="report-chart">
      <svg viewBox={`0 0 ${width} ${height}`} role="img" aria-label="Biểu đồ doanh thu theo thời gian">
        {gridLines.map((ratio) => {
          const lineY = padding.top + ratio * (height - padding.top - padding.bottom);
          const labelValue = maxValue * (1 - ratio);
          return (
            <g key={ratio}>
              <line x1={padding.left} x2={width - padding.right} y1={lineY} y2={lineY} className="report-chart__grid" />
              <text x={padding.left - 10} y={lineY + 4} textAnchor="end" className="report-chart__axis">{dinhDangTien(labelValue).replace(" VNĐ", "")}</text>
            </g>
          );
        })}
        <path d={path("gmv")} className="report-chart__line report-chart__line--gmv" />
        <path d={path("doanhThuPhiNenTang")} className="report-chart__line report-chart__line--fee" />
        {data.map((item, index) => (
          <g key={item.nhan}>
            <line
              x1={x(index)}
              x2={x(index)}
              y1={padding.top}
              y2={height - padding.bottom}
              className="report-chart__hit"
              onMouseEnter={() => setHovered({ item, index })}
              onMouseMove={() => setHovered({ item, index })}
              onMouseLeave={() => setHovered(null)}
            />
            <circle cx={x(index)} cy={y(item.gmv)} r="4" className="report-chart__dot report-chart__dot--gmv" />
            <circle cx={x(index)} cy={y(item.doanhThuPhiNenTang)} r="4" className="report-chart__dot report-chart__dot--fee" />
            <text x={x(index)} y={height - 14} textAnchor="middle" className="report-chart__axis">{item.nhan}</text>
          </g>
        ))}
      </svg>
      <div className="report-chart__legend">
        <span><i className="is-gmv" /> GMV</span>
        <span><i className="is-fee" /> Doanh thu phí</span>
      </div>
      {hovered && (
        <div
          className="report-chart__tooltip"
          style={{ left: `${Math.min(Math.max((x(hovered.index) / width) * 100, 18), 78)}%` }}
        >
          <strong>{hovered.item.nhan}</strong>
          <span>GMV: {dinhDangTien(hovered.item.gmv)}</span>
          <span>Doanh thu phí: {dinhDangTien(hovered.item.doanhThuPhiNenTang)}</span>
          <span>Đơn hàng: {dinhDangSo(hovered.item.soDonHang)}</span>
          <span>Thanh toán: {dinhDangSo(hovered.item.soThanhToan)}</span>
        </div>
      )}
    </div>
  );
}

function BaoCaoThongKe() {
  const [filters, setFilters] = useState(FILTERS_MAC_DINH);
  const [appliedFilters, setAppliedFilters] = useState(FILTERS_MAC_DINH);
  const [tongQuan, setTongQuan] = useState(tongQuanRong);
  const [doanhThu, setDoanhThu] = useState(doanhThuRong);
  const [dauGia, setDauGia] = useState(dauGiaRong);
  const [nguoiDung, setNguoiDung] = useState(nguoiDungRong);
  const [tranhChap, setTranhChap] = useState(tranhChapRong);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [reloadKey, setReloadKey] = useState(0);
  const [exporting, setExporting] = useState("");
  const [showRevenueTable, setShowRevenueTable] = useState(false);
  const [hasLoadedData, setHasLoadedData] = useState(false);

  const params = useMemo(() => taoParams(appliedFilters), [appliedFilters]);

  useEffect(() => {
    let huy = false;
    setLoading(true);
    setError("");
    Promise.allSettled([
      layTongQuanBaoCao(),
      layBaoCaoDoanhThu(params),
      layBaoCaoDauGia(params),
      layBaoCaoNguoiDung(params),
      layBaoCaoTranhChap(params),
    ])
      .then((results) => {
        if (huy) return;
        const [tongQuanResult, doanhThuResult, dauGiaResult, nguoiDungResult, tranhChapResult] = results;
        const soApiThanhCong = results.filter((result) => result.status === "fulfilled").length;

        if (tongQuanResult.status === "fulfilled") setTongQuan(tongQuanResult.value || tongQuanRong);
        if (doanhThuResult.status === "fulfilled") setDoanhThu(doanhThuResult.value || doanhThuRong);
        if (dauGiaResult.status === "fulfilled") setDauGia(dauGiaResult.value || dauGiaRong);
        if (nguoiDungResult.status === "fulfilled") setNguoiDung(nguoiDungResult.value || nguoiDungRong);
        if (tranhChapResult.status === "fulfilled") setTranhChap(tranhChapResult.value || tranhChapRong);

        setHasLoadedData(soApiThanhCong > 0);
        if (soApiThanhCong === 0) {
          setError("Không thể tải dữ liệu báo cáo. Vui lòng kiểm tra backend hoặc thử lại.");
        } else if (soApiThanhCong < results.length) {
          setError("Một phần dữ liệu báo cáo chưa tải được. Vui lòng thử làm mới sau khi kiểm tra backend.");
        }
      })
      .finally(() => {
        if (!huy) setLoading(false);
      });
    return () => {
      huy = true;
    };
  }, [params, reloadKey]);

  const capNhatFilter = (field, value) => {
    setFilters((current) => ({ ...current, [field]: value }));
  };

  const apDung = () => setAppliedFilters(filters);
  const taiLai = () => setReloadKey((value) => value + 1);
  const datLai = () => {
    setFilters(FILTERS_MAC_DINH);
    setAppliedFilters(FILTERS_MAC_DINH);
  };

  const taiCsv = async (type) => {
    setExporting(type);
    setMessage("");
    try {
      const blob = await exportBaoCaoCsv({ ...params, type });
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = TEN_FILE_EXPORT[type] || "bao-cao.csv";
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
      setMessage("Đã tạo file CSV.");
    } catch (err) {
      setMessage(err.response?.data?.thongBao || "Không thể export CSV.");
    } finally {
      setExporting("");
    }
  };

  const auctionStatuses = [
    ["Chờ duyệt", dauGia.choDuyet],
    ["Sắp diễn ra", dauGia.sapDienRa],
    ["Đang diễn ra", dauGia.dangDienRa],
    ["Đã kết thúc", dauGia.daKetThuc],
    ["Bị từ chối", dauGia.biTuChoi],
    ["Đã hủy", dauGia.daHuy],
    ["Thất bại", dauGia.thatBai],
  ];

  return (
    <main className="report-page">
      <header className="report-header">
        <div>
          <span>ADMIN REPORTS</span>
          <h1>Báo cáo & Thống kê</h1>
          <p>Theo dõi hiệu quả vận hành, doanh thu, đấu giá, người dùng và tranh chấp.</p>
        </div>
        <div className="report-header__actions">
          <button type="button" className="report-button report-button--secondary" disabled={exporting === "overview"} onClick={() => taiCsv("overview")}>
            {exporting === "overview" ? "Đang export..." : "Export tổng quan CSV"}
          </button>
          <button type="button" className="report-button" onClick={taiLai}>Làm mới</button>
        </div>
      </header>

      {message && (
        <div className="report-message">
          <span>{message}</span>
          <button type="button" onClick={() => setMessage("")}>Đóng</button>
        </div>
      )}

      <section className="report-card report-filter-card">
        <form className="report-filters" onSubmit={(event) => event.preventDefault()}>
          <label>
            <span>Từ ngày</span>
            <input type="date" value={filters.fromDate} onChange={(event) => capNhatFilter("fromDate", event.target.value)} />
          </label>
          <label>
            <span>Đến ngày</span>
            <input type="date" value={filters.toDate} onChange={(event) => capNhatFilter("toDate", event.target.value)} />
          </label>
          <label>
            <span>Nhóm dữ liệu</span>
            <select value={filters.groupBy} onChange={(event) => capNhatFilter("groupBy", event.target.value)}>
              <option value="day">Theo ngày</option>
              <option value="month">Theo tháng</option>
              <option value="year">Theo năm</option>
            </select>
          </label>
          <div className="report-filters__actions">
            <button type="button" className="report-button" onClick={apDung}>Áp dụng</button>
            <button type="button" className="report-button report-button--ghost" onClick={datLai}>Đặt lại</button>
          </div>
        </form>
      </section>

      {error && (
        <div className="report-error">
          <span>{error}</span>
          <button type="button" className="report-button report-button--secondary" onClick={taiLai}>Thử lại</button>
        </div>
      )}

      {!loading && error && !hasLoadedData && (
        <section className="report-card">
          <EmptyState>Không có dữ liệu báo cáo để hiển thị do API đang lỗi.</EmptyState>
        </section>
      )}

      {(loading || hasLoadedData || !error) && <section className="report-stats">
        {[
          ["Người dùng", dinhDangSo(tongQuan.tongNguoiDung), "Tổng tài khoản đang hoạt động"],
          ["Phiên đấu giá", dinhDangSo(tongQuan.tongPhienDauGia), `${dinhDangPhanTram(dauGia.tyLePhienThanhCong)} phiên thành công`],
          ["Đơn hàng", dinhDangSo(tongQuan.tongDonHang), `${dinhDangPhanTram(tongQuan.tyLeChotDon)} tỷ lệ chốt`],
          ["GMV", dinhDangTien(tongQuan.gmv), "Giao dịch thành công"],
          ["Doanh thu phí", dinhDangTien(tongQuan.doanhThuPhiNenTang), "Phí nền tảng"],
          ["Tranh chấp", dinhDangSo(tongQuan.tongTranhChap), `${dinhDangPhanTram(tranhChap.tyLeTranhChap)} trên tổng đơn`],
          ["Bid", dinhDangSo(tongQuan.tongBid), `${dinhDangSo(dauGia.tongNguoiThamGia)} người tham gia`],
          ["Sản phẩm mới", dinhDangSo(tongQuan.sanPhamMoi), "Trong 30 ngày gần đây"],
        ].map(([label, value, caption]) => (
          <article key={label}>
            <span>{label}</span>
            <strong>{loading ? "..." : value}</strong>
            <small>{caption}</small>
          </article>
        ))}
      </section>}

      {(loading || hasLoadedData || !error) && <section className="report-dashboard">
        <article className="report-card report-revenue-panel">
          <div className="report-section-title">
            <div>
              <h2>Doanh thu theo thời gian</h2>
              <p>GMV {dinhDangTien(doanhThu.tongGmv)} · Phí nền tảng {dinhDangTien(doanhThu.tongDoanhThuPhiNenTang)}</p>
            </div>
            <IconExportButton disabled={exporting === "revenue"} exporting={exporting === "revenue"} onClick={() => taiCsv("revenue")} />
          </div>
          <div className="report-revenue-summary">
            <span>Thanh toán thành công <strong>{dinhDangSo(doanhThu.tongThanhToanThanhCong)}</strong></span>
            <span>Đơn đã thanh toán <strong>{dinhDangSo(doanhThu.tongDonDaThanhToan)}</strong></span>
            <span>Escrow đang giữ <strong>{dinhDangTien(doanhThu.tongTienEscrowDangGiu)}</strong></span>
          </div>
          {loading && <div className="report-table-state"><span /><span /><span /></div>}
          {!loading && <RevenueChart data={doanhThu.duLieu || []} />}
          {!!doanhThu.duLieu?.length && (
            <button type="button" className="report-toggle-table" onClick={() => setShowRevenueTable((value) => !value)}>
              {showRevenueTable ? "Ẩn bảng dữ liệu" : "Xem bảng dữ liệu"}
            </button>
          )}
          {showRevenueTable && !!doanhThu.duLieu?.length && (
            <div className="report-table-wrap">
              <table className="report-table">
                <thead>
                  <tr>
                    <th>Thời gian</th>
                    <th>GMV</th>
                    <th>Doanh thu phí</th>
                    <th>Số thanh toán</th>
                    <th>Số đơn hàng</th>
                  </tr>
                </thead>
                <tbody>
                  {doanhThu.duLieu.map((item) => (
                    <tr key={item.nhan}>
                      <td>{item.nhan}</td>
                      <td>{dinhDangTien(item.gmv)}</td>
                      <td>{dinhDangTien(item.doanhThuPhiNenTang)}</td>
                      <td>{dinhDangSo(item.soThanhToan)}</td>
                      <td>{dinhDangSo(item.soDonHang)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </article>

        <article className="report-card report-users-panel">
          <div className="report-section-title">
            <div>
              <h2>Người dùng</h2>
              <p>{dinhDangSo(nguoiDung.nguoiDungBiKhoa)} tài khoản bị khóa.</p>
            </div>
            <IconExportButton disabled={exporting === "users"} exporting={exporting === "users"} onClick={() => taiCsv("users")} />
          </div>
          <h3>Người dùng mới</h3>
          <MiniBars items={nguoiDung.nguoiDungMoiTheoThoiGian || []} valueKey="soNguoiDungMoi" labelKey="nhan" />
          <h3>Top seller</h3>
          <div className="report-list">
            {(nguoiDung.topSeller || []).slice(0, 4).map((item) => (
              <article key={`seller-${item.maNguoiDung}`}>
                <strong>{item.hoTen}</strong>
                <span>{item.email}</span>
                <small>{dinhDangSo(item.soLuong)} đơn · {dinhDangTien(item.giaTri)}</small>
              </article>
            ))}
            {!loading && !nguoiDung.topSeller?.length && <EmptyState>Chưa có dữ liệu seller.</EmptyState>}
          </div>
          <h3>Top bidder</h3>
          <div className="report-list">
            {(nguoiDung.topBidder || []).slice(0, 4).map((item) => (
              <article key={`bidder-${item.maNguoiDung}`}>
                <strong>{item.hoTen}</strong>
                <span>{item.email}</span>
                <small>{dinhDangSo(item.soLuong)} bid · cao nhất {dinhDangTien(item.giaTri)}</small>
              </article>
            ))}
            {!loading && !nguoiDung.topBidder?.length && <EmptyState>Chưa có dữ liệu bidder.</EmptyState>}
          </div>
        </article>

        <article className="report-card report-auction-panel">
          <div className="report-section-title">
            <div>
              <h2>Hoạt động đấu giá</h2>
              <p>{dinhDangSo(dauGia.tongPhien)} phiên · {dinhDangSo(dauGia.tongBid)} bid.</p>
            </div>
            <IconExportButton disabled={exporting === "auctions"} exporting={exporting === "auctions"} onClick={() => taiCsv("auctions")} />
          </div>
          <div className="report-status-grid">
            {auctionStatuses.map(([label, value]) => (
              <span key={label}>{label}<strong>{dinhDangSo(value)}</strong></span>
            ))}
          </div>
          <div className="report-mini-stats">
            <span>Thành công <strong>{dinhDangPhanTram(dauGia.tyLePhienThanhCong)}</strong></span>
            <span>Không tham gia <strong>{dinhDangPhanTram(dauGia.tyLePhienKhongCoNguoiThamGia)}</strong></span>
            <span>Người tham gia <strong>{dinhDangSo(dauGia.tongNguoiThamGia)}</strong></span>
          </div>
          <h3>Top phiên nhiều bid</h3>
          <div className="report-list">
            {(dauGia.topPhienNhieuBid || []).slice(0, 6).map((item) => (
              <article key={item.maPhienDauGia}>
                <strong>#{item.maPhienDauGia} · {item.tenSanPham}</strong>
                <span>{item.tenDanhMuc || "-"} · {nhanTrangThai(item.trangThai)} · {dinhDangSo(item.soBid)} bid</span>
                <small>Giá cao nhất {dinhDangTien(item.giaCaoNhat)}</small>
              </article>
            ))}
            {!loading && !dauGia.topPhienNhieuBid?.length && <EmptyState>Chưa có dữ liệu phiên đấu giá.</EmptyState>}
          </div>
        </article>

        <article className="report-card report-dispute-panel">
          <div className="report-section-title">
            <div>
              <h2>Tranh chấp</h2>
              <p>Tỷ lệ tranh chấp {dinhDangPhanTram(tranhChap.tyLeTranhChap)}.</p>
            </div>
            <IconExportButton disabled={exporting === "disputes"} exporting={exporting === "disputes"} onClick={() => taiCsv("disputes")} />
          </div>
          <div className="report-mini-stats">
            <span>Tổng <strong>{dinhDangSo(tranhChap.tongTranhChap)}</strong></span>
            <span>Đang chờ <strong>{dinhDangSo(tranhChap.dangChoXuLy)}</strong></span>
            <span>Đang xử lý <strong>{dinhDangSo(tranhChap.dangXuLy)}</strong></span>
            <span>Đã xử lý <strong>{dinhDangSo(tranhChap.daXuLy)}</strong></span>
          </div>
          <div className="report-risk-strip">
            <span>Mới 7 ngày <strong>{dinhDangSo(tranhChap.moi7Ngay)}</strong></span>
            <span>Phạt cọc <strong>{dinhDangSo(tranhChap.soTruongHopBiPhatCoc)}</strong></span>
            <span>Bồi thường <strong>{dinhDangTien(tranhChap.tongTienBoiThuong)}</strong></span>
            <span>Phí quản lý <strong>{dinhDangTien(tranhChap.tongPhiQuanLy)}</strong></span>
          </div>
          <MiniBars items={tranhChap.tranhChapTheoThoiGian || []} valueKey="soTranhChap" labelKey="nhan" />
        </article>
      </section>}
    </main>
  );
}

export default BaoCaoThongKe;

