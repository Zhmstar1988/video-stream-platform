package com.video.core.result;
import lombok.Data;
import java.io.Serializable;

@Data
public class Result<T> implements Serializable {
    private static final long serialVersionUID = 1L;
    private Integer code;
    private String msg;
    private T data;
    private Long timestamp;

    public Result() { this.timestamp = System.currentTimeMillis(); }

    public static <T> Result<T> success() {
        Result<T> r = new Result<>();
        r.setCode(200); r.setMsg("success");
        return r;
    }
    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.setCode(200); r.setMsg("success"); r.setData(data);
        return r;
    }
    public static <T> Result<T> success(String msg, T data) {
        Result<T> r = new Result<>();
        r.setCode(200); r.setMsg(msg); r.setData(data);
        return r;
    }
    public static <T> Result<T> error(String msg) {
        Result<T> r = new Result<>();
        r.setCode(500); r.setMsg(msg);
        return r;
    }
    public static <T> Result<T> error(Integer code, String msg) {
        Result<T> r = new Result<>();
        r.setCode(code); r.setMsg(msg);
        return r;
    }
    public boolean isSuccess() { return this.code != null && this.code == 200; }
}
