import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import AdminLayout from "./components/admin/layout/AdminLayout";
import ProtectedAdminRoute from "./components/admin/layout/ProtectedAdminRoute";
import DangNhapQuanTri from "./trang/xacthuc/DangNhapQuanTri";
import BangDieuKhienQuanTri from "./trang/quantri/BangDieuKhienQuanTri";
import QuanLyNguoiDung from "./trang/quantri/nguoidung/QuanLyNguoiDung";
import ProductAuctionPage from "./trang/quantri/sanphamdaugia/ProductAuctionPage";
import QuanLyTranhChap from "./trang/quantri/tranhchap/QuanLyTranhChap";
import QuanLyDonHang from "./trang/quantri/donhang/QuanLyDonHang";
import AuditLogPage from "./trang/quantri/auditlog/AuditLogPage";
import BaoCaoThongKe from "./trang/quantri/baocao/BaoCaoThongKe";
import CauHinhHeThongPage from "./trang/quantri/cauhinh/CauHinhHeThongPage";
import TrangCaNhanAdmin from "./trang/quantri/hoso/TrangCaNhanAdmin";

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Navigate to="/dangnhap" replace />} />
        <Route path="/dangnhap" element={<DangNhapQuanTri />} />
        <Route
          path="/quantri"
          element={
            <ProtectedAdminRoute>
              <AdminLayout />
            </ProtectedAdminRoute>
          }
        >
          <Route index element={<Navigate to="/quantri/bangdieukhien" replace />} />
          <Route path="bangdieukhien" element={<BangDieuKhienQuanTri />} />
          <Route path="nguoidung" element={<QuanLyNguoiDung />} />
          <Route path="sanpham-daugia" element={<ProductAuctionPage />} />
          <Route path="sanpham" element={<ProductAuctionPage />} />
          <Route path="daugia" element={<ProductAuctionPage />} />
          <Route path="tranhchap" element={<QuanLyTranhChap />} />
          <Route path="donhang" element={<QuanLyDonHang />} />
          <Route path="baocao" element={<BaoCaoThongKe />} />
          <Route path="audit-log" element={<AuditLogPage />} />
          <Route path="cauhinh" element={<CauHinhHeThongPage />} />
          <Route path="trang-ca-nhan" element={<TrangCaNhanAdmin />} />
          <Route path="profile" element={<TrangCaNhanAdmin />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
