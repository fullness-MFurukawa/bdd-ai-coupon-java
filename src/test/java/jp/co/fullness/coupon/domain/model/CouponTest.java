package jp.co.fullness.coupon.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * クーポンの単体テスト。
 */
class CouponTest {

	@Test
	@DisplayName("券種コードが等しいクーポンは、ほかの属性が異なっても同一のクーポンとみなす")
	void equalsWhenCouponCodeIsSame() {
		Coupon coupon = new Coupon(new CouponCode("SALE2026"), new Money(5000), new Money(2000),
				new ExpirationDate(LocalDate.of(2026, 9, 30)));
		Coupon other = new Coupon(new CouponCode("SALE2026"), new Money(3000), new Money(1000),
				new ExpirationDate(LocalDate.of(2026, 12, 31)));

		assertThat(coupon).isEqualTo(other).hasSameHashCodeAs(other);
	}

	@Test
	@DisplayName("券種コードが異なるクーポンは、ほかの属性が等しくても同一のクーポンとみなさない")
	void notEqualsWhenCouponCodeIsDifferent() {
		Coupon coupon = new Coupon(new CouponCode("SALE2026"), new Money(5000), new Money(2000),
				new ExpirationDate(LocalDate.of(2026, 9, 30)));
		Coupon other = new Coupon(new CouponCode("OTHER2026"), new Money(5000), new Money(2000),
				new ExpirationDate(LocalDate.of(2026, 9, 30)));

		assertThat(coupon).isNotEqualTo(other);
	}

}
