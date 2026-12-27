# 対訳表

ユビキタス言語（日本語）と、Java の実装名の対応を定義します。クラス名・属性名・メソッド名は、
この表に従って記述します。表に無い用語が必要になった場合は、名前を決定する前に確認してください。

対象は、`src/test/resources/features/acceptance/coupon.feature` の背景と、すべてのシナリオに必要な範囲です。
シナリオを追加するたびに、この表も更新します。

| ユビキタス言語 | 分類 | クラス | 属性・メソッド | 備考 |
|---|---|---|---|---|
| 金額 | 値オブジェクト | `Money` | | 負の値を許さない |
| 会員ランク | 値オブジェクト | `MembershipRank` | `of(String)` | `enum`（一般 `GENERAL`・ゴールド `GOLD`・プラチナ `PLATINUM`）、`of` は日本語の名称から列挙子を得る |
| 有効期限 | 値オブジェクト | `ExpirationDate` | | 当日まで有効 |
| 券種コード | 値オブジェクト | `CouponCode` | | クーポンを識別する |
| 適用結果 | 値オブジェクト | `CouponApplicationResult` | | 成否・エラーメッセージ・割引額・支払金額 |
| クーポン | エンティティ | `Coupon` | | 識別子は券種コード |
| 買い物かご | エンティティ | `Cart` | | |
| 割引計算 | ドメインサービス | `DiscountCalculationService` | | |
| クーポンを適用する | メソッド | `DiscountCalculationService` | `apply(Coupon, Cart, LocalDateTime)` | 戻り値は `CouponApplicationResult`、引数の名前は `coupon`、`cart`、`now`、ステップ定義はこれを呼び出す。判定は有効期限、最低購入金額の順に行い、両方を満たさない場合は有効期限切れのメッセージを返す。適用できない場合は `CouponApplicationResult.failure` を返し、買い物かごの状態は変更しない。このとき、適用結果の支払金額は買い物かごの支払金額とする。適用できる場合は `calculateDiscount` で割引額を求めて `Cart.applyCoupon` を呼び出し、`CouponApplicationResult.success` を返す |
| 割引額を計算する | メソッド | `DiscountCalculationService` | `calculateDiscount(Coupon, Cart)` | 戻り値は `Money`、引数の名前は `coupon`、`cart`。会員ランクの割引率を購入金額に適用し（`DiscountRate.applyTo`、端数は切り捨て）、割引上限額を超える場合は割引上限額とする |
| クーポンが使えるか | メソッド | `DiscountCalculationService` | `canApply(Coupon, Cart, LocalDateTime)` | 戻り値は `boolean`、引数の名前は `coupon`、`cart`、`now`。`Coupon.isValidOn` と `Coupon.isSatisfiedBy` の両方が `true` の場合に `true` |
| 金額が他の金額より少ないか | メソッド | `Money` | `isLessThan(Money)` | 戻り値は `boolean`、引数の名前は `other` |
| 指定した日が有効期限内か | メソッド | `ExpirationDate` | `isValidOn(LocalDate)` | 当日まで有効。引数の名前は `targetDate`。引数の日付が有効期限の日付以前であれば `true` |
| 最低購入金額を満たすか | メソッド | `Coupon` | `isSatisfiedBy(Money)` | 引数は購入金額で、名前は `totalAmount`。購入金額が最低購入金額以上であれば `true` |
| クーポンが有効期限内か | メソッド | `Coupon` | `isValidOn(LocalDateTime)` | 引数の名前は `dateTime`。引数の日時を日付に変換し、`ExpirationDate.isValidOn` に委譲する |
| 同一のクーポンか | メソッド | `Coupon` | `equals`、`hashCode` | 券種コードが等しければ同一とみなす。`@EqualsAndHashCode(onlyExplicitlyIncluded = true)` と `couponCode` への `@EqualsAndHashCode.Include` で実装する |
| 適用の失敗 | メソッド | `CouponApplicationResult` | `failure(String, Money)` | 静的ファクトリ。引数の名前は `errorMessage`、`paymentAmount`。成否は `false`、割引率は 0%、割引額は 0 円、支払金額は買い物かごの支払金額（購入金額からポイントによる値引き額を差し引いた金額）、割引上限の適用とポイントの利用の解除は `false` とする |
| 最低購入金額未満のエラーメッセージ | 文言 | `DiscountCalculationService` | | 「{最低購入金額} 円以上のお買い上げでご利用いただけます」。金額はクーポンの最低購入金額から生成し、3桁ごとにカンマで区切る（例：5,000）。書式は `Locale.JAPAN` を指定して生成する |
| 有効期限切れのエラーメッセージ | 文言 | `DiscountCalculationService` | | 「このクーポンは有効期限が切れています」 |
| 適用の成功 | メソッド | `CouponApplicationResult` | `success(DiscountRate, Money, Money, boolean, boolean)` | 静的ファクトリ。引数の名前は `discountRate`、`discountAmount`、`paymentAmount`、`maximumDiscountApplied`、`pointUsageCancelled`。成否は `true`、エラーメッセージは `null` とする |
| 併用不可のエラーメッセージ | 文言 | `Cart` | | 「クーポンとポイントは併用できません」 |
| 割引率 | 値オブジェクト | `DiscountRate` | | パーセント単位の整数。0〜100 以外は `DomainException` |
| 割引率を適用する | メソッド | `DiscountRate` | `applyTo(Money)` | 戻り値は `Money`、引数は購入金額で、名前は `amount`。購入金額に割引率を掛け、1 円未満の端数を切り捨てた金額を返す |
| 利用ポイント | 値オブジェクト | `Points` | | 負の値を許さない |
| ポイントの換算率 | 値オブジェクト | `PointRate` | | 「{ポイント数} ポイントを {金額} 円」を表す。ポイント数は 1 以上、金額は 0 以上 |
| ポイントを金額に換算する | メソッド | `PointRate` | `toMoney(Points)` | 戻り値は `Money`、引数の名前は `points`。1 円未満の端数は切り捨てる |
| ポイントの利用結果 | 値オブジェクト | `PointUsageResult` | `success()`、`failure(String)` | 成否・エラーメッセージ。`failure` の引数の名前は `errorMessage` |
| 金額の差 | メソッド | `Money` | `subtract(Money)` | 戻り値は `Money`、引数の名前は `other` |
| 金額が他の金額より多いか | メソッド | `Money` | `isGreaterThan(Money)` | 戻り値は `boolean`、引数の名前は `other` |
| 支払金額 | メソッド | `Cart` | `getPaymentAmount()` | 購入金額から割引額とポイントによる値引き額を差し引いた金額 |
| クーポンを適用する | メソッド | `Cart` | `applyCoupon(Coupon, Money)` | 状態を変更する。引数の名前は `coupon`、`discountAmount`。クーポンとポイントは併用できないため、ポイントの利用を解除する |
| クーポンを解除する | メソッド | `Cart` | `cancelCoupon(CouponCode)` | 状態を変更する。引数の名前は `couponCode`。適用していないクーポン、または券種コードの異なるクーポンの場合は `DomainException` |
| ポイントを利用する | メソッド | `Cart` | `usePoints(Points, PointRate)` | 状態を変更する。引数の名前は `points`、`pointRate`。戻り値は `PointUsageResult`。クーポンの適用中は失敗し、状態を変更しない |
| クーポン適用中か | メソッド | `Cart` | `isCouponApplied()` | 戻り値は `boolean` |
| ポイント利用中か | メソッド | `Cart` | `isUsingPoints()` | 戻り値は `boolean`。利用ポイントが 1 以上であれば `true` |
| クーポンのリポジトリ | リポジトリ | `CouponRepository` | | インターフェイス。`domain.repository` に配置し、実装クラスはインフラストラクチャ層に配置する |
| クーポンを保存する | メソッド | `CouponRepository` | `save(Coupon)` | 戻り値は `void`、引数の名前は `coupon`。クーポンの現在の状態を保存する。同じ券種コードのクーポンが保存済みの場合は、渡されたクーポンで置き換える。これは業務上の判断ではなく、クーポンの同一性が券種コードで決まることに基づく、リポジトリの設計上の取り決めである |
| 券種コードでクーポンを取得する | メソッド | `CouponRepository` | `findByCouponCode(CouponCode)` | 戻り値は `Optional<Coupon>`、引数の名前は `couponCode`。該当するクーポンが無い場合は空の `Optional` を返す |
| クーポンのファクトリ | ファクトリ | `CouponFactory` | | インターフェイス。`domain.factory` に配置する |
| クーポンのファクトリの実装 | ファクトリ | `CouponFactoryImpl` | | `CouponFactory` の実装クラス。`domain.factory` に配置し、Spring のアノテーションを付与しない |
| クーポンを構築する | メソッド | `CouponFactory` | `create(String, long, long, LocalDate)` | 戻り値は `Coupon`、引数の名前は `couponCode`、`minimumPurchaseAmount`、`maximumDiscountAmount`、`expirationDate`。値オブジェクトを生成し、クーポンを構築する。制約に反する値の場合は、値オブジェクトが `DomainException` をスローする |
| アダプタ | アダプタ | `Adapter<D, T>` | | インターフェイス。`shared` に配置し、実装クラスは DTO を定義した層に配置する。型引数 `D` はドメインオブジェクト、`T` は他層の DTO を表す |
| ドメインオブジェクトから DTO に変換する | メソッド | `Adapter<D, T>` | `toDto(D)` | 戻り値は `T`、引数の名前は `domain` |
| DTO からドメインオブジェクトに変換する | メソッド | `Adapter<D, T>` | `toDomain(T)` | 戻り値は `D`、引数の名前は `dto`。実装クラスは、ファクトリを呼び出して集約を構築する |
| 業務ルール違反 | 例外 | `DomainException` | `DomainException(String)`、`DomainException(String, Throwable)` | `RuntimeException` を継承、値オブジェクトやエンティティの制約に反する値を渡された場合にスローする。原因となる例外を包む場合は第2のコンストラクタを使用する |
| 券種コード | 属性 | `Coupon` | `couponCode` | 型は `CouponCode` |
| 最低購入金額 | 属性 | `Coupon` | `minimumPurchaseAmount` | 型は `Money` |
| 割引上限額 | 属性 | `Coupon` | `maximumDiscountAmount` | 型は `Money` |
| 有効期限 | 属性 | `Coupon` | `expirationDate` | 型は `ExpirationDate` |
| 購入金額 | 属性 | `Cart` | `totalAmount` | 型は `Money` |
| 会員ランク | 属性 | `Cart` | `membershipRank` | 型は `MembershipRank` |
| 適用中のクーポン | 属性 | `Cart` | `appliedCoupon` | 型は `Coupon`。適用していない場合は `null` |
| 割引額 | 属性 | `Cart` | `discountAmount` | 型は `Money`。初期値は 0 円 |
| 利用ポイント | 属性 | `Cart` | `usedPoints` | 型は `Points`。初期値は 0 ポイント |
| ポイントによる値引き額 | 属性 | `Cart` | `pointDiscountAmount` | 型は `Money`。初期値は 0 円 |
| 割引率 | 属性 | `MembershipRank` | `discountRate` | 型は `DiscountRate`（一般 5・ゴールド 10・プラチナ 15）。`getDiscountRate()` で参照する |
| 会員ランクの名称 | 属性 | `MembershipRank` | `displayName` | 型は `String`（一般・ゴールド・プラチナ）、`of` はこの値で列挙子を探索する、外部から参照するメソッドは現時点では用意しない |
| 成否 | 属性 | `CouponApplicationResult` | `successful` | 型は `boolean` |
| エラーメッセージ | 属性 | `CouponApplicationResult` | `errorMessage` | 型は `String` |
| 割引率 | 属性 | `CouponApplicationResult` | `discountRate` | 型は `DiscountRate`。失敗した場合は 0% |
| 割引額 | 属性 | `CouponApplicationResult` | `discountAmount` | 型は `Money` |
| 支払金額 | 属性 | `CouponApplicationResult` | `paymentAmount` | 型は `Money` |
| 割引上限の適用 | 属性 | `CouponApplicationResult` | `maximumDiscountApplied` | 型は `boolean`。割引率から計算した割引額が割引上限額を超えた場合だけ `true` |
| ポイントの利用の解除 | 属性 | `CouponApplicationResult` | `pointUsageCancelled` | 型は `boolean`。適用によってポイントの利用を解除した場合に `true` |
| 成否 | 属性 | `PointUsageResult` | `successful` | 型は `boolean` |
| エラーメッセージ | 属性 | `PointUsageResult` | `errorMessage` | 型は `String`。成功した場合は `null` |
| 割引率の値 | 属性 | `DiscountRate` | `percent` | 型は `int`（パーセント） |
| 利用ポイントの値 | 属性 | `Points` | `value` | 型は `long` |
| ポイントの換算における、ポイント数 | 属性 | `PointRate` | `points` | 型は `int` |
| ポイントの換算における、ポイント数に相当する金額（円） | 属性 | `PointRate` | `yen` | 型は `int` |
| 金額の値 | 属性 | `Money` | `amount` | 型は `long`（円単位） |
| 券種コードの値 | 属性 | `CouponCode` | `value` | 型は `String` |
| 有効期限の日付 | 属性 | `ExpirationDate` | `date` | 型は `LocalDate` |

## ステップ定義

受け入れテストのステップ定義は、テスト側の `jp.co.fullness.coupon.acceptance` パッケージの `CouponSteps` クラスに
記述します。起動クラスは、同じパッケージの `RunAcceptanceTest` です。
アノテーションには `.feature` のステップ文をそのまま使用し、メソッド名は次の表に従います。
`{string}` と `{int}` は Cucumber のパラメータで、それぞれ `String` と `int` の引数になります。

| 種別 | ステップ文 | メソッド名 |
|---|---|---|
| 前提 | クーポン {string} が存在する | `couponExists` |
| 前提 | クーポン {string} の最低購入金額は {int} 円である | `couponHasMinimumPurchaseAmount` |
| 前提 | クーポン {string} の割引上限額は {int} 円である | `couponHasMaximumDiscountAmount` |
| 前提 | クーポン {string} の有効期限は {string} である | `couponExpiresOn` |
| 前提 | 割引額の端数は切り捨てる | `discountFractionIsTruncated` |
| 前提 | ポイントは {int} ポイントを {int} 円として計算する | `pointRateIs` |
| 前提 | 現在日時は {string} である | `currentDateTimeIs` |
| 前提 | ポイントを利用しない | `pointsAreNotUsed` |
| 前提 | 会員ランクは {string} である | `membershipRankIs` |
| 前提 | カートの購入金額は {int} 円である | `cartTotalAmountIs` |
| もし | クーポン {string} を適用する | `applyCoupon` |
| ならば | クーポンの適用は失敗する | `couponApplicationFails` |
| ならば | エラーメッセージ {string} が表示される | `errorMessageIsShown` |
| ならば | 割引額は {int} 円である | `discountAmountIs` |
| ならば | 支払金額は {int} 円である | `paymentAmountIs` |
| 前提 | クーポン {string} を適用済みである | `couponIsApplied` |
| もし | クーポン {string} を解除する | `cancelCoupon` |
| もし | ポイントを {int} ポイント利用する | `usePoints` |
| ならば | クーポンの適用は成功する | `couponApplicationSucceeds` |
| ならば | 適用された割引率は {int} パーセントである | `appliedDiscountRateIs` |
| ならば | 割引上限が適用される | `maximumDiscountIsApplied` |
| ならば | ポイントの利用は解除される | `pointUsageIsCancelled` |
| ならば | 利用ポイントは {int} ポイントである | `usedPointsIs` |
| ならば | ポイントによる値引き額は {int} 円である | `pointDiscountAmountIs` |
| ならば | ポイントの利用は成功する | `pointUsageSucceeds` |
| ならば | ポイントの利用は失敗する | `pointUsageFails` |

メソッド名は、前提では状況を表す名前（`couponExists` など）、もしでは動詞から始まる名前（`applyCoupon`）、
ならばでは検証する内容を表す名前（`couponApplicationFails` など）とします。

`.feature` で「かつ」と記述されたステップは、直前のステップと同じ種別（`@前提` または `@ならば`）で
定義します。ただし、`.feature` の「前提」と「もし」の両方に現れる「ポイントを {int} ポイント利用する」は操作として
`@もし` で、「前提」の位置にも現れる「ポイントによる値引き額は {int} 円である」「支払金額は {int} 円である」は
検証として `@ならば` で定義します（Cucumber はステップの種別を区別せずに照合します）。金額は `{int}` で受け取り、`int` の引数とします。
最低購入金額と割引上限額の `Money` への変換は `CouponFactory` が行い、それ以外の金額の `Money` への変換は
ステップ定義の中で行います。
日付と日時は `{string}` で受け取り、`LocalDate` と `LocalDateTime` への変換もステップ定義の中で行います。
`.feature` の書式は、日付が `yyyy-MM-dd`、日時が `yyyy-MM-dd HH:mm:ss` です。書式は `DateTimeFormatter` の
定数として `CouponSteps` に定義します。

### ステップ定義が保持する状態

背景の各ステップで受け取った値は、次のフィールドに保持します。`Coupon` と `Cart` は、最初に必要になったステップ
（「ポイントを {int} ポイント利用する」「クーポン {string} を適用済みである」「クーポン {string} を適用する」など）で
生成します。検証には AssertJ の `assertThat` を使用します。割引額・支払金額・利用ポイント・ポイントによる値引き額は
`cart` の状態から、成否・割引率・割引上限の適用・ポイントの利用の解除は `result` または `pointUsageResult` から確認します。

| 用語 | フィールド | 型 | 設定するステップ |
|---|---|---|---|
| 券種コード | `couponCode` | `String` | クーポン {string} が存在する |
| 最低購入金額 | `minimumPurchaseAmount` | `long` | クーポン {string} の最低購入金額は {int} 円である |
| 割引上限額 | `maximumDiscountAmount` | `long` | クーポン {string} の割引上限額は {int} 円である |
| 有効期限 | `expirationDate` | `LocalDate` | クーポン {string} の有効期限は {string} である |
| ポイントの換算における、ポイント数 | `pointRatePoints` | `int` | ポイントは {int} ポイントを {int} 円として計算する |
| ポイントの換算における、ポイント数に相当する金額（円） | `pointRateYen` | `int` | ポイントは {int} ポイントを {int} 円として計算する |
| 現在日時 | `now` | `LocalDateTime` | 現在日時は {string} である |
| 会員ランク | `membershipRank` | `MembershipRank` | 会員ランクは {string} である |
| 購入金額 | `totalAmount` | `Money` | カートの購入金額は {int} 円である |
| 適用結果 | `result` | `CouponApplicationResult` | クーポン {string} を適用する |
| クーポン | `coupon` | `Coupon` | （最初に必要になったステップで、`CouponFactory` を使用して構築する） |
| 買い物かご | `cart` | `Cart` | （最初に必要になったステップで生成する） |
| ポイントの利用結果 | `pointUsageResult` | `PointUsageResult` | ポイントを {int} ポイント利用する |
| エラーメッセージ | `errorMessage` | `String` | 最後に行った操作（クーポンの適用、ポイントの利用）の結果から設定する |
| 割引計算 | `discountCalculationService` | `DiscountCalculationService` | （フィールドの宣言時に生成する） |
| クーポンのファクトリ | `couponFactory` | `CouponFactory` | （フィールドの宣言時に `CouponFactoryImpl` を生成する） |

「割引額の端数は切り捨てる」は、ドメインの計算で切り捨てに固定しているため、ステップ定義では何もしません
（`docs/decisions.md` の 11）。「ポイントを利用しない」は、買い物かごの利用ポイントの初期値が 0 ポイントであるため、
何もしません。「ポイントは {int} ポイントを {int} 円として計算する」で受け取った値は、「ポイントを {int} ポイント利用する」の
ステップで `PointRate` の生成に使用します。

### ドメイン層の単体テストのステップ定義

ドメイン層の単体テストのステップ定義は、テスト側の `jp.co.fullness.coupon.domain` パッケージの `DomainSteps` クラスに
記述します。起動クラスは、同じパッケージの `RunDomainTest` です。受け入れテストと同じステップ文には、
同じメソッド名を使用します。`DomainSteps` で追加するステップは、次のとおりです。

| 種別 | ステップ文 | メソッド名 |
|---|---|---|
| 前提 | 比較するクーポンは、券種コード {string}、最低購入金額 {int} 円、割引上限額 {int} 円、有効期限 {string} である | `otherCouponExists` |
| 前提 | 既定のロケールは {string} である | `defaultLocaleIs` |
| もし | クーポンを構築する | `createCoupon` |
| もし | {int} 円の金額を生成する | `createMoney` |
| もし | {int} パーセントの割引率を生成する | `createDiscountRate` |
| もし | {int} ポイントの利用ポイントを生成する | `createPoints` |
| もし | {int} ポイントを {int} 円とする換算率を生成する | `createPointRate` |
| もし | 名称 {string} から会員ランクを得る | `findMembershipRank` |
| もし | 支払金額を求める | `calculatePaymentAmount` |
| もし | クーポン {string} が使えるかを判定する | `checkCanApply` |
| ならば | 業務ルール違反になる | `domainExceptionIsThrown` |
| ならば | クーポンの券種コードは {string} である | `couponCodeIs` |
| ならば | クーポンの最低購入金額は {int} 円である | `minimumPurchaseAmountIs` |
| ならば | クーポンの割引上限額は {int} 円である | `maximumDiscountAmountIs` |
| ならば | クーポンの有効期限は {string} である | `expirationDateIs` |
| ならば | 2つのクーポンは同一である | `couponsAreSame` |
| ならば | 2つのクーポンは同一ではない | `couponsAreNotSame` |
| ならば | 金額は {int} 円である | `moneyIs` |
| ならば | 割引率は {int} パーセントである | `discountRateIs` |
| ならば | 生成した利用ポイントは {int} ポイントである | `createdPointsIs` |
| ならば | 換算率は {int} ポイントを {int} 円とする | `createdPointRateIs` |
| ならば | 割引上限は適用されない | `maximumDiscountIsNotApplied` |
| ならば | 適用結果の支払金額は {int} 円である | `resultPaymentAmountIs` |
| ならば | クーポンは使える | `couponCanBeApplied` |
| ならば | クーポンは使えない | `couponCannotBeApplied` |

`DomainSteps` は、受け入れテストと同じフィールドに加えて、次のフィールドを保持します。

| 用語 | フィールド | 型 | 設定するステップ |
|---|---|---|---|
| 比較するクーポン | `otherCoupon` | `Coupon` | 比較するクーポンは、… である |
| 金額 | `money` | `Money` | {int} 円の金額を生成する |
| 割引率 | `discountRate` | `DiscountRate` | {int} パーセントの割引率を生成する |
| 利用ポイント | `points` | `Points` | {int} ポイントの利用ポイントを生成する |
| ポイントの換算率 | `pointRate` | `PointRate` | {int} ポイントを {int} 円とする換算率を生成する |
| クーポンが使えるか | `canApply` | `boolean` | クーポン {string} が使えるかを判定する |
| 業務ルール違反 | `domainException` | `DomainException` | 操作のステップで `DomainException` がスローされた場合に設定する |
| 変更前の既定のロケール | `originalLocale` | `Locale` | （フィールドの宣言時に取得し、シナリオの終了後に `restoreDefaultLocale` で元に戻す） |

## 補足

**1つの用語が1つのクラスになるとは限りません。**
最低購入金額、購入金額、支払金額、割引額は、概念としてはいずれも金額です。違いは、
どのような役割で用いられているかだけです。したがって、クラスは `Money` のみとし、役割は属性名で表します。
別の型に分けるのは、その概念だけが持つ制約がある場合や、取り違えを型で防ぎたい場合に限られます。

**.feature に現れない構成要素もあります。**
「ならば クーポンの適用は失敗する」「かつ エラーメッセージ … が表示される」を検証するには、
適用した結果を受け取る型が必要です。`CouponApplicationResult` がこれにあたります。

**値オブジェクトの内部も、この表で定義します。**
`Money` や `CouponCode` は、クラス名だけでは実装できません。保持する値まで定義して、
はじめて `record` として記述できます。金額は円単位の整数で扱えるため `long` とし、
整数のみの計算にしています。

**会員ランクは `enum` にしています。**
理由は2つあります。① 取りうる値が一般・ゴールド・プラチナの3つに限られる。
② `record` にすると「シルバー」のような想定外の値を生成できてしまうのに対し、
`enum` であれば列挙子以外の値が存在しない。`.feature` には「一般」と日本語で
記述されていますので、日本語の名称から列挙子を得る `of(String)` を `MembershipRank` に用意します。
この変換をステップ定義に記述すると、ステップ定義が業務の知識を持つことになるためです。

**現在日時は `apply` の引数で受け取るようにしています。**
背景には「現在日時は "2026-09-20 10:00:00" である」が記述されています。この日時で有効期限を判定するには、
ドメインサービスが背景で指定された日時を使用する必要があります。ドメインサービスの内部で
`LocalDateTime.now()` のように実際の現在時刻を取得する実装にすると、背景の指定とは無関係に
実行した日の日時で判定されてしまい、シナリオの結果が実行日によって変わります。

**業務上の失敗と、プログラムの誤りを分けます。**
処理が正常に完了しない場合には、業務上の失敗とプログラムの誤りの2種類があり、この2つを区別して扱います。
クーポンを使えないことは業務上の失敗で、`.feature` にも「ならば クーポンの適用は失敗する」と
記述されているとおり、業務としては正常な結果です。したがって例外にはせず、`CouponApplicationResult` の
成否とエラーメッセージで呼び出し側に返します。一方、金額に負の値が渡されることはプログラムの誤りで、
仕様のどこにも記述されていません。これは正常な結果として返すものではないため、`DomainException` を
スローして処理を中断します。対訳表に「業務ルール違反」として `DomainException` の行があるのは、
この例外を表すためです。

**判定の順序は、業務上の判断として決定しています。**
有効期限と最低購入金額の両方を満たさない場合にどちらのメッセージを返すかは、`.feature` に記述されていません。
これは「条件が競合した場合の優先順位」にあたり、開発側で決定してよい事項ではありません。本プロジェクトでは、
有効期限が切れたクーポンは金額の条件を確認するまでもなく使えないことを利用者に伝えるべきである、という判断で、
有効期限を先に判定します。この順序は `apply` の備考に記載しています。

**エラーメッセージの数値は、最低購入金額から生成します。**
「5,000 円以上のお買い上げでご利用いただけます」の文言は `.feature` で与えられています。数値の 5,000 は
クーポンの最低購入金額ですので、文言を定数として固定せず、最低購入金額から生成します。最低購入金額の異なる
クーポンを追加したとき、文言の数値もそれに合わせて変わるべきだという判断です。カンマ区切りも `.feature` の
記述に合わせます。

**`.feature` に記述されていない振る舞いは、`docs/architecture.md` の「例外」に従います。**
負の金額や、該当しない会員ランクの名称は、業務の場面では起こりえないプログラムの誤りです。これらの扱いは
`.feature` には記述されていませんが、「推測で補わない」の対象となる業務上の判断ではなく、
`docs/architecture.md` の「例外」に記述した `DomainException` のスローにあたります。開発者に確認せずに実装してください。

**他の言語でも、この表の左の2列は変わりません。**
対訳表の左の2列、すなわちユビキタス言語と分類は、実装する言語に依存しません。
C# や Python で実装する際も、変わるのは右側のクラスと属性・メソッドの列だけで、
この表をそのまま使用できます。