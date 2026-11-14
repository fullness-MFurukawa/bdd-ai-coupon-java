package jp.co.fullness.coupon.domain.model;

/**
 * ポイントの利用結果。
 *
 * @param successful 成否
 * @param errorMessage エラーメッセージ（成功した場合は {@code null}）
 */
public record PointUsageResult(boolean successful, String errorMessage) {

	/**
	 * ポイントの利用の成功。
	 *
	 * @return 成功したポイントの利用結果
	 */
	public static PointUsageResult success() {
		return new PointUsageResult(true, null);
	}

	/**
	 * ポイントの利用の失敗。
	 *
	 * @param errorMessage エラーメッセージ
	 * @return 失敗したポイントの利用結果
	 */
	public static PointUsageResult failure(String errorMessage) {
		return new PointUsageResult(false, errorMessage);
	}

}
