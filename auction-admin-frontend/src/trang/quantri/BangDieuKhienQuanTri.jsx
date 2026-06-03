import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import AlertPanel from "../../components/admin/dashboard/AlertPanel";
import { ChartCard, HorizontalBars } from "../../components/admin/dashboard/ChartCard";
import DashboardHeader from "../../components/admin/dashboard/DashboardHeader";
import FinancialSummary from "../../components/admin/dashboard/FinancialSummary";
import PendingProducts from "../../components/admin/dashboard/PendingProducts";
import QuickActionPanel from "../../components/admin/dashboard/QuickActionPanel";
import RecentActivity from "../../components/admin/dashboard/RecentActivity";
import RevenueChart from "../../components/admin/dashboard/RevenueChart";
import StatsCards from "../../components/admin/dashboard/StatsCards";
import { layDashboardAdmin } from "../../dichvu/dichVuBangDieuKhien";
import { dangXuatQuanTri } from "../../dichvu/dichVuXacThuc";
import "../../kieudang/bangDieuKhienQuanTri.css";

const duLieuRong = {
  tongQuan: { kpis: [] },
  taiChinh: {},
  doanhThu: [],
  auctionStatus: [],
  pendingProducts: [],
  disputes: [],
  endingSoon: [],
  recentActivity: [],
};

const layThongBaoLoi = (error) => {
  const thongBao = error?.response?.data?.thongBao;
  if (typeof thongBao === "string" && thongBao.length <= 180) return thongBao;
  return "Không thể tải dữ liệu dashboard. Vui lòng kiểm tra kết nối hoặc đăng nhập lại.";
};

function BangDieuKhienQuanTri() {
  const navigate = useNavigate();
  const [khoang, setKhoang] = useState("30d");
  const [lanTaiLai, setLanTaiLai] = useState(0);
  const [duLieu, setDuLieu] = useState(duLieuRong);
  const [dangTai, setDangTai] = useState(true);
  const [loi, setLoi] = useState("");
  const [lanCapNhatCuoi, setLanCapNhatCuoi] = useState(null);
  const thongTinQuanTri = useMemo(() => {
    try {
      return JSON.parse(localStorage.getItem("thongTinQuanTri"));
    } catch {
      return null;
    }
  }, []);

  useEffect(() => {
    let huy = false;
    setDangTai(true);
    setLoi("");

    layDashboardAdmin(khoang)
      .then((ketQua) => {
        if (!huy) {
          setDuLieu({ ...duLieuRong, ...ketQua });
          setLanCapNhatCuoi(new Date());
        }
      })
      .catch((error) => {
        if (!huy) {
          setLoi(layThongBaoLoi(error));
          setDuLieu(duLieuRong);
        }
      })
      .finally(() => {
        if (!huy) setDangTai(false);
      });

    return () => {
      huy = true;
    };
  }, [khoang, lanTaiLai]);

  useEffect(() => {
    const boDem = window.setInterval(() => {
      setLanTaiLai((value) => value + 1);
    }, 60000);

    return () => window.clearInterval(boDem);
  }, []);

  const xuLyDangXuat = async () => {
    try {
      await dangXuatQuanTri();
    } finally {
      localStorage.removeItem("thongTinQuanTri");
      navigate("/dangnhap", { replace: true });
    }
  };

  const trangThaiDauGia = (duLieu.auctionStatus || []).map((item) => ({
    nhan: hienThiTrangThaiDauGia(item.trangThai),
    giaTri: item.soLuong,
  }));

  return (
    <main className="admin-dashboard">
      <DashboardHeader
        thongTinQuanTri={thongTinQuanTri}
        khoang={khoang}
        dangTai={dangTai}
        lanCapNhatCuoi={lanCapNhatCuoi}
        onChangeKhoang={setKhoang}
        onRefresh={() => setLanTaiLai((value) => value + 1)}
        onLogout={xuLyDangXuat}
      />

      {loi && (
        <section className="dashboard-error">
          <strong>Lỗi tải dữ liệu</strong>
          <p>{loi}</p>
          <button type="button" onClick={() => setLanTaiLai((value) => value + 1)}>Tải lại</button>
        </section>
      )}

      <StatsCards kpis={duLieu.tongQuan?.kpis || []} loading={dangTai} />
      <FinancialSummary data={duLieu.taiChinh} loading={dangTai} />

      <section className="dashboard-chart-grid dashboard-chart-grid--compact">
        <RevenueChart data={duLieu.doanhThu} />
        <ChartCard title="Trạng thái phiên đấu giá" subtitle="Phân loại các phiên hiện có trong hệ thống">
          <HorizontalBars data={trangThaiDauGia} />
        </ChartCard>
      </section>

      <section className="dashboard-main-grid">
        <div className="dashboard-main-grid__left">
          <PendingProducts items={duLieu.pendingProducts} />
          <AlertPanel data={duLieu} />
        </div>
        <aside className="dashboard-main-grid__right">
          <QuickActionPanel />
          <RecentActivity items={duLieu.recentActivity} />
        </aside>
      </section>
    </main>
  );
}

const hienThiTrangThaiDauGia = (trangThai) => {
  const banDo = {
    ChoDuyet: "Chờ duyệt",
    SapDienRa: "Sắp diễn ra",
    DangDienRa: "Đang diễn ra",
    DaKetThuc: "Đã kết thúc",
    DaHuy: "Đã hủy",
    ThatBai: "Thất bại",
  };
  return banDo[trangThai] || trangThai || "Chưa xác định";
};

export default BangDieuKhienQuanTri;
