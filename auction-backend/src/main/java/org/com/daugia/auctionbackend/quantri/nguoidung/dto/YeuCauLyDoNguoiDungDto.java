package org.com.daugia.auctionbackend.quantri.nguoidung.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record YeuCauLyDoNguoiDungDto(
        @NotBlank(message = "Ly do la bat buoc")
        @Size(max = 500, message = "Ly do khong duoc vuot qua 500 ky tu")
        String lyDo
) {
}
