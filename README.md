# Audio Tuner

## English

**Audio Tuner** changes how the game sounds on your own speakers or headphones. An equalizer, reverb, echo, stereo width and a compressor, all heard at once while you change them.
For example: your headphones' equalizer is set for music with heavy bass, but you want the game to sound plain. Turn the lows down here, for the game only.

### What it changes

- **Equalizer**: four bands, low, low mids, high mids and high, each from −18 to +18 dB. The frequencies of each band can be moved too.
- **Reverb**: adds a room to every sound, with an amount.
- **Echo**: adds repeats of each sound, as off a far wall, with an amount.
- **Stereo width**: how wide music and other two-channel sounds are, from mono (0%) through the game's own (100%) to 300%. Sounds placed in the world keep their place.
- **Compressor**: lifts quiet sounds (up to +6 dB) and holds back loud ones, so footsteps can be heard beside explosions. Good for playing at night.

Sounds keep their direction and distance: the effects are put on each sound as the game plays it, in the game's own audio library (OpenAL Soft's effects), not on the mixed output.

### Presets

- Default presets: Flat, Bass-heavy headphones, Small speakers, Night and Clear.
- Choosing one applies it to the sound at once, also to sounds already playing. Change a value and the preset's name gets a `*`.
- Add the current settings under a name of your own, save over the chosen preset, delete one, or restore the default presets.

### Test sounds

Seven buttons at the top of the settings play a sound to compare by: instruments (note blocks, low to high), an explosion, footsteps, the title screen's music, a villager's voice, rain, and a bell to the left, front, right and back of you.
Each plays the same every time (the same variant, pitch and volume), so a change is all you hear. Press again to stop. They can play together, for example footsteps and an explosion to hear the compressor.

### Which sounds

All of the game's sound categories are tuned at first: music, jukebox, weather, blocks, hostile and friendly creatures, players, ambient, voice and UI. Each can be left out under "Applies to".

### Keys

Two keys, unbound at first. Set them in the game's controls:
- **Hold to hear without tuning**: while held, every sound plays as the game makes it. Let go to hear the difference.
- **Open Audio Tuner settings**.

### Settings

Open them from Mod Menu if it is installed, or with the key above. A switch turns all tuning off. Changes are heard while you move a slider; Cancel puts back what was there when the screen opened. The settings are saved when you leave the screen.
Controls that do nothing are greyed out: those of what is turned off, and those your audio interface or audio API (the OpenAL implementation and its extensions) does not support (the tooltip says why). OpenAL Soft, which the game ships with, supports all of them.

### Requirements

- Minecraft 26.1 to 26.3 (26.1.x has its own file), Fabric Loader 0.20.1 or later, Java 25.
- Client only. Nothing is needed on the server.
- Fabric API is not needed.
- Optional: Mod Menu, for opening the settings from the mod list.

### License

MIT.

---

## 日本語

**Audio Tuner** は、ゲームの音を自分のスピーカーやヘッドホンに合わせて整える mod。イコライザー、リバーブ、エコー、左右の広がり、コンプレッサーがあり、変えている間もそのまま聞こえる。
たとえば、ヘッドホンのイコライザーを音楽用に低音を強くしてあっても、ここで低音を下げれば、ゲームの音だけを素直に戻せる。

### 変えられる物

- **イコライザー**:低音、中低音、中高音、高音の4つの帯域。それぞれ −18〜+18 dB。帯域の周波数も動かせる。
- **リバーブ**:すべての音に部屋の響きを足す。量を選べる。
- **エコー**:遠い壁から返るように、音を繰り返す。量を選べる。
- **左右の広がり**:音楽など左右のある音の広がり。モノラル(0%)から、ゲームのまま(100%)、300% まで。ワールドの中の音の位置は変わらない。
- **コンプレッサー**:小さい音を上げ(最大 +6 dB)、大きい音を抑える。爆発の中でも足音が聞こえる。夜に遊ぶ時に向く。

音の方向と距離は保たれる。効果は、混ぜた後の出力ではなく、ゲームが鳴らす1つ1つの音に、ゲーム自身の音のライブラリ(OpenAL Soft の効果)で掛ける。

### プリセット

- 初期プリセット:フラット、低音の強いヘッドホン、小さいスピーカー、夜間、くっきり。
- 選ぶとすぐに音声に適用される(鳴っている音にも)。値を変えると、プリセットの名前に `*` が付く。
- 今の設定に名前を付けて追加、選んだプリセットへの上書き保存、削除、初期プリセットへの初期化ができる。

### テスト音

設定画面の上にある7つのボタンで、比べるための音を鳴らす。楽器(音符ブロック、低い音から)、爆発、足音、タイトル画面の曲、村人の声、雨、自分の左・前・右・後ろで鳴る鐘。
毎回同じ音(同じ種類、音程、音量)で鳴るので、聞こえる違いは設定の違いだけ。もう一度押すと止まる。同時にも鳴らせる。たとえば足音と爆発で、コンプレッサーを比べる。

### 掛ける音

初めはゲームの音の種類すべてに掛かる:音楽、ジュークボックス、天気、ブロック、敵対モブ、友好モブ、プレイヤー、環境音、声、画面。「適用先」で種類ごとに外せる。

### キー

2つあり、初めは割り当てなし。ゲームの操作設定で割り当てる:
- **押している間、調整を外す**:押している間は、すべての音がゲームのままで鳴る。離して違いを聞く。
- **Audio Tuner の設定を開く**。

### 設定

Mod Menu があればそこから、または上のキーで開く。全体のスイッチで、すべての調整を切れる。スライダーを動かしている間も音が変わる。キャンセルで、画面を開いた時の設定に戻る。設定は画面を離れる時に保存する。
効かない項目は灰色になる。オフにした物の項目と、使っているオーディオインターフェースや音声 API(OpenAL の実装とその拡張)が対応していない項目(ツールチップに理由が出る)。ゲームが同梱する OpenAL Soft は、すべてに対応している。

### 動作環境

- Minecraft 26.1〜26.3(26.1.x は別のファイル)、Fabric Loader 0.20.1 以降、Java 25。
- クライアントのみ。サーバーには何も要らない。
- Fabric API は不要。
- 任意:Mod Menu(mod の一覧から設定を開く)。

### ライセンス

MIT。
