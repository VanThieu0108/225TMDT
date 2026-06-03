package org.com.daugia.auctionbackend.quantri.hoso.dichvu;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.hoso.dto.HoSoAdminDto;
import org.com.daugia.auctionbackend.quantri.hoso.dto.KetQuaHoSoAdminDto;
import org.com.daugia.auctionbackend.quantri.hoso.dto.YeuCauCapNhatHoSoAdminDto;
import org.com.daugia.auctionbackend.quantri.hoso.dto.YeuCauDoiMatKhauAdminDto;
import org.com.daugia.auctionbackend.quantri.hoso.kho.KhoHoSoAdminQuanTri;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DichVuHoSoAdminQuanTri {

    private final KhoHoSoAdminQuanTri khoHoSoAdminQuanTri;

    public HoSoAdminDto layHoSo(Integer maAdmin) {
        return khoHoSoAdminQuanTri.layHoSo(maAdmin);
    }

    public KetQuaHoSoAdminDto capNhatHoSo(Integer maAdmin, YeuCauCapNhatHoSoAdminDto yeuCau) {
        if (yeuCau == null || yeuCau.hoTen() == null || yeuCau.hoTen().isBlank()) {
            throw new RuntimeException("Vui lòng nhập họ tên");
        }
        if (yeuCau.email() == null || yeuCau.email().isBlank()) {
            throw new RuntimeException("Vui lòng nhập email");
        }
        if (khoHoSoAdminQuanTri.emailDaDuocDungBoiNguoiKhac(maAdmin, yeuCau.email().trim())) {
            throw new RuntimeException("Email đã được sử dụng bởi tài khoản khác");
        }
        khoHoSoAdminQuanTri.capNhatHoSo(maAdmin, yeuCau);
        return new KetQuaHoSoAdminDto(maAdmin, "Đã cập nhật thông tin cá nhân");
    }

    public KetQuaHoSoAdminDto doiMatKhau(Integer maAdmin, YeuCauDoiMatKhauAdminDto yeuCau) {
        if (yeuCau == null || yeuCau.matKhauCu() == null || yeuCau.matKhauCu().isBlank()) {
            throw new RuntimeException("Vui lòng nhập mật khẩu hiện tại");
        }
        if (yeuCau.matKhauMoi() == null || yeuCau.matKhauMoi().isBlank()) {
            throw new RuntimeException("Vui lòng nhập mật khẩu mới");
        }
        if (!yeuCau.matKhauMoi().equals(yeuCau.xacNhanMatKhauMoi())) {
            throw new RuntimeException("Mật khẩu mới và xác nhận mật khẩu không khớp");
        }
        String matKhauHienTai = khoHoSoAdminQuanTri.layMatKhau(maAdmin);
        if (!yeuCau.matKhauCu().equals(matKhauHienTai)) {
            throw new RuntimeException("Mật khẩu hiện tại không chính xác");
        }
        khoHoSoAdminQuanTri.capNhatMatKhau(maAdmin, yeuCau.matKhauMoi());
        return new KetQuaHoSoAdminDto(maAdmin, "Đã đổi mật khẩu");
    }
}
