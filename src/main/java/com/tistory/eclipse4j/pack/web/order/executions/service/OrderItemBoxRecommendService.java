package com.tistory.eclipse4j.pack.web.order.executions.service;

import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.service.SkuCbmService;
import com.tistory.eclipse4j.pack.core.recommend.service.BoxRecommendationFacade;
import com.tistory.eclipse4j.pack.web.order.executions.req.OutboundDocumentBody;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderItemBoxRecommendService {

    private final SkuCbmService skuCbmService;
    private final BoxRecommendationFacade boxRecommendationFacade;

    /**
     * 주문에 포함된 SKU와 수량정보를 받아서 포장재를 추천한다.
     *
     * @param shpoky 출고문서번호
     * @param body   출고 상품 목록 (SKU 코드, 수량)
     * @return 박스 추천 결과
     */
    public BoxRecommendationResult recommend(String shpoky, OutboundDocumentBody body) {
        log.info("박스 추천 요청 - 출고문서번호: {}, 상품종류: {}개", shpoky, body.items().size());
        List<String> skuCodes = body.items().stream()
                .map(OutboundDocumentBody.SkuItem::skuCode)
                .toList();
        Map<String, SkuCbmEntity> skuCbmMap = skuCbmService.findMapBySkuCodes(skuCodes);
        List<SkuCbmEntity> expandedEntities = body.items().stream()
                .flatMap(item -> {
                    SkuCbmEntity entity = skuCbmMap.get(item.skuCode());
                    if (entity == null) {
                        return Stream.empty();
                    }
                    return Stream.generate(() -> entity).limit(item.quantity());
                })
                .toList();
        return boxRecommendationFacade.recommend(expandedEntities);
    }

}
