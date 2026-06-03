import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import CancelAuctionModal from "../../../components/admin/sanphamdaugia/CancelAuctionModal";
import PendingApprovalPanel from "../../../components/admin/sanphamdaugia/PendingApprovalPanel";
import ProductAuctionDetailModal from "../../../components/admin/sanphamdaugia/ProductAuctionDetailModal";
import ProductAuctionFilter from "../../../components/admin/sanphamdaugia/ProductAuctionFilter";
import ProductAuctionTable from "../../../components/admin/sanphamdaugia/ProductAuctionTable";
import RejectReasonModal from "../../../components/admin/sanphamdaugia/RejectReasonModal";
import {
  capNhatPhienDauGia,
  capNhatSanPham,
  duyetPhienDauGia,
  huyPhienDauGia,
  layBaoCaoViPham,
  layBoLocSanPhamDauGia,
  layChiTietSanPhamDauGia,
  layDieuKienDatCoc,
  layDanhSachSanPhamDauGia,
  layLichSuBidSanPham,
  laySanPhamChoDuyet,
  tuChoiPhienDauGia,
} from "../../../dichvu/adminProductAuctionManagementService";
import { nhanTrangThai } from "../../../components/admin/sanphamdaugia/formatters";
import "../../../kieudang/quanLySanPhamDauGia.css";

const FILTERS_MAC_DINH = {
  tuKhoa: "",
  trangThai: "",
  maDanhMuc: "",
  maNguoiBan: "",
  dangKyTu: "",
  dangKyDen: "",
  trang: 0,
  kichThuoc: 12,
};

const QUICK_STATUSES = [
  { value: "", label: "Tất cả" },
  { value: "ChoDuyet", label: "Chờ duyệt" },
  { value: "SapDienRa", label: "Sắp diễn ra" },
  { value: "DangDienRa", label: "Đang diễn ra" },
  { value: "DaKetThuc", label: "Đã kết thúc" },
  { value: "TuChoi", label: "Bị từ chối" },
  { value: "DaHuy", label: "Đã hủy" },
];

function taoParams(filters) {
  const params = { trang: filters.trang, kichThuoc: filters.kichThuoc };
  Object.entries(filters).forEach(([key, value]) => {
    if (!["trang", "kichThuoc"].includes(key) && value !== "") params[key] = value;
  });
  return params;
}

function ProductAuctionPage() {
  const navigate = useNavigate();
  const [tab, setTab] = useState("all");
  const [filters, setFilters] = useState(FILTERS_MAC_DINH);
  const [options, setOptions] = useState({ trangThai: [], danhMuc: [], nguoiBan: [] });
  const [data, setData] = useState({ noiDung: [], tongSo: 0, tongTrang: 0, trang: 0, kichThuoc: FILTERS_MAC_DINH.kichThuoc });
  const [pending, setPending] = useState([]);
  const [violations, setViolations] = useState([]);
  const [loading, setLoading] = useState(true);
  const [pendingLoading, setPendingLoading] = useState(true);
  const [violationsLoading, setViolationsLoading] = useState(false);
  const [error, setError] = useState("");
  const [toast, setToast] = useState("");
  const [reloadKey, setReloadKey] = useState(0);
  const [selectedId, setSelectedId] = useState(null);
  const [detail, setDetail] = useState(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [bids, setBids] = useState([]);
  const [bidsLoading, setBidsLoading] = useState(false);
  const [rejectItem, setRejectItem] = useState(null);
  const [cancelItem, setCancelItem] = useState(null);
  const [actionLoading, setActionLoading] = useState(false);

  const params = useMemo(() => taoParams(filters), [filters]);

  useEffect(() => {
    let huy = false;
    layBoLocSanPhamDauGia()
      .then((result) => {
        if (!huy) {
          const trangThai = result?.trangThai?.length ? result.trangThai : QUICK_STATUSES.filter((item) => item.value).map((item) => item.value);
          setOptions({ ...result, trangThai });
        }
      })
      .catch((err) => {
        if (!huy) setError(err.response?.data?.thongBao || "Không thể tải bộ lọc sản phẩm.");
      });
    return () => {
      huy = true;
    };
  }, []);

  useEffect(() => {
    let huy = false;
    setLoading(true);
    setError("");
    layDanhSachSanPhamDauGia(params)
      .then((result) => {
        if (!huy) setData(result || { noiDung: [], tongSo: 0, tongTrang: 0, trang: 0, kichThuoc: filters.kichThuoc });
      })
      .catch((err) => {
        if (!huy) setError(err.response?.data?.thongBao || "Không thể tải danh sách sản phẩm đấu giá.");
      })
      .finally(() => {
        if (!huy) setLoading(false);
      });
    return () => {
      huy = true;
    };
  }, [params, reloadKey, filters.kichThuoc]);

  useEffect(() => {
    let huy = false;
    setPendingLoading(true);
    laySanPhamChoDuyet()
      .then((result) => {
        if (!huy) setPending(result || []);
      })
      .catch((err) => {
        if (!huy) setToast(err.response?.data?.thongBao || "Không thể tải sản phẩm chờ duyệt.");
      })
      .finally(() => {
        if (!huy) setPendingLoading(false);
      });
    return () => {
      huy = true;
    };
  }, [reloadKey]);

  useEffect(() => {
    if (tab !== "violations") return undefined;
    let huy = false;
    setViolationsLoading(true);
    layBaoCaoViPham()
      .then((result) => {
        if (!huy) setViolations(result || []);
      })
      .catch((err) => {
        if (!huy) setToast(err.response?.data?.thongBao || "Không thể tải báo cáo vi phạm.");
      })
      .finally(() => {
        if (!huy) setViolationsLoading(false);
      });
    return () => {
      huy = true;
    };
  }, [tab, reloadKey]);

  useEffect(() => {
    if (!selectedId) return undefined;
    let huy = false;
    setDetailLoading(true);
    setBidsLoading(true);
    setDetail(null);
    setBids([]);

    layChiTietSanPhamDauGia(selectedId)
      .then((result) => {
        if (!huy) setDetail(result);
        if (!huy && result?.maPhienDauGia) {
          layDieuKienDatCoc(result.maPhienDauGia)
            .then((deposit) => {
              if (!huy && deposit) {
                setDetail((current) => (current ? ({
                  ...current,
                  soDuNguoiBan: deposit.soDuHienCo,
                  tienDatCocYeuCau: deposit.tienDatCocYeuCau,
                  tyLeDatCoc: deposit.tyLeDatCoc,
                  duDieuKienDatCoc: deposit.duDieuKien,
                }) : current));
              }
            })
            .catch(() => undefined);
        }
      })
      .catch((err) => {
        if (!huy) setToast(err.response?.data?.thongBao || "Không thể tải chi tiết sản phẩm.");
      })
      .finally(() => {
        if (!huy) setDetailLoading(false);
      });

    layLichSuBidSanPham(selectedId)
      .then((result) => {
        if (!huy) setBids(result || []);
      })
      .catch((err) => {
        if (!huy) setToast(err.response?.data?.thongBao || "Không thể tải lịch sử bid.");
      })
      .finally(() => {
        if (!huy) setBidsLoading(false);
      });

    return () => {
      huy = true;
    };
  }, [selectedId, reloadKey]);

  const taiLai = () => setReloadKey((value) => value + 1);

  const xuLyDuyet = async (item) => {
    if (!item.duDieuKienDatCoc) {
      setToast("Người bán chưa đủ điều kiện đặt cọc 30%, không thể duyệt phiên.");
      return;
    }
    if (!window.confirm(`Duyệt phiên đấu giá #${item.maPhienDauGia} cho ${item.tenSanPham}?`)) return;
    setActionLoading(true);
    try {
      await duyetPhienDauGia(item.maPhienDauGia);
      setToast("Đã duyệt phiên đấu giá.");
      taiLai();
    } catch (err) {
      setToast(err.response?.data?.thongBao || "Duyệt phiên thất bại.");
    } finally {
      setActionLoading(false);
    }
  };

  const xuLyTuChoi = async (item, lyDo) => {
    setActionLoading(true);
    try {
      await tuChoiPhienDauGia(item.maPhienDauGia, lyDo);
      setToast("Đã từ chối phiên đấu giá.");
      setRejectItem(null);
      taiLai();
    } catch (err) {
      setToast(err.response?.data?.thongBao || "Từ chối thất bại.");
    } finally {
      setActionLoading(false);
    }
  };

  const xuLyHuy = async (item, lyDo) => {
    setActionLoading(true);
    try {
      await huyPhienDauGia(item.maPhienDauGia, lyDo);
      setToast("Đã hủy phiên đấu giá.");
      setCancelItem(null);
      taiLai();
    } catch (err) {
      setToast(err.response?.data?.thongBao || "Hủy phiên thất bại.");
    } finally {
      setActionLoading(false);
    }
  };

  const xuLyLuuSanPham = async (maSanPham, payload) => {
    try {
      await capNhatSanPham(maSanPham, payload);
      setToast("Đã cập nhật sản phẩm.");
      taiLai();
    } catch (err) {
      setToast(err.response?.data?.thongBao || "Cập nhật sản phẩm thất bại.");
    }
  };

  const xuLyLuuPhien = async (maPhienDauGia, payload) => {
    try {
      await capNhatPhienDauGia(maPhienDauGia, payload);
      setToast("Đã cập nhật phiên đấu giá.");
      taiLai();
    } catch (err) {
      setToast(err.response?.data?.thongBao || "Cập nhật phiên đấu giá thất bại.");
    }
  };

  const doiTrang = (trangMoi, kichThuocMoi = filters.kichThuoc) => {
    setFilters((current) => ({ ...current, trang: trangMoi, kichThuoc: kichThuocMoi }));
  };

  const chonTrangThaiNhanh = (value) => {
    setFilters((current) => ({ ...current, trangThai: value, trang: 0 }));
    setTab("all");
  };

  return (
    <main className="pa-page">
      <header className="pa-header">
        <div>
          <span>Admin Product Auction</span>
          <h1>Quản lý Sản phẩm & Phiên đấu giá</h1>
          <p>Theo dõi sản phẩm, phiên đấu giá, duyệt hồ sơ, hủy phiên và xem lịch sử bid.</p>
        </div>
        <div className="pa-header__actions">
          <button type="button" onClick={() => navigate("/quantri/cauhinh")}>Quản lý danh mục</button>
          <button type="button" onClick={() => navigate("/quantri/bangdieukhien")}>Về Dashboard</button>
        </div>
      </header>

      {toast && (
        <div className="pa-toast">
          <span>{toast}</span>
          <button type="button" onClick={() => setToast("")}>Đóng</button>
        </div>
      )}

      <section className="pa-card">
        <ProductAuctionFilter
          filters={filters}
          options={options}
          onChange={setFilters}
          onSubmit={(event) => {
            event.preventDefault();
            setFilters((current) => ({ ...current, trang: 0 }));
          }}
          onReset={() => setFilters(FILTERS_MAC_DINH)}
        />
      </section>

      <section className="pa-card">
        <div className="pa-section-title">
          <div>
            <h2>Sản phẩm & phiên đấu giá</h2>
            <p>Tổng {(data.tongSo || 0).toLocaleString("vi-VN")} dòng, {pending.length} sản phẩm đang chờ duyệt.</p>
          </div>
          <div className="pa-tabs">
            <button type="button" className={tab === "all" ? "active" : ""} onClick={() => setTab("all")}>Danh sách</button>
            <button type="button" className={tab === "pending" ? "active" : ""} onClick={() => setTab("pending")}>Chờ duyệt</button>
            <button type="button" className={tab === "violations" ? "active" : ""} onClick={() => setTab("violations")}>Vi phạm</button>
            <button type="button" onClick={taiLai}>Tải lại</button>
          </div>
        </div>

        <div className="pa-quick-tabs">
          {QUICK_STATUSES.map((item) => (
            <button
              type="button"
              key={item.value || "all"}
              className={filters.trangThai === item.value ? "active" : ""}
              onClick={() => chonTrangThaiNhanh(item.value)}
            >
              {item.label}
            </button>
          ))}
        </div>
        {!!filters.trangThai && <p className="pa-current-filter">Đang lọc theo trạng thái: <strong>{nhanTrangThai(filters.trangThai)}</strong></p>}

        {error && <div className="pa-error">{error}</div>}

        {tab === "all" && (
          <>
            <ProductAuctionTable
              items={data.noiDung || []}
              loading={loading}
              onSelect={setSelectedId}
              onApprove={xuLyDuyet}
              onReject={setRejectItem}
              onCancel={setCancelItem}
            />
            <div className="pa-pagination">
              <span>Trang {(data.trang || 0) + 1} / {Math.max(data.tongTrang || 0, 1)}</span>
              <div>
                <select value={filters.kichThuoc} onChange={(event) => doiTrang(0, Number(event.target.value))}>
                  {[12, 24, 48].map((size) => <option key={size} value={size}>{size}/trang</option>)}
                </select>
                <button type="button" disabled={(data.trang || 0) <= 0} onClick={() => doiTrang((data.trang || 0) - 1)}>Trước</button>
                <button type="button" disabled={(data.trang || 0) + 1 >= (data.tongTrang || 0)} onClick={() => doiTrang((data.trang || 0) + 1)}>Sau</button>
              </div>
            </div>
          </>
        )}

        {tab === "pending" && (
          <PendingApprovalPanel items={pending} loading={pendingLoading} onSelect={setSelectedId} onApprove={xuLyDuyet} onReject={setRejectItem} />
        )}

        {tab === "violations" && (
          <ProductAuctionTable
            items={violations}
            loading={violationsLoading}
            onSelect={setSelectedId}
            onApprove={xuLyDuyet}
            onReject={setRejectItem}
            onCancel={setCancelItem}
          />
        )}
      </section>

      {selectedId && (
        <ProductAuctionDetailModal
          key={selectedId}
          detail={detail}
          bids={bids}
          loading={detailLoading}
          bidsLoading={bidsLoading}
          categories={options.danhMuc}
          onClose={() => setSelectedId(null)}
          onSaveProduct={xuLyLuuSanPham}
          onSaveAuction={xuLyLuuPhien}
          onApprove={xuLyDuyet}
          onReject={setRejectItem}
          onCancel={setCancelItem}
        />
      )}
      <RejectReasonModal item={rejectItem} loading={actionLoading} onClose={() => setRejectItem(null)} onSubmit={xuLyTuChoi} />
      <CancelAuctionModal item={cancelItem} loading={actionLoading} onClose={() => setCancelItem(null)} onSubmit={xuLyHuy} />
    </main>
  );
}

export default ProductAuctionPage;
