package jp.co.fullness.coupon.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jp.co.fullness.coupon.domain.exception.DomainException;

/**
 * 買い物かごの単体テスト。
 */
class CartTest {

	/** 1 ポイントを 1 円とするポイントの換算率 */
	private static final PointRate POINT_RATE = new PointRate(1, 1);

	/** クーポン */
	private final Coupon coupon = new Coupon(new CouponCode("SALE2026"), new Money(5000), new Money(2000),
			new ExpirationDate(LocalDate.of(2026, 9, 30)));

	/** 買い物かご */
	private final Cart cart = new Cart(new Money(10000), MembershipRank.GOLD);

	@Test
	@DisplayName("生成した直後の買い物かごは、クーポンを適用しておらず、割引額、利用ポイント、"
			+ "ポイントによる値引き額は 0 である")
	void hasInitialState() {
		assertThat(cart.getAppliedCoupon()).isNull();
		assertThat(cart.getDiscountAmount()).isEqualTo(new Money(0));
		assertThat(cart.getUsedPoints()).isEqualTo(new Points(0));
		assertThat(cart.getPointDiscountAmount()).isEqualTo(new Money(0));
	}

	@Test
	@DisplayName("利用ポイントが 1 の場合は、ポイント利用中である")
	void isUsingPointsWhenOnePointIsUsed() {
		cart.usePoints(new Points(1), POINT_RATE);

		assertThat(cart.isUsingPoints()).isTrue();
	}

	@Test
	@DisplayName("利用ポイントが 0 の場合は、ポイント利用中ではない")
	void isNotUsingPointsWhenZeroPointsAreUsed() {
		cart.usePoints(new Points(0), POINT_RATE);

		assertThat(cart.isUsingPoints()).isFalse();
	}

	@Test
	@DisplayName("クーポンを適用すると、クーポン適用中になる")
	void isCouponAppliedAfterApplication() {
		cart.applyCoupon(coupon, new Money(1000));

		assertThat(cart.isCouponApplied()).isTrue();
	}

	@Test
	@DisplayName("クーポンを解除すると、クーポン適用中ではなくなり、適用中のクーポンは無くなる")
	void isNotCouponAppliedAfterCancellation() {
		cart.applyCoupon(coupon, new Money(1000));

		cart.cancelCoupon(coupon.getCouponCode());

		assertThat(cart.isCouponApplied()).isFalse();
		assertThat(cart.getAppliedCoupon()).isNull();
	}

	@Test
	@DisplayName("クーポン適用中にポイントを利用しても、適用中のクーポン、利用ポイント、"
			+ "ポイントによる値引き額は変わらない")
	void keepsStateWhenPointUsageFails() {
		cart.applyCoupon(coupon, new Money(1000));

		cart.usePoints(new Points(500), POINT_RATE);

		assertThat(cart.getAppliedCoupon()).isEqualTo(coupon);
		assertThat(cart.getUsedPoints()).isEqualTo(new Points(0));
		assertThat(cart.getPointDiscountAmount()).isEqualTo(new Money(0));
	}

	@Test
	@DisplayName("適用していないクーポンを解除すると、業務ルール違反になる（判断10）")
	void rejectsCancellationWhenCouponIsNotApplied() {
		assertThatThrownBy(() -> cart.cancelCoupon(coupon.getCouponCode())).isInstanceOf(DomainException.class);
	}

	@Test
	@DisplayName("適用中のクーポンと券種コードの異なるクーポンを解除すると、業務ルール違反になる（判断10）")
	void rejectsCancellationOfDifferentCoupon() {
		cart.applyCoupon(coupon, new Money(1000));

		assertThatThrownBy(() -> cart.cancelCoupon(new CouponCode("OTHER2026"))).isInstanceOf(DomainException.class);
	}

	@Test
	@DisplayName("ポイントによる値引き額が購入金額を超え、支払金額が負になる場合は、業務ルール違反になる（判断8）")
	void rejectsNegativePaymentAmount() {
		Cart smallCart = new Cart(new Money(1000), MembershipRank.GOLD);

		// 判断8は例外が発生する時点を定めていないため、ポイントの利用から支払金額の取得までをまとめて確認する
		assertThatThrownBy(() -> {
			smallCart.usePoints(new Points(1001), POINT_RATE);
			smallCart.getPaymentAmount();
		}).isInstanceOf(DomainException.class);
	}

}
