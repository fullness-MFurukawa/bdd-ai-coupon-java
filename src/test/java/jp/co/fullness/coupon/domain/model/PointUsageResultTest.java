package jp.co.fullness.coupon.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * ポイントの利用結果の単体テスト。
 */
class PointUsageResultTest {

	@Test
	@DisplayName("ポイントの利用に成功した場合は、エラーメッセージは無い")
	void successHasNoErrorMessage() {
		assertThat(PointUsageResult.success().errorMessage()).isNull();
	}

}
