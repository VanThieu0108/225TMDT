package org.com.daugia.auctionbackend.quantri.tranhchap.dichvu;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.ChiTietTranhChapQuanTriDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.KetQuaXuLyTranhChapDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.KyQuyTranhChapDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.ThongKeTranhChapQuanTriDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.TrangTranhChapQuanTriDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.TranhChapQuanTriDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.dto.YeuCauXuLyTranhChapDto;
import org.com.daugia.auctionbackend.quantri.tranhchap.kho.KhoTranhChapQuanTri;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DichVuTranhChapQuanTri {

    private static final BigDecimal TY_LE_BOI_THUONG = new BigDecimal("20");
    private static final BigDecimal TY_LE_PHI_QUAN_LY = new BigDecimal("10");
    private static final Set<String> KET_QUA_HOP_LE = Set.of(
            "HoanTien",
            "GiaiNgan",
            "KhauTruDatCocNguoiMua",
            "KhauTruDatCocNguoiBan",
            "KhoaTaiKhoanNguoiMua",
            "KhoaTaiKhoanNguoiBan",
            "TuChoi",
            "Khac"
    );

    private final KhoTranhChapQuanTri khoTranhChapQuanTri;

    public TrangTranhChapQuanTriDto timKiem(
            String tuKhoa,
            String trangThai,
            String tuNgay,
            String denNgay,
            int trang,
            int kichThuoc
    ) {
        int trangHopLe = Math.max(trang, 0);
        int kichThuocHopLe = Math.min(Math.max(kichThuoc, 5), 100);
        LocalDateTime mocTuNgay = parseNgay(tuNgay, false);
        LocalDateTime mocDenNgay = parseNgay(denNgay, true);
        long tongSo = khoTranhChapQuanTri.dem(tuKhoa, trangThai, mocTuNgay, mocDenNgay);
        List<TranhChapQuanTriDto> noiDung = khoTranhChapQuanTri.timKiem(
                tuKhoa,
                trangThai,
                mocTuNgay,
                mocDenNgay,
                trangHopLe,
                kichThuocHopLe
        );
        int tongTrang = tongSo == 0 ? 0 : (int) Math.ceil((double) tongSo / kichThuocHopLe);
        return new TrangTranhChapQuanTriDto(noiDung, tongSo, trangHopLe, kichThuocHopLe, tongTrang);
    }

    public List<String> layTrangThai() {
        return khoTranhChapQuanTri.layTrangThai();
    }

    public ChiTietTranhChapQuanTriDto chiTiet(Integer id) {
        return khoTranhChapQuanTri.chiTiet(id);
    }

    public KyQuyTranhChapDto kyQuy(Integer id) {
        return khoTranhChapQuanTri.kyQuyTheoTranhChap(id);
    }

    public ThongKeTranhChapQuanTriDto thongKe() {
        return khoTranhChapQuanTri.thongKe();
    }

    public KetQuaXuLyTranhChapDto xuLy(Integer maAdmin, Integer maTranhChap, YeuCauXuLyTranhChapDto yeuCau) {
        if (maAdmin == null) {
            throw new RuntimeException("Không xác định được admin đang đăng nhập");
        }
        if (yeuCau == null) {
            throw new RuntimeException("Dữ liệu xử lý tranh chấp không hợp lệ");
        }

        String ketQuaXuLy = chuanHoaKetQua(yeuCau);
        if (canBatBuocGhiChu(ketQuaXuLy) && (yeuCau.ghiChuNoiBo() == null || yeuCau.ghiChuNoiBo().isBlank())) {
            throw new RuntimeException("Vui lòng nhập ghi chú nội bộ cho hành động phạt cọc, khóa tài khoản hoặc từ chối khiếu nại");
        }

        String ghiChu = taoGhiChu(yeuCau);
        khoTranhChapQuanTri.xuLyBangProcedure(maAdmin, maTranhChap, ketQuaXuLy, ghiChu);

        if ("HoanTien".equals(ketQuaXuLy)) {
            khoTranhChapQuanTri.capNhatEscrowVaDonHangSauXuLy(maAdmin, maTranhChap, "DaHoanTien", "HoanTien", ghiChu);
        } else if ("GiaiNgan".equals(ketQuaXuLy)) {
            khoTranhChapQuanTri.capNhatEscrowVaDonHangSauXuLy(maAdmin, maTranhChap, "DaGiaiNgan", "HoanTat", ghiChu);
        } else if ("KhauTruDatCocNguoiMua".equals(ketQuaXuLy) || "KhauTruDatCocNguoiBan".equals(ketQuaXuLy)) {
            xuLyKhauTruDatCoc(maAdmin, maTranhChap, yeuCau, ketQuaXuLy, ghiChu);
        } else if ("KhoaTaiKhoanNguoiMua".equals(ketQuaXuLy) || "KhoaTaiKhoanNguoiBan".equals(ketQuaXuLy)) {
            khoTranhChapQuanTri.khoaTaiKhoanLienQuan(
                    maAdmin,
                    maTranhChap,
                    "KhoaTaiKhoanNguoiMua".equals(ketQuaXuLy),
                    ghiChu
            );
        }

        khoTranhChapQuanTri.ghiLogXuLyTranhChap(maAdmin, maTranhChap, ketQuaXuLy, ghiChu);
        return new KetQuaXuLyTranhChapDto(maTranhChap, ketQuaXuLy, "DaXuLy", "Đã xử lý tranh chấp");
    }

    private void xuLyKhauTruDatCoc(
            Integer maAdmin,
            Integer maTranhChap,
            YeuCauXuLyTranhChapDto yeuCau,
            String ketQuaXuLy,
            String ghiChu
    ) {
        KhoTranhChapQuanTri.ThongTinKhauTruDatCoc thongTin = khoTranhChapQuanTri.layThongTinKhauTruDatCoc(maTranhChap);
        BigDecimal soTienBoiThuong = yeuCau.soTienBoiThuong() != null
                ? yeuCau.soTienBoiThuong()
                : tinhTheoTyLe(thongTin.giaTriCoSo(), TY_LE_BOI_THUONG);
        BigDecimal soTienPhiQuanLy = yeuCau.soTienPhiQuanLy() != null
                ? yeuCau.soTienPhiQuanLy()
                : tinhTheoTyLe(thongTin.giaTriCoSo(), TY_LE_PHI_QUAN_LY);
        Integer maNguoiBiKhauTru = "KhauTruDatCocNguoiMua".equals(ketQuaXuLy)
                ? thongTin.maNguoiMua()
                : thongTin.maNguoiBan();
        khoTranhChapQuanTri.capNhatDatCocSauKhauTru(
                maAdmin,
                maTranhChap,
                maNguoiBiKhauTru,
                soTienBoiThuong,
                soTienPhiQuanLy,
                ghiChu
        );
    }

    private boolean canBatBuocGhiChu(String ketQuaXuLy) {
        return "KhauTruDatCocNguoiMua".equals(ketQuaXuLy)
                || "KhauTruDatCocNguoiBan".equals(ketQuaXuLy)
                || "KhoaTaiKhoanNguoiMua".equals(ketQuaXuLy)
                || "KhoaTaiKhoanNguoiBan".equals(ketQuaXuLy)
                || "TuChoi".equals(ketQuaXuLy);
    }

    private String chuanHoaKetQua(YeuCauXuLyTranhChapDto yeuCau) {
        String hanhDong = yeuCau.hanhDongXuLy();
        if (hanhDong != null && !hanhDong.isBlank()) {
            String normalized = hanhDong.trim();
            if (KET_QUA_HOP_LE.contains(normalized)) {
                return normalized;
            }
            return switch (normalized.toUpperCase()) {
                case "HOAN_TIEN" -> "HoanTien";
                case "GIAI_NGAN" -> "GiaiNgan";
                case "TRU_COC_BOI_THUONG", "PHAT_COC" -> phanLoaiKhauTruDatCoc(yeuCau);
                case "KHAU_TRU_DAT_COC_NGUOI_MUA", "KHAUTRUDATCOCNGUOIMUA" -> "KhauTruDatCocNguoiMua";
                case "KHAU_TRU_DAT_COC_NGUOI_BAN", "KHAUTRUDATCOCNGUOIBAN" -> "KhauTruDatCocNguoiBan";
                case "KHOA_TAI_KHOAN_NGUOI_MUA", "KHOATAIKHOANNGUOIMUA" -> "KhoaTaiKhoanNguoiMua";
                case "KHOA_TAI_KHOAN_NGUOI_BAN", "KHOATAIKHOANNGUOIBAN" -> "KhoaTaiKhoanNguoiBan";
                case "TU_CHOI_KHIEU_NAI", "TU_CHOI", "TUCHOI" -> "TuChoi";
                case "KHAC", "KHONG_CAN_THIEP" -> "Khac";
                default -> chuanHoaKetQuaNhap(uuTienKetQuaNhap(yeuCau));
            };
        }
        return chuanHoaKetQuaNhap(uuTienKetQuaNhap(yeuCau));
    }

    private String phanLoaiKhauTruDatCoc(YeuCauXuLyTranhChapDto yeuCau) {
        String benViPham = yeuCau.benViPham();
        if (benViPham == null || benViPham.isBlank()) {
            return "Khac";
        }
        return switch (benViPham.trim().toUpperCase()) {
            case "NGUOI_MUA", "NGUOIMUA" -> "KhauTruDatCocNguoiMua";
            case "NGUOI_BAN", "NGUOIBAN" -> "KhauTruDatCocNguoiBan";
            default -> "Khac";
        };
    }

    private String chuanHoaKetQuaNhap(String ketQua) {
        if (ketQua == null || ketQua.isBlank()) {
            return "Khac";
        }
        String normalized = ketQua.trim();
        if (KET_QUA_HOP_LE.contains(normalized)) {
            return normalized;
        }
        return switch (normalized.toUpperCase()) {
            case "HOAN_TIEN" -> "HoanTien";
            case "GIAI_NGAN" -> "GiaiNgan";
            case "KHAU_TRU_DAT_COC_NGUOI_MUA" -> "KhauTruDatCocNguoiMua";
            case "KHAU_TRU_DAT_COC_NGUOI_BAN" -> "KhauTruDatCocNguoiBan";
            case "KHOA_TAI_KHOAN_NGUOI_MUA" -> "KhoaTaiKhoanNguoiMua";
            case "KHOA_TAI_KHOAN_NGUOI_BAN" -> "KhoaTaiKhoanNguoiBan";
            case "TU_CHOI" -> "TuChoi";
            default -> "Khac";
        };
    }

    private String uuTienKetQuaNhap(YeuCauXuLyTranhChapDto yeuCau) {
        String ketQua = yeuCau.ketQuaXuLy();
        if (ketQua == null || ketQua.isBlank()) {
            ketQua = yeuCau.decision();
        }
        return ketQua == null ? "Khac" : ketQua.trim();
    }

    private String taoGhiChu(YeuCauXuLyTranhChapDto yeuCau) {
        StringBuilder builder = new StringBuilder(yeuCau.ghiChuNoiBo() == null ? "" : yeuCau.ghiChuNoiBo().trim());
        if (yeuCau.benViPham() != null && !yeuCau.benViPham().isBlank()) {
            themPhanGhiChu(builder, "Bên vi phạm: " + yeuCau.benViPham().trim());
        }
        if (yeuCau.hanhDongXuLy() != null && !yeuCau.hanhDongXuLy().isBlank()) {
            themPhanGhiChu(builder, "Hành động: " + yeuCau.hanhDongXuLy().trim());
        }
        if (yeuCau.soTienHoan() != null) {
            themPhanGhiChu(builder, "Số tiền hoàn: " + yeuCau.soTienHoan());
        }
        if (yeuCau.soTienBoiThuong() != null) {
            themPhanGhiChu(builder, "Số tiền bồi thường: " + yeuCau.soTienBoiThuong());
        }
        if (yeuCau.soTienPhiQuanLy() != null) {
            themPhanGhiChu(builder, "Phí quản lý nền tảng: " + yeuCau.soTienPhiQuanLy());
        }
        if (yeuCau.nguoiDuocXuLy() != null) {
            themPhanGhiChu(builder, "Người được xử lý: " + yeuCau.nguoiDuocXuLy());
        }
        return builder.toString();
    }

    private void themPhanGhiChu(StringBuilder builder, String value) {
        if (!builder.isEmpty()) {
            builder.append(" | ");
        }
        builder.append(value);
    }

    private BigDecimal tinhTheoTyLe(BigDecimal coSo, BigDecimal tyLe) {
        if (coSo == null || tyLe == null) {
            return BigDecimal.ZERO;
        }
        return coSo.multiply(tyLe).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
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
