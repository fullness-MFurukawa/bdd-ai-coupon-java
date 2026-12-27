package jp.co.fullness.coupon.domain.model;

import java.util.Arrays;

import jp.co.fullness.coupon.domain.exception.DomainException;

/**
 * 会員ランク。
 * 割引率は会員ランクごとに設定し、すべてのクーポンで共通とする。
 */
public enum MembershipRank {

	/** 一般 */
	GENERAL("一般", new DiscountRate(5)),

	/** ゴールド */
	GOLD("ゴールド", new DiscountRate(10)),

	/** プラチナ */
	PLATINUM("プラチナ", new DiscountRate(15));

	/** 会員ランクの名称 */
	private final String displayName;

	/** 割引率 */
	private final DiscountRate discountRate;

	MembershipRank(String displayName, DiscountRate discountRate) {
		this.displayName = displayName;
		this.discountRate = discountRate;
	}

	/**
	 * 割引率。
	 *
	 * @return この会員ランクに適用する割引率
	 */
	public DiscountRate getDiscountRate() {
		return discountRate;
	}

	/**
	 * 会員ランクの名称から、会員ランクを得る。
	 *
	 * @param displayName 会員ランクの名称（一般・ゴールド・プラチナ）
	 * @return 会員ランク
	 * @throws DomainException 該当する会員ランクの名称が無い場合
	 */
	public static MembershipRank of(String displayName) {
		return Arrays.stream(values())
				.filter(rank -> rank.displayName.equals(displayName))
				.findFirst()
				.orElseThrow(() -> new DomainException("該当する会員ランクの名称がありません: " + displayName));
	}

}
