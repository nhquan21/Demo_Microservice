package org.example.demoday1.sharedkernel.service;

import lombok.Data;
import org.springframework.http.HttpStatus;

@Data
public class Response<T> {
    private int code;       // HTTP-like status code
    private String message; // Mô tả trạng thái
    private T data;         // Dữ liệu trả về

    public static <T> Response<T> success(T data) {
        Response<T> r = new Response<>();
        r.setCode(HttpStatus.OK.value());
        r.setMessage("OK");
        r.setData(data);
        return r;
    }


    public static <T> Response<T> created(T data) {
        Response<T> r = new Response<>();
        r.setCode(201);
        r.setMessage("Created");
        r.setData(data);
        return r;
    }

    public static <T> Response<T> badRequest(String message) {
        Response<T> r = new Response<>();
        r.setCode(400);
        r.setMessage(message);
        r.setData(null);
        return r;
    }

    public static <T> Response<T> notFound(String message) {
        Response<T> r = new Response<>();
        r.setCode(404);
        r.setMessage(message);
        r.setData(null);
        return r;
    }

    public static <T> Response<T> serverError(String message) {
        Response<T> r = new Response<>();
        r.setCode(500);
        r.setMessage(message);
        r.setData(null);
        return r;
    }
}
