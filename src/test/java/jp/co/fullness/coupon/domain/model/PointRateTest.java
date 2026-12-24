package jp.co.fullness.coupon.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jp.co.fullness.coupon.domain.exception.DomainException;

/**
 * ポイントの換算率の単体テスト。
 */
class PointRateTest {

	@Test
	@DisplayName("ポイント数 0 でポイントの換算率を生成すると、業務ルール違反になる")
	void rejectsZeroPoints() {
		assertThatThrownBy(() -> new PointRate(0, 1)).isInstanceOf(DomainException.class);
	}

	@Test
	@DisplayName("負の金額でポイントの換算率を生成すると、業務ルール違反になる")
	void rejectsNegativeYen() {
		assertThatThrownBy(() -> new PointRate(1, -1)).isInstanceOf(DomainException.class);
	}

	@Test
	@DisplayName("金額 0 円のポイントの換算率を生成できる")
	void acceptsZeroYen() {
		assertThat(new PointRate(1, 0).yen()).isZero();
	}

	@Test
	@DisplayName("ポイントを金額に換算して 1 円未満の端数が出た場合は、切り捨てる（判断7）")
	void truncatesFraction() {
		PointRate pointRate = new PointRate(3, 2);

		assertThat(pointRate.toMoney(new Points(10))).isEqualTo(new Money(6));
	}

}
