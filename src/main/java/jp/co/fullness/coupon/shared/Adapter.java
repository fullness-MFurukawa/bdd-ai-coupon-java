package jp.co.fullness.coupon.shared;

/**
 * アダプタ。
 * 実装クラスは DTO を定義した層に配置する。
 *
 * @param <D> ドメインオブジェクトの型
 * @param <T> 他層の DTO の型
 */
public interface Adapter<D, T> {

	/**
	 * ドメインオブジェクトから DTO に変換する。
	 *
	 * @param domain 変換するドメインオブジェクト
	 * @return ドメインオブジェクトの値を保持する DTO
	 */
	T toDto(D domain);

	/**
	 * DTO からドメインオブジェクトに変換する。
	 * 実装クラスは、ファクトリを呼び出して集約を構築する。
	 *
	 * @param dto 変換する DTO
	 * @return DTO の値から構築したドメインオブジェクト
	 */
	D toDomain(T dto);

}
