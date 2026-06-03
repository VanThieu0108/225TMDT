package org.com.daugia.auctionbackend.dungchung;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class PhanHoiApi<T> {

    private boolean thanhCong;

    private String thongBao;

    private T duLieu;

    public static <T> PhanHoiApi<T> thanhCong(String thongBao, T duLieu) {
        return new PhanHoiApi<>(true, thongBao, duLieu);
    }

    public static <T> PhanHoiApi<T> thatBai(String thongBao) {
        return new PhanHoiApi<>(false, thongBao, null);
    }
}
