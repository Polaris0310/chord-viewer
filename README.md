# 和弦查看器 · ChordViewer

一个用 **Java (Spring Boot) + HTML** 实现的简单 Web 应用，
显示音乐和弦的构成音，支持 3 音（三和弦）和 4 音（七和弦）。

## 功能

- 在下拉菜单中选择：
  - 和弦音数（3 音 / 4 音）
  - 根音 Root（C、C♯、D♭、D、…… 共 17 种拼写）
  - 和弦种类 Quality
- 显示和弦构成音的两种表示：
  - **字母** 例如 C 大三和弦 → C E G
  - **数字** 例如 C 大三和弦 → 1 3 5；C 小三和弦 → 1 ♭3 5

## 支持的和弦种类

**三和弦 (3 notes)**
| key | 符号 | 公式 | 例（C 根） |
|---|---|---|---|
| major | (空) | 1 3 5 | C E G |
| minor | m | 1 ♭3 5 | C E♭ G |
| diminished | dim | 1 ♭3 ♭5 | C E♭ G♭ |
| augmented | aug | 1 3 ♯5 | C E G♯ |
| sus2 | sus2 | 1 2 5 | C D G |
| sus4 | sus4 | 1 4 5 | C F G |

**七和弦 (4 notes)**
| key | 符号 | 公式 | 例（C 根） |
|---|---|---|---|
| maj7 | maj7 | 1 3 5 7 | C E G B |
| min7 | m7 | 1 ♭3 5 ♭7 | C E♭ G B♭ |
| dom7 | 7 | 1 3 5 ♭7 | C E G B♭ |
| m7b5 | m7♭5 | 1 ♭3 ♭5 ♭7 | C E♭ G♭ B♭ |
| dim7 | dim7 | 1 ♭3 ♭5 ♭♭7 | C E♭ G♭ B♭♭ |
| mMaj7 | mMaj7 | 1 ♭3 5 7 | C E♭ G B |

## 运行要求

- Java 17 或更高版本
- Maven 3.6+

## 启动方式

### 方式 A：命令行

```bash
cd ChordViewer
mvn spring-boot:run
```

### 方式 B：双击 `run.bat`（Windows）

启动后打开浏览器访问：

```
http://localhost:8080
```

## REST API

- `GET /api/roots` — 返回所有根音名称
- `GET /api/qualities?noteCount=3` — 返回和弦种类（可选过滤 3/4 音）
- `GET /api/chord?root=C&quality=major` — 返回选定和弦的构成

返回示例：

```json
{
  "root": "C",
  "quality": "major",
  "name": "C Major",
  "notes": ["C", "E", "G"],
  "degrees": ["1", "3", "5"],
  "intervals": [0, 4, 7]
}
```

## 项目结构

```
ChordViewer/
├── pom.xml
├── run.bat
├── README.md
└── src/main/
    ├── java/com/chord/
    │   ├── ChordApplication.java          # Spring Boot 入口
    │   ├── controller/ChordController.java # REST 接口
    │   ├── model/ChordResponse.java        # JSON DTO
    │   └── service/ChordService.java       # 音乐理论核心
    └── resources/
        ├── application.properties
        └── static/index.html               # 前端页面
```

## 音乐理论说明

代码使用「字母步进 + 半音音程」双重描述每个和弦：
- 半音音程决定声音是否正确（例如减三和弦的五度比纯五度低 1 个半音）
- 字母步进保证拼写正确，例如 C dim7 拼为 `C E♭ G♭ B♭♭` 而不是 `C D♯ F♯ A`
