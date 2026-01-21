# Phase 1: 貧血ドメインモデル

## このPhaseで学ぶこと

**貧血ドメインモデル（Anemic Domain Model）** とは何か、そしてその問題点を理解します。

## 貧血ドメインモデルとは？

簡単に言うと：
> **データだけ持っていて、ビジネスロジックが無いクラス**

具体的には：
- getter/setterだけのクラス
- すべてのビジネスロジックがServiceクラスにある
- エンティティが「ただのデータ入れ物」になっている

## 実装内容

このPhaseでは、以下の3つのファイルを作成します：

### 1. `ToDo.java` - 貧血なエンティティ
```java
public class ToDo {
    private Long id;
    private String title;
    private boolean completed;

    // getter/setterだけ！
    // ビジネスロジックが無い！
}
```

### 2. `ToDoService.java` - すべてのビジネスロジックがここにある
```java
public class ToDoService {
    // タスクを完了にする
    public void completeTodo(ToDo todo) { ... }

    // タスクを削除できるかチェック
    public boolean canDelete(ToDo todo) { ... }

    // すべてのロジックがServiceにある！
}
```

### 3. `Main.java` - 実行クラス
実際に動かしてみるためのクラス

## 貧血ドメインモデルの問題点

### 問題1：ビジネスルールが散らばる
```java
// どこでも好き勝手にデータを変更できてしまう
todo.setCompleted(true);  // これでいいの？
todo.setTitle("");        // 空文字でもOK？
```

### 問題2：可読性が悪い
```java
// ビジネスルールを理解するには、Serviceを見ないといけない
if (service.canDelete(todo)) { ... }

// ToDoクラス自体からは何も分からない
```

### 問題3：重複コードが発生しやすい
```java
// 複数のServiceで同じロジックを書いてしまう
if (todo.isCompleted() && todo.getCreatedDate().before(yesterday)) {
    // このチェックがあちこちに...
}
```

## 実行方法

### VSCodeから実行（簡単）
1. `Main.java` を開く
2. 右上の「▶ Run」ボタンをクリック

### コマンドラインから実行
```bash
cd C:\dev\learning-ddd-gof\phase1-anemic-model
javac Main.java
java Main
```

## 次のPhase

**Phase 2** では、この貧血ドメインモデルを **リッチドメインモデル** に改善します。

ビジネスロジックをエンティティ内に移動して、より自然なコードにします。

---

**今すぐやること**：
1. `ToDo.java` を読む
2. `ToDoService.java` を読む
3. `Main.java` を実行してみる
4. 「どこに問題があるか」を考えてみる
