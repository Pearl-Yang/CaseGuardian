package com.legal.government.controller;

import java.util.HashMap;

/**
 * 统一响应结果封装
 */
public class Result<T> extends HashMap<String, Object> {
    
    private static final long serialVersionUID = 1L;
    
    public Result() {
        put("code", 200);
        put("msg", "success");
    }
    
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.put("data", data);
        return result;
    }
    
    public static <T> Result<T> success() {
        return success(null);
    }
    
    public static <T> Result<T> error(String msg) {
        Result<T> result = new Result<>();
        result.put("code", 500);
        result.put("msg", msg);
        return result;
    }
    
    public static <T> Result<T> error(int code, String msg) {
        Result<T> result = new Result<>();
        result.put("code", code);
        result.put("msg", msg);
        return result;
    }
    
    public Result<T> put(String key, Object value) {
        super.put(key, value);
        return this;
    }
    
    public Result<T> data(T data) {
        return put("data", data);
    }
    
    public Result<T> msg(String msg) {
        return put("msg", msg);
    }
    
    public Result<T> code(int code) {
        return put("code", code);
    }
}
