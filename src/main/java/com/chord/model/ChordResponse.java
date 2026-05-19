package com.chord.model;

import java.util.List;

/**
 * 【这一层叫什么】Model（模型）层 / DTO（Data Transfer Object，数据传输对象）
 *
 *   这个类只用来「装数据」，不包含任何业务逻辑。
 *   它的作用是：把 Service 算出来的结果打包成一个对象，
 *   交给 Spring 的 Jackson 自动转成 JSON 返回给前端。
 *
 *
 * 【知识点 1】POJO（Plain Old Java Object，简单 Java 对象）
 *   - 没有继承特殊的类
 *   - 没有实现特殊的接口
 *   - 只有字段（field）+ getter / setter
 *   一个标准的 POJO/DTO 长这样。
 *
 *
 * 【知识点 2】为什么字段都是 private + getter/setter？
 *   这是 Java 的「封装」思想。字段不直接对外暴露，外部只能通过方法访问，
 *   方便后续加校验逻辑（比如 setName 时检查不为空）。
 *
 *
 * 【知识点 3】Jackson 怎么把 Java 对象转成 JSON？
 *   Jackson 看到一个对象后，会找它的所有 getter（getXxx 方法），
 *   把 "xxx" 作为 JSON 的 key，把 getter 的返回值作为 value。
 *
 *   例如 getName() 的返回值会被序列化为 "name": ...
 *
 *   所以「方法名」决定了 JSON 的 key，不是「字段名」（虽然两者通常一致）。
 *
 *
 * 【知识点 4】两个构造函数
 *   - 无参构造函数 ChordResponse()
 *       Jackson 把 JSON 反序列化成对象时需要它（先 new 一个空对象，
 *       再调 setter 一个个填值）。本项目只往外发，没用到反序列化，
 *       但保留无参构造函数是好习惯。
 *   - 全参构造函数：方便我们在 Service 里一行代码就构造好。
 *
 *
 * 字段说明：
 *   root      —— 用户选的根音        例如 "C", "F#", "Bb"
 *   quality   —— 和弦种类的 key      例如 "major", "minor", "dim7"
 *   name      —— 可读的和弦名        例如 "C Major", "F#m7b5"
 *   notes     —— 字母构成音          例如 ["C","E","G"]
 *   degrees   —— 简谱数字标记         例如 ["1","3","5"], ["6","1","3"]
 *   intervals —— 距离根音的半音数    例如 [0,4,7]
 */
public class ChordResponse {

    // 私有字段：外部不能直接访问，只能通过下面的 getter/setter
    private String root;
    private String quality;
    private String name;
    private List<String> notes;
    private List<String> degrees;
    private List<Integer> intervals;

    /** 无参构造函数：Jackson 反序列化要用。 */
    public ChordResponse() {}

    /** 全参构造函数：Service 里一行 new 出来，方便。 */
    public ChordResponse(String root, String quality, String name,
                         List<String> notes, List<String> degrees,
                         List<Integer> intervals) {
        this.root = root;       // this 表示「当前对象」，用来区分参数和字段同名的情况
        this.quality = quality;
        this.name = name;
        this.notes = notes;
        this.degrees = degrees;
        this.intervals = intervals;
    }

    // ----------- getter / setter -----------
    // Eclipse 里这些可以右键 → Source → Generate Getters and Setters 一键生成
    // 这是 JavaBeans 规范，几乎所有 Java 框架（Spring、Jackson、JPA…）都依赖它

    public String getRoot() { return root; }
    public void setRoot(String root) { this.root = root; }

    public String getQuality() { return quality; }
    public void setQuality(String quality) { this.quality = quality; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<String> getNotes() { return notes; }
    public void setNotes(List<String> notes) { this.notes = notes; }

    public List<String> getDegrees() { return degrees; }
    public void setDegrees(List<String> degrees) { this.degrees = degrees; }

    public List<Integer> getIntervals() { return intervals; }
    public void setIntervals(List<Integer> intervals) { this.intervals = intervals; }
}
