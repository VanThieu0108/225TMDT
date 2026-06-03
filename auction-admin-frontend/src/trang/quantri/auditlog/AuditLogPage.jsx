import { useEffect, useMemo, useState } from "react";
import AuditLogDetailModal from "../../../components/admin/auditlog/AuditLogDetailModal";
import FraudAlertPanel from "../../../components/admin/auditlog/FraudAlertPanel";
import {
  danhDauCanhBaoDaXem,
  layChiTietAuditLog,
  layDanhSachAuditLog,
  layDanhSachCanhBaoGianLan,
  layHanhDongAuditLog,
  layThongKeAuditLog,
} from "../../../dichvu/dichVuAuditLogQuanTri";
import "../../../kieudang/auditLog.css";

const FILTERS_MAC_DINH = {
  keyword: "",
  action: "",
  objectType: "",
  userId: "",
  level: "",
  fromDate: "",
  toDate: "",
  page: 0,
  size: 10,
};

const FRAUD_FILTERS_MAC_DINH = {
  keyword: "",
  status: "",
  level: "",
  page: 0,
  size: 10,
};

const thongKeRong = {
  tongLog: 0,
  logHomNay: 0,
  logBayNgay: 0,
  hanhDongQuanTrong: 0,
  canhBaoGianLan: 0,
  canhBaoChoXuLy: 0,
  canhBaoMucCao: 0,
  logDangNhap: 0,
  logGiaoDich: 0,
  logTranhChap: 0,
  logLoiCanhBao: 0,
};

const nhomHanhDong = [
  "Đăng nhập",
  "Trả giá",
  "Duyệt phiên",
  "Từ chối phiên",
  "Hủy phiên",
  "Cập nhật đơn hàng",
  "Thanh toán",
  "Hoàn tiền",
  "Giải ngân",
  "Tạo tranh chấp",
  "Xử lý tranh chấp",
  "Khóa tài khoản",
  "Cấu hình hệ thống",
  "Khác",
];

const doiTuongLog = [
  "NguoiDung",
  "SanPham",
  "PhienDauGia",
  "LichSuTraGia",
  "DonHang",
  "ThanhToan",
  "Escrow",
  "VanChuyen",
  "TranhChap",
  "CauHinhHeThong",
  "XacThuc",
  "Khac",
];

const mucDoLog = ["Bình thường", "Cảnh báo", "Nguy hiểm"];

const dinhDangNgayGio = (value) => value
  ? new Intl.DateTimeFormat("vi-VN", { dateStyle: "short", timeStyle: "short" }).format(new Date(value))
  : "Không có dữ liệu";

const giaTri = (value) => {
  if (value === null || value === undefined || value === "") return "Không có dữ liệu";
  return value;
};

const thongBaoLoiThanThien = (err, macDinh) => {
  const thongBao = err.response?.data?.thongBao;
  if (!thongBao || /conversion|sql|jdbc|exception|stack|syntax|server/i.test(thongBao)) {
    return macDinh;
  }
  return thongBao;
};

const rutGon = (value, max = 120) => {
  const text = giaTri(value);
  if (text === "Không có dữ liệu") return text;
  return text.length > max ? `${text.slice(0, max)}...` : text;
};

function taoParams(filters) {
  const params = { page: filters.page, size: filters.size };
  ["keyword", "action", "objectType", "userId", "level", "fromDate", "toDate"].forEach((field) => {
    if (filters[field] !== "") params[field] = filters[field];
  });
  return params;
}

function taoFraudParams(filters) {
  const params = { page: filters.page, size: filters.size };
  ["keyword", "status", "level"].forEach((field) => {
    if (filters[field] !== "") params[field] = filters[field];
  });
  return params;
}

function escapeCsv(value) {
  return `"${String(value ?? "").replaceAll('"', '""')}"`;
}

function AuditLogPage() {
  const [filters, setFilters] = useState(FILTERS_MAC_DINH);
  const [fraudFilters, setFraudFilters] = useState(FRAUD_FILTERS_MAC_DINH);
  const [actions, setActions] = useState([]);
  const [thongKe, setThongKe] = useState(thongKeRong);
  const [data, setData] = useState({ noiDung: [], tongSo: 0, trang: 0, kichThuoc: 10, tongTrang: 0 });
  const [fraudData, setFraudData] = useState({ noiDung: [], tongSo: 0, trang: 0, kichThuoc: 10, tongTrang: 0 });
  const [loading, setLoading] = useState(true);
  const [fraudLoading, setFraudLoading] = useState(true);
  const [statsLoading, setStatsLoading] = useState(true);
  const [error, setError] = useState("");
  const [fraudError, setFraudError] = useState("");
  const [message, setMessage] = useState("");
  const [reloadKey, setReloadKey] = useState(0);
  const [selectedId, setSelectedId] = useState(null);
  const [detail, setDetail] = useState(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [processingAlertId, setProcessingAlertId] = useState(null);

  const params = useMemo(() => taoParams(filters), [filters]);
  const fraudParams = useMemo(() => taoFraudParams(fraudFilters), [fraudFilters]);
  const actionOptions = useMemo(() => [...new Set([...nhomHanhDong, ...actions])], [actions]);

  useEffect(() => {
    let huy = false;
    layHanhDongAuditLog()
      .then((result) => {
        if (!huy) setActions(result || []);
      })
      .catch(() => {
        if (!huy) setActions([]);
      });
    return () => {
      huy = true;
    };
  }, [reloadKey]);

  useEffect(() => {
    let huy = false;
    setStatsLoading(true);
    layThongKeAuditLog()
      .then((result) => {
        if (!huy) setThongKe(result || thongKeRong);
      })
      .catch((err) => {
        if (!huy) setMessage(thongBaoLoiThanThien(err, "Không thể tải thống kê nhật ký."));
      })
      .finally(() => {
        if (!huy) setStatsLoading(false);
      });
    return () => {
      huy = true;
    };
  }, [reloadKey]);

  useEffect(() => {
    let huy = false;
    setLoading(true);
    setError("");
    layDanhSachAuditLog(params)
      .then((result) => {
        if (!huy) setData(result || { noiDung: [], tongSo: 0, trang: 0, kichThuoc: 10, tongTrang: 0 });
      })
      .catch((err) => {
        console.error("Không thể tải nhật ký hệ thống", err);
        if (!huy) setError(thongBaoLoiThanThien(err, "Không thể tải nhật ký hệ thống. Vui lòng thử lại."));
      })
      .finally(() => {
        if (!huy) setLoading(false);
      });
    return () => {
      huy = true;
    };
  }, [params, reloadKey]);

  useEffect(() => {
    let huy = false;
    setFraudLoading(true);
    setFraudError("");
    layDanhSachCanhBaoGianLan(fraudParams)
      .then((result) => {
        if (!huy) setFraudData(result || { noiDung: [], tongSo: 0, trang: 0, kichThuoc: 10, tongTrang: 0 });
      })
      .catch((err) => {
        console.error("Không thể tải cảnh báo gian lận", err);
        if (!huy) setFraudError(thongBaoLoiThanThien(err, "Không thể tải cảnh báo hệ thống. Vui lòng thử lại."));
      })
      .finally(() => {
        if (!huy) setFraudLoading(false);
      });
    return () => {
      huy = true;
    };
  }, [fraudParams, reloadKey]);

  useEffect(() => {
    if (!selectedId) return undefined;
    let huy = false;
    setDetailLoading(true);
    setDetail(null);
    layChiTietAuditLog(selectedId)
      .then((result) => {
        if (!huy) setDetail(result);
      })
      .catch((err) => {
        if (!huy) setMessage(thongBaoLoiThanThien(err, "Không thể tải chi tiết nhật ký."));
      })
      .finally(() => {
        if (!huy) setDetailLoading(false);
      });
    return () => {
      huy = true;
    };
  }, [selectedId]);

  const taiLai = () => setReloadKey((value) => value + 1);

  const capNhatFilter = (field, value) => {
    setFilters((current) => ({ ...current, [field]: value, page: 0 }));
  };

  const capNhatFraudFilter = (field, value) => {
    setFraudFilters((current) => ({ ...current, [field]: value, page: 0 }));
  };

  const doiTrang = (trangMoi, kichThuocMoi = filters.size) => {
    setFilters((current) => ({ ...current, page: Math.max(trangMoi, 0), size: kichThuocMoi }));
  };

  const doiTrangCanhBao = (trangMoi) => {
    setFraudFilters((current) => ({ ...current, page: Math.max(trangMoi, 0) }));
  };

  const xuatCsv = () => {
    const rows = data.noiDung || [];
    const header = ["Mã log", "Thời gian", "Người thực hiện", "Email", "Hành động", "Đối tượng", "Mã đối tượng", "IP", "Nội dung chi tiết"];
    const body = rows.map((item) => [
      item.maLog,
      dinhDangNgayGio(item.thoiGian),
      item.nguoiThucHien?.hoTen || "Hệ thống",
      item.nguoiThucHien?.email || "",
      item.hanhDong || "",
      item.doiTuong || "",
      item.maDoiTuong || "",
      item.diaChiIp || "",
      item.noiDungChiTiet || "",
    ]);
    const csv = [header, ...body].map((row) => row.map(escapeCsv).join(",")).join("\r\n");
    const blob = new Blob([`\uFEFF${csv}`], { type: "text/csv;charset=utf-8;" });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = "nhat-ky-he-thong.csv";
    link.click();
    URL.revokeObjectURL(url);
  };

  const danhDauDaXem = async (id) => {
    if (!window.confirm(`Xác nhận đánh dấu cảnh báo #${id} đã xem/xử lý?`)) return;
    setProcessingAlertId(id);
    setMessage("");
    try {
      const result = await danhDauCanhBaoDaXem(id);
      setMessage(result?.thongBao || "Đã đánh dấu cảnh báo gian lận.");
      taiLai();
    } catch (err) {
      setMessage(thongBaoLoiThanThien(err, "Không thể đánh dấu cảnh báo."));
    } finally {
      setProcessingAlertId(null);
    }
  };

  return (
    <main className="audit-page">
      <header className="audit-header">
        <div>
          <span>ADMIN AUDIT LOG</span>
          <h1>Audit Log / Nhật ký hệ thống</h1>
          <p>Theo dõi log hoạt động, lọc sự kiện quan trọng và kiểm tra cảnh báo gian lận trong hệ thống đấu giá.</p>
        </div>
        <div className="audit-header__actions">
          <button type="button" onClick={taiLai}>Làm mới</button>
          <button type="button" onClick={xuatCsv} disabled={loading || !(data.noiDung || []).length}>Export CSV</button>
        </div>
      </header>

      {message && (
        <div className="audit-message">
          <span>{message}</span>
          <button type="button" onClick={() => setMessage("")}>Đóng</button>
        </div>
      )}

      <section className="audit-stats">
        {[
          ["Tổng log", thongKe.tongLog],
          ["Log hôm nay", thongKe.logHomNay],
          ["Hành động nhạy cảm", thongKe.hanhDongQuanTrong],
          ["Cảnh báo đáng ngờ", thongKe.canhBaoGianLan],
          ["Log đăng nhập", thongKe.logDangNhap],
          ["Log giao dịch", thongKe.logGiaoDich],
          ["Log tranh chấp", thongKe.logTranhChap],
          ["Log lỗi/cảnh báo", thongKe.logLoiCanhBao],
        ].map(([label, value]) => (
          <article key={label}>
            <span>{label}</span>
            <strong>{statsLoading ? "..." : Number(value || 0).toLocaleString("vi-VN")}</strong>
          </article>
        ))}
      </section>

      <section className="audit-card">
        <form className="audit-filters" onSubmit={(event) => event.preventDefault()}>
          <div className="audit-filters__search">
            <label htmlFor="audit-keyword">Từ khóa</label>
            <input
              id="audit-keyword"
              value={filters.keyword}
              onChange={(event) => capNhatFilter("keyword", event.target.value)}
              placeholder="Tên, email, hành động, đối tượng, mã đối tượng, nội dung"
            />
          </div>
          <div>
            <label htmlFor="audit-user">Người thực hiện</label>
            <input
              id="audit-user"
              value={filters.userId}
              onChange={(event) => capNhatFilter("userId", event.target.value)}
              placeholder="ID hoặc SYSTEM"
            />
          </div>
          <div>
            <label htmlFor="audit-action">Hành động</label>
            <select id="audit-action" value={filters.action} onChange={(event) => capNhatFilter("action", event.target.value)}>
              <option value="">Tất cả</option>
              {actionOptions.map((item) => <option value={item} key={item}>{item}</option>)}
            </select>
          </div>
          <div>
            <label htmlFor="audit-object">Đối tượng</label>
            <select id="audit-object" value={filters.objectType} onChange={(event) => capNhatFilter("objectType", event.target.value)}>
              <option value="">Tất cả</option>
              {doiTuongLog.map((item) => <option value={item} key={item}>{item}</option>)}
            </select>
          </div>
          <div>
            <label htmlFor="audit-level">Mức độ</label>
            <select id="audit-level" value={filters.level} onChange={(event) => capNhatFilter("level", event.target.value)}>
              <option value="">Tất cả</option>
              {mucDoLog.map((item) => <option value={item} key={item}>{item}</option>)}
            </select>
          </div>
          <div>
            <label htmlFor="audit-from-date">Từ ngày</label>
            <input id="audit-from-date" type="date" value={filters.fromDate} onChange={(event) => capNhatFilter("fromDate", event.target.value)} />
          </div>
          <div>
            <label htmlFor="audit-to-date">Đến ngày</label>
            <input id="audit-to-date" type="date" value={filters.toDate} onChange={(event) => capNhatFilter("toDate", event.target.value)} />
          </div>
          <div className="audit-filters__actions">
            <button type="button" onClick={taiLai}>Làm mới</button>
            <button type="button" onClick={() => setFilters(FILTERS_MAC_DINH)}>Đặt lại</button>
          </div>
        </form>
      </section>

      <section className="audit-card">
        <div className="audit-section-title">
          <div>
            <h2>Bảng nhật ký</h2>
            <p>Tổng {Number(data.tongSo || 0).toLocaleString("vi-VN")} log.</p>
          </div>
          <select value={filters.size} onChange={(event) => doiTrang(0, Number(event.target.value))}>
            {[10, 20, 50].map((size) => <option value={size} key={size}>{size}/trang</option>)}
          </select>
        </div>

        {error && <div className="audit-error">{error}</div>}

        {loading && (
          <div className="audit-table-state">
            {Array.from({ length: 8 }).map((_, index) => <span key={index} />)}
          </div>
        )}

        {!loading && !data.noiDung?.length && <div className="audit-empty">Chưa có nhật ký hệ thống.</div>}

        {!loading && !!data.noiDung?.length && (
          <>
            <div className="audit-table-wrap">
              <table className="audit-table">
                <thead>
                  <tr>
                    <th>Mã log</th>
                    <th>Thời gian</th>
                    <th>Người thực hiện</th>
                    <th>Hành động</th>
                    <th>Đối tượng</th>
                    <th>IP</th>
                    <th>Mức độ</th>
                    <th>Nội dung chi tiết</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {data.noiDung.map((item) => (
                    <tr key={item.maLog} className={item.quanTrong ? "audit-row--important" : ""}>
                      <td>#{item.maLog}</td>
                      <td>{dinhDangNgayGio(item.thoiGian)}</td>
                      <td>
                        <strong>{item.nguoiThucHien?.hoTen || "Hệ thống"}</strong>
                        <small>{item.nguoiThucHien?.email || "Không có email"}</small>
                      </td>
                      <td>
                        <span className={item.quanTrong ? "audit-status audit-status--important" : "audit-status"}>{giaTri(item.hanhDong)}</span>
                      </td>
                      <td>
                        <span className="audit-badge">{giaTri(item.doiTuong)}</span>
                        <small>{item.maDoiTuong ? `#${item.maDoiTuong}` : "Không có mã"}</small>
                      </td>
                      <td>{giaTri(item.diaChiIp)}</td>
                      <td><span className={`audit-badge audit-badge--${String(item.mucDo || "").toLowerCase().replace(" ", "")}`}>{item.mucDo || "Bình thường"}</span></td>
                      <td>{rutGon(item.noiDungChiTiet)}</td>
                      <td>
                        <button type="button" className="audit-row-action" onClick={() => setSelectedId(item.maLog)}>Chi tiết</button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="audit-pagination">
              <span>Trang {(data.trang || 0) + 1} / {data.tongTrang || 0}</span>
              <div>
                <button type="button" disabled={(data.trang || 0) <= 0} onClick={() => doiTrang((data.trang || 0) - 1)}>Trước</button>
                <button type="button" disabled={(data.trang || 0) + 1 >= (data.tongTrang || 0)} onClick={() => doiTrang((data.trang || 0) + 1)}>Sau</button>
              </div>
            </div>
          </>
        )}
      </section>

      <FraudAlertPanel
        data={fraudData}
        loading={fraudLoading}
        error={fraudError}
        filters={fraudFilters}
        onFilterChange={capNhatFraudFilter}
        onPageChange={doiTrangCanhBao}
        onRefresh={taiLai}
        onMarkReviewed={danhDauDaXem}
        processingId={processingAlertId}
      />

      {selectedId && (
        <AuditLogDetailModal
          detail={detail}
          loading={detailLoading}
          onClose={() => setSelectedId(null)}
        />
      )}
    </main>
  );
}

export default AuditLogPage;
