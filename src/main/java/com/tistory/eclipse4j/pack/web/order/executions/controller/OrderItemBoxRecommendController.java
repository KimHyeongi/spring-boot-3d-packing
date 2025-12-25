package com.tistory.eclipse4j.pack.web.order.executions.controller;

import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.web.order.executions.req.OutboundDocumentBody;
import com.tistory.eclipse4j.pack.web.order.executions.service.OrderItemBoxRecommendService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/order-item-box-recommends")
public class OrderItemBoxRecommendController {

    private final OrderItemBoxRecommendService orderItemBoxRecommendService;

    /**
     * TEST
     * --
     * CALL:
     * curl -X POST "http://localhost:8080/order-item-box-recommends/orders/200010100" \
     *   -H "Content-Type: application/json" \
     *   -d '{
     *     "shpoky": "200010100",
     *     "items": [
     *       {"skuCode": "M00000254249", "quantity": 2},
     *       {"skuCode": "MK9230999922", "quantity": 1}
     *     ]
     *   }'
     * --
     * RESPONSE :
     * {
     *   "boxDimension": {
     *     "height": 135,
     *     "length": 150,
     *     "width": 210
     *   },
     *   "failReason": null,
     *   "placements": [
     *     {
     *       "height": 40,
     *       "length": 88,
     *       "skuCode": "M00000254249",
     *       "skuName": "[센터커피] 서울숲 블렌드 원두 300g",
     *       "width": 172,
     *       "x": 0,
     *       "y": 0,
     *       "z": 0
     *     },
     *     {
     *       "height": 40,
     *       "length": 88,
     *       "skuCode": "M00000254249",
     *       "skuName": "[센터커피] 서울숲 블렌드 원두 300g",
     *       "width": 172,
     *       "x": 0,
     *       "y": 0,
     *       "z": 40
     *     },
     *     {
     *       "height": 50,
     *       "length": 100,
     *       "skuCode": "MK9230999922",
     *       "skuName": "테스트상품",
     *       "width": 150,
     *       "x": 0,
     *       "y": 0,
     *       "z": 80
     *     }
     *   ],
     *   "products": [
     *     {
     *       "size": "172x88x40mm",
     *       "skuCode": "M00000254249",
     *       "skuName": "[센터커피] 서울숲 블렌드 원두 300g",
     *       "weight": 160
     *     },
     *     {
     *       "size": "172x88x40mm",
     *       "skuCode": "M00000254249",
     *       "skuName": "[센터커피] 서울숲 블렌드 원두 300g",
     *       "weight": 160
     *     },
     *     {
     *       "size": "150x100x50mm",
     *       "skuCode": "MK9230999922",
     *       "skuName": "테스트상품",
     *       "weight": 200
     *     }
     *   ],
     *   "ragCacheHit": false,
     *   "recommendedBoxName": "(사용)냉장4호 (BXBXBXCH0004)",
     *   "recommendedBoxSize": "210x150x135mm",
     *   "similarityScore": 0,
     *   "success": true
     * }
     */
    @RequestMapping("/orders/{sphoky}")
    public ResponseEntity<BoxRecommendationResult> recommend(
            @PathVariable String sphoky,
            @RequestBody OutboundDocumentBody body
    ){
        BoxRecommendationResult response = orderItemBoxRecommendService.recommend(sphoky, body);
        return ResponseEntity.ok(response);
    }

}
