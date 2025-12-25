package com.tistory.eclipse4j.pack.core.recommend.service;

import com.github.skjolber.packing.api.*;
import com.github.skjolber.packing.packer.laff.LargestAreaFitFirstPackager;
import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.core.recommend.persist.material.entity.PackageMaterialEntity;
import com.tistory.eclipse4j.pack.core.recommend.persist.material.service.PackageMaterialService;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class BoxRecommendationService {

    private final PackageMaterialService packageMaterialService;

    /**
     * SkuCbmEntity 리스트를 기반으로 박스 추천
     */
    public BoxRecommendationResult recommend(List<SkuCbmEntity> skuCbmEntities) {
        // 상품 정보 변환
        List<BoxRecommendationResult.ProductInfo> productInfos = convertToProductInfos(skuCbmEntities);

        if (skuCbmEntities == null || skuCbmEntities.isEmpty()) {
            log.warn("추천할 상품이 없습니다.");
            return BoxRecommendationResult.builder()
                    .success(false)
                    .products(productInfos)
                    .failReason("추천할 상품이 없습니다.")
                    .build();
        }

        // 1. 사용 가능한 포장 박스(컨테이너) 목록 정의
        List<ContainerItem> containerItems = createAvailableContainers();

        if (containerItems.isEmpty()) {
            log.warn("사용 가능한 포장 박스가 없습니다.");
            return BoxRecommendationResult.builder()
                    .success(false)
                    .products(productInfos)
                    .failReason("사용 가능한 포장 박스가 없습니다.")
                    .build();
        }

        // 2. SkuCbmEntity를 BoxItem으로 변환
        List<BoxItem> products = convertToBoxItems(skuCbmEntities);

        // 3. Packager 생성
        @SuppressWarnings("resource")
        LargestAreaFitFirstPackager packager = LargestAreaFitFirstPackager.newBuilder().build();

        // 4. 패킹 실행
        PackagerResult result = packager.newResultBuilder()
                .withContainerItems(containerItems)
                .withBoxItems(products)
                .build();

        // 5. 결과 처리
        if (result.isSuccess()) {
            Container packedContainer = result.get(0);
            String boxSize = String.format("%dx%dx%dmm",
                    packedContainer.getDx(),
                    packedContainer.getDy(),
                    packedContainer.getDz());

            // 박스 내부 크기
            BoxRecommendationResult.BoxDimension boxDimension = BoxRecommendationResult.BoxDimension.builder()
                    .width(packedContainer.getDx())
                    .length(packedContainer.getDy())
                    .height(packedContainer.getDz())
                    .build();

            // 아이템 배치 정보 추출
            List<BoxRecommendationResult.PlacementInfo> placements = extractPlacements(packedContainer);

            return BoxRecommendationResult.builder()
                    .success(true)
                    .recommendedBoxName(packedContainer.getDescription())
                    .recommendedBoxSize(boxSize)
                    .products(productInfos)
                    .boxDimension(boxDimension)
                    .placements(placements)
                    .build();
        } else {
            return BoxRecommendationResult.builder()
                    .success(false)
                    .products(productInfos)
                    .failReason("모든 상품을 담을 수 있는 박스가 없습니다.")
                    .build();
        }
    }

    /**
     * SkuCbmEntity 리스트를 ProductInfo 리스트로 변환
     */
    private List<BoxRecommendationResult.ProductInfo> convertToProductInfos(List<SkuCbmEntity> skuCbmEntities) {
        if (skuCbmEntities == null || skuCbmEntities.isEmpty()) {
            return new ArrayList<>();
        }

        List<BoxRecommendationResult.ProductInfo> productInfos = new ArrayList<>();
        for (SkuCbmEntity entity : skuCbmEntities) {
            String size = String.format("%dx%dx%dmm",
                    entity.getWidth().intValue(),
                    entity.getLength().intValue(),
                    entity.getHeight().intValue());

            productInfos.add(BoxRecommendationResult.ProductInfo.builder()
                    .skuCode(entity.getSkuCode())
                    .skuName(entity.getSkuName())
                    .size(size)
                    .weight(entity.getGrossWeight().intValue())
                    .build());
        }
        return productInfos;
    }

    /**
     * SkuCbmEntity 리스트를 BoxItem 리스트로 변환
     */
    private List<BoxItem> convertToBoxItems(List<SkuCbmEntity> skuCbmEntities) {
        List<BoxItem> items = new ArrayList<>();

        for (SkuCbmEntity entity : skuCbmEntities) {
            int width = entity.getWidth().intValue();
            int length = entity.getLength().intValue();
            int height = entity.getHeight().intValue();
            int weight = entity.getGrossWeight().intValue();

            Box box = Box.newBuilder()
                    .withDescription(entity.getSkuName() + " (" + entity.getSkuCode() + ")")
                    .withSize(width, length, height)
                    .withWeight(weight)
                    .withRotate3D()
                    .build();

            items.add(new BoxItem(box, 1));

            log.info("상품 추가: {} - {}x{}x{}mm, {}g",
                    entity.getSkuCode(), width, length, height, weight);
        }

        return items;
    }

    /**
     * 사용 가능한 포장 박스 목록 생성 (DB에서 조회)
     * 단위: mm
     */
    private List<ContainerItem> createAvailableContainers() {
        List<PackageMaterialEntity> packageMaterials = packageMaterialService.findAllPackageMaterialBoxes();

        if (packageMaterials.isEmpty()) {
            log.warn("DB에서 포장 박스 정보를 찾을 수 없습니다.");
            return new ArrayList<>();
        }

        List<Container> containers = new ArrayList<>();

        for (PackageMaterialEntity material : packageMaterials) {
            int width = material.getWidth().intValue();
            int length = material.getLength().intValue();
            int height = material.getHeight().intValue();

            Container container = Container.newBuilder()
                    .withDescription(material.getPackageMaterialName() + " (" + material.getPackageMaterialCode() + ")")
                    .withEmptyWeight(0)
                    .withMaxLoadWeight(30000)  // 최대 30kg
                    .withSize(width, length, height)
                    .build();

            containers.add(container);

            log.debug("포장 박스 추가: {} - {}x{}x{}mm",
                    material.getPackageMaterialCode(), width, length, height);
        }

        return new ArrayList<>(ContainerItem.newListBuilder()
                .withContainers(containers)
                .build());
    }

    /**
     * Container에서 아이템 배치 정보 추출
     */
    private List<BoxRecommendationResult.PlacementInfo> extractPlacements(Container container) {
        List<BoxRecommendationResult.PlacementInfo> placements = new ArrayList<>();

        for (Placement placement : container.getStack()) {
            BoxStackValue stackValue = placement.getStackValue();
            String description = stackValue.getBox().getDescription();

            // description에서 skuCode, skuName 추출 (형식: "상품명 (SKU코드)")
            String skuCode = extractSkuCode(description);
            String skuName = extractSkuName(description);

            BoxRecommendationResult.PlacementInfo placementInfo = BoxRecommendationResult.PlacementInfo.builder()
                    .skuCode(skuCode)
                    .skuName(skuName)
                    .x(placement.getAbsoluteX())
                    .y(placement.getAbsoluteY())
                    .z(placement.getAbsoluteZ())
                    .width(stackValue.getDx())
                    .length(stackValue.getDy())
                    .height(stackValue.getDz())
                    .build();

            placements.add(placementInfo);

            log.debug("배치 정보: {} - 좌표({},{},{}), 크기({}x{}x{})",
                    skuCode,
                    placementInfo.getX(), placementInfo.getY(), placementInfo.getZ(),
                    placementInfo.getWidth(), placementInfo.getLength(), placementInfo.getHeight());
        }

        return placements;
    }

    /**
     * description에서 SKU 코드 추출
     * 형식: "상품명 (SKU코드)" → "SKU코드"
     */
    private String extractSkuCode(String description) {
        if (description == null) return "";
        int start = description.lastIndexOf("(");
        int end = description.lastIndexOf(")");
        if (start > 0 && end > start) {
            return description.substring(start + 1, end);
        }
        return description;
    }

    /**
     * description에서 상품명 추출
     * 형식: "상품명 (SKU코드)" → "상품명"
     */
    private String extractSkuName(String description) {
        if (description == null) return "";
        int start = description.lastIndexOf("(");
        if (start > 0) {
            return description.substring(0, start).trim();
        }
        return description;
    }
}
