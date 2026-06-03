package org.com.daugia.auctionbackend.quantri.sanphamdaugia.dto;

import java.util.List;

public record BoLocSanPhamDauGiaDto(
        List<String> trangThai,
        List<DanhMucLuaChonDto> danhMuc,
        List<NguoiBanLuaChonDto> nguoiBan
) {
}
