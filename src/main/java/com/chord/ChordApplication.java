package com.chord;
// ↑ package（包）：Java 用「包」来组织代码，类似文件夹路径。
//   这个文件实际位置是 src/main/java/com/chord/ChordApplication.java
//   包名必须和文件夹结构对应：com.chord 对应 com/chord/

// import 语句把别的包里的类引进来用。
// 类似 Python 的 from xxx import yyy。
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 【知识点 1】Spring Boot 入口类
 *
 *   @SpringBootApplication 这个注解（annotation）做了三件事：
 *     ① @Configuration    —— 标记这是一个配置类
 *     ② @EnableAutoConfiguration —— 让 Spring Boot 根据 classpath 自动配置
 *        （比如发现 spring-boot-starter-web 就自动启动一个内嵌 Tomcat）
 *     ③ @ComponentScan    —— 扫描当前包及子包下所有带 @Component / @Service /
 *        @RestController 等注解的类，自动注册成 Bean（受 Spring 管理的对象）
 *
 * 【知识点 2】main 方法
 *   Java 程序的入口永远是 `public static void main(String[] args)`。
 *   Spring Boot 把这个普通 Java 程序变成一个完整的 Web 服务器。
 *
 * 【知识点 3】SpringApplication.run(...)
 *   会做：
 *     - 创建 Spring 容器（ApplicationContext）
 *     - 扫描所有组件并实例化（包括 ChordService、ChordController）
 *     - 启动嵌入式 Tomcat 监听 8080 端口
 *     - 整套都跑起来后挂着等请求
 *
 * 启动方式：
 *   命令行: mvn spring-boot:run
 *   Eclipse: 右键此文件 → Run As → Java Application
 *   启动完成后浏览器打开 http://localhost:8080
 */
@SpringBootApplication
public class ChordApplication {

    public static void main(String[] args) {
        // 把当前类传给 SpringApplication.run，它就会从这里出发扫描整个包
        SpringApplication.run(ChordApplication.class, args);
    }
}
