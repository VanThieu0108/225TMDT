package org.com.daugia.auctionbackend.xacthuc.dichvu;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.nguoidung.kho.KhoNguoiDung;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;
import org.com.daugia.auctionbackend.phanquyennguoidung.kho.KhoPhanQuyenNguoiDung;
import org.com.daugia.auctionbackend.phanquyennguoidung.thucthe.PhanQuyenNguoiDung;
import org.com.daugia.auctionbackend.vaitro.kho.KhoVaiTro;
import org.com.daugia.auctionbackend.vaitro.thucthe.VaiTro;
import org.com.daugia.auctionbackend.xacthuc.dto.PhanHoiDangNhap;
import org.com.daugia.auctionbackend.xacthuc.dto.YeuCauDangKy;
import org.com.daugia.auctionbackend.xacthuc.dto.YeuCauDangNhap;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DichVuXacThuc {

    private final KhoNguoiDung khoNguoiDung;
    private final KhoVaiTro khoVaiTro;
    private final KhoPhanQuyenNguoiDung khoPhanQuyenNguoiDung;
    private final JdbcTemplate jdbcTemplate;

    public PhanHoiDangNhap dangKyQuanTri(YeuCauDangKy yeuCau) {
        if (khoNguoiDung.existsByEmail(yeuCau.getEmail())) {
            throw new RuntimeException("Email đã tồn tại trong hệ thống");
        }

        if (!yeuCau.getMatKhau().equals(yeuCau.getXacNhanMatKhau())) {
            throw new RuntimeException("Mật khẩu xác nhận không khớp");
        }

        // Tạm thời cho phép tạo tài khoản có vai trò 'ThanhVien' nếu không phải đăng ký cho Admin
        // Vì hiện tại API đang dùng chung cho trang Frontend Client
        VaiTro vaiTroNguoiDung = khoVaiTro.findByTenVaiTro("ThanhVien")
                .orElseGet(() -> {
                    // Nếu không có ThanhVien, lấy QuanTriVien
                    return khoVaiTro.findByTenVaiTro("QuanTriVien")
                            .orElseThrow(() -> new RuntimeException("Chưa có vai trò trong cơ sở dữ liệu"));
                });

        NguoiDung nguoiDung = new NguoiDung();
        nguoiDung.setHoTen(yeuCau.getHoTen());
        nguoiDung.setEmail(yeuCau.getEmail());
        nguoiDung.setSoDienThoai(yeuCau.getSoDienThoai());

        // TODO: Mở rộng thực tế - Dùng PasswordEncoder để mã hóa mật khẩu trước khi lưu DB
        nguoiDung.setMatKhau(yeuCau.getMatKhau());

        nguoiDung.setTrangThai("HoatDong");
        nguoiDung.setDaXoa(false);
        nguoiDung.setNgayTao(LocalDateTime.now());

        NguoiDung nguoiDungDaLuu = khoNguoiDung.save(nguoiDung);

        PhanQuyenNguoiDung phanQuyen = new PhanQuyenNguoiDung();
        phanQuyen.setNguoiDung(nguoiDungDaLuu);
        phanQuyen.setVaiTro(vaiTroNguoiDung);
        phanQuyen.setThoiGianGan(LocalDateTime.now());

        khoPhanQuyenNguoiDung.save(phanQuyen);

        return PhanHoiDangNhap.builder()
                .maNguoiDung(nguoiDungDaLuu.getMaNguoiDung())
                .email(nguoiDungDaLuu.getEmail())
                .hoTen(nguoiDungDaLuu.getHoTen())
                .vaiTro(vaiTroNguoiDung.getTenVaiTro())
                .anhDaiDien(nguoiDungDaLuu.getAnhDaiDien())
                .build();
    }

    public PhanHoiDangNhap dangNhapQuanTri(YeuCauDangNhap yeuCau, String diaChiIp) {
        NguoiDung nguoiDung = null;
        try {
            nguoiDung = khoNguoiDung.findByEmail(yeuCau.getEmail())
                    .orElseThrow(() -> new RuntimeException("Email hoặc mật khẩu không chính xác"));

            if (!yeuCau.getMatKhau().equals(nguoiDung.getMatKhau())) {
                throw new RuntimeException("Email hoặc mật khẩu không chính xác");
            }

            if (!"HoatDong".equals(nguoiDung.getTrangThai())) {
                throw new RuntimeException("Tài khoản không ở trạng thái hoạt động");
            }

            List<PhanQuyenNguoiDung> danhSachPhanQuyen = khoPhanQuyenNguoiDung.findByNguoiDung(nguoiDung);
            
            // Xóa điều kiện bắt buộc phải là QuanTriVien để Frontend Client có thể đăng nhập được
            String tenVaiTro = danhSachPhanQuyen.isEmpty() ? "ThanhVien" : danhSachPhanQuyen.get(0).getVaiTro().getTenVaiTro();

            ghiLogDangNhap(nguoiDung.getMaNguoiDung(), "Đăng nhập hệ thống", diaChiIp,
                    "Đăng nhập thành công: " + anToanEmail(yeuCau.getEmail()));

            return PhanHoiDangNhap.builder()
                    .maNguoiDung(nguoiDung.getMaNguoiDung())
                    .email(nguoiDung.getEmail())
                    .hoTen(nguoiDung.getHoTen())
                    .vaiTro(tenVaiTro)
                    .anhDaiDien(nguoiDung.getAnhDaiDien())
                    .build();

        } catch (RuntimeException loi) {
            ghiLogDangNhap(nguoiDung == null ? null : nguoiDung.getMaNguoiDung(), "Đăng nhập thất bại", diaChiIp,
                    "Đăng nhập thất bại với email: " + anToanEmail(yeuCau.getEmail()));
            throw loi;
        }
    }

    private void ghiLogDangNhap(Integer maNguoiThucHien, String hanhDong, String diaChiIp, String noiDung) {
        try {
            jdbcTemplate.update("""
                    INSERT INTO NhatKyHeThong (MaNguoiThucHien, HanhDong, DoiTuong, MaDoiTuong, DiaChiIp, NoiDungChiTiet, ThoiGian)
                    VALUES (?, ?, N'XacThuc', ?, ?, ?, SYSDATETIME())
                    """, maNguoiThucHien, hanhDong, maNguoiThucHien, diaChiIp, noiDung);
        } catch (RuntimeException ignored) {
        }
    }

    private String anToanEmail(String email) {
        return email == null || email.isBlank() ? "không xác định" : email.trim();
    }
}