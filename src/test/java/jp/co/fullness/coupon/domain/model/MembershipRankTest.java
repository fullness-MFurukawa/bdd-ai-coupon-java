package jp.co.fullness.coupon.domain.model;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import jp.co.fullness.coupon.domain.exception.DomainException;

/**
 * 会員ランクの単体テスト。
 */
class MembershipRankTest {

	@Test
	@DisplayName("該当しない会員ランクの名称から会員ランクを得ようとすると、業務ルール違反になる")
	void rejectsUnknownDisplayName() {
		assertThatThrownBy(() -> MembershipRank.of("シルバー")).isInstanceOf(DomainException.class);
	}

}
