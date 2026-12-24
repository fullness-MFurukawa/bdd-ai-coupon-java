package jp.co.fullness.coupon.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jp.co.fullness.coupon.domain.exception.DomainException;

/**
 * 利用ポイントの単体テスト。
 */
class PointsTest {

	@Test
	@DisplayName("負の値で利用ポイントを生成すると、業務ルール違反になる")
	void rejectsNegativeValue() {
		assertThatThrownBy(() -> new Points(-1)).isInstanceOf(DomainException.class);
	}

	@Test
	@DisplayName("0 ポイントの利用ポイントを生成できる")
	void acceptsZero() {
		assertThat(new Points(0).value()).isZero();
	}

}
