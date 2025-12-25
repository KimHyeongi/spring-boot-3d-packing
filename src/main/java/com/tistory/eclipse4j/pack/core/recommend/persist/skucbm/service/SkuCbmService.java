package com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.service;

import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.repository.SkuCbmRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class SkuCbmService {
    private final SkuCbmRepository skuCbmRepository;

    public List<SkuCbmEntity> findByCondition(Pageable pageable) {
        return skuCbmRepository.findByCondition(pageable);
    }

    public Optional<SkuCbmEntity> findById(Long id) {
        return skuCbmRepository.findById(id);
    }

    public List<SkuCbmEntity> findByIds(List<Long> ids) {
        return skuCbmRepository.findByIds(ids);
    }

    public Optional<SkuCbmEntity> findBySkuCode(String skuCode) {
        return skuCbmRepository.findBySkuCode(skuCode);
    }

    public List<SkuCbmEntity> findBySkuCodes(List<String> skuCodes) {
        return skuCbmRepository.findBySkuCodes(skuCodes);
    }

    public Map<String, SkuCbmEntity> findMapBySkuCodes(List<String> skuCodes) {
        List<SkuCbmEntity> skuCbmEntities = skuCbmRepository.findBySkuCodes(skuCodes);
        return skuCbmEntities.stream()
                .collect(Collectors.toMap(SkuCbmEntity::getSkuCode, Function.identity()));
    }


}
