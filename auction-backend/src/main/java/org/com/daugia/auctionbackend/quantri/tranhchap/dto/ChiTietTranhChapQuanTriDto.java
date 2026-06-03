package org.com.daugia.auctionbackend.quantri.tranhchap.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ChiTietTranhChapQuanTriDto(
        Integer maTranhChap,
        Integer maDonHang,
        String lyDo,
        String trangThai,
        Integer maAdminXuLy,
        String ketQuaXuLy,
        String ghiChuXuLy,
        LocalDateTime ngayTao,
        LocalDateTime ngayXuLy,
        ThongTinDonHangTranhChapDto donHang,
        ThongTinNguoiDungTranhChapDto nguoiKhieuNai,
        ThongTinNguoiDungTranhChapDto nguoiBiKhieuNai,
        ThongTinNguoiDungTranhChapDto nguoiMua,
        ThongTinNguoiDungTranhChapDto nguoiBan,
        List<SanPhamPhienTranhChapDto> sanPhamPhienDauGia,
        List<ThanhToanTranhChapDto> thanhToan,
        List<EscrowTranhChapDto> escrow,
        List<VanChuyenTranhChapDto> vanChuyen,
        List<BangChungTranhChapDto> bangChung,
        List<GiaoDichTranhChapDto> lichSuGiaoDich,
        List<NhatKyTranhChapDto> nhatKyHeThong,
        KyQuyTranhChapDto kyQuy
) {
}
