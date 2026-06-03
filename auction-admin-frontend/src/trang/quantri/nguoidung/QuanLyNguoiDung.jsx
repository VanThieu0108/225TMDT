import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import UserDetailModal from "../../../components/admin/nguoidung/UserDetailModal";
import UserFilters from "../../../components/admin/nguoidung/UserFilters";
import UserPagination from "../../../components/admin/nguoidung/UserPagination";
import UserReasonModal from "../../../components/admin/nguoidung/UserReasonModal";
import UserTable from "../../../components/admin/nguoidung/UserTable";
import {
  khoaNguoiDung,
  layBoLocNguoiDung,
  layChiTietNguoiDung,
  layDanhSachNguoiDung,
  moKhoaNguoiDung,
  resetMatKhauNguoiDung,
  xoaMemNguoiDung,
} from "../../../dichvu/dichVuNguoiDungQuanTri";
import "../../../kieudang/quanLyNguoiDung.css";

const FILTERS_MAC_DINH = {
  tuKhoa: "",
  vaiTro: "",
  trangThai: "",
  diemUyTinTu: "",
  soDuTu: "",
  trang: 0,
  kichThuoc: 10,
};

const ACTION_LABEL = {
  lock: "khóa tài khoản",
  unlock: "mở khóa tài khoản",
  reset: "reset mật khẩu",
  delete: "xóa mềm tài khoản",
};

function QuanLyNguoiDung() {
  const navigate = useNavigate();
  const [filters, setFilters] = useState(FILTERS_MAC_DINH);
  const [duLieu, setDuLieu] = useState({ noiDung: [], tongSo: 0, tongTrang: 0, trang: 0, kichThuoc: 10 });
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [toast, setToast] = useState("");
  const [selectedId, setSelectedId] = useState(null);
  const [detail, setDetail] = useState(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [reloadKey, setReloadKey] = useState(0);
  const [boLoc, setBoLoc] = useState({ vaiTro: [], trangThai: [] });
  const [modalLyDo, setModalLyDo] = useState(null);
  const [lyDo, setLyDo] = useState("");
  const [loiLyDo, setLoiLyDo] = useState("");
  const [dangXuLyHanhDong, setDangXuLyHanhDong] = useState(false);

  const params = useMemo(() => {
    const ketQua = { trang: filters.trang, kichThuoc: filters.kichThuoc };
    ["tuKhoa", "vaiTro", "trangThai", "diemUyTinTu", "soDuTu"].forEach((field) => {
      if (filters[field] !== "") ketQua[field] = filters[field];
    });
    return ketQua;
  }, [filters]);

  useEffect(() => {
    let huy = false;
    layBoLocNguoiDung()
      .then((ketQua) => {
        if (!huy) setBoLoc({ vaiTro: ketQua?.vaiTro || [], trangThai: ketQua?.trangThai || [] });
      })
      .catch((err) => {
        if (!huy) setError(err.response?.data?.thongBao || "Không thể tải dữ liệu bộ lọc người dùng.");
      });
    return () => {
      huy = true;
    };
  }, []);

  useEffect(() => {
    let huy = false;
    setLoading(true);
    setError("");
    layDanhSachNguoiDung(params)
      .then((ketQua) => {
        if (!huy) setDuLieu(ketQua);
      })
      .catch((err) => {
        if (!huy) setError(err.response?.data?.thongBao || "Không thể tải danh sách người dùng.");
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
    layChiTietNguoiDung(selectedId)
      .then((ketQua) => {
        if (!huy) setDetail(ketQua);
      })
      .catch((err) => {
        if (!huy) setToast(err.response?.data?.thongBao || "Không thể tải chi tiết người dùng.");
      })
      .finally(() => {
        if (!huy) setDetailLoading(false);
      });
    return () => {
      huy = true;
    };
  }, [selectedId, reloadKey]);

  const xuLySubmit = (event) => {
    event.preventDefault();
    setFilters((value) => ({ ...value, trang: 0 }));
  };

  const doiTrang = (trangMoi, kichThuocMoi = filters.kichThuoc) => {
    setFilters((value) => ({ ...value, trang: trangMoi, kichThuoc: kichThuocMoi }));
  };

  const moModalLyDo = (hanhDong, user) => {
    setModalLyDo({ hanhDong, user });
    setLyDo("");
    setLoiLyDo("");
  };

  const dongModalLyDo = () => {
    if (dangXuLyHanhDong) return;
    setModalLyDo(null);
    setLyDo("");
    setLoiLyDo("");
  };

  const thucThiHanhDong = async (hanhDong, user) => {
    if (hanhDong === "lock" || hanhDong === "delete") {
      moModalLyDo(hanhDong, user);
      return;
    }

    const xacNhan = window.confirm(`Bạn chắc chắn muốn ${ACTION_LABEL[hanhDong]} cho ${user.hoTen}?`);
    if (!xacNhan) return;

    try {
      let ketQua;
      if (hanhDong === "lock") ketQua = await khoaNguoiDung(user.maNguoiDung);
      if (hanhDong === "unlock") ketQua = await moKhoaNguoiDung(user.maNguoiDung);
      if (hanhDong === "reset") ketQua = await resetMatKhauNguoiDung(user.maNguoiDung);
      if (hanhDong === "delete") ketQua = await xoaMemNguoiDung(user.maNguoiDung);
      setToast(ketQua?.matKhauMoi ? `${ketQua.thongBao}. Mật khẩu mới: ${ketQua.matKhauMoi}` : ketQua?.thongBao || "Thao tác thành công.");
      setReloadKey((value) => value + 1);
      if (hanhDong === "delete") setSelectedId(null);
    } catch (err) {
      setToast(err.response?.data?.thongBao || "Thao tác thất bại.");
    }
  };

  const xacNhanHanhDongCoLyDo = async () => {
    const lyDoHopLe = lyDo.trim();
    if (!lyDoHopLe) {
      setLoiLyDo("Vui lòng nhập lý do trước khi gửi.");
      return;
    }
    if (!modalLyDo) return;

    setDangXuLyHanhDong(true);
    setLoiLyDo("");
    try {
      const { hanhDong, user } = modalLyDo;
      const ketQua = hanhDong === "lock"
        ? await khoaNguoiDung(user.maNguoiDung, lyDoHopLe)
        : await xoaMemNguoiDung(user.maNguoiDung, lyDoHopLe);
      setToast(ketQua?.thongBao || "Thao tác thành công.");
      setReloadKey((value) => value + 1);
      if (hanhDong === "delete") setSelectedId(null);
      setModalLyDo(null);
      setLyDo("");
    } catch (err) {
      setLoiLyDo(err.response?.data?.thongBao || "Thao tác thất bại.");
    } finally {
      setDangXuLyHanhDong(false);
    }
  };

  return (
    <main className="user-management-page">
      <header className="user-management-header">
        <div>
          <span>Admin User Management</span>
          <h1>Quản lý người dùng</h1>
          <p>Kiểm soát tài khoản, vai trò, số dư, đặt cọc 30%, lịch sử giao dịch và hoạt động đấu giá.</p>
        </div>
        <button type="button" onClick={() => navigate("/quantri/bangdieukhien")}>Về Dashboard</button>
      </header>

      {toast && (
        <div className="user-toast">
          <span>{toast}</span>
          <button type="button" onClick={() => setToast("")}>Đóng</button>
        </div>
      )}

      <section className="user-management-card">
        <UserFilters
          filters={filters}
          onChange={setFilters}
          onSubmit={xuLySubmit}
          onReset={() => setFilters(FILTERS_MAC_DINH)}
          roles={boLoc.vaiTro}
          statuses={boLoc.trangThai}
        />
      </section>

      <section className="user-management-card">
        <div className="user-section-title">
          <div>
            <h2>Danh sách người dùng</h2>
            <p>Hiển thị số dư khả dụng, số dư đặt cọc và cảnh báo thiếu đặt cọc.</p>
          </div>
          <button type="button" onClick={() => setReloadKey((value) => value + 1)}>Tải lại</button>
        </div>

        {error && <div className="user-error">{error}</div>}
        <UserTable users={duLieu.noiDung || []} loading={loading} onSelect={setSelectedId} onAction={thucThiHanhDong} />
        <UserPagination
          page={duLieu.trang || filters.trang}
          totalPages={duLieu.tongTrang || 0}
          total={duLieu.tongSo || 0}
          pageSize={duLieu.kichThuoc || filters.kichThuoc}
          onChange={doiTrang}
        />
      </section>

      {selectedId && (
        <UserDetailModal
          detail={detail}
          loading={detailLoading}
          onClose={() => setSelectedId(null)}
          onAction={thucThiHanhDong}
        />
      )}

      {modalLyDo && (
        <UserReasonModal
          action={modalLyDo.hanhDong}
          user={modalLyDo.user}
          value={lyDo}
          error={loiLyDo}
          loading={dangXuLyHanhDong}
          onChange={(value) => {
            setLyDo(value);
            if (loiLyDo) setLoiLyDo("");
          }}
          onClose={dongModalLyDo}
          onSubmit={xacNhanHanhDongCoLyDo}
        />
      )}
    </main>
  );
}

export default QuanLyNguoiDung;
