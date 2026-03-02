package com.example.utils;

/**
 * Lua 脚本常量类
 * 用于存储Redis操作的Lua脚本，确保操作原子性
 */
public class LuaScriptConstants {
    /**
     * 使用redis释放锁
     */
    public static final String RELEASE_LOCK_SCRIPT = """
            if redis.call('get', KEYS[1]) == ARGV[1] then
                return redis.call('del', KEYS[1])
            else
                return 0;
            end
            """;

    public static final String VALIDATE_AND_REFRESH_TOKEN_SCRIPT = """
            local cur_token = redis.call('get', KEYS[1])
            if cur_token == ARGV[1] then
                redis.call('expire', KEYS[1], ARGV[2])
                return 1
            else
                return 0
            end
            """;

    private LuaScriptConstants() {
        //防止实例化
    }
}
