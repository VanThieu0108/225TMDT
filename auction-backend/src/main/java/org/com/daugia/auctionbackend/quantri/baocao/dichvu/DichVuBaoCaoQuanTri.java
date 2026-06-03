package org.com.daugia.auctionbackend.quantri.baocao.dichvu;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.baocao.dto.BaoCaoDauGiaDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.BaoCaoDoanhThuDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.BaoCaoNguoiDungDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.BaoCaoTongQuanDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.BaoCaoTranhChapDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.DiemDoanhThuDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.DiemNguoiDungMoiDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.DiemTranhChapDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.TepCsvBaoCaoDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.TopNguoiDungDto;
import org.com.daugia.auctionbackend.quantri.baocao.dto.TopPhienDauGiaDto;
import org.com.daugia.auctionbackend.quantri.baocao.kho.KhoBaoCaoQuanTri;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DichVuBaoCaoQuanTri {

    private final KhoBaoCaoQuanTri khoBaoCaoQuanTri;

    public BaoCaoTongQuanDto tongQuan() {
        return khoBaoCaoQuanTri.tongQuan();
    }

    public BaoCaoDoanhThuDto doanhThu(String fromDate, String toDate, String groupBy) {
        return khoBaoCaoQuanTri.doanhThu(parseNgay(fromDate, false), parseNgay(toDate, true), chuanHoaGroupBy(groupBy));
    }

    public BaoCaoDauGiaDto dauGia(String fromDate, String toDate) {
        return khoBaoCaoQuanTri.dauGia(parseNgay(fromDate, false), parseNgay(toDate, true));
    }

    public BaoCaoNguoiDungDto nguoiDung(String fromDate, String toDate, String groupBy) {
        return khoBaoCaoQuanTri.nguoiDung(parseNgay(fromDate, false), parseNgay(toDate, true), chuanHoaGroupBy(groupBy));
    }

    public BaoCaoTranhChapDto tranhChap(String fromDate, String toDate, String groupBy) {
        return khoBaoCaoQuanTri.tranhChap(parseNgay(fromDate, false), parseNgay(toDate, true), chuanHoaGroupBy(groupBy));
    }

    public TepCsvBaoCaoDto exportCsv(String type, String fromDate, String toDate, String groupBy) {
        String loai = type == null || type.isBlank() ? "overview" : type.trim().toLowerCase();
        String csv = switch (loai) {
            case "revenue" -> csvDoanhThu(doanhThu(fromDate, toDate, groupBy));
            case "auctions" -> csvDauGia(dauGia(fromDate, toDate));
            case "users" -> csvNguoiDung(nguoiDung(fromDate, toDate, groupBy));
            case "disputes" -> csvTranhChap(tranhChap(fromDate, toDate, groupBy));
            case "overview" -> csvTongQuan(tongQuan());
            default -> throw new RuntimeException("Loại báo cáo không hợp lệ: " + type);
        };
        return new TepCsvBaoCaoDto(tenTep(loai), "\uFEFF" + csv);
    }

    private String csvTongQuan(BaoCaoTongQuanDto data) {
        StringBuilder builder = new StringBuilder("Chỉ số,Giá trị\n");
        dong(builder, "Tổng người dùng", data.tongNguoiDung());
        dong(builder, "Tổng phiên đấu giá", data.tongPhienDauGia());
        dong(builder, "Tổng đơn hàng", data.tongDonHang());
        dong(builder, "GMV", data.gmv());
        dong(builder, "Doanh thu phí nền tảng", data.doanhThuPhiNenTang());
        dong(builder, "Tổng tranh chấp", data.tongTranhChap());
        dong(builder, "Tổng bid", data.tongBid());
        dong(builder, "Sản phẩm mới", data.sanPhamMoi());
        dong(builder, "Tỷ lệ chốt đơn (%)", data.tyLeChotDon());
        return builder.toString();
    }

    private String csvDoanhThu(BaoCaoDoanhThuDto data) {
        StringBuilder builder = new StringBuilder("Thời gian,GMV,Doanh thu phí nền tảng,Số thanh toán,Số đơn hàng\n");
        for (DiemDoanhThuDto item : data.duLieu()) {
            dong(builder, item.nhan(), item.gmv(), item.doanhThuPhiNenTang(), item.soThanhToan(), item.soDonHang());
        }
        builder.append("\nTổng hợp,Giá trị\n");
        dong(builder, "Tổng thanh toán thành công", data.tongThanhToanThanhCong());
        dong(builder, "Tổng đơn đã thanh toán", data.tongDonDaThanhToan());
        dong(builder, "Escrow đang giữ", data.tongEscrowDangGiu());
        dong(builder, "Số tiền escrow đang giữ", data.tongTienEscrowDangGiu());
        return builder.toString();
    }

    private String csvDauGia(BaoCaoDauGiaDto data) {
        StringBuilder builder = new StringBuilder("Nhóm,Chỉ số,Giá trị\n");
        dong(builder, "Tổng quan", "Tổng phiên", data.tongPhien());
        dong(builder, "Trạng thái", "Chờ duyệt", data.choDuyet());
        dong(builder, "Trạng thái", "Sắp diễn ra", data.sapDienRa());
        dong(builder, "Trạng thái", "Đang diễn ra", data.dangDienRa());
        dong(builder, "Trạng thái", "Đã kết thúc", data.daKetThuc());
        dong(builder, "Trạng thái", "Bị từ chối", data.biTuChoi());
        dong(builder, "Trạng thái", "Đã hủy", data.daHuy());
        dong(builder, "Trạng thái", "Thất bại", data.thatBai());
        dong(builder, "Tổng quan", "Tổng bid", data.tongBid());
        dong(builder, "Tổng quan", "Tổng người tham gia", data.tongNguoiThamGia());
        dong(builder, "Tổng quan", "Tỷ lệ phiên thành công (%)", data.tyLePhienThanhCong());
        dong(builder, "Tổng quan", "Tỷ lệ phiên không có người tham gia (%)", data.tyLePhienKhongCoNguoiThamGia());
        builder.append("\nMã phiên,Sản phẩm,Danh mục,Trạng thái,Số bid,Giá cao nhất\n");
        for (TopPhienDauGiaDto item : data.topPhienNhieuBid()) {
            dong(builder, item.maPhienDauGia(), item.tenSanPham(), item.tenDanhMuc(), item.trangThai(), item.soBid(), item.giaCaoNhat());
        }
        return builder.toString();
    }

    private String csvNguoiDung(BaoCaoNguoiDungDto data) {
        StringBuilder builder = new StringBuilder("Người dùng mới theo thời gian\nThời gian,Số người dùng mới\n");
        for (DiemNguoiDungMoiDto item : data.nguoiDungMoiTheoThoiGian()) {
            dong(builder, item.nhan(), item.soNguoiDungMoi());
        }
        builder.append("\nTop seller\nMã người dùng,Họ tên,Email,Số đơn,GMV\n");
        for (TopNguoiDungDto item : data.topSeller()) {
            dong(builder, item.maNguoiDung(), item.hoTen(), item.email(), item.soLuong(), item.giaTri());
        }
        builder.append("\nTop bidder\nMã người dùng,Họ tên,Email,Số bid,Giá bid cao nhất\n");
        for (TopNguoiDungDto item : data.topBidder()) {
            dong(builder, item.maNguoiDung(), item.hoTen(), item.email(), item.soLuong(), item.giaTri());
        }
        builder.append("\nNgười dùng bị khóa,").append(data.nguoiDungBiKhoa()).append("\n");
        return builder.toString();
    }

    private String csvTranhChap(BaoCaoTranhChapDto data) {
        StringBuilder builder = new StringBuilder("Chỉ số,Giá trị\n");
        dong(builder, "Tổng tranh chấp", data.tongTranhChap());
        dong(builder, "Đang chờ xử lý", data.dangChoXuLy());
        dong(builder, "Đang xử lý", data.dangXuLy());
        dong(builder, "Đã xử lý", data.daXuLy());
        dong(builder, "Tranh chấp mới trong 7 ngày", data.moi7Ngay());
        dong(builder, "Tỷ lệ tranh chấp (%)", data.tyLeTranhChap());
        dong(builder, "Tài khoản bị khóa", data.soTaiKhoanBiKhoa());
        dong(builder, "Trường hợp bị phạt cọc", data.soTruongHopBiPhatCoc());
        dong(builder, "Tổng tiền bồi thường", data.tongTienBoiThuong());
        dong(builder, "Tổng phí quản lý", data.tongPhiQuanLy());
        builder.append("\nTranh chấp theo thời gian\nThời gian,Số tranh chấp\n");
        for (DiemTranhChapDto item : data.tranhChapTheoThoiGian()) {
            dong(builder, item.nhan(), item.soTranhChap());
        }
        return builder.toString();
    }

    private void dong(StringBuilder builder, Object... values) {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(csvValue(values[i]));
        }
        builder.append('\n');
    }

    private String csvValue(Object value) {
        String text = value == null ? "" : value instanceof BigDecimal decimal ? decimal.stripTrailingZeros().toPlainString() : String.valueOf(value);
        boolean canEscape = text.contains(",") || text.contains("\"") || text.contains("\n") || text.contains("\r");
        String escaped = text.replace("\"", "\"\"");
        return canEscape ? "\"" + escaped + "\"" : escaped;
    }

    private String tenTep(String loai) {
        return switch (loai) {
            case "revenue" -> "bao-cao-doanh-thu.csv";
            case "auctions" -> "bao-cao-dau-gia.csv";
            case "users" -> "bao-cao-nguoi-dung.csv";
            case "disputes" -> "bao-cao-tranh-chap.csv";
            default -> "bao-cao-tong-quan.csv";
        };
    }

    private String chuanHoaGroupBy(String groupBy) {
        if ("year".equalsIgnoreCase(groupBy)) {
            return "year";
        }
        if ("month".equalsIgnoreCase(groupBy)) {
            return "month";
        }
        return "day";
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
