package com.zcg.springdataredisdemo.redis.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;


@Configuration
public class RedisConfig {
     @Bean
     public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory){
          // 创建redisTemplate对象
          RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
          // 设置连接工厂
          redisTemplate.setConnectionFactory(connectionFactory);
          // 创建Json序列化工具
          GenericJacksonJsonRedisSerializer jsonRedisSerializer = GenericJacksonJsonRedisSerializer.builder().build();
          // 设置key序列化
          redisTemplate.setKeySerializer(RedisSerializer.string());
          redisTemplate.setHashKeySerializer(RedisSerializer.string());
          // 设置value序列化
          // 序列化器没有开启“类型信息写入”功能，所以 Redis 里不会出现 @class(课程用的旧版的)
          redisTemplate.setValueSerializer(jsonRedisSerializer);
          redisTemplate.setHashValueSerializer(jsonRedisSerializer);
          // 返回redisTemplate
          return redisTemplate;
     }
}
