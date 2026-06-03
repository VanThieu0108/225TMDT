import { useEffect, useMemo, useState } from "react";
import DonHangDetailModal from "../../../components/admin/donhang/DonHangDetailModal";
import {
  capNhatTrangThaiDonHang,
  capNhatVanChuyenDonHang,
  giaiNganEscrowDonHang,
  hoanTienDonHang,
  huyDonHang,
  layChiTietDonHang,
  layDanhSachDonHang,
  layThongKeDonHang,
  layTrangThaiDonHang,
} from "../../../dichvu/dichVuDonHangQuanTri";
import "../../../kieudang/quanLyDonHang.css";

const FILTERS_MAC_DINH = {
  tuKhoa: "",
  trangThaiDonHang: "",
  trangThaiThanhToan: "",
  tuNgay: "",
  denNgay: "",
  trang: 0,
  kichThuoc: 10,
};

const THONG_KE_RONG = {
  tongDonHang: 0,
  choThanhToan: 0,
  daThanhToan: 0,
  dangGiao: 0,
  hoanThanh: 0,
  coTranhChap: 0,
  tongGmv: 0,
  doanhThuPhiNenTang: 0,
  escrowDangGiu: 0,
};

const TRANG_THAI_RONG = {
  donHang: [],
  thanhToan: [],
  escrow: [],
  vanChuyen: [],
};

const QUICK_FILTERS = [
  { label: "Tất cả", value: "" },
  { label: "Chờ thanh toán", value: "ChoThanhToan" },
  { label: "Đã thanh toán", value: "DaThanhToan" },
  { label: "Đang giao", value: "DangGiaoHang" },
  { label: "Hoàn thành", value: "HoanTat" },
  { label: "Tranh chấp", value: "TranhChap" },
  { label: "Đã hủy", value: "DaHuy" },
];

const NHAN_TRANG_THAI = {
  ChoThanhToan: "Chờ thanh toán",
  ChoThanhToanOnline: "Chờ thanh toán",
  ChoXuLyThanhToan: "Chờ xử lý thanh toán",
  DaThanhToan: "Đã thanh toán",
  ChoGiaoHang: "Chờ giao hàng",
  DangGiaoHang: "Đang giao hàng",
  DangGiao: "Đang giao",
  DaGiaoHang: "Đã giao hàng",
  HoanTat: "Hoàn tất",
  HoanThanh: "Hoàn thành",
  DaHoanThanh: "Đã hoàn thành",
  DaHuy: "Đã hủy",
  Huy: "Đã hủy",
  TranhChap: "Tranh chấp",
  HoanTien: "Hoàn tiền",
  DangXuLy: "Đang xử lý",
  ThanhCong: "Thành công",
  ThatBai: "Thất bại",
  DangGiu: "Đang giữ",
  ChoGiaiNgan: "Chờ giải ngân",
  DaGiaiNgan: "Đã giải ngân",
  DaHoanTien: "Đã hoàn tiền",
  ChoHoanTien: "Chờ hoàn tiền",
  DangVanChuyen: "Đang vận chuyển",
  DaGiao: "Đã giao",
  ChoLayHang: "Chờ lấy hàng",
  ChoXacNhan: "Chờ xác nhận",
};

const NHOM_TRANG_THAI = {
  ChoThanhToan: "warning",
  ChoThanhToanOnline: "warning",
  ChoXuLyThanhToan: "warning",
  ChoGiaoHang: "warning",
  ChoGiaiNgan: "warning",
  ChoHoanTien: "warning",
  ChoLayHang: "warning",
  ChoXacNhan: "warning",
  DangXuLy: "info",
  DangGiaoHang: "info",
  DangGiao: "info",
  DangVanChuyen: "info",
  DangGiu: "info",
  DaThanhToan: "success",
  ThanhCong: "success",
  DaGiaoHang: "success",
  DaGiao: "success",
  HoanTat: "success-strong",
  HoanThanh: "success-strong",
  DaHoanThanh: "success-strong",
  DaGiaiNgan: "success",
  HoanTien: "refund",
  DaHoanTien: "refund",
  DaHuy: "neutral-danger",
  Huy: "neutral-danger",
  ThatBai: "danger",
  TranhChap: "danger",
};

const ESCROW_CO_THE_HOAN = new Set(["DangGiu", "ChoHoanTien", "TranhChap"]);
const ESCROW_CO_THE_GIAI_NGAN = new Set(["DangGiu", "ChoGiaiNgan"]);
const DON_HANG_CO_THE_HUY = new Set(["ChoThanhToan", "DaThanhToan", "ChoGiaoHang", "DangGiaoHang", "DangGiao", "DaGiaoHang", "TranhChap"]);
const DON_HANG_DA_THANH_TOAN = new Set(["DaThanhToan", "ChoGiaoHang", "DangGiaoHang", "DangGiao", "DaGiaoHang", "DaGiao", "HoanTat", "HoanThanh", "DaHoanThanh"]);
const THANH_TOAN_THANH_CONG = new Set(["ThanhCong", "DaThanhToan"]);

const dinhDangTien = (value) => value == null ? "Chưa có dữ liệu" : `${Number(value).toLocaleString("vi-VN")} VND`;
const dinhDangSo = (value) => Number(value || 0).toLocaleString("vi-VN");
const dinhDangNgayGio = (value) => value
  ? new Intl.DateTimeFormat("vi-VN", { dateStyle: "short", timeStyle: "short" }).format(new Date(value))
  : "-";

function taoParams(filters) {
  const params = { trang: filters.trang, kichThuoc: filters.kichThuoc };
  ["tuKhoa", "trangThaiDonHang", "trangThaiThanhToan", "tuNgay", "denNgay"].forEach((field) => {
    if (filters[field] !== "") params[field] = filters[field];
  });
  return params;
}

function nhanTrangThai(value) {
  if (!value) return "Chưa có dữ liệu";
  return NHAN_TRANG_THAI[value] || value;
}

function nhomTrangThai(value) {
  return NHOM_TRANG_THAI[value] || "neutral";
}

function StatusBadge({ value }) {
  return (
    <span className={`order-status order-status--${nhomTrangThai(value)}`}>
      {nhanTrangThai(value)}
    </span>
  );
}

function coTheHoanTien(item) {
  return ESCROW_CO_THE_HOAN.has(item?.trangThaiEscrow) || THANH_TOAN_THANH_CONG.has(item?.trangThaiThanhToan);
}

function coTheHuy(item) {
  return DON_HANG_CO_THE_HUY.has(item?.trangThaiDonHang);
}

function coTheGiaiNgan(item) {
  return ESCROW_CO_THE_GIAI_NGAN.has(item?.trangThaiEscrow)
    && (DON_HANG_DA_THANH_TOAN.has(item?.trangThaiDonHang) || THANH_TOAN_THANH_CONG.has(item?.trangThaiThanhToan));
}

function QuanLyDonHang() {
  const [filters, setFilters] = useState(FILTERS_MAC_DINH);
  const [statuses, setStatuses] = useState(TRANG_THAI_RONG);
  const [thongKe, setThongKe] = useState(THONG_KE_RONG);
  const [data, setData] = useState({ noiDung: [], tongSo: 0, trang: 0, kichThuoc: 10, tongTrang: 0 });
  const [loading, setLoading] = useState(true);
  const [statsLoading, setStatsLoading] = useState(true);
  const [error, setError] = useState("");
  const [message, setMessage] = useState("");
  const [reloadKey, setReloadKey] = useState(0);
  const [selectedId, setSelectedId] = useState(null);
  const [initialAction, setInitialAction] = useState("status");
  const [detail, setDetail] = useState(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [processing, setProcessing] = useState(false);

  const params = useMemo(() => taoParams(filters), [filters]);

  useEffect(() => {
    let huy = false;
    layTrangThaiDonHang()
      .then((result) => {
        if (!huy) setStatuses(result || TRANG_THAI_RONG);
      })
      .catch(() => {
        if (!huy) setStatuses(TRANG_THAI_RONG);
      });
    return () => {
      huy = true;
    };
  }, [reloadKey]);

  useEffect(() => {
    let huy = false;
    setStatsLoading(true);
    layThongKeDonHang()
      .then((result) => {
        if (!huy) setThongKe(result || THONG_KE_RONG);
      })
      .catch((err) => {
        if (!huy) setMessage(err.response?.data?.thongBao || "Không thể tải thống kê đơn hàng.");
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
    layDanhSachDonHang(params)
      .then((result) => {
        if (!huy) setData(result || { noiDung: [], tongSo: 0, trang: 0, kichThuoc: 10, tongTrang: 0 });
      })
      .catch((err) => {
        if (!huy) setError(err.response?.data?.thongBao || "Không thể tải danh sách đơn hàng.");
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
    layChiTietDonHang(selectedId)
      .then((result) => {
        if (!huy) setDetail(result);
      })
      .catch((err) => {
        if (!huy) setMessage(err.response?.data?.thongBao || "Không thể tải chi tiết đơn hàng.");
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

  const datLai = () => {
    setFilters(FILTERS_MAC_DINH);
    setReloadKey((value) => value + 1);
  };

  const doiTrang = (trangMoi, kichThuocMoi = filters.kichThuoc) => {
    setFilters((current) => ({ ...current, trang: trangMoi, kichThuoc: kichThuocMoi }));
  };

  const moChiTiet = (id, action = "status") => {
    setSelectedId(id);
    setInitialAction(action);
  };

  const thucHien = async (callback, successMessage) => {
    setProcessing(true);
    setMessage("");
    try {
      const result = await callback();
      setMessage(result?.thongBao || successMessage);
      taiLai();
    } catch (err) {
      setMessage(err.response?.data?.thongBao || "Thao tác thất bại.");
    } finally {
      setProcessing(false);
    }
  };

  const capNhatTrangThai = (id, payload) => thucHien(
    () => capNhatTrangThaiDonHang(id, payload),
    "Đã cập nhật trạng thái đơn hàng.",
  );

  const hoanTien = (id, payload) => thucHien(
    () => hoanTienDonHang(id, payload),
    "Đã hoàn tiền đơn hàng.",
  );

  const huyDon = (id, payload) => thucHien(
    () => huyDonHang(id, payload),
    "Đã hủy đơn hàng.",
  );

  const capNhatVanChuyen = (id, payload) => thucHien(
    () => capNhatVanChuyenDonHang(id, payload),
    "Đã cập nhật vận chuyển.",
  );

  const giaiNgan = (id, payload) => thucHien(
    () => giaiNganEscrowDonHang(id, payload),
    "Đã giải ngân escrow.",
  );

  return (
    <main className="order-page">
      <header className="order-header">
        <div>
          <span>Quản trị đơn hàng</span>
          <h1>Quản lý đơn hàng & giao dịch</h1>
          <p>Theo dõi đơn hàng, thanh toán, giao dịch, escrow/ký quỹ và vận chuyển trong hệ thống đấu giá trực tuyến.</p>
        </div>
        <button type="button" onClick={taiLai}>Làm mới</button>
      </header>

      {message && (
        <div className="order-message">
          <span>{message}</span>
          <button type="button" onClick={() => setMessage("")}>Đóng</button>
        </div>
      )}

      <section className="order-stats">
        {[
          ["Tổng đơn hàng", thongKe.tongDonHang, "number"],
          ["Chờ thanh toán", thongKe.choThanhToan, "number"],
          ["Đã thanh toán", thongKe.daThanhToan, "number"],
          ["Đang giao", thongKe.dangGiao, "number"],
          ["Hoàn thành", thongKe.hoanThanh, "number"],
          ["Có tranh chấp", thongKe.coTranhChap, "number"],
          ["Tổng GMV", dinhDangTien(thongKe.tongGmv), "money"],
          ["Escrow đang giữ", dinhDangTien(thongKe.escrowDangGiu), "money"],
        ].map(([label, value, type]) => (
          <article key={label}>
            <span>{label}</span>
            <strong>{statsLoading ? "..." : type === "number" ? dinhDangSo(value) : value}</strong>
          </article>
        ))}
      </section>

      <section className="order-card order-quick-filter" aria-label="Lọc nhanh trạng thái đơn hàng">
        {QUICK_FILTERS.map((item) => (
          <button
            type="button"
            key={item.label}
            className={filters.trangThaiDonHang === item.value ? "is-active" : ""}
            onClick={() => capNhatFilter("trangThaiDonHang", item.value)}
          >
            {item.label}
          </button>
        ))}
      </section>

      <section className="order-card">
        <form className="order-filters" onSubmit={(event) => event.preventDefault()}>
          <label className="order-filters__search">
            <span>Tìm kiếm</span>
            <input
              value={filters.tuKhoa}
              onChange={(event) => capNhatFilter("tuKhoa", event.target.value)}
              placeholder="Mã đơn hàng, tên/email người mua, tên sản phẩm"
            />
          </label>
          <label>
            <span>Trạng thái đơn hàng</span>
            <select value={filters.trangThaiDonHang} onChange={(event) => capNhatFilter("trangThaiDonHang", event.target.value)}>
              <option value="">Tất cả</option>
              {(statuses.donHang || []).map((item) => <option value={item} key={item}>{nhanTrangThai(item)}</option>)}
            </select>
          </label>
          <label>
            <span>Trạng thái thanh toán</span>
            <select value={filters.trangThaiThanhToan} onChange={(event) => capNhatFilter("trangThaiThanhToan", event.target.value)}>
              <option value="">Tất cả</option>
              {(statuses.thanhToan || []).map((item) => <option value={item} key={item}>{nhanTrangThai(item)}</option>)}
            </select>
          </label>
          <label>
            <span>Từ ngày</span>
            <input type="date" value={filters.tuNgay} onChange={(event) => capNhatFilter("tuNgay", event.target.value)} />
          </label>
          <label>
            <span>Đến ngày</span>
            <input type="date" value={filters.denNgay} onChange={(event) => capNhatFilter("denNgay", event.target.value)} />
          </label>
          <div className="order-filters__actions">
            <button type="button" onClick={taiLai}>Làm mới</button>
            <button type="button" onClick={datLai}>Đặt lại</button>
          </div>
        </form>
      </section>

      <section className="order-card">
        <div className="order-section-title">
          <div>
            <h2>Danh sách đơn hàng</h2>
            <p>Tổng {dinhDangSo(data.tongSo)} đơn hàng.</p>
          </div>
          <label className="order-page-size">
            <span>Số dòng</span>
            <select value={filters.kichThuoc} onChange={(event) => doiTrang(0, Number(event.target.value))}>
              {[10, 20, 50].map((size) => <option value={size} key={size}>{size}/trang</option>)}
            </select>
          </label>
        </div>

        {error && <div className="order-error">{error}</div>}
        {loading && (
          <div className="order-table-state">
            {Array.from({ length: 8 }).map((_, index) => <span key={index} />)}
          </div>
        )}
        {!loading && !data.noiDung?.length && <div className="order-empty">Không có đơn hàng nào.</div>}

        {!loading && !!data.noiDung?.length && (
          <>
            <div className="order-table-wrap">
              <table className="order-table">
                <thead>
                  <tr>
                    <th>Mã đơn hàng</th>
                    <th>Người mua</th>
                    <th>Người bán</th>
                    <th>Sản phẩm</th>
                    <th className="order-table__money">Tổng tiền</th>
                    <th>Đơn hàng</th>
                    <th>Thanh toán</th>
                    <th>Escrow</th>
                    <th>Vận chuyển</th>
                    <th>Ngày tạo</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {data.noiDung.map((item) => (
                    <tr key={item.maDonHang}>
                      <td className="order-code">#{item.maDonHang}</td>
                      <td>
                        <strong>{item.nguoiMua?.hoTen || "-"}</strong>
                        <small>{item.nguoiMua?.email || "-"}</small>
                      </td>
                      <td>
                        <strong>{item.nguoiBan?.hoTen || "-"}</strong>
                        <small>{item.nguoiBan?.email || "-"}</small>
                      </td>
                      <td className="order-product" title={item.sanPham || ""}>{item.sanPham || "-"}</td>
                      <td className="order-table__money">{dinhDangTien(item.tongTien)}</td>
                      <td><StatusBadge value={item.trangThaiDonHang} /></td>
                      <td><StatusBadge value={item.trangThaiThanhToan} /></td>
                      <td><StatusBadge value={item.trangThaiEscrow} /></td>
                      <td><StatusBadge value={item.trangThaiVanChuyen} /></td>
                      <td>{dinhDangNgayGio(item.ngayTao)}</td>
                      <td>
                        <details className="order-action-menu">
                          <summary>Thao tác</summary>
                          <div>
                            <button type="button" className="order-action-menu__view" onClick={() => moChiTiet(item.maDonHang, "status")}>Xem chi tiết</button>
                            <button type="button" className="order-action-menu__update" onClick={() => moChiTiet(item.maDonHang, "status")}>Cập nhật trạng thái</button>
                            <button type="button" className="order-action-menu__shipping" onClick={() => moChiTiet(item.maDonHang, "shipping")}>Cập nhật vận chuyển</button>
                            <button type="button" className="order-action-menu__cancel" disabled={!coTheHuy(item)} onClick={() => moChiTiet(item.maDonHang, "cancel")}>Hủy đơn</button>
                            <button type="button" className="order-action-menu__refund" disabled={!coTheHoanTien(item)} onClick={() => moChiTiet(item.maDonHang, "refund")}>Hoàn tiền</button>
                            <button type="button" className="order-action-menu__release" disabled={!coTheGiaiNgan(item)} onClick={() => moChiTiet(item.maDonHang, "release")}>Giải ngân</button>
                          </div>
                        </details>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>

            <div className="order-pagination">
              <span>Trang {(data.trang || 0) + 1} / {data.tongTrang || 1}</span>
              <div>
                <button type="button" disabled={(data.trang || 0) <= 0} onClick={() => doiTrang((data.trang || 0) - 1)}>Trước</button>
                <button type="button" disabled={(data.trang || 0) + 1 >= (data.tongTrang || 0)} onClick={() => doiTrang((data.trang || 0) + 1)}>Sau</button>
              </div>
            </div>
          </>
        )}
      </section>

      {selectedId && (
        <DonHangDetailModal
          detail={detail}
          loading={detailLoading}
          statuses={statuses}
          processing={processing}
          initialAction={initialAction}
          onClose={() => setSelectedId(null)}
          onUpdateStatus={capNhatTrangThai}
          onRefund={hoanTien}
          onCancel={huyDon}
          onUpdateShipping={capNhatVanChuyen}
          onReleaseEscrow={giaiNgan}
          labelStatus={nhanTrangThai}
          groupStatus={nhomTrangThai}
        />
      )}
    </main>
  );
}

export default QuanLyDonHang;
