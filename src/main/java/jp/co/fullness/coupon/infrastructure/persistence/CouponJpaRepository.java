package jp.co.fullness.coupon.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data のリポジトリ。
 */
interface CouponJpaRepository extends JpaRepository<CouponJpaEntity, String> {

}
