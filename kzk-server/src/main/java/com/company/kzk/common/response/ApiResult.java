package com.company.kzk.common.response;
public record ApiResult<T>(int code,String message,T data){public static <T> ApiResult<T> ok(T data){return new ApiResult<>(0,"success",data);}public static ApiResult<Void> ok(){return new ApiResult<>(0,"success",null);}}
