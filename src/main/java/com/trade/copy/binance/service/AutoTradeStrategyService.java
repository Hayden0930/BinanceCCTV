package com.trade.copy.binance.service;

import com.trade.copy.binance.dto.ProfitEvaluationResult;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AutoTradeStrategyService {

	private static final Logger logger = LoggerFactory.getLogger(AutoTradeStrategyService.class);
	
	private final BinanceFutureTradeService binanceService;

	/**
	 * RSI 진입 조건을 평가하여 조건을 만족하면 시장가로 BUY 포지션을 오픈합니다.
	 * 진입 조건:
	 * - RSI가 30 미만이면서 최근 저점이 이전 저점보다 높을 경우
	 * - 15분 봉 기준 급락 추세가 아닌 경우
	 *
	 * @param symbol 거래 페어 (예: "BTCUSDT")
	 * @throws Exception API 호출 또는 내부 로직 처리 중 오류가 발생한 경우
	 */
	public void setPosition(String symbol) throws Exception {
		// RSI 진입 조건 체크
		boolean shouldEnter = binanceService.evaluateRsiEntry(symbol);
		if (shouldEnter) {
			binanceService.openMarketPosition(symbol, "BUY", null);
		}
	}

	/**
	 * 보유 중인 포지션에 대해 익절/손절 조건을 평가하고,
	 * 조건을 만족하는 경우 시장가로 포지션을 청산합니다.
	 * 실행 절차:
	 * 1. 포지션 보유 여부 확인
	 * 2. 익절/손절 조건 평가 (목표 수익률, 손절률, 수수료, 슬리피지 고려)
	 * 3. 조건 충족 시:
	 * - 모든 미체결 주문 취소
	 * - 현재 포지션 시장가로 청산
	 *
	 * @param symbol 거래 페어 (예: "BTCUSDT")
	 * @throws Exception API 호출 또는 내부 로직 처리 중 오류가 발생한 경우
	 */
	public void takeProfit(String symbol) throws Exception {
		// 1. 현재 포지션 보유 여부 확인
		boolean hasPosition = binanceService.hasOpenPosition(symbol);
		logger.debug("익절/손절 체크 [{}]: 포지션 보유 = {}", symbol, hasPosition);

		if (hasPosition) {
			// 2. 익절/손절 조건 평가
			Optional<ProfitEvaluationResult> resultOpt = binanceService.evaluateProfitTarget(symbol);
			
			if (resultOpt.isPresent()) {
				ProfitEvaluationResult result = resultOpt.get();
				logger.info("💰 수익 평가 [{}] - 진입: {}, 현재: {}, 목표: {}, 손절: {}", 
					symbol, 
					String.format("%.4f", result.getEntryPrice()),
					String.format("%.4f", result.getMarkPrice()),
					String.format("%.4f", result.getTargetPrice()),
					String.format("%.4f", result.getStopLossPrice()));
				
				if (result.isShouldTakeProfit()) {
					logger.info("🎯 익절 조건 만족 [{}]", symbol);
				} else if (result.isShouldStopLoss()) {
					logger.warn("🛑 손절 조건 만족 [{}]", symbol);
				}
				
				if (result.isShouldTakeProfit() || result.isShouldStopLoss()) {
					String action = result.isShouldTakeProfit() ? "익절" : "손절";
					logger.info("🚀 {} 실행 시작 [{}]", action, symbol);
					
					// 3. 열려있는 주문 모두 취소
					binanceService.cancelAllOpenOrders(symbol);
					logger.info("✅ 주문 취소 완료 [{}]", symbol);

					// 4. 시장가 포지션 청산
					binanceService.closePositionMarket(symbol, result.getSide());
					logger.info("✅ {} 완료 [{}]", action, symbol);
				}
			} else {
				logger.warn("익절/손절 평가 실패 [{}]: 포지션 정보 없음", symbol);
			}
		}
	}
}