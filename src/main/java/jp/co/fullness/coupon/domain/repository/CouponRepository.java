package jp.co.fullness.coupon.domain.repository;

import java.util.Optional;

import jp.co.fullness.coupon.domain.model.Coupon;
import jp.co.fullness.coupon.domain.model.CouponCode;

/**
 * クーポンのリポジトリ。
 */
public interface CouponRepository {

	/**
	 * クーポンを保存する。
	 * クーポンの現在の状態を保存する。同じ券種コードのクーポンが保存されている場合は上書きする。
	 *
	 * @param coupon 保存するクーポン
	 */
	void save(Coupon coupon);

	/**
	 * 券種コードでクーポンを取得する。
	 *
	 * @param couponCode 券種コード
	 * @return 券種コードが等しいクーポン（該当するものが無い場合は空）
	 */
	Optional<Coupon> findByCouponCode(CouponCode couponCode);

}
