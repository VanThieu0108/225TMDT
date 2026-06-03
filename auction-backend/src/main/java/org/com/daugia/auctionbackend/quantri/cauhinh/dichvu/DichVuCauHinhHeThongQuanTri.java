package org.com.daugia.auctionbackend.quantri.cauhinh.dichvu;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.CauHinhHeThongQuanTriDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.DanhMucQuanTriDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.KetQuaCauHinhDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.NoiDungTinhQuanTriDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.YeuCauCapNhatCauHinhDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.YeuCauDanhMucDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.dto.YeuCauNoiDungTinhDto;
import org.com.daugia.auctionbackend.quantri.cauhinh.kho.KhoCauHinhHeThongQuanTri;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DichVuCauHinhHeThongQuanTri {

    private static final Set<String> CAU_HINH_SO_DUONG = Set.of(
            "BuocGiaMacDinh",
            "CuaSoChongSnipingGiay",
            "ThoiGianGiaHanGiay",
            "SoLanGiaHanToiDa",
            "ThoiHanThanhToanGio",
            "ThoiHanKhieuNaiNgay"
    );

    private static final Set<String> CAU_HINH_THONG_BAO_BOOLEAN = Set.of(
            "BatThongBaoEmail",
            "BatThongBaoHeThong",
            "BatThongBaoPush",
            "BatThongBaoKhiCoBidMoi",
            "BatThongBaoKhiThangDauGia",
            "BatThongBaoKhiDonHangCapNhat",
            "BatThongBaoKhiTranhChapCapNhat",
            "GuiNguoiMuaTraGiaThanhCong",
            "GuiNguoiMuaBiVuotGia",
            "GuiNguoiMuaThangDauGia",
            "GuiNguoiMuaDonHangCapNhat",
            "GuiNguoiMuaTranhChapXuLy",
            "GuiNguoiBanSanPhamDuyetTuChoi",
            "GuiNguoiBanCoBid",
            "GuiNguoiBanDonHangMoi",
            "GuiNguoiBanCoTranhChap"
    );

    private final KhoCauHinhHeThongQuanTri khoCauHinhHeThongQuanTri;

    public List<CauHinhHeThongQuanTriDto> layCauHinh() {
        return khoCauHinhHeThongQuanTri.layCauHinh();
    }

    public List<CauHinhHeThongQuanTriDto> layCauHinhThongBao() {
        return layCauHinh().stream()
                .filter(item -> item.khoa() != null && (item.khoa().contains("ThongBao")
                        || item.khoa().contains("Email")
                        || item.khoa().contains("Push")
                        || item.khoa().startsWith("MauEmail")
                        || item.khoa().startsWith("GuiNguoi")))
                .toList();
    }

    public KetQuaCauHinhDto capNhatCauHinh(Integer maAdmin, Integer id, YeuCauCapNhatCauHinhDto yeuCau) {
        CauHinhHeThongQuanTriDto cauHinhCu = khoCauHinhHeThongQuanTri.layCauHinhTheoId(id);
        kiemTraCauHinh(cauHinhCu.khoa(), yeuCau);
        khoCauHinhHeThongQuanTri.capNhatCauHinh(maAdmin, cauHinhCu, yeuCau);
        return new KetQuaCauHinhDto(id, "Đã cập nhật cấu hình hệ thống");
    }

    public KetQuaCauHinhDto capNhatCauHinhTheoKhoa(Integer maAdmin, String khoa, YeuCauCapNhatCauHinhDto yeuCau) {
        CauHinhHeThongQuanTriDto cauHinhCu = khoCauHinhHeThongQuanTri.layCauHinhTheoKhoa(khoa);
        kiemTraCauHinh(cauHinhCu.khoa(), yeuCau);
        khoCauHinhHeThongQuanTri.capNhatCauHinh(maAdmin, cauHinhCu, yeuCau);
        return new KetQuaCauHinhDto(cauHinhCu.maCauHinh(), "Đã cập nhật cấu hình hệ thống");
    }

    public List<DanhMucQuanTriDto> layDanhMuc() {
        return khoCauHinhHeThongQuanTri.layDanhMuc();
    }

    public KetQuaCauHinhDto themDanhMuc(Integer maAdmin, YeuCauDanhMucDto yeuCau) {
        kiemTraDanhMuc(null, yeuCau);
        Integer id = khoCauHinhHeThongQuanTri.themDanhMuc(maAdmin, chuanHoaDanhMuc(yeuCau));
        return new KetQuaCauHinhDto(id, "Đã thêm danh mục");
    }

    public KetQuaCauHinhDto capNhatDanhMuc(Integer maAdmin, Integer id, YeuCauDanhMucDto yeuCau) {
        kiemTraDanhMuc(id, yeuCau);
        khoCauHinhHeThongQuanTri.capNhatDanhMuc(maAdmin, id, chuanHoaDanhMuc(yeuCau));
        return new KetQuaCauHinhDto(id, "Đã cập nhật danh mục");
    }

    public KetQuaCauHinhDto anDanhMuc(Integer maAdmin, Integer id) {
        khoCauHinhHeThongQuanTri.anDanhMuc(maAdmin, id);
        return new KetQuaCauHinhDto(id, "Đã ẩn danh mục");
    }

    public KetQuaCauHinhDto hienDanhMuc(Integer maAdmin, Integer id) {
        khoCauHinhHeThongQuanTri.hienDanhMuc(maAdmin, id);
        return new KetQuaCauHinhDto(id, "Đã hiện danh mục");
    }

    public KetQuaCauHinhDto xoaMemDanhMuc(Integer maAdmin, Integer id) {
        khoCauHinhHeThongQuanTri.xoaMemDanhMuc(maAdmin, id);
        return new KetQuaCauHinhDto(id, "Đã xử lý danh mục");
    }

    public List<NoiDungTinhQuanTriDto> layNoiDungTinh() {
        return khoCauHinhHeThongQuanTri.layNoiDungTinh();
    }

    public NoiDungTinhQuanTriDto layNoiDungTinhTheoId(Integer id) {
        return khoCauHinhHeThongQuanTri.layNoiDungTinhTheoId(id);
    }

    public KetQuaCauHinhDto themNoiDungTinh(Integer maAdmin, YeuCauNoiDungTinhDto yeuCau) {
        kiemTraNoiDungTinh(yeuCau);
        Integer id = khoCauHinhHeThongQuanTri.themNoiDungTinh(maAdmin, chuanHoaNoiDungTinh(yeuCau));
        return new KetQuaCauHinhDto(id, "Đã thêm nội dung tĩnh");
    }

    public KetQuaCauHinhDto capNhatNoiDungTinh(Integer maAdmin, Integer id, YeuCauNoiDungTinhDto yeuCau) {
        kiemTraNoiDungTinh(yeuCau);
        khoCauHinhHeThongQuanTri.capNhatNoiDungTinh(maAdmin, id, chuanHoaNoiDungTinh(yeuCau));
        return new KetQuaCauHinhDto(id, "Đã cập nhật nội dung tĩnh");
    }

    public KetQuaCauHinhDto anNoiDungTinh(Integer maAdmin, Integer id) {
        khoCauHinhHeThongQuanTri.anNoiDungTinh(maAdmin, id);
        return new KetQuaCauHinhDto(id, "Đã ẩn nội dung tĩnh");
    }

    public KetQuaCauHinhDto hienNoiDungTinh(Integer maAdmin, Integer id) {
        khoCauHinhHeThongQuanTri.hienNoiDungTinh(maAdmin, id);
        return new KetQuaCauHinhDto(id, "Đã hiện nội dung tĩnh");
    }

    private void kiemTraCauHinh(String khoa, YeuCauCapNhatCauHinhDto yeuCau) {
        if (yeuCau == null || yeuCau.giaTri() == null || yeuCau.giaTri().trim().isBlank()) {
            throw new RuntimeException("Giá trị cấu hình không được để trống.");
        }
        String giaTri = yeuCau.giaTri().trim();
        if (CAU_HINH_SO_DUONG.contains(khoa)) {
            BigDecimal so = docSo(giaTri);
            if (so.compareTo(BigDecimal.ZERO) <= 0) {
                throw new RuntimeException("Giá trị cấu hình phải là số lớn hơn 0.");
            }
        }
        if ("PhiSanPhanTram".equals(khoa)) {
            BigDecimal so = docSo(giaTri);
            if (so.compareTo(BigDecimal.ZERO) < 0 || so.compareTo(BigDecimal.valueOf(100)) > 0) {
                throw new RuntimeException("Phí nền tảng phải nằm trong khoảng 0 đến 100.");
            }
        }
        if ("TyLeDatCoc".equals(khoa) && docSo(giaTri).compareTo(new BigDecimal("0.30")) != 0) {
            throw new RuntimeException("Tỷ lệ đặt cọc theo nghiệp vụ hiện tại phải là 0.30 (30%).");
        }
        if ("TyLeBoiThuong".equals(khoa) && docSo(giaTri).compareTo(new BigDecimal("0.20")) != 0) {
            throw new RuntimeException("Tỷ lệ bồi thường theo nghiệp vụ hiện tại phải là 0.20 (20%).");
        }
        if ("TyLePhiQuanLy".equals(khoa) && docSo(giaTri).compareTo(new BigDecimal("0.10")) != 0) {
            throw new RuntimeException("Tỷ lệ phí quản lý theo nghiệp vụ hiện tại phải là 0.10 (10%).");
        }
        if (CAU_HINH_THONG_BAO_BOOLEAN.contains(khoa) && !Set.of("true", "false", "1", "0").contains(giaTri.toLowerCase())) {
            throw new RuntimeException("Cấu hình bật/tắt chỉ nhận true/false hoặc 1/0.");
        }
        if (khoa != null && khoa.startsWith("MauEmail") && giaTri.length() > 4000) {
            throw new RuntimeException("Mẫu email quá dài, tối đa 4000 ký tự.");
        }
    }

    private void kiemTraDanhMuc(Integer id, YeuCauDanhMucDto yeuCau) {
        if (yeuCau == null || yeuCau.tenDanhMuc() == null || yeuCau.tenDanhMuc().trim().isBlank()) {
            throw new RuntimeException("Tên danh mục không được để trống.");
        }
        String trangThai = yeuCau.trangThai() == null || yeuCau.trangThai().isBlank() ? "HoatDong" : yeuCau.trangThai();
        if (!Set.of("HoatDong", "An", "DaXoa", "TamAn", "DaAn").contains(trangThai)) {
            throw new RuntimeException("Trạng thái danh mục không hợp lệ.");
        }
        if ("HoatDong".equals(trangThai) && khoCauHinhHeThongQuanTri.tonTaiDanhMucHoatDongKhacTen(id, yeuCau.tenDanhMuc())) {
            throw new RuntimeException("Tên danh mục đang hoạt động đã tồn tại.");
        }
    }

    private void kiemTraNoiDungTinh(YeuCauNoiDungTinhDto yeuCau) {
        if (yeuCau == null || yeuCau.khoaNoiDung() == null || yeuCau.khoaNoiDung().trim().isBlank()) {
            throw new RuntimeException("Khóa nội dung không được để trống.");
        }
        if (yeuCau.tieuDe() == null || yeuCau.tieuDe().trim().isBlank()) {
            throw new RuntimeException("Tiêu đề nội dung không được để trống.");
        }
        if (yeuCau.loaiNoiDung() == null || yeuCau.loaiNoiDung().trim().isBlank()) {
            throw new RuntimeException("Loại nội dung không được để trống.");
        }
        if (yeuCau.noiDung() == null || yeuCau.noiDung().trim().isBlank()) {
            throw new RuntimeException("Nội dung không được để trống.");
        }
        String trangThai = yeuCau.trangThai() == null || yeuCau.trangThai().isBlank() ? "HoatDong" : yeuCau.trangThai();
        if (!Set.of("HoatDong", "An", "DaXoa").contains(trangThai)) {
            throw new RuntimeException("Trạng thái nội dung không hợp lệ.");
        }
    }

    private YeuCauDanhMucDto chuanHoaDanhMuc(YeuCauDanhMucDto yeuCau) {
        String trangThai = yeuCau.trangThai() == null || yeuCau.trangThai().isBlank() ? "HoatDong" : yeuCau.trangThai();
        if ("TamAn".equals(trangThai) || "DaAn".equals(trangThai)) {
            trangThai = "An";
        }
        return new YeuCauDanhMucDto(yeuCau.tenDanhMuc().trim(), yeuCau.moTa(), trangThai);
    }

    private YeuCauNoiDungTinhDto chuanHoaNoiDungTinh(YeuCauNoiDungTinhDto yeuCau) {
        return new YeuCauNoiDungTinhDto(
                yeuCau.khoaNoiDung().trim(),
                yeuCau.tieuDe().trim(),
                yeuCau.loaiNoiDung().trim(),
                yeuCau.noiDung().trim(),
                yeuCau.trangThai() == null || yeuCau.trangThai().isBlank() ? "HoatDong" : yeuCau.trangThai()
        );
    }

    private BigDecimal docSo(String giaTri) {
        try {
            return new BigDecimal(giaTri);
        } catch (NumberFormatException ex) {
            throw new RuntimeException("Giá trị cấu hình không hợp lệ.");
        }
    }
}
