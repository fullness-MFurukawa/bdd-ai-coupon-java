package jp.co.fullness.coupon.domain.service;

import java.time.LocalDateTime;
import java.util.Locale;

import jp.co.fullness.coupon.domain.model.Cart;
import jp.co.fullness.coupon.domain.model.Coupon;
import jp.co.fullness.coupon.domain.model.CouponApplicationResult;
import jp.co.fullness.coupon.domain.model.DiscountRate;
import jp.co.fullness.coupon.domain.model.Money;
import lombok.RequiredArgsConstructor;

/**
 * 割引計算。
 */
@RequiredArgsConstructor
public class DiscountCalculationService {

	/** 有効期限切れのエラーメッセージ */
	private static final String EXPIRED_ERROR_MESSAGE = "このクーポンは有効期限が切れています";

	/** 最低購入金額未満のエラーメッセージ（最低購入金額は3桁ごとにカンマで区切る） */
	private static final String BELOW_MINIMUM_PURCHASE_ERROR_MESSAGE = "%,d 円以上のお買い上げでご利用いただけます";

	/**
	 * クーポンを適用する。
	 *
	 * @param coupon クーポン
	 * @param cart 買い物かご
	 * @param now 現在日時
	 * @return 適用結果（適用できない場合、買い物かごの状態は変更しない）
	 */
	public CouponApplicationResult apply(Coupon coupon, Cart cart, LocalDateTime now) {
		// 有効期限が切れたクーポンは、金額の条件を確認するまでもなく使えないことを優先して伝える
		if (!coupon.isValidOn(now)) {
			// 買い物かごの支払金額と異なると、利用者に2通りの金額を示すことになるため、同じ金額とする
			return CouponApplicationResult.failure(EXPIRED_ERROR_MESSAGE, cart.getPaymentAmount());
		}
		if (!coupon.isSatisfiedBy(cart.getTotalAmount())) {
			String errorMessage = String.format(Locale.JAPAN, BELOW_MINIMUM_PURCHASE_ERROR_MESSAGE,
					coupon.getMinimumPurchaseAmount().amount());
			// 買い物かごの支払金額と異なると、利用者に2通りの金額を示すことになるため、同じ金額とする
			return CouponApplicationResult.failure(errorMessage, cart.getPaymentAmount());
		}
		DiscountRate discountRate = cart.getMembershipRank().getDiscountRate();
		Money discountAmount = calculateDiscount(coupon, cart);
		boolean maximumDiscountApplied = discountRate.applyTo(cart.getTotalAmount())
				.isGreaterThan(coupon.getMaximumDiscountAmount());
		boolean pointUsageCancelled = cart.isUsingPoints();
		cart.applyCoupon(coupon, discountAmount);
		return CouponApplicationResult.success(discountRate, discountAmount, cart.getPaymentAmount(),
				maximumDiscountApplied, pointUsageCancelled);
	}

	/**
	 * 割引額を計算する。
	 *
	 * @param coupon クーポン
	 * @param cart 買い物かご
	 * @return 会員ランクの割引率を購入金額に適用した割引額（1 円未満は切り捨て、割引上限額を超えない）
	 */
	public Money calculateDiscount(Coupon coupon, Cart cart) {
		Money discountAmount = cart.getMembershipRank().getDiscountRate().applyTo(cart.getTotalAmount());
		if (discountAmount.isGreaterThan(coupon.getMaximumDiscountAmount())) {
			return coupon.getMaximumDiscountAmount();
		}
		return discountAmount;
	}

	/**
	 * クーポンが使えるか。
	 *
	 * @param coupon クーポン
	 * @param cart 買い物かご
	 * @param now 現在日時
	 * @return クーポンが使える場合は {@code true}
	 */
	public boolean canApply(Coupon coupon, Cart cart, LocalDateTime now) {
		return coupon.isValidOn(now) && coupon.isSatisfiedBy(cart.getTotalAmount());
	}

}
