# Yukkuri Maker

Android向けの、ゆっくり・SD特化の立ち絵組み立てアプリです。

## 開発構成

- Kotlin
- Jetpack Compose
- Android Canvas
- Gradle
- GitHub Actions

## 方針

- ユーザーが用意したPNGパーツを読み込んで組み立てる
- 自動配置と手動調整の両方に対応予定
- レイヤー順は手動で管理
- プロジェクトはJSONおよび `.ymaker` 形式に対応予定
- PNG書き出しに対応予定
- アプリには第三者のキャラクター素材を同梱しない

## APKビルド

GitHub Actions の **Android APK** ワークフローを実行します。
署名済みRelease APKはActionsのArtifactsから取得できます。

Repository Settings → Secrets and variables → Actions に以下を登録してください。

- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

署名鍵（keystore）は絶対にリポジトリへコミットしないでください。紛失に備えて安全な場所にバックアップしてください。
