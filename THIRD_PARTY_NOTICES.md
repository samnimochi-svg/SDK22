# Third-Party Open Source Notices

本アプリ（**SDK22**）は **GNU General Public License v3.0 (GPL-3.0)** の下で公開されており、以下のオープンソースライブラリを**未改変の依存ライブラリ**として利用しています。

---

## 依存ライブラリ一覧と GPL-3.0 整合性

| ライブラリ | バージョン | ライセンス | GPL-3.0 配布整合性 | 上流リポジトリ |
| :--- | :--- | :--- | :--- | :--- |
| `com.github.MuntashirAkon:libadb-android` | `3.1.1` | `GPL-3.0-or-later OR Apache-2.0` | 互換（デュアルライセンス） | https://github.com/MuntashirAkon/libadb-android |
| `com.github.MuntashirAkon.spake2-java:spake2-android` | `2.2.1` | `LGPL-3.0`（ED25519部分は CC0 由来） | 互換 | https://github.com/MuntashirAkon/spake2-java |
| `com.github.MuntashirAkon:sun-security-android` | `1.1` | `GPL-2.0-with-classpath-exception` | 互換（Classpath Exception 適用） | https://github.com/MuntashirAkon/sun-security-android |
| `org.conscrypt:conscrypt-android` | `2.5.2` | `Apache-2.0` | 互換 | https://github.com/google/conscrypt |
| `org.bouncycastle:bcprov-jdk15to18` | `1.81` | Bouncy Castle License（MIT 相当） | 互換 | https://github.com/bcgit/bc-java |
| AndroidX / Jetpack Compose / Kotlin / Coroutines | 各指定版 | `Apache-2.0` | 互換 | https://github.com/androidx/androidx |

---

## `sun-security-android`（1.1）のライセンス確認メモ

- **Maven POM 表記と上流リポジトリの差異**:  
  JitPack 経由で生成された `sun-security-android-1.1.pom` では、自動メタデータ判定の都合により `<name>GNU General Public License v2.0</name>` とのみ表記されていますが、上流リポジトリ（`MuntashirAkon/sun-security-android`）の `LICENSE` ファイルには **GNU General Public License v2.0 with the "Classpath" exception** が明記されています。
- **GPL-3.0 での結合・配布について**:  
  Classpath Exception により、同ライブラリを独立モジュール（本アプリ SDK22 および他ライブラリ）と静的・動的リンクして生成した実行ファイル（APK）を、各ライブラリのライセンス条件を満たしたうえで **GPL-3.0** を含む任意のライセンスで複製・配布することが許可されています。
- **運用上の遵守事項**:
  1. 本アプリは `sun-security-android` を**未改変**のまま依存関係としてリンクしています（ローカル RSA 鍵ペアおよび自己署名証明書生成の `CertAndKeyGen` / `X500Name` 呼び出しのみ）。
  2. 将来同ライブラリ自体をフォーク・改変する場合は、改変部分のソースコードを `GPL-2.0-with-classpath-exception` で公開してください。
  3. ビルド・配布時は `META-INF/LICENSE*` および `META-INF/NOTICE*` を APK から除外しない設定（`app/build.gradle.kts`）を維持し、本ファイルおよび `LICENSE` と併せてリポジトリで公開してください。

---

## 商標について

- 「Android」「Google Play」「Jetpack Compose」は Google LLC の商標または登録商標です。
- 「Galaxy」「One UI」は Samsung Electronics Co., Ltd. の商標または登録商標です。
- その他の製品名・サービス名は各社の商標または登録商標です。
- 本アプリはこれら各社および対象アプリ提供元とは関係のない非公式ツールです。
