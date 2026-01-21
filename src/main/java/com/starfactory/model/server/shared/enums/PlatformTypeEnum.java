package com.starfactory.model.server.shared.enums;

/**
 * 模型平台类型枚举
 * 用于标识模型所属的平台
 */
public enum PlatformTypeEnum {
    /**
     * 自研模型（无需特殊认证）
     */
    SELF("self"),
    
    /**
     * 未知平台（使用默认认证）
     */
    UNKNOWN("unknown");
    
    private final String code;
    
    PlatformTypeEnum(String code) {
        this.code = code;
    }
    
    public String getCode() {
        return this.code;
    }
    
    /**
     * 根据字符串代码获取枚举值
     * 
     * @param code 平台代码字符串
     * @return 对应的枚举值，若未找到则返回UNKNOWN
     */
    public static PlatformTypeEnum fromCode(String code) {
        if (code == null || code.isEmpty()) {
            return UNKNOWN;
        }
        
        for (PlatformTypeEnum type : PlatformTypeEnum.values()) {
            if (type.getCode().equalsIgnoreCase(code)) {
                return type;
            }
        }
        
        return UNKNOWN;
    }
} 