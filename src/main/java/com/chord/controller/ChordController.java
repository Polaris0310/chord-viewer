package com.chord.controller;

import com.chord.model.ChordResponse;
import com.chord.service.ChordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 【这一层叫什么】Controller（控制器）层
 *
 *   一个典型的 Spring Boot Web 应用分三层：
 *     Controller（接收 HTTP 请求）→ Service（业务逻辑）→ Repository（数据库）
 *   本项目没有数据库，所以只有 Controller + Service 两层。
 *
 *
 * 【知识点 1】@RestController
 *   等于 @Controller + @ResponseBody。
 *   - @Controller 告诉 Spring「这是个处理 Web 请求的类」
 *   - @ResponseBody 告诉 Spring「方法的返回值不是 HTML 页面，而是直接作为响应正文返回」
 *   - Spring Boot 默认配的 Jackson 会把 Java 对象自动转成 JSON
 *
 *   所以这个类的方法返回 List<String>，浏览器收到的就是 JSON 数组 ["C","C#",...]
 *
 *
 * 【知识点 2】@RequestMapping("/api")
 *   给这个类下所有方法的 URL 前面都加上 /api 前缀。
 *   于是下面 @GetMapping("/roots") 的实际 URL 是 /api/roots
 *
 *
 * 【知识点 3】HTTP 方法注解
 *   @GetMapping    → 对应 HTTP GET    （读取数据）
 *   @PostMapping   → 对应 HTTP POST   （创建数据）
 *   @PutMapping    → 对应 HTTP PUT    （更新数据）
 *   @DeleteMapping → 对应 HTTP DELETE （删除数据）
 *   这套约定叫 REST 风格。
 *
 *
 * 【知识点 4】@Autowired 和依赖注入（DI: Dependency Injection）
 *   ChordController 需要用 ChordService 干活。两种思路：
 *     ❌ 自己 new：ChordService service = new ChordService();
 *        缺点：紧耦合、不好测试、Service 内部有依赖时还得自己 new 一堆
 *     ✅ Spring 自动注入：把 Service 作为构造函数参数声明，Spring 启动时
 *        自动找到 ChordService 实例传进来。
 *
 *   注意：构造函数只有一个时，@Autowired 注解可以省略（Spring 4.3+ 自动推断）。
 *   这里写出来是为了显式说明这是「依赖注入点」。
 *
 *
 * 三个 API 端点（用浏览器或者 curl 都能直接测试）：
 *   GET /api/roots                          —— 返回所有可选根音
 *   GET /api/qualities?noteCount=3          —— 返回所有 3 音和弦种类
 *   GET /api/chord?root=C&quality=major     —— 返回 C 大三和弦的构成音
 */
@RestController
@RequestMapping("/api")
public class ChordController {

    // 【知识点 5】final 字段 + 构造函数注入（推荐写法）
    //   - final：service 引用一旦赋值就不能再改，更安全
    //   - 构造函数注入：依赖关系一目了然，方便单元测试
    private final ChordService service;

    @Autowired
    public ChordController(ChordService service) {
        this.service = service;
    }

    /**
     * GET /api/roots
     *
     * 返回所有支持的根音名（17 种拼写：C, C#, Db, D, D#, Eb, E, ...）。
     * 前端 index.html 启动时调用一次，用来填充「根音」下拉菜单。
     */
    @GetMapping("/roots")
    public List<String> roots() {
        return service.listRoots();
    }

    /**
     * GET /api/qualities?noteCount=3
     *
     * 【知识点 6】@RequestParam —— 把 URL 上的查询参数绑定到方法参数
     *   - value 是 URL 上的参数名
     *   - required = false 表示这个参数可有可无
     *   - Spring 会自动把字符串转换成 Integer（转换失败会返回 400 错误）
     *
     * 三种 URL 写法的结果：
     *   /api/qualities             → noteCount = null → 返回全部 12 种
     *   /api/qualities?noteCount=3 → noteCount = 3    → 只返回三和弦
     *   /api/qualities?noteCount=4 → noteCount = 4    → 只返回七和弦
     */
    @GetMapping("/qualities")
    public List<Map<String, Object>> qualities(
            @RequestParam(value = "noteCount", required = false) Integer noteCount) {
        return service.listQualities(noteCount);
    }

    /**
     * GET /api/chord?root=C&quality=major
     *
     * 返回选定和弦的完整信息（构成音 + 简谱数字 + 半音音程）。
     * 这是核心 API，每次用户在前端改下拉菜单都会调一次。
     *
     * 返回的 ChordResponse 对象会被 Jackson 自动转成 JSON：
     * {
     *   "root":      "C",
     *   "quality":   "major",
     *   "name":      "C Major",
     *   "notes":     ["C","E","G"],
     *   "degrees":   ["1","3","5"],
     *   "intervals": [0,4,7]
     * }
     */
    @GetMapping("/chord")
    public ChordResponse chord(
            @RequestParam("root") String root,
            @RequestParam("quality") String quality) {
        // required 默认是 true，这两个参数是必传的
        return service.buildChord(root, quality);
    }
}
