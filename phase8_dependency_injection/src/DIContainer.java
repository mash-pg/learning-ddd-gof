import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Phase 8: シンプルなDIコンテナ
 *
 * 【DIコンテナとは？】
 * - オブジェクトの生成と依存関係の解決を自動化
 * - Springでは「ApplicationContext」が担当
 *
 * 【この実装の目的】
 * - DIコンテナの仕組みを理解する
 * - Springを使う前の準備
 */
public class DIContainer {
    // インターフェース → 実装のマッピング
    private Map<Class<?>, Supplier<?>> bindings = new HashMap<>();

    // シングルトンインスタンスのキャッシュ
    private Map<Class<?>, Object> singletons = new HashMap<>();

    /**
     * インターフェースと実装をバインド（毎回新規作成）
     */
    public <T> void bind(Class<T> interfaceType, Supplier<T> supplier) {
        bindings.put(interfaceType, supplier);
    }

    /**
     * インターフェースと実装をバインド（シングルトン）
     */
    public <T> void bindSingleton(Class<T> interfaceType, Supplier<T> supplier) {
        bindings.put(interfaceType, () -> {
            if (!singletons.containsKey(interfaceType)) {
                singletons.put(interfaceType, supplier.get());
            }
            return singletons.get(interfaceType);
        });
    }

    /**
     * インスタンスを取得
     */
    @SuppressWarnings("unchecked")
    public <T> T resolve(Class<T> interfaceType) {
        Supplier<?> supplier = bindings.get(interfaceType);
        if (supplier == null) {
            throw new IllegalStateException(
                "バインディングが見つかりません: " + interfaceType.getName()
            );
        }
        return (T) supplier.get();
    }

    /**
     * バインディング情報を表示
     */
    public void printBindings() {
        System.out.println("=== DIコンテナのバインディング ===");
        for (Class<?> type : bindings.keySet()) {
            String status = singletons.containsKey(type) ? "[Singleton]" : "[Prototype]";
            System.out.println("  " + type.getSimpleName() + " " + status);
        }
        System.out.println("================================");
    }
}
