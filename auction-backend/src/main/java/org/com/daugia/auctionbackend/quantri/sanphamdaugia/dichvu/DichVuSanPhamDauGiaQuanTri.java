package org.com.daugia.auctionbackend.quantri.sanphamdaugia.dichvu;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.BidSanPhamDauGiaDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.BoLocSanPhamDauGiaDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.ChiTietSanPhamDauGiaDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.DieuKienDatCocDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.KetQuaThaoTacSanPhamDauGiaDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.SanPhamDauGiaDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.TrangSanPhamDauGiaDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.YeuCauCapNhatPhienDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto.YeuCauCapNhatSanPhamDto;
import org.com.daugia.auctionbackend.quantri.sanphamdaugia.kho.KhoSanPhamDauGiaQuanTri;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DichVuSanPhamDauGiaQuanTri {

    private final KhoSanPhamDauGiaQuanTri kho;

    public TrangSanPhamDauGiaDto timKiem(
            String tuKhoa,
            String trangThai,
            Integer maDanhMuc,
            Integer maNguoiBan,
            String dangKyTu,
            String dangKyDen,
            String batDauTu,
            String batDauDen,
            String ketThucTu,
            String ketThucDen,
            int trang,
            int kichThuoc
    ) {
        int trangHopLe = Math.max(trang, 0);
        int kichThuocHopLe = Math.min(Math.max(kichThuoc, 5), 100);
        LocalDateTime dkTu = parse(dangKyTu, false);
        LocalDateTime dkDen = parse(dangKyDen, true);
        LocalDateTime bdTu = parse(batDauTu, false);
        LocalDateTime bdDen = parse(batDauDen, true);
        LocalDateTime ktTu = parse(ketThucTu, false);
        LocalDateTime ktDen = parse(ketThucDen, true);

        long tongSo = kho.dem(tuKhoa, trangThai, maDanhMuc, maNguoiBan, dkTu, dkDen, bdTu, bdDen, ktTu, ktDen);
        List<SanPhamDauGiaDto> noiDung = kho.timKiem(
                tuKhoa, trangThai, maDanhMuc, maNguoiBan, dkTu, dkDen, bdTu, bdDen, ktTu, ktDen, trangHopLe, kichThuocHopLe
        );
        int tongTrang = tongSo == 0 ? 0 : (int) Math.ceil((double) tongSo / kichThuocHopLe);
        return new TrangSanPhamDauGiaDto(noiDung, tongSo, trangHopLe, kichThuocHopLe, tongTrang);
    }

    public List<SanPhamDauGiaDto> choDuyet() {
        return kho.choDuyet();
    }

    public ChiTietSanPhamDauGiaDto chiTiet(Integer maSanPham) {
        return kho.chiTiet(maSanPham);
    }

    public List<BidSanPhamDauGiaDto> lichSuBid(Integer maSanPham) {
        return kho.lichSuBid(maSanPham);
    }

    public DieuKienDatCocDto dieuKienDatCoc(Integer maPhienDauGia) {
        return kho.dieuKienDatCocTheoPhien(maPhienDauGia);
    }

    public KetQuaThaoTacSanPhamDauGiaDto duyet(Integer maPhienDauGia) {
        DieuKienDatCocDto dieuKien = kho.dieuKienDatCocTheoPhien(maPhienDauGia);
        if (!Boolean.TRUE.equals(dieuKien.duDieuKien())) {
            throw new RuntimeException("Người bán thiếu đặt cọc 30%, không thể duyệt phiên đấu giá");
        }
        kho.duyet(maPhienDauGia);
        return new KetQuaThaoTacSanPhamDauGiaDto(maPhienDauGia, "approve", "Đã duyệt phiên đấu giá");
    }

    public KetQuaThaoTacSanPhamDauGiaDto tuChoi(Integer maPhienDauGia, String lyDo) {
        kho.tuChoi(maPhienDauGia, lyDo);
        return new KetQuaThaoTacSanPhamDauGiaDto(maPhienDauGia, "reject", "Đã từ chối phiên đấu giá");
    }

    public KetQuaThaoTacSanPhamDauGiaDto capNhatSanPham(Integer maSanPham, YeuCauCapNhatSanPhamDto yeuCau) {
        kho.capNhatSanPham(maSanPham, yeuCau);
        return new KetQuaThaoTacSanPhamDauGiaDto(maSanPham, "update-product", "Đã cập nhật sản phẩm");
    }

    public KetQuaThaoTacSanPhamDauGiaDto capNhatPhien(Integer maPhienDauGia, YeuCauCapNhatPhienDto yeuCau) {
        kho.capNhatPhien(maPhienDauGia, yeuCau);
        return new KetQuaThaoTacSanPhamDauGiaDto(maPhienDauGia, "update-auction", "Đã cập nhật phiên đấu giá");
    }

    public KetQuaThaoTacSanPhamDauGiaDto huyPhien(Integer maPhienDauGia, String lyDo) {
        kho.huyPhien(maPhienDauGia, lyDo);
        return new KetQuaThaoTacSanPhamDauGiaDto(maPhienDauGia, "cancel-auction", "Đã hủy phiên đấu giá");
    }

    public List<SanPhamDauGiaDto> viPham() {
        return kho.viPham();
    }

    public BoLocSanPhamDauGiaDto boLoc() {
        return new BoLocSanPhamDauGiaDto(kho.trangThai(), kho.danhMuc(), kho.nguoiBan());
    }

    private LocalDateTime parse(String value, boolean laMocDen) {
        if (value == null || value.isBlank()) return null;
        String normalized = value.length() == 10
                ? value + (laMocDen ? "T23:59:59" : "T00:00:00")
                : value;
        return LocalDateTime.parse(normalized);
    }
}
