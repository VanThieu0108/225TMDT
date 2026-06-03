import { useEffect, useMemo, useState } from "react";
import TranhChapDetailModal from "../../../components/admin/tranhchap/TranhChapDetailModal";
import {
  layChiTietTranhChap,
  layDanhSachTranhChap,
  layThongKeTranhChap,
  layTrangThaiTranhChap,
  xuLyTranhChap,
} from "../../../dichvu/dichVuTranhChapQuanTri";
import "../../../kieudang/quanLyTranhChap.css";

const FILTERS_MAC_DINH = {
  tuKhoa: "",
  trangThai: "",
  tuNgay: "",
  denNgay: "",
  trang: 0,
  kichThuoc: 10,
};

const TRANG_THAI_NHANH = [
  ["", "Tất cả"],
  ["ChoXuLy", "Chờ xử lý"],
  ["DangXuLy", "Đang xử lý"],
  ["DaXuLy", "Đã xử lý"],
  ["DaHuy", "Đã hủy"],
];

const NHAN_TRANG_THAI = {
  ChoXuLy: "Chờ xử lý",
  DangXuLy: "Đang xử lý",
  DaXuLy: "Đã xử lý",
  DaHuy: "Đã hủy",
  DangGiu: "Đang giữ",
  DaHoanTra: "Đã hoàn trả",
  DaKhauTru: "Đã khấu trừ",
  DaHoanTien: "Đã hoàn tiền",
  DaGiaiNgan: "Đã giải ngân",
  HoanTien: "Hoàn tiền",
  GiaiNgan: "Giải ngân",
  TuChoi: "Từ chối",
  Khac: "Khác",
};

const thongKeRong = {
  tongTranhChap: 0,
  dangChoXuLy: 0,
  dangXuLy: 0,
  daXuLy: 0,
  daHuy: 0,
  tyLeTranhChap: 0,
  tyLeDaXuLy: 0,
  trongBayNgay: 0,
  tongTienBoiThuong: 0,
  tongPhiQuanLy: 0,
  theoTrangThai: {},
  theoKetQuaXuLy: {},
};

const dinhDangNgayGio = (value) => value
  ? new Intl.DateTimeFormat("vi-VN", { dateStyle: "short", timeStyle: "short" }).format(new Date(value))
  : "-";

const dinhDangTien = (value) => `${Number(value || 0).toLocaleString("vi-VN")} VND`;
const dinhDangTyLe = (value) => `${Number(value || 0).toLocaleString("vi-VN", { maximumFractionDigits: 2 })}%`;
const nhanTrangThai = (value) => NHAN_TRANG_THAI[value] || value || "-";
const chuaXuLy = (value) => !["DaXuLy", "DaHuy"].includes(value);

function taoParams(filters) {
  const params = { trang: filters.trang, kichThuoc: filters.kichThuoc };
  ["tuKhoa", "trangThai", "tuNgay", "denNgay"].forEach((field) => {
    if (filters[field] !== "") params[field] = filters[field];
  });
  return params;
}

function QuanLyTranhChap() {
  const [filters, setFilters] = useState(FILTERS_MAC_DINH);
  const [trangThai, setTrangThai] = useState([]);
  const [thongKe, setThongKe] = useState(thongKeRong);
  const [data, setData] = useState({ noiDung: [], tongSo: 0, trang: 0, kichThuoc: 10, tongTrang: 0 });
  const [loading, setLoading] = useState(true);
  const [statsLoading, setStatsLoading] = useState(true);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [reloadKey, setReloadKey] = useState(0);
  const [selectedId, setSelectedId] = useState(null);
  const [moFormXuLy, setMoFormXuLy] = useState(false);
  const [detail, setDetail] = useState(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [detailError, setDetailError] = useState("");
  const [resolving, setResolving] = useState(false);

  const params = useMemo(() => taoParams(filters), [filters]);

  useEffect(() => {
    let huy = false;
    layTrangThaiTranhChap()
      .then((result) => {
        if (!huy) setTrangThai(result || []);
      })
      .catch(() => {
        if (!huy) setTrangThai(["ChoXuLy", "DangXuLy", "DaXuLy", "DaHuy"]);
      });
    return () => {
      huy = true;
    };
  }, []);

  useEffect(() => {
    let huy = false;
    setStatsLoading(true);
    layThongKeTranhChap()
      .then((result) => {
        if (!huy) setThongKe({ ...thongKeRong, ...(result || {}) });
      })
      .catch((err) => {
        if (!huy) setMessage(err.response?.data?.thongBao || "Không thể tải thống kê tranh chấp.");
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
    layDanhSachTranhChap(params)
      .then((result) => {
        if (!huy) setData(result || { noiDung: [], tongSo: 0, trang: 0, kichThuoc: 10, tongTrang: 0 });
      })
      .catch((err) => {
        if (!huy) setError(err.response?.data?.thongBao || "Không thể tải danh sách tranh chấp.");
      })
      .finally(() => {
        if (!huy) setLoading(false);
      });
    return () => {
      huy = true;
    };
  }, [params, reloadKey]);

  useEffect(() => {
    if (!selectedId) return undefined;
    let huy = false;
    setDetailLoading(true);
    setDetail(null);
    setDetailError("");
    layChiTietTranhChap(selectedId)
      .then((result) => {
        if (!huy) setDetail(result);
      })
      .catch((err) => {
        if (!huy) {
          const thongBao = err.response?.data?.thongBao || "Không thể tải chi tiết tranh chấp. Vui lòng thử lại.";
          setDetailError(thongBao);
          setMessage(thongBao);
        }
      })
      .finally(() => {
        if (!huy) setDetailLoading(false);
      });
    return () => {
      huy = true;
    };
  }, [selectedId, reloadKey]);

  const capNhatFilter = (field, value) => {
    setFilters((current) => ({ ...current, [field]: value, trang: 0 }));
  };

  const taiLai = () => setReloadKey((value) => value + 1);
  const doiTrang = (trangMoi, kichThuocMoi = filters.kichThuoc) => {
    setFilters((current) => ({ ...current, trang: trangMoi, kichThuoc: kichThuocMoi }));
  };
  const moChiTiet = (id, xuLy = false) => {
    setSelectedId(id);
    setMoFormXuLy(xuLy);
    setDetailError("");
  };

  const xuLy = async (id, payload) => {
    setResolving(true);
    setMessage("");
    try {
      await xuLyTranhChap(id, payload);
      setMessage("Đã xử lý tranh chấp.");
      setSelectedId(null);
      setMoFormXuLy(false);
      taiLai();
    } catch (err) {
      setMessage(err.response?.data?.thongBao || "Xử lý tranh chấp thất bại.");
    } finally {
      setResolving(false);
    }
  };

  const statsCards = [
    ["Tổng tranh chấp", thongKe.tongTranhChap],
    ["Chờ xử lý", thongKe.dangChoXuLy],
    ["Đang xử lý", thongKe.dangXuLy],
    ["Đã xử lý", thongKe.daXuLy],
    ["Mới trong 7 ngày", thongKe.trongBayNgay],
  ];

  return (
    <main className="dispute-page">
      <header className="dispute-header">
        <div>
          <span>Quản trị tranh chấp</span>
          <h1>Quản lý ký quỹ & giải quyết tranh chấp</h1>
          <p>Theo dõi khiếu nại, minh chứng, tiền cọc và escrow phát sinh trong hệ thống đấu giá.</p>
        </div>
        <button type="button" onClick={taiLai}>Làm mới</button>
      </header>

      {message && (
        <div className="dispute-message">
          <span>{message}</span>
          <button type="button" onClick={() => setMessage("")}>Đóng</button>
        </div>
      )}

      <section className="dispute-stats">
        {statsCards.map(([label, value]) => (
          <article key={label}>
            <span>{label}</span>
            <strong>{statsLoading ? "..." : Number(value || 0).toLocaleString("vi-VN")}</strong>
          </article>
        ))}
      </section>

      <section className="dispute-card dispute-report">
        <div className="dispute-section-title">
          <div>
            <h2>Báo cáo nhanh</h2>
            <p>Tỷ lệ và dòng tiền phát sinh từ xử lý tranh chấp.</p>
          </div>
        </div>
        <div className="dispute-report-grid">
          <span>Tỷ lệ tranh chấp: <strong>{dinhDangTyLe(thongKe.tyLeTranhChap)}</strong></span>
          <span>Tỷ lệ đã xử lý: <strong>{dinhDangTyLe(thongKe.tyLeDaXuLy)}</strong></span>
          <span>Tổng bồi thường: <strong>{dinhDangTien(thongKe.tongTienBoiThuong)}</strong></span>
          <span>Tổng phí quản lý: <strong>{dinhDangTien(thongKe.tongPhiQuanLy)}</strong></span>
        </div>
        <div className="dispute-report-grid dispute-report-grid--compact">
          {Object.entries(thongKe.theoTrangThai || {}).map(([key, value]) => (
            <span key={key}>{nhanTrangThai(key)}: <strong>{Number(value || 0).toLocaleString("vi-VN")}</strong></span>
          ))}
          {Object.entries(thongKe.theoKetQuaXuLy || {}).map(([key, value]) => (
            <span key={key}>{nhanTrangThai(key)}: <strong>{Number(value || 0).toLocaleString("vi-VN")}</strong></span>
          ))}
        </div>
      </section>

      <section className="dispute-card">
        <div className="dispute-tabs" role="tablist" aria-label="Lọc nhanh trạng thái tranh chấp">
          {TRANG_THAI_NHANH.map(([value, label]) => (
            <button
              type="button"
              key={value || "all"}
              className={filters.trangThai === value ? "is-active" : ""}
              onClick={() => capNhatFilter("trangThai", value)}
            >
              {label}
            </button>
          ))}
        </div>

        <form className="dispute-filters" onSubmit={(event) => event.preventDefault()}>
          <div className="dispute-filters__search">
            <label>Tìm kiếm</label>
            <input
              value={filters.tuKhoa}
              onChange={(event) => capNhatFilter("tuKhoa", event.target.value)}
              placeholder="Mã tranh chấp, mã đơn hàng, email, tên người khiếu nại"
            />
          </div>
          <div>
            <label>Trạng thái</label>
            <select value={filters.trangThai} onChange={(event) => capNhatFilter("trangThai", event.target.value)}>
              <option value="">Tất cả</option>
              {trangThai.map((item) => <option value={item} key={item}>{nhanTrangThai(item)}</option>)}
            </select>
          </div>
          <div>
            <label>Từ ngày</label>
            <input type="date" value={filters.tuNgay} onChange={(event) => capNhatFilter("tuNgay", event.target.value)} />
          </div>
          <div>
            <label>Đến ngày</label>
            <input type="date" value={filters.denNgay} onChange={(event) => capNhatFilter("denNgay", event.target.value)} />
          </div>
          <div className="dispute-filters__actions">
            <button type="button" onClick={taiLai}>Làm mới</button>
            <button type="button" onClick={() => setFilters(FILTERS_MAC_DINH)}>Đặt lại</button>
          </div>
        </form>
      </section>

      <section className="dispute-card">
        <div className="dispute-section-title">
          <div>
            <h2>Danh sách tranh chấp</h2>
            <p>Tổng {Number(data.tongSo || 0).toLocaleString("vi-VN")} tranh chấp.</p>
          </div>
          <select value={filters.kichThuoc} onChange={(event) => doiTrang(0, Number(event.target.value))}>
            {[10, 20, 50].map((size) => <option value={size} key={size}>{size}/trang</option>)}
          </select>
        </div>

        {error && <div className="dispute-error">{error}</div>}
        {loading && <div className="dispute-table-state">{Array.from({ length: 8 }).map((_, index) => <span key={index} />)}</div>}
        {!loading && !data.noiDung?.length && <div className="dispute-empty">Không có tranh chấp nào.</div>}

        {!loading && !!data.noiDung?.length && (
          <>
            <div className="dispute-table-wrap">
              <table className="dispute-table">
                <thead>
                  <tr>
                    <th>Mã tranh chấp</th>
                    <th>Mã đơn hàng</th>
                    <th>Người khiếu nại</th>
                    <th>Người bị khiếu nại</th>
                    <th>Sản phẩm</th>
                    <th>Lý do</th>
                    <th>Trạng thái</th>
                    <th>Ngày tạo</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {data.noiDung.map((item) => (
                    <tr key={item.maTranhChap}>
                      <td>#{item.maTranhChap}</td>
                      <td>#{item.maDonHang}</td>
                      <td><strong>{item.nguoiKhieuNai || "-"}</strong><small>{item.emailNguoiKhieuNai || "-"}</small></td>
                      <td><strong>{item.nguoiBiKhieuNai || "-"}</strong><small>{item.emailNguoiBiKhieuNai || "-"}</small></td>
                      <td>{item.sanPhamLienQuan || "-"}</td>
                      <td>{item.lyDo || "-"}</td>
                      <td>
                        <span className={`dispute-status dispute-status--${String(item.trangThai || "").toLowerCase()}`}>{nhanTrangThai(item.trangThai)}</span>
                        <small>Ưu tiên: {nhanTrangThai(item.mucDoUuTien)}</small>
                      </td>
                      <td>{dinhDangNgayGio(item.ngayTao)}</td>
                      <td>
                        <div className="dispute-actions">
                          <button type="button" onClick={() => moChiTiet(item.maTranhChap)}>Xem chi tiết</button>
                          {chuaXuLy(item.trangThai) && <button type="button" onClick={() => moChiTiet(item.maTranhChap, true)}>Xử lý</button>}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="dispute-pagination">
              <span>Trang {(data.trang || 0) + 1} / {data.tongTrang || 0}</span>
              <div>
                <button type="button" disabled={(data.trang || 0) <= 0} onClick={() => doiTrang((data.trang || 0) - 1)}>Trước</button>
                <button type="button" disabled={(data.trang || 0) + 1 >= (data.tongTrang || 0)} onClick={() => doiTrang((data.trang || 0) + 1)}>Sau</button>
              </div>
            </div>
          </>
        )}
      </section>

      {selectedId && (
        <TranhChapDetailModal
          detail={detail}
          loading={detailLoading}
          error={detailError}
          resolving={resolving}
          openResolve={moFormXuLy}
          onToggleResolve={setMoFormXuLy}
          onClose={() => {
            setSelectedId(null);
            setMoFormXuLy(false);
            setDetailError("");
          }}
          onResolve={xuLy}
        />
      )}
    </main>
  );
}

export default QuanLyTranhChap;
