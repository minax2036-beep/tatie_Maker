# ゆっくりボイス Tester

Android向けのAquesTalk音声テストアプリです。まずAquesTalk1を実装し、将来的にAquesTalk10も追加する予定です。

## 現在の機能

- AquesTalk1 JNI呼び出し
- 音声記号列と発話速度（50〜300%）の指定
- WAV生成
- 生成したWAVの再生

通常の日本語文章を音声記号列へ変換する機能はまだありません。入力欄にはAquesTalkの仕様に合った音声記号列を入力してください。

## AquesTalk1ライブラリの配置

公式SDKからARM64版のネイティブライブラリを取得し、次の場所へ配置します。

app/src/main/jniLibs/arm64-v8a/libAquesTalk.so

元のSDK内のファイルは aqtk1-adr/jniLibs/arm64-v8a/libAquesTalk.so です。

注意: libAquesTalk.so はこのリポジトリには含めていません。SDKの利用条件を確認し、再配布が許可されている場合に限って追加してください。許可されていない場合は、Actions実行時に安全な方法でバイナリを渡す構成へ変更する必要があります。

開発ライセンスキー・使用ライセンスキーをソースコードへ直接書かないでください。

## APKビルド

GitHub Actionsの「Android APK」ワークフローが main へのpush、または手動実行でDebug APKをビルドします。

1. GitHubリポジトリの Actions を開く
2. Android APK を選択
3. Run workflow を実行（push時は自動実行）
4. 完了した実行を開き、Artifactsの YukkuriVoiceTester-debug をダウンロード

署名鍵やGitHub Secretsは不要です。生成物はテスト用Debug APKです。


JNIの注意: AquesTalk1のJavaラッパーは、SDKのネイティブシンボルに合わせてパッケージ名を aquestalk のまま使用しています。別のパッケージ名へ変更しないでください。
