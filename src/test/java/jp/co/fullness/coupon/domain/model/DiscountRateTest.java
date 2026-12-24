package jp.co.fullness.coupon.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import jp.co.fullness.coupon.domain.exception.DomainException;

/**
 * 割引率の単体テスト。
 */
class DiscountRateTest {

	@ParameterizedTest(name = "{0}%")
	@ValueSource(ints = { -1, 101 })
	@DisplayName("0〜100 以外の値で割引率を生成すると、業務ルール違反になる")
	void rejectsOutOfRange(int percent) {
		assertThatThrownBy(() -> new DiscountRate(percent)).isInstanceOf(DomainException.class);
	}

	@ParameterizedTest(name = "{0}%")
	@ValueSource(ints = { 0, 100 })
	@DisplayName("0% と 100% の割引率を生成できる")
	void acceptsBoundaries(int percent) {
		assertThat(new DiscountRate(percent).percent()).isEqualTo(percent);
	}

}
