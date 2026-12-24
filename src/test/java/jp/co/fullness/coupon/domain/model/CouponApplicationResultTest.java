package jp.co.fullness.coupon.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 適用結果の単体テスト。
 */
class CouponApplicationResultTest {

	@Test
	@DisplayName("適用の失敗では、割引率は 0%、割引額は 0 円、支払金額は渡した金額になり、"
			+ "割引上限の適用とポイントの利用の解除は無い")
	void failureHasNoDiscount() {
		CouponApplicationResult result = CouponApplicationResult.failure("エラーメッセージ", new Money(4999));

		assertThat(result.successful()).isFalse();
		assertThat(result.errorMessage()).isEqualTo("エラーメッセージ");
		assertThat(result.discountRate()).isEqualTo(new DiscountRate(0));
		assertThat(result.discountAmount()).isEqualTo(new Money(0));
		assertThat(result.paymentAmount()).isEqualTo(new Money(4999));
		assertThat(result.maximumDiscountApplied()).isFalse();
		assertThat(result.pointUsageCancelled()).isFalse();
	}

	@Test
	@DisplayName("適用の成功では、成否は成功になり、エラーメッセージは無い")
	void successHasNoErrorMessage() {
		CouponApplicationResult result = CouponApplicationResult.success(new DiscountRate(10), new Money(1000),
				new Money(9000), false, false);

		assertThat(result.successful()).isTrue();
		assertThat(result.errorMessage()).isNull();
	}

}
