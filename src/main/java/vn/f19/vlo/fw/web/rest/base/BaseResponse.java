package vn.f19.vlo.fw.web.rest.base;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

import java.io.Serializable;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BaseResponse<T> implements Serializable {
    private T data;
    private int code;
    private String message;
    private boolean success;

    public BaseResponse(T data, int code, String message) {
        this.data = data;
        this.code = code;
        this.message = message;
    }

    public BaseResponse(boolean success, String message, T data, int code) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.code = code;
    }

    public static <T> BaseResponse<T> ok() {
        return new BaseResponse<>(null, HttpStatus.OK.value(), "Success");
    }

    public static <T> BaseResponse<T> ok(T data) {
        return new BaseResponse<>(true, "Success", data, HttpStatus.OK.value());
    }

    public static <T> BaseResponse<T> created() {
        return new BaseResponse<>(null, HttpStatus.CREATED.value(), "Created");
    }

    public static <T> BaseResponse<T> created(T data) {
        return new BaseResponse<>(data, HttpStatus.CREATED.value(), "Created");
    }

    public static <T> BaseResponse<T> badRequest() {
        return new BaseResponse<>(null, HttpStatus.BAD_REQUEST.value(), "Error");
    }

    public static <T> BaseResponse<T> badRequest(T data, String message) {
        return new BaseResponse<>(data, HttpStatus.BAD_REQUEST.value(), message);
    }

    public static <T> BaseResponse<T> internalServerError() {
        return new BaseResponse<>(null, HttpStatus.INTERNAL_SERVER_ERROR.value(), "Error");
    }

    public static <T> BaseResponse<T> internalServerError(T data, String message) {
        return new BaseResponse<>(data, HttpStatus.INTERNAL_SERVER_ERROR.value(), message);
    }

    public static <T> BaseResponse<T> error(T data, int code, String message) {
        return new BaseResponse<>(data, code, message);
    }

    public boolean isSuccess() {
        return success;
    }
}
