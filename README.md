# bdd-ai-coupon-java

note の連載「BDD × AI」のサンプルコードです。Gherkin で記述した仕様（`.feature`）を、
Java と Cucumber-JVM で実行します。

同じ `.feature` を他の言語でも実行します。言語ごとにリポジトリを分けていますが、
`.feature` の記述はすべて同一です。

| 言語 | リポジトリ |
|------|-----------|
| Java | bdd-ai-coupon-java（本リポジトリ） |
| C# | [bdd-ai-coupon-cs](https://github.com/fullness-MFurukawa/bdd-ai-coupon-cs) |
| Python | bdd-ai-coupon-python（予定） |

---

## 連載記事

| 回 | タイトル |
|----|---------|
| 第2回 | [仕様がそのまま品質基準になる——AIと作るGherkin（ガーキン）入門](https://note.com/fullness_dev/n/n8afa12c67ee3) |
| 第3回 | [仕様から実装へ（Java編-①）——.feature を実行するコードを AI に生成させる](https://note.com/fullness_dev/n/n4b1c552f1686) |
| 第4回 | [仕様から実装へ（Java編-②）——シナリオを成功させる処理を AI に生成させる](https://note.com/fullness_dev/n/na7f3a9d9780a) |
| 第5回 | [仕様から実装へ（Java編-③）——残りのシナリオをすべて成功させる](https://note.com/fullness_dev/n/n6b59063a19d6) |
| 第6回 | [仕様から実装へ（Java編-④）——単体テストも Gherkin で記述する](https://note.com/fullness_dev/n/n00e9aadb9599) |

記事の公開時点のコードは、タグから取得できます。記事の手順に沿って実行する場合は、
対応するタグをチェックアウトしてください。

```bash
git clone https://github.com/fullness-MFurukawa/bdd-ai-coupon-java.git
cd bdd-ai-coupon-java
git checkout v3   # 第3回の公開時点
git checkout v4   # 第4回の公開時点
git checkout v5   # 第5回の公開時点
git checkout v6   # 第6回の公開時点
```

| タグ | 状態 |
|------|------|
| `v3` | ドメインモデルのスケルトンとステップ定義のひな型。15ステップが定義済みで、最初のステップが pending で停止する |
| `v4` | ドメインモデルとステップ定義に処理を実装。シナリオ「購入金額が最低購入金額に 1 円足りない場合はクーポンを使えない」が成功する |
| `v5` | 第2回で生成した .feature の全体（15シナリオ）を対象に実装。すべてのシナリオが成功する。業務上の判断を記録する `docs/decisions.md` を追加 |
| `v6` | ドメイン層にリポジトリインターフェイスとファクトリを、共有パッケージにアダプタインターフェイスを追加。ドメイン層の単体テストを Gherkin で作成し、受け入れテスト15件とドメイン層の単体テスト42件の、合計57件のシナリオが成功する。設計の規約 `docs/architecture.md` とテストの規約 `docs/testing.md` を追加 |

---

## 題材

ECサイトのクーポン機能を題材としています。購入金額や会員ランク、有効期限、
ポイントとの併用可否によって、クーポンを使えるかどうかと割引額が決まります。

要件とシナリオの詳細は第2回の記事を参照してください。

---

## 実行環境

| 項目 | バージョン |
|------|-----------|
| Java | 21 |
| Gradle | Gradle Wrapper（リポジトリに同梱） |
| Spring Boot | 4.1.1 |
| Cucumber-JVM | 8.0.4 |

Gradle のインストールは不要です。同梱の Wrapper を使用します。

### VS Code の拡張機能

| 拡張機能 | 発行元 |
|---------|-------|
| Extension Pack for Java | Microsoft |
| Gradle for Java | Microsoft |
| Cucumber | Cucumber（CucumberOpen） |
| Spring Boot Extension Pack | Broadcom |

Gradle for Java は Extension Pack for Java に含まれていません。本プロジェクトは Gradle を
使用しますので、別途導入してください。

Lombok の拡張機能はインストールしないでください。Extension Pack for Java に含まれる
Red Hat の Java 言語サポートが、バージョン 1.9 以降で Lombok を組み込みで扱います。
別に導入すると設定が競合します。

Spring Boot Extension Pack は、連載の後半で Web API を追加する際に使用します。

---

## 実行方法

```bash
./gradlew test
```

Windows の場合は次のとおりです。

```
gradlew.bat test
```

`build.gradle.kts` には Cucumber の出力設定（`cucumber.plugin=pretty`）を記述しています。
テストを実行すると、`.feature` の各ステップが実行結果とともに表示されます。
テストが成功した後に再度実行する場合は、`cleanTest` を付けてください。

```bash
./gradlew cleanTest test
```

---

## ディレクトリ構成

```
bdd-ai-coupon-java/
├── docs/
│   ├── architecture.md                   設計の規約（層の構成と、各層に配置するクラスの役割）
│   ├── testing.md                        テストの規約（テストの種類と配置、シナリオを作成する手順）
│   ├── glossary.md                       対訳表（ユビキタス言語と実装名の対応）
│   └── decisions.md                      業務上の判断の記録
├── src/
│   ├── main/java/jp/co/fullness/coupon/
│   │   ├── domain/
│   │   │   ├── model/                     値オブジェクト・エンティティ
│   │   │   ├── service/                   ドメインサービス
│   │   │   ├── repository/                リポジトリインターフェイス
│   │   │   ├── factory/                   ファクトリ（インターフェイスと実装クラス）
│   │   │   └── exception/                 DomainException
│   │   └── shared/                        アダプタインターフェイス
│   └── test/
│       ├── java/jp/co/fullness/coupon/
│       │   ├── acceptance/                受け入れテストのステップ定義と起動クラス
│       │   └── domain/                    ドメイン層の単体テストのステップ定義と起動クラス
│       └── resources/features/
│           ├── acceptance/                受け入れテストの .feature
│           └── domain/                    ドメイン層の単体テストの .feature
├── CLAUDE.md                             Claude Code への指示（共通の規約）
└── build.gradle.kts
```

### 設計方針

共通の規約は [CLAUDE.md](CLAUDE.md) に、設計の規約は [docs/architecture.md](docs/architecture.md) に、
テストの規約は [docs/testing.md](docs/testing.md) に記述しています。主な方針は次のとおりです。

- 値オブジェクトは `record` で実装します。
- エンティティとドメインサービスは Lombok を使用します。`@Data` と `@Setter` は使用しません。
- エンティティには、業務上の判断を表すメソッドを持たせます。買い物かごはクーポンの適用とポイントの利用の状態を持ち、
  状態を変更するメソッドは `.feature` の操作に対応するものに限ります。
- クーポンを使えないことは業務上の正常な結果として `CouponApplicationResult` で返し、
  業務上の制約に反する値は `DomainException` で報告します。
- ドメイン層は Spring に依存させません。
- リポジトリはインターフェイスをドメイン層に定義し、実装クラスはインフラストラクチャ層に作成します。
- ファクトリはインターフェイスと実装クラスをドメイン層に配置し、値オブジェクトの生成とエンティティの集約の構築を行います。
- アダプタはインターフェイスを `shared` パッケージに定義し、DTO を定義した層が実装します。
- テストはすべて Gherkin で `.feature` に記述し、JUnit のテストクラスは Cucumber の起動クラスだけを作成します。

`build.gradle.kts` には、現時点で使用していない依存が含まれています。連載の後半で
Web API とデータベースへの接続を追加するために加えたものです。

---

## 対訳表と判断の記録

ユビキタス言語は日本語、Java のクラス名は英語になります。訳し方が一つに決まらないため、
どの用語をどの名前で実装するかを [docs/glossary.md](docs/glossary.md) にまとめています。

他の言語のリポジトリにも同じ表を配置しています。言語ごとに変わるのは実装名の列だけです。

`.feature` に記述されていない事項のうち、業務上の判断として決定したもの（判定の順序、
エラーメッセージの生成方法、端数の扱いなど）は [docs/decisions.md](docs/decisions.md) に記録しています。
Claude Code は判断が必要な箇所でこのファイルを参照し、記録が無い場合だけ質問します。

---

## ライセンス

MIT License

本リポジトリのコードは、自由に複製・改変してご利用いただけます。