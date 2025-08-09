package com.trade.copy.binance;

import com.trade.copy.binance.config.BinanceProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BinanceCopyLeaderApplication {

	private static final Logger logger = LoggerFactory.getLogger(BinanceCopyLeaderApplication.class);
	
	private final BinanceProperties binanceProperties;

	public BinanceCopyLeaderApplication(BinanceProperties binanceProperties) {
		this.binanceProperties = binanceProperties;
	}

	public static void main(String[] args) {
		SpringApplication.run(BinanceCopyLeaderApplication.class, args);
	}

	@EventListener(ApplicationReadyEvent.class)
	public void logApplicationSettings() {
		logger.info("🚀 Binance Copy Leader 시작");
		logger.info("📊 설정 정보:");
		logger.info("   - 목표 수익률: {}%", String.format("%.2f", binanceProperties.getTargetProfitPercent() * 100));
		logger.info("   - 손절률: {}%", String.format("%.2f", binanceProperties.getStopLossPercent() * 100));
		logger.info("   - 급락 추세 감지: {}", binanceProperties.isEnableSharpDowntrendDetection() ? "활성화" : "비활성화");
		logger.info("   - 레버리지: {}배", binanceProperties.getDefaultLeverage());
		logger.info("   - 수수료율: {}%", String.format("%.3f", binanceProperties.getCommissionRate() * 100));
	}
}