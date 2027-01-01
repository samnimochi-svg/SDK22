<div align="center">

<img src="docs/hero_banner.jpg" alt="SDK22 Hero Banner" width="100%" />

<br />

<img src="app_icon.jpg" alt="SDK22 App Icon" width="104" height="104" />

# SDK22

**Galax-Shh（targetSdk 22以下）の APK を、PC不要・端末内だけでインストール**

<br />

[![License: GPL v3](https://img.shields.io/badge/GPLv3-2563EB?style=for-the-badge)](https://www.gnu.org/licenses/gpl-3.0)
[![Android](https://img.shields.io/badge/Android%207.0%2B-10B981?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Target SDK](https://img.shields.io/badge/Target%2036-06B6D4?style=for-the-badge)](https://developer.android.com)
[![Compose](https://img.shields.io/badge/Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)

<br />

[![Download APK](https://img.shields.io/badge/APKをダウンロード-v1.0-10B981?style=for-the-badge&logo=android&logoColor=white)](https://github.com/samnimochi-svg/SDK22/releases/download/v_1.0/SDK22.apk)

<br />

[概要](#-概要) • [特徴](#-主な特徴) • [仕組み](#-仕組みの全体像) • [使い方](#-使い方)  
[診断基準](#-事前セキュリティ診断) • [権限](#-アプリが使用する権限) • [技術詳細](#-技術スタックセキュリティ対策)

</div>

---

## 📖 概要

**SDK22** は、**Galax-Shh アプリのインストール用に用意した**専用ツールです。端末に保存された **Galax-Shh** の `.apk` ファイルを、Android 標準の**ワイヤレスデバッグ**機能（ローカル ADB 接続）経由でインストールします。

> [!IMPORTANT]
> **なぜ Android 14 以降では通常インストールできないのか**  
> Android 14 以降でターゲット SDK（API レベル）22 以下のアプリがインストールできない理由は、**OS に導入された厳格なセキュリティ保護機能を、マルウェアが意図的に回避するのを防ぐため**です。  
> 本アプリ（SDK22）は、この制限により通常インストーラーでは導入できない **Galax-Shh アプリをインストールする目的のみ**で用意しています。出所不明なアプリや他用途での安易な使用は避けてください。

> ※ アプリアイコンはアプリの機能と一切関係ありません。

| 項目 | 内容 |
| :--- | :--- |
| **対象アプリ** | **Galax-Shh**（`targetSdk 22` 以下） |
| **対応形式** | ![APK](https://img.shields.io/badge/.apk%20専用-2563EB?style=flat-square) |
| **対応言語** | ![日本語](https://img.shields.io/badge/日本語-0F172A?style=flat-square) ![English](https://img.shields.io/badge/EN-0F172A?style=flat-square) ![한국어](https://img.shields.io/badge/한국어-0F172A?style=flat-square) |
| **動作確認** | **Galaxy Z Fold7**（One UI 8.5） |

---

## 🌟 主な特徴

<table>
  <tr>
    <td>
      <b>🚀 Galax-Shh のインストール対応</b><br />
      Android 14 以降で通常インストーラーに拒否される <b>Galax-Shh</b>（<code>targetSdk 22</code> 以下）の APK を、ローカルのワイヤレスデバッグ（<code>--bypass-low-target-sdk-block</code>）経由でインストールできます。
    </td>
  </tr>
</table>

<table>
  <tr>
    <td>
      <b>🛡️ 事前セキュリティ診断</b><br />
      対象 APK について、デジタル署名・高リスクな権限の組み合わせを端末ローカルで自動診断。確認と同意のうえで安全にインストールできます。
    </td>
  </tr>
</table>

<table>
  <tr>
    <td>
      <b>🔔 かんたん Wi-Fi ペアリング</b><br />
      開発者オプションのペア設定画面を開くだけで mDNS によりポートを自動検出。通知エリアから「画面の6桁コード」を入力・送信するだけで完了します。
    </td>
  </tr>
</table>

<table>
  <tr>
    <td>
      <b>🔑 2回目以降の自動接続</b><br />
      初回ペアリング後の鍵情報は端末内に安全に保持（クラウドバックアップ対象外）されるため、次回からは再ペアリング不要でスムーズに接続できます。
    </td>
  </tr>
</table>

<div align="center">
  <img src="docs/feature_flow.jpg" alt="Wi-Fi接続 → 事前セキュリティ診断 → インストール完了" width="100%" />
  <br />
  <sub><b>1.</b> 接続　▸　<b>2.</b> 監査　▸　<b>3.</b> 完了</sub>
</div>

---

## 🏗️ 仕組みの全体像

外部サーバーには一切通信せず、**すべて端末ローカル**で完結します。

```mermaid
flowchart TD
    A["📦 Galax-Shh (APK)<br/>端末ストレージから選択"]
    B["🔍 ApkParser<br/>展開・メタデータ抽出"]
    C["🛡️ SecurityAuditor<br/>署名・権限リスク診断"]
    D["👤 ユーザー確認<br/>危険判定時は同意必須"]
    E["⚙️ AdbInstaller<br/>bypassフラグで実行"]
    F["📶 ローカル ADB<br/>TLS / Spake2 接続"]
    G["✅ インストール完了"]

    A --> B --> C --> D --> E --> F --> G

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

### 1. 初回セットアップ（ペアリング）

```mermaid
flowchart TD
    P1["📱 SDK22<br/>通知を許可 & 設定を開く"]
    P2["⚙️ 開発者オプション<br/>ワイヤレスデバッグ ON"]
    P3["⚙️ 開発者オプション<br/>6桁コード画面を表示したまま維持"]
    P4["📡 SDK22 (mDNS)<br/>ポートを自動検出"]
    P5["🔔 通知エリア<br/>［コード入力］から6桁送信"]
    P6["✅ ペアリング完了 & 自動接続"]

    P1 --> P2 --> P3 --> P4 --> P5 --> P6

    style P1 fill:#1E293B,stroke:#2563EB,stroke-width:2px,color:#F8FAFC
    style P2 fill:#1E293B,stroke:#38BDF8,stroke-width:2px,color:#F8FAFC
    style P3 fill:#78350F,stroke:#F59E0B,stroke-width:2px,color:#FFFBEB
    style P4 fill:#1E293B,stroke:#06B6D4,stroke-width:2px,color:#F8FAFC
    style P5 fill:#1E293B,stroke:#38BDF8,stroke-width:2px,color:#F8FAFC
    style P6 fill:#064E3B,stroke:#10B981,stroke-width:2px,color:#ECFDF5
```

**1.** 端末を **Wi-Fi に接続**します。  
> ワイヤレスデバッグには Wi-Fi 接続が必須です。

**2.** 開発者向けオプションを有効化します。  
> 未有効の場合：<kbd>設定</kbd> → <kbd>端末情報</kbd> → <kbd>ソフトウェア情報</kbd> → <kbd>ビルド番号</kbd> を **7回タップ** → パターン/PIN 入力

**3.** アプリ初回起動時に表示される**通知の許可**を有効にします。

**4.** アプリの <kbd>開発者オプションを開く</kbd> をタップし、「**ワイヤレスデバッグ**」を **ON** にします。  
> ⚠️ **Galaxy 端末など**でグレーアウトして ON にできない場合は、セキュリティ設定の「**自動ブロッカー**」を一時的に **OFF** にしてください。

**5.** 「**専用コードによるデバイスのペア設定**」をタップし、Wi-Fi ペア設定コードを表示します。  
> **※ このポップアップを表示した状態**のまま次に進みます（アプリ画面へ戻るとコードが無効化されます）。

**6.** 上部の通知ポップアップ、またはステータスバー通知の <kbd>コード入力</kbd>（右端の <kbd>﹀</kbd>）をタップします。

**7.** 画面に表示された **6桁のコード** を入力・送信し、完了通知が出ればペアリング完了です 🎉

---

### 2. APK のインストール

```mermaid
flowchart TD
    I1["1️⃣ ファイルを選択<br/>Galax-Shh の .apk"]
    I2["2️⃣ 事前セキュリティ診断を確認"]
    I3["⚠️ 危険判定がある場合のみ<br/>同意チェックを ON"]
    I4["3️⃣ ADBでインストールをタップ"]
    I5["4️⃣ Playプロテクト警告<br/>詳細 → 内容確認 → インストールする"]
    I6["5️⃣ インストール完了！<br/>本アプリ削除 または デバッグOFF"]

    I1 --> I2 --> I3 --> I4 --> I5 --> I6

    style I1 fill:#1E293B,stroke:#2563EB,stroke-width:2px,color:#F8FAFC
    style I2 fill:#1E293B,stroke:#06B6D4,stroke-width:2px,color:#F8FAFC
    style I3 fill:#7F1D1D,stroke:#EF4444,stroke-width:2px,color:#FEF2F2
    style I4 fill:#1E293B,stroke:#2563EB,stroke-width:2px,color:#F8FAFC
    style I5 fill:#78350F,stroke:#F59E0B,stroke-width:2px,color:#FFFBEB
    style I6 fill:#064E3B,stroke:#10B981,stroke-width:2px,color:#ECFDF5
```

1. アプリ内の <kbd>ファイルを選択</kbd> から、**Galax-Shh** の `.apk` ファイルを選びます。
2. 表示される**事前セキュリティ診断結果**を確認します。
3. 同意チェック（危険が無い場合は非表示）を入れ、<kbd>ADBでインストール</kbd> をタップします。
4. Google Play プロテクトの警告が出たら、<kbd>詳細</kbd> → 内容確認 → <kbd>インストールする</kbd> の順にタップして認証します。

> [!WARNING]
> 警告画面でそのまま <kbd>OK</kbd> をタップすると「ブロックしました」の了承となり、インストールされません。

5. 完了後は本アプリを削除して問題ありません。端末に残す場合は、セキュリティのため**ワイヤレスデバッグを OFF** にしてください。

---

## 🛡️ 事前セキュリティ診断

APK 選択時に端末ローカルで自動監査し、3段階のリスクレベルで表示します。

> [!TIP]
> **![安全](https://img.shields.io/badge/安全-SAFE-10B981?style=flat-square)　低リスク**  
> 有効な署名証明書 / `targetSdk 29` 以上 / 要求権限なし

> [!WARNING]
> **![注意](https://img.shields.io/badge/注意-WARNING-F59E0B?style=flat-square)　確認推奨**  
> 古い `targetSdk`（28 以下）/ 期限切れ証明書 / 連絡先・マイク・カメラ＋通信権限 / 全ファイルアクセス（`MANAGE_EXTERNAL_STORAGE`）/ 他アプリインストール要求 等

> [!CAUTION]
> **![危険](https://img.shields.io/badge/危険-DANGEROUS-EF4444?style=flat-square)　同意チェック必須**  
> 未署名またはデバッグ証明書 / SMS＋通信権限の組み合わせ / ユーザー補助＋オーバーレイ権限 / `targetSdk 22 以下` かつ機微権限

<sub>※ 診断結果は端末ローカルでの簡易解析であり、完全な安全性を保証するものではありません。</sub>

---

## 🔒 アプリが使用する権限

最小限の**2つの権限のみ**を要求します。ストレージ権限・電話状態権限・ネットワーク状態権限などの不要な権限は使用していません。

<table>
  <tr>
    <td>
      <b>🔔 <code>POST_NOTIFICATIONS</code></b><br />
      設定画面を離れず、通知エリアから6桁のペア設定コードを直接入力・送信するために使用します。
    </td>
  </tr>
  <tr>
    <td>
      <b>🌐 <code>INTERNET</code></b><br />
      端末内（<code>127.0.0.1</code>）でのローカルワイヤレスデバッグ接続のみに使用します。
    </td>
  </tr>
</table>

---

## 🧩 技術スタック・セキュリティ対策

<details>
<summary><b>開発者向けの詳細を表示（タップで展開）</b></summary>

<br />

**主要ライブラリ・構成**
- **UI**: Jetpack Compose / Material Design 3（ダーク・ライト両対応）
- **ADB 通信**: `libadb-android` (3.1.1) / `conscrypt-android` (2.5.2) / `spake2-android` / `sun-security-android` (1.1)
- **アーキテクチャ**: MVVM（`ViewModel` + `StateFlow`）＋ Kotlin Coroutines

**リリースビルド・改ざん対策**
- **R8 難読化 & リソース縮小**: `isMinifyEnabled = true` / `isShrinkResources = true`、パッケージフラット化（`-repackageclasses 'o'`）、リリース時ログ除去（`-assumenosideeffects`）
- **JNI 保護**: Conscrypt / Spake2（`io.github.muntashirakon.crypto.**`）のネイティブ連携クラスを保持
- **リビルド・改ざん検知 (`AppIntegrityGuard`)**: 署名証明書 SHA-256 とパッケージ名を XOR 難読化して検証し、再署名・`debuggable` 注入・デバッガ接続を検出
- **バックアップ除外**: `android:allowBackup="false"` およびローカル ADB 鍵（`adb_key.pk8` / `adb_cert.der`）のクラウド・端末間転送除外

</details>

---

## 📜 サードパーティ OSS クレジット

本アプリは以下のオープンソースライブラリ（すべて GPL-3.0 互換または Classpath Exception 適用済み）を利用しています。詳細は [`THIRD_PARTY_NOTICES.md`](THIRD_PARTY_NOTICES.md) をご覧ください。

| ライブラリ | ライセンス |
| :--- | :--- |
| `libadb-android` (Muntashir Al-Islam) | GPL-3.0-or-later OR Apache-2.0 |
| `spake2-android` (Muntashir Al-Islam) | LGPL-3.0 |
| `sun-security-android` (Muntashir Al-Islam) | GPL-2.0 + Classpath Exception |
| `conscrypt-android` (Google / Conscrypt Contributors) | Apache-2.0 |
| `bcprov-jdk15to18` (Bouncy Castle) | MIT / Bouncy Castle |
| AndroidX / Jetpack Compose / Kotlin | Apache-2.0 |

<sub>※ 「Android」「Google Play」は Google LLC の、「Galaxy」「One UI」は Samsung Electronics Co., Ltd. の商標または登録商標です。その他の製品名・サービス名は各社の商標です。本アプリは各社および対象アプリ提供元とは関係のない非公式ツールです。</sub>

---

## 📄 ライセンス

<div align="center">

本プロジェクトは **GNU General Public License v3.0 (GPL-3.0)** の下で公開されています。  
詳細は [`LICENSE`](LICENSE) をご覧ください。

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-2563EB.svg)](https://www.gnu.org/licenses/gpl-3.0)

</div>
