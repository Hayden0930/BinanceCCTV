package com.trade.copy.binance.schedule;

import com.trade.copy.binance.config.BinanceProperties;
import com.trade.copy.binance.exception.BinanceApiException;
import com.trade.copy.binance.exception.NetworkTimeoutException;
import com.trade.copy.binance.service.AutoTradeStrategyService;
import com.trade.copy.binance.service.BinanceFutureTradeService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Set;
import java.util.HashSet;

@Component
@RequiredArgsConstructor
public class AutoTradeScheduler {

	private static final Logger logger = LoggerFactory.getLogger(AutoTradeScheduler.class);
	
	private final AutoTradeStrategyService strategyService;
	private final BinanceFutureTradeService binanceFutureTradeService;
	private final BinanceProperties binanceProperties;

	// 2025년 6월 1일 기준 섹터별 시가총액 1위 종목
	private static final List<String> SYMBOLS = List.of(
		  "BTCUSDT",
		  "ETHUSDT",
		  "XRPUSDT",
		  "SOLUSDT",
		  "SUIUSDT",
		  "TRUMPUSDT",
		  "BNBUSDT",
		  "DOGEUSDT",
		  "HYPEUSDT"
	);

	// 매 15분마다 실행
	@Scheduled(cron = "0 */15 * * * *")
	public void setPosition() {
		for (String symbol : SYMBOLS) {
			try {
				strategyService.setPosition(symbol);
			} catch (BinanceApiException e) {
				// Binance API 관련 에러
							logger.error("🔴 Binance API 에러 [{}] - {} (코드: {}, 엔드포인트: {})", 
				symbol, e.getMessage(), e.getStatusCode(), e.getEndpoint());
			} catch (NetworkTimeoutException e) {
				// 네트워크 타임아웃 에러
							logger.error("⏰ 네트워크 타임아웃 [{}] - {} ({}ms, {})", 
				symbol, e.getMessage(), e.getTimeoutMs(), e.getEndpoint());
				Thread.currentThread().interrupt();
			} catch (Exception e) {
				// 기타 예상치 못한 에러
				logger.error("💥 예상치 못한 에러 [{}] - {}", symbol, e.getMessage(), e);
			}
		}
	}

	// 매 1분마다 실행
	@Scheduled(cron = "0 * * * * *")
	public void takeProfit() {
		try {
			// SYMBOLS + 현재 보유 중인 포지션 심볼을 합쳐 중복 없이 처리
			Set<String> allSymbols = new HashSet<>(SYMBOLS);
			allSymbols.addAll(binanceFutureTradeService.getOpenPositionSymbols());

			for (String symbol : allSymbols) {
				try {
					strategyService.takeProfit(symbol);
				} catch (BinanceApiException e) {
					// Binance API 관련 에러
									logger.error("🔴 익절 Binance API 에러 [{}] - {} (코드: {}, {})", 
					symbol, e.getMessage(), e.getStatusCode(), e.getEndpoint());
				} catch (NetworkTimeoutException e) {
					// 네트워크 타임아웃 에러
									logger.error("⏰ 익절 네트워크 타임아웃 [{}] - {} ({}ms, {})", 
					symbol, e.getMessage(), e.getTimeoutMs(), e.getEndpoint());
					Thread.currentThread().interrupt();
				} catch (Exception e) {
					// 기타 예상치 못한 에러
					logger.error("💥 익절 예상치 못한 에러 [{}] - {}", symbol, e.getMessage(), e);
				}
			}
		} catch (BinanceApiException e) {
			logger.error("포지션 심볼 조회 Binance API 에러: {} (상태코드: {}, 엔드포인트: {})", 
				e.getMessage(), e.getStatusCode(), e.getEndpoint());
		} catch (Exception e) {
			logger.error("포지션 심볼 조회 실패: {}", e.getMessage(), e);
		}
	}
}