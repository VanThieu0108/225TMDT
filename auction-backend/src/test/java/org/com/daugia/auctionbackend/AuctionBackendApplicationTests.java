package org.com.daugia.auctionbackend;

import jakarta.persistence.EntityManager;
import org.com.daugia.auctionbackend.bangchungtranhchap.thucthe.BangChungTranhChap;
import org.com.daugia.auctionbackend.canhbaogianlan.thucthe.CanhBaoGianLan;
import org.com.daugia.auctionbackend.cauhinhautobid.thucthe.CauHinhAutoBid;
import org.com.daugia.auctionbackend.cauhinhhethong.thucthe.CauHinhHeThong;
import org.com.daugia.auctionbackend.chitietdonhang.thucthe.ChiTietDonHang;
import org.com.daugia.auctionbackend.danhmuc.thucthe.DanhMuc;
import org.com.daugia.auctionbackend.danhgia.thucthe.DanhGia;
import org.com.daugia.auctionbackend.datcocnguoidung.thucthe.DatCocNguoiDung;
import org.com.daugia.auctionbackend.diachinguoidung.thucthe.DiaChiNguoiDung;
import org.com.daugia.auctionbackend.donhang.thucthe.DonHang;
import org.com.daugia.auctionbackend.escrow.thucthe.Escrow;
import org.com.daugia.auctionbackend.giaodichthanhtoan.thucthe.GiaoDichThanhToan;
import org.com.daugia.auctionbackend.giaodichvinguoidung.thucthe.GiaoDichViNguoiDung;
import org.com.daugia.auctionbackend.hinhanhsanpham.thucthe.HinhAnhSanPham;
import org.com.daugia.auctionbackend.ketquadaugia.thucthe.KetQuaDauGia;
import org.com.daugia.auctionbackend.lichsutragia.thucthe.LichSuTraGia;
import org.com.daugia.auctionbackend.nguoinhanthongbao.thucthe.NguoiNhanThongBao;
import org.com.daugia.auctionbackend.nguoidung.thucthe.NguoiDung;
import org.com.daugia.auctionbackend.nhatkyhethong.thucthe.NhatKyHeThong;
import org.com.daugia.auctionbackend.phanquyennguoidung.thucthe.PhanQuyenNguoiDung;
import org.com.daugia.auctionbackend.phiendaugia.thucthe.PhienDauGia;
import org.com.daugia.auctionbackend.quantri.bangdieukhien.dichvu.DichVuBangDieuKhienQuanTri;
import org.com.daugia.auctionbackend.quantri.nguoidung.dichvu.DichVuNguoiDungQuanTri;
import org.com.daugia.auctionbackend.sanpham.thucthe.SanPham;
import org.com.daugia.auctionbackend.taikhoannguoidung.thucthe.TaiKhoanNguoiDung;
import org.com.daugia.auctionbackend.thamgiadaugia.thucthe.ThamGiaDauGia;
import org.com.daugia.auctionbackend.thanhtoan.thucthe.ThanhToan;
import org.com.daugia.auctionbackend.theodoidaugia.thucthe.TheoDoiDauGia;
import org.com.daugia.auctionbackend.thongbao.thucthe.ThongBao;
import org.com.daugia.auctionbackend.tranhchap.thucthe.TranhChap;
import org.com.daugia.auctionbackend.vaitro.thucthe.VaiTro;
import org.com.daugia.auctionbackend.vanchuyen.thucthe.VanChuyen;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class AuctionBackendApplicationTests {

    private final JdbcTemplate jdbcTemplate;
    private final EntityManager entityManager;
    private final DichVuBangDieuKhienQuanTri dichVuBangDieuKhienQuanTri;
    private final DichVuNguoiDungQuanTri dichVuNguoiDungQuanTri;

    @Autowired
    AuctionBackendApplicationTests(
            JdbcTemplate jdbcTemplate,
            EntityManager entityManager,
            DichVuBangDieuKhienQuanTri dichVuBangDieuKhienQuanTri,
            DichVuNguoiDungQuanTri dichVuNguoiDungQuanTri
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.entityManager = entityManager;
        this.dichVuBangDieuKhienQuanTri = dichVuBangDieuKhienQuanTri;
        this.dichVuNguoiDungQuanTri = dichVuNguoiDungQuanTri;
    }

    @Test
    void contextLoads() {
    }

    @Test
    void ketNoiDungDatabaseSqlServer() {
        String tenDatabase = jdbcTemplate.queryForObject("SELECT DB_NAME()", String.class);

        assertThat(tenDatabase).isEqualTo("HeThongDauGiaTrucTuyen");
    }

    @Test
    void tonTaiBangVaViewBatBuoc() {
        List<String> tenDoiTuong = List.of(
                "NguoiDung",
                "VaiTro",
                "PhanQuyenNguoiDung",
                "SanPham",
                "PhienDauGia",
                "LichSuTraGia",
                "DonHang",
                "TranhChap",
                "TaiKhoanNguoiDung",
                "GiaoDichViNguoiDung",
                "DatCocNguoiDung",
                "VwAdminThongKeTongQuan",
                "VwAdminSoDuNguoiDung"
        );

        for (String ten : tenDoiTuong) {
            Integer soLuong = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = ?",
                    Integer.class,
                    ten
            );
            assertThat(soLuong).as(ten).isNotNull().isGreaterThan(0);
        }
    }

    @Test
    void jpaEntityMapDungTenBangVaCot() {
        assertDocDuocEntity(NguoiDung.class);
        assertDocDuocEntity(VaiTro.class);
        assertDocDuocEntity(PhanQuyenNguoiDung.class);
        assertDocDuocEntity(DanhMuc.class);
        assertDocDuocEntity(DiaChiNguoiDung.class);
        assertDocDuocEntity(SanPham.class);
        assertDocDuocEntity(HinhAnhSanPham.class);
        assertDocDuocEntity(PhienDauGia.class);
        assertDocDuocEntity(ThamGiaDauGia.class);
        assertDocDuocEntity(CauHinhAutoBid.class);
        assertDocDuocEntity(LichSuTraGia.class);
        assertDocDuocEntity(KetQuaDauGia.class);
        assertDocDuocEntity(DonHang.class);
        assertDocDuocEntity(ChiTietDonHang.class);
        assertDocDuocEntity(ThanhToan.class);
        assertDocDuocEntity(GiaoDichThanhToan.class);
        assertDocDuocEntity(Escrow.class);
        assertDocDuocEntity(VanChuyen.class);
        assertDocDuocEntity(DanhGia.class);
        assertDocDuocEntity(TheoDoiDauGia.class);
        assertDocDuocEntity(ThongBao.class);
        assertDocDuocEntity(NguoiNhanThongBao.class);
        assertDocDuocEntity(TranhChap.class);
        assertDocDuocEntity(BangChungTranhChap.class);
        assertDocDuocEntity(NhatKyHeThong.class);
        assertDocDuocEntity(CanhBaoGianLan.class);
        assertDocDuocEntity(CauHinhHeThong.class);
        assertDocDuocEntity(TaiKhoanNguoiDung.class);
        assertDocDuocEntity(GiaoDichViNguoiDung.class);
        assertDocDuocEntity(DatCocNguoiDung.class);
    }

    @Test
    void viewAdminDocDuoc() {
        jdbcTemplate.queryForList("SELECT TOP (1) * FROM VwAdminThongKeTongQuan");
        jdbcTemplate.queryForList("SELECT TOP (1) * FROM VwAdminSoDuNguoiDung");
    }

    @Test
    void serviceAdminDocDuLieuThatTuDatabase() {
        assertThat(dichVuBangDieuKhienQuanTri.layTongQuan()).isNotNull();
        assertThat(dichVuBangDieuKhienQuanTri.layTrangThaiDauGia()).isNotNull();
        assertThat(dichVuNguoiDungQuanTri.layBoLoc()).isNotNull();
        assertThat(dichVuNguoiDungQuanTri.timNguoiDung(null, null, null, null, null, 0, 10)).isNotNull();
    }

    private void assertDocDuocEntity(Class<?> entityClass) {
        entityManager.createQuery("select e from " + entityClass.getSimpleName() + " e", entityClass)
                .setMaxResults(1)
                .getResultList();
    }
}
