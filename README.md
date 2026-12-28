<div align="center">

<img src="docs/hero_banner.jpg" alt="SDK22 Hero Banner" width="100%" />

<br />

<img src="app_icon.jpg" alt="SDK22 App Icon" width="112" height="112" />

# SDK22

**Android 14以降でブロックされる古いAPK（targetSdk 22以下）を、<br />PC不要・端末ローカルのワイヤレスデバッグで安全にインストール**

<br />

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-2563EB?style=for-the-badge)](https://www.gnu.org/licenses/gpl-3.0)
[![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024%2B)-10B981?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-36-06B6D4?style=for-the-badge)](https://developer.android.com)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)

<br />

[![Download APK](https://img.shields.io/badge/📥%20最新APKをダウンロード-v1.0%20(SDK22.apk)-10B981?style=for-the-badge&logo=android&logoColor=white)](https://github.com/samnimochi-svg/SDK22/releases/download/v_1.0/SDK22.apk)

<br />

[概要](#-概要) • [主な特徴](#-主な特徴) • [仕組み](#-仕組みの全体像) • [使い方](#-使い方) • [セキュリティ診断](#-事前セキュリティ診断) • [使用権限](#-アプリが使用する権限) • [技術スタック](#-技術スタックセキュリティ対策) • [ライセンス](#-ライセンス)

</div>

---

## 📖 概要

**SDK22** は、端末に保存された **Galax-Shh** の APK ファイルを、Android 標準の**ワイヤレスデバッグ**機能を利用してインストールするアプリです。

Android 14 以降では通常インストーラーからブロックされてしまう古いアプリ（`targetSdkVersion 22` 以下）を、端末内のローカル ADB 接続経由でバイパスしてインストールできます。

> ※ アプリアイコンはアプリの機能と一切関係ありません。

<div align="center">

| 項目 | 内容 |
| :---: | :---: |
| **対応ファイル形式** | ![APK](https://img.shields.io/badge/.apk-2563EB?style=flat-square) ![APKS](https://img.shields.io/badge/.apks-0284C7?style=flat-square) ![APKM](https://img.shields.io/badge/.apkm-06B6D4?style=flat-square) ![ZIP](https://img.shields.io/badge/.zip-475569?style=flat-square) |
| **対応言語** | ![日本語](https://img.shields.io/badge/日本語-0F172A?style=flat-square) ![English](https://img.shields.io/badge/English-0F172A?style=flat-square) ![한국어](https://img.shields.io/badge/한국어-0F172A?style=flat-square) |
| **動作確認端末** | **Galaxy Z Fold7** / **One UI 8.5** |

</div>

---

## 🌟 主な特徴

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>🚀 古いアプリのインストール対応</h3>
      <p>Android 14 以降で通常インストーラーに拒否される <b>targetSdk 22 以下</b>のアプリを、ローカルのワイヤレスデバッグ（<code>--bypass-low-target-sdk-block</code>）経由でインストールできます。</p>
    </td>
    <td width="50%" valign="top">
      <h3>🛡️ 事前セキュリティ診断</h3>
      <p>すべての APK について、デジタル署名・分割 APK の改ざん・高リスクな権限の組み合わせを端末ローカルで自動診断。確認と同意のうえで安全にインストールできます。</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🔔 かんたん Wi-Fi ペアリング</h3>
      <p>開発者オプションのペア設定画面を開くだけで mDNS によりポートを自動検出。通知エリアから「画面の6桁コード」を入力・送信するだけでペアリングが完了します。</p>
    </td>
    <td width="50%" valign="top">
      <h3>🔑 2回目以降の自動接続</h3>
      <p>初回ペアリング後の鍵情報は端末内に安全に保持（クラウドバックアップ対象外）されるため、次回からは再ペアリング不要でスムーズに接続できます。</p>
    </td>
  </tr>
</table>

<div align="center">
  <img src="docs/feature_flow.jpg" alt="Wi-Fiペアリング → 事前セキュリティ診断 → 安全にインストール" width="100%" />
  <br />
  <sub><b>STEP 1</b> ワイヤレスデバッグ接続　━━━▶　<b>STEP 2</b> 端末ローカル監査　━━━▶　<b>STEP 3</b> バイパスインストール完了</sub>
</div>

---

## 🏗️ 仕組みの全体像

外部サーバーには一切通信せず、**すべて端末ローカル**で解析・診断・インストールが完結します。

```mermaid
flowchart LR
    A["📦 APK / APKS / APKM<br/>(端末ストレージ)"] --> B["🔍 ApkParser<br/>展開・情報抽出"]
    B --> C["🛡️ SecurityAuditor<br/>署名・権限リスク診断"]
    C --> D{"👤 ユーザー確認<br/>(危険時は同意必須)"}
    D -- 承認 --> E["⚙️ AdbInstaller<br/>bypassフラグ実行"]
    E --> F["📶 ローカルADB<br/>(TLS / Spake2)"]
    F --> G["✅ 端末にインストール完了"]

    style A fill:#1E293B,stroke:#38BDF8,stroke-width:2px,color:#F8FAFC
    style B fill:#1E293B,stroke:#2563EB,stroke-width:2px,color:#F8FAFC
    style C fill:#064E3B,stroke:#10B981,stroke-width:2px,color:#ECFDF5
    style D fill:#78350F,stroke:#F59E0B,stroke-width:2px,color:#FFFBEB
    style E fill:#1E293B,stroke:#06B6D4,stroke-width:2px,color:#F8FAFC
    style F fill:#1E293B,stroke:#2563EB,stroke-width:2px,color:#F8FAFC
    style G fill:#064E3B,stroke:#34D399,stroke-width:2px,color:#ECFDF5
```

---

## 🚀 使い方

### 1. 初回セットアップ（ワイヤレスデバッグのペアリング）

```mermaid
sequenceDiagram
    actor U as ユーザー
    participant App as SDK22 アプリ
    participant N as 通知エリア (RemoteInput)
    participant S as 開発者オプション

    U->>App: 通知権限を許可 & 「開発者オプションを開く」
    App->>App: mDNS でペア設定ポートを自動監視開始
    U->>S: 「ワイヤレスデバッグ」を ON
    U->>S: 「専用コードによるデバイスのペア設定」を表示
    Note over S: ポップアップを表示したまま維持
    S-->>App: ポート自動検出 (_adb-tls-pairing._tcp)
    App->>N: 「ペア設定コードの入力」通知を表示
    U->>N: ［コード入力］または ﹀ から6桁コード送信
    N->>App: コード＆ポートを受け取り TLS/Spake2 ペアリング
    App-->>N: ✅ ペアリング完了通知 & 自動接続
```

| ステップ | 操作内容 | ポイント |
| :---: | :--- | :--- |
| **1** | 端末を **Wi-Fi に接続**します | ワイヤレスデバッグには Wi-Fi 接続が必須です |
| **2** | 開発者向けオプションを有効化します | 未有効の場合：<kbd>設定</kbd> → <kbd>端末情報</kbd> → <kbd>ソフトウェア情報</kbd> → <kbd>ビルド番号</kbd> を **7回タップ** → パターン/PIN 入力 |
| **3** | アプリ初回起動時に**通知を許可**します | 通知から直接コードを入力するために必要です |
| **4** | アプリの <kbd>開発者オプションを開く</kbd> をタップし、「**ワイヤレスデバッグ**」を **ON** にします | ※グレーアウトして ON にできない場合（Galaxy端末等）は、セキュリティ設定の「**自動ブロッカー**」を一時的に OFF にしてください |
| **5** | 「**専用コードによるデバイスのペア設定**」をタップし、Wi-Fi ペア設定コードを表示します | **ポップアップを表示した状態**のまま次に進みます |
| **6** | 画面上部の通知ポップアップ、またはステータスバー通知の <kbd>コード入力</kbd>（または右端の <kbd>﹀</kbd>）をタップします | アプリ画面に切り替えるとコードが無効化されます |
| **7** | 画面に表示されている **6桁のコード** を入力して送信します | ペアリング完了通知が表示されれば完了です 🎉 |

---

### 2. APK のインストール

```mermaid
flowchart TD
    S1["1️⃣ アプリ内で「ファイルを選択」<br/>(.apk / .apks / .apkm)"] --> S2["2️⃣ 事前セキュリティ診断結果を確認"]
    S2 --> S3{"危険判定あり？"}
    S3 -- はい --> S4["☑️ 同意チェックを ON"]
    S3 -- いいえ --> S5["3️⃣ 「ADBでインストール」をタップ"]
    S4 --> S5
    S5 --> S6["4️⃣ Google Play プロテクト警告<br/>「詳細」→ 内容確認 →「インストールする」"]
    S6 --> S7["5️⃣ インストール完了！<br/>本アプリ削除 または ワイヤレスデバッグ OFF"]

    style S1 fill:#1E293B,stroke:#2563EB,stroke-width:2px,color:#F8FAFC
    style S2 fill:#1E293B,stroke:#06B6D4,stroke-width:2px,color:#F8FAFC
    style S3 fill:#78350F,stroke:#F59E0B,stroke-width:2px,color:#FFFBEB
    style S4 fill:#7F1D1D,stroke:#EF4444,stroke-width:2px,color:#FEF2F2
    style S5 fill:#1E293B,stroke:#2563EB,stroke-width:2px,color:#F8FAFC
    style S6 fill:#78350F,stroke:#F59E0B,stroke-width:2px,color:#FFFBEB
    style S7 fill:#064E3B,stroke:#10B981,stroke-width:2px,color:#ECFDF5
```

1. アプリ内の <kbd>ファイルを選択</kbd> をタップし、インストールしたい APK ファイルを選択します。
2. 表示される**事前セキュリティ診断結果**を確認します。
3. 同意チェック（危険が無いと判断した場合は表示されません）を入れ、<kbd>ADBでインストール</kbd> をタップします。
4. Google Play プロテクトの警告ポップアップが表示された場合は、<kbd>詳細</kbd> をタップして内容を確認し、納得できたら <kbd>インストールする</kbd> をタップして認証します。  
   > ⚠️ **注意**: そのまま <kbd>OK</kbd> をタップすると「ブロックしました」の了承となり、インストールされません。
5. インストール完了後は、本アプリは不要のためアンインストールして問題ありません。端末に残す場合は、セキュリティのため**ワイヤレスデバッグを OFF** にしてください。

---

## 🛡️ 事前セキュリティ診断

APK 選択時に端末ローカルで自動監査を行い、リスクレベルを3段階でわかりやすく表示します。

| 判定 | 主なチェック項目 |
| :---: | :--- |
| ![SAFE](https://img.shields.io/badge/安全-SAFE-10B981?style=flat-square) | 有効な署名証明書 / 分割 APK 間の署名一致 / targetSdk 29 以上 / 要求権限なし |
| ![WARNING](https://img.shields.io/badge/注意-WARNING-F59E0B?style=flat-square) | 古い `targetSdk`（28 以下）/ 期限切れ証明書 / 連絡先・マイク・カメラ＋通信権限 / 全ファイルアクセス（`MANAGE_EXTERNAL_STORAGE`）/ 他アプリインストール要求 等 |
| ![DANGEROUS](https://img.shields.io/badge/危険-DANGEROUS-EF4444?style=flat-square) | 未署名またはデバッグ証明書（Android Debug）/ 分割 APK 署名不一致 / SMS＋通信権限の組み合わせ / ユーザー補助＋オーバーレイ権限 / `targetSdk 22 以下` かつ機微権限（※インストール前に明示的な同意チェックが必要） |

> ※ 診断結果は端末ローカルでの簡易解析であり、完全な安全性を保証するものではありません。

---

## 🔒 アプリが使用する権限

最小限の権限のみを要求し、不要なレガシー権限（`READ_PHONE_STATE` / `READ_EXTERNAL_STORAGE` / `WRITE_EXTERNAL_STORAGE`）はマニフェストレベルで明示的に除外しています。

| 権限 | 用途 | 必須理由 |
| :--- | :--- | :--- |
| `POST_NOTIFICATIONS` | 通知エリアからのコード入力 | 6桁のペア設定コードを設定画面のまま送信するため |
| `INTERNET` | ローカル ADB 通信 | 端末内（`127.0.0.1`）でのワイヤレスデバッグ接続のため |
| `ACCESS_NETWORK_STATE` | Wi-Fi 状態の確認 | ワイヤレスデバッグ利用可否を確認するため |

---

## 🧩 技術スタック・セキュリティ対策

<details>
<summary><b>開発者向けの詳細を表示する（クリックで展開）</b></summary>

<br />

### 主要ライブラリ・構成
- **UI**: Jetpack Compose / Material Design 3（ダークモード・ライトモード高コントラスト対応）
- **ADB 通信**: `libadb-android` (3.1.1) / `conscrypt-android` (2.5.2) / `spake2-android` / `sun-security-android` (1.1)
- **アーキテクチャ**: MVVM（`ViewModel` + `StateFlow`）＋ Kotlin Coroutines

### リリースビルド・改ざん対策
- **R8 難読化 & リソース縮小**: `isMinifyEnabled = true` / `isShrinkResources = true`、パッケージフラット化（`-repackageclasses 'o'`）、リリース時ログ出力除去（`-assumenosideeffects`）
- **JNI 保護**: Conscrypt / Spake2（`io.github.muntashirakon.crypto.**`）のネイティブ連携クラスを安全に保持
- **リビルド・改ざん検知 (`AppIntegrityGuard`)**: ビルド時署名証明書の SHA-256 とパッケージ名を XOR 難読化して検証し、再署名リビルドや `debuggable` 注入・デバッガ接続を検出
- **バックアップ除外**: `android:allowBackup="false"` およびローカル ADB 鍵ファイル（`adb_key.pk8` / `adb_cert.der`）のクラウドバックアップ・端末間転送除外

</details>

---

## 📄 ライセンス

<div align="center">

本プロジェクトは **GNU General Public License v3.0 (GPL-3.0)** の下で公開されています。  
詳細は [`LICENSE`](LICENSE) をご覧ください。

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-2563EB.svg)](https://www.gnu.org/licenses/gpl-3.0)

</div>
