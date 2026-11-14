package jp.co.fullness.coupon.domain.model;

import jp.co.fullness.coupon.domain.exception.DomainException;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 買い物かご。
 * クーポンの適用とポイントの利用の状態を持つ。クーポンとポイントは併用できない。
 */
@Getter
@RequiredArgsConstructor
public class Cart {

	/** 併用不可のエラーメッセージ */
	private static final String COMBINED_USE_ERROR_MESSAGE = "クーポンとポイントは併用できません";

	/** 購入金額 */
	private final Money totalAmount;

	/** 会員ランク */
	private final MembershipRank membershipRank;

	/** 適用中のクーポン（適用していない場合は {@code null}） */
	private Coupon appliedCoupon;

	/** 割引額 */
	private Money discountAmount = new Money(0);

	/** 利用ポイント */
	private Points usedPoints = new Points(0);

	/** ポイントによる値引き額 */
	private Money pointDiscountAmount = new Money(0);

	/**
	 * 支払金額。
	 *
	 * @return 購入金額から割引額とポイントによる値引き額を差し引いた金額
	 */
	public Money getPaymentAmount() {
		return totalAmount.subtract(discountAmount).subtract(pointDiscountAmount);
	}

	/**
	 * クーポン適用中か。
	 *
	 * @return クーポンを適用している場合は {@code true}
	 */
	public boolean isCouponApplied() {
		return appliedCoupon != null;
	}

	/**
	 * ポイント利用中か。
	 *
	 * @return 利用ポイントが 1 以上である場合は {@code true}
	 */
	public boolean isUsingPoints() {
		return usedPoints.value() > 0;
	}

	/**
	 * クーポンを適用する。
	 *
	 * @param coupon 適用するクーポン
	 * @param discountAmount 割引額
	 */
	public void applyCoupon(Coupon coupon, Money discountAmount) {
		this.appliedCoupon = coupon;
		this.discountAmount = discountAmount;
		// クーポンとポイントは併用できないため、クーポンを適用するとポイントの利用は解除される
		this.usedPoints = new Points(0);
		this.pointDiscountAmount = new Money(0);
	}

	/**
	 * クーポンを解除する。
	 *
	 * @param couponCode 解除するクーポンの券種コード
	 * @throws DomainException クーポンを適用していない場合、または券種コードが適用中のクーポンと異なる場合
	 */
	public void cancelCoupon(CouponCode couponCode) {
		if (!isCouponApplied() || !appliedCoupon.getCouponCode().equals(couponCode)) {
			throw new DomainException("適用していないクーポンは解除できません: " + couponCode);
		}
		this.appliedCoupon = null;
		this.discountAmount = new Money(0);
	}

	/**
	 * ポイントを利用する。
	 *
	 * @param points 利用ポイント
	 * @param pointRate ポイントの換算率
	 * @return ポイントの利用結果（クーポンの適用中は失敗し、状態を変更しない）
	 */
	public PointUsageResult usePoints(Points points, PointRate pointRate) {
		if (isCouponApplied()) {
			return PointUsageResult.failure(COMBINED_USE_ERROR_MESSAGE);
		}
		this.usedPoints = points;
		this.pointDiscountAmount = pointRate.toMoney(points);
		return PointUsageResult.success();
	}

}
