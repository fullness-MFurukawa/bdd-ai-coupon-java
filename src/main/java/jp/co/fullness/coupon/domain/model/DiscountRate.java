package jp.co.fullness.coupon.domain.model;

import jp.co.fullness.coupon.domain.exception.DomainException;

/**
 * 割引率。
 * パーセント単位の整数で表す。
 *
 * @param percent 割引率の値（パーセント）
 */
public record DiscountRate(int percent) {

	/** 割引率の上限（パーセント） */
	private static final int MAXIMUM_PERCENT = 100;

	/** 百分率の分母 */
	private static final long PERCENT_DENOMINATOR = 100;

	public DiscountRate {
		if (percent < 0 || percent > MAXIMUM_PERCENT) {
			throw new DomainException("割引率は 0〜100 の範囲で指定してください: " + percent);
		}
	}

	/**
	 * 割引率を適用する。
	 *
	 * @param amount 購入金額
	 * @return 購入金額に割引率を掛け、1 円未満の端数を切り捨てた金額
	 */
	public Money applyTo(Money amount) {
		// 割引額の端数は切り捨てる
		return new Money(amount.amount() * percent / PERCENT_DENOMINATOR);
	}

}
