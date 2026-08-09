package com.itheima.swms_web.util;

import lombok.Data;

/**
 * 全局统一返回结果类
 */
@Data
public class Result<T> {
    // 返回码
    private Integer code;
    // 返回消息
    private String msg;
    // 返回数据
    private T data;

    // 私有化构造，外部不能new
    private Result() {}

    // ========== 静态成功方法 ==========
    public static <T> Result<T> success() {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        return result;
    }

    // 带数据返回
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMsg("操作成功");
        result.setData(data);
        return result;
    }

    // ========== 静态失败方法 ==========
    public static <T> Result<T> fail() {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMsg("操作失败");
        return result;
    }

    public static <T> Result<T> fail(Integer code, String msg) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMsg(msg);
        return result;
    }
}