# JOSM-LexxPlussExporter

このプラグインはOSMフォーマットでの保存時に緯度経度情報を画像のピクセル座標に変換する。

####  インストール方法

1. [JOSMのインストール](https://josm.openstreetmap.de/wiki/Ja:Download)
2. PicLayerプラグインのインストール( 本プラグインの動作には画像をレイヤーとして使用するためのPicLayerプラグインが必須である。 )
  - JOSMを開いてメニューからPresets/Preferences/PluginsのSearchに"PicLayer"と検索してinstall.これで，画像ファイルを挿入できるようになる．
3. 提供されるlexxpluss.jarファイルを~/.josm/pluginsにコピーする。
4. JOSMを起動し、プラグイン設定で有効化して再起動する。

#### 使用方法
1. PicLayerによる画像レイヤーを一つ用意する。複数存在する場合は一番優先度の高いレイヤーが対象になる。
2. 図形レイヤーに図形を描画する。
3. 「名前をつけて保存」で拡張子をOSMに指定する。もしくは保存ファイル種別をOSM Server Files LexxPluss formatに指定する。ただし保存ファイル名の拡張子の形式が優先される。
4. 保存する。

#### ビルド方法、josmビルド環境構築
リポジトリ直下の [BUILD.md](../BUILD.md) を参照（JDK 17 以上、JOSM r19700 で確認）。
