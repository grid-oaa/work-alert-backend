package com.workalert.backend.common;

/**
 * 帖子相关常量
 */
public class PostConstants {

    private PostConstants() {
        // 私有构造函数，防止实例化
    }

    /**
     * 帖子状态：待审核
     */
    public static final int STATUS_PENDING = 0;

    /**
     * 帖子状态：已通过
     */
    public static final int STATUS_APPROVED = 1;

    /**
     * 帖子状态：已驳回
     */
    public static final int STATUS_REJECTED = 2;

    /**
     * 是否匿名：是
     */
    public static final int ANONYMOUS_YES = 1;

    /**
     * 是否匿名：否
     */
    public static final int ANONYMOUS_NO = 0;
}
