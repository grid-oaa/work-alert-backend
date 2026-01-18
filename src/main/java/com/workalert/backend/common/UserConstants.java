package com.workalert.backend.common;

/**
 * 用户相关常量
 */
public class UserConstants {

    private UserConstants() {
        // 私有构造函数，防止实例化
    }

    /**
     * 用户状态：启用
     */
    public static final int STATUS_ENABLE = 1;

    /**
     * 用户状态：禁用
     */
    public static final int STATUS_DISABLE = 0;
}
