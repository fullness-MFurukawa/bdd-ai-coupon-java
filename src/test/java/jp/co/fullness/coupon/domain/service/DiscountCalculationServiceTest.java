package jp.co.fullness.coupon.domain.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import jp.co.fullness.coupon.domain.model.Cart;
import jp.co.fullness.coupon.domain.model.Coupon;
import jp.co.fullness.coupon.domain.model.CouponApplicationResult;
import jp.co.fullness.coupon.domain.model.CouponCode;
import jp.co.fullness.coupon.domain.model.DiscountRate;
import jp.co.fullness.coupon.domain.model.ExpirationDate;
import jp.co.fullness.coupon.domain.model.MembershipRank;
import jp.co.fullness.coupon.domain.model.Money;
import jp.co.fullness.coupon.domain.model.PointRate;
import jp.co.fullness.coupon.domain.model.Points;

/**
 * 割引計算の単体テスト。
 */
class DiscountCalculationServiceTest {

	/** 有効期限 */
	private static final ExpirationDate EXPIRATION_DATE = new ExpirationDate(LocalDate.of(2026, 9, 30));

	/** 有効期限内の現在日時 */
	private static final LocalDateTime NOW = LocalDateTime.of(2026, 9, 20, 10, 0);

	/** 有効期限が切れた後の現在日時 */
	private static final LocalDateTime EXPIRED_NOW = LocalDateTime.of(2026, 10, 1, 0, 0);

	/** 1 ポイントを 1 円とするポイントの換算率 */
	private static final PointRate POINT_RATE = new PointRate(1, 1);

	/** クーポン */
	private final Coupon coupon = new Coupon(new CouponCode("SALE2026"), new Money(5000), new Money(2000),
			EXPIRATION_DATE);

	/** 割引計算 */
	private final DiscountCalculationService discountCalculationService = new DiscountCalculationService();

	@Test
	@DisplayName("有効期限と最低購入金額の両方を満たさない場合は、有効期限切れのエラーメッセージを返す（判断1）")
	void prioritizesExpirationOverMinimumPurchaseAmount() {
		CouponApplicationResult result = discountCalculationService.apply(coupon, goldCart(4999), EXPIRED_NOW);

		assertThat(result.successful()).isFalse();
		assertThat(result.errorMessage()).isEqualTo("このクーポンは有効期限が切れています");
	}

	@ParameterizedTest(name = "最低購入金額 {0} 円")
	@CsvSource(delimiter = '|', textBlock = """
			999     | 999 円以上のお買い上げでご利用いただけます
			10000   | 10,000 円以上のお買い上げでご利用いただけます
			1000000 | 1,000,000 円以上のお買い上げでご利用いただけます
			""")
	@DisplayName("最低購入金額未満のエラーメッセージの数値は、クーポンの最低購入金額を"
			+ "3桁ごとにカンマで区切ったものになる（判断2）")
	void generatesErrorMessageFromMinimumPurchaseAmount(long minimumPurchaseAmount, String errorMessage) {
		Coupon otherCoupon = new Coupon(new CouponCode("OTHER2026"), new Money(minimumPurchaseAmount),
				new Money(2000), EXPIRATION_DATE);

		CouponApplicationResult result = discountCalculationService.apply(otherCoupon,
				goldCart(minimumPurchaseAmount - 1), NOW);

		assertThat(result.errorMessage()).isEqualTo(errorMessage);
	}

	@Test
	@DisplayName("既定のロケールが日本でない場合も、最低購入金額未満のエラーメッセージの数値は"
			+ "カンマで区切る（判断2）")
	void generatesErrorMessageRegardlessOfDefaultLocale() {
		Locale originalLocale = Locale.getDefault(Locale.Category.FORMAT);
		try {
			// ドイツの書式では、3桁ごとの区切りがピリオドになる
			Locale.setDefault(Locale.Category.FORMAT, Locale.GERMANY);

			CouponApplicationResult result = discountCalculationService.apply(coupon, goldCart(4999), NOW);

			assertThat(result.errorMessage()).isEqualTo("5,000 円以上のお買い上げでご利用いただけます");
		} finally {
			Locale.setDefault(Locale.Category.FORMAT, originalLocale);
		}
	}

	@Test
	@DisplayName("クーポンが異なっても、会員ランクがゴールドの場合の割引率は 10% である（判断5）")
	void usesSameDiscountRateForDifferentCoupon() {
		Coupon otherCoupon = new Coupon(new CouponCode("OTHER2026"), new Money(3000), new Money(5000),
				EXPIRATION_DATE);

		CouponApplicationResult result = discountCalculationService.apply(otherCoupon, goldCart(10000), NOW);

		assertThat(result.discountRate()).isEqualTo(new DiscountRate(10));
	}

	@Test
	@DisplayName("計算した割引額が割引上限額と等しい場合は、割引上限は適用されない（判断6）")
	void doesNotApplyMaximumDiscountWhenDiscountEqualsMaximum() {
		CouponApplicationResult result = discountCalculationService.apply(coupon, goldCart(20000), NOW);

		assertThat(result.discountAmount()).isEqualTo(new Money(2000));
		assertThat(result.maximumDiscountApplied()).isFalse();
	}

	@Test
	@DisplayName("計算した割引額が割引上限額を 1 円超える場合は、割引上限が適用される（判断6）")
	void appliesMaximumDiscountWhenDiscountExceedsMaximum() {
		CouponApplicationResult result = discountCalculationService.apply(coupon, goldCart(20010), NOW);

		assertThat(result.discountAmount()).isEqualTo(new Money(2000));
		assertThat(result.maximumDiscountApplied()).isTrue();
	}

	@Test
	@DisplayName("1 円未満を切り捨てた後の割引額が割引上限額と等しくなる場合は、割引上限は適用されない（判断6）")
	void comparesTruncatedDiscountWithMaximum() {
		CouponApplicationResult result = discountCalculationService.apply(coupon, goldCart(20009), NOW);

		assertThat(result.discountAmount()).isEqualTo(new Money(2000));
		assertThat(result.maximumDiscountApplied()).isFalse();
	}

	@ParameterizedTest(name = "購入金額 {0} 円、現在日時 {1}")
	@CsvSource({ "10000, 2026-10-01T00:00:00", "4999, 2026-09-20T10:00:00" })
	@DisplayName("ポイント利用中にクーポンの適用に失敗した場合は、利用ポイントと"
			+ "ポイントによる値引き額を維持する（判断9）")
	void keepsPointsWhenApplicationFails(long totalAmount, LocalDateTime now) {
		Cart cart = goldCart(totalAmount);
		cart.usePoints(new Points(500), POINT_RATE);

		CouponApplicationResult result = discountCalculationService.apply(coupon, cart, now);

		assertThat(result.successful()).isFalse();
		assertThat(cart.getUsedPoints()).isEqualTo(new Points(500));
		assertThat(cart.getPointDiscountAmount()).isEqualTo(new Money(500));
	}

	@Test
	@DisplayName("クーポン適用中に別のクーポンの適用に失敗した場合は、適用中のクーポンと割引額を維持する（判断9）")
	void keepsAppliedCouponWhenApplicationFails() {
		Cart cart = goldCart(10000);
		discountCalculationService.apply(coupon, cart, NOW);
		Coupon expiredCoupon = new Coupon(new CouponCode("EXPIRED2026"), new Money(5000), new Money(2000),
				new ExpirationDate(LocalDate.of(2026, 9, 19)));

		CouponApplicationResult result = discountCalculationService.apply(expiredCoupon, cart, NOW);

		assertThat(result.successful()).isFalse();
		assertThat(cart.getAppliedCoupon()).isEqualTo(coupon);
		assertThat(cart.getDiscountAmount()).isEqualTo(new Money(1000));
	}

	@ParameterizedTest(name = "購入金額 {0} 円、現在日時 {1} の場合は {2} 円")
	@CsvSource({ "10000, 2026-10-01T00:00:00, 9500", "4999, 2026-09-20T10:00:00, 4499" })
	@DisplayName("ポイント利用中にクーポンの適用に失敗した場合の適用結果の支払金額は、"
			+ "購入金額からポイントによる値引き額を差し引いた金額になる（判断12）")
	void returnsCartPaymentAmountWhenApplicationFails(long totalAmount, LocalDateTime now, long paymentAmount) {
		Cart cart = goldCart(totalAmount);
		cart.usePoints(new Points(500), POINT_RATE);

		CouponApplicationResult result = discountCalculationService.apply(coupon, cart, now);

		assertThat(result.successful()).isFalse();
		assertThat(result.paymentAmount()).isEqualTo(new Money(paymentAmount));
	}

	@Test
	@DisplayName("ポイントを利用せずにクーポンを適用した場合は、ポイントの利用の解除は無い")
	void doesNotCancelPointUsageWhenPointsAreNotUsed() {
		CouponApplicationResult result = discountCalculationService.apply(coupon, goldCart(10000), NOW);

		assertThat(result.successful()).isTrue();
		assertThat(result.pointUsageCancelled()).isFalse();
	}

	@ParameterizedTest(name = "購入金額 {0} 円、現在日時 {1} の場合は {2}")
	@CsvSource({
			"5000, 2026-09-20T10:00:00, true",
			"5000, 2026-10-01T00:00:00, false",
			"4999, 2026-09-20T10:00:00, false",
			"4999, 2026-10-01T00:00:00, false"
	})
	@DisplayName("有効期限と最低購入金額の両方を満たす場合だけ、クーポンが使える")
	void canApplyOnlyWhenBothConditionsAreSatisfied(long totalAmount, LocalDateTime now, boolean expected) {
		assertThat(discountCalculationService.canApply(coupon, goldCart(totalAmount), now)).isEqualTo(expected);
	}

	/**
	 * 会員ランクがゴールドの買い物かごを生成する。
	 *
	 * @param totalAmount 購入金額（円）
	 * @return 買い物かご
	 */
	private static Cart goldCart(long totalAmount) {
		return new Cart(new Money(totalAmount), MembershipRank.GOLD);
	}

}
