package org.com.daugia.auctionbackend.quantri.nguoidung.dichvu;

import lombok.RequiredArgsConstructor;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.BoLocNguoiDungQuanTriDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.ChiTietNguoiDungQuanTriDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.KetQuaHanhDongNguoiDungDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.MucLichSuNguoiDungDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.NguoiDungQuanTriDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.SoDuNguoiDungDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.TrangNguoiDungQuanTriDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.dto.UyTinNguoiDungQuanTriDto;
import org.com.daugia.auctionbackend.quantri.nguoidung.kho.KhoNguoiDungQuanTri;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DichVuNguoiDungQuanTri {

    private static final String KY_TU_MAT_KHAU = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789";

    private final KhoNguoiDungQuanTri khoNguoiDungQuanTri;
    private final SecureRandom secureRandom = new SecureRandom();

    public BoLocNguoiDungQuanTriDto layBoLoc() {
        return new BoLocNguoiDungQuanTriDto(
                khoNguoiDungQuanTri.layVaiTro(),
                khoNguoiDungQuanTri.layTrangThaiNguoiDung()
        );
    }

    public TrangNguoiDungQuanTriDto timNguoiDung(
            String tuKhoa,
            String vaiTro,
            String trangThai,
            BigDecimal diemUyTinTu,
            BigDecimal soDuTu,
            int trang,
            int kichThuoc
    ) {
        int trangHopLe = Math.max(trang, 0);
        int kichThuocHopLe = Math.min(Math.max(kichThuoc, 5), 100);
        long tongSo = khoNguoiDungQuanTri.demNguoiDung(tuKhoa, vaiTro, trangThai, diemUyTinTu, soDuTu);
        List<NguoiDungQuanTriDto> noiDung = khoNguoiDungQuanTri.timNguoiDung(
                tuKhoa,
                vaiTro,
                trangThai,
                diemUyTinTu,
                soDuTu,
                trangHopLe,
                kichThuocHopLe
        );
        int tongTrang = tongSo == 0 ? 0 : (int) Math.ceil((double) tongSo / kichThuocHopLe);
        return new TrangNguoiDungQuanTriDto(noiDung, tongSo, trangHopLe, kichThuocHopLe, tongTrang);
    }

    public ChiTietNguoiDungQuanTriDto layChiTiet(Integer id) {
        NguoiDungQuanTriDto thongTin = khoNguoiDungQuanTri.layNguoiDung(id);
        SoDuNguoiDungDto soDu = khoNguoiDungQuanTri.laySoDu(id);
        return new ChiTietNguoiDungQuanTriDto(
                thongTin,
                soDu,
                khoNguoiDungQuanTri.layNapRut(id),
                khoNguoiDungQuanTri.layLichSuDatCoc(id),
                khoNguoiDungQuanTri.layBid(id),
                khoNguoiDungQuanTri.layGiaoDich(id),
                khoNguoiDungQuanTri.layDonHang(id),
                khoNguoiDungQuanTri.layTranhChap(id),
                khoNguoiDungQuanTri.layUyTin(id),
                khoNguoiDungQuanTri.layHoatDong(id)
        );
    }

    public List<MucLichSuNguoiDungDto> layHoatDong(Integer id) {
        return khoNguoiDungQuanTri.layHoatDong(id);
    }

    public List<MucLichSuNguoiDungDto> layGiaoDich(Integer id) {
        return khoNguoiDungQuanTri.layGiaoDich(id);
    }

    public SoDuNguoiDungDto laySoDu(Integer id) {
        return khoNguoiDungQuanTri.laySoDu(id);
    }

    public List<MucLichSuNguoiDungDto> layLichSuDatCoc(Integer id) {
        return khoNguoiDungQuanTri.layLichSuDatCoc(id);
    }

    public UyTinNguoiDungQuanTriDto layUyTin(Integer id) {
        return khoNguoiDungQuanTri.layUyTin(id);
    }

    public KetQuaHanhDongNguoiDungDto khoa(Integer id, String lyDo) {
        khoNguoiDungQuanTri.khoa(id, chuanHoaLyDoBatBuoc(lyDo));
        return new KetQuaHanhDongNguoiDungDto(id, "lock", "Đã khóa tài khoản", null);
    }

    public KetQuaHanhDongNguoiDungDto moKhoa(Integer id) {
        khoNguoiDungQuanTri.moKhoa(id);
        return new KetQuaHanhDongNguoiDungDto(id, "unlock", "Đã mở khóa tài khoản", null);
    }

    public KetQuaHanhDongNguoiDungDto resetMatKhau(Integer id) {
        String matKhauMoi = taoMatKhauMoi();
        khoNguoiDungQuanTri.resetMatKhau(id, matKhauMoi);
        return new KetQuaHanhDongNguoiDungDto(id, "reset-password", "Đã reset mật khẩu", matKhauMoi);
    }

    public KetQuaHanhDongNguoiDungDto xoaMem(Integer id, String lyDo) {
        khoNguoiDungQuanTri.xoaMem(id, chuanHoaLyDoBatBuoc(lyDo));
        return new KetQuaHanhDongNguoiDungDto(id, "delete", "Đã xóa mềm tài khoản", null);
    }

    private String chuanHoaLyDoBatBuoc(String lyDo) {
        if (lyDo == null || lyDo.isBlank()) {
            throw new IllegalArgumentException("Ly do la bat buoc");
        }
        return lyDo.trim();
    }

    private String taoMatKhauMoi() {
        StringBuilder builder = new StringBuilder("Adm@");
        for (int i = 0; i < 10; i++) {
            builder.append(KY_TU_MAT_KHAU.charAt(secureRandom.nextInt(KY_TU_MAT_KHAU.length())));
        }
        return builder.toString();
    }
}
