package com.tistory.eclipse4j.pack.core.recommend.persist.material.repository;

import com.tistory.eclipse4j.pack.core.recommend.persist.material.entity.PackageMaterialEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface PackageMaterialRepository extends CrudRepository<PackageMaterialEntity, Long> {
    @Query("""
        SELECT o FROM PackageMaterialEntity o 
        WHERE o.packageMaterialType = 'STRUCTURED' 
        AND o.packageMaterialCategory IN ('PAPER_BOX', 'STYROFOAM_BOX')
        AND o.width > 0 AND o.length > 0 AND o.height > 0
        ORDER BY o.volume ASC
    """)
    List<PackageMaterialEntity> findAllPackageMaterialBoxes();
}
