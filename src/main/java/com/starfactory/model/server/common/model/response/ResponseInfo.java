package com.starfactory.model.server.common.model.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.starfactory.model.server.common.enums.ResponseEnum;
import com.starfactory.model.server.common.utils.DateTimeUtil;
import lombok.Data;

import java.util.Date;

/**
 * 统一响应消息报文
 *
 * @param <T> T对象
 * @author caiqiang
 */
@Data
public class ResponseInfo<T> {

    private String code;

    private String message;

    private String log;

    /**
     * 服务器IP
     */
    private String timestamp = DateTimeUtil.standardFormat(new Date());

    @JsonInclude(JsonInclude.Include.ALWAYS)
    @JsonSerialize()
    private T data;

    // 添加无参构造函数
    public ResponseInfo() {
    }

    private ResponseInfo(ResponseEnum responseEnum) {
        this(responseEnum.getCode(), responseEnum.getMessage());
    }

    private ResponseInfo(T data) {
        this(ResponseEnum.SUCCESS.getCode(), ResponseEnum.SUCCESS.getMessage(), data);
    }

    private ResponseInfo(String code, String message) {
        this(code, message, null);
    }

    private ResponseInfo(String code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }


    public ResponseInfo(String code, String message, String log, T data) {
        this.code = code;
        this.message = message;
        this.log = log;
        this.data = data;
    }

    /**
     * 返回状态码
     *
     * @param <T> 泛型标识
     * @return ApiResult
     */
    public static <T> ResponseInfo<T> success() {
        return new ResponseInfo<>(ResponseEnum.SUCCESS);
    }


    public static <T> ResponseInfo<T> success(T data) {
        return new ResponseInfo<>(data);
    }

    public static <T> ResponseInfo<T> success(T data, String log) {
        return new ResponseInfo<>(ResponseEnum.SUCCESS.getCode(), ResponseEnum.SUCCESS.getMessage(), log, data);
    }


    public static <T> ResponseInfo<T> fail(ResponseEnum responseEnum) {
        return new ResponseInfo<>(responseEnum);
    }

    public static <T> ResponseInfo<T> fail(String code, String message) {
        return new ResponseInfo<>(code, message);
    }

    public static <T> ResponseInfo<T> fail(String code, String message, String log) {
        return new ResponseInfo<>(code, message, log, null);
    }

    public static <T> ResponseInfo<T> fail(ResponseEnum responseEnum, String message) {
        return new ResponseInfo<>(responseEnum.getCode(), message);
    }


    public static <T> ResponseInfo<T> fail(ResponseEnum responseEnum, String message, String log) {
        return new ResponseInfo<>(responseEnum.getCode(), message, log, null);
    }

    public static <T> ResponseInfo<T> fail(ResponseEnum responseEnum, T data) {
        return new ResponseInfo<>(responseEnum.getCode(), responseEnum.getMessage(), data);
    }

    /**
     * 判断响应是否成功
     *
     * @return 是否成功
     */
    public boolean isSuccess() {
        return ResponseEnum.SUCCESS.getCode().equals(this.code);
    }

}
