package jp.co.fullness.coupon;

import org.springframework.boot.test.context.SpringBootTest;

import io.cucumber.spring.CucumberContextConfiguration;

/**
 * Cucumber と Spring を連携させる設定クラス。
 * シナリオの実行時に Spring のアプリケーションコンテキストを起動し、
 * ステップ定義から Spring が管理するオブジェクトを使用できるようにする。
 */
@CucumberContextConfiguration
@SpringBootTest
public class CucumberSpringConfiguration {
}