package com.zcg.springdataredisdemo;

import com.zcg.springdataredisdemo.redis.pojo.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
class SpringDataRedisDemoApplicationTests {
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Test
    void testString() {
        // 插入一条String类型数据
        redisTemplate.opsForValue().set("name", "李四");
        //  读取string类型数据
        Object name = redisTemplate.opsForValue().get("name");
        System.out.println(name);
    }

    @Test
    void testSaveUser() {
        // 写入数据
        redisTemplate.opsForValue().set("user:100", new User("虎哥", 21));
        // 获取数据
        Object object = redisTemplate.opsForValue().get("user:100");
        // 使用ObjectMapper手动转换类型
        ObjectMapper objectMapper = new ObjectMapper();
        User user = objectMapper.convertValue(object, User.class);

        System.out.println(user);

    }
}
