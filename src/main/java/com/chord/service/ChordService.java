package com.chord.service;

import com.chord.model.ChordResponse;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 【这一层叫什么】Service（服务）层 —— 业务逻辑核心
 *
 *   本项目里所有的「音乐理论计算」都集中在这一个类。
 *   Controller 只负责接请求 / 发响应，真正干活的是这里。
 *
 *
 * 【知识点 1】@Service 注解
 *   告诉 Spring「这是一个服务类，启动时帮我创建一个单例放到容器里」。
 *   功能上和 @Component 一样，但语义更清晰（让人看出来这是业务层）。
 *
 *
 * ============================================================
 *               音乐理论：和弦怎么构成？
 * ============================================================
 *
 * 一个和弦由几个特定音程关系的音组成，比如：
 *   - 大三和弦 = 根音 + 大三度 + 纯五度  （半音数：0, 4, 7）
 *   - 小三和弦 = 根音 + 小三度 + 纯五度  （半音数：0, 3, 7）
 *
 * 但仅有「半音数」还不够，还要决定每个音用哪个字母来写。
 * 例如 C 大三和弦的第三个音离根音 4 个半音，可以写成 E（C-E-G）也可以写成
 * F♭ —— 听起来一样，但拼写不同。音乐上正确的拼写应该按「跳字母」原则：
 *
 *   三和弦：取根音字母、跳一个字母（三度）、再跳一个（五度）
 *           C → E → G    D → F → A    F# → A → C
 *   七和弦：在三和弦后再跳一个字母（七度）
 *           C → E → G → B    D → F → A → C
 *
 * 这个原则保证每个和弦音都有自己唯一的字母位置（不会出现 C 和 C# 同时存在
 * 这种奇怪写法），并能正确显示重升号（##）或重降号（bb）。
 *
 * 例：C dim7 = C E♭ G♭ B♭♭   ← 第四个音是 B 的重降，不能写成 A
 *
 *
 * 【这个类的核心算法】
 *   每个和弦种类都用 3 个数组描述：
 *     intervals   —— 距根音的半音数      （决定听起来的音）
 *     letterSkips —— 沿字母梯子跳几步     （决定写成哪个字母）
 *     degrees     —— 简谱度数标记（已废弃，现在用 LETTER_TO_NUM 动态算）
 *
 *   有了 intervals 和 letterSkips，就能给任意根音算出正确拼写的和弦。
 */
@Service
public class ChordService {

    // ============================================================
    //                       常量数据
    // ============================================================

    /**
     * 七个白键字母（C 大调音阶的字母序）。
     *
     * 【知识点 2】static final = 「类级常量」
     *   - static：属于类本身，不属于某个对象实例（所有对象共享）
     *   - final：一旦赋值不能再改
     *   - 命名习惯：常量用全大写 + 下划线
     */
    private static final String[] LETTERS = {"C", "D", "E", "F", "G", "A", "B"};

    /**
     * 每个白键字母的「自然」半音位置（C=0 为基准，一个八度共 12 个半音）。
     *
     * C  D  E  F  G  A  B
     * 0  2  4  5  7  9  11   ← 注意 E→F 和 B→C 只差 1 个半音（没黑键）
     *
     * 【知识点 3】Map.of(...) —— Java 9+ 的不可变 Map 工厂方法
     *   旧写法：Map m = new HashMap(); m.put("C", 0); m.put("D", 2); ...
     *   新写法：Map.of("C", 0, "D", 2, ...)
     *   返回的 Map 不能改（再 put 会抛异常）。
     */
    private static final Map<String, Integer> NATURAL = Map.of(
            "C", 0, "D", 2, "E", 4, "F", 5, "G", 7, "A", 9, "B", 11
    );

    /**
     * 简谱式固定数字标记（中国「简谱」用法）：
     *   C=1, D=2, E=3, F=4, G=5, A=6, B=7
     * 升降号保留在前面：C♯ → "#1"，E♭ → "b3"。
     */
    private static final Map<String, Integer> LETTER_TO_NUM = Map.of(
            "C", 1, "D", 2, "E", 3, "F", 4, "G", 5, "A", 6, "B", 7
    );

    /**
     * 所有支持的和弦种类：key 是和弦标识，value 是 Quality 对象（音程定义）。
     *
     * 【知识点 4】LinkedHashMap vs HashMap
     *   - HashMap：无序，遍历时顺序不固定
     *   - LinkedHashMap：保留「插入顺序」
     *   用 LinkedHashMap 是为了前端下拉菜单里和弦的顺序和我们 put 的顺序一致。
     */
    private final Map<String, Quality> qualities = new LinkedHashMap<>();

    // ============================================================
    //                       构造函数
    // ============================================================

    /**
     * Spring 启动时调一次，把 12 种和弦的定义灌进 qualities Map。
     */
    public ChordService() {

        // ---------- 三和弦 (3 个音) ----------

        // 大三和弦  例如 C: C E G   公式 1-3-5
        qualities.put("major",
                new Quality("Major", "", 3,
                        new int[]{0, 4, 7},      // 半音：根，大三度(4半音)，纯五度(7半音)
                        new int[]{0, 2, 4},      // 字母：根，跳 2 个字母，再跳 2 个
                        new String[]{"1", "3", "5"}));

        // 小三和弦  例如 Cm: C Eb G  公式 1-♭3-5
        qualities.put("minor",
                new Quality("Minor", "m", 3,
                        new int[]{0, 3, 7},      // 三度变成 3 半音 = 小三度
                        new int[]{0, 2, 4},
                        new String[]{"1", "b3", "5"}));

        // 减三和弦  例如 Cdim: C Eb Gb   公式 1-♭3-♭5
        qualities.put("diminished",
                new Quality("Diminished", "dim", 3,
                        new int[]{0, 3, 6},      // 五度也变小 = 减五度
                        new int[]{0, 2, 4},
                        new String[]{"1", "b3", "b5"}));

        // 增三和弦  例如 Caug: C E G#  公式 1-3-♯5
        qualities.put("augmented",
                new Quality("Augmented", "aug", 3,
                        new int[]{0, 4, 8},      // 五度升高 = 增五度
                        new int[]{0, 2, 4},
                        new String[]{"1", "3", "#5"}));

        // 挂二和弦  例如 Csus2: C D G   公式 1-2-5（三度被二度代替）
        qualities.put("sus2",
                new Quality("Suspended 2", "sus2", 3,
                        new int[]{0, 2, 7},
                        new int[]{0, 1, 4},      // 字母跳 1 = 二度
                        new String[]{"1", "2", "5"}));

        // 挂四和弦  例如 Csus4: C F G   公式 1-4-5（三度被四度代替）
        qualities.put("sus4",
                new Quality("Suspended 4", "sus4", 3,
                        new int[]{0, 5, 7},
                        new int[]{0, 3, 4},      // 字母跳 3 = 四度
                        new String[]{"1", "4", "5"}));

        // ---------- 七和弦 (4 个音) ----------

        // 大七和弦  例如 Cmaj7: C E G B    公式 1-3-5-7
        qualities.put("maj7",
                new Quality("Major 7th", "maj7", 4,
                        new int[]{0, 4, 7, 11},
                        new int[]{0, 2, 4, 6},   // 多加一个跳 6 字母 = 七度
                        new String[]{"1", "3", "5", "7"}));

        // 小七和弦  例如 Cm7: C Eb G Bb   公式 1-♭3-5-♭7
        qualities.put("min7",
                new Quality("Minor 7th", "m7", 4,
                        new int[]{0, 3, 7, 10},
                        new int[]{0, 2, 4, 6},
                        new String[]{"1", "b3", "5", "b7"}));

        // 属七和弦  例如 C7: C E G Bb     公式 1-3-5-♭7
        qualities.put("dom7",
                new Quality("Dominant 7th", "7", 4,
                        new int[]{0, 4, 7, 10},
                        new int[]{0, 2, 4, 6},
                        new String[]{"1", "3", "5", "b7"}));

        // 半减七  例如 Cm7♭5: C Eb Gb Bb  公式 1-♭3-♭5-♭7
        qualities.put("m7b5",
                new Quality("Half-diminished (m7b5)", "m7b5", 4,
                        new int[]{0, 3, 6, 10},
                        new int[]{0, 2, 4, 6},
                        new String[]{"1", "b3", "b5", "b7"}));

        // 减七和弦  例如 Cdim7: C Eb Gb Bbb（注意是重降 B！）公式 1-♭3-♭5-♭♭7
        qualities.put("dim7",
                new Quality("Diminished 7th", "dim7", 4,
                        new int[]{0, 3, 6, 9},
                        new int[]{0, 2, 4, 6},
                        new String[]{"1", "b3", "b5", "bb7"}));

        // 小大七  例如 CmMaj7: C Eb G B   公式 1-♭3-5-7
        qualities.put("mMaj7",
                new Quality("Minor-Major 7th", "mMaj7", 4,
                        new int[]{0, 3, 7, 11},
                        new int[]{0, 2, 4, 6},
                        new String[]{"1", "b3", "5", "7"}));
    }

    // ============================================================
    //                       公开方法
    // ============================================================

    /** 返回下拉菜单需要的所有根音名（17 种拼写，覆盖全部 12 个音高）。 */
    public List<String> listRoots() {
        // Arrays.asList 把可变参数转成固定大小的 List
        return Arrays.asList(
                "C", "C#", "Db", "D", "D#", "Eb", "E",
                "F", "F#", "Gb", "G", "G#", "Ab",
                "A", "A#", "Bb", "B"
        );
    }

    /**
     * 返回所有和弦种类（可按音数过滤）。
     *
     * @param noteCount  传 3 只返回三和弦；传 4 只返回七和弦；传 null 返回全部
     */
    public List<Map<String, Object>> listQualities(Integer noteCount) {
        List<Map<String, Object>> out = new ArrayList<>();

        // 【知识点 5】for-each 遍历 Map：用 entrySet() 同时拿到 key 和 value
        for (Map.Entry<String, Quality> e : qualities.entrySet()) {
            Quality q = e.getValue();

            // 如果指定了 noteCount，就跳过不匹配的
            if (noteCount != null && q.noteCount != noteCount) continue;

            // 构造一个小 Map 给前端用（前端只需要 key、label、symbol、noteCount）
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("key",       e.getKey());
            m.put("label",     q.label);
            m.put("symbol",    q.symbol);
            m.put("noteCount", q.noteCount);
            out.add(m);
        }
        return out;
    }

    /**
     * ★★★ 核心方法 ★★★
     * 根据根音名 + 和弦种类 key，算出和弦的所有构成音、简谱数字和半音音程。
     *
     * 例：buildChord("D", "major")
     *   → notes:     ["D", "F#", "A"]
     *     degrees:   ["2", "#4", "6"]
     *     intervals: [0, 4, 7]
     */
    public ChordResponse buildChord(String root, String qualityKey) {

        // ---------- 第一步：参数校验 ----------

        Quality q = qualities.get(qualityKey);
        if (q == null) {
            throw new IllegalArgumentException("Unknown chord quality: " + qualityKey);
        }
        if (root == null || root.isEmpty()
                || !LETTERS_CONTAINS(root.substring(0, 1))) {
            throw new IllegalArgumentException("Unknown root: " + root);
        }

        // ---------- 第二步：拆解根音 ----------

        // 例如 root = "F#"  →  rootLetter = "F", rootAccidental = +1
        //     root = "Bb"  →  rootLetter = "B", rootAccidental = -1
        String rootLetter      = root.substring(0, 1).toUpperCase();
        int    rootAccidental  = parseAccidental(root.substring(1));
        int    rootPitch       = NATURAL.get(rootLetter) + rootAccidental; // 根音的实际半音值
        int    rootLetterIndex = letterIndex(rootLetter);                  // 根音字母在 LETTERS 数组中的下标

        // ---------- 第三步：循环计算每个和弦音 ----------

        List<String>  notes     = new ArrayList<>();  // 字母形式 ["C","E","G"]
        List<String>  degrees   = new ArrayList<>();  // 简谱数字 ["1","3","5"]
        List<Integer> intervals = new ArrayList<>();  // 半音音程 [0,4,7]

        for (int i = 0; i < q.intervals.length; i++) {
            int interval = q.intervals[i];   // 这个音离根音几个半音
            intervals.add(interval);

            // 这个音应该用哪个字母？根字母往后跳 letterSkips[i] 个
            // % 7 是为了在字母数组里循环（B 之后回到 C）
            String thisLetter = LETTERS[(rootLetterIndex + q.letterSkips[i]) % 7];

            int naturalSemis  = NATURAL.get(thisLetter);  // 这个字母本身的自然半音位置
            int expectedPitch = rootPitch + interval;     // 期望它发出的实际音高

            // 差值 = 期望音高 - 字母自然音高
            // 这个差值就是该字母需要带几个升降号
            int diff = expectedPitch - naturalSemis;

            // 把差值压缩到 -6 ~ +6 范围内，避免出现「C 加 8 个升号」这种荒唐结果
            // （因为音高是 mod 12 循环的，加 12 个半音 = 没加）
            while (diff >  6) diff -= 12;
            while (diff < -6) diff += 12;

            String accidental = accidentalToString(diff);          // 0→"", 1→"#", -1→"b", -2→"bb"
            notes.add(thisLetter + accidental);                    // 例如 "F" + "#" = "F#"

            // 简谱数字 = 升降号 + 该字母对应的数字
            // 例如 F# → "#" + "4" = "#4"
            degrees.add(accidental + LETTER_TO_NUM.get(thisLetter));
        }

        // ---------- 第四步：打包返回 ----------

        // 三元运算符：condition ? value1 : value2
        // 如果 symbol 是空字符串（大三和弦），就写「 Major」更清楚
        String chordName = root + (q.symbol.isEmpty() ? " Major" : q.symbol);

        return new ChordResponse(
                root, qualityKey, chordName,
                notes, degrees, intervals
        );
    }

    // ============================================================
    //                       私有辅助方法
    // ============================================================

    /** 找出某个字母在 LETTERS 数组里的下标。 */
    private static int letterIndex(String letter) {
        for (int i = 0; i < LETTERS.length; i++) {
            if (LETTERS[i].equals(letter)) return i;
        }
        throw new IllegalArgumentException("Bad letter: " + letter);
    }

    /** 字母数组里是否包含某个字符串（不分大小写）。 */
    private static boolean LETTERS_CONTAINS(String s) {
        for (String l : LETTERS) {
            if (l.equalsIgnoreCase(s)) return true;
        }
        return false;
    }

    /**
     * 把升降号字符串解析成整数。
     * 例如 "#" → +1，"bb" → -2，"" → 0
     *
     * 【知识点 6】switch 语句
     *   多个 case 共享同一段代码可以叠在一起（C/C++ 风格）。
     *   case 后面没有 break 会「掉到下一个 case」（fall-through），
     *   这里我们故意利用：'#' 和 '♯' 都加 1，写法更简洁。
     */
    private static int parseAccidental(String s) {
        if (s == null || s.isEmpty()) return 0;
        int total = 0;
        for (char c : s.toCharArray()) {
            switch (c) {
                case '#': case '♯': total += 1; break;
                case 'b': case '♭': total -= 1; break;
                case 'x': total += 2; break;        // x = 重升号的简写
                default: throw new IllegalArgumentException("Bad accidental char: " + c);
            }
        }
        return total;
    }

    /** 整数 → 升降号字符串。0→""，1→"#"，2→"##"，-1→"b"，-2→"bb"。 */
    private static String accidentalToString(int n) {
        if (n ==  0) return "";
        if (n ==  1) return "#";
        if (n ==  2) return "##";
        if (n == -1) return "b";
        if (n == -2) return "bb";
        // 我们的和弦集合不会出现这种情况，但兜底处理一下
        StringBuilder sb = new StringBuilder();
        if (n > 0) for (int i = 0; i < n; i++) sb.append('#');
        else       for (int i = 0; i < -n; i++) sb.append('b');
        return sb.toString();
    }

    // ============================================================
    //                       内部类
    // ============================================================

    /**
     * 【知识点 7】内部类（Inner Class / Nested Class）
     *
     *   把一个类放到另一个类里面定义。这里用静态内部类（static class）—
     *   只是用来打包数据，不需要持有外层类的引用。
     *
     *   为什么这么用：
     *   - Quality 只在 ChordService 内部被用，不暴露给外部
     *   - 比起单独建一个 Quality.java 文件，写在这里更紧凑
     *
     *   字段都是 final，构造后不可修改 ——「不可变对象」更安全。
     *   （Java 14+ 可以用 record 关键字一行搞定，本项目用兼容写法）
     */
    private static class Quality {
        final String   label;        // 可读名字   例如 "Major", "Minor 7th"
        final String   symbol;       // 和弦符号后缀  例如 "m7", "dim", "" (空表示大三和弦)
        final int      noteCount;    // 几个音：3 或 4
        final int[]    intervals;    // 距根音的半音数
        final int[]    letterSkips;  // 沿字母梯子跳的步数
        final String[] degrees;      // 度数文字（保留字段，目前算 degrees 已不用它了）

        Quality(String label, String symbol, int noteCount,
                int[] intervals, int[] letterSkips, String[] degrees) {
            this.label       = label;
            this.symbol      = symbol;
            this.noteCount   = noteCount;
            this.intervals   = intervals;
            this.letterSkips = letterSkips;
            this.degrees     = degrees;
        }
    }
}
