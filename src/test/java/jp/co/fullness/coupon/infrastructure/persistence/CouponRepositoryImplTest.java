package jp.co.fullness.coupon.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;

import jp.co.fullness.coupon.domain.model.Coupon;
import jp.co.fullness.coupon.domain.model.CouponCode;
import jp.co.fullness.coupon.domain.model.ExpirationDate;
import jp.co.fullness.coupon.domain.model.Money;
import jp.co.fullness.coupon.domain.repository.CouponRepository;

/**
 * クーポンのリポジトリの実装の結合テスト。
 */
@DataJpaTest
@Import(CouponRepositoryImpl.class)
class CouponRepositoryImplTest {

	/** クーポンのリポジトリ */
	@Autowired
	private CouponRepository couponRepository;

	/** 永続化コンテキストの操作に使用する TestEntityManager */
	@Autowired
	private TestEntityManager testEntityManager;

	@Test
	@DisplayName("保存したクーポンを券種コードで取得すると、すべての属性が保存した値と等しい")
	void findsSavedCoupon() {
		saveAndClear(coupon("SALE2026", 5000, 2000, LocalDate.of(2026, 9, 30)));

		Coupon found = couponRepository.findByCouponCode(new CouponCode("SALE2026")).orElseThrow();

		assertCoupon(found, "SALE2026", 5000, 2000, LocalDate.of(2026, 9, 30));
	}

	@Test
	@DisplayName("保存していない券種コードでクーポンを取得すると、空になる")
	void returnsEmptyWhenCouponIsNotSaved() {
		assertThat(couponRepository.findByCouponCode(new CouponCode("SALE2026"))).isEmpty();
	}

	@Test
	@DisplayName("券種コードの異なるクーポンを保存した場合は、指定した券種コードのクーポンを取得する")
	void findsCouponIdentifiedByCouponCode() {
		saveAndClear(coupon("SALE2026", 5000, 2000, LocalDate.of(2026, 9, 30)));
		saveAndClear(coupon("OTHER2026", 3000, 1000, LocalDate.of(2026, 12, 31)));

		Coupon found = couponRepository.findByCouponCode(new CouponCode("SALE2026")).orElseThrow();

		assertCoupon(found, "SALE2026", 5000, 2000, LocalDate.of(2026, 9, 30));
	}

	@Test
	@DisplayName("券種コードが等しいクーポンを続けて保存した場合は、後から保存した状態で上書きされる")
	void overwritesCouponWithSameCouponCode() {
		saveAndClear(coupon("SALE2026", 5000, 2000, LocalDate.of(2026, 9, 30)));
		saveAndClear(coupon("SALE2026", 3000, 1000, LocalDate.of(2026, 12, 31)));

		Coupon found = couponRepository.findByCouponCode(new CouponCode("SALE2026")).orElseThrow();

		assertCoupon(found, "SALE2026", 3000, 1000, LocalDate.of(2026, 12, 31));
	}

	/**
	 * クーポンを保存し、次の取得がデータベースから行われるように永続化コンテキストを消去する。
	 *
	 * @param coupon クーポン
	 */
	private void saveAndClear(Coupon coupon) {
		couponRepository.save(coupon);
		testEntityManager.flush();
		testEntityManager.clear();
	}

	/**
	 * クーポンを生成する。
	 *
	 * @param couponCode 券種コード
	 * @param minimumPurchaseAmount 最低購入金額（円）
	 * @param maximumDiscountAmount 割引上限額（円）
	 * @param expirationDate 有効期限
	 * @return クーポン
	 */
	private static Coupon coupon(String couponCode, long minimumPurchaseAmount, long maximumDiscountAmount,
			LocalDate expirationDate) {
		return new Coupon(new CouponCode(couponCode), new Money(minimumPurchaseAmount),
				new Money(maximumDiscountAmount), new ExpirationDate(expirationDate));
	}

	/**
	 * クーポンの属性を検証する。クーポンの同一性は券種コードだけで決まるため、属性ごとに比較する。
	 *
	 * @param coupon 検証するクーポン
	 * @param couponCode 期待する券種コード
	 * @param minimumPurchaseAmount 期待する最低購入金額（円）
	 * @param maximumDiscountAmount 期待する割引上限額（円）
	 * @param expirationDate 期待する有効期限
	 */
	private static void assertCoupon(Coupon coupon, String couponCode, long minimumPurchaseAmount,
			long maximumDiscountAmount, LocalDate expirationDate) {
		assertThat(coupon.getCouponCode()).isEqualTo(new CouponCode(couponCode));
		assertThat(coupon.getMinimumPurchaseAmount()).isEqualTo(new Money(minimumPurchaseAmount));
		assertThat(coupon.getMaximumDiscountAmount()).isEqualTo(new Money(maximumDiscountAmount));
		assertThat(coupon.getExpirationDate()).isEqualTo(new ExpirationDate(expirationDate));
	}

}
