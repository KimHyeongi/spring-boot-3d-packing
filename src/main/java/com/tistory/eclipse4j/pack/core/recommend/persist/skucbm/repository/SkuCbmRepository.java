package com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.repository;

import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SkuCbmRepository extends CrudRepository<SkuCbmEntity, Long> {
    @Query("select o from SkuCbmEntity o")
    List<SkuCbmEntity> findByCondition(Pageable pageable);

    @Query("select o from SkuCbmEntity o where o.skuCbmId in :ids")
    List<SkuCbmEntity> findByIds(@Param("ids") List<Long> ids);

    Optional<SkuCbmEntity> findBySkuCode(String skuCode);

    @Query("select o from SkuCbmEntity o where o.skuCode in :skuCodes")
    List<SkuCbmEntity> findBySkuCodes(@Param("skuCodes") List<String> skuCodes);
}
