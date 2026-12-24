package jp.co.fullness.coupon.infrastructure.persistence;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jp.co.fullness.coupon.domain.model.Coupon;
import jp.co.fullness.coupon.domain.model.CouponCode;
import jp.co.fullness.coupon.domain.model.ExpirationDate;
import jp.co.fullness.coupon.domain.model.Money;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * クーポンの永続化用のクラス。
 */
@Entity
@Table(name = "coupons")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CouponJpaEntity {

	/** 券種コード */
	@Id
	@Column(name = "coupon_code", nullable = false)
	private String couponCode;

	/** 最低購入金額（円単位） */
	@Column(name = "minimum_purchase_amount", nullable = false)
	private long minimumPurchaseAmount;

	/** 割引上限額（円単位） */
	@Column(name = "maximum_discount_amount", nullable = false)
	private long maximumDiscountAmount;

	/** 有効期限 */
	@Column(name = "expiration_date", nullable = false)
	private LocalDate expirationDate;

	/**
	 * クーポンから永続化用のクラスに変換する。
	 *
	 * @param coupon クーポン
	 * @return クーポンの永続化用のクラス
	 */
	public static CouponJpaEntity from(Coupon coupon) {
		CouponJpaEntity couponJpaEntity = new CouponJpaEntity();
		couponJpaEntity.couponCode = coupon.getCouponCode().value();
		couponJpaEntity.minimumPurchaseAmount = coupon.getMinimumPurchaseAmount().amount();
		couponJpaEntity.maximumDiscountAmount = coupon.getMaximumDiscountAmount().amount();
		couponJpaEntity.expirationDate = coupon.getExpirationDate().date();
		return couponJpaEntity;
	}

	/**
	 * 永続化用のクラスからクーポンに変換する。
	 *
	 * @return クーポン
	 */
	public Coupon toDomain() {
		return new Coupon(new CouponCode(couponCode), new Money(minimumPurchaseAmount),
				new Money(maximumDiscountAmount), new ExpirationDate(expirationDate));
	}

}
