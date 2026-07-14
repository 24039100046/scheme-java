# Scheme 语言解释器

> 结课大作业 · 方向三：自由 VIBECODING
>
> 基于 Java 17 从零实现的 Scheme（Lisp 方言）解释器，纯本地运行，无外部 Scheme 依赖。

## 项目简介

本项目实现了一个完整的 Scheme 编程语言解释器，包含**词法分析**、**语法分析**、**求值器**、**环境模型**、**交互式 REPL** 五大核心模块。支持整数/浮点/布尔/符号/字符串/Pair 链表六种数据类型，以及 lambda 词法闭包、mu 动态作用域、quasiquote 反引用、高阶函数等高级特性。

### 技术栈

| 技术 | 说明 |
|------|------|
| **Java 17** | 项目运行环境 |
| **Maven** | 依赖管理与构建 |
| **JUnit 5 + AssertJ** | 单元测试框架 |
| **CodeBuddy (AI)** | VibeCoding 辅助开发 |

**零外部 Scheme 依赖**，解释器完全自建。

### 课程核心能力应用

本项目运用了以下课程核心能力：

- **AI 辅助编码（VibeCoding）**：利用 CodeBuddy 进行架构设计、代码生成、编译调试、Bug 修复
- **Agent Loop**：解释器核心 eval/apply 循环本质是一个 Agent 式的主循环

---

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+

### 编译

```bash
mvn compile
```

### 运行测试

```bash
mvn test
```

共 **59 个测试用例**，覆盖算术、闭包、条件分支、递归、高阶函数、错误处理等场景。

### 启动 REPL

```bash
mvn exec:java
```

进入交互式 REPL 后，可直接输入 Scheme 表达式：

```
> (+ 1 2 3)
=> 6
> (define (fact n) (if (= n 0) 1 (* n (fact (- n 1)))))
=> fact
> (fact 5)
=> 120
> (map (lambda (x) (* x x)) '(1 2 3 4 5))
=> (1 4 9 16 25)
> exit
Goodbye!
```

REPL 支持多行表达式自动续读（括号不匹配时自动提示 `...>`）。

### 运行 .scm 脚本文件

```bash
# 命令行直接执行
mvn exec:java "-Dexec.args=script.scm"
```

也可在 REPL 内动态加载：

```
> (load "script.scm")
```

已内置 `load` 和 `file->string` 两个文件 I/O 过程。

---

## 语言特性

### 数据类型

| 类型 | 示例 | 内部实现 |
|------|------|----------|
| 整数 | `42`, `-7` | `IntegerValue` |
| 浮点数 | `3.14`, `-0.5` | `FloatValue` |
| 布尔值 | `#t`, `#f` | `BooleanValue` |
| 符号 | `foo`, `+`, `define` | `SymbolValue` |
| 字符串 | `"hello"` | `StringValue` |
| Pair 链表 | `(1 2 3)` | `PairValue` / `NilValue` |

- 符号**大小写不敏感**（内部统一为小写）
- **只有 `#f` 是假值**，`0`、`nil`、`""` 等均为真

### 特殊形式

| 形式 | 语法 | 说明 |
|------|------|------|
| `define` | `(define x 10)` | 变量定义 |
| `define` | `(define (fn args) body)` | 函数定义语法糖 |
| `lambda` | `(lambda (x) (+ x 1))` | 匿名函数，**词法作用域闭包** |
| `mu` | `(mu (x) (+ x y))` | 匿名函数，**动态作用域** |
| `if` | `(if test then else)` | 条件分支 |
| `cond` | `(cond (t1 e1) (else e2))` | 多条件分支 |
| `and` / `or` | `(and a b c)` | 短路逻辑运算 |
| `let` | `(let ((x 1) (y 2)) body)` | 局部绑定 |
| `quote` | `(quote (1 2 3))` 或 `'(1 2 3)` | 引用 |
| `quasiquote` / `unquote` | `` `(a ,b ,@c) `` | 反引用与拼接 |
| `begin` | `(begin expr1 expr2)` | 顺序执行 |
| `set!` | `(set! x 100)` | 修改变量值 |

### 应用序求值

- operator 先于 operands 求值
- operands 从左到右求值
- 通过环境链实现词法作用域，lambda 捕获定义时的环境形成闭包

### 内置过程（20+）

| 类别 | 函数 |
|------|------|
| **算术** | `+` `-` `*` `/` `abs` `quotient` `modulo` `remainder` `expt` |
| **比较** | `=` `<` `>` `<=` `>=` |
| **类型判断** | `number?` `symbol?` `boolean?` `string?` `pair?` `null?` `list?` `procedure?` |
| **列表操作** | `cons` `car` `cdr` `list` `append` `length` `set-car!` `set-cdr!` |
| **高阶函数** | `map` `filter` `reduce` |
| **I/O** | `print` `display` `newline` `load` `file->string` |
| **数学** | `sin` `cos` `sqrt` `exp` `log` `ceil` `floor` `round` |

---

## 架构设计

```
src/main/java/com/scheme/
├── Main.java                   # 程序入口
├── types/                      # 类型系统（sealed interface）
│   ├── Value.java              #   抽象根类型
│   ├── IntegerValue.java       #   整数
│   ├── FloatValue.java         #   浮点数
│   ├── BooleanValue.java       #   布尔值
│   ├── SymbolValue.java        #   符号
│   ├── StringValue.java        #   字符串
│   ├── PairValue.java          #   可变 Pair（支持 set-car!/set-cdr!）
│   ├── NilValue.java           #   空列表单例
│   └── ProcedureValue.java     #   BuiltIn / Lambda / Mu
├── lexer/
│   ├── Token.java              #   Token 类型定义
│   └── Lexer.java              #   词法分析器
├── parser/
│   └── Parser.java             #   递归下降语法分析器
├── environment/
│   └── Environment.java        #   链式词法作用域环境
├── evaluator/
│   └── Evaluator.java          #   核心求值器（eval/apply 主循环）
├── builtins/
│   ├── BuiltInRegistry.java    #   内置过程注册
│   ├── ArithmeticBuiltins.java #   算术运算
│   ├── ComparisonBuiltins.java #   比较运算
│   ├── TypeCheckBuiltins.java  #   类型判断
│   ├── ListBuiltins.java       #   列表操作
│   ├── HigherOrderBuiltins.java#   map/filter/reduce
│   ├── IOBuiltins.java         #   输入输出
│   └── MathBuiltins.java       #   数学函数
└── repl/
    └── Repl.java               #   交互式 REPL
```

核心数据流：`Source → Lexer → Tokens → Parser → AST (Pair链表) → Evaluator → Value`

---

## 测试覆盖

共 **59 个单元测试**，10 个测试类：

| 测试类 | 覆盖内容 |
|--------|----------|
| `ArithmeticTest` | + - * / abs quotient modulo expt 等算术运算 |
| `DefineLambdaTest` | define 定义、lambda 匿名函数、多参数、语法糖 |
| `ConditionalTest` | if / cond / and / or 条件与短路逻辑 |
| `LetTest` | let 局部绑定、嵌套 let、作用域隔离 |
| `QuoteTest` | quote / quasiquote / unquote / 拼接 |
| `ClosureTest` | 词法闭包、闭包计数器、闭包独立环境 |
| `HigherOrderTest` | map / filter / reduce 高阶函数 |
| `MuVsLambdaTest` | lambda 词法作用域 vs mu 动态作用域的差异 |
| `RecursionTest` | 阶乘、斐波那契、尾递归、Ackermann 函数 |
| `ErrorHandlingTest` | 非函数调用、参数类型错误、参数数量错误等异常处理 |

---

## 开发心得（VibeCoding 过程）

本项目完全使用 AI 辅助编程（CodeBuddy）完成，以下是主要体验：

### AI 擅长的
- **批量生成模板代码**：8 个类型类、8 个内置过程模块一次性生成，大幅减少手工工作量
- **编译错误快速修复**：类型不兼容、缺少导入等机械性错误，AI 能快速定位并给出修复方案
- **测试用例生成**：59 个测试用例覆盖全面，AI 能理解语言特性间的边界情况

### 人的判断仍然关键
- **架构设计**：模块划分、类层次结构等顶层设计需要人的经验
- **语义正确性**：词法作用域 vs 动态作用域的区分、quasiquote 展开规则等，AI 可能理解偏差，需要人工验证
- **取舍决策**：比如 PairValue 从不可变 record 改为可变类以满足 `set-car!`，这类 trade-off 需要人来判断

---

## 项目信息

- **开发方式**：VibeCoding（AI 辅助编程）
- **AI 工具**：CodeBuddy
- **代码规模**：~2,600 行 Java（24 个生产类 + 11 个测试类）
- **测试**：59 个用例，全部通过
