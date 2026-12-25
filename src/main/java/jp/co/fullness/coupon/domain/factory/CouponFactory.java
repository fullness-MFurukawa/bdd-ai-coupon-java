package jp.co.fullness.coupon.domain.factory;

import java.time.LocalDate;

import jp.co.fullness.coupon.domain.exception.DomainException;
import jp.co.fullness.coupon.domain.model.Coupon;

/**
 * クーポンのファクトリ。
 */
public interface CouponFactory {

	/**
	 * クーポンを構築する。
	 *
	 * @param couponCode 券種コード
	 * @param minimumPurchaseAmount 最低購入金額（円）
	 * @param maximumDiscountAmount 割引上限額（円）
	 * @param expirationDate 有効期限
	 * @return 引数の値を保持するクーポン
	 * @throws DomainException 値オブジェクトの制約に反する値を渡された場合
	 */
	Coupon create(String couponCode, long minimumPurchaseAmount, long maximumDiscountAmount, LocalDate expirationDate);

}
