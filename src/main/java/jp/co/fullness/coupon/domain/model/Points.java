package jp.co.fullness.coupon.domain.model;

import jp.co.fullness.coupon.domain.exception.DomainException;

/**
 * 利用ポイント。
 * 負の値を許さない。
 *
 * @param value 利用ポイントの値
 */
public record Points(long value) {

	public Points {
		if (value < 0) {
			throw new DomainException("利用ポイントに負の値は指定できません: " + value);
		}
	}

}
