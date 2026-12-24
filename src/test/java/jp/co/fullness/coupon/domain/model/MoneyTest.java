package jp.co.fullness.coupon.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jp.co.fullness.coupon.domain.exception.DomainException;

/**
 * 金額の単体テスト。
 */
class MoneyTest {

	@Test
	@DisplayName("負の値で金額を生成すると、業務ルール違反になる")
	void rejectsNegativeAmount() {
		assertThatThrownBy(() -> new Money(-1)).isInstanceOf(DomainException.class);
	}

	@Test
	@DisplayName("0 円の金額を生成できる")
	void acceptsZero() {
		assertThat(new Money(0).amount()).isZero();
	}

	@Test
	@DisplayName("金額の差が負になる場合は、業務ルール違反になる（判断8）")
	void rejectsNegativeDifference() {
		Money money = new Money(1000);
		Money other = new Money(1001);

		assertThatThrownBy(() -> money.subtract(other)).isInstanceOf(DomainException.class);
	}

}
