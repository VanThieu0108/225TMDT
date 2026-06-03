package org.com.daugia.auctionbackend.quantri.donhang.dto;

import java.util.List;

public record ChiTietDonHangQuanTriDto(
        ThongTinDonHangDto donHang,
        List<ChiTietDonHangItemDto> chiTietDonHang,
        NguoiDungDonHangDto nguoiMua,
        NguoiDungDonHangDto nguoiBan,
        List<SanPhamPhienDonHangDto> sanPhamPhienDauGia,
        List<ThanhToanDonHangDto> thanhToan,
        List<GiaoDichThanhToanDonHangDto> giaoDichThanhToan,
        List<GiaoDichViNguoiDungDonHangDto> giaoDichViNguoiDung,
        List<EscrowDonHangDto> escrow,
        List<VanChuyenDonHangDto> vanChuyen,
        List<TranhChapDonHangDto> tranhChap,
        List<NhatKyDonHangDto> nhatKyHeThong,
        KyQuyDonHangDto kyQuy
) {
}
