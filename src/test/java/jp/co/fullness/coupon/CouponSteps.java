package jp.co.fullness.coupon;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.jdbc.JdbcTestUtils;

import io.cucumber.java.Before;
import io.cucumber.java.ja.ならば;
import io.cucumber.java.ja.もし;
import io.cucumber.java.ja.前提;
import jp.co.fullness.coupon.domain.model.Cart;
import jp.co.fullness.coupon.domain.model.Coupon;
import jp.co.fullness.coupon.domain.model.CouponApplicationResult;
import jp.co.fullness.coupon.domain.model.CouponCode;
import jp.co.fullness.coupon.domain.model.DiscountRate;
import jp.co.fullness.coupon.domain.model.ExpirationDate;
import jp.co.fullness.coupon.domain.model.MembershipRank;
import jp.co.fullness.coupon.domain.model.Money;
import jp.co.fullness.coupon.domain.model.PointRate;
import jp.co.fullness.coupon.domain.model.PointUsageResult;
import jp.co.fullness.coupon.domain.model.Points;
import jp.co.fullness.coupon.domain.repository.CouponRepository;
import jp.co.fullness.coupon.domain.service.DiscountCalculationService;
import lombok.RequiredArgsConstructor;

/**
 * クーポンによる割引の適用のステップ定義。
 */
@RequiredArgsConstructor
public class CouponSteps {

	/** .feature に記述された日付の書式 */
	private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

	/** .feature に記述された日時の書式 */
	private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	/** クーポンのテーブル名 */
	private static final String COUPON_TABLE_NAME = "coupons";

	/** クーポンのリポジトリ */
	private final CouponRepository couponRepository;

	/** テーブルを空にするために使用する JdbcTemplate */
	private final JdbcTemplate jdbcTemplate;

	/** 割引計算 */
	private final DiscountCalculationService discountCalculationService = new DiscountCalculationService();

	/** 券種コード */
	private CouponCode couponCode;

	/** 最低購入金額 */
	private Money minimumPurchaseAmount;

	/** 割引上限額 */
	private Money maximumDiscountAmount;

	/** 有効期限 */
	private ExpirationDate expirationDate;

	/** ポイントの換算における、ポイント数 */
	private int pointRatePoints;

	/** ポイントの換算における、ポイント数に相当する金額（円） */
	private int pointRateYen;

	/** 現在日時 */
	private LocalDateTime now;

	/** 会員ランク */
	private MembershipRank membershipRank;

	/** 購入金額 */
	private Money totalAmount;

	/** クーポン */
	private Coupon coupon;

	/** 買い物かご */
	private Cart cart;

	/** 適用結果 */
	private CouponApplicationResult result;

	/** ポイントの利用結果 */
	private PointUsageResult pointUsageResult;

	/** エラーメッセージ（最後に行った操作の結果から設定する） */
	private String errorMessage;

	/**
	 * テーブルを空にする。
	 */
	@Before
	public void clearCouponTable() {
		JdbcTestUtils.deleteFromTables(jdbcTemplate, COUPON_TABLE_NAME);
	}

	/**
	 * クーポン {string} が存在する。
	 *
	 * @param couponCode 券種コード
	 */
	@前提("クーポン {string} が存在する")
	public void couponExists(String couponCode) {
		this.couponCode = new CouponCode(couponCode);
	}

	/**
	 * クーポン {string} の最低購入金額は {int} 円である。
	 *
	 * @param couponCode 券種コード
	 * @param minimumPurchaseAmount 最低購入金額（円）
	 */
	@前提("クーポン {string} の最低購入金額は {int} 円である")
	public void couponHasMinimumPurchaseAmount(String couponCode, int minimumPurchaseAmount) {
		this.minimumPurchaseAmount = new Money(minimumPurchaseAmount);
	}

	/**
	 * クーポン {string} の割引上限額は {int} 円である。
	 *
	 * @param couponCode 券種コード
	 * @param maximumDiscountAmount 割引上限額（円）
	 */
	@前提("クーポン {string} の割引上限額は {int} 円である")
	public void couponHasMaximumDiscountAmount(String couponCode, int maximumDiscountAmount) {
		this.maximumDiscountAmount = new Money(maximumDiscountAmount);
	}

	/**
	 * クーポン {string} の有効期限は {string} である。
	 *
	 * @param couponCode 券種コード
	 * @param expirationDate 有効期限
	 */
	@前提("クーポン {string} の有効期限は {string} である")
	public void couponExpiresOn(String couponCode, String expirationDate) {
		this.expirationDate = new ExpirationDate(LocalDate.parse(expirationDate, DATE_FORMATTER));
	}

	/**
	 * 割引額の端数は切り捨てる。
	 */
	@前提("割引額の端数は切り捨てる")
	public void discountFractionIsTruncated() {
		// 端数の切り捨てはドメインの計算で固定しているため、何もしない（docs/decisions.md の 11）
	}

	/**
	 * ポイントは {int} ポイントを {int} 円として計算する。
	 *
	 * @param points ポイント数
	 * @param yen ポイントに相当する金額（円）
	 */
	@前提("ポイントは {int} ポイントを {int} 円として計算する")
	public void pointRateIs(int points, int yen) {
		this.pointRatePoints = points;
		this.pointRateYen = yen;
	}

	/**
	 * 現在日時は {string} である。
	 *
	 * @param now 現在日時
	 */
	@前提("現在日時は {string} である")
	public void currentDateTimeIs(String now) {
		this.now = LocalDateTime.parse(now, DATE_TIME_FORMATTER);
	}

	/**
	 * ポイントを利用しない。
	 */
	@前提("ポイントを利用しない")
	public void pointsAreNotUsed() {
		// 買い物かごの利用ポイントの初期値が 0 ポイントであるため、何もしない
	}

	/**
	 * 会員ランクは {string} である。
	 *
	 * @param membershipRank 会員ランクの名称
	 */
	@前提("会員ランクは {string} である")
	public void membershipRankIs(String membershipRank) {
		this.membershipRank = MembershipRank.of(membershipRank);
	}

	/**
	 * カートの購入金額は {int} 円である。
	 *
	 * @param totalAmount 購入金額（円）
	 */
	@前提("カートの購入金額は {int} 円である")
	public void cartTotalAmountIs(int totalAmount) {
		this.totalAmount = new Money(totalAmount);
	}

	/**
	 * クーポン {string} を適用する。
	 *
	 * @param couponCode 券種コード
	 */
	@もし("クーポン {string} を適用する")
	public void applyCoupon(String couponCode) {
		result = discountCalculationService.apply(findCoupon(couponCode), cart(), now);
		errorMessage = result.errorMessage();
	}

	/**
	 * クーポン {string} を適用済みである。
	 *
	 * @param couponCode 券種コード
	 */
	@前提("クーポン {string} を適用済みである")
	public void couponIsApplied(String couponCode) {
		result = discountCalculationService.apply(findCoupon(couponCode), cart(), now);
		errorMessage = result.errorMessage();
	}

	/**
	 * クーポン {string} を解除する。
	 *
	 * @param couponCode 券種コード
	 */
	@もし("クーポン {string} を解除する")
	public void cancelCoupon(String couponCode) {
		cart().cancelCoupon(new CouponCode(couponCode));
	}

	/**
	 * ポイントを {int} ポイント利用する。
	 *
	 * @param points 利用ポイント
	 */
	@もし("ポイントを {int} ポイント利用する")
	public void usePoints(int points) {
		pointUsageResult = cart().usePoints(new Points(points), new PointRate(pointRatePoints, pointRateYen));
		errorMessage = pointUsageResult.errorMessage();
	}

	/**
	 * クーポンの適用は成功する。
	 */
	@ならば("クーポンの適用は成功する")
	public void couponApplicationSucceeds() {
		assertThat(result.successful()).isTrue();
	}

	/**
	 * クーポンの適用は失敗する。
	 */
	@ならば("クーポンの適用は失敗する")
	public void couponApplicationFails() {
		assertThat(result.successful()).isFalse();
	}

	/**
	 * エラーメッセージ {string} が表示される。
	 *
	 * @param errorMessage エラーメッセージ
	 */
	@ならば("エラーメッセージ {string} が表示される")
	public void errorMessageIsShown(String errorMessage) {
		assertThat(this.errorMessage).isEqualTo(errorMessage);
	}

	/**
	 * 割引額は {int} 円である。
	 *
	 * @param discountAmount 割引額（円）
	 */
	@ならば("割引額は {int} 円である")
	public void discountAmountIs(int discountAmount) {
		assertThat(cart().getDiscountAmount()).isEqualTo(new Money(discountAmount));
	}

	/**
	 * 支払金額は {int} 円である。
	 *
	 * @param paymentAmount 支払金額（円）
	 */
	@ならば("支払金額は {int} 円である")
	public void paymentAmountIs(int paymentAmount) {
		assertThat(cart().getPaymentAmount()).isEqualTo(new Money(paymentAmount));
	}

	/**
	 * 適用された割引率は {int} パーセントである。
	 *
	 * @param discountRate 割引率（パーセント）
	 */
	@ならば("適用された割引率は {int} パーセントである")
	public void appliedDiscountRateIs(int discountRate) {
		assertThat(result.discountRate()).isEqualTo(new DiscountRate(discountRate));
	}

	/**
	 * 割引上限が適用される。
	 */
	@ならば("割引上限が適用される")
	public void maximumDiscountIsApplied() {
		assertThat(result.maximumDiscountApplied()).isTrue();
	}

	/**
	 * ポイントの利用は解除される。
	 */
	@ならば("ポイントの利用は解除される")
	public void pointUsageIsCancelled() {
		assertThat(result.pointUsageCancelled()).isTrue();
	}

	/**
	 * 利用ポイントは {int} ポイントである。
	 *
	 * @param usedPoints 利用ポイント
	 */
	@ならば("利用ポイントは {int} ポイントである")
	public void usedPointsIs(int usedPoints) {
		assertThat(cart().getUsedPoints()).isEqualTo(new Points(usedPoints));
	}

	/**
	 * ポイントによる値引き額は {int} 円である。
	 *
	 * @param pointDiscountAmount ポイントによる値引き額（円）
	 */
	@ならば("ポイントによる値引き額は {int} 円である")
	public void pointDiscountAmountIs(int pointDiscountAmount) {
		assertThat(cart().getPointDiscountAmount()).isEqualTo(new Money(pointDiscountAmount));
	}

	/**
	 * ポイントの利用は成功する。
	 */
	@ならば("ポイントの利用は成功する")
	public void pointUsageSucceeds() {
		assertThat(pointUsageResult.successful()).isTrue();
	}

	/**
	 * ポイントの利用は失敗する。
	 */
	@ならば("ポイントの利用は失敗する")
	public void pointUsageFails() {
		assertThat(pointUsageResult.successful()).isFalse();
	}

	/**
	 * 券種コードでクーポンをリポジトリから取得する。背景で受け取った値から、最初に必要になった時点で生成して保存する。
	 *
	 * @param couponCode 券種コード
	 * @return クーポン
	 */
	private Coupon findCoupon(String couponCode) {
		if (coupon == null) {
			coupon = new Coupon(this.couponCode, minimumPurchaseAmount, maximumDiscountAmount, expirationDate);
			couponRepository.save(coupon);
		}
		return couponRepository.findByCouponCode(new CouponCode(couponCode)).orElseThrow();
	}

	/**
	 * 受け取った値から買い物かごを得る。最初に必要になった時点で生成する。
	 *
	 * @return 買い物かご
	 */
	private Cart cart() {
		if (cart == null) {
			cart = new Cart(totalAmount, membershipRank);
		}
		return cart;
	}

}
