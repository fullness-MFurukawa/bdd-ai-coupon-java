package jp.co.fullness.coupon.domain.model;

/**
 * 適用結果。
 *
 * @param successful 成否
 * @param errorMessage エラーメッセージ（成功した場合は {@code null}）
 * @param discountRate 割引率
 * @param discountAmount 割引額
 * @param paymentAmount 支払金額
 * @param maximumDiscountApplied 割引上限の適用
 * @param pointUsageCancelled ポイントの利用の解除
 */
public record CouponApplicationResult(
		boolean successful,
		String errorMessage,
		DiscountRate discountRate,
		Money discountAmount,
		Money paymentAmount,
		boolean maximumDiscountApplied,
		boolean pointUsageCancelled) {

	/**
	 * 適用の成功。
	 *
	 * @param discountRate 適用された割引率
	 * @param discountAmount 割引額
	 * @param paymentAmount 支払金額
	 * @param maximumDiscountApplied 割引上限が適用された場合は {@code true}
	 * @param pointUsageCancelled 適用によってポイントの利用を解除した場合は {@code true}
	 * @return 適用に成功した適用結果
	 */
	public static CouponApplicationResult success(DiscountRate discountRate, Money discountAmount, Money paymentAmount,
			boolean maximumDiscountApplied, boolean pointUsageCancelled) {
		return new CouponApplicationResult(true, null, discountRate, discountAmount, paymentAmount,
				maximumDiscountApplied, pointUsageCancelled);
	}

	/**
	 * 適用の失敗。
	 * 割引されないため、割引率は 0%、割引額は 0 円、支払金額は渡された金額となる。
	 *
	 * @param errorMessage エラーメッセージ
	 * @param paymentAmount 支払金額（買い物かごの支払金額）
	 * @return 適用に失敗した適用結果
	 */
	public static CouponApplicationResult failure(String errorMessage, Money paymentAmount) {
		return new CouponApplicationResult(false, errorMessage, new DiscountRate(0), new Money(0), paymentAmount,
				false, false);
	}

}
