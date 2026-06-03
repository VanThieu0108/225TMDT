package org.com.daugia.auctionbackend.quantri.donhang.dichvu;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.donhang.dto.ChiTietDonHangQuanTriDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.DonHangQuanTriDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.KetQuaThaoTacDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.ThongKeDonHangQuanTriDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.TrangDonHangQuanTriDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.TrangThaiDonHangQuanTriDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.YeuCauCapNhatTrangThaiDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.YeuCauCapNhatVanChuyenDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.YeuCauGiaiNganEscrowDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.YeuCauHoanTienDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.dto.YeuCauHuyDonHangDto;
import org.com.daugia.auctionbackend.quantri.donhang.kho.KhoDonHangQuanTri;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DichVuDonHangQuanTri {

    private static final Set<String> ESCROW_CO_THE_HOAN = Set.of("DangGiu", "ChoHoanTien", "TranhChap");
    private static final Set<String> ESCROW_CO_THE_GIAI_NGAN = Set.of("DangGiu", "ChoGiaiNgan");
    private static final Set<String> DON_HANG_CO_THE_HUY = Set.of("ChoThanhToan", "DaThanhToan", "ChoGiaoHang", "DangGiaoHang", "DangGiao", "DaGiaoHang", "TranhChap");
    private static final Set<String> DON_HANG_DA_THANH_TOAN = Set.of("DaThanhToan", "ChoGiaoHang", "DangGiaoHang", "DangGiao", "DaGiaoHang", "DaGiao", "HoanTat", "HoanThanh", "DaHoanThanh");
    private static final Set<String> THANH_TOAN_THANH_CONG = Set.of("ThanhCong", "DaThanhToan");
    private static final Set<String> TRANG_THAI_CAN_GHI_CHU = Set.of("DaHuy", "HoanTien", "TranhChap");

    private final KhoDonHangQuanTri khoDonHangQuanTri;

    public TrangDonHangQuanTriDto timKiem(String tuKhoa, String trangThaiDonHang, String trangThaiThanhToan, String tuNgay, String denNgay, int trang, int kichThuoc) {
        int trangHopLe = Math.max(trang, 0);
        int kichThuocHopLe = Math.min(Math.max(kichThuoc, 5), 100);
        LocalDateTime mocTuNgay = parseNgay(tuNgay, false);
        LocalDateTime mocDenNgay = parseNgay(denNgay, true);
        long tongSo = khoDonHangQuanTri.dem(tuKhoa, trangThaiDonHang, trangThaiThanhToan, mocTuNgay, mocDenNgay);
        List<DonHangQuanTriDto> noiDung = khoDonHangQuanTri.timKiem(tuKhoa, trangThaiDonHang, trangThaiThanhToan, mocTuNgay, mocDenNgay, trangHopLe, kichThuocHopLe);
        int tongTrang = tongSo == 0 ? 0 : (int) Math.ceil((double) tongSo / kichThuocHopLe);
        return new TrangDonHangQuanTriDto(noiDung, tongSo, trangHopLe, kichThuocHopLe, tongTrang);
    }

    public ChiTietDonHangQuanTriDto chiTiet(Integer maDonHang) {
        return khoDonHangQuanTri.chiTiet(maDonHang);
    }

    public ThongKeDonHangQuanTriDto thongKe() {
        return khoDonHangQuanTri.thongKe();
    }

    public TrangThaiDonHangQuanTriDto layTrangThai() {
        return new TrangThaiDonHangQuanTriDto(
                khoDonHangQuanTri.layTrangThaiDonHang(),
                khoDonHangQuanTri.layTrangThaiThanhToan(),
                khoDonHangQuanTri.layTrangThaiEscrow(),
                khoDonHangQuanTri.layTrangThaiVanChuyen()
        );
    }

    public KetQuaThaoTacDonHangDto capNhatTrangThai(Integer maAdmin, Integer maDonHang, YeuCauCapNhatTrangThaiDonHangDto yeuCau) {
        kiemTraAdmin(maAdmin);
        String trangThaiMoi = yeuCau == null ? null : yeuCau.trangThaiMoi();
        if (trangThaiMoi == null || trangThaiMoi.isBlank()) {
            throw new RuntimeException("Vui lòng chọn trạng thái mới");
        }
        String trangThaiDaChuanHoa = trangThaiMoi.trim();
        Set<String> trangThaiHopLe = new HashSet<>(khoDonHangQuanTri.layTrangThaiDonHang());
        if (!trangThaiHopLe.contains(trangThaiDaChuanHoa)) {
            throw new RuntimeException("Trạng thái đơn hàng không hợp lệ: " + trangThaiDaChuanHoa);
        }
        if (TRANG_THAI_CAN_GHI_CHU.contains(trangThaiDaChuanHoa) && rong(yeuCau.lyDo()) && rong(yeuCau.ghiChuNoiBo())) {
            throw new RuntimeException("Vui lòng nhập lý do hoặc ghi chú nội bộ");
        }
        String trangThaiHienTai = khoDonHangQuanTri.layTrangThaiHienTai(maDonHang);
        if (trangThaiDaChuanHoa.equals(trangThaiHienTai)) {
            throw new RuntimeException("Đơn hàng đã ở trạng thái " + trangThaiDaChuanHoa);
        }
        khoDonHangQuanTri.capNhatTrangThai(maAdmin, maDonHang, trangThaiDaChuanHoa, yeuCau.lyDo(), yeuCau.ghiChuNoiBo());
        return new KetQuaThaoTacDonHangDto(maDonHang, trangThaiDaChuanHoa, "Đã cập nhật trạng thái đơn hàng");
    }

    public KetQuaThaoTacDonHangDto hoanTien(Integer maAdmin, Integer maDonHang, YeuCauHoanTienDonHangDto yeuCau) {
        kiemTraAdmin(maAdmin);
        BigDecimal soTienHoan = yeuCau == null ? null : yeuCau.soTienHoan();
        if (soTienHoan == null || soTienHoan.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Số tiền hoàn phải lớn hơn 0");
        }
        if (rong(yeuCau.lyDo())) {
            throw new RuntimeException("Vui lòng nhập lý do hoàn tiền");
        }

        KhoDonHangQuanTri.TomTatEscrowDonHang escrow = khoDonHangQuanTri.layTomTatEscrow(maDonHang);
        String thanhToanGanNhat = khoDonHangQuanTri.layTrangThaiThanhToanGanNhat(maDonHang);
        if ((escrow.soTien().compareTo(BigDecimal.ZERO) <= 0 || !ESCROW_CO_THE_HOAN.contains(escrow.trangThai()))
                && !THANH_TOAN_THANH_CONG.contains(thanhToanGanNhat)) {
            throw new RuntimeException("Đơn hàng chưa thanh toán hoặc escrow chưa ở trạng thái phù hợp để hoàn tiền");
        }
        if (escrow.soTien().compareTo(BigDecimal.ZERO) > 0 && soTienHoan.compareTo(escrow.soTien()) > 0) {
            throw new RuntimeException("Số tiền hoàn không được lớn hơn số tiền escrow đang giữ");
        }

        khoDonHangQuanTri.hoanTienThuCong(maAdmin, maDonHang, soTienHoan, yeuCau.lyDo(), yeuCau.ghiChuNoiBo());
        return new KetQuaThaoTacDonHangDto(maDonHang, "HoanTien", "Đã hoàn tiền đơn hàng");
    }

    public KetQuaThaoTacDonHangDto huyDon(Integer maAdmin, Integer maDonHang, YeuCauHuyDonHangDto yeuCau) {
        kiemTraAdmin(maAdmin);
        if (yeuCau == null || rong(yeuCau.lyDo())) {
            throw new RuntimeException("Vui lòng nhập lý do hủy đơn");
        }
        String trangThaiHienTai = khoDonHangQuanTri.layTrangThaiHienTai(maDonHang);
        if (!DON_HANG_CO_THE_HUY.contains(trangThaiHienTai)) {
            throw new RuntimeException("Không thể hủy đơn ở trạng thái hiện tại");
        }
        String trangThaiThanhToan = khoDonHangQuanTri.layTrangThaiThanhToanGanNhat(maDonHang);
        if (THANH_TOAN_THANH_CONG.contains(trangThaiThanhToan) && rong(yeuCau.ghiChuNoiBo())) {
            throw new RuntimeException("Đơn đã thanh toán, vui lòng ghi chú hướng xử lý hoàn tiền trước khi hủy");
        }
        khoDonHangQuanTri.huyDon(maAdmin, maDonHang, yeuCau.lyDo(), yeuCau.ghiChuNoiBo());
        return new KetQuaThaoTacDonHangDto(maDonHang, "DaHuy", "Đã hủy đơn hàng");
    }

    public KetQuaThaoTacDonHangDto capNhatVanChuyen(Integer maAdmin, Integer maDonHang, YeuCauCapNhatVanChuyenDto yeuCau) {
        kiemTraAdmin(maAdmin);
        if (yeuCau == null || rong(yeuCau.trangThai())) {
            throw new RuntimeException("Vui lòng chọn trạng thái vận chuyển");
        }
        khoDonHangQuanTri.capNhatVanChuyen(
                maAdmin,
                maDonHang,
                yeuCau.donViVanChuyen(),
                yeuCau.maVanDon(),
                yeuCau.trangThai().trim(),
                parseNgay(yeuCau.ngayGui(), false),
                parseNgay(yeuCau.ngayGiaoDuKien(), false),
                parseNgay(yeuCau.ngayGiaoThanhCong(), false),
                yeuCau.ghiChuNoiBo()
        );
        return new KetQuaThaoTacDonHangDto(maDonHang, khoDonHangQuanTri.layTrangThaiHienTai(maDonHang), "Đã cập nhật vận chuyển");
    }

    public KetQuaThaoTacDonHangDto giaiNganEscrow(Integer maAdmin, Integer maDonHang, YeuCauGiaiNganEscrowDto yeuCau) {
        kiemTraAdmin(maAdmin);
        KhoDonHangQuanTri.TomTatEscrowDonHang escrow = khoDonHangQuanTri.layTomTatEscrow(maDonHang);
        String trangThaiDonHang = khoDonHangQuanTri.layTrangThaiHienTai(maDonHang);
        String trangThaiThanhToan = khoDonHangQuanTri.layTrangThaiThanhToanGanNhat(maDonHang);

        if (escrow.soTien().compareTo(BigDecimal.ZERO) <= 0 || !ESCROW_CO_THE_GIAI_NGAN.contains(escrow.trangThai())) {
            throw new RuntimeException("Escrow của đơn hàng chưa ở trạng thái phù hợp để giải ngân");
        }
        if (!DON_HANG_DA_THANH_TOAN.contains(trangThaiDonHang) && !THANH_TOAN_THANH_CONG.contains(trangThaiThanhToan)) {
            throw new RuntimeException("Chỉ được giải ngân khi đơn hàng đã thanh toán hoặc hoàn thành");
        }

        khoDonHangQuanTri.giaiNganThuCong(maAdmin, maDonHang, yeuCau == null ? null : yeuCau.lyDo(), yeuCau == null ? null : yeuCau.ghiChuNoiBo());
        return new KetQuaThaoTacDonHangDto(maDonHang, khoDonHangQuanTri.layTrangThaiHienTai(maDonHang), "Đã giải ngân escrow");
    }

    private void kiemTraAdmin(Integer maAdmin) {
        if (maAdmin == null) {
            throw new RuntimeException("Không xác định được admin đang đăng nhập");
        }
    }

    private boolean rong(String value) {
        return value == null || value.isBlank();
    }

    private LocalDateTime parseNgay(String value, boolean cuoiNgay) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim();
        if (normalized.length() == 10) {
            return LocalDateTime.parse(normalized + (cuoiNgay ? "T23:59:59" : "T00:00:00"));
        }
        return LocalDateTime.parse(normalized);
    }
}
