package com.starfactory.model.server.api;

import com.github.lianjiatech.retrofit.spring.boot.core.RetrofitClient;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.Map;

/**
 * 模型API调用客户端
 *
 */
@RetrofitClient(baseUrl = "${model.server.host}", connectTimeoutMs = 60 * 1000, readTimeoutMs = 3 * 60 * 1000)
public interface ModelApiClient {

    /**
     * 发送POST请求到模型服务
     *
     * @param url 相对URL路径
     * @param body 请求体参数
     * @return 模型响应
     */
    @POST
    Call<ResponseBody> post(@Url String url, @Body Map<String, Object> body);
    
    /**
     * 发送带自定义请求头的POST请求到模型服务
     *
     * @param url 相对URL路径
     * @param headers 请求头参数
     * @param body 请求体参数
     * @return 模型响应
     */
    @POST
    Call<ResponseBody> post(@Url String url, @HeaderMap Map<String, String> headers, @Body Map<String, Object> body);

    /**
     * 发送GET请求到模型服务
     *
     * @param url 相对URL路径
     * @return 模型响应
     */
    @GET
    Call<ResponseBody> get(@Url String url);
    
    /**
     * 发送带自定义请求头的GET请求到模型服务
     *
     * @param url 相对URL路径
     * @param headers 请求头参数
     * @return 模型响应
     */
    @GET
    Call<ResponseBody> get(@Url String url, @HeaderMap Map<String, String> headers);
} 