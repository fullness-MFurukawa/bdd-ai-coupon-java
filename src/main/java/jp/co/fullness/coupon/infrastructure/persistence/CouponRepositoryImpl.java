package jp.co.fullness.coupon.infrastructure.persistence;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import jp.co.fullness.coupon.domain.model.Coupon;
import jp.co.fullness.coupon.domain.model.CouponCode;
import jp.co.fullness.coupon.domain.repository.CouponRepository;
import lombok.RequiredArgsConstructor;

/**
 * クーポンのリポジトリの実装。
 */
@Repository
@RequiredArgsConstructor
public class CouponRepositoryImpl implements CouponRepository {

	/** Spring Data のリポジトリ */
	private final CouponJpaRepository couponJpaRepository;

	/**
	 * クーポンを保存する。
	 *
	 * @param coupon 保存するクーポン
	 */
	@Override
	public void save(Coupon coupon) {
		couponJpaRepository.save(CouponJpaEntity.from(coupon));
	}

	/**
	 * 券種コードでクーポンを取得する。
	 *
	 * @param couponCode 券種コード
	 * @return 券種コードが等しいクーポン（該当するものが無い場合は空）
	 */
	@Override
	public Optional<Coupon> findByCouponCode(CouponCode couponCode) {
		return couponJpaRepository.findById(couponCode.value()).map(CouponJpaEntity::toDomain);
	}

}
