# SpringDataRedisDemo

> 基于 Spring Boot + Spring Data Redis 的 Redis 学习 Demo。项目用于配合 Redis 网课学习，重点练习 `RedisTemplate`、`StringRedisTemplate`、JSON 序列化、Hash 结构操作，以及 IDEA/Maven/Spring Boot 项目的基础开发流程。

---

## 目录

- [项目简介](#项目简介)
- [学习网课信息](#学习网课信息)
- [适合人群](#适合人群)
- [技术栈](#技术栈)
- [项目结构](#项目结构)
- [核心学习点](#核心学习点)
- [安装部署](#安装部署)
- [运行测试](#运行测试)
- [Redis 数据查看](#redis-数据查看)
- [常用 IDEA 快捷键](#常用-idea-快捷键)
- [常见报错与解决方案](#常见报错与解决方案)
- [参考资料](#参考资料)

---

## 项目简介

本项目是一个 Spring Data Redis 基础练习项目，主要演示：

1. Spring Boot 项目中如何连接 Redis。
2. 如何通过 `RedisTemplate<String, Object>` 操作 Redis String 类型数据。
3. 如何通过 `StringRedisTemplate` 存储字符串和 JSON 字符串。
4. 如何使用 Jackson `ObjectMapper` 手动完成对象与 JSON 的转换。
5. 如何使用 Redis Hash 结构存储对象字段。
6. 如何理解 Redis 序列化方式带来的数据格式差异。

当前项目没有 Web Controller 接口，主要通过 JUnit 测试方法演示 Redis 操作。

---

## 学习网课信息

### 课程地址

- Bilibili：<https://www.bilibili.com/video/BV1cr4y1671t>

### 课程名称

黑马程序员 Redis 入门到实战教程，内容覆盖 Redis 基础、底层原理、分布式锁、企业解决方案和项目实战。

### 本项目对应的学习阶段

本项目更接近课程中的 **基础篇：Redis 的 Java 客户端 / Spring Data Redis 客户端** 部分，重点不是完整业务项目，而是先掌握 Redis 在 Java 项目中的基本使用方式。

建议按下面顺序学习：

1. Redis 是什么、NoSQL 与关系型数据库的区别。
2. Redis 安装、启动、命令行客户端和图形化客户端使用。
3. Redis 五种常用数据结构：
   - String
   - Hash
   - List
   - Set
   - SortedSet / ZSet
4. Redis 通用命令：`KEYS`、`DEL`、`EXISTS`、`EXPIRE`、`TTL` 等。
5. Redis 的 Java 客户端：
   - Jedis
   - Lettuce
   - Spring Data Redis
6. Spring Data Redis：
   - `RedisTemplate`
   - `StringRedisTemplate`
   - 序列化器
   - JSON 存储
   - Hash 操作

---

## 适合人群

本项目适合以下学习者：

1. 已经学过 Java 基础语法，能看懂类、对象、泛型、注解、测试方法。
2. 已经接触过 Spring Boot，知道 `pom.xml`、`application.yaml`、`@SpringBootTest` 的基本作用。
3. 正在学习 Redis，希望把 Redis 命令和 Java 代码结合起来。
4. 正在跟黑马 Redis 网课，学习到 Spring Data Redis 章节。
5. 准备进入公司实习或后端开发岗位，希望掌握常见 Redis 使用方式。

不太适合完全零基础学习者。若尚未学习 Java、Maven、Spring Boot，建议先补充这些基础。

---

## 技术栈

根据当前 `pom.xml`，项目使用的主要技术如下：

| 技术 | 当前项目配置 | 说明 |
|---|---:|---|
| Java | 17 | Spring Boot 4 项目最低建议使用较新的 JDK |
| Spring Boot | 4.0.6 | 项目父工程版本 |
| Spring Data Redis | 由 Spring Boot 管理 | 用于操作 Redis |
| Redis Client | Lettuce | Spring Boot Data Redis 默认客户端之一 |
| Commons Pool2 | 已引入 | 用于 Lettuce 连接池配置 |
| Jackson | `tools.jackson.core:jackson-databind` | 用于 JSON 序列化与反序列化 |
| Lombok | 已引入 | 简化实体类 Getter、Setter、构造器等代码 |
| JUnit | Spring Boot Test | 用于运行 Redis 操作测试 |

---

## 项目结构

当前项目主要结构如下：

```text
SpringDataRedisDemo
├── pom.xml
├── README.md
├── src
│   ├── appendix
│   │   └── Redis.pdf
│   ├── main
│   │   ├── java
│   │   │   └── com/zcg/springdataredisdemo
│   │   │       └── SpringDataRedisDemoApplication.java
│   │   └── resources
│   │       └── application.yaml
│   └── test
│       └── java
│           └── com/zcg/springdataredisdemo
│               ├── SpringDataRedisDemoApplicationTests.java
│               └── RedisStringTest.java
```

> 注意：当前压缩包中可以看到 `target/classes` 下存在 `RedisConfig.class` 和 `User.class`，但 `src/main/java` 下如果缺少对应源码，重新编译时可能会出现 `Cannot resolve symbol User`、`package ... does not exist` 等问题。建议确保源码目录中存在下面两个类：

推荐目录：

```text
src/main/java/com/zcg/springdataredisdemo/redis/config/RedisConfig.java
src/main/java/com/zcg/springdataredisdemo/redis/pojo/User.java
```

---

## 核心学习点

### 1. 使用 RedisTemplate 操作普通字符串

测试类：`SpringDataRedisDemoApplicationTests`

```java
@Test
void testString() {
    redisTemplate.opsForValue().set("name", "李四");
    Object name = redisTemplate.opsForValue().get("name");
    System.out.println(name);
}
```

对应 Redis 命令可以理解为：

```bash
SET name 李四
GET name
```

---

### 2. 使用 RedisTemplate 保存 Java 对象

```java
@Test
void testSaveUser() {
    redisTemplate.opsForValue().set("user:100", new User("虎哥", 21));

    Object object = redisTemplate.opsForValue().get("user:100");

    ObjectMapper objectMapper = new ObjectMapper();
    User user = objectMapper.convertValue(object, User.class);

    System.out.println(user);
}
```

这里的关键点：

- Redis 中保存的是 JSON 结构。
- 读取后如果类型是 `LinkedHashMap`，不能直接强转为 `User`。
- 可以用 `ObjectMapper.convertValue(object, User.class)` 手动转换。

---

### 3. 使用 StringRedisTemplate 手动保存 JSON

测试类：`RedisStringTest`

```java
@Test
void testSaveUser() {
    User user = new User("虎哥", 25);

    String userJson = mapper.writeValueAsString(user);
    stringRedisTemplate.opsForValue().set("user:100", userJson);

    String json = stringRedisTemplate.opsForValue().get("user:100");
    User user1 = mapper.readValue(json, User.class);

    System.out.println(user1);
}
```

这种方式的特点：

- Redis 中保存的是纯 JSON 字符串。
- 不额外存储 Java 类名，数据更简洁。
- 读取时需要自己指定目标类型：`User.class`。

---

### 4. 使用 Redis Hash 存储对象字段

```java
@Test
void name() {
    stringRedisTemplate.opsForHash().put("user:101", "name", "Alice");
    stringRedisTemplate.opsForHash().put("user:101", "age", "16");

    Map<Object, Object> entries = stringRedisTemplate.opsForHash().entries("user:101");
    System.out.println("entries = " + entries);
}
```

对应 Redis 命令可以理解为：

```bash
HSET user:101 name Alice
HSET user:101 age 16
HGETALL user:101
```

Hash 结构适合存储对象字段，例如用户信息、商品信息、配置项等。

---

## 安装部署

### 1. 环境要求

建议准备以下环境：

| 软件 | 建议版本 | 说明 |
|---|---:|---|
| JDK | 17+ | 与 `pom.xml` 中 `java.version` 保持一致 |
| Maven | 3.8+ / 3.9+ | 用于依赖下载和测试运行 |
| IntelliJ IDEA | 2024+ | Community 可用，Ultimate 对 Spring 支持更完整 |
| Redis | 6.x / 7.x / 8.x | 本地、虚拟机、Docker 均可 |
| Redis 可视化工具 | RedisInsight / Another Redis Desktop Manager | 非必需，方便查看数据 |

---

### 2. 启动 Redis

#### 方式一：Docker 启动 Redis

如果你电脑上安装了 Docker，可以直接运行：

```bash
docker run -d \
  --name redis-study \
  -p 6379:6379 \
  redis:7 \
  redis-server --requirepass root --appendonly yes
```

验证 Redis：

```bash
docker exec -it redis-study redis-cli -a root ping
```

正常返回：

```text
PONG
```

#### 方式二：Ubuntu / Linux 安装 Redis

如果使用虚拟机或云服务器，可以先安装 Redis：

```bash
sudo apt update
sudo apt install redis-server -y
```

启动 Redis：

```bash
sudo systemctl start redis-server
sudo systemctl enable redis-server
```

检查状态：

```bash
sudo systemctl status redis-server
```

如果需要远程连接，需要修改 Redis 配置，例如：

```bash
sudo vim /etc/redis/redis.conf
```

常见配置项：

```conf
bind 0.0.0.0
protected-mode no
requirepass root
```

修改后重启：

```bash
sudo systemctl restart redis-server
```

> 学习环境可以这样配置，生产环境不要直接暴露 Redis 到公网，应限制防火墙、内网访问和密码策略。

---

### 3. 修改 application.yaml

当前项目配置示例：

```yaml
spring:
  data:
    redis:
      host: 192.168.42.130
      port: 6379
      password: root
      lettuce:
        pool:
          max-active: 8
          min-idle: 0
          max-idle: 8
          max-wait: 100
```

如果 Redis 在本机 Docker 中运行，可以改为：

```yaml
spring:
  application:
    name: SpringDataRedisDemo
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      password: root
      database: 0
      lettuce:
        pool:
          max-active: 8
          min-idle: 0
          max-idle: 8
          max-wait: 100ms
```

如果 Redis 没有设置密码，可以删除或注释：

```yaml
password: root
```

---

### 4. IDEA 导入项目

1. 打开 IDEA。
2. 选择 `Open`。
3. 选择项目根目录 `SpringDataRedisDemo`。
4. 等待 Maven 加载完成。
5. 如果依赖没有自动下载，右键 `pom.xml`，选择：

```text
Maven → Reload Project
```

6. 如果使用 Lombok，建议开启注解处理：

```text
File → Settings → Build, Execution, Deployment → Compiler → Annotation Processors
```

勾选：

```text
Enable annotation processing
```

---

### 5. 如果缺少 User 和 RedisConfig 源码

如果项目从压缩包解压后，`src/main/java` 下没有 `User.java` 和 `RedisConfig.java`，可以手动补齐。

#### User.java

路径：

```text
src/main/java/com/zcg/springdataredisdemo/redis/pojo/User.java
```

示例代码：

```java
package com.zcg.springdataredisdemo.redis.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String name;
    private Integer age;
}
```

#### RedisConfig.java

路径：

```text
src/main/java/com/zcg/springdataredisdemo/redis/config/RedisConfig.java
```

示例代码：

```java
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
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();

        redisTemplate.setConnectionFactory(connectionFactory);

        GenericJacksonJsonRedisSerializer jsonRedisSerializer =
                GenericJacksonJsonRedisSerializer.builder().build();

        redisTemplate.setKeySerializer(RedisSerializer.string());
        redisTemplate.setHashKeySerializer(RedisSerializer.string());
        redisTemplate.setValueSerializer(jsonRedisSerializer);
        redisTemplate.setHashValueSerializer(jsonRedisSerializer);

        redisTemplate.afterPropertiesSet();
        return redisTemplate;
    }
}
```

---

## 运行测试

### 方式一：IDEA 运行

打开测试类：

```text
src/test/java/com/zcg/springdataredisdemo/SpringDataRedisDemoApplicationTests.java
src/test/java/com/zcg/springdataredisdemo/RedisStringTest.java
```

点击方法左侧绿色运行按钮，分别运行：

```text
testString()
testSaveUser()
name()
```

---

### 方式二：Maven 命令运行

在项目根目录执行：

```bash
mvn test
```

只运行某个测试类：

```bash
mvn -Dtest=RedisStringTest test
```

只运行某个测试方法：

```bash
mvn -Dtest=RedisStringTest#testSaveUser test
```

---

## Redis 数据查看

### 1. 使用 redis-cli 查看

连接 Redis：

```bash
redis-cli -h 127.0.0.1 -p 6379 -a root
```

查看 key：

```bash
KEYS *
```

查看普通字符串：

```bash
GET name
GET user:100
```

查看 Hash：

```bash
HGETALL user:101
```

删除测试数据：

```bash
DEL name
DEL user:100
DEL user:101
```

清空当前数据库：

```bash
FLUSHDB
```

---

### 2. 使用图形化工具查看

可以使用以下工具连接 Redis：

- RedisInsight
- Another Redis Desktop Manager
- Tiny RDM

连接信息：

```text
Host: 127.0.0.1 或虚拟机 IP
Port: 6379
Password: root
Database: 0
```

---

## 常用 IDEA 快捷键

以下快捷键以 Windows 为主，Mac 用户可在 Keymap 中查看对应快捷键。

| 快捷键 | 作用 | 常用场景 |
|---|---|---|
| `Alt + Insert` | 生成代码 | 生成构造器、Getter、Setter、toString、重写方法 |
| `Ctrl + H` | 查看类继承关系 | 查看接口实现类、父子类关系 |
| `Ctrl + /` | 单行注释 / 取消注释 | 快速注释一行或多行代码 |
| `Ctrl + Shift + /` | 块注释 / 取消块注释 | 注释一整段代码 |
| `Alt + Enter` | 快速修复 | 自动导包、修复错误、创建变量、补全返回值 |
| `Ctrl + Space` | 基础代码补全 | 手动触发代码提示 |
| `Ctrl + Shift + Space` | 智能代码补全 | 根据上下文提示更精确的代码 |
| `Ctrl + P` | 查看方法参数 | 调用方法时查看参数列表 |
| `Ctrl + B` | 跳转定义 | 跳转到类、方法、变量定义处 |
| `Ctrl + Alt + L` | 格式化代码 | 调整代码缩进和格式 |
| `Ctrl + Alt + O` | 优化 import | 删除无用导包 |
| `Shift + F6` | 重命名 | 重命名类、变量、方法，并同步引用 |
| `Ctrl + F12` | 查看当前类结构 | 快速定位方法、字段 |
| `Ctrl + N` | 查找类 | 快速打开 Java 类 |
| `Ctrl + Shift + N` | 查找文件 | 快速打开配置文件、资源文件 |
| `Ctrl + E` | 最近打开文件 | 在多个文件之间快速切换 |
| `Shift + Shift` | 全局搜索 | 搜索类、文件、动作、设置 |
| `Ctrl + Shift + F10` | 运行当前测试/类 | 快速运行当前光标所在测试方法 |
| `Shift + F10` | 运行上一次配置 | 重复运行上次启动项 |

### 学习阶段建议

如果想减少 IDEA 自动补全对学习的干扰，可以关闭自动弹出提示：

```text
File → Settings → Editor → General → Code Completion
```

取消勾选：

```text
Show suggestions as you type
```

保留手动补全快捷键 `Ctrl + Space` 即可。

---

## 常见报错与解决方案

### 1. Redis 连接失败

报错示例：

```text
Connection refused
Unable to connect to Redis server
```

可能原因：

1. Redis 没有启动。
2. `application.yaml` 中的 `host` 或 `port` 写错。
3. 虚拟机网络不通。
4. Redis 只监听 `127.0.0.1`，外部机器无法访问。
5. 防火墙没有放行 `6379` 端口。

解决方案：

```bash
redis-cli -h 你的Redis地址 -p 6379 -a root ping
```

如果不能返回 `PONG`，先排查 Redis 服务和网络。

---

### 2. Redis 密码错误

报错示例：

```text
NOAUTH Authentication required
WRONGPASS invalid username-password pair
```

解决方案：

检查 `application.yaml`：

```yaml
spring:
  data:
    redis:
      password: root
```

如果 Redis 没有密码，就删除 `password` 配置。

如果 Redis 设置了密码，就确保配置值和 Redis 的 `requirepass` 一致。

---

### 3. `LinkedHashMap cannot be cast to User`

报错示例：

```text
java.lang.ClassCastException: class java.util.LinkedHashMap cannot be cast to class ...User
```

原因：

JSON 反序列化时没有直接还原成 `User`，而是变成了 `LinkedHashMap`。

错误写法：

```java
User user = (User) redisTemplate.opsForValue().get("user:100");
```

推荐写法：

```java
Object object = redisTemplate.opsForValue().get("user:100");
ObjectMapper objectMapper = new ObjectMapper();
User user = objectMapper.convertValue(object, User.class);
```

或者使用 `StringRedisTemplate` 手动序列化和反序列化：

```java
String json = stringRedisTemplate.opsForValue().get("user:100");
User user = mapper.readValue(json, User.class);
```

---

### 4. `GenericJacksonJsonRedisSerializer()` 构造器不可用

报错示例：

```text
GenericJacksonJsonRedisSerializer(...) 不适用
实际参数列表和形式参数列表长度不同
```

原因：

Spring Boot 4 / Spring Data Redis 4 中，`GenericJacksonJsonRedisSerializer` 的无参构造器使用方式和旧教程不同。

推荐写法：

```java
GenericJacksonJsonRedisSerializer jsonRedisSerializer =
        GenericJacksonJsonRedisSerializer.builder().build();
```

如果你使用的是 Spring Boot 2.x / 3.x 教程中的写法，可能看到的是：

```java
GenericJackson2JsonRedisSerializer jsonRedisSerializer =
        new GenericJackson2JsonRedisSerializer();
```

注意类名中间有一个 `2`，不要混用。

---

### 5. Redis 中没有出现 `@class`

现象：

Redis 中的 `user:100` 是：

```json
{
  "name": "虎哥",
  "age": 21
}
```

而不是：

```json
{
  "@class": "com.zcg.springdataredisdemo.redis.pojo.User",
  "name": "虎哥",
  "age": 21
}
```

原因：

当前配置使用：

```java
GenericJacksonJsonRedisSerializer.builder().build();
```

默认没有把 Java 类名写入 JSON。

建议：

- 学习阶段可以理解这两种差异。
- 公司开发中通常更推荐用 `StringRedisTemplate + ObjectMapper`，手动指定类型，避免额外存储 Java 类名。
- 不建议随便开启不安全的 default typing 来反序列化不可信数据。

---

### 6. YAML 文件没有 Spring 配置提示

可能原因：

1. IDEA Community 版对 Spring Boot 配置提示支持有限。
2. Spring Boot 插件未启用。
3. Maven 项目没有正确导入。
4. `application.yaml` 不在 `src/main/resources` 下。

解决方案：

1. 右键 `pom.xml`，选择 `Maven → Reload Project`。
2. 检查文件路径：

```text
src/main/resources/application.yaml
```

3. Ultimate 版检查插件：

```text
File → Settings → Plugins → Spring Boot
```

---

### 7. `Cannot resolve symbol User`

可能原因：

1. `User.java` 不存在。
2. 包名写错。
3. import 写错。
4. Maven 没刷新。
5. Lombok 没启用注解处理。

解决方案：

确认存在：

```text
src/main/java/com/zcg/springdataredisdemo/redis/pojo/User.java
```

并导入：

```java
import com.zcg.springdataredisdemo.redis.pojo.User;
```

---

### 8. `ObjectMapper` 导包错误

当前项目使用 Spring Boot 4 和 Jackson 3，导包是：

```java
import tools.jackson.databind.ObjectMapper;
```

如果你使用 Spring Boot 2.x / 3.x，常见导包是：

```java
import com.fasterxml.jackson.databind.ObjectMapper;
```

不要两个版本混用。

---

### 9. Lombok 注解不生效

表现：

```text
构造器不存在
getName() / setName() 不存在
```

解决方案：

1. 安装 IDEA Lombok 插件。
2. 开启注解处理：

```text
File → Settings → Build, Execution, Deployment → Compiler → Annotation Processors
```

勾选：

```text
Enable annotation processing
```

3. 重新 Reload Maven。

---

### 10. Redis 中出现乱码或不可读内容

原因：

默认 `RedisTemplate` 可能使用 JDK 序列化，保存后的数据不是普通字符串或 JSON。

解决方案：

配置 key 使用 String 序列化，value 使用 JSON 序列化：

```java
redisTemplate.setKeySerializer(RedisSerializer.string());
redisTemplate.setHashKeySerializer(RedisSerializer.string());
redisTemplate.setValueSerializer(jsonRedisSerializer);
redisTemplate.setHashValueSerializer(jsonRedisSerializer);
```

或者直接使用：

```java
StringRedisTemplate
```

---

## 学习建议

### 1. 先掌握 Redis 命令，再写 Java 代码

建议先在 `redis-cli` 中练习：

```bash
SET name zhangsan
GET name
HSET user:1 name zhangsan
HSET user:1 age 18
HGETALL user:1
DEL user:1
```

再去理解 Java 中的：

```java
opsForValue()
opsForHash()
```

---

### 2. 理解两种 RedisTemplate 使用方式

| 方式 | 优点 | 缺点 | 适用场景 |
|---|---|---|---|
| `RedisTemplate<String, Object>` | 可以直接存对象 | 序列化复杂，容易出现类型转换问题 | 学习序列化机制 |
| `StringRedisTemplate` | 数据可读性好，控制明确 | 需要手动 JSON 转换 | 实际开发更常见 |

学习时建议两种都练习；实际公司开发中，更推荐明确控制 Redis 中保存的数据结构。

---

### 3. 注意 key 命名规范

推荐格式：

```text
业务名:模块名:id
```

示例：

```text
user:100
shop:1
blog:liked:1001
token:login:用户token
```

好处：

1. Redis 可视化工具中层级更清晰。
2. 方便批量查找和删除。
3. 便于团队统一规范。

---

## 参考资料

- 黑马程序员 Redis 入门到实战教程：<https://www.bilibili.com/video/BV1cr4y1671t>
- 项目内学习资料：`src/appendix/Redis.pdf`
- Redis 官方文档：<https://redis.io/docs/latest/>
- Redis 安装文档：<https://redis.io/docs/latest/operate/oss_and_stack/install/>
- Spring Data Redis 官方文档：<https://docs.spring.io/spring-data/redis/reference/>
- Spring Boot 官方文档：<https://docs.spring.io/spring-boot/documentation.html>
- Jackson ObjectMapper 文档：<https://www.javadoc.io/doc/tools.jackson.core/jackson-databind/latest/index.html>
