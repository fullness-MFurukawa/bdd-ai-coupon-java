package jp.co.fullness.coupon.domain.factory;

import java.time.LocalDate;

import jp.co.fullness.coupon.domain.model.Coupon;
import jp.co.fullness.coupon.domain.model.CouponCode;
import jp.co.fullness.coupon.domain.model.ExpirationDate;
import jp.co.fullness.coupon.domain.model.Money;

/**
 * クーポンのファクトリの実装。
 */
public class CouponFactoryImpl implements CouponFactory {

	/**
	 * {@inheritDoc}
	 */
	@Override
	public Coupon create(String couponCode, long minimumPurchaseAmount, long maximumDiscountAmount,
			LocalDate expirationDate) {
		return new Coupon(new CouponCode(couponCode), new Money(minimumPurchaseAmount),
				new Money(maximumDiscountAmount), new ExpirationDate(expirationDate));
	}

}
