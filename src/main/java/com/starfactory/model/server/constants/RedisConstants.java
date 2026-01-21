package com.starfactory.model.server.constants;

/**
 * author: tianc
 * createTime: 2025/4/3 10:38
 * description:
 */
public class RedisConstants {

    /** 令牌桶前缀 */
    public static final String MODEL_TOKEN_PREFIX = "{modelserver}:model_token_bucket:";


    /** 任务桶 */
    public static final String TASK_BUCKET_KEY = "{modelserver}:model_task_bucket";
    /** 定时任务超时时间 */
    public static final String JOB_LOCK_KEY = "{modelserver}:model_job_timeout_lock";
}
