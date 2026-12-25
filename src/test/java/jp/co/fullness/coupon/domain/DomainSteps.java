package jp.co.fullness.coupon.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import io.cucumber.java.After;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import jp.co.fullness.coupon.domain.exception.DomainException;
import jp.co.fullness.coupon.domain.factory.CouponFactory;
import jp.co.fullness.coupon.domain.factory.CouponFactoryImpl;
import jp.co.fullness.coupon.domain.model.Cart;
import jp.co.fullness.coupon.domain.model.Coupon;
import jp.co.fullness.coupon.domain.model.CouponApplicationResult;
import jp.co.fullness.coupon.domain.model.CouponCode;
import jp.co.fullness.coupon.domain.model.DiscountRate;
import jp.co.fullness.coupon.domain.model.ExpirationDate;
import jp.co.fullness.coupon.domain.model.MembershipRank;
import jp.co.fullness.coupon.domain.model.Money;
import jp.co.fullness.coupon.domain.model.PointRate;
import jp.co.fullness.coupon.domain.model.PointUsageResult;
import jp.co.fullness.coupon.domain.model.Points;
import jp.co.fullness.coupon.domain.service.DiscountCalculationService;

/**
 * ドメイン層の単体テストのステップ定義。
 */
public class DomainSteps {

	/** .feature に記述された日付の書式 */
	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	/** .feature に記述された日時の書式 */
	private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	/** 割引計算 */
	private final DiscountCalculationService discountCalculationService = new DiscountCalculationService();

	/** クーポンのファクトリ */
	private final CouponFactory couponFactory = new CouponFactoryImpl();

	/** 券種コード */
	private String couponCode;

	/** 最低購入金額 */
	private long minimumPurchaseAmount;

	/** 割引上限額 */
	private long maximumDiscountAmount;

	/** 有効期限 */
	private LocalDate expirationDate;

	/** ポイントの換算における、ポイント数 */
	private int pointRatePoints;

	/** ポイントの換算における、ポイント数に相当する金額（円） */
	private int pointRateYen;

	/** 現在日時 */
	private LocalDateTime now;

	/** 会員ランク */
	private MembershipRank membershipRank;

	/** 購入金額 */
	private Money totalAmount;

	/** クーポン */
	private Coupon coupon;

	/** 買い物かご */
	private Cart cart;

	/** 適用結果 */
	private CouponApplicationResult result;

	/** ポイントの利用結果 */
	private PointUsageResult pointUsageResult;

	/** エラーメッセージ（最後に行った操作の結果から設定する） */
	private String errorMessage;

	/** 比較するクーポン */
	private Coupon otherCoupon;

	/** 金額 */
	private Money money;

	/** 割引率 */
	private DiscountRate discountRate;

	/** 利用ポイント */
	private Points points;

	/** ポイントの換算率 */
	private PointRate pointRate;

	/** クーポンが使えるか */
	private boolean canApply;

	/** 業務ルール違反（操作で発生しなかった場合は {@code null}） */
	private DomainException domainException;

	/** 変更前の既定のロケール */
	private final Locale originalLocale = Locale.getDefault(Locale.Category.FORMAT);

	/**
	 * 既定のロケールを元に戻す。
	 */
	@After
	public void restoreDefaultLocale() {
		// 既定のロケールは JVM 全体で共有されるため、ほかのシナリオに影響しないように戻す
		Locale.setDefault(Locale.Category.FORMAT, originalLocale);
	}

	/**
	 * クーポン {string} が存在する。
	 *
	 * @param couponCode 券種コード
	 */
	@前提("クーポン {string} が存在する")
	public void couponExists(String couponCode) {
		this.couponCode = couponCode;
	}

	/**
	 * クーポン {string} の最低購入金額は {int} 円である。
	 *
	 * @param couponCode 券種コード
	 * @param minimumPurchaseAmount 最低購入金額（円）
	 */
	@前提("クーポン {string} の最低購入金額は {int} 円である")
	public void couponHasMinimumPurchaseAmount(String couponCode, int minimumPurchaseAmount) {
		this.minimumPurchaseAmount = minimumPurchaseAmount;
	}

	/**
	 * クーポン {string} の割引上限額は {int} 円である。
	 *
	 * @param couponCode 券種コード
	 * @param maximumDiscountAmount 割引上限額（円）
	 */
	@前提("クーポン {string} の割引上限額は {int} 円である")
	public void couponHasMaximumDiscountAmount(String couponCode, int maximumDiscountAmount) {
		this.maximumDiscountAmount = maximumDiscountAmount;
	}

	/**
	 * クーポン {string} の有効期限は {string} である。
	 *
	 * @param couponCode 券種コード
	 * @param expirationDate 有効期限
	 */
	@前提("クーポン {string} の有効期限は {string} である")
	public void couponExpiresOn(String couponCode, String expirationDate) {
		this.expirationDate = LocalDate.parse(expirationDate, DATE_FORMATTER);
	}

	/**
	 * 割引額の端数は切り捨てる。
	 */
	@前提("割引額の端数は切り捨てる")
	public void discountFractionIsTruncated() {
		// 端数の切り捨てはドメインの計算で固定しているため、何もしない（docs/decisions.md の 11）
	}

	/**
	 * ポイントは {int} ポイントを {int} 円として計算する。
	 *
	 * @param points ポイント数
	 * @param yen ポイントに相当する金額（円）
	 */
	@前提("ポイントは {int} ポイントを {int} 円として計算する")
	public void pointRateIs(int points, int yen) {
		this.pointRatePoints = points;
		this.pointRateYen = yen;
	}

	/**
	 * 現在日時は {string} である。
	 *
	 * @param now 現在日時
	 */
	@前提("現在日時は {string} である")
	public void currentDateTimeIs(String now) {
		this.now = LocalDateTime.parse(now, DATE_TIME_FORMATTER);
	}

	/**
	 * ポイントを利用しない。
	 */
	@前提("ポイントを利用しない")
	public void pointsAreNotUsed() {
		// 買い物かごの利用ポイントの初期値が 0 ポイントであるため、何もしない
	}

	/**
	 * 会員ランクは {string} である。
	 *
	 * @param membershipRank 会員ランクの名称
	 */
	@前提("会員ランクは {string} である")
	public void membershipRankIs(String membershipRank) {
		this.membershipRank = MembershipRank.of(membershipRank);
	}

	/**
	 * カートの購入金額は {int} 円である。
	 *
	 * @param totalAmount 購入金額（円）
	 */
	@前提("カートの購入金額は {int} 円である")
	public void cartTotalAmountIs(int totalAmount) {
		this.totalAmount = new Money(totalAmount);
	}

	/**
	 * クーポン {string} を適用する。
	 *
	 * @param couponCode 券種コード
	 */
	@もし("クーポン {string} を適用する")
	public void applyCoupon(String couponCode) {
		result = discountCalculationService.apply(coupon(), cart(), now);
		errorMessage = result.errorMessage();
	}

	/**
	 * クーポン {string} を適用済みである。
	 *
	 * @param couponCode 券種コード
	 */
	@前提("クーポン {string} を適用済みである")
	public void couponIsApplied(String couponCode) {
		result = discountCalculationService.apply(coupon(), cart(), now);
		errorMessage = result.errorMessage();
	}

	/**
	 * クーポン {string} を解除する。
	 *
	 * @param couponCode 券種コード
	 */
	@もし("クーポン {string} を解除する")
	public void cancelCoupon(String couponCode) {
		try {
			cart().cancelCoupon(new CouponCode(couponCode));
		} catch (DomainException e) {
			domainException = e;
		}
	}

	/**
	 * ポイントを {int} ポイント利用する。
	 *
	 * @param points 利用ポイント
	 */
	@もし("ポイントを {int} ポイント利用する")
	public void usePoints(int points) {
		pointUsageResult = cart().usePoints(new Points(points), new PointRate(pointRatePoints, pointRateYen));
		errorMessage = pointUsageResult.errorMessage();
	}

	/**
	 * クーポンの適用は成功する。
	 */
	@ならば("クーポンの適用は成功する")
	public void couponApplicationSucceeds() {
		assertThat(result.successful()).isTrue();
	}

	/**
	 * クーポンの適用は失敗する。
	 */
	@ならば("クーポンの適用は失敗する")
	public void couponApplicationFails() {
		assertThat(result.successful()).isFalse();
	}

	/**
	 * エラーメッセージ {string} が表示される。
	 *
	 * @param errorMessage エラーメッセージ
	 */
	@ならば("エラーメッセージ {string} が表示される")
	public void errorMessageIsShown(String errorMessage) {
		assertThat(this.errorMessage).isEqualTo(errorMessage);
	}

	/**
	 * 割引額は {int} 円である。
	 *
	 * @param discountAmount 割引額（円）
	 */
	@ならば("割引額は {int} 円である")
	public void discountAmountIs(int discountAmount) {
		assertThat(cart().getDiscountAmount()).isEqualTo(new Money(discountAmount));
	}

	/**
	 * 支払金額は {int} 円である。
	 *
	 * @param paymentAmount 支払金額（円）
	 */
	@ならば("支払金額は {int} 円である")
	public void paymentAmountIs(int paymentAmount) {
		assertThat(cart().getPaymentAmount()).isEqualTo(new Money(paymentAmount));
	}

	/**
	 * 適用された割引率は {int} パーセントである。
	 *
	 * @param discountRate 割引率（パーセント）
	 */
	@ならば("適用された割引率は {int} パーセントである")
	public void appliedDiscountRateIs(int discountRate) {
		assertThat(result.discountRate()).isEqualTo(new DiscountRate(discountRate));
	}

	/**
	 * 割引上限が適用される。
	 */
	@ならば("割引上限が適用される")
	public void maximumDiscountIsApplied() {
		assertThat(result.maximumDiscountApplied()).isTrue();
	}

	/**
	 * 利用ポイントは {int} ポイントである。
	 *
	 * @param usedPoints 利用ポイント
	 */
	@ならば("利用ポイントは {int} ポイントである")
	public void usedPointsIs(int usedPoints) {
		assertThat(cart().getUsedPoints()).isEqualTo(new Points(usedPoints));
	}

	/**
	 * ポイントによる値引き額は {int} 円である。
	 *
	 * @param pointDiscountAmount ポイントによる値引き額（円）
	 */
	@ならば("ポイントによる値引き額は {int} 円である")
	public void pointDiscountAmountIs(int pointDiscountAmount) {
		assertThat(cart().getPointDiscountAmount()).isEqualTo(new Money(pointDiscountAmount));
	}

	/**
	 * ポイントの利用は成功する。
	 */
	@ならば("ポイントの利用は成功する")
	public void pointUsageSucceeds() {
		assertThat(pointUsageResult.successful()).isTrue();
	}

	/**
	 * 比較するクーポンは、券種コード {string}、最低購入金額 {int} 円、割引上限額 {int} 円、有効期限 {string} である。
	 *
	 * @param couponCode 券種コード
	 * @param minimumPurchaseAmount 最低購入金額（円）
	 * @param maximumDiscountAmount 割引上限額（円）
	 * @param expirationDate 有効期限
	 */
	@前提("比較するクーポンは、券種コード {string}、最低購入金額 {int} 円、割引上限額 {int} 円、有効期限 {string} である")
	public void otherCouponExists(String couponCode, int minimumPurchaseAmount, int maximumDiscountAmount,
			String expirationDate) {
		otherCoupon = couponFactory.create(couponCode, minimumPurchaseAmount, maximumDiscountAmount,
				LocalDate.parse(expirationDate, DATE_FORMATTER));
	}

	/**
	 * 既定のロケールは {string} である。
	 *
	 * @param languageTag ロケールの言語タグ
	 */
	@前提("既定のロケールは {string} である")
	public void defaultLocaleIs(String languageTag) {
		Locale.setDefault(Locale.Category.FORMAT, Locale.forLanguageTag(languageTag));
	}

	/**
	 * クーポンを構築する。
	 */
	@もし("クーポンを構築する")
	public void createCoupon() {
		try {
			coupon();
		} catch (DomainException e) {
			domainException = e;
		}
	}

	/**
	 * {int} 円の金額を生成する。
	 *
	 * @param amount 金額の値（円）
	 */
	@もし("{int} 円の金額を生成する")
	public void createMoney(int amount) {
		try {
			money = new Money(amount);
		} catch (DomainException e) {
			domainException = e;
		}
	}

	/**
	 * {int} パーセントの割引率を生成する。
	 *
	 * @param percent 割引率の値（パーセント）
	 */
	@もし("{int} パーセントの割引率を生成する")
	public void createDiscountRate(int percent) {
		try {
			discountRate = new DiscountRate(percent);
		} catch (DomainException e) {
			domainException = e;
		}
	}

	/**
	 * {int} ポイントの利用ポイントを生成する。
	 *
	 * @param value 利用ポイントの値
	 */
	@もし("{int} ポイントの利用ポイントを生成する")
	public void createPoints(int value) {
		try {
			points = new Points(value);
		} catch (DomainException e) {
			domainException = e;
		}
	}

	/**
	 * {int} ポイントを {int} 円とする換算率を生成する。
	 *
	 * @param points ポイント数
	 * @param yen ポイント数に相当する金額（円）
	 */
	@もし("{int} ポイントを {int} 円とする換算率を生成する")
	public void createPointRate(int points, int yen) {
		try {
			pointRate = new PointRate(points, yen);
		} catch (DomainException e) {
			domainException = e;
		}
	}

	/**
	 * 名称 {string} から会員ランクを得る。
	 *
	 * @param displayName 会員ランクの名称
	 */
	@もし("名称 {string} から会員ランクを得る")
	public void findMembershipRank(String displayName) {
		try {
			membershipRank = MembershipRank.of(displayName);
		} catch (DomainException e) {
			domainException = e;
		}
	}

	/**
	 * 支払金額を求める。
	 */
	@もし("支払金額を求める")
	public void calculatePaymentAmount() {
		try {
			cart().getPaymentAmount();
		} catch (DomainException e) {
			domainException = e;
		}
	}

	/**
	 * クーポン {string} が使えるかを判定する。
	 *
	 * @param couponCode 券種コード
	 */
	@もし("クーポン {string} が使えるかを判定する")
	public void checkCanApply(String couponCode) {
		canApply = discountCalculationService.canApply(coupon(), cart(), now);
	}

	/**
	 * 業務ルール違反になる。
	 */
	@ならば("業務ルール違反になる")
	public void domainExceptionIsThrown() {
		assertThat(domainException).isNotNull();
	}

	/**
	 * クーポンの券種コードは {string} である。
	 *
	 * @param couponCode 券種コード
	 */
	@ならば("クーポンの券種コードは {string} である")
	public void couponCodeIs(String couponCode) {
		assertThat(coupon().getCouponCode()).isEqualTo(new CouponCode(couponCode));
	}

	/**
	 * クーポンの最低購入金額は {int} 円である。
	 *
	 * @param minimumPurchaseAmount 最低購入金額（円）
	 */
	@ならば("クーポンの最低購入金額は {int} 円である")
	public void minimumPurchaseAmountIs(int minimumPurchaseAmount) {
		assertThat(coupon().getMinimumPurchaseAmount()).isEqualTo(new Money(minimumPurchaseAmount));
	}

	/**
	 * クーポンの割引上限額は {int} 円である。
	 *
	 * @param maximumDiscountAmount 割引上限額（円）
	 */
	@ならば("クーポンの割引上限額は {int} 円である")
	public void maximumDiscountAmountIs(int maximumDiscountAmount) {
		assertThat(coupon().getMaximumDiscountAmount()).isEqualTo(new Money(maximumDiscountAmount));
	}

	/**
	 * クーポンの有効期限は {string} である。
	 *
	 * @param expirationDate 有効期限
	 */
	@ならば("クーポンの有効期限は {string} である")
	public void expirationDateIs(String expirationDate) {
		assertThat(coupon().getExpirationDate())
				.isEqualTo(new ExpirationDate(LocalDate.parse(expirationDate, DATE_FORMATTER)));
	}

	/**
	 * 2つのクーポンは同一である。
	 */
	@ならば("2つのクーポンは同一である")
	public void couponsAreSame() {
		assertThat(coupon()).isEqualTo(otherCoupon).hasSameHashCodeAs(otherCoupon);
	}

	/**
	 * 2つのクーポンは同一ではない。
	 */
	@ならば("2つのクーポンは同一ではない")
	public void couponsAreNotSame() {
		assertThat(coupon()).isNotEqualTo(otherCoupon);
	}

	/**
	 * 金額は {int} 円である。
	 *
	 * @param amount 金額の値（円）
	 */
	@ならば("金額は {int} 円である")
	public void moneyIs(int amount) {
		assertThat(money).isEqualTo(new Money(amount));
	}

	/**
	 * 割引率は {int} パーセントである。
	 *
	 * @param percent 割引率の値（パーセント）
	 */
	@ならば("割引率は {int} パーセントである")
	public void discountRateIs(int percent) {
		assertThat(discountRate).isEqualTo(new DiscountRate(percent));
	}

	/**
	 * 生成した利用ポイントは {int} ポイントである。
	 *
	 * @param value 利用ポイントの値
	 */
	@ならば("生成した利用ポイントは {int} ポイントである")
	public void createdPointsIs(int value) {
		assertThat(points).isEqualTo(new Points(value));
	}

	/**
	 * 換算率は {int} ポイントを {int} 円とする。
	 *
	 * @param points ポイント数
	 * @param yen ポイント数に相当する金額（円）
	 */
	@ならば("換算率は {int} ポイントを {int} 円とする")
	public void createdPointRateIs(int points, int yen) {
		assertThat(pointRate).isEqualTo(new PointRate(points, yen));
	}

	/**
	 * 割引上限は適用されない。
	 */
	@ならば("割引上限は適用されない")
	public void maximumDiscountIsNotApplied() {
		assertThat(result.maximumDiscountApplied()).isFalse();
	}

	/**
	 * 適用結果の支払金額は {int} 円である。
	 *
	 * @param paymentAmount 支払金額（円）
	 */
	@ならば("適用結果の支払金額は {int} 円である")
	public void resultPaymentAmountIs(int paymentAmount) {
		assertThat(result.paymentAmount()).isEqualTo(new Money(paymentAmount));
	}

	/**
	 * クーポンは使える。
	 */
	@ならば("クーポンは使える")
	public void couponCanBeApplied() {
		assertThat(canApply).isTrue();
	}

	/**
	 * クーポンは使えない。
	 */
	@ならば("クーポンは使えない")
	public void couponCannotBeApplied() {
		assertThat(canApply).isFalse();
	}

	/**
	 * 背景で受け取った値からクーポンを得る。最初に必要になった時点で構築する。
	 *
	 * @return クーポン
	 */
	private Coupon coupon() {
		if (coupon == null) {
			coupon = couponFactory.create(couponCode, minimumPurchaseAmount, maximumDiscountAmount, expirationDate);
		}
		return coupon;
	}

	/**
	 * 受け取った値から買い物かごを得る。最初に必要になった時点で生成する。
	 *
	 * @return 買い物かご
	 */
	private Cart cart() {
		if (cart == null) {
			cart = new Cart(totalAmount, membershipRank);
		}
		return cart;
	}

}
