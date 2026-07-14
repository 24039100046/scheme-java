# Demo 录制脚本（~60s）

## 启动解释器
```bash
mvn exec:java
```

---

## REPL 演示（逐个代码块粘贴）

### 基础算术 - 不定长参数
```scheme
(+ 1 2 3 4 5)
```
```
=> 15
```

### 递归 - 定义函数，计算阶乘
```scheme
(define (fact n) (if (= n 0) 1 (* n (fact (- n 1)))))
(fact 10)
```
```
=> 3628800
```

### 高阶函数 - map 对列表每个元素求平方
```scheme
(map (lambda (x) (* x x)) '(1 2 3 4 5))
```
```
=> (1 4 9 16 25)
```

### 词法闭包 - 独立计数器，每次调用自增
```scheme
(define (make-counter)
  (let ((c 0))
    (lambda () (set! c (+ c 1)) c)))
(define a (make-counter))
(a) (a) (a)
```
```
=> 3
```

### 反引用与拼接 - 模板生成列表
```scheme
`(hello ,(+ 1 2) ,@'(a b c))
```
```
=> (hello 3 a b c)
```

### 退出
```scheme
exit
```

---

## 脚本文件加载 - 执行 .scm 文件
```bash
mvn exec:java "-Dexec.args=example/questions.scm"
```
```
enumerate: ((0 a) (1 b) (2 c) (3 d))
caar: 1
cadr: 2
cddr: (3 4)
```

---

## 单元测试 - 59 个用例全部通过
```bash
mvn test
```
```
Tests run: 59, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```
