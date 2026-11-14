package jp.co.fullness.coupon.domain.model;

import jp.co.fullness.coupon.domain.exception.DomainException;

/**
 * ポイントの換算率。
 * 「{ポイント数} ポイントを {金額} 円」として計算することを表す。
 *
 * @param points ポイントの換算における、ポイント数
 * @param yen ポイントの換算における、ポイント数に相当する金額（円）
 */
public record PointRate(int points, int yen) {

	public PointRate {
		if (points < 1) {
			throw new DomainException("ポイントの換算におけるポイント数は 1 以上を指定してください: " + points);
		}
		if (yen < 0) {
			throw new DomainException("ポイントの換算における金額に負の値は指定できません: " + yen);
		}
	}

	/**
	 * ポイントを金額に換算する。
	 *
	 * @param points 利用ポイント
	 * @return 利用ポイントに相当する金額（1 円未満の端数は切り捨てる）
	 */
	public Money toMoney(Points points) {
		return new Money(points.value() * yen / this.points);
	}

}
