import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 問題2の解答: ファイル保存リポジトリ
 *
 * ============================================================
 * 【このクラスの役割】
 * ============================================================
 *
 * ToDoをテキストファイル（カンマ区切り形式）に保存・読み込みする。
 *
 * ファイル形式（todos.txt）:
 *   ID,タイトル,優先度,期限日,完了フラグ
 *   1,買い物,HIGH,2026-01-20,false
 *   2,Java勉強,MEDIUM,null,true
 *
 * ============================================================
 * 【InMemoryToDoRepository との違い】
 * ============================================================
 *
 * InMemoryToDoRepository:
 *   - メモリ上に保存
 *   - アプリ終了でデータ消失
 *   - 高速
 *
 * FileToDoRepository:
 *   - テキストファイルに保存
 *   - アプリ終了してもデータ残る
 *   - ファイルI/Oがあるので少し遅い
 *
 * ============================================================
 * 【難しいポイント】
 * ============================================================
 *
 * 1. オブジェクト → 文字列（シリアライズ）
 *    ToDo オブジェクトを "1,買い物,HIGH,2026-01-20,false" に変換
 *
 * 2. 文字列 → オブジェクト（デシリアライズ）
 *    "1,買い物,HIGH,2026-01-20,false" を ToDo オブジェクトに変換
 *
 * 3. 値オブジェクトの扱い
 *    TaskTitle, DueDate, Priority を文字列に変換・復元
 *
 * 4. null の扱い
 *    DueDate が null の場合、ファイルには "null" と書く
 *
 * ============================================================
 */
public class FileToDoRepository implements ToDoRepository {

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【フィールド】
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    // メモリ上のデータ（InMemoryと同じ）
    // ファイルから読み込んだデータをここに保持
    private Map<Integer, ToDo> storage = new HashMap<>();

    // 次のID（ファイルから読み込んだ最大ID + 1）
    private int currentId = 0;

    // 保存先ファイルのパス
    private final String filePath;

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【コンストラクタ】
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * コンストラクタ
     *
     * @param filePath 保存先ファイルのパス（例: "todos.txt"）
     */
    public FileToDoRepository(String filePath) {
        this.filePath = filePath;

        // 起動時にファイルから読み込み
        loadFromFile();
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【ToDoRepository インターフェースの実装】
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    @Override
    public int nextId() {
        return ++currentId;
    }

    @Override
    public void save(ToDo todo) {
        // メモリに保存
        storage.put(todo.getId(), todo);

        // ファイルにも保存（全件書き直し）
        saveToFile();
    }

    @Override
    public Optional<ToDo> findById(int id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<ToDo> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<ToDo> findIncomplete() {
        return storage.values().stream()
                .filter(t -> !t.isCompleted())
                .collect(Collectors.toList());
    }

    @Override
    public List<ToDo> findCompleted() {
        return storage.values().stream()
                .filter(ToDo::isCompleted)
                .collect(Collectors.toList());
    }

    @Override
    public void delete(int id) {
        storage.remove(id);

        // ファイルにも反映
        saveToFile();
    }

    @Override
    public int count() {
        return storage.size();
    }

    @Override
    public List<ToDo> findByPriority(Priority priority) {
        return storage.values().stream()
                .filter(t -> t.getPriority() == priority)
                .collect(Collectors.toList());
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【ファイル保存】オブジェクト → 文字列 → ファイル
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * 全データをファイルに保存
     *
     * 【処理の流れ】
     * 1. storage の全ToDo を取得
     * 2. 各ToDo をカンマ区切りの文字列に変換
     * 3. ファイルに書き込み
     */
    private void saveToFile() {
        // try-with-resources: ファイルを自動的にclose
        // UTF-8を明示的に指定（日本語の文字化け防止）
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(filePath), StandardCharsets.UTF_8))) {

            // BOM（Byte Order Mark）を書き込み
            // これがあるとExcelがUTF-8と認識してくれる
            writer.write('\uFEFF');

            // 全ToDoをループ
            for (ToDo todo : storage.values()) {
                // ToDo → カンマ区切り文字列に変換
                String line = toLine(todo);

                // ファイルに1行書き込み
                writer.write(line);
                writer.newLine();  // 改行
            }

        } catch (IOException e) {
            // ファイル書き込みエラー
            throw new RuntimeException("ファイル保存に失敗しました: " + filePath, e);
        }
    }

    /**
     * ToDo をカンマ区切りの文字列に変換（シリアライズ）
     *
     * 【変換ルール】
     * - 各フィールドをカンマ区切り
     * - 値オブジェクトは内部の値を取り出す
     * - null は "null" という文字列に
     *
     * 例: "1,買い物,HIGH,2026-01-20,false"
     *
     * 【図解】
     *
     *   ToDo オブジェクト
     *   ┌─────────────────────────────┐
     *   │ id: 1                       │
     *   │ title: TaskTitle("買い物")   │ → "買い物"
     *   │ priority: Priority.HIGH     │ → "HIGH"
     *   │ dueDate: DueDate(1/20)      │ → "2026-01-20"
     *   │ completed: false            │ → "false"
     *   └─────────────────────────────┘
     *              ↓ toLine()
     *   "1,買い物,HIGH,2026-01-20,false"
     */
    private String toLine(ToDo todo) {
        // 各フィールドを文字列に変換
        String id = String.valueOf(todo.getId());
        String title = todo.getTitle().getValue();  // TaskTitle → String
        String priority = todo.getPriority().name();  // enum → "HIGH" などの文字列
        String dueDate = (todo.getDueDate() != null)
                ? todo.getDueDate().getValue().toString()  // LocalDate → "2025-01-20"
                : "null";
        String completed = String.valueOf(todo.isCompleted());

        // カンマで結合
        return id + "," + title + "," + priority + "," + dueDate + "," + completed;
    }

    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
    // 【ファイル読み込み】ファイル → 文字列 → オブジェクト
    // ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

    /**
     * ファイルから全データを読み込み
     *
     * 【処理の流れ】
     * 1. ファイルを1行ずつ読み込み
     * 2. 各行をカンマ区切り形式からToDoに変換
     * 3. storage に追加
     * 4. 最大IDを記録（次のID生成用）
     */
    private void loadFromFile() {
        File file = new File(filePath);

        // ファイルが存在しない場合は何もしない（新規起動）
        if (!file.exists()) {
            return;
        }

        // UTF-8を明示的に指定（日本語の文字化け防止）
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;

            // 1行ずつ読み込み
            while ((line = reader.readLine()) != null) {
                // 空行はスキップ
                if (line.trim().isEmpty()) {
                    continue;
                }

                // カンマ区切り文字列 → ToDo に変換
                ToDo todo = fromLine(line);

                if (todo != null) {
                    // storage に追加
                    storage.put(todo.getId(), todo);

                    // 最大IDを更新
                    if (todo.getId() > currentId) {
                        currentId = todo.getId();
                    }
                }
            }

        } catch (IOException e) {
            throw new RuntimeException("ファイル読み込みに失敗しました: " + filePath, e);
        }
    }

    /**
     * カンマ区切りの文字列から ToDo を復元（デシリアライズ）
     *
     * 【図解】
     *
     *   "1,買い物,HIGH,2026-01-20,false"
     *              ↓ split(",")
     *   ["1", "買い物", "HIGH", "2026-01-20", "false"]
     *              ↓ 各要素を変換
     *   ┌─────────────────────────────┐
     *   │ id: 1                       │ ← Integer.parseInt("1")
     *   │ title: TaskTitle("買い物")   │ ← new TaskTitle("買い物")
     *   │ priority: Priority.HIGH     │ ← Priority.valueOf("HIGH")
     *   │ dueDate: DueDate(1/20)      │ ← LocalDate.parse() + new DueDate()
     *   │ completed: false            │ ← Boolean.parseBoolean("false")
     *   └─────────────────────────────┘
     */
    private ToDo fromLine(String line) {
        try {
            // カンマで分割
            String[] parts = line.split(",");

            // パーツ数チェック
            if (parts.length < 5) {
                System.out.println("警告: 不正な行をスキップ: " + line);
                return null;
            }

            // 各要素を取り出し
            int id = Integer.parseInt(parts[0].trim());
            String titleValue = parts[1].trim();
            String priorityValue = parts[2].trim();
            String dueDateValue = parts[3].trim();
            boolean completed = Boolean.parseBoolean(parts[4].trim());

            // 値オブジェクトを生成
            TaskTitle title = new TaskTitle(titleValue);
            Priority priority = Priority.valueOf(priorityValue);  // "HIGH" → Priority.HIGH

            // DueDate は null の可能性がある
            DueDate dueDate = parseDueDate(dueDateValue);

            // ToDo を生成
            ToDo todo = new ToDo(id, title, dueDate, priority);

            // 完了状態を復元
            if (completed) {
                todo.complete();
            }

            return todo;

        } catch (Exception e) {
            System.out.println("警告: 行のパースに失敗: " + line + " (" + e.getMessage() + ")");
            return null;
        }
    }

    /**
     * 日付文字列を DueDate に変換
     *
     * 【注意】DueDateは過去の日付を拒否する
     *
     * 保存時は未来だった日付が、読み込み時には過去になっている
     * 可能性がある。その場合は null として扱う。
     *
     * 【より良い解決策】
     * DueDateクラスに復元用のファクトリメソッドを追加:
     *   public static DueDate fromStorage(LocalDate date) {
     *       // バリデーションなしで生成
     *   }
     */
    private DueDate parseDueDate(String value) {
        // "null" の場合
        if (value.equals("null")) {
            return null;
        }

        try {
            LocalDate date = LocalDate.parse(value);

            // 過去の日付かチェック
            if (date.isBefore(LocalDate.now())) {
                // 過去の日付は DueDate のバリデーションで弾かれるので
                // null として扱う（期限切れタスク）
                System.out.println("情報: 過去の期限日は null として扱います: " + value);
                return null;
            }

            return new DueDate(date);

        } catch (Exception e) {
            System.out.println("警告: 日付のパースに失敗: " + value);
            return null;
        }
    }
}
