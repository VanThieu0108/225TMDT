package org.com.daugia.auctionbackend.xulyloi;

import org.com.daugia.auctionbackend.dungchung.PhanHoiApi;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class XuLyLoiToanCuc {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<PhanHoiApi<Object>> xuLyRuntimeException(RuntimeException loi) {
        return ResponseEntity
                .badRequest()
                .body(PhanHoiApi.thatBai(loi.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<PhanHoiApi<Object>> xuLyLoiValidation(MethodArgumentNotValidException loi) {
        String thongBao = loi.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        return ResponseEntity
                .badRequest()
                .body(PhanHoiApi.thatBai(thongBao));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<PhanHoiApi<Object>> xuLyLoiRangBuocDuLieu(DataIntegrityViolationException loi) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(PhanHoiApi.thatBai("Dữ liệu bị trùng hoặc vi phạm ràng buộc cơ sở dữ liệu"));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<PhanHoiApi<Object>> xuLySaiPhuongThuc(HttpRequestMethodNotSupportedException loi) {
        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(PhanHoiApi.thatBai("Phương thức request không được hỗ trợ. Vui lòng kiểm tra GET/POST/PUT/DELETE"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<PhanHoiApi<Object>> xuLyLoiKhac(Exception loi) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(PhanHoiApi.thatBai("Lỗi hệ thống. Vui lòng thử lại sau."));
    }
}
