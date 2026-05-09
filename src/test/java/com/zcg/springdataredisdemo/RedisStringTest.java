package com.zcg.springdataredisdemo;

import com.zcg.springdataredisdemo.redis.pojo.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

@SpringBootTest
class RedisStringTest {
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    private static final ObjectMapper mapper = new ObjectMapper();

    @Test
    void testString() {
        // 插入一条String类型数据
        stringRedisTemplate.opsForValue().set("name", "李四");
        //  读取string类型数据
        Object name = stringRedisTemplate.opsForValue().get("name");
        System.out.println(name);
    }

    @Test
    void testSaveUser() {
        // 创建对象
        User user = new User("虎哥", 25);
        // 手动序列化
        String userJson = mapper.writeValueAsString(user);
        // 写入数据
        stringRedisTemplate.opsForValue().set("user:100", userJson);
        // 获取数据
        String json = stringRedisTemplate.opsForValue().get("user:100");
        User user1 = mapper.readValue(json, User.class);

        System.out.println(user1);

    }

    @Test
    void name() {
        stringRedisTemplate.opsForHash().put("user:101", "name", "Alice");
        stringRedisTemplate.opsForHash().put("user:101", "age", "16");

        Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries("user:101");
        System.out.println("entries = " + entries);

    }
}
